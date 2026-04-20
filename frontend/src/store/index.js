import { create } from 'zustand';
import { persist } from 'zustand/middleware';
import { authApi, cartApi } from '../api';

// Auth Store
export const useAuthStore = create(
  persist(
    (set, get) => ({
      user: null,
      token: null,
      isAuthenticated: false,

      login: (token, user) => {
        localStorage.setItem('accessToken', token);
        set({ token, user, isAuthenticated: true });
      },

      logout: () => {
        localStorage.removeItem('accessToken');
        set({ token: null, user: null, isAuthenticated: false });
        useCartStore.getState().clearLocalCart();
      },

      updateUser: (user) => set({ user }),
    }),
    {
      name: 'auth-storage',
      partialize: (state) => ({ user: state.user, token: state.token, isAuthenticated: state.isAuthenticated }),
    }
  )
);

// Cart Store
export const useCartStore = create((set, get) => ({
  cart: { items: [], totalPrice: 0, totalItems: 0 },
  isLoading: false,

  fetchCart: async () => {
    const { isAuthenticated } = useAuthStore.getState();
    if (!isAuthenticated) return;
    try {
      set({ isLoading: true });
      const res = await cartApi.get();
      set({ cart: res.data || { items: [], totalPrice: 0, totalItems: 0 } });
    } catch (e) {
      console.error('Cart fetch error:', e);
    } finally {
      set({ isLoading: false });
    }
  },

  addItem: async (productId, quantity = 1, size, color) => {
    const res = await cartApi.addItem({ productId, quantity, size, color });
    set({ cart: res.data });
    return res;
  },

  updateItem: async (itemId, quantity) => {
    const res = await cartApi.updateItem(itemId, { quantity });
    set({ cart: res.data });
  },

  removeItem: async (itemId) => {
    const res = await cartApi.removeItem(itemId);
    set({ cart: res.data });
  },

  clearCart: async () => {
    await cartApi.clear();
    set({ cart: { items: [], totalPrice: 0, totalItems: 0 } });
  },

  clearLocalCart: () => set({ cart: { items: [], totalPrice: 0, totalItems: 0 } }),

  itemCount: () => get().cart?.totalItems || 0,
}));

// UI Store
export const useUIStore = create((set) => ({
  cartOpen: false,
  searchOpen: false,
  mobileMenuOpen: false,
  toggleCart: () => set((s) => ({ cartOpen: !s.cartOpen })),
  openCart: () => set({ cartOpen: true }),
  closeCart: () => set({ cartOpen: false }),
  toggleSearch: () => set((s) => ({ searchOpen: !s.searchOpen })),
  toggleMobileMenu: () => set((s) => ({ mobileMenuOpen: !s.mobileMenuOpen })),
  closeMobileMenu: () => set({ mobileMenuOpen: false }),
}));
