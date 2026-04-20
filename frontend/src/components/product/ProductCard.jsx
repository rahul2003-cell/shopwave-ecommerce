import { useState } from 'react';
import { Link } from 'react-router-dom';
import { ShoppingCart, Heart, Star, Eye, Zap } from 'lucide-react';
import { useCartStore, useAuthStore } from '../../store';
import toast from 'react-hot-toast';
import styles from './ProductCard.module.css';

export default function ProductCard({ product }) {
  const [adding, setAdding] = useState(false);
  const [liked, setLiked] = useState(false);
  const { addItem } = useCartStore();
  const { isAuthenticated } = useAuthStore();

  const formatPrice = (p) => `₹${Number(p).toLocaleString('en-IN')}`;
  const discount = product.discountPercentage ? Math.round(product.discountPercentage) : 0;
  const img = product.images?.[0] || `https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=400`;

  const handleAddToCart = async (e) => {
    e.preventDefault();
    if (!isAuthenticated) { toast.error('Please login to add items to cart'); return; }
    if (product.stock === 0) { toast.error('Out of stock'); return; }
    setAdding(true);
    try {
      await addItem(product.id, 1);
      toast.success('Added to cart!');
    } catch { toast.error('Failed to add to cart'); }
    finally { setAdding(false); }
  };

  return (
    <Link to={`/products/${product.id}`} className={styles.card}>
      <div className={styles.imageWrap}>
        <img src={img} alt={product.name} className={styles.image} loading="lazy" />
        {discount > 0 && <span className={styles.discBadge}>-{discount}%</span>}
        {product.stock === 0 && <span className={styles.outBadge}>Out of Stock</span>}
        <div className={styles.actions}>
          <button className={styles.actionBtn} onClick={e => { e.preventDefault(); setLiked(l => !l); }} title="Wishlist">
            <Heart size={16} fill={liked ? 'var(--error)' : 'none'} color={liked ? 'var(--error)' : 'currentColor'} />
          </button>
          <button className={styles.actionBtn} title="Quick view" onClick={e => e.preventDefault()}>
            <Eye size={16} />
          </button>
        </div>
        {product.featured && (
          <div className={styles.featuredBadge}><Zap size={10} fill="white" />Featured</div>
        )}
      </div>
      <div className={styles.info}>
        <p className={styles.brand}>{product.brand || product.categoryName}</p>
        <h3 className={styles.name}>{product.name}</h3>
        <div className={styles.rating}>
          <div className="stars">
            {[1,2,3,4,5].map(s => (
              <Star key={s} size={12} fill={s <= Math.round(product.averageRating||0) ? 'currentColor' : 'none'} />
            ))}
          </div>
          <span className={styles.ratingCount}>({product.totalReviews || 0})</span>
        </div>
        <div className={styles.priceRow}>
          <span className={styles.price}>{formatPrice(product.price)}</span>
          {product.originalPrice && product.originalPrice > product.price && (
            <span className={styles.originalPrice}>{formatPrice(product.originalPrice)}</span>
          )}
        </div>
        <button className={styles.cartBtn} onClick={handleAddToCart} disabled={adding || product.stock === 0}>
          {adding ? <span className="spinner-sm" style={{borderColor:'rgba(255,255,255,0.3)',borderTopColor:'#fff'}} /> : <ShoppingCart size={15} />}
          {adding ? 'Adding...' : product.stock === 0 ? 'Out of Stock' : 'Add to Cart'}
        </button>
      </div>
    </Link>
  );
}
