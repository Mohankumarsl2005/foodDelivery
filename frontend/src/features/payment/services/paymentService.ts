import { apiClient } from '../../../services/apiClient'
import type { Payment, PaymentMethod } from '../../../types/models'

export function createPayment(orderId: number, paymentMethod: PaymentMethod): Promise<Payment> {
  return apiClient.post<Payment>(`/payments/order/${orderId}`, undefined, {
    params: { paymentMethod },
  })
}

export function confirmPayment(paymentId: number): Promise<Payment> {
  return apiClient.post<Payment>(`/payments/${paymentId}/confirm`)
}

export function getPaymentByOrder(orderId: number): Promise<Payment> {
  return apiClient.get<Payment>(`/payments/order/${orderId}`)
}
