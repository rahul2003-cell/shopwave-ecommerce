import { useState } from 'react';
import { User, Mail, Phone, Save, Package, Heart, MapPin, Shield } from 'lucide-react';
import { useAuthStore } from '../store';
import { Link } from 'react-router-dom';
import toast from 'react-hot-toast';
import styles from './Profile.module.css';

export default function Profile() {
  const { user, updateUser } = useAuthStore();
  const [form, setForm] = useState({ name: user?.name||'', phone: user?.phone||'' });
  const [saving, setSaving] = useState(false);
  const set = k => e => setForm(f => ({...f, [k]: e.target.value}));

  const handleSave = async (e) => {
    e.preventDefault();
    setSaving(true);
    setTimeout(() => {
      updateUser({...user, ...form});
      toast.success('Profile updated!');
      setSaving(false);
    }, 800);
  };

  const stats = [
    { icon: <Package size={20}/>, label: 'Total Orders', value: '0', link: '/orders' },
    { icon: <Heart size={20}/>, label: 'Wishlist Items', value: '0', link: '#' },
    { icon: <MapPin size={20}/>, label: 'Saved Addresses', value: '0', link: '#' },
  ];

  return (
    <div className={styles.page}>
      <div className="container">
        <h1 className={styles.title}>My Profile</h1>
        <div className={styles.layout}>
          {/* Sidebar */}
          <div className={styles.sidebar}>
            <div className={styles.avatarCard}>
              <div className={styles.avatar}>{user?.name?.[0]?.toUpperCase()}</div>
              <h3 className={styles.name}>{user?.name}</h3>
              <p className={styles.email}>{user?.email}</p>
              <span className={`badge badge-${user?.role === 'ADMIN' ? 'error' : 'primary'}`}>{user?.role}</span>
            </div>
            <div className={styles.statsGrid}>
              {stats.map(s => (
                <Link to={s.link} key={s.label} className={styles.statCard}>
                  <div className={styles.statIcon}>{s.icon}</div>
                  <span className={styles.statValue}>{s.value}</span>
                  <span className={styles.statLabel}>{s.label}</span>
                </Link>
              ))}
            </div>
          </div>

          {/* Main */}
          <div className={styles.main}>
            <div className={styles.card}>
              <div className={styles.cardHeader}>
                <User size={18} style={{color:'var(--primary)'}}/><h3>Personal Information</h3>
              </div>
              <form onSubmit={handleSave} className={styles.form}>
                <div className={styles.formGrid}>
                  <div className={styles.field}>
                    <label>Full Name</label>
                    <div className={styles.inputWrap}>
                      <User size={15} className={styles.inputIcon}/>
                      <input className={`input ${styles.input}`} value={form.name} onChange={set('name')} placeholder="Your full name"/>
                    </div>
                  </div>
                  <div className={styles.field}>
                    <label>Phone Number</label>
                    <div className={styles.inputWrap}>
                      <Phone size={15} className={styles.inputIcon}/>
                      <input className={`input ${styles.input}`} value={form.phone} onChange={set('phone')} placeholder="10-digit phone"/>
                    </div>
                  </div>
                  <div className={`${styles.field} ${styles.fullWidth}`}>
                    <label>Email Address</label>
                    <div className={styles.inputWrap}>
                      <Mail size={15} className={styles.inputIcon}/>
                      <input className={`input ${styles.input}`} value={user?.email} disabled style={{opacity:0.6}}/>
                    </div>
                    <p className={styles.hint}>Email cannot be changed</p>
                  </div>
                </div>
                <button type="submit" className="btn btn-primary" disabled={saving}>
                  {saving ? <span className="spinner-sm" style={{borderColor:'rgba(255,255,255,0.3)',borderTopColor:'#fff'}}/> : <Save size={15}/>}
                  {saving ? 'Saving...' : 'Save Changes'}
                </button>
              </form>
            </div>

            <div className={styles.card}>
              <div className={styles.cardHeader}>
                <Shield size={18} style={{color:'var(--primary)'}}/><h3>Account Security</h3>
              </div>
              <div className={styles.securityItems}>
                <div className={styles.secItem}>
                  <div>
                    <p className={styles.secTitle}>Password</p>
                    <p className={styles.secDesc}>Last updated: Never</p>
                  </div>
                  <button className="btn btn-secondary btn-sm">Change Password</button>
                </div>
                <div className={styles.secItem}>
                  <div>
                    <p className={styles.secTitle}>Two-Factor Authentication</p>
                    <p className={styles.secDesc}>Not enabled</p>
                  </div>
                  <button className="btn btn-secondary btn-sm">Enable 2FA</button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
