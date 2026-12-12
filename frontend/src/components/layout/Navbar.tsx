import { useState } from 'react'
import { Link, NavLink, useNavigate } from 'react-router-dom'

import { useAuth } from '../../context/AuthContext'
import { useCart } from '../../context/CartContext'
import { NotificationBell } from '../../features/notification/components/NotificationBell'
import './Navbar.css'

function Navbar() {
  const { isAuthenticated, isCustomer, isAdmin, user, logout } = useAuth()
  const { cart } = useCart()
  const [menuOpen, setMenuOpen] = useState(false)
  const navigate = useNavigate()

  const linkClass = ({ isActive }: { isActive: boolean }) =>
    isActive ? 'nav-link active' : 'nav-link'

  const handleLogout = () => {
    logout()
    setMenuOpen(false)
    navigate('/')
  }

  const closeMenu = () => setMenuOpen(false)

  return (
    <header className="navbar">
      <div className="navbar-container">
        <Link to="/" className="navbar-logo" onClick={closeMenu}>
          <span className="logo-icon">🍽️</span>
          <span>
            Food<span className="logo-highlight">Express</span>
          </span>
        </Link>

        <button
          type="button"
          className="navbar-toggle"
          aria-label="Toggle navigation"
          aria-expanded={menuOpen}
          onClick={() => setMenuOpen((open) => !open)}
        >
          ☰
        </button>

        <nav className={menuOpen ? 'navbar-links open' : 'navbar-links'}>
          <NavLink to="/" className={linkClass} onClick={closeMenu}>
            Home
          </NavLink>

          {isCustomer && (
            <NavLink to="/cart" className={linkClass} onClick={closeMenu}>
              Cart{cart.totalItems > 0 ? ` (${cart.totalItems})` : ''}
            </NavLink>
          )}

          {isAuthenticated && (
            <NavLink to="/orders" className={linkClass} onClick={closeMenu}>
              Orders
            </NavLink>
          )}

          {isAdmin && (
            <NavLink to="/admin" className={linkClass} onClick={closeMenu}>
              Admin
            </NavLink>
          )}

          {isCustomer && <NotificationBell />}

          {isAuthenticated ? (
            <span className="nav-user">
              <span className="nav-username">{user?.name}</span>
              <button type="button" className="btn btn-secondary" onClick={handleLogout}>
                Logout
              </button>
            </span>
          ) : (
            <>
              <NavLink to="/login" className={linkClass} onClick={closeMenu}>
                Login
              </NavLink>
              <Link to="/register" className="signup-button" onClick={closeMenu}>
                Sign Up
              </Link>
            </>
          )}
        </nav>
      </div>
    </header>
  )
}

export default Navbar
