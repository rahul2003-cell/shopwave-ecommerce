import { useEffect } from 'react';
import { Link } from 'react-router-dom';
import { X, ShoppingBag, Trash2, Plus, Minus, ArrowRight } from 'lucide-react';
import { useCartStore, useUIStore, useAuthStore } from '../../store';
import toast from 'react-hot-toast';
import styles from './CartDrawer.module.css';

export default function CartDrawer() {
  const { cart, updateItem, removeItem } = useCartStore();
  const { cartOpen, closeCart } = useUIStore();
  const { isAuthenticated } = useAuthStore();

  useEffect(() => {
    document.body.style.overflow = cartOpen ? 'hidden' : '';
    return () => { document.body.style.overflow = ''; };
  }, [cartOpen]);

  const handleRemove = async (itemId) => {
    await removeItem(itemId);
    toast.success('Item removed');
  };

  const handleQty = async (itemId, qty, max) => {
    if (qty < 1) { handleRemove(itemId); return; }
    if (qty > max) { toast.error('Max stock reached'); return; }
    await updateItem(itemId, qty);
  };

  const formatPrice = (p) => `₹${Number(p || 0).toLocaleString('en-IN')}`;

  return (
    <>
      {cartOpen && <div className={styles.overlay} onClick={closeCart} />}
      <div className={`${styles.drawer} ${cartOpen ? styles.open : ''}`}>
        <div className={styles.header}>
          <div className={styles.headerLeft}>
            <ShoppingBag size={20} className={styles.headerIcon} />
            <h3>Your Cart</h3>
            {cart?.totalItems > 0 && <span className="badge badge-primary">{cart.totalItems}</span>}
          </div>
          <button className={styles.closeBtn} onClick={closeCart}><X size={20} /></button>
        </div>

        <div className={styles.body}>
          {!isAuthenticated ? (
            <div className={styles.empty}>
              <ShoppingBag size={48} className={styles.emptyIcon} />
              <p>Please login to view your cart</p>
              <Link to="/login" className="btn btn-primary" onClick={closeCart}>Login</Link>
            </div>
          ) : !cart?.items?.length ? (
            <div className={styles.empty}>
              <ShoppingBag size={48} className={styles.emptyIcon} />
              <p>Your cart is empty</p>
              <Link to="/products" className="btn btn-primary" onClick={closeCart}>Start Shopping</Link>
            </div>
          ) : (
            <div className={styles.items}>
              {cart.items.map(item => (
                <div key={item.id} className={styles.item}>
                  <div className={styles.itemImg}>
                    {item.productImage ? <img src={item.productImage} alt={item.productName} /> : <ShoppingBag size={20} />}
                  </div>
                  <div className={styles.itemInfo}>
                    <p className={styles.itemName}>{item.productName}</p>
                    <p className={styles.itemPrice}>{formatPrice(item.productPrice)}</p>
                    <div className={styles.qtyRow}>
                      <div className={styles.qty}>
                        <button onClick={() => handleQty(item.id, item.quantity - 1, item.availableStock)}><Minus size={13} /></button>
                        <span>{item.quantity}</span>
                        <button onClick={() => handleQty(item.id, item.quantity + 1, item.availableStock)}><Plus size={13} /></button>
                      </div>
                      <span className={styles.subtotal}>{formatPrice(item.subtotal)}</span>
                    </div>
                  </div>
                  <button className={styles.removeBtn} onClick={() => handleRemove(item.id)}><Trash2 size={15} /></button>
                </div>
              ))}
            </div>
          )}
        </div>

        {cart?.items?.length > 0 && (
          <div className={styles.footer}>
            <div className={styles.subtotalRow}>
              <span>Subtotal</span>
              <span className={styles.total}>{formatPrice(cart.totalPrice)}</span>
            </div>
            <p className={styles.shipping}>Shipping calculated at checkout</p>
            <Link to="/checkout" className={`btn btn-primary btn-lg ${styles.checkoutBtn}`} onClick={closeCart}>
              Proceed to Checkout <ArrowRight size={16} />
            </Link>
            <Link to="/products" className={`btn btn-ghost ${styles.continueBtn}`} onClick={closeCart}>
              Continue Shopping
            </Link>
          </div>
        )}
      </div>
    </>
  );
}
