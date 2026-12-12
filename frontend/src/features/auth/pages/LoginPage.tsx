import { Link, useNavigate } from 'react-router-dom'

import { LoginForm } from '../components/LoginForm'

function LoginPage() {
  const navigate = useNavigate()

  return (
    <div className="auth-page">
      <div className="auth-card">
        <h1>Welcome back</h1>
        <p>Login to your FoodExpress account.</p>
        <LoginForm onSuccess={() => navigate('/')} />
        <p className="auth-switch">
          New here? <Link to="/register">Create an account</Link>
        </p>
      </div>
    </div>
  )
}

export default LoginPage
