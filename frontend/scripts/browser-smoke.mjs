import { access } from 'node:fs/promises'
import { chromium } from 'playwright'

const candidates = [
  process.env.CHROME_PATH,
  'C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe',
  'C:\\Program Files (x86)\\Microsoft\\Edge\\Application\\msedge.exe',
].filter(Boolean)
let executablePath
for (const candidate of candidates) {
  try { await access(candidate); executablePath = candidate; break } catch { /* try the next installed browser */ }
}
if (!executablePath) throw new Error('Set CHROME_PATH to an installed Chrome or Edge executable.')

const adminPassword = process.env.SCHOOLSWAP_ADMIN_PASSWORD
if (!adminPassword) throw new Error('Set SCHOOLSWAP_ADMIN_PASSWORD in the current-user environment.')
const browser = await chromium.launch({ headless: true, executablePath })
try {
  const sellerPage = await browser.newPage()
  await sellerPage.goto('http://127.0.0.1:5173')
  const suffix = `${Date.now().toString().slice(-10)}${Math.random().toString(36).slice(2, 8)}`
  const sellerName = `seller${suffix}`
  await sellerPage.getByRole('button', { name: '免费注册' }).click()
  await sellerPage.getByLabel('用户名').fill(sellerName)
  await sellerPage.getByLabel('密码').fill('CampusPass9!')
  await sellerPage.getByLabel('昵称').fill('卖家小林')
  await sellerPage.getByLabel('手机号').fill('13800000010')
  await sellerPage.getByRole('button', { name: '注册并继续' }).click()
  await sellerPage.getByText('你好，卖家小林').waitFor()

  await sellerPage.getByRole('button', { name: /发布闲置/ }).click()
  const listingTitle = `浏览器验收教材${suffix}`
  await sellerPage.getByLabel('商品名称').fill(listingTitle)
  await sellerPage.getByLabel('商品描述').fill('浏览器自动验收用的九成新教材')
  await sellerPage.locator('.dialog').getByLabel('分类').selectOption('TEXTBOOK')
  await sellerPage.locator('.dialog').getByLabel('成色').selectOption('GOOD')
  await sellerPage.getByLabel('价格（元）').fill('19.50')
  await sellerPage.getByLabel('取货地点').fill('图书馆门口')
  await sellerPage.getByRole('button', { name: '发布商品' }).click()
  await sellerPage.getByText('商品发布成功').waitFor()

  const buyerPage = await browser.newPage()
  await buyerPage.goto('http://127.0.0.1:5173')
  await buyerPage.getByRole('button', { name: '免费注册' }).click()
  await buyerPage.getByLabel('用户名').fill(`buyer${suffix}`)
  await buyerPage.getByLabel('密码').fill('CampusPass9!')
  await buyerPage.getByLabel('昵称').fill('买家小周')
  await buyerPage.getByLabel('手机号').fill('13800000011')
  await buyerPage.getByRole('button', { name: '注册并继续' }).click()
  await buyerPage.getByText('你好，买家小周').waitFor()
  const search = buyerPage.getByPlaceholder('搜一搜书名、数码或关键词')
  await search.fill(listingTitle)
  await search.press('Enter')
  await buyerPage.getByRole('heading', { name: listingTitle }).waitFor()
  await buyerPage.getByRole('button', { name: '联系并下单' }).click()
  await buyerPage.getByRole('button', { name: '提交订单' }).click()
  await buyerPage.getByText('订单已提交，等待卖家确认').waitFor()
  await buyerPage.getByRole('button', { name: '我的订单' }).click()
  await buyerPage.getByText('待确认').waitFor()

  await sellerPage.getByRole('button', { name: '我的订单' }).click()
  await sellerPage.getByRole('button', { name: '确认订单' }).click()
  await sellerPage.getByText('已确认').waitFor()
  await sellerPage.getByRole('button', { name: '标记已完成' }).click()
  await sellerPage.getByText('已完成').waitFor()

  await sellerPage.locator('.dialog').getByRole('button', { name: '×' }).click()
  await sellerPage.getByRole('button', { name: /发布闲置/ }).click()
  const cancelTitle = `浏览器验收取消教材${suffix}`
  await sellerPage.getByLabel('商品名称').fill(cancelTitle)
  await sellerPage.getByLabel('商品描述').fill('浏览器自动验收取消流程用教材')
  await sellerPage.locator('.dialog').getByLabel('分类').selectOption('TEXTBOOK')
  await sellerPage.locator('.dialog').getByLabel('成色').selectOption('GOOD')
  await sellerPage.getByLabel('价格（元）').fill('9.50')
  await sellerPage.getByLabel('取货地点').fill('图书馆门口')
  await sellerPage.getByRole('button', { name: '发布商品' }).click()
  await sellerPage.getByText('商品发布成功').waitFor()

  await buyerPage.locator('.dialog').getByRole('button', { name: '×' }).click()
  await search.fill(cancelTitle)
  await search.press('Enter')
  await buyerPage.getByRole('heading', { name: cancelTitle }).waitFor()
  await buyerPage.getByRole('button', { name: '联系并下单' }).click()
  await buyerPage.getByRole('button', { name: '提交订单' }).click()
  await buyerPage.getByText('订单已提交，等待卖家确认').waitFor()
  await buyerPage.getByRole('button', { name: '我的订单' }).click()
  const cancelledOrder = buyerPage.locator('.order-card').filter({ hasText: cancelTitle })
  await cancelledOrder.getByRole('button', { name: '取消订单' }).click()
  await cancelledOrder.getByText('已取消').waitFor()

  const adminPage = await browser.newPage()
  await adminPage.goto('http://127.0.0.1:5173')
  await adminPage.getByRole('button', { name: '登录' }).click()
  await adminPage.getByLabel('用户名').fill('admin')
  await adminPage.getByLabel('密码').fill(adminPassword)
  await adminPage.getByRole('button', { name: '登录', exact: true }).last().click()
  await adminPage.getByRole('link', { name: '用户管理' }).click()
  const sellerRow = adminPage.locator('tr').filter({ hasText: sellerName })
  await sellerRow.getByRole('button', { name: '停用账号' }).click()
  await sellerRow.getByText('已停用').waitFor()
  await sellerRow.getByRole('button', { name: '恢复账号' }).click()
  await sellerRow.getByText('正常').waitFor()
  console.log('PASS: registration, listing publish, search, order completion/cancellation, and admin account management')
} finally {
  await browser.close()
}
