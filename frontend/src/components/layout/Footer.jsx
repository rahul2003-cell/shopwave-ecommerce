import { Link } from 'react-router-dom';
import { Zap, GitBranch, ExternalLink, Globe, Mail, Phone, MapPin } from 'lucide-react';
import styles from './Footer.module.css';

export default function Footer() {
  return (
    <footer className={styles.footer}>
      <div className={styles.grid}>
        <div className={styles.brand}>
          <Link to="/" className={styles.logo}>
            <div className={styles.logoIcon}><Zap size={15} fill="white" /></div>
            Shop<span>Wave</span>
          </Link>
          <p>Your ultimate destination for premium products. Quality, speed, and trust — delivered.</p>
          <div className={styles.socials}>
            <a href="https://github.com" target="_blank" rel="noreferrer" className={styles.social}><GitBranch size={17} /></a>
            <a href="https://twitter.com" target="_blank" rel="noreferrer" className={styles.social}><ExternalLink size={17} /></a>
            <a href="https://linkedin.com" target="_blank" rel="noreferrer" className={styles.social}><Globe size={17} /></a>
          </div>
        </div>
        <div className={styles.col}>
          <h4>Shop</h4>
          <Link to="/products">All Products</Link>
          <Link to="/products?category=1">Electronics</Link>
          <Link to="/products?category=2">Fashion</Link>
          <Link to="/products?category=3">Home & Living</Link>
          <Link to="/products?category=4">Sports</Link>
        </div>
        <div className={styles.col}>
          <h4>Account</h4>
          <Link to="/login">Login</Link>
          <Link to="/register">Sign Up</Link>
          <Link to="/orders">My Orders</Link>
          <Link to="/profile">Profile</Link>
        </div>
        <div className={styles.col}>
          <h4>Contact</h4>
          <a href="mailto:support@shopwave.com" className={styles.contact}><Mail size={14}/>support@shopwave.com</a>
          <a href="tel:+911800000000" className={styles.contact}><Phone size={14}/>1800-000-0000</a>
          <span className={styles.contact}><MapPin size={14}/>Hyderabad, India</span>
        </div>
      </div>
      <div className={styles.bottom}>
        <span>© 2024 ShopWave. All rights reserved.</span>
        <div className={styles.badges}>
          <span className={styles.tech}>Spring Boot</span>
          <span className={styles.tech}>React</span>
          <span className={styles.tech}>Razorpay</span>
          <span className={styles.tech}>JWT</span>
        </div>
      </div>
    </footer>
  );
}
