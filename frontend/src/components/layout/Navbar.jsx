import { useState, useEffect } from 'react';
import { Link, useNavigate, useLocation } from 'react-router-dom';
import { ShoppingCart, Search, User, Menu, X, Zap, LogOut, Package, LayoutDashboard } from 'lucide-react';
import { useAuthStore, useCartStore, useUIStore } from '../../store';
import toast from 'react-hot-toast';
import styles from './Navbar.module.css';

export default function Navbar() {
  const [scrolled, setScrolled] = useState(false);
  const [searchQuery, setSearchQuery] = useState('');
  const [searchOpen, setSearchOpen] = useState(false);
  const [menuOpen, setMenuOpen] = useState(false);
  const { user, isAuthenticated, logout } = useAuthStore();
  const { cart, fetchCart } = useCartStore();
  const { toggleCart } = useUIStore();
  const navigate = useNavigate();
  const location = useLocation();

  useEffect(() => {
    const onScroll = () => setScrolled(window.scrollY > 20);
    window.addEventListener('scroll', onScroll);
    return () => window.removeEventListener('scroll', onScroll);
  }, []);

  useEffect(() => { setMenuOpen(false); }, [location.pathname]);

  const handleSearch = (e) => {
    e.preventDefault();
    if (searchQuery.trim()) {
      navigate(`/products?search=${encodeURIComponent(searchQuery.trim())}`);
      setSearchOpen(false);
      setSearchQuery('');
    }
  };

  const handleLogout = () => {
    logout();
    toast.success('Logged out successfully');
    navigate('/');
  };

  return (
    <>
      <nav className={`${styles.navbar} ${scrolled ? styles.scrolled : ''}`}>
        <div className={styles.inner}>
          <Link to="/" className={styles.logo}>
            <div className={styles.logoIcon}><Zap size={16} fill="white" /></div>
            Shop<span className={styles.logoAccent}>Wave</span>
          </Link>

          <div className={styles.links}>
            {[['/', 'Home'], ['/products', 'Shop'], ['/products?category=1', 'Electronics'], ['/products?category=2', 'Fashion']].map(([to, label]) => (
              <Link key={to} to={to} className={`${styles.link} ${location.pathname === to.split('?')[0] ? styles.active : ''}`}>{label}</Link>
            ))}
          </div>

          <div className={styles.actions}>
            <button className={styles.iconBtn} onClick={() => setSearchOpen(s => !s)}><Search size={19} /></button>

            {isAuthenticated ? (
              <>
                <button className={styles.cartBtn} onClick={toggleCart}>
                  <ShoppingCart size={19} />
                  {cart?.totalItems > 0 && <span className={styles.cartBadge}>{cart.totalItems}</span>}
                </button>
                <div className={styles.userMenu}>
                  <button className={styles.userBtn}>
                    <div className={styles.avatar}>{user?.name?.[0]?.toUpperCase()}</div>
                    <span className={styles.userName}>{user?.name?.split(' ')[0]}</span>
                  </button>
                  <div className={styles.dropdown}>
                    <Link to="/profile" className={styles.dropItem}><User size={14}/>Profile</Link>
                    <Link to="/orders" className={styles.dropItem}><Package size={14}/>My Orders</Link>
                    {user?.role === 'ADMIN' && <Link to="/admin" className={styles.dropItem}><LayoutDashboard size={14}/>Admin Panel</Link>}
                    <div className={styles.dropDivider} />
                    <button onClick={handleLogout} className={`${styles.dropItem} ${styles.dropLogout}`}><LogOut size={14}/>Logout</button>
                  </div>
                </div>
              </>
            ) : (
              <>
                <Link to="/login" className="btn btn-ghost btn-sm">Login</Link>
                <Link to="/register" className="btn btn-primary btn-sm">Sign Up</Link>
              </>
            )}
            <button className={styles.menuBtn} onClick={() => setMenuOpen(m => !m)}>
              {menuOpen ? <X size={21} /> : <Menu size={21} />}
            </button>
          </div>
        </div>

        {searchOpen && (
          <div className={styles.searchBar}>
            <form onSubmit={handleSearch} className={styles.searchForm}>
              <Search size={17} className={styles.searchIcon} />
              <input className={styles.searchInput} placeholder="Search products, brands..." value={searchQuery}
                onChange={e => setSearchQuery(e.target.value)} autoFocus />
              <button type="button" onClick={() => setSearchOpen(false)} className={styles.searchClose}><X size={17} /></button>
            </form>
          </div>
        )}

        {menuOpen && (
          <div className={styles.mobileMenu}>
            {[['/', 'Home'], ['/products', 'Shop'], ['/products?category=1', 'Electronics'], ['/products?category=2', 'Fashion']].map(([to, label]) => (
              <Link key={to} to={to} className={styles.mobileLink}>{label}</Link>
            ))}
            {isAuthenticated ? (
              <>
                <Link to="/orders" className={styles.mobileLink}>My Orders</Link>
                <Link to="/profile" className={styles.mobileLink}>Profile</Link>
                {user?.role === 'ADMIN' && <Link to="/admin" className={styles.mobileLink}>Admin Panel</Link>}
                <button onClick={handleLogout} className={styles.mobileLinkBtn}>Logout</button>
              </>
            ) : (
              <div style={{display:'flex',flexDirection:'column',gap:10,padding:'8px 0'}}>
                <Link to="/login" className="btn btn-secondary" style={{justifyContent:'center'}}>Login</Link>
                <Link to="/register" className="btn btn-primary" style={{justifyContent:'center'}}>Sign Up</Link>
              </div>
            )}
          </div>
        )}
      </nav>
      <div style={{height:'70px'}} />
    </>
  );
}
