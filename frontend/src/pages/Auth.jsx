import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Zap, Mail, Lock, User, Phone, Eye, EyeOff, ArrowLeft } from 'lucide-react';
import { authApi } from '../api';
import { useAuthStore } from '../store';
import toast from 'react-hot-toast';
import styles from './Auth.module.css';

export default function Auth({ mode }) {
  const [showPw, setShowPw] = useState(false);
  const [loading, setLoading] = useState(false);
  const [form, setForm] = useState({ name:'', email:'', password:'', phone:'' });
  const { login } = useAuthStore();
  const navigate = useNavigate();
  const isLogin = mode === 'login';

  const set = (k) => (e) => setForm(f => ({ ...f, [k]: e.target.value }));

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      const res = isLogin
        ? await authApi.login({ email: form.email, password: form.password })
        : await authApi.register(form);
      login(res.data.accessToken, res.data.user);
      toast.success(isLogin ? 'Welcome back!' : 'Account created!');
      navigate('/');
    } catch (err) {
      toast.error(err?.message || 'Something went wrong');
    } finally { setLoading(false); }
  };

  return (
    <div className={styles.page}>
      <div className={styles.bg}>
        <div className={styles.orb1}/><div className={styles.orb2}/>
        <div className={styles.gridLines}/>
      </div>

      <div className={styles.container}>
        <div className={styles.card}>
          {/* Header */}
          <div className={styles.header}>
            <Link to="/" className={styles.logo}><div className={styles.logoIcon}><Zap size={16} fill="white"/></div>ShopWave</Link>
            <h1>{isLogin ? 'Welcome back' : 'Create account'}</h1>
            <p>{isLogin ? 'Sign in to your account to continue' : 'Join thousands of happy shoppers'}</p>
          </div>

          <form onSubmit={handleSubmit} className={styles.form}>
            {!isLogin && (
              <>
                <div className={styles.field}>
                  <label>Full Name</label>
                  <div className={styles.inputWrap}>
                    <User size={16} className={styles.inputIcon}/>
                    <input className={`input ${styles.input}`} type="text" placeholder="John Doe" value={form.name} onChange={set('name')} required/>
                  </div>
                </div>
                <div className={styles.field}>
                  <label>Phone</label>
                  <div className={styles.inputWrap}>
                    <Phone size={16} className={styles.inputIcon}/>
                    <input className={`input ${styles.input}`} type="tel" placeholder="9876543210" value={form.phone} onChange={set('phone')}/>
                  </div>
                </div>
              </>
            )}
            <div className={styles.field}>
              <label>Email Address</label>
              <div className={styles.inputWrap}>
                <Mail size={16} className={styles.inputIcon}/>
                <input className={`input ${styles.input}`} type="email" placeholder="you@example.com" value={form.email} onChange={set('email')} required/>
              </div>
            </div>
            <div className={styles.field}>
              <label>{isLogin && <Link to="/forgot-password" className={styles.forgot}>Forgot password?</Link>}Password</label>
              <div className={styles.inputWrap}>
                <Lock size={16} className={styles.inputIcon}/>
                <input className={`input ${styles.input}`} type={showPw ? 'text' : 'password'} placeholder="••••••••" value={form.password} onChange={set('password')} required minLength={6}/>
                <button type="button" className={styles.eyeBtn} onClick={() => setShowPw(s => !s)}>
                  {showPw ? <EyeOff size={16}/> : <Eye size={16}/>}
                </button>
              </div>
            </div>

            <button type="submit" className={`btn btn-primary btn-lg ${styles.submitBtn}`} disabled={loading}>
              {loading ? <span className="spinner-sm" style={{borderColor:'rgba(255,255,255,0.3)',borderTopColor:'#fff'}}/> : null}
              {loading ? 'Please wait...' : isLogin ? 'Sign In' : 'Create Account'}
            </button>
          </form>

          <p className={styles.switchMode}>
            {isLogin ? "Don't have an account? " : 'Already have an account? '}
            <Link to={isLogin ? '/register' : '/login'}>{isLogin ? 'Sign up' : 'Sign in'}</Link>
          </p>

          {isLogin && (
            <div className={styles.demo}>
              <p>Demo credentials:</p>
              <div className={styles.demoCreds}>
                <button className={styles.demoBtn} onClick={() => setForm({...form, email:'john@example.com', password:'password123'})}>
                  Customer Login
                </button>
                <button className={styles.demoBtn} onClick={() => setForm({...form, email:'admin@shopwave.com', password:'admin123'})}>
                  Admin Login
                </button>
              </div>
            </div>
          )}
        </div>

        <Link to="/" className={styles.back}><ArrowLeft size={16}/>Back to Home</Link>
      </div>
    </div>
  );
}
