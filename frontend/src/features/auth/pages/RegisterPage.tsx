import { Link, useNavigate } from 'react-router-dom'

import { RegisterForm } from '../components/RegisterForm'

function RegisterPage() {
  const navigate = useNavigate()

  return (
    <div className="auth-page">
      <div className="auth-card">
        <h1>Create account</h1>
        <p>Join FoodExpress and order from the best restaurants.</p>
        <RegisterForm onSuccess={() => navigate('/')} />
        <p className="auth-switch">
          Already have an account? <Link to="/login">Login instead</Link>
        </p>
      </div>
    </div>
  )
}

export default RegisterPage
