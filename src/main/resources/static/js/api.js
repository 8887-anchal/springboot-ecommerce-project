/**
 * api.js — Frontend client for springboot-demo REST API
 * Handles JWT auth, all CRUD operations, error handling, toast notifications.
 */

const API = (() => {
  const BASE = '';   // same origin — Spring Boot serves static files

  // ── HTTP helpers ─────────────────────────────────────────────────
  function token() { return localStorage.getItem('jwt'); }

  function headers(extra = {}) {
    const h = { 'Content-Type': 'application/json', ...extra };
    const t = token();
    if (t) h['Authorization'] = `Bearer ${t}`;
    return h;
  }

  async function req(method, path, body) {
    const opts = { method, headers: headers() };
    if (body !== undefined) opts.body = JSON.stringify(body);
    const res = await fetch(BASE + path, opts);
    if (res.status === 401) { logout(); return; }
    if (res.status === 204) return null;
    const data = await res.json();
    if (!res.ok) throw new Error(data.message || `HTTP ${res.status}`);
    return data;
  }

  const get    = (path)        => req('GET',    path);
  const post   = (path, body)  => req('POST',   path, body);
  const put    = (path, body)  => req('PUT',    path, body);
  const patch  = (path, body)  => req('PATCH',  path, body);
  const del    = (path)        => req('DELETE', path);

  // ── Auth ──────────────────────────────────────────────────────────
  function login(username, password) {
    return post('/api/auth/login', { username, password });
  }

  function register(data) {
    return post('/api/auth/register', data);
  }

  function logout() {
    localStorage.removeItem('jwt');
    localStorage.removeItem('user');
    window.location.href = '/';
  }

  function currentUser() {
    const u = localStorage.getItem('user');
    return u ? JSON.parse(u) : null;
  }

  function isAdmin() {
    const u = currentUser();
    return u?.roles?.includes('ROLE_ADMIN');
  }

  function requireAuth() {
    if (!token()) window.location.href = '/';
  }

  // ── Products ──────────────────────────────────────────────────────
  const products = {
    list: (page = 0, size = 10, sortBy = 'name') =>
      get(`/api/products?page=${page}&size=${size}&sortBy=${sortBy}`),
    get:    (id) => get(`/api/products/${id}`),
    search: (params) => {
      const q = new URLSearchParams();
      if (params.keyword)    q.set('keyword', params.keyword);
      if (params.categoryId) q.set('categoryId', params.categoryId);
      if (params.minPrice)   q.set('minPrice', params.minPrice);
      if (params.maxPrice)   q.set('maxPrice', params.maxPrice);
      return get(`/api/products/search?${q}`);
    },
    create: (data) => post('/api/products', data),
    update: (id, data) => put(`/api/products/${id}`, data),
    delete: (id) => del(`/api/products/${id}`),
    summaries: () => get('/api/products/summaries'),
    byCategory: (catId) => get(`/api/products/category/${catId}`),
  };

  // ── Categories ────────────────────────────────────────────────────
  const categories = {
    list:   () => get('/api/categories'),
    get:    (id) => get(`/api/categories/${id}`),
    create: (data) => post('/api/categories', data),
    update: (id, data) => put(`/api/categories/${id}`, data),
    delete: (id) => del(`/api/categories/${id}`),
  };

  // ── Orders ────────────────────────────────────────────────────────
  const orders = {
    get:         (id) => get(`/api/orders/${id}`),
    byUser:      (userId, page = 0) => get(`/api/orders/user/${userId}?page=${page}&size=10`),
    create:      (data) => post('/api/orders', data),
    updateStatus:(id, status) => patch(`/api/orders/${id}/status?status=${status}`),
  };

  // ── Reviews ───────────────────────────────────────────────────────
  const reviews = {
    byProduct: (productId) => get(`/api/products/${productId}/reviews`),
    create:    (productId, userId, data) =>
      post(`/api/products/${productId}/reviews?userId=${userId}`, data),
    delete: (productId, reviewId) => del(`/api/products/${productId}/reviews/${reviewId}`),
  };

  // ── Admin ─────────────────────────────────────────────────────────
  const admin = {
    dashboard: () => get('/api/admin/dashboard'),
    users:     () => get('/api/admin/users'),
  };

  // ── Toast notifications ───────────────────────────────────────────
  function toast(message, type = 'info') {
    let container = document.getElementById('toast-container');
    if (!container) {
      container = document.createElement('div');
      container.id = 'toast-container';
      document.body.appendChild(container);
    }
    const el = document.createElement('div');
    el.className = `toast ${type}`;
    const icon = type === 'success' ? '✓' : type === 'error' ? '✕' : 'ℹ';
    el.innerHTML = `<span>${icon}</span><span>${message}</span>`;
    container.appendChild(el);
    setTimeout(() => { el.style.opacity = '0'; el.style.transform = 'translateX(20px)'; el.style.transition = '0.3s'; setTimeout(() => el.remove(), 300); }, 3000);
  }

  return { login, register, logout, currentUser, isAdmin, requireAuth, token,
           products, categories, orders, reviews, admin, toast };
})();