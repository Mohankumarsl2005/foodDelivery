/** Formats a number as Indian Rupees, e.g. Rs 1,234.50 */
export function formatCurrency(amount: number | string): string {
  const value = typeof amount === 'string' ? Number.parseFloat(amount) : amount
  if (Number.isNaN(value)) return '₹0.00'
  return `₹${value.toFixed(2)}`
}

export function formatDateTime(iso: string): string {
  const date = new Date(iso)
  if (Number.isNaN(date.getTime())) return iso
  return date.toLocaleString('en-IN', {
    day: 'numeric',
    month: 'short',
    hour: '2-digit',
    minute: '2-digit',
  })
}
