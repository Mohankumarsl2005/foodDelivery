import { useState } from 'react'
import type { FormEvent } from 'react'

import { useAuth } from '../hooks/useAuth'
import { Button } from '../../../components/ui/Button'
import { Field } from '../../../components/ui/Field'

type RegisterFormProps = {
  onSuccess: () => void
}

export function RegisterForm({ onSuccess }: RegisterFormProps) {
  const { register } = useAuth()
  const [form, setForm] = useState({
    name: '',
    email: '',
    password: '',
    confirmPassword: '',
    phoneNumber: '',
  })
  const [error, setError] = useState('')
  const [submitting, setSubmitting] = useState(false)

  const update = (key: keyof typeof form) => (event: React.ChangeEvent<HTMLInputElement>) =>
    setForm((current) => ({ ...current, [key]: event.target.value }))

  const handleSubmit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault()
    setError('')

    if (form.password !== form.confirmPassword) {
      setError('Passwords do not match.')
      return
    }

    setSubmitting(true)
    try {
      await register({
        name: form.name.trim(),
        email: form.email.trim(),
        password: form.password,
        phoneNumber: form.phoneNumber.trim() || undefined,
      })
      onSuccess()
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Registration failed. Please try again.')
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <form className="auth-form" onSubmit={handleSubmit}>
      <Field label="Full Name" id="reg-name" type="text" value={form.name} onChange={update('name')} required />
      <Field label="Email" id="reg-email" type="email" value={form.email} onChange={update('email')} required />
      <Field
        label="Password"
        id="reg-password"
        type="password"
        value={form.password}
        onChange={update('password')}
        minLength={8}
        required
      />
      <Field
        label="Confirm Password"
        id="reg-confirm"
        type="password"
        value={form.confirmPassword}
        onChange={update('confirmPassword')}
        required
      />
      <Field
        label="Phone (optional)"
        id="reg-phone"
        type="tel"
        placeholder="+91 98765 43210"
        value={form.phoneNumber}
        onChange={update('phoneNumber')}
      />

      {error && (
        <p className="form-error" role="alert">
          {error}
        </p>
      )}

      <Button type="submit" disabled={submitting}>
        {submitting ? 'Creating account…' : 'Create Account'}
      </Button>
    </form>
  )
}
