export default function AddressText({ address }) {
  const name = address.recipientName ?? `${address.firstName} ${address.lastName}`

  return (
    <div className="small">
      <div className="fw-semibold">{name}</div>
      <div>{address.addressLine}</div>
      <div>{address.postalCode} {address.city}, {address.country}</div>
      <div className="text-muted">{address.phoneNumber}</div>
    </div>
  )
}
