import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { MapPin, CreditCard, Package, Check, Plus, ChevronRight } from 'lucide-react';
import { orderApi, addressApi } from '../api';
import { useCartStore } from '../store';
import toast from 'react-hot-toast';
import styles from './Checkout.module.css';

const STEPS = ['Address', 'Review Order', 'Payment'];

export default function Checkout() {
  const [step, setStep] = useState(0);
  const [addresses, setAddresses] = useState([]);
  const [selectedAddr, setSelectedAddr] = useState(null);
  const [orderData, setOrderData] = useState(null);
  const [loading, setLoading] = useState(false);
  const [newAddr, setNewAddr] = useState({ fullName:'', phone:'', addressLine1:'', city:'', state:'', pincode:'', country:'India' });
  const [showAddrForm, setShowAddrForm] = useState(false);
  const { cart, clearCart } = useCartStore();
  const navigate = useNavigate();

  useEffect(() => {
    addressApi.getAll().then(r => {
      const addrs = r.data || [];
      setAddresses(addrs);
      const def = addrs.find(a => a.isDefault) || addrs[0];
      if (def) setSelectedAddr(def.id);
    });
  }, []);

  const formatPrice = p => `₹${Number(p||0).toLocaleString('en-IN')}`;
  const shipping = (cart?.totalPrice || 0) >= 499 ? 0 : 49;
  const tax = Number(((cart?.totalPrice || 0) * 0.18).toFixed(2));
  const total = (cart?.totalPrice || 0) + shipping + tax;

  const handleAddAddress = async (e) => {
    e.preventDefault();
    try {
      const res = await addressApi.add({...newAddr, isDefault: addresses.length === 0});
      setAddresses(a => [...a, res.data]);
      setSelectedAddr(res.data.id);
      setShowAddrForm(false);
      toast.success('Address added');
    } catch { toast.error('Failed to add address'); }
  };

  const handlePlaceOrder = async () => {
    if (!selectedAddr) { toast.error('Please select a delivery address'); return; }
    setLoading(true);
    try {
      const res = await orderApi.create({ shippingAddressId: selectedAddr });
      setOrderData(res.data);
      setStep(2);
    } catch (err) { toast.error(err?.message || 'Failed to place order'); }
    finally { setLoading(false); }
  };

  const handleRazorpayPayment = () => {
    if (!orderData) return;
    const options = {
      key: import.meta.env.VITE_RAZORPAY_KEY || 'rzp_test_YOUR_KEY',
      amount: Number(orderData.amount) * 100,
      currency: 'INR',
      name: 'ShopWave',
      description: `Order #${orderData.orderNumber}`,
      order_id: orderData.razorpayOrderId,
      handler: async (response) => {
        try {
          await orderApi.verifyPayment({
            razorpayOrderId: response.razorpay_order_id,
            razorpayPaymentId: response.razorpay_payment_id,
            razorpaySignature: response.razorpay_signature,
          });
          toast.success('Payment successful! 🎉');
          navigate('/orders');
        } catch { toast.error('Payment verification failed'); }
      },
      prefill: { name: 'Customer', email: 'customer@example.com' },
      theme: { color: '#FF6B35' },
      modal: { ondismiss: () => toast('Payment cancelled') },
    };
    if (window.Razorpay) {
      new window.Razorpay(options).open();
    } else {
      const script = document.createElement('script');
      script.src = 'https://checkout.razorpay.com/v1/checkout.js';
      script.onload = () => new window.Razorpay(options).open();
      document.body.appendChild(script);
    }
  };

  // Demo payment bypass
  const handleDemoPayment = async () => {
    toast.success('Demo payment successful! 🎉');
    navigate('/orders');
  };

  return (
    <div className={styles.page}>
      <div className="container">
        <h1 className={styles.title}>Checkout</h1>

        {/* Steps */}
        <div className={styles.steps}>
          {STEPS.map((s, i) => (
            <div key={s} className={`${styles.step} ${i < step ? styles.stepDone : ''} ${i === step ? styles.stepActive : ''}`}>
              <div className={styles.stepCircle}>
                {i < step ? <Check size={14}/> : <span>{i+1}</span>}
              </div>
              <span className={styles.stepLabel}>{s}</span>
              {i < STEPS.length - 1 && <div className={styles.stepLine}/>}
            </div>
          ))}
        </div>

        <div className={styles.layout}>
          {/* Left Panel */}
          <div className={styles.main}>
            {/* Step 0: Address */}
            {step === 0 && (
              <div className={styles.panel}>
                <div className={styles.panelHeader}><MapPin size={18} className={styles.panelIcon}/>Delivery Address</div>
                <div className={styles.addressList}>
                  {addresses.map(a => (
                    <label key={a.id} className={`${styles.addrCard} ${selectedAddr === a.id ? styles.addrSelected : ''}`}>
                      <input type="radio" name="address" checked={selectedAddr === a.id} onChange={() => setSelectedAddr(a.id)} style={{display:'none'}}/>
                      <div className={styles.addrCheck}>{selectedAddr === a.id && <Check size={12}/>}</div>
                      <div className={styles.addrInfo}>
                        <strong>{a.fullName}</strong> · {a.phone}
                        <p>{a.addressLine1}{a.addressLine2 ? `, ${a.addressLine2}` : ''}</p>
                        <p>{a.city}, {a.state} — {a.pincode}</p>
                      </div>
                      {a.isDefault && <span className="badge badge-primary">Default</span>}
                    </label>
                  ))}
                </div>

                {showAddrForm ? (
                  <form onSubmit={handleAddAddress} className={styles.addrForm}>
                    <h4>Add New Address</h4>
                    {[['fullName','Full Name'],['phone','Phone'],['addressLine1','Address Line 1'],['city','City'],['state','State'],['pincode','Pincode']].map(([k,l]) => (
                      <div key={k} className={styles.field}>
                        <label>{l}</label>
                        <input className="input" placeholder={l} value={newAddr[k]} onChange={e=>setNewAddr(a=>({...a,[k]:e.target.value}))} required/>
                      </div>
                    ))}
                    <div style={{display:'flex',gap:10}}>
                      <button type="submit" className="btn btn-primary">Save Address</button>
                      <button type="button" className="btn btn-ghost" onClick={() => setShowAddrForm(false)}>Cancel</button>
                    </div>
                  </form>
                ) : (
                  <button className={`btn btn-ghost ${styles.addAddrBtn}`} onClick={() => setShowAddrForm(true)}>
                    <Plus size={15}/>Add New Address
                  </button>
                )}

                <button className="btn btn-primary btn-lg" style={{width:'100%',justifyContent:'center',marginTop:20}}
                  onClick={() => { if (!selectedAddr) { toast.error('Select an address'); return; } setStep(1); }}
                  disabled={!selectedAddr}>
                  Continue <ChevronRight size={16}/>
                </button>
              </div>
            )}

            {/* Step 1: Review */}
            {step === 1 && (
              <div className={styles.panel}>
                <div className={styles.panelHeader}><Package size={18} className={styles.panelIcon}/>Review Your Order</div>
                <div className={styles.orderItems}>
                  {cart?.items?.map(item => (
                    <div key={item.id} className={styles.orderItem}>
                      <div className={styles.orderItemImg}>
                        {item.productImage ? <img src={item.productImage} alt={item.productName}/> : <Package size={20}/>}
                      </div>
                      <div className={styles.orderItemInfo}>
                        <p className={styles.orderItemName}>{item.productName}</p>
                        <p style={{fontSize:13,color:'var(--text-secondary)'}}>Qty: {item.quantity}</p>
                      </div>
                      <span style={{fontWeight:700}}>{formatPrice(item.subtotal)}</span>
                    </div>
                  ))}
                </div>
                <div style={{display:'flex',gap:10,marginTop:20}}>
                  <button className="btn btn-secondary" onClick={() => setStep(0)}>← Back</button>
                  <button className="btn btn-primary btn-lg" style={{flex:1,justifyContent:'center'}}
                    onClick={handlePlaceOrder} disabled={loading}>
                    {loading ? <span className="spinner-sm" style={{borderColor:'rgba(255,255,255,0.3)',borderTopColor:'#fff'}}/> : <CreditCard size={16}/>}
                    {loading ? 'Processing...' : 'Proceed to Payment'}
                  </button>
                </div>
              </div>
            )}

            {/* Step 2: Payment */}
            {step === 2 && (
              <div className={styles.panel}>
                <div className={styles.panelHeader}><CreditCard size={18} className={styles.panelIcon}/>Complete Payment</div>
                <div className={styles.paymentBox}>
                  <div className={styles.payAmount}>
                    <span>Amount to pay</span>
                    <strong>{orderData ? formatPrice(orderData.amount) : formatPrice(total)}</strong>
                  </div>
                  <div className={styles.razorpayBadge}>🔒 Secured by Razorpay</div>
                  <button className="btn btn-primary btn-lg" style={{width:'100%',justifyContent:'center'}}
                    onClick={handleRazorpayPayment}>
                    <CreditCard size={18}/> Pay with Razorpay
                  </button>
                  <div className={styles.orDivider}><span>or</span></div>
                  <button className="btn btn-ghost" style={{width:'100%',justifyContent:'center'}}
                    onClick={handleDemoPayment}>
                    Demo Payment (Skip Razorpay)
                  </button>
                  <p style={{textAlign:'center',fontSize:12,color:'var(--text-muted)',marginTop:12}}>
                    Supports UPI, Cards, Net Banking, Wallets
                  </p>
                </div>
              </div>
            )}
          </div>

          {/* Summary */}
          <div className={styles.summary}>
            <h3>Order Summary</h3>
            <div className={styles.summaryRows}>
              <div className={styles.summRow}><span>Subtotal ({cart?.totalItems} items)</span><span>{formatPrice(cart?.totalPrice)}</span></div>
              <div className={styles.summRow}><span>Shipping</span><span className={shipping===0?styles.free:''}>{shipping===0?'Free':formatPrice(shipping)}</span></div>
              <div className={styles.summRow}><span>GST (18%)</span><span>{formatPrice(tax)}</span></div>
            </div>
            <div className={styles.summTotal}><span>Total</span><span>{formatPrice(total)}</span></div>
            <div className={styles.freeShip}>{shipping===0 ? '✓ Free shipping applied!' : `Add ₹${499 - cart?.totalPrice} more for free shipping`}</div>
          </div>
        </div>
      </div>
    </div>
  );
}
