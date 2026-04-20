import { useState, useEffect } from 'react';
import { ShoppingBag, Search, ChevronDown } from 'lucide-react';
import { orderApi } from '../../api';
import toast from 'react-hot-toast';
import styles from './Admin.module.css';

const ORDER_STATUSES = ['PENDING','CONFIRMED','PROCESSING','SHIPPED','OUT_FOR_DELIVERY','DELIVERED','CANCELLED'];
const STATUS_COLORS = { PENDING:'warning', CONFIRMED:'info', PROCESSING:'info', SHIPPED:'info', OUT_FOR_DELIVERY:'info', DELIVERED:'success', CANCELLED:'error', RETURNED:'error' };

export default function AdminOrders() {
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState('');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [updating, setUpdating] = useState(null);

  const load = async () => {
    setLoading(true);
    const res = await orderApi.getAllAdmin({ page, size: 15 });
    setOrders(res.data?.content || []);
    setTotalPages(res.data?.totalPages || 0);
    setLoading(false);
  };

  useEffect(() => { load(); }, [page]);

  const handleStatusChange = async (orderId, status) => {
    setUpdating(orderId);
    try {
      await orderApi.updateStatus(orderId, status);
      toast.success('Order status updated');
      load();
    } catch { toast.error('Failed to update status'); }
    finally { setUpdating(null); }
  };

  const fmt = p => `₹${Number(p||0).toLocaleString('en-IN')}`;
  const filtered = orders.filter(o =>
    o.orderNumber?.toLowerCase().includes(search.toLowerCase()) ||
    o.user?.name?.toLowerCase().includes(search.toLowerCase())
  );

  return (
    <div className={styles.page}>
      <div className="container">
        <div className={styles.header}>
          <div>
            <div className={styles.headerLabel}><ShoppingBag size={14}/>Admin Panel</div>
            <h1 className={styles.title}>Orders</h1>
          </div>
        </div>

        <div className={styles.toolbar}>
          <div className={styles.searchWrap}>
            <Search size={16} className={styles.searchIcon}/>
            <input className={`input ${styles.searchInput}`} placeholder="Search by order # or customer..." value={search} onChange={e=>setSearch(e.target.value)}/>
          </div>
          <span style={{fontSize:13,color:'var(--text-secondary)',marginLeft:'auto'}}>{filtered.length} orders</span>
        </div>

        <div className={styles.section}>
          <div className={styles.table}>
            <div className={styles.tableHead} style={{gridTemplateColumns:'1.5fr 1fr 1fr 1fr 1.5fr'}}>
              <span>Order</span><span>Customer</span><span>Amount</span><span>Payment</span><span>Status</span>
            </div>
            {loading ? Array(8).fill(0).map((_,i)=>(
              <div key={i} className="skeleton" style={{height:60,borderRadius:0,margin:'1px 0'}}/>
            )) : filtered.map(order => (
              <div key={order.id} className={styles.tableRow} style={{gridTemplateColumns:'1.5fr 1fr 1fr 1fr 1.5fr'}}>
                <div>
                  <div className={styles.orderNum}>#{order.orderNumber}</div>
                  <div style={{fontSize:12,color:'var(--text-muted)'}}>{new Date(order.createdAt).toLocaleDateString('en-IN')}</div>
                </div>
                <span style={{fontSize:14}}>{order.user?.name || '—'}</span>
                <span className={styles.amount}>{fmt(order.total)}</span>
                <span className={`badge badge-${order.paymentStatus==='PAID'?'success':'warning'}`}>{order.paymentStatus}</span>
                <div style={{position:'relative'}}>
                  <select
                    className="input"
                    style={{padding:'6px 28px 6px 10px',fontSize:12,appearance:'none',cursor:'pointer'}}
                    value={order.status}
                    onChange={e => handleStatusChange(order.id, e.target.value)}
                    disabled={updating === order.id}
                  >
                    {ORDER_STATUSES.map(s => <option key={s} value={s}>{s}</option>)}
                  </select>
                  <ChevronDown size={12} style={{position:'absolute',right:8,top:'50%',transform:'translateY(-50%)',pointerEvents:'none',color:'var(--text-muted)'}}/>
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
    </div>
  );
}
