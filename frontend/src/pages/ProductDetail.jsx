import { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { ShoppingCart, Heart, Star, Truck, Shield, RefreshCw, Minus, Plus, ChevronRight } from 'lucide-react';
import { productApi, reviewApi } from '../api';
import { useCartStore, useAuthStore } from '../store';
import ProductCard from '../components/product/ProductCard';
import toast from 'react-hot-toast';
import styles from './ProductDetail.module.css';

export default function ProductDetail() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [product, setProduct] = useState(null);
  const [related, setRelated] = useState([]);
  const [reviews, setReviews] = useState([]);
  const [loading, setLoading] = useState(true);
  const [qty, setQty] = useState(1);
  const [mainImg, setMainImg] = useState(0);
  const [adding, setAdding] = useState(false);
  const [tab, setTab] = useState('description');
  const [reviewForm, setReviewForm] = useState({ rating: 5, title: '', comment: '' });
  const { addItem } = useCartStore();
  const { isAuthenticated } = useAuthStore();

  useEffect(() => {
    const load = async () => {
      setLoading(true);
      try {
        const [pRes, rRes] = await Promise.all([productApi.getById(id), reviewApi.getByProduct(id)]);
        setProduct(pRes.data);
        setReviews(rRes.data || []);
        if (pRes.data?.categoryId) {
          const rel = await productApi.byCategory(pRes.data.categoryId, { size: 4 });
          setRelated((rel.data?.content || []).filter(p => p.id != id).slice(0, 4));
        }
      } finally { setLoading(false); }
    };
    load();
    window.scrollTo(0,0);
  }, [id]);

  const handleAddToCart = async () => {
    if (!isAuthenticated) { toast.error('Please login first'); navigate('/login'); return; }
    setAdding(true);
    try {
      await addItem(product.id, qty);
      toast.success('Added to cart!');
    } catch { toast.error('Failed to add'); }
    finally { setAdding(false); }
  };

  const handleReview = async (e) => {
    e.preventDefault();
    if (!isAuthenticated) { toast.error('Please login to review'); return; }
    try {
      await reviewApi.add(id, reviewForm);
      toast.success('Review added!');
      const rRes = await reviewApi.getByProduct(id);
      setReviews(rRes.data || []);
    } catch (err) { toast.error(err?.message || 'Failed to add review'); }
  };

  const formatPrice = p => `₹${Number(p).toLocaleString('en-IN')}`;

  if (loading) return (
    <div className="container" style={{padding:'60px 24px'}}>
      <div style={{display:'grid',gridTemplateColumns:'1fr 1fr',gap:48}}>
        <div className="skeleton" style={{aspectRatio:'1',borderRadius:20}}/>
        <div style={{display:'flex',flexDirection:'column',gap:16}}>
          {[100,60,80,40,60,120].map((w,i)=><div key={i} className="skeleton" style={{height:20,width:`${w}%`,borderRadius:8}}/>)}
        </div>
      </div>
    </div>
  );

  if (!product) return <div className="container" style={{padding:80,textAlign:'center'}}><h2>Product not found</h2></div>;

  const imgs = product.images?.length ? product.images : [`https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=600`];
  const discount = Math.round(product.discountPercentage || 0);

  return (
    <div className={styles.page}>
      <div className="container">
        {/* Breadcrumb */}
        <div className={styles.breadcrumb}>
          <span onClick={() => navigate('/')} style={{cursor:'pointer',color:'var(--text-muted)'}}>Home</span>
          <ChevronRight size={14} style={{color:'var(--text-muted)'}}/>
          <span onClick={() => navigate('/products')} style={{cursor:'pointer',color:'var(--text-muted)'}}>Products</span>
          <ChevronRight size={14} style={{color:'var(--text-muted)'}}/>
          <span style={{color:'var(--text-primary)'}}>{product.name}</span>
        </div>

        {/* Product Grid */}
        <div className={styles.grid}>
          {/* Images */}
          <div className={styles.images}>
            <div className={styles.mainImg}>
              <img src={imgs[mainImg]} alt={product.name}/>
              {discount > 0 && <span className={styles.discBadge}>-{discount}%</span>}
            </div>
            {imgs.length > 1 && (
              <div className={styles.thumbs}>
                {imgs.map((img, i) => (
                  <button key={i} className={`${styles.thumb} ${mainImg === i ? styles.thumbActive : ''}`} onClick={() => setMainImg(i)}>
                    <img src={img} alt={`${i+1}`}/>
                  </button>
                ))}
              </div>
            )}
          </div>

          {/* Info */}
          <div className={styles.info}>
            <div className={styles.category}>{product.categoryName}</div>
            <h1 className={styles.name}>{product.name}</h1>

            <div className={styles.rating}>
              <div className="stars">
                {[1,2,3,4,5].map(s => (
                  <Star key={s} size={16} fill={s <= Math.round(product.averageRating||0) ? 'currentColor' : 'none'}/>
                ))}
              </div>
              <span className={styles.ratingVal}>{product.averageRating?.toFixed(1) || 'New'}</span>
              <span className={styles.ratingCount}>({product.totalReviews || 0} reviews)</span>
            </div>

            <div className={styles.price}>
              <span className={styles.currentPrice}>{formatPrice(product.price)}</span>
              {product.originalPrice > product.price && (
                <>
                  <span className={styles.origPrice}>{formatPrice(product.originalPrice)}</span>
                  <span className={styles.saveTag}>Save {discount}%</span>
                </>
              )}
            </div>

            <p className={styles.desc}>{product.description}</p>

            <div className={styles.stock}>
              {product.stock > 10 ? <span className={styles.inStock}>✓ In Stock ({product.stock} available)</span>
                : product.stock > 0 ? <span className={styles.lowStock}>⚠ Only {product.stock} left!</span>
                : <span className={styles.outStock}>✗ Out of Stock</span>}
            </div>

            {product.brand && <div className={styles.meta}><span>Brand:</span><strong>{product.brand}</strong></div>}
            {product.sku && <div className={styles.meta}><span>SKU:</span><strong>{product.sku}</strong></div>}

            <div className={styles.qtyRow}>
              <div className={styles.qty}>
                <button onClick={() => setQty(q => Math.max(1, q-1))}><Minus size={15}/></button>
                <span>{qty}</span>
                <button onClick={() => setQty(q => Math.min(product.stock, q+1))}><Plus size={15}/></button>
              </div>
              <button className={`btn btn-primary btn-lg ${styles.addBtn}`}
                onClick={handleAddToCart} disabled={adding || product.stock === 0}>
                {adding ? <span className="spinner-sm" style={{borderColor:'rgba(255,255,255,0.3)',borderTopColor:'#fff'}}/> : <ShoppingCart size={18}/>}
                {adding ? 'Adding...' : 'Add to Cart'}
              </button>
              <button className={styles.wishBtn}><Heart size={18}/></button>
            </div>

            <div className={styles.perks}>
              {[
                [<Truck size={15}/>, 'Free shipping on orders over ₹499'],
                [<Shield size={15}/>, '100% authentic products'],
                [<RefreshCw size={15}/>, '7-day easy returns'],
              ].map(([icon, text], i) => (
                <div key={i} className={styles.perk}>{icon}<span>{text}</span></div>
              ))}
            </div>
          </div>
        </div>

        {/* Tabs */}
        <div className={styles.tabs}>
          <div className={styles.tabList}>
            {['description','reviews'].map(t => (
              <button key={t} className={`${styles.tabBtn} ${tab===t?styles.tabActive:''}`} onClick={() => setTab(t)}>
                {t === 'reviews' ? `Reviews (${reviews.length})` : 'Description'}
              </button>
            ))}
          </div>
          <div className={styles.tabContent}>
            {tab === 'description' ? (
              <div className={styles.descText}>{product.description || 'No description available.'}</div>
            ) : (
              <div className={styles.reviewsSection}>
                {reviews.length === 0 ? <p style={{color:'var(--text-secondary)'}}>No reviews yet. Be the first!</p> :
                  reviews.map(r => (
                    <div key={r.id} className={styles.review}>
                      <div className={styles.reviewHeader}>
                        <div className={styles.reviewAvatar}>{r.user?.name?.[0]?.toUpperCase()}</div>
                        <div>
                          <div className={styles.reviewName}>{r.user?.name}</div>
                          <div className="stars">{[1,2,3,4,5].map(s=><Star key={s} size={12} fill={s<=r.rating?'currentColor':'none'}/>)}</div>
                        </div>
                        <span className={styles.reviewDate}>{new Date(r.createdAt).toLocaleDateString()}</span>
                      </div>
                      {r.title && <strong style={{fontSize:14}}>{r.title}</strong>}
                      <p className={styles.reviewText}>{r.comment}</p>
                    </div>
                  ))
                }
                {isAuthenticated && (
                  <form onSubmit={handleReview} className={styles.reviewForm}>
                    <h4>Write a Review</h4>
                    <div className={styles.starSelect}>
                      {[1,2,3,4,5].map(s => (
                        <button type="button" key={s} onClick={() => setReviewForm(f=>({...f,rating:s}))}>
                          <Star size={22} fill={s<=reviewForm.rating?'#FFB800':'none'} color={s<=reviewForm.rating?'#FFB800':'var(--text-muted)'}/>
                        </button>
                      ))}
                    </div>
                    <input className="input" placeholder="Review title" value={reviewForm.title}
                      onChange={e=>setReviewForm(f=>({...f,title:e.target.value}))} style={{marginBottom:10}}/>
                    <textarea className="input" rows={3} placeholder="Share your experience..." value={reviewForm.comment}
                      onChange={e=>setReviewForm(f=>({...f,comment:e.target.value}))} style={{resize:'vertical',marginBottom:10}}/>
                    <button type="submit" className="btn btn-primary">Submit Review</button>
                  </form>
                )}
              </div>
            )}
          </div>
        </div>

        {/* Related */}
        {related.length > 0 && (
          <section className="section" style={{paddingTop:40}}>
            <h2 className="section-title" style={{marginBottom:24}}>Related Products</h2>
            <div style={{display:'grid',gridTemplateColumns:'repeat(4,1fr)',gap:20}}>
              {related.map(p => <ProductCard key={p.id} product={p}/>)}
            </div>
          </section>
        )}
      </div>
    </div>
  );
}
