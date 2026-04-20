import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { ArrowRight, Zap, ShieldCheck, Truck, RefreshCw, Star, TrendingUp, ChevronRight } from 'lucide-react';
import { productApi, categoryApi } from '../api';
import ProductCard from '../components/product/ProductCard';
import styles from './Home.module.css';

const HERO_WORDS = ['Electronics', 'Fashion', 'Lifestyle', 'Gadgets'];

export default function Home() {
  const [featured, setFeatured] = useState([]);
  const [newArrivals, setNewArrivals] = useState([]);
  const [categories, setCategories] = useState([]);
  const [loading, setLoading] = useState(true);
  const [heroWord, setHeroWord] = useState(0);
  const navigate = useNavigate();

  useEffect(() => {
    const load = async () => {
      try {
        const [feat, newArr, cats] = await Promise.all([
          productApi.featured(), productApi.newArrivals(), categoryApi.getAll()
        ]);
        setFeatured(feat.data || []);
        setNewArrivals(newArr.data || []);
        setCategories(cats.data || []);
      } finally { setLoading(false); }
    };
    load();
  }, []);

  useEffect(() => {
    const t = setInterval(() => setHeroWord(w => (w + 1) % HERO_WORDS.length), 2500);
    return () => clearInterval(t);
  }, []);

  const Skel = () => (
    <div className={styles.skel}>
      <div className="skeleton" style={{aspectRatio:'1',borderRadius:16}} />
      <div style={{padding:16,display:'flex',flexDirection:'column',gap:10}}>
        <div className="skeleton" style={{height:12,width:'50%'}} />
        <div className="skeleton" style={{height:16}} />
        <div className="skeleton" style={{height:14,width:'60%'}} />
        <div className="skeleton" style={{height:38,borderRadius:10}} />
      </div>
    </div>
  );

  const features = [
    { icon: <Truck size={22}/>, title: 'Free Shipping', desc: 'On orders above ₹499' },
    { icon: <ShieldCheck size={22}/>, title: 'Secure Payment', desc: 'Razorpay encrypted' },
    { icon: <RefreshCw size={22}/>, title: 'Easy Returns', desc: '7-day hassle-free' },
    { icon: <Star size={22}/>, title: 'Top Quality', desc: 'Verified products' },
  ];

  return (
    <div className={styles.page}>
      {/* Hero */}
      <section className={styles.hero}>
        <div className={styles.heroBg}>
          <div className={styles.orb1} />
          <div className={styles.orb2} />
          <div className={styles.grid3d} />
        </div>
        <div className={styles.heroContent}>
          <div className={styles.heroBadge}><Zap size={13} fill="white"/>Premium Shopping</div>
          <h1 className={styles.heroTitle}>
            Discover the Best<br/>
            <span className={styles.heroWord}>{HERO_WORDS[heroWord]}</span>
          </h1>
          <p className={styles.heroSub}>
            Shop from 10,000+ products across top brands. Fast delivery, secure payments, best prices — guaranteed.
          </p>
          <div className={styles.heroCta}>
            <Link to="/products" className="btn btn-primary btn-lg">
              Shop Now <ArrowRight size={18}/>
            </Link>
            <Link to="/products?featured=true" className="btn btn-secondary btn-lg">
              Featured Deals
            </Link>
          </div>
          <div className={styles.heroStats}>
            {[['10K+','Products'],['50K+','Customers'],['4.9★','Rating']].map(([n,l]) => (
              <div key={l} className={styles.stat}><span className={styles.statNum}>{n}</span><span>{l}</span></div>
            ))}
          </div>
        </div>
        <div className={styles.heroVisual}>
          <div className={styles.heroCard}>
            <img src="https://images.unsplash.com/photo-1498049794561-7780e7231661?w=500" alt="hero" className={styles.heroImg}/>
            <div className={styles.floatCard1}><TrendingUp size={14}/>Sales up 40%</div>
            <div className={styles.floatCard2}>
              <div className={styles.ratingDot}/>
              <span>4.9/5 Rating</span>
            </div>
          </div>
        </div>
      </section>

      {/* Features Strip */}
      <section className={styles.featuresStrip}>
        <div className="container">
          <div className={styles.featuresGrid}>
            {features.map(f => (
              <div key={f.title} className={styles.feature}>
                <div className={styles.featureIcon}>{f.icon}</div>
                <div><p className={styles.featureTitle}>{f.title}</p><p className={styles.featureSub}>{f.desc}</p></div>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* Categories */}
      <section className="section">
        <div className="container">
          <div className={styles.sectionHead}>
            <div>
              <p className="section-label">Browse by</p>
              <h2 className="section-title">Shop Categories</h2>
            </div>
            <Link to="/products" className={`btn btn-secondary btn-sm ${styles.viewAll}`}>View All <ChevronRight size={14}/></Link>
          </div>
          <div className={styles.catGrid}>
            {categories.slice(0,5).map((cat, i) => (
              <Link to={`/products?categoryId=${cat.id}`} key={cat.id} className={styles.catCard}
                style={{animationDelay:`${i*0.1}s`}}>
                <div className={styles.catImg}>
                  {cat.imageUrl ? <img src={cat.imageUrl} alt={cat.name}/> : <Zap size={28}/>}
                  <div className={styles.catOverlay}/>
                </div>
                <div className={styles.catInfo}>
                  <h3>{cat.name}</h3>
                  <span>{cat.description?.slice(0,30) || 'Explore'}</span>
                </div>
                <div className={styles.catArrow}><ChevronRight size={16}/></div>
              </Link>
            ))}
          </div>
        </div>
      </section>

      {/* Featured Products */}
      <section className="section" style={{paddingTop:0}}>
        <div className="container">
          <div className={styles.sectionHead}>
            <div>
              <p className="section-label">Hand-picked for you</p>
              <h2 className="section-title">Featured Products</h2>
            </div>
            <Link to="/products?featured=true" className={`btn btn-secondary btn-sm ${styles.viewAll}`}>View All <ChevronRight size={14}/></Link>
          </div>
          <div className={styles.productGrid}>
            {loading ? Array(4).fill(0).map((_,i)=><Skel key={i}/>) :
              featured.slice(0,8).map(p => <ProductCard key={p.id} product={p}/>)}
          </div>
        </div>
      </section>

      {/* Banner CTA */}
      <section className={styles.banner}>
        <div className="container">
          <div className={styles.bannerInner}>
            <div className={styles.bannerContent}>
              <h2>Free Shipping on Orders Over ₹499</h2>
              <p>Plus exclusive member discounts and early access to sales</p>
              <Link to="/register" className="btn btn-primary btn-lg">
                Join ShopWave Free <ArrowRight size={16}/>
              </Link>
            </div>
            <div className={styles.bannerBg}/>
          </div>
        </div>
      </section>

      {/* New Arrivals */}
      <section className="section">
        <div className="container">
          <div className={styles.sectionHead}>
            <div>
              <p className="section-label">Just landed</p>
              <h2 className="section-title">New Arrivals</h2>
            </div>
            <Link to="/products?sort=newest" className={`btn btn-secondary btn-sm ${styles.viewAll}`}>View All <ChevronRight size={14}/></Link>
          </div>
          <div className={styles.productGrid}>
            {loading ? Array(4).fill(0).map((_,i)=><Skel key={i}/>) :
              newArrivals.slice(0,8).map(p => <ProductCard key={p.id} product={p}/>)}
          </div>
        </div>
      </section>
    </div>
  );
}
