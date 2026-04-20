import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { Package, ChevronRight, ShoppingBag } from 'lucide-react';
import { orderApi } from '../api';
import styles from './Orders.module.css';

const STATUS_COLORS = {
  PENDING: 'warning', CONFIRMED: 'info', PROCESSING: 'info',
  SHIPPED: 'info', OUT_FOR_DELIVERY: 'info', DELIVERED: 'success',
  CANCELLED: 'error', RETURNED: 'error',
};

export default function Orders() {
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    orderApi.getMyOrders({ page: 0, size: 20 }).then(r => {
      setOrders(r.data?.content || []);
    }).finally(() => setLoading(false));
  }, []);

  const fmt = p => `₹${Number(p||0).toLocaleString('en-IN')}`;

  if (loading) return (
    <div className="container" style={{padding:'60px 24px'}}>
      {Array(3).fill(0).map((_,i) => (
        <div key={i} className="skeleton" style={{height:120,borderRadius:16,marginBottom:16}}/>
      ))}
    </div>
  );

  return (
    <div className={styles.page}>
      <div className="container">
        <h1 className={styles.title}>My Orders</h1>
        {orders.length === 0 ? (
          <div className={styles.empty}>
            <ShoppingBag size={56} className={styles.emptyIcon}/>
            <h2>No orders yet</h2>
            <p>You haven't placed any orders. Start shopping!</p>
            <Link to="/products" className="btn btn-primary btn-lg">Browse Products</Link>
          </div>
        ) : (
          <div className={styles.list}>
            {orders.map(order => (
              <Link to={`/orders/${order.id}`} key={order.id} className={styles.orderCard}>
                <div className={styles.orderTop}>
                  <div className={styles.orderMeta}>
                    <Package size={16} className={styles.orderIcon}/>
                    <span className={styles.orderNum}>#{order.orderNumber}</span>
                    <span className={`badge badge-${STATUS_COLORS[order.status] || 'info'}`}>{order.status}</span>
                    <span className={`badge badge-${order.paymentStatus === 'PAID' ? 'success' : 'warning'}`}>
                      {order.paymentStatus}
                    </span>
                  </div>
                  <ChevronRight size={18} className={styles.chevron}/>
                </div>
                <div className={styles.orderItems}>
                  {order.items?.slice(0,3).map(item => (
                    <div key={item.id} className={styles.orderItem}>
                      <div className={styles.orderItemImg}>
                        {item.productImage ? <img src={item.productImage} alt={item.productName}/> : <Package size={16}/>}
                      </div>
                      <span className={styles.orderItemName}>{item.productName}</span>
                      <span className={styles.orderItemQty}>×{item.quantity}</span>
                    </div>
                  ))}
                  {order.items?.length > 3 && (
                    <span className={styles.moreItems}>+{order.items.length - 3} more items</span>
                  )}
                </div>
                <div className={styles.orderBottom}>
                  <span className={styles.orderDate}>{new Date(order.createdAt).toLocaleDateString('en-IN', {day:'numeric',month:'short',year:'numeric'})}</span>
                  <span className={styles.orderTotal}>{fmt(order.total)}</span>
                </div>
              </Link>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}
