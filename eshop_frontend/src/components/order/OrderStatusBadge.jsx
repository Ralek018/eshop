import { ORDER_STATUS } from '../../utils/labels.js'

export default function OrderStatusBadge({ status }) {
  const { text, color } = ORDER_STATUS[status] ?? { text: status, color: 'secondary' }
  return <span className={`badge text-bg-${color}`}>{text}</span>
}
