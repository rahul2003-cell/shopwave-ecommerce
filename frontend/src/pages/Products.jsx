import { useState, useEffect, useCallback } from 'react';
import { useSearchParams } from 'react-router-dom';
import { Search, SlidersHorizontal, X, ChevronDown } from 'lucide-react';
import { productApi, categoryApi } from '../api';
import ProductCard from '../components/product/ProductCard';
import styles from './Products.module.css';

const SORT_OPTIONS = [
  { value: 'createdAt,desc', label: 'Newest First' },
  { value: 'price,asc', label: 'Price: Low to High' },
  { value: 'price,desc', label: 'Price: High to Low' },
  { value: 'averageRating,desc', label: 'Top Rated' },
];

export default function Products() {
  const [searchParams, setSearchParams] = useSearchParams();
  const [products, setProducts] = useState([]);
  const [categories, setCategories] = useState([]);
  const [loading, setLoading] = useState(true);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [filtersOpen, setFiltersOpen] = useState(false);
  const [sort, setSort] = useState('createdAt,desc');
  const [filters, setFilters] = useState({
    categoryId: searchParams.get('categoryId') || '',
    minPrice: '', maxPrice: '', keyword: searchParams.get('search') || '',
  });

  useEffect(() => {
    categoryApi.getAll().then(r => setCategories(r.data || []));
  }, []);

  const loadProducts = useCallback(async () => {
    setLoading(true);
    try {
      const [sortBy, order] = sort.split(',');
      let res;
      if (filters.keyword) {
        res = await productApi.search({ keyword: filters.keyword, page, size: 12 });
      } else if (filters.categoryId) {
        res = await productApi.byCategory(filters.categoryId, { page, size: 12 });
      } else {
        res = await productApi.getAll({ page, size: 12, sortBy, order });
      }
      setProducts(res.data?.content || []);
      setTotalPages(res.data?.totalPages || 0);
    } finally { setLoading(false); }
  }, [filters, sort, page]);

  useEffect(() => { loadProducts(); }, [loadProducts]);

  const Skel = () => (
    <div style={{borderRadius:16,overflow:'hidden',background:'var(--card)',border:'1px solid var(--border)'}}>
      <div className="skeleton" style={{aspectRatio:'1'}}/>
      <div style={{padding:16,display:'flex',flexDirection:'column',gap:10}}>
        <div className="skeleton" style={{height:11,width:'40%'}}/>
        <div className="skeleton" style={{height:16}}/>
        <div className="skeleton" style={{height:13,width:'55%'}}/>
        <div className="skeleton" style={{height:36,borderRadius:10}}/>
      </div>
    </div>
  );

  return (
    <div className={styles.page}>
      {/* Header */}
      <div className={styles.pageHeader}>
        <div className="container">
          <h1 className={styles.pageTitle}>All Products</h1>
          <p className={styles.pageSubtitle}>Discover our curated collection</p>
        </div>
      </div>

      <div className="container">
        <div className={styles.layout}>
          {/* Sidebar */}
          <aside className={`${styles.sidebar} ${filtersOpen ? styles.sidebarOpen : ''}`}>
            <div className={styles.sidebarHeader}>
              <h3>Filters</h3>
              <button className={styles.closeFilters} onClick={() => setFiltersOpen(false)}><X size={18}/></button>
            </div>

            {/* Search */}
            <div className={styles.filterSection}>
              <h4>Search</h4>
              <div style={{position:'relative'}}>
                <Search size={15} style={{position:'absolute',left:12,top:'50%',transform:'translateY(-50%)',color:'var(--text-muted)'}}/>
                <input className="input" style={{paddingLeft:38}} placeholder="Search products..." value={filters.keyword}
                  onChange={e => setFilters(f => ({...f, keyword: e.target.value}))} />
              </div>
            </div>

            {/* Categories */}
            <div className={styles.filterSection}>
              <h4>Category</h4>
              <div className={styles.catList}>
                <button className={`${styles.catItem} ${!filters.categoryId ? styles.catActive : ''}`}
                  onClick={() => setFilters(f => ({...f, categoryId: ''}))}>All Categories</button>
                {categories.map(c => (
                  <button key={c.id}
                    className={`${styles.catItem} ${filters.categoryId == c.id ? styles.catActive : ''}`}
                    onClick={() => setFilters(f => ({...f, categoryId: c.id}))}>
                    {c.name}
                  </button>
                ))}
              </div>
            </div>

            {/* Price Range */}
            <div className={styles.filterSection}>
              <h4>Price Range</h4>
              <div className={styles.priceInputs}>
                <input className="input" type="number" placeholder="Min ₹" value={filters.minPrice}
                  onChange={e => setFilters(f => ({...f, minPrice: e.target.value}))}/>
                <span style={{color:'var(--text-muted)'}}>—</span>
                <input className="input" type="number" placeholder="Max ₹" value={filters.maxPrice}
                  onChange={e => setFilters(f => ({...f, maxPrice: e.target.value}))}/>
              </div>
            </div>

            <button className="btn btn-primary" style={{width:'100%',justifyContent:'center'}} onClick={loadProducts}>
              Apply Filters
            </button>
            <button className="btn btn-ghost btn-sm" style={{width:'100%',justifyContent:'center',marginTop:8}}
              onClick={() => setFilters({categoryId:'',minPrice:'',maxPrice:'',keyword:''})}>
              Clear All
            </button>
          </aside>

          {/* Main */}
          <div className={styles.main}>
            <div className={styles.toolbar}>
              <button className={`btn btn-ghost btn-sm ${styles.filterToggle}`} onClick={() => setFiltersOpen(true)}>
                <SlidersHorizontal size={15}/>Filters
              </button>
              <span className={styles.count}>{loading ? '...' : `${products.length} products`}</span>
              <div className={styles.sortWrap}>
                <select className={`input ${styles.sort}`} value={sort} onChange={e => setSort(e.target.value)}>
                  {SORT_OPTIONS.map(o => <option key={o.value} value={o.value}>{o.label}</option>)}
                </select>
                <ChevronDown size={14} className={styles.sortIcon}/>
              </div>
            </div>

            {/* Active filters */}
            {(filters.categoryId || filters.keyword) && (
              <div className={styles.activeFilters}>
                {filters.keyword && (
                  <span className="tag active">"{filters.keyword}" <button onClick={() => setFilters(f=>({...f,keyword:''}))}><X size={12}/></button></span>
                )}
                {filters.categoryId && (
                  <span className="tag active">{categories.find(c=>c.id==filters.categoryId)?.name} <button onClick={() => setFilters(f=>({...f,categoryId:''}))}><X size={12}/></button></span>
                )}
              </div>
            )}

            <div className={styles.grid}>
              {loading ? Array(12).fill(0).map((_,i)=><Skel key={i}/>) :
                products.length === 0 ? (
                  <div className={styles.empty}>
                    <Search size={48} style={{color:'var(--text-muted)'}}/>
                    <h3>No products found</h3>
                    <p>Try adjusting your filters or search term</p>
                    <button className="btn btn-primary" onClick={() => setFilters({categoryId:'',minPrice:'',maxPrice:'',keyword:''})}>
                      Clear Filters
                    </button>
                  </div>
                ) : products.map(p => <ProductCard key={p.id} product={p}/>)
              }
            </div>

            {/* Pagination */}
            {totalPages > 1 && (
              <div className={styles.pagination}>
                <button className="btn btn-secondary btn-sm" disabled={page === 0} onClick={() => setPage(p => p - 1)}>← Prev</button>
                {Array.from({length: Math.min(totalPages, 7)}, (_,i) => (
                  <button key={i} className={`btn btn-sm ${page === i ? 'btn-primary' : 'btn-ghost'}`} onClick={() => setPage(i)}>{i+1}</button>
                ))}
                <button className="btn btn-secondary btn-sm" disabled={page >= totalPages-1} onClick={() => setPage(p => p + 1)}>Next →</button>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
