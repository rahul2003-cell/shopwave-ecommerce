import { useState, useEffect } from 'react';
import { useParams, Link } from 'react-router-dom';
import { Package, MapPin, CreditCard, Truck, Check, ArrowLeft } from 'lucide-react';
import { orderApi } from '../api';
import styles from './OrderDetail.module.css';

const STATUSES = ['PENDING','CONFIRMED','PROCESSING','SHIPPED','OUT_FOR_DELIVERY','DELIVERED'];
const STATUS_LABELS = { PENDING:'Order Placed', CONFIRMED:'Confirmed', PROCESSING:'Processing', SHIPPED:'Shipped', OUT_FOR_DELIVERY:'Out for Delivery', DELIVERED:'Delivered' };

export default function OrderDetail() {
  const { id } = useParams();
  const [order, setOrder] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    orderApi.getById(id).then(r => setOrder(r.data)).finally(() => setLoading(false));
  }, [id]);

  const fmt = p => `₹${Number(p||0).toLocaleString('en-IN')}`;

  if (loading) return <div className="container" style={{padding:80}}><div className="spinner" style={{margin:'0 auto'}}/></div>;
  if (!order) return <div className="container" style={{padding:80,textAlign:'center'}}><h2>Order not found</h2></div>;

  const statusIdx = STATUSES.indexOf(order.status);
  const isCancelled = ['CANCELLED','RETURNED'].includes(order.status);

  return (
    <div className={styles.page}>
      <div className="container">
        <Link to="/orders" className={styles.back}><ArrowLeft size={16}/>Back to Orders</Link>
        <div className={styles.header}>
          <div>
            <h1 className={styles.title}>Order #{order.orderNumber}</h1>
            <p className={styles.date}>{new Date(order.createdAt).toLocaleDateString('en-IN',{weekday:'long',day:'numeric',month:'long',year:'numeric'})}</p>
          </div>
          <div style={{display:'flex',gap:10}}>
            <span className={`badge badge-${order.paymentStatus==='PAID'?'success':'warning'}`}>{order.paymentStatus}</span>
            <span className={`badge badge-${isCancelled?'error':'info'}`}>{order.status}</span>
          </div>
        </div>

        {/* Tracker */}
        {!isCancelled && (
          <div className={styles.tracker}>
            {STATUSES.map((s, i) => (
              <div key={s} className={`${styles.trackStep} ${i <= statusIdx ? styles.trackDone : ''} ${i === statusIdx ? styles.trackActive : ''}`}>
                <div className={styles.trackCircle}>
                  {i < statusIdx ? <Check size={14}/> : i === statusIdx ? <div className={styles.trackDot}/> : null}
                </div>
                <span className={styles.trackLabel}>{STATUS_LABELS[s]}</span>
                {i < STATUSES.length - 1 && <div className={styles.trackLine}/>}
              </div>
            ))}
          </div>
        )}

        <div className={styles.layout}>
          <div className={styles.main}>
            {/* Items */}
            <div className={styles.card}>
              <h3 className={styles.cardTitle}><Package size={16} style={{color:'var(--primary)'}}/>Order Items</h3>
              <div className={styles.items}>
                {order.items?.map(item => (
                  <div key={item.id} className={styles.item}>
                    <div className={styles.itemImg}>
                      {item.productImage ? <img src={item.productImage} alt={item.productName}/> : <Package size={18}/>}
                    </div>
                    <div className={styles.itemInfo}>
                      <p className={styles.itemName}>{item.productName}</p>
                      <p className={styles.itemMeta}>Qty: {item.quantity} × {fmt(item.price)}</p>
                    </div>
                    <span className={styles.itemTotal}>{fmt(item.subtotal)}</span>
                  </div>
                ))}
              </div>
            </div>

            {/* Address */}
            {order.shippingAddress && (
              <div className={styles.card}>
                <h3 className={styles.cardTitle}><MapPin size={16} style={{color:'var(--primary)'}}/>Shipping Address</h3>
                <div className={styles.address}>
                  <strong>{order.shippingAddress.fullName}</strong> · {order.shippingAddress.phone}
                  <p>{order.shippingAddress.addressLine1}</p>
                  {order.shippingAddress.addressLine2 && <p>{order.shippingAddress.addressLine2}</p>}
                  <p>{order.shippingAddress.city}, {order.shippingAddress.state} — {order.shippingAddress.pincode}</p>
                  <p>{order.shippingAddress.country}</p>
                </div>
              </div>
            )}
          </div>

          {/* Summary */}
          <div className={styles.summary}>
            <div className={styles.card}>
              <h3 className={styles.cardTitle}><CreditCard size={16} style={{color:'var(--primary)'}}/>Payment Summary</h3>
              <div className={styles.summaryRows}>
                <div className={styles.summRow}><span>Subtotal</span><span>{fmt(order.subtotal)}</span></div>
                <div className={styles.summRow}><span>Shipping</span><span className={order.shippingFee==0?styles.free:''}>{order.shippingFee==0?'Free':fmt(order.shippingFee)}</span></div>
                <div className={styles.summRow}><span>Tax (GST 18%)</span><span>{fmt(order.tax)}</span></div>
                {order.discount > 0 && <div className={styles.summRow}><span>Discount</span><span style={{color:'var(--success)'}}>-{fmt(order.discount)}</span></div>}
              </div>
              <div className={styles.summTotal}><span>Total</span><strong>{fmt(order.total)}</strong></div>
              <div className={styles.payStatus}>
                <span className={`badge badge-${order.paymentStatus==='PAID'?'success':'warning'}`}>
                  {order.paymentStatus==='PAID' ? '✓ Payment Received' : '⏳ Payment Pending'}
                </span>
                {order.razorpayPaymentId && <span className={styles.payId}>ID: {order.razorpayPaymentId}</span>}
              </div>
            </div>

            {order.trackingNumber && (
              <div className={styles.card}>
                <h3 className={styles.cardTitle}><Truck size={16} style={{color:'var(--primary)'}}/>Tracking</h3>
                <p className={styles.trackNum}>{order.trackingNumber}</p>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
