# E-shop: concurrency and locking

How the app protects shared data when several requests run at the same time,
what each mechanism solves, and why it was chosen.
State as of 2026-11-27.

---

## 1. Summary

| What is protected | Mechanism | Where |
|---|---|---|
| Product stock (checkout, cancel, expiry) | Pessimistic lock `SELECT ... FOR UPDATE`, sorted by id | `ProductRepository.findAllByIdForUpdate` |
| Cart (double checkout, cart edits) | Pessimistic lock on the cart row | `CartRepository.findByIdForUpdate` |
| Order status (cancel vs expiry job) | Pessimistic lock on the order row(s) | `UserOrderRepository.findByIdAndShopUserIdForUpdate`, `findByStatusAndInstantForUpdate` |
| Product (any path that forgets a lock, admin edits) | Optimistic lock `@Version` | `Product.version` |
| Order (any path that forgets a lock, future payment) | Optimistic lock `@Version` | `UserOrder.version` |
| Stock never negative | DB constraint | `ck_products_stock CHECK (stock_quantity >= 0)` |
| Max one default address per user | DB partial unique index | `ux_user_addresses_one_default` |

**Strategy in one sentence:** pessimistic locks prevent conflicts on hot rows
(stock, cart, order status), `@Version` is defense in depth so that any path that
forgets a lock fails loudly instead of corrupting data, and DB constraints are the
last line of defense.

---

## 2. The problems

**Lost update:** two transactions read the same value, both compute a new value
from it, and the second write overwrites the first.

```
stock = 1
A: read stock = 1          B: read stock = 1
A: 1 >= 1, OK              B: 1 >= 1, OK
A: write stock = 0         B: write stock = 0
Two orders, one item. Overselling.
```

The check in `Product.decreaseStock` does not help here. It only sees its own
transaction's copy of the product. That is why concurrency needs a lock, not an `if`.

| Problem | Example in this app | Solved by |
|---|---|---|
| Overselling / lost stock update | Two checkouts buy the last unit | Product lock in checkout |
| Double checkout | Same user clicks checkout in two tabs | Cart lock in checkout |
| Restock twice | User cancels while the expiry job expires the same order | Order lock in cancel and in the job |
| Restock racing a checkout | Cancel adds stock while a checkout removes it | Product lock in cancel and in the job |
| Item added during checkout | Add to cart between "read product ids" and "load cart" | Cart lock in add/update/remove |
| Lost update inside the cart | Two tabs add +1 to the same line, result is 2 instead of 3 | Cart lock in add/update/remove |
| Deadlock | Checkout A locks [3, 5], checkout B locks [5, 3] | Lock ordering (`order by p.id`), lock once per transaction |
| Two default addresses | Two tabs click "set as default" | Partial unique index |
| Forgotten lock somewhere | A future feature changes stock without a lock | `@Version` throws instead of losing the update |

---

## 3. Mechanism 1: pessimistic locks (`SELECT ... FOR UPDATE`)

### What it does
`@Lock(LockModeType.PESSIMISTIC_WRITE)` on a repository query makes Hibernate add
`FOR UPDATE` to the SQL. Postgres locks the returned rows until the transaction
commits or rolls back. Another transaction that wants to lock or update the same
row **waits**. When it continues, it reads the **fresh, committed** value.

Ordinary SELECTs are not blocked (MVCC: readers never wait for writers).

### Why pessimistic for stock
With only `@Version`, the second of two concurrent checkouts would fail with an
exception even if there was enough stock, and it would need retry logic.
With `FOR UPDATE` it just waits a few milliseconds and then either succeeds or gets
a real "not enough in stock" message. Stock is a hot row (popular products), and
for hot rows waiting is better than failing.

### The lock queries

```java
// CartRepository
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("select cart from ShoppingCart cart where cart.id = :userId")
Optional<ShoppingCart> findByIdForUpdate(Long userId);

// ProductRepository
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("select p from Product p where p.id in :ids order by p.id")
List<Product> findAllByIdForUpdate(Collection<Long> ids);

// UserOrderRepository
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("select o from UserOrder o where o.id = :orderId and o.shopUser.id = :userId")
Optional<UserOrder> findByIdAndShopUserIdForUpdate(Long orderId, Long userId);

@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("select o from UserOrder o where o.status = :status and o.reservationExpiresAt < :instant")
List<UserOrder> findByStatusAndInstantForUpdate(OrderStatus status, Instant instant);
```

Helper queries (no lock, they only collect ids):
`CartRepository.findProductIds`, `UserOrderRepository.findProductIds`.

### Why the lock queries have no `join fetch`
Postgres rejects `FOR UPDATE` on the nullable side of an outer join
(`left join fetch`). So we lock with a plain query and load the associations after.

### Why `order by p.id` (lock ordering)
Postgres locks rows one by one, in the order the query returns them. With
`ORDER BY` the rows are sorted first and locked after, so every transaction locks
products in the same global order.

```
Without sorting                     With sorting
A locks 3                           A locks 3
B locks 5                           B wants 3 -> waits (holds nothing)
A wants 5 -> waits for B            A locks 5, commits
B wants 3 -> waits for A            B continues
DEADLOCK                            no cycle possible
```

A deadlock needs a cycle. A cycle needs two transactions taking locks in different
orders. Same global order means no cycle. This is the classic deadlock-prevention
technique called **lock ordering**.

### Why the result of the lock query is often discarded
The locked entity stays in the **persistence context** (one instance per id per
transaction). Whatever is loaded later in the same transaction, through any path
(`line.getProduct()`, a fetch query, `findById`), returns that same, already locked
and fresh instance. Lazy proxies created before the lock get filled with the locked
state. So the lock query's only job is "lock and load"; the code then works through
the normal object graph.

---

## 4. Mechanism 2: optimistic locking (`@Version`)

```java
@Version
private Long version;   // Product and UserOrder; never set it manually, no setter
```
```sql
version BIGINT NOT NULL DEFAULT 0   -- products and user_orders, V1
```

### What it does
Hibernate adds the version to every UPDATE and increments it:
```sql
update products set stock_quantity=?, version=6 where product_id=? and version=5
```
If 0 rows were updated, someone else changed the row in the meantime. Hibernate
throws, Spring translates it to `ObjectOptimisticLockingFailureException` (map it to 409).

`@Version` does **not** lock anything. The UPDATE itself takes a row lock in Postgres
until commit (with or without `@Version`). `@Version` only changes what happens after
the wait: without it, "wait, then overwrite"; with it, "wait, then fail".

### Why keep `@Version` when stock already has a pessimistic lock
Defense in depth. Checkouts hold the product lock, so they run one after another and
always read the version the previous one committed: they never clash. The version
only fires if some code path changes a product **without** the lock, and then it fails
loudly instead of silently losing an update.

### Why stock is NOT excluded from the version
`@OptimisticLock(excluded = true)` on `stockQuantity` was considered (so sales don't
cause false 409s on an admin's open edit form) and rejected:

- Excluded: if any path forgets the lock, you get a **silent** lost update. Wrong stock, no error.
- Included: if any path forgets the lock, you get an **exception**. The cost is a rare
  false 409 for the admin, who reloads and saves again.

A safe failure beats a silent data bug. If the false conflicts ever matter, the fix is
a separate "adjust stock" endpoint without the version check, not the exclusion.

### `@Version` on UserOrder
Protects order status changes (cancel, expiry, future `markPaid`) if a path forgets
the order lock.

### Version in responses
Only where a form saves the same entity again: the **admin product** edit form
(GET returns `version`, PUT sends it back, the service compares it). Never in the
customer product, cart or order responses. Without this round trip `@Version` cannot
detect two admins overwriting each other, because each request loads a fresh entity
with the current version.

---

## 5. Mechanism 3: database constraints

- `ck_products_stock CHECK (stock_quantity >= 0)`: stock can never go negative,
  even with a bug in Java.
- `ux_user_addresses_one_default` (partial unique index `ON user_addresses (user_id)
  WHERE default_address`): at most one default address per user, no matter how a
  race plays out. Two tabs both setting a default: one gets a
  `DataIntegrityViolationException` (map it to 409).

Note for `setDefault`: Postgres checks the unique index on every UPDATE, not at commit.
`clearDefaultAddresses` calls `flush()` so `default=false` for the old address reaches
the DB before `default=true` for the new one. Without the flush, Hibernate may send
them in the other order and the index fires inside your own transaction.

---

## 6. The flows step by step

### Checkout (`UserOrderService.checkout`)
1. `cartRepository.findByIdForUpdate(userId)`: lock the cart. A second checkout of
   the same cart waits here, then finds the cart empty -> 409 "Cart is empty".
2. `cartRepository.findProductIds(userId)`: collect product ids.
3. `productRepository.findAllByIdForUpdate(ids)`: lock the products, sorted.
4. `getCartOrThrow(userId)`: load the cart with lines and products. The products are
   the already locked, fresh instances.
5. Check active/visible and stock, add lines, `decreaseStock`, `saveAndFlush`, clear the cart.

Order matters: **lock first, load after**. If the products were loaded first and locked
later, Hibernate would return the instances it already had without refreshing them
(stale data in the persistence context).

### Cancel (`UserOrderService.cancel`)
1. `findByIdAndShopUserIdForUpdate(orderId, userId)`: lock the order. This is also the
   ownership check (orderId from the URL, userId from the token).
2. `findProductIds(orderId)`: product ids of that order. No ownership check needed,
   the order was already verified in step 1.
3. `findAllByIdForUpdate(ids)`: lock the products, sorted.
4. Load the order with lines, `order.cancel()`, `reStock(lines)`.

If the expiry job holds the order, cancel waits, then `cancel()` sees the status is no
longer PENDING_PAYMENT and throws `InvalidOrderStatusException`. Stock is not restored twice.

### Expiry job (`UserOrderService.expired`)
1. `Instant.now()` once, into a variable.
2. `findByStatusAndInstantForUpdate(PENDING_PAYMENT, now)`: lock **all** expired orders.
   Return early if there are none (most runs).
3. Collect the product ids of **all** those orders together.
4. `findAllByIdForUpdate(ids)`: lock all products **once**, sorted.
5. Loop: `markExpired()` + `reStock(lines)`. `reStock` only calls `increaseStock`, it
   does not lock.

Why not lock per order inside the loop: order 1 locks product 5, order 2 locks product 3.
Each group is sorted, but overall the job locked 5 -> 3 while a checkout locks 3 -> 5:
deadlock. Sorting only works if it covers everything the transaction locks.

`markExpired()` is required: the query selects PENDING_PAYMENT orders, so without the
status change the same orders would be selected and restocked again every minute.

### Cart add / update / remove (`CartService`)
First line in all three: `cartRepository.findByIdForUpdate(userId)`, then load the cart
with products as before.

- Fixes: an add during checkout (it now waits for checkout to finish) and lost updates
  between two tabs editing the cart.
- Products are **not** locked here. Cart operations only read stock for an early,
  friendly error; they do not change it. The real check is in checkout under the
  product lock. Locking products here would make every add of a popular product wait
  on every checkout of it. Rule: **lock what you change.**
- In `add`, the cart may not exist yet: the lock query returns empty, nothing is locked,
  the cart is created. Fine.

### Clear cart
No lock. If it races with an add, either the add comes after the clear or the clear
removes it. Both outcomes are acceptable.

### Addresses
No lock. Checkout copies the address into the order (`ShippingAddress` snapshot), so a
concurrent edit or delete just means the order gets the old or the new version, both
valid. Only the owner edits their addresses, last write wins is acceptable. The default
address is protected by the partial unique index (section 5).

---

## 7. Rules used everywhere

1. **Lock what you change.** Stock changes lock products; cart changes lock the cart;
   status changes lock the order.
2. **Lock first, load after.** Otherwise the persistence context hands back stale instances.
3. **Same lock hierarchy everywhere:** parent first (cart / order), products last,
   products sorted by id.
4. **Lock products once per transaction,** with all ids together.
5. **Lock queries have no `join fetch`** (Postgres rejects `FOR UPDATE` on outer joins).
6. **Lock queries need a read-write transaction.** All locking methods have their own
   `@Transactional`. In the class-level `readOnly = true` transaction Postgres rejects
   `SELECT ... FOR UPDATE`. The lock lasts until the end of that transaction.
7. **Check ownership once,** at the entry point (id from the client + userId from the
   token). Everything loaded from an already verified entity needs no second check.
8. **Never call an external API (PayPal) inside a transaction that holds locks.**

---

## 8. Open items

Now / with the controllers:
- [ ] `@ControllerAdvice` does not exist yet. Map to 409:
      `ObjectOptimisticLockingFailureException`,
      `PessimisticLockingFailureException` / `CannotAcquireLockException` (lock timeout, deadlock),
      `InvalidOrderStatusException`, `DataIntegrityViolationException`.
- [ ] Lock timeout (`jakarta.persistence.lock.timeout`), globally or as `@QueryHints`
      on the lock queries, so a stuck lock does not hang requests.
- [ ] Test it (section 10).
- [ ] `ProductService.increaseStock` (admin) changes stock without the product lock.
      `@Version` makes it fail loudly instead of losing an update, but it should lock
      like the other stock paths: `findAllByIdForUpdate(List.of(id))`.
- [ ] Batch fetch is commented out in `application.properties`. Without it the expiry
      job does one `order_lines` query per order. If re-enabled, remove the trailing `;`
      (`=50;` is not a valid number).

Known and accepted:
- Two "first adds" creating the cart at the same moment: the second fails on the
  primary key. There is no row to lock yet. Rare, ignored.
- `isDuplicate` for addresses is check-then-insert; two quick creates can both pass.
  Harmless.

Later, with payments:
- [ ] `markPaid` locks the order the same way as cancel.
- [ ] PayPal call outside the transaction: tx 1 creates the order and commits, PayPal
      call with no transaction, tx 2 marks it paid. Mind `@Transactional` self-invocation
      (separate bean or `TransactionTemplate`).
- [ ] Duplicate webhook is idempotent: already PAID -> return OK.
- [ ] Late capture after expiry: refund or re-reserve.

Later, with admin:
- [ ] Version round trip in the admin product form.
- [ ] Admin stock changes lock the product.

Optional:
- `FOR UPDATE SKIP LOCKED` for the expiry job (lock timeout hint value for "skip
  locked"): the job skips orders a user is cancelling right now and picks them up next run.

---

## 9. For the defense

- "Optimistic concurrency control is implemented at the persistence layer (JPA
  `@Version`) and relies on the database's atomic conditional UPDATE. Pessimistic
  locking is enforced by the database (`SELECT ... FOR UPDATE`)."
- "Stock is protected pessimistically because checkout is a hot spot: a customer should
  wait a few milliseconds, not get an error when the item is in stock."
- "`@Version` is defense in depth: any path that forgets the lock fails loudly instead
  of corrupting stock. I kept stock in the version on purpose: a rare false conflict for
  the admin is a safe failure, a lost stock update is a silent bug."
- "Deadlocks are prevented by lock ordering: every flow locks parent first, products
  last, sorted by id, once per transaction."
- "Database constraints are the last line of defense: stock cannot go negative and a
  user cannot have two default addresses, regardless of application bugs."

---

## 10. How to see it working

1. `spring.jpa.show-sql=true` (already on). Look for `for no key update` / `for update`
   in the lock queries and `where ... and version=?` in the UPDATEs.
2. Overselling: set a product's stock to 1, put it in two users' carts, set a breakpoint
   in `checkout` after the product lock, start checkout from two Swagger tabs. The second
   request waits; after you resume the first, the second gets "Not enough in stock".
3. Break it on purpose: temporarily remove the product lock, repeat. Without `@Version`
   both succeed (oversold); with `@Version` the second gets an optimistic lock exception.
4. Cancel vs expiry: create an order, set `reservation_expires_at` in the past, breakpoint
   in `cancel` after the order lock, let the job run. The job waits; afterwards stock is
   restored exactly once.
