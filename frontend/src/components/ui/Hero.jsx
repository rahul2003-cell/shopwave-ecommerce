import { Link } from 'react-router-dom';
import { ArrowRight, Star, Package, Shield, Zap } from 'lucide-react';
import styles from './Hero.module.css';

export default function Hero() {
  return (
    <section className={styles.hero}>
      {/* Background orbs */}
      <div className={styles.bg}>
        <div className={styles.orb1} />
        <div className={styles.orb2} />
        <div className={styles.orb3} />
        <div className={styles.grid} />
      </div>

      <div className={`container ${styles.inner}`}>
        {/* Left */}
        <div className={styles.content}>
          <div className={styles.pill}>
            <Zap size={12} /> India's #1 E-Commerce Platform
          </div>
          <h1 className={styles.headline}>
            Shop the Future,<br />
            <span className="text-gradient">Delivered Today</span>
          </h1>
          <p className={styles.sub}>
            Discover 10,000+ premium products across electronics, fashion, home & more.
            Lightning-fast delivery. Hassle-free returns. Secure payments via Razorpay.
          </p>
          <div className={styles.ctas}>
            <Link to="/products" className="btn btn-primary btn-lg">
              Shop Now <ArrowRight size={18}/>
            </Link>
            <Link to="/products?sort=featured" className="btn btn-secondary btn-lg">
              View Deals
            </Link>
          </div>
          <div className={styles.stats}>
            <div className={styles.stat}><span>50K+</span><p>Happy Customers</p></div>
            <div className={styles.statDivider}/>
            <div className={styles.stat}><span>10K+</span><p>Products</p></div>
            <div className={styles.statDivider}/>
            <div className={styles.stat}><span>4.9 <Star size={14} fill="currentColor" style={{color:'#FFB800'}}/></span><p>Avg Rating</p></div>
          </div>
        </div>

        {/* Right — 3D Product Showcase */}
        <div className={styles.showcase}>
          <div className={styles.card3d}>
            <div className={styles.cardInner}>
              <div className={styles.floatingBadge}>🔥 Hot Deal</div>
              <img
                src="https://images.unsplash.com/photo-1695048133142-1a20484d2569?w=500&q=80"
                alt="iPhone 15 Pro"
                className={styles.heroProduct}
              />
              <div className={styles.productInfo}>
                <span className={styles.productLabel}>iPhone 15 Pro</span>
                <span className={styles.productPrice}>₹1,19,900</span>
              </div>
            </div>
          </div>
          {/* Floating cards */}
          <div className={`${styles.floatCard} ${styles.floatCard1}`}>
            <Package size={18} style={{color:'var(--primary)'}}/>
            <div><p>Free Shipping</p><span>Orders above ₹499</span></div>
          </div>
          <div className={`${styles.floatCard} ${styles.floatCard2}`}>
            <Shield size={18} style={{color:'var(--success)'}}/>
            <div><p>Secure Payment</p><span>Razorpay Protected</span></div>
          </div>
          <div className={`${styles.floatCard} ${styles.floatCard3}`}>
            <div className={styles.ratingPill}>
              {[1,2,3,4,5].map(s => <Star key={s} size={12} fill="#FFB800" color="#FFB800"/>)}
              <span>4.9/5 Rating</span>
            </div>
          </div>
        </div>
      </div>

      {/* Trust bar */}
      <div className={styles.trustBar}>
        <div className="container">
          <div className={styles.trustItems}>
            {[
              { icon: '🚀', title: 'Fast Delivery', sub: '2-5 business days' },
              { icon: '🔒', title: 'Secure Checkout', sub: 'SSL + Razorpay' },
              { icon: '↩️', title: 'Easy Returns', sub: '30-day returns' },
              { icon: '🎧', title: '24/7 Support', sub: 'Always here for you' },
              { icon: '✅', title: 'Genuine Products', sub: '100% authentic' },
            ].map(t => (
              <div key={t.title} className={styles.trustItem}>
                <span className={styles.trustIcon}>{t.icon}</span>
                <div><p>{t.title}</p><span>{t.sub}</span></div>
              </div>
            ))}
          </div>
        </div>
      </div>
    </section>
  );
}
