import { Link } from 'react-router-dom'
import './Footer.css'

function Footer() {
  return (
    <footer className="footer">
      <div className="footer-container">
        <div className="footer-brand-section">
          <Link to="/" className="footer-logo">
            🍽️ Food<span>Express</span>
          </Link>
          <p>
            Bringing delicious food straight to your doorstep. Discover great restaurants and
            enjoy every bite.
          </p>
        </div>

        <div className="footer-column">
          <h3>Quick Links</h3>
          <Link to="/">Home</Link>
          <Link to="/cart">My Cart</Link>
          <Link to="/orders">My Orders</Link>
          <Link to="/register">Register</Link>
        </div>

        <div className="footer-column">
          <h3>Contact Us</h3>
          <a href="mailto:support@foodexpress.com">support@foodexpress.com</a>
          <a href="tel:+919876543210">+91 98765 43210</a>
          <span>Bengaluru, India</span>
        </div>

        <div className="footer-column">
          <h3>Follow Us</h3>
          <a href="https://www.instagram.com/" target="_blank" rel="noreferrer">
            Instagram
          </a>
          <a href="https://www.facebook.com/" target="_blank" rel="noreferrer">
            Facebook
          </a>
          <a href="https://www.linkedin.com/" target="_blank" rel="noreferrer">
            LinkedIn
          </a>
        </div>
      </div>

      <div className="footer-bottom">
        <p>© {new Date().getFullYear()} FoodExpress. All rights reserved.</p>
        <p>Made with ❤️ for food lovers.</p>
      </div>
    </footer>
  )
}

export default Footer
