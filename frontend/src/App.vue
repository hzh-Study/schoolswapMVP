<script setup>
import { computed, onMounted, reactive, ref } from 'vue'

const listings = ref([])
const users = ref([])
const orders = ref([])
const user = ref(null)
const loading = ref(false)
const notice = ref('')
const error = ref('')
const authOpen = ref(false)
const authMode = ref('login')
const editorOpen = ref(false)
const profileOpen = ref(false)
const ordersOpen = ref(false)
const orderOpen = ref(false)
const orderProduct = ref(null)
const editingId = ref('')
const createRequestId = ref('')
const orderRequestId = ref('')
const listingPage = ref({ page: 1, pages: 0, total: 0 })
const imageFiles = ref([])
const categories = [
  { value: '', label: '全部分类' }, { value: 'TEXTBOOK', label: '教材书籍' },
  { value: 'ELECTRONICS', label: '数码电子' }, { value: 'DAILY', label: '生活用品' },
  { value: 'CLOTHING', label: '服饰鞋包' }, { value: 'OTHER', label: '其他好物' },
]
const conditions = [
  { value: 'NEW', label: '全新' }, { value: 'LIKE_NEW', label: '几乎全新' },
  { value: 'GOOD', label: '成色良好' }, { value: 'FAIR', label: '正常使用痕迹' },
]
const filters = reactive({ keyword: '', category: '', minPrice: '', maxPrice: '' })
const auth = reactive({ username: '', password: '', displayName: '', phone: '' })
const profile = reactive({ displayName: '', phone: '' })
const orderForm = reactive({ contactName: '', contactPhone: '', note: '' })
const product = reactive({ title: '', description: '', category: 'TEXTBOOK', price: '', condition: 'GOOD', pickupLocation: '' })
const isAdmin = computed(() => user.value?.role === 'ADMIN')
const isEditing = computed(() => Boolean(editingId.value))

async function api(url, options = {}) {
  const response = await fetch(url, { credentials: 'include', ...options })
  if (response.status === 204) return null
  const body = (response.headers.get('content-type') || '').includes('application/json') ? await response.json() : null
  if (!response.ok) throw new Error(body?.message || `请求失败（${response.status}）`)
  return body
}

async function loadListings(page = 1, append = false) {
  loading.value = true
  error.value = ''
  try {
    const params = new URLSearchParams(Object.entries(filters).filter(([, value]) => String(value).trim()))
    params.set('page', page)
    params.set('size', 12)
    const result = await api(`/api/v1/listings?${params}`)
    listings.value = append ? [...listings.value, ...result.list] : result.list
    listingPage.value = { page: result.page, pages: result.pages, total: result.total }
  } catch (cause) { error.value = cause.message } finally { loading.value = false }
}

async function loadUsers() {
  try { users.value = await api('/api/v1/admin/users') } catch (cause) { error.value = cause.message }
}

async function loadOrders() {
  if (!user.value) return
  try { orders.value = await api('/api/v1/orders') } catch (cause) { error.value = cause.message }
}

async function loadUser() {
  try {
    user.value = await api('/api/v1/users/me')
    await loadOrders()
    if (isAdmin.value) await loadUsers()
  } catch { user.value = null }
}

async function submitAuth() {
  error.value = ''
  try {
    const path = authMode.value === 'login' ? '/api/v1/auth/login' : '/api/v1/auth/register'
    user.value = await api(path, { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(auth) })
    authOpen.value = false
    auth.password = ''
    notice.value = authMode.value === 'login' ? '欢迎回来' : '注册成功，已经为你登录'
    await loadOrders()
    if (isAdmin.value) await loadUsers()
  } catch (cause) { error.value = cause.message }
}

async function signOut() {
  try { await api('/api/v1/auth/logout', { method: 'POST' }) } finally {
    user.value = null
    users.value = []
    orders.value = []
    notice.value = '已退出登录'
  }
}

function startOrder(item) {
  if (!user.value) {
    authMode.value = 'login'
    authOpen.value = true
    return
  }
  if (item.sellerId === user.value.userId) return
  orderProduct.value = item
  orderRequestId.value = crypto.randomUUID()
  Object.assign(orderForm, { contactName: user.value.displayName, contactPhone: user.value.phone, note: '' })
  orderOpen.value = true
}

async function submitOrder() {
  try {
    await api('/api/v1/orders', {
      method: 'POST', headers: { 'Content-Type': 'application/json', 'Idempotency-Key': orderRequestId.value },
      body: JSON.stringify({ ...orderForm, productId: orderProduct.value.productId }),
    })
    orderOpen.value = false
    notice.value = '订单已提交，等待卖家确认'
    await Promise.all([loadListings(), loadOrders()])
  } catch (cause) { error.value = cause.message }
}

async function updateOrder(item, action, mutuallyAgreed = false) {
  try {
    await api(`/api/v1/orders/${item.orderId}/${action}`, {
      method: 'POST', headers: action === 'cancel' ? { 'Content-Type': 'application/json' } : {},
      body: action === 'cancel' ? JSON.stringify({ mutuallyAgreed }) : undefined,
    })
    await Promise.all([loadOrders(), loadListings()])
  } catch (cause) { error.value = cause.message }
}

function cancelConfirmed(item) {
  if (window.confirm('请先确认已经与买家协商一致，再取消这笔已确认订单。')) updateOrder(item, 'cancel', true)
}

function editProfile() {
  Object.assign(profile, { displayName: user.value.displayName, phone: user.value.phone })
  profileOpen.value = true
}

async function saveProfile() {
  try {
    user.value = await api('/api/v1/users/me', {
      method: 'PUT', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(profile),
    })
    profileOpen.value = false
    notice.value = '个人资料已更新'
  } catch (cause) { error.value = cause.message }
}

function resetProduct(item = null) {
  editingId.value = item?.productId || ''
    createRequestId.value = item ? '' : crypto.randomUUID()
  Object.assign(product, item ? {
    title: item.title, description: item.description, category: item.category,
    price: item.price, condition: item.condition, pickupLocation: item.pickupLocation,
  } : { title: '', description: '', category: 'TEXTBOOK', price: '', condition: 'GOOD', pickupLocation: '' })
  imageFiles.value = []
  editorOpen.value = true
}

function chooseImages(event) {
  const files = [...event.target.files]
  if (files.length > 3) {
    error.value = '商品图片最多选择 3 张'
    imageFiles.value = files.slice(0, 3)
  } else {
    error.value = ''
    imageFiles.value = files
  }
}

async function saveProduct() {
  const body = new FormData()
  body.append('product', new Blob([JSON.stringify({ ...product, price: Number(product.price) })], { type: 'application/json' }))
  if (!isEditing.value) imageFiles.value.slice(0, 3).forEach((file) => body.append('images', file))
  try {
    await api(isEditing.value ? `/api/v1/listings/${editingId.value}` : '/api/v1/listings', {
        method: isEditing.value ? 'PUT' : 'POST',
        headers: isEditing.value ? {} : { 'Idempotency-Key': createRequestId.value },
        body,
    })
    editorOpen.value = false
    notice.value = isEditing.value ? '商品信息已更新' : '商品发布成功'
    await loadListings()
  } catch (cause) { error.value = cause.message }
}

async function takeDown(item) {
  try {
    await api(isAdmin.value ? `/api/v1/admin/listings/${item.productId}/takedown` : `/api/v1/listings/${item.productId}`, {
      method: isAdmin.value ? 'POST' : 'DELETE',
    })
    notice.value = isAdmin.value ? '违规商品已下架' : '商品已下架'
    await loadListings()
  } catch (cause) { error.value = cause.message }
}

async function toggleUser(item) {
  try {
    await api(`/api/v1/admin/users/${item.userId}/status`, {
      method: 'PUT', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ active: !item.active }),
    })
    await loadUsers()
  } catch (cause) { error.value = cause.message }
}

const label = (items, value) => items.find((item) => item.value === value)?.label || value
onMounted(() => Promise.all([loadListings(), loadUser()]))
</script>

<template>
  <div class="shell">
    <header class="topbar">
      <a class="brand" href="#top"><span class="brand-icon">拾</span><span><b>校园拾集</b><small>CAMPUS SWAP</small></span></a>
      <nav><a class="current" href="#market">逛一逛</a><a href="#guide">交易指南</a><a v-if="isAdmin" href="#users">用户管理</a></nav>
      <div class="account">
        <template v-if="user"><span class="hello">你好，{{ user.displayName }}</span><button class="button quiet" @click="ordersOpen = true; loadOrders()">我的订单</button><button v-if="!isAdmin" class="button quiet" @click="editProfile">资料</button><button class="button quiet" @click="signOut">退出</button><button class="button green" @click="resetProduct()">＋ 发布闲置</button></template>
        <template v-else><button class="button quiet" @click="authMode = 'login'; authOpen = true">登录</button><button class="button green" @click="authMode = 'register'; authOpen = true">免费注册</button></template>
      </div>
    </header>

    <main id="top">
      <section class="hero">
        <div class="hero-copy"><span class="eyebrow">●　让好物继续发光</span><h1>把闲置，<em>交给需要的人</em></h1><p>课本、数码、生活好物，在校园里遇见下一位主人。</p><a href="#market">看看大家在分享什么　↗</a></div>
        <div class="art" aria-hidden="true"><div class="orb"></div><div class="book back"></div><div class="book front">SECOND<br />LIFE</div><span class="art-note">每一次转手<br />都是新的开始</span></div>
      </section>

      <section id="market" class="market">
        <div class="section-title"><div><span class="eyebrow pale">CAMPUS MARKET</span><h2>校园好物集</h2></div><span>认真挑选，放心交换</span></div>
        <form class="filters" @submit.prevent="loadListings()">
          <label class="search"><span>⌕</span><input v-model="filters.keyword" placeholder="搜一搜书名、数码或关键词" /></label>
          <select v-model="filters.category" aria-label="商品分类"><option v-for="item in categories" :key="item.value" :value="item.value">{{ item.label }}</option></select>
          <div class="prices"><b>¥</b><input v-model="filters.minPrice" type="number" min="0" step="0.01" placeholder="最低" /><i>—</i><input v-model="filters.maxPrice" type="number" min="0" step="0.01" placeholder="最高" /></div>
          <button class="button dark">搜索</button>
        </form>
        <div class="market-tools"><div class="chips"><button v-for="item in categories" :key="item.value" :class="['chip', { chosen: filters.category === item.value }]" @click="filters.category = item.value; loadListings()">{{ item.label }}</button></div><small>{{ listingPage.total }} 件好物正在等待新主人</small></div>
        <div v-if="notice" class="flash good" role="status">✓ {{ notice }} <button @click="notice = ''">×</button></div>
        <div v-if="error" class="flash bad" role="alert">! {{ error }} <button @click="error = ''">×</button></div>
        <div v-if="loading" class="empty">正在为你找好物…</div>
        <div v-else-if="listings.length" class="grid">
          <article v-for="item in listings" :key="item.productId" class="card">
            <div class="photo"><img v-if="item.images.length" :src="item.images[0]" :alt="item.title" /><div v-else class="placeholder"><b>{{ item.category === 'TEXTBOOK' ? '知' : item.category === 'ELECTRONICS' ? '电' : '物' }}</b><small>{{ label(categories, item.category) }}</small></div><span>{{ label(conditions, item.condition) }}</span></div>
            <div class="card-copy"><small class="category">{{ label(categories, item.category) }}</small><h3>{{ item.title }}</h3><p>{{ item.description }}</p><div class="price-row"><b>¥{{ Number(item.price).toFixed(2) }}</b><small>{{ item.sellerName }}</small></div><small class="pickup">⌖ {{ item.pickupLocation }}</small><button v-if="!user || user.userId !== item.sellerId" class="order-button" @click="startOrder(item)">联系并下单　↗</button><div v-if="user && (user.userId === item.sellerId || isAdmin)" class="card-actions"><button v-if="user.userId === item.sellerId" @click="resetProduct(item)">编辑</button><button @click="takeDown(item)">{{ isAdmin ? '违规下架' : '下架商品' }}</button></div></div>
          </article>
        </div>
        <div v-else class="empty"><b>还没有找到合适的好物</b><small>试试其他关键词，或者换个分类看看。</small></div>
        <div v-if="listingPage.page < listingPage.pages" class="load-more"><button class="button dark" :disabled="loading" @click="loadListings(listingPage.page + 1, true)">加载更多</button></div>
      </section>

      <section id="guide" class="guide"><div><b>01</b><strong>发现好物</strong><small>分类和关键词，轻松找到需要的东西</small></div><i>→</i><div><b>02</b><strong>联系卖家</strong><small>下单后查看联系信息，约好校园取货</small></div><i>→</i><div><b>03</b><strong>完成交换</strong><small>当面确认物品，完成这次友好交易</small></div></section>

      <section v-if="isAdmin" id="users" class="admin"><div class="section-title"><div><span class="eyebrow pale">ADMIN</span><h2>用户管理</h2></div><button class="button quiet" @click="loadUsers">刷新列表</button></div><div class="table-scroll"><table><thead><tr><th>昵称</th><th>用户名</th><th>联系电话</th><th>状态</th><th></th></tr></thead><tbody><tr v-for="item in users" :key="item.userId"><td>{{ item.displayName }}</td><td>{{ item.username }} <small v-if="item.role === 'ADMIN'">管理员</small></td><td>{{ item.phone || '—' }}</td><td>{{ item.active ? '正常' : '已停用' }}</td><td><button v-if="item.role !== 'ADMIN'" class="table-action" @click="toggleUser(item)">{{ item.active ? '停用账号' : '恢复账号' }}</button></td></tr></tbody></table></div></section>
    </main>

    <footer><a class="brand" href="#top"><span class="brand-icon">拾</span><span><b>校园拾集</b><small>CAMPUS SWAP</small></span></a><span>让每一件好物，都有下一段故事。</span><small>校园二手交易平台 · 毕业设计项目</small></footer>

    <div v-if="authOpen" class="veil" @click.self="authOpen = false"><section class="dialog" role="dialog" aria-modal="true"><button class="close" @click="authOpen = false">×</button><span class="eyebrow pale">WELCOME TO CAMPUS SWAP</span><h2>{{ authMode === 'login' ? '欢迎回来' : '创建你的账号' }}</h2><p>{{ authMode === 'login' ? '登录后发布闲置、管理订单' : '加入校园里的闲置交换' }}</p><form class="form" @submit.prevent="submitAuth"><label>用户名<input v-model.trim="auth.username" required minlength="4" maxlength="32" autocomplete="username" /></label><label>密码<input v-model="auth.password" type="password" required minlength="8" maxlength="72" autocomplete="current-password" /></label><template v-if="authMode === 'register'"><label>昵称<input v-model.trim="auth.displayName" required maxlength="40" /></label><label>手机号<input v-model.trim="auth.phone" required pattern="1[3-9][0-9]{9}" /></label></template><button class="button green full">{{ authMode === 'login' ? '登录' : '注册并继续' }}</button></form><button class="switch" @click="authMode = authMode === 'login' ? 'register' : 'login'">{{ authMode === 'login' ? '还没有账号？立即注册' : '已经有账号？去登录' }}</button></section></div>
    <div v-if="profileOpen" class="veil" @click.self="profileOpen = false"><section class="dialog" role="dialog" aria-modal="true"><button class="close" @click="profileOpen = false">×</button><span class="eyebrow pale">YOUR CAMPUS PROFILE</span><h2>个人资料</h2><p>更新同学联系你时看到的基本信息。</p><form class="form" @submit.prevent="saveProfile"><label>昵称<input v-model.trim="profile.displayName" required maxlength="40" /></label><label>手机号<input v-model.trim="profile.phone" required pattern="1[3-9][0-9]{9}" /></label><button class="button green full">保存资料</button></form></section></div>
    <div v-if="orderOpen" class="veil" @click.self="orderOpen = false"><section class="dialog" role="dialog" aria-modal="true"><button class="close" @click="orderOpen = false">×</button><span class="eyebrow pale">MAKE A PLAN</span><h2>联系卖家</h2><p>{{ orderProduct?.title }} · ¥{{ Number(orderProduct?.price || 0).toFixed(2) }}</p><form class="form" @submit.prevent="submitOrder"><label>联系人<input v-model.trim="orderForm.contactName" required maxlength="40" /></label><label>联系电话<input v-model.trim="orderForm.contactPhone" required pattern="1[3-9][0-9]{9}" /></label><label>给卖家的备注<textarea v-model.trim="orderForm.note" maxlength="500" rows="3" placeholder="约定取货时间或补充说明"></textarea></label><button class="button green full">提交订单</button></form></section></div>
    <div v-if="ordersOpen" class="veil" @click.self="ordersOpen = false"><section class="dialog wide" role="dialog" aria-modal="true"><button class="close" @click="ordersOpen = false">×</button><span class="eyebrow pale">YOUR EXCHANGES</span><h2>我的订单</h2><p>联系信息仅对订单双方显示，请通过线下方式约定取货。</p><div v-if="!orders.length" class="empty compact">还没有订单记录</div><article v-for="item in orders" :key="item.orderId" class="order-card"><div class="order-top"><div><b>{{ item.productTitle }}</b><small>订单 {{ item.orderId.slice(0, 8) }} · ¥{{ Number(item.productPrice).toFixed(2) }}</small></div><span :class="['order-status', item.status === 'COMPLETED' ? 'finished' : item.status === 'CANCELLED' ? 'cancelled' : '']">{{ item.status === 'PENDING_CONFIRMATION' ? '待确认' : item.status === 'CONFIRMED' ? '已确认' : item.status === 'COMPLETED' ? '已完成' : '已取消' }}</span></div><div class="order-contact">联系人：{{ item.contactName }}　{{ item.contactPhone }}<small v-if="item.note">备注：{{ item.note }}</small></div><div class="order-actions"><button v-if="item.status === 'PENDING_CONFIRMATION' && user.userId === item.buyerId" @click="updateOrder(item, 'cancel')">取消订单</button><template v-if="item.status === 'PENDING_CONFIRMATION' && user.userId === item.sellerId"><button @click="updateOrder(item, 'confirm')">确认订单</button><button @click="updateOrder(item, 'cancel')">拒绝订单</button></template><template v-if="item.status === 'CONFIRMED' && user.userId === item.sellerId"><button @click="updateOrder(item, 'complete')">标记已完成</button><button @click="cancelConfirmed(item)">协商取消</button></template></div></article></section></div>
    <div v-if="editorOpen" class="veil" @click.self="editorOpen = false"><section class="dialog wide" role="dialog" aria-modal="true"><button class="close" @click="editorOpen = false">×</button><span class="eyebrow pale">GIVE IT A NEW STORY</span><h2>{{ isEditing ? '编辑商品' : '发布一件闲置' }}</h2><p>把商品情况写清楚，让同学更放心。</p><form class="form" @submit.prevent="saveProduct"><label>商品名称<input v-model.trim="product.title" required minlength="2" maxlength="80" /></label><label>商品描述<textarea v-model.trim="product.description" required minlength="5" maxlength="2000" rows="3"></textarea></label><div class="form-row"><label>分类<select v-model="product.category"><option v-for="item in categories.slice(1)" :key="item.value" :value="item.value">{{ item.label }}</option></select></label><label>成色<select v-model="product.condition"><option v-for="item in conditions" :key="item.value" :value="item.value">{{ item.label }}</option></select></label></div><div class="form-row"><label>价格（元）<input v-model="product.price" type="number" min="0.01" max="99999999" step="0.01" required /></label><label>取货地点<input v-model.trim="product.pickupLocation" maxlength="120" required /></label></div><label v-if="!isEditing">商品图片 <small class="hint">最多 3 张 PNG/JPEG，每张不超过 5 MB</small><input type="file" accept="image/png,image/jpeg" multiple @change="chooseImages" /></label><button class="button green full">{{ isEditing ? '保存修改' : '发布商品' }}</button></form></section></div>
  </div>
</template>
