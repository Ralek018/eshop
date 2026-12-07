# E-shop: frontend design

Design notes for the React frontend of the e-shop thesis app: what to build, which
backend data each screen uses, and the decisions still open. Concepts first; code
comes later, one slice at a time.
State as of 2026-12-03. Backend: Spring Boot at `E:\e-shop`.

---

## 0. Where we are

- The backend has entities, services and DTOs for catalog, cart, orders and
  addresses. Concurrency is done (see `concurrency.md`).
- **There are no controllers yet**, and no `@ControllerAdvice`. The frontend can't call
  anything until those exist. So the frontend is built **in slices**: one controller +
  the matching page, test it in Swagger, then in the UI.
- Security (register, login, JWT) is planned to be ported from the todo app.
- `E:\klod\e-shop\frontend` holds an old, nearly empty Create React App skeleton from
  September (no `package.json`, no `src` code). Don't build on it (see section 1).

---

## 1. Stack

| Part | Choice | Why |
|---|---|---|
| Build tool | **Vite** | Create React App is deprecated; Vite is the standard now. Same React, faster dev server. |
| UI library | React 19 | Same as the todo app. |
| Routing | React Router 7 | Same as the todo app. |
| HTTP | axios | Same as the todo app; interceptors for the JWT and errors. |
| Styling | Bootstrap 5 | Same as the todo app; good enough for a shop, responsive grid for free. |
| Forms | Formik (or plain controlled inputs) | Same as the todo app. |
| Server state | *Optional:* TanStack Query | The one new thing worth learning: caching, loading/error states, refetch after mutations. Without it, `useEffect` + `useState` like the todo app works too. |

Rule for the thesis: reuse what you already know from the todo app, add at most one
new library, and be able to explain why.

---

## 2. Users and what they can do

| Who | How the backend knows | Can do |
|---|---|---|
| **Guest** | No token (not a role, just unauthenticated) | Browse categories and products, search, filter, keep a local cart |
| **User** (`ROLE_USER`) | JWT, `/api/me/**` | Everything a guest can + server cart, addresses, checkout, pay, own orders, cancel |
| **Admin** (`ROLE_ADMIN`) | JWT with admin role, `/api/admin/**` | Manage categories, products, price, stock, activate/deactivate, order statuses |

The user id **always comes from the token**, never from the URL or a request body.
The frontend never sends `userId`.

---

## 3. Pages and routes

### Public
| Route | Page |
|---|---|
| `/` | Home: categories, a few products |
| `/categories/:id` | Product list for a category (paginated, filters) |
| `/search?q=` | Search results by name |
| `/products/:id` | Product detail |
| `/cart` | Cart (local for guests, server for users) |
| `/login`, `/register` | Auth |

### User (requires login)
| Route | Page |
|---|---|
| `/checkout` | Pick address, review, place order |
| `/orders` | My orders (paginated, newest first) |
| `/orders/:id` | Order detail, pay, cancel |
| `/account` | Email, password |
| `/account/addresses` | Addresses: list, add, edit, delete, set default |

### Admin (requires `ROLE_ADMIN`)
| Route | Page |
|---|---|
| `/admin/products` | Product table: search, active/inactive, stock |
| `/admin/products/new`, `/admin/products/:id` | Create / edit product |
| `/admin/categories` | Category tree: create, rename, activate/deactivate |
| `/admin/orders` | Orders by status, move PAID → PROCESSING → SHIPPED → DELIVERED |

Route guards: a `RequireAuth` wrapper redirects to `/login` (and back after login);
`RequireAdmin` shows 403 for non-admins. Guards are **only UX**: the backend still
checks every request.

---

## 4. Screens in detail

### 4.1 Catalog

**Data:** `ProductResponse(id, name, manufacturer, description, price, stockQuantity,
imageUrl, categoryId, specifications, active)`,
`CategoryResponse(id, parentId, name, type, active, visible)`.

- **Category navigation:** categories form a tree through `parentId`. Build the tree on
  the client from a flat list, or ask the backend for a tree. `type`
  (`SpecificationType`: LAPTOP, GPU, MONITOR, ...) decides which spec filters to show.
- **Product list:** paginated (Spring `Page`: `content`, `totalPages`, `number`, ...).
  Keep page, sort and filters **in the URL query string** (`?page=2&brand=asus`), so
  back/forward and sharing a link work.
- **Filters:** brand (`findAllVisibleByBrand`), name search (`findAllWithSimilarName`),
  spec filters. The spec filter definitions live in `specifications.yml`
  (`SpecificationDefinition(key, kind, unit)`, kind NUMBER/TEXT/BOOLEAN). The frontend
  needs an endpoint that returns the definitions for a category type, then renders
  NUMBER as a min/max range, TEXT as a select/checkboxes, BOOLEAN as a checkbox.
- **Product detail:** render `specifications` (a `Map<String,Object>`) as a two-column
  table, using the definitions for labels and units.
- **Stock display:** decide what customers see. `ProductResponse` sends the exact
  `stockQuantity`. Shops usually show "In stock", "Only 3 left", or "Out of stock"
  instead of the number. Disable "Add to cart" at 0.
- **Hidden products:** guests and users only get active products in visible categories.
  A product that disappears returns 404: show a "Product not available" page.

### 4.2 Cart

**Data:** `CartResponse(lines, totalAmount, currency, count)`,
`CartLineResponse(productId, name, manufacturer, imageUrl, unitPrice, quantity, totalPerProduct)`.

| Action | Request |
|---|---|
| Load | `GET /api/me/cart` (missing cart = empty response, never 404) |
| Add | `POST /api/me/cart/items {productId, quantity}` |
| Set quantity | `PUT /api/me/cart/items/{productId} {quantity}` (absolute, not +1/-1) |
| Remove line | `DELETE /api/me/cart/items/{productId}` |
| Clear | `DELETE /api/me/cart` → 204 |

- Every cart mutation returns the whole `CartResponse`: **replace the cart state with
  the response**, don't patch it on the client.
- The quantity input sends the **absolute** value. Debounce it (send after the user stops
  typing/clicking for ~300 ms) so "+ + +" is one request, not three.
- **Totals come from the backend.** The client only formats them, never calculates them.
- The header cart badge shows `count` (sum of quantities).
- **409 "Only X in stock"**: show the message next to the line and keep the old quantity.
- The cart is **not a reservation**. A product can go out of stock or be hidden while it
  sits in the cart; checkout re-checks everything.

**Guest cart (decision: localStorage + merge on login):**
1. Guest adds to cart → stored in `localStorage` as `[{productId, quantity}]` only.
2. Cart page for a guest: fetch the product data for those ids to show names and prices.
3. On login: send the local lines to the server, then clear `localStorage`.
   Backend option: a `POST /api/me/cart/merge` endpoint (one request, one transaction),
   or the frontend loops over `POST /api/me/cart/items`. Decide what merge means when the
   product is already in the server cart (add quantities, capped at stock).
4. "Checkout" as a guest → redirect to login, then back to the cart.

### 4.3 Checkout

**Request:** `POST /api/me/checkout {addressId}` → `UserOrderResponse`.

1. Show the cart summary (read-only) and the address picker. Preselect the **default
   address**; offer "add new address" inline if the user has none.
2. "Place order" → checkout. The backend creates the order from the **whole cart**,
   status `PENDING_PAYMENT`, reserves stock for 15 minutes (`reservationExpiresAt`),
   and empties the cart.
3. Go to `/orders/:id` with the payment step.

UX rules from the backend:
- **Disable the button while the request runs.** The backend already handles double
  checkout (cart lock), but don't invite it.
- **409 responses** ("Cart is empty", "Product not available for checkout",
  "Not enough in stock for checkout"): show the message and **reload the cart**, because
  the cart is now out of date.
- Addresses are copied into the order (snapshot). Editing an address later doesn't change
  existing orders.

### 4.4 Payment (PayPal, backend not built yet)

- On the order detail page, while `PENDING_PAYMENT`: show a **countdown** to
  `reservationExpiresAt` and the PayPal button (PayPal JS SDK, runs in the browser).
- Flow: backend creates the PayPal order → user approves in the PayPal popup → backend
  captures and marks the order `PAID`. The frontend never decides that payment succeeded;
  it asks the backend and shows what the backend says.
- When the countdown hits 0: hide the pay button, show "Reservation expired". The expiry
  job will move it to `PAYMENT_EXPIRED` within a minute; refetch the order.
- PayPal cancel/failure: offer "Try again" while time is left, or "Cancel order".

### 4.5 Orders

**Data:** `UserOrderResponse(id, status, totalAmount, currency, createdAt,
reservationExpiresAt, shippingAddress, lines)`,
`OrderLineResponse(productId, productName, manufacturer, unitPrice, lineTotal, quantity)`.

- **List:** paginated, newest first (`findAllByShopUserIdOrderByCreatedAtDesc`). The list
  needs a smaller summary DTO (id, status, total, date, item count); still to be written.
- **Detail:** lines show the **snapshot** name and price from the order, not the current
  product. Link the line to `/products/:productId`, but expect that page may be gone.
- **Cancel:** only while `PENDING_PAYMENT`. Hide the button otherwise. A 409 (the job
  expired it meanwhile) → show the message and refetch.
- **Status badges:**

| Status | Label | Color idea |
|---|---|---|
| PENDING_PAYMENT | Awaiting payment | yellow |
| PAID | Paid | blue |
| PROCESSING | Processing | blue |
| SHIPPED | Shipped | purple |
| DELIVERED | Delivered | green |
| CANCELLED | Cancelled | grey |
| PAYMENT_EXPIRED | Payment expired | grey |

### 4.6 Addresses

**Data:** `UserAddressResponse(id, userId, label, firstName, lastName, phoneNumber,
addressLine, city, postalCode, country, defaultAddress)`. `label`: HOME / WORK / OTHER.

- List with the default first (the backend already sorts it that way), a "Default" badge,
  and "Set as default", "Edit", "Delete" actions.
- 409 "Address already added": show it on the form.
- Decide what the UI does after deleting the default address (backend question too:
  promote another one, or none until the user picks).

### 4.7 Account

- Change email (`ChangeEmailRequest`), change password (`ChangePasswordRequest` is still
  empty in the backend).

### 4.8 Admin

- **Products table:** includes inactive products and hidden categories (admin endpoints,
  not the customer ones). Columns: name, manufacturer, category, price, stock, active.
- **Edit form:** details (`UpdateProductRequest`), price (`ChangePriceRequest`), stock
  (`StockChangeRequest`), activate/deactivate. Specification fields generated from the
  category type's definitions.
- **Optimistic locking in the form:** the admin GET returns `version`, the form keeps it
  in a hidden field, the PUT sends it back. **409 → "Someone else changed this product.
  Reload?"** Never silently retry.
- **Categories:** tree view, create with `parentId`, rename, deactivate (backend refuses
  if it still has products, `existsByCategoryId`).
- **Orders:** filter by status, buttons only for valid next steps
  (PAID → PROCESSING → SHIPPED → DELIVERED). 409 = invalid transition.

---

## 5. Talking to the backend

### API client
- One axios instance: `baseURL` from an env variable (`VITE_API_URL`, e.g.
  `http://localhost:8080`).
- Request interceptor: adds `Authorization: Bearer <token>` when logged in.
- Response interceptor: on 401 → clear the session, redirect to `/login`
  (or try a refresh token first, if you port refresh from the todo app).
- One file per area (`catalogApi`, `cartApi`, `orderApi`, `addressApi`, `adminApi`):
  components never build URLs themselves.

### Errors: what each status means in the UI

| Status | Meaning | UI |
|---|---|---|
| 400 | Validation failed (`@Valid` on the DTO) | Show field errors next to the inputs |
| 401 | Not logged in / token expired | Logout, go to login |
| 403 | Not allowed (user on an admin page) | "No access" page |
| 404 | Not found / not yours | "Not found" page or message |
| 409 | Business conflict: stock, status, duplicate, lock conflict | Show the message, **refetch** the data |
| 500 | Bug | Generic "Something went wrong" toast |

**Backend prerequisite:** one consistent error body from the `GlobalExceptionHandler`,
e.g. Spring's `ProblemDetail` (`status`, `title`, `detail`, plus a `fieldErrors` map for
400). The frontend reads `detail` for messages and `fieldErrors` for forms. Agree on this
before building the first form.

### CORS
The dev server runs on another port (Vite: `5173`), so the backend needs CORS allowing
`http://localhost:5173` (or a Vite dev proxy to `/api`, which avoids CORS in dev).

---

## 6. State

| Kind | Where | Examples |
|---|---|---|
| Server state | Fetched per page (or TanStack Query cache) | products, cart, orders, addresses |
| Auth | React context (`AuthContext`) | token, user (id, email, role), login/logout |
| Cart badge | Derived from the cart response (context or query cache) | `count` |
| Guest cart | `localStorage` | `[{productId, quantity}]` |
| URL state | Query string | page, sort, filters, search |
| Form state | Formik / local | inputs, field errors |

Rule: **the backend is the source of truth.** After every mutation, use the returned
response or refetch; never "guess" the new state on the client.

---

## 7. Formatting

- **Money:** `BigDecimal` arrives as a JSON number. Format with
  `Intl.NumberFormat('sr-RS', { style: 'currency', currency })`, using `currency` from
  the response (cart: shop currency, orders: the order's stored currency). Don't do math
  on prices in JS.
- **Time:** `Instant` arrives as an ISO string in UTC. Show it in local time
  (`Intl.DateTimeFormat` or `toLocaleString`). The countdown compares
  `reservationExpiresAt` with `Date.now()`.
- **Language:** decide Serbian or English UI early; mixing looks bad in the defense.

---

## 8. Auth

- Port register/login from the todo app: login returns the JWT (RSA-signed), the frontend
  stores it and sends it as a Bearer token.
- Token storage is a trade-off to be able to explain:
  - `localStorage`: simple, survives refresh, readable by any injected script (XSS risk).
  - In memory + refresh token in an httpOnly cookie: safer, more work.
  For the thesis, use what the todo app does and name the trade-off in the text.
- After login: merge the guest cart, then go back to where the user was.
- Read the role from the login response (or the token) to show the admin menu.
  Hiding the menu is UX only; the backend enforces it.

---

## 9. Backend work the frontend depends on

- [ ] Controllers: catalog (public GET), cart, checkout/orders, addresses, account, admin.
- [ ] `GlobalExceptionHandler` with one error format (section 5), all 409 mappings from
      `concurrency.md`.
- [ ] Security: `permitAll` for catalog GETs, `/api/me/**` authenticated,
      `/api/admin/**` admin only. CORS.
- [ ] Endpoint for spec filter definitions per category type.
- [ ] Category tree (or flat list with `parentId`) for navigation.
- [ ] `getMyOrders` with pagination + a summary DTO.
- [ ] Guest cart merge (endpoint or frontend loop).
- [ ] Admin product response with `version`; admin endpoints that include inactive products.
- [ ] PayPal: create, capture, cancel endpoints.
- [ ] Swagger, to test each endpoint before its page.

---

## 10. Build order (vertical slices)

Each slice = backend controller + Swagger test + frontend page. Ship one before starting
the next.

1. **Project setup:** Vite + router + Bootstrap + axios instance, layout (header, footer),
   error/404 pages.
2. **Catalog read-only:** categories, product list with pagination, product detail. No
   login needed, so it's the easiest first slice.
3. **Auth:** register, login, `AuthContext`, route guards, header showing the user.
4. **Cart:** server cart for users, badge, then the guest cart + merge.
5. **Addresses:** list, create, edit, default.
6. **Checkout + orders:** place order, order detail, my orders, cancel.
7. **Payment:** PayPal button, countdown, expired state.
8. **Admin:** products (with version), categories, order statuses.
9. **Polish:** filters by specs, loading skeletons, empty states, responsive check.

---

## 11. Decisions still open (discuss before coding)

1. TanStack Query or plain `useEffect` like the todo app?
2. Token storage: same as the todo app, or memory + refresh cookie?
3. Stock display for customers: exact number or "In stock / Only X left / Out of stock"?
4. Guest cart merge: backend endpoint or frontend loop? Merge rule when the product is
   already in the server cart?
5. Category navigation: sidebar tree, top menu with dropdowns, or both?
6. UI language: Serbian or English?
7. Admin: separate layout under `/admin`, or the same layout with extra menu items?
8. After deleting the default address: promote another, or none?
9. Vite dev proxy or CORS?

---

## 12. Concurrency, seen from the frontend

What the locking in the backend means for the UI (details in `concurrency.md`):

- **Disable action buttons while their request runs** (add to cart, checkout, cancel, pay,
  admin save). The backend is safe either way; this just avoids pointless 409s.
- **409 = the data you're showing is stale.** Show the message and refetch. Never retry
  automatically.
- **Checkout can briefly wait** on a lock when someone else buys the same product. Show a
  spinner, not a timeout error after one second.
- **Admin form 409:** "Someone else changed this product. Reload?" Caused by the
  version check; reloading gets the new version.
- **Countdown is a hint, the backend decides.** The expiry job runs every minute, so an
  order can still show `PENDING_PAYMENT` a few seconds after the countdown ends: refetch,
  don't assume.
