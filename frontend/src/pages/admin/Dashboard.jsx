import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { Users, Package, ShoppingBag, TrendingUp, DollarSign, Clock, CheckCircle, LayoutDashboard } from 'lucide-react';
import { adminApi } from '../../api';
import styles from './Admin.module.css';

export default function AdminDashboard() {
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    adminApi.getDashboard().then(r => setStats(r.data)).finally(() => setLoading(false));
  }, []);

  const fmt = p => `₹${Number(p||0).toLocaleString('en-IN')}`;

  const statCards = stats ? [
    { icon:<DollarSign size={22}/>, label:'Total Revenue', value:fmt(stats.totalRevenue), color:'#FF6B35', change:'+12.5%' },
    { icon:<ShoppingBag size={22}/>, label:'Total Orders', value:stats.totalOrders, color:'#00D4FF', change:'+8.2%' },
    { icon:<Package size={22}/>, label:'Total Products', value:stats.totalProducts, color:'#00D68F', change:'+3.1%' },
    { icon:<Users size={22}/>, label:'Total Users', value:stats.totalUsers, color:'#FFB800', change:'+15.4%' },
    { icon:<Clock size={22}/>, label:'Pending Orders', value:stats.pendingOrders, color:'#FF4D6D', change:'' },
    { icon:<CheckCircle size={22}/>, label:'Delivered Orders', value:stats.deliveredOrders, color:'#00D68F', change:'' },
  ] : [];

  const STATUS_COLORS = { PENDING:'warning', CONFIRMED:'info', PROCESSING:'info', SHIPPED:'info', DELIVERED:'success', CANCELLED:'error' };

  return (
    <div className={styles.page}>
      <div className="container">
        <div className={styles.header}>
          <div>
            <div className={styles.headerLabel}><LayoutDashboard size={14}/>Admin Panel</div>
            <h1 className={styles.title}>Dashboard</h1>
          </div>
          <div className={styles.headerActions}>
            <Link to="/admin/products" className="btn btn-primary btn-sm">Manage Products</Link>
            <Link to="/admin/orders" className="btn btn-secondary btn-sm">Manage Orders</Link>
          </div>
        </div>

        {/* Stats Grid */}
        <div className={styles.statsGrid}>
          {loading ? Array(6).fill(0).map((_,i) => (
            <div key={i} className="skeleton" style={{height:120,borderRadius:16}}/>
          )) : statCards.map(s => (
            <div key={s.label} className={styles.statCard}>
              <div className={styles.statIcon} style={{background:`${s.color}18`, color:s.color}}>{s.icon}</div>
              <div className={styles.statInfo}>
                <span className={styles.statLabel}>{s.label}</span>
                <span className={styles.statValue}>{s.value}</span>
              </div>
              {s.change && <span className={styles.statChange} style={{color:'var(--success)'}}>{s.change}</span>}
            </div>
          ))}
        </div>

        {/* Recent Orders */}
        <div className={styles.section}>
          <div className={styles.sectionHead}>
            <h2>Recent Orders</h2>
            <Link to="/admin/orders" className="btn btn-ghost btn-sm">View All</Link>
          </div>
          {loading ? <div className="skeleton" style={{height:200,borderRadius:16}}/> : (
            <div className={styles.table}>
              <div className={styles.tableHead}>
                <span>Order #</span><span>Customer</span><span>Amount</span><span>Status</span>
              </div>
              {stats?.recentOrders?.map(order => (
                <div key={order.id} className={styles.tableRow}>
                  <span className={styles.orderNum}>#{order.orderNumber}</span>
                  <span>{order.customerName}</span>
                  <span className={styles.amount}>{fmt(order.total)}</span>
                  <span className={`badge badge-${STATUS_COLORS[order.status]||'info'}`}>{order.status}</span>
                </div>
              ))}
            </div>
          )}
        </div>

        {/* Quick Links */}
        <div className={styles.quickLinks}>
          {[
            { to:'/admin/products', icon:<Package size={24}/>, title:'Product Management', desc:'Add, edit, delete products and manage inventory' },
            { to:'/admin/orders', icon:<ShoppingBag size={24}/>, title:'Order Management', desc:'View and update order statuses, process returns' },
            { to:'/admin/users', icon:<Users size={24}/>, title:'User Management', desc:'Manage customers, roles and account status' },
          ].map(l => (
            <Link key={l.to} to={l.to} className={styles.quickCard}>
              <div className={styles.quickIcon}>{l.icon}</div>
              <div><h3>{l.title}</h3><p>{l.desc}</p></div>
            </Link>
          ))}
        </div>
      </div>
    </div>
  );
}
