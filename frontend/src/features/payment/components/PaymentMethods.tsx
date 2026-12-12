import { useState } from 'react'
import { Link } from 'react-router-dom'

import { createPayment, confirmPayment } from '../services/paymentService'
import { Button } from '../../../components/ui/Button'
import type { Payment, PaymentMethod } from '../../../types/models'

const METHODS: { value: PaymentMethod; label: string }[] = [
  { value: 'UPI', label: 'UPI' },
  { value: 'CARD', label: 'Card' },
  { value: 'NET_BANKING', label: 'Net Banking' },
  { value: 'CASH_ON_DELIVERY', label: 'Cash on Delivery' },
]

type PaymentMethodsProps = {
  orderId: number
  paid: boolean
  onPaid: () => void
}

export function PaymentMethods({ orderId, paid, onPaid }: PaymentMethodsProps) {
  const [method, setMethod] = useState<PaymentMethod>('UPI')
  const [payment, setPayment] = useState<Payment | null>(null)
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  const handlePay = async () => {
    setError('')
    setBusy(true)
    try {
      const created = await createPayment(orderId, method)
      const processed = await confirmPayment(created.id)
      setPayment(processed)
      onPaid()
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Payment failed.')
    } finally {
      setBusy(false)
    }
  }

  return (
    <section className="payment-section">
      <h2>Payment</h2>

      {paid && !payment && (
        <p className="payment-status success">
          This order has been paid or is no longer awaiting payment.
        </p>
      )}

      {!paid && (
        <>
          <div className="payment-options">
            {METHODS.map((option) => (
              <label key={option.value} className="payment-option">
                <input
                  type="radio"
                  name="paymentMethod"
                  value={option.value}
                  checked={method === option.value}
                  onChange={() => setMethod(option.value)}
                />
                {option.label}
              </label>
            ))}
          </div>

          {error && (
            <p className="form-error" role="alert">
              {error}
            </p>
          )}

          <Button onClick={handlePay} disabled={busy}>
            {busy ? 'Processing…' : 'Pay now'}
          </Button>
        </>
      )}

      {payment && (
        <div className="payment-result">
          <p className={`payment-status ${payment.status.toLowerCase()}`}>
            Payment {payment.status.toLowerCase()}
            {payment.transactionId ? ` · ${payment.transactionId}` : ''}
          </p>
          <p>
            <Link to="/orders">See all my orders</Link>
          </p>
        </div>
      )}
    </section>
  )
}
