import { useState, useEffect } from 'react';
import { Plus, Search, Edit2, Trash2, Package, X } from 'lucide-react';
import { productApi, categoryApi } from '../../api';
import toast from 'react-hot-toast';
import styles from './Admin.module.css';

const EMPTY_FORM = { name:'', description:'', price:'', originalPrice:'', stock:'', brand:'', sku:'', categoryId:'', featured:false, tags:'', images:'' };

export default function AdminProducts() {
  const [products, setProducts] = useState([]);
  const [categories, setCategories] = useState([]);
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState('');
  const [showModal, setShowModal] = useState(false);
  const [editing, setEditing] = useState(null);
  const [form, setForm] = useState(EMPTY_FORM);
  const [saving, setSaving] = useState(false);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);

  const load = async () => {
    setLoading(true);
    const res = await productApi.getAll({ page, size: 15, sortBy:'createdAt', order:'desc' });
    setProducts(res.data?.content || []);
    setTotalPages(res.data?.totalPages || 0);
    setLoading(false);
  };

  useEffect(() => { load(); }, [page]);
  useEffect(() => { categoryApi.getAll().then(r => setCategories(r.data || [])); }, []);

  const set = k => e => setForm(f => ({...f, [k]: e.target.type === 'checkbox' ? e.target.checked : e.target.value}));

  const openCreate = () => { setEditing(null); setForm(EMPTY_FORM); setShowModal(true); };
  const openEdit = (p) => {
    setEditing(p);
    setForm({
      name:p.name, description:p.description||'', price:p.price, originalPrice:p.originalPrice||'',
      stock:p.stock, brand:p.brand||'', sku:p.sku||'', categoryId:p.categoryId,
      featured:p.featured, tags:p.tags||'', images:(p.images||[]).join('\n')
    });
    setShowModal(true);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSaving(true);
    try {
      const payload = { ...form, price:parseFloat(form.price), originalPrice:form.originalPrice?parseFloat(form.originalPrice):null,
        stock:parseInt(form.stock), categoryId:parseInt(form.categoryId),
        images: form.images ? form.images.split('\n').map(s=>s.trim()).filter(Boolean) : [] };
      if (editing) { await productApi.update(editing.id, payload); toast.success('Product updated'); }
      else { await productApi.create(payload); toast.success('Product created'); }
      setShowModal(false); load();
    } catch (err) { toast.error(err?.message || 'Save failed'); }
    finally { setSaving(false); }
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Delete this product?')) return;
    await productApi.delete(id);
    toast.success('Product deleted');
    load();
  };

  const fmt = p => `₹${Number(p).toLocaleString('en-IN')}`;
  const filtered = products.filter(p => p.name?.toLowerCase().includes(search.toLowerCase()) || p.brand?.toLowerCase().includes(search.toLowerCase()));

  return (
    <div className={styles.page}>
      <div className="container">
        <div className={styles.header}>
          <div>
            <div className={styles.headerLabel}><Package size={14}/>Admin Panel</div>
            <h1 className={styles.title}>Products</h1>
          </div>
        </div>

        <div className={styles.toolbar}>
          <div className={styles.searchWrap}>
            <Search size={16} className={styles.searchIcon}/>
            <input className={`input ${styles.searchInput}`} placeholder="Search products..." value={search} onChange={e=>setSearch(e.target.value)}/>
          </div>
          <div className={styles.actionBar}>
            <span style={{fontSize:13,color:'var(--text-secondary)'}}>{filtered.length} products</span>
            <button className="btn btn-primary btn-sm" onClick={openCreate}><Plus size={15}/>Add Product</button>
          </div>
        </div>

        <div className={styles.section}>
          <div className={styles.table}>
            <div className={styles.tableHead} style={{gridTemplateColumns:'3fr 1fr 1fr 1fr 100px'}}>
              <span>Product</span><span>Price</span><span>Stock</span><span>Category</span><span>Actions</span>
            </div>
            {loading ? Array(8).fill(0).map((_,i)=>(
              <div key={i} className="skeleton" style={{height:56,borderRadius:0,margin:'1px 0'}}/>
            )) : filtered.map(p => (
              <div key={p.id} className={styles.tableRow} style={{gridTemplateColumns:'3fr 1fr 1fr 1fr 100px'}}>
                <div style={{display:'flex',alignItems:'center',gap:12}}>
                  <div style={{width:40,height:40,borderRadius:8,overflow:'hidden',background:'var(--surface-2,#12121E)',flexShrink:0}}>
                    {p.images?.[0] ? <img src={p.images[0]} alt={p.name} style={{width:'100%',height:'100%',objectFit:'cover'}}/> : <Package size={16} style={{margin:'12px auto',display:'block',color:'var(--text-muted)'}}/>}
                  </div>
                  <div>
                    <div style={{fontWeight:600,fontSize:14}}>{p.name}</div>
                    <div style={{fontSize:12,color:'var(--text-muted)'}}>{p.brand}</div>
                  </div>
                </div>
                <span style={{fontWeight:600}}>{fmt(p.price)}</span>
                <span className={`badge badge-${p.stock>10?'success':p.stock>0?'warning':'error'}`}>{p.stock}</span>
                <span style={{fontSize:13,color:'var(--text-secondary)'}}>{p.categoryName}</span>
                <div style={{display:'flex',gap:6}}>
                  <button className="btn btn-ghost btn-sm btn-icon" onClick={()=>openEdit(p)}><Edit2 size={14}/></button>
                  <button className="btn btn-danger btn-sm btn-icon" onClick={()=>handleDelete(p.id)}><Trash2 size={14}/></button>
                </div>
              </div>
            ))}
          </div>
          {totalPages > 1 && (
            <div style={{display:'flex',justifyContent:'center',gap:8,marginTop:20}}>
              <button className="btn btn-secondary btn-sm" disabled={page===0} onClick={()=>setPage(p=>p-1)}>← Prev</button>
              <span style={{padding:'8px 16px',fontSize:14}}>Page {page+1} of {totalPages}</span>
              <button className="btn btn-secondary btn-sm" disabled={page>=totalPages-1} onClick={()=>setPage(p=>p+1)}>Next →</button>
            </div>
          )}
        </div>
      </div>

      {/* Modal */}
      {showModal && (
        <div className={styles.modal}>
          <div className={styles.modalOverlay} onClick={()=>setShowModal(false)}/>
          <div className={styles.modalBox}>
            <h3 className={styles.modalTitle}>{editing ? 'Edit Product' : 'Add New Product'}</h3>
            <form onSubmit={handleSubmit}>
              <div className={styles.formGrid}>
                <div className={`${styles.field} ${styles.fullWidth}`}>
                  <label>Product Name *</label>
                  <input className="input" value={form.name} onChange={set('name')} required placeholder="e.g. iPhone 15 Pro"/>
                </div>
                <div className={styles.field}>
                  <label>Price (₹) *</label>
                  <input className="input" type="number" step="0.01" value={form.price} onChange={set('price')} required placeholder="29999"/>
                </div>
                <div className={styles.field}>
                  <label>Original Price (₹)</label>
                  <input className="input" type="number" step="0.01" value={form.originalPrice} onChange={set('originalPrice')} placeholder="39999"/>
                </div>
                <div className={styles.field}>
                  <label>Stock *</label>
                  <input className="input" type="number" value={form.stock} onChange={set('stock')} required placeholder="100"/>
                </div>
                <div className={styles.field}>
                  <label>Category *</label>
                  <select className="input" value={form.categoryId} onChange={set('categoryId')} required>
                    <option value="">Select Category</option>
                    {categories.map(c=><option key={c.id} value={c.id}>{c.name}</option>)}
                  </select>
                </div>
                <div className={styles.field}>
                  <label>Brand</label>
                  <input className="input" value={form.brand} onChange={set('brand')} placeholder="Apple, Samsung…"/>
                </div>
                <div className={styles.field}>
                  <label>SKU</label>
                  <input className="input" value={form.sku} onChange={set('sku')} placeholder="APL-IP15P-256"/>
                </div>
                <div className={`${styles.field} ${styles.fullWidth}`}>
                  <label>Description</label>
                  <textarea className="input" rows={3} value={form.description} onChange={set('description')} style={{resize:'vertical'}} placeholder="Product description…"/>
                </div>
                <div className={`${styles.field} ${styles.fullWidth}`}>
                  <label>Image URLs (one per line)</label>
                  <textarea className="input" rows={3} value={form.images} onChange={set('images')} style={{resize:'vertical'}} placeholder="https://example.com/image1.jpg&#10;https://example.com/image2.jpg"/>
                </div>
                <div className={styles.field}>
                  <label>Tags</label>
                  <input className="input" value={form.tags} onChange={set('tags')} placeholder="apple,phone,iphone"/>
                </div>
                <div className={styles.field} style={{justifyContent:'center'}}>
                  <label>Featured</label>
                  <label style={{display:'flex',alignItems:'center',gap:8,cursor:'pointer',marginTop:4}}>
                    <input type="checkbox" checked={form.featured} onChange={set('featured')}/>
                    <span style={{fontSize:14}}>Mark as Featured</span>
                  </label>
                </div>
              </div>
              <div className={styles.formActions}>
                <button type="button" className="btn btn-ghost" onClick={()=>setShowModal(false)}>Cancel</button>
                <button type="submit" className="btn btn-primary" disabled={saving}>
                  {saving ? <span className="spinner-sm" style={{borderColor:'rgba(255,255,255,0.3)',borderTopColor:'#fff'}}/> : null}
                  {saving ? 'Saving…' : editing ? 'Save Changes' : 'Create Product'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
