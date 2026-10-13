import { useState } from 'react'
import { NavLink, useLocation, useNavigate } from 'react-router-dom'
import {
  ArrowDownRight,
  ArrowUpRight,
  Banknote,
  Bell,
  Boxes,
  ChartColumn,
  Check,
  ChevronDown,
  CircleHelp,
  Clock3,
  CreditCard,
  LayoutDashboard,
  ListFilter,
  LockKeyhole,
  LogOut,
  Menu,
  Package,
  Plus,
  Receipt,
  Search,
  Settings,
  ShoppingCart,
  Trash2,
  Truck,
  UserRound,
  X,
} from 'lucide-react'
import '../styles/pos.css'

const navigation = [
  { label: 'Overview', path: '/', icon: LayoutDashboard },
  { label: 'Checkout', path: '/checkout', icon: ShoppingCart },
  { label: 'Products', path: '/products', icon: Package },
  { label: 'Inventory', path: '/inventory', icon: Boxes },
  { label: 'Sales', path: '/sales', icon: Receipt },
  { label: 'Suppliers', path: '/suppliers', icon: Truck },
  { label: 'Reports', path: '/reports', icon: ChartColumn },
]

const pageContent = {
  products: {
    title: 'Products',
    description: 'Manage your store catalog and pricing.',
    action: 'Add product',
    stats: [['Products', '1,284', 'Across 12 categories'], ['Low stock', '18', 'Needs a reorder'], ['Avg. margin', '32.4%', 'Across active items']],
    columns: ['Product', 'SKU', 'Category', 'Price', 'Stock', 'Status'],
    rows: [
      ['Organic whole milk', 'DRY-1042', 'Dairy', '$4.29', '24 units', 'Active'],
      ['Sourdough loaf', 'BAK-2081', 'Bakery', '$5.50', '8 units', 'Low stock'],
      ['Fuji apples', 'PRD-3310', 'Produce', '$1.29 / lb', '86 units', 'Active'],
      ['Free-range eggs', 'DRY-1077', 'Dairy', '$6.79', '3 units', 'Low stock'],
      ['Cold brew coffee', 'BEV-4103', 'Beverages', '$4.95', '31 units', 'Active'],
    ],
  },
  inventory: {
    title: 'Inventory',
    description: 'Keep stock levels accurate and ready for replenishment.',
    action: 'Adjust stock',
    stats: [['On hand', '8,420', 'Units across store'], ['Reorder alerts', '18', 'Items at or below minimum'], ['Inventory value', '$42,860', 'At current cost']],
    columns: ['Product', 'SKU', 'On hand', 'Reorder at', 'Last counted', 'Status'],
    rows: [
      ['Organic whole milk', 'DRY-1042', '24', '12', 'Today, 8:42 AM', 'Healthy'],
      ['Sourdough loaf', 'BAK-2081', '8', '10', 'Today, 8:35 AM', 'Reorder'],
      ['Fuji apples', 'PRD-3310', '86', '25', 'Yesterday', 'Healthy'],
      ['Free-range eggs', 'DRY-1077', '3', '12', 'Today, 8:38 AM', 'Reorder'],
      ['Cold brew coffee', 'BEV-4103', '31', '10', 'Yesterday', 'Healthy'],
    ],
  },
  sales: {
    title: 'Sales',
    description: 'Review transactions and payment activity.',
    action: 'Export sales',
    stats: [['Net sales', '$8,492.60', '+12.8% vs. yesterday'], ['Transactions', '246', 'Today'], ['Average basket', '$34.52', '+$2.14 this week']],
    columns: ['Receipt', 'Time', 'Cashier', 'Items', 'Payment', 'Total'],
    rows: [
      ['#10482', '10:42 AM', 'Jamie Chen', '6 items', 'Card', '$42.18'],
      ['#10481', '10:39 AM', 'Morgan Lee', '3 items', 'Cash', '$18.70'],
      ['#10480', '10:31 AM', 'Jamie Chen', '11 items', 'Card', '$76.42'],
      ['#10479', '10:24 AM', 'Taylor Reed', '2 items', 'Card', '$12.58'],
      ['#10478', '10:18 AM', 'Morgan Lee', '8 items', 'Cash', '$53.09'],
    ],
  },
  suppliers: {
    title: 'Suppliers',
    description: 'Manage vendors, contacts, and incoming orders.',
    action: 'Add supplier',
    stats: [['Active suppliers', '32', 'Across 8 categories'], ['Open orders', '6', '2 due this week'], ['Spend this month', '$18,240', 'Across all vendors']],
    columns: ['Supplier', 'Contact', 'Category', 'Open orders', 'Last delivery', 'Status'],
    rows: [
      ['Valley Dairy Co.', 'orders@valleydairy.com', 'Dairy', '2', 'Oct 12, 2026', 'Active'],
      ['Northside Bakery', 'Mia Torres', 'Bakery', '1', 'Oct 12, 2026', 'Active'],
      ['Fresh Fields Produce', 'Lee Morgan', 'Produce', '3', 'Oct 11, 2026', 'Active'],
      ['Harbor Coffee Roasters', 'orders@harbor.coffee', 'Beverages', '0', 'Oct 08, 2026', 'Active'],
    ],
  },
  reports: {
    title: 'Reports',
    description: 'A quick read on store performance and operations.',
    action: 'Download report',
    stats: [['Gross sales', '$58,430', '+8.2% this month'], ['Gross profit', '$18,906', '32.4% margin'], ['Items sold', '6,842', '+4.7% this month']],
    columns: ['Report', 'Period', 'Updated', 'Owner', ''],
    rows: [
      ['Daily sales summary', 'Today', '10:45 AM', 'System', 'View report'],
      ['Product performance', 'This week', 'Today, 9:00 AM', 'System', 'View report'],
      ['Inventory valuation', 'This month', 'Oct 12, 2026', 'Jamie Chen', 'View report'],
      ['Tax summary', 'Q3 2026', 'Oct 01, 2026', 'System', 'View report'],
    ],
  },
}

const products = [
  { name: 'Organic whole milk', category: 'Dairy', price: 4.29, stock: '24 in stock' },
  { name: 'Sourdough loaf', category: 'Bakery', price: 5.5, stock: '8 in stock' },
  { name: 'Fuji apples', category: 'Produce', price: 1.29, stock: '86 in stock' },
  { name: 'Free-range eggs', category: 'Dairy', price: 6.79, stock: '3 in stock' },
  { name: 'Cold brew coffee', category: 'Beverages', price: 4.95, stock: '31 in stock' },
  { name: 'Baby spinach', category: 'Produce', price: 3.49, stock: '19 in stock' },
]

function AppSidebar({ onNavigate }) {
  return (
    <aside className="sidebar">
      <NavLink to="/" className="brand" onClick={onNavigate}>
        <span className="brand-mark"><Boxes size={19} strokeWidth={2.2} /></span>
        <span>grove<span className="brand-light">market</span><small>STORE OPERATIONS</small></span>
      </NavLink>
      <div className="store-switcher">
        <span className="store-avatar">G</span>
        <span className="store-name">Grove Market<small>Downtown store</small></span>
        <ChevronDown size={16} />
      </div>
      <p className="nav-label">WORKSPACE</p>
      <nav className="primary-nav" aria-label="Main navigation">
        {navigation.map(({ label, path, icon: Icon }) => (
          <NavLink
            end={path === '/'}
            key={path}
            to={path}
            onClick={onNavigate}
            className={({ isActive }) => `nav-link${isActive ? ' active' : ''}`}
          >
            <Icon size={18} strokeWidth={1.8} />
            <span>{label}</span>
            {label === 'Inventory' && <span className="nav-count">18</span>}
          </NavLink>
        ))}
      </nav>
      <div className="sidebar-bottom">
        <NavLink to="/settings" className="nav-link" onClick={onNavigate}><Settings size={18} />Settings</NavLink>
        <NavLink to="/help" className="nav-link" onClick={onNavigate}><CircleHelp size={18} />Help center</NavLink>
        <div className="profile-row">
          <span className="profile-avatar">JC</span>
          <span className="profile-name">Jamie Chen<small>Store manager</small></span>
          <NavLink to="/auth" aria-label="Sign out" title="Sign out" className="icon-button quiet"><LogOut size={17} /></NavLink>
        </div>
      </div>
    </aside>
  )
}

function Topbar({ title, search, setSearch, onMenu }) {
  return (
    <header className="topbar">
      <button type="button" className="icon-button mobile-menu" aria-label="Open navigation" onClick={onMenu}><Menu size={20} /></button>
      <div className="breadcrumbs"><span>Grove Market</span><span className="crumb-slash">/</span><strong>{title}</strong></div>
      <label className="global-search">
        <Search size={17} />
        <input value={search} onChange={(event) => setSearch(event.target.value)} placeholder="Search this page" />
        <kbd>/</kbd>
      </label>
      <button type="button" className="icon-button notification-button" aria-label="Notifications"><Bell size={18} /><i /></button>
      <button type="button" className="top-user"><span className="profile-avatar">JC</span><ChevronDown size={15} /></button>
    </header>
  )
}

function PageHeading({ eyebrow = 'STORE OPERATIONS', title, description, action, onAction }) {
  return (
    <div className="page-heading">
      <div><p className="eyebrow">{eyebrow}</p><h1>{title}</h1><p className="page-description">{description}</p></div>
      {action && <button type="button" className="button-primary" onClick={onAction}><Plus size={17} />{action}</button>}
    </div>
  )
}

function Metric({ label, value, note, trend }) {
  const down = trend === 'down'
  return (
    <div className="metric">
      <p className="metric-label">{label}</p>
      <div className="metric-main"><strong>{value}</strong>{trend && <span className={`trend ${down ? 'negative' : ''}`}>{down ? <ArrowDownRight size={14} /> : <ArrowUpRight size={14} />}{note}</span>}</div>
      {!trend && <p className="metric-note">{note}</p>}
    </div>
  )
}

function OverviewPage() {
  const weekly = [42, 60, 51, 76, 57, 89, 68]
  return (
    <>
      <PageHeading title="Good morning, Jamie" description="Here’s what’s happening at your store today." />
      <div className="metric-grid overview-metrics">
        <Metric label="Today's sales" value="$8,492.60" note="12.8%" trend="up" />
        <Metric label="Transactions" value="246" note="8.4%" trend="up" />
        <Metric label="Average basket" value="$34.52" note="2.1%" trend="up" />
        <Metric label="Items to reorder" value="18" note="4 more than yesterday" trend="down" />
      </div>
      <div className="overview-grid">
        <section className="panel sales-panel">
          <div className="panel-heading"><div><h2>Sales overview</h2><p>Daily revenue for this week</p></div><button className="select-button" type="button">This week<ChevronDown size={15} /></button></div>
          <div className="chart-total"><strong>$42,680</strong><span className="trend"><ArrowUpRight size={14} />8.2%</span><small>vs. last week</small></div>
          <div className="bar-chart" aria-label="Sales by day">
            {weekly.map((height, index) => <div className="chart-column" key={index}><span className="bar-value">${Math.round(height * 6.1)}k</span><div className={`chart-bar${index === 5 ? ' highlight' : ''}`} style={{ height: `${height}%` }} /><small>{['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'][index]}</small></div>)}
          </div>
        </section>
        <section className="panel attention-panel">
          <div className="panel-heading"><div><h2>Needs attention</h2><p>Keep your shelves ready</p></div><span className="attention-count">3</span></div>
          <div className="attention-list">
            <div className="attention-item"><span className="attention-dot red" /><span><strong>Free-range eggs</strong><small>3 units left · reorder at 12</small></span><button aria-label="Open inventory" className="icon-button quiet"><ArrowUpRight size={16} /></button></div>
            <div className="attention-item"><span className="attention-dot amber" /><span><strong>Sourdough loaf</strong><small>8 units left · reorder at 10</small></span><button aria-label="Open inventory" className="icon-button quiet"><ArrowUpRight size={16} /></button></div>
            <div className="attention-item"><span className="attention-dot blue" /><span><strong>2 purchase orders</strong><small>Expected delivery today</small></span><button aria-label="Open suppliers" className="icon-button quiet"><ArrowUpRight size={16} /></button></div>
          </div>
        </section>
      </div>
      <section className="panel recent-panel">
        <div className="panel-heading"><div><h2>Recent sales</h2><p>Latest completed transactions</p></div><NavLink className="text-link" to="/sales">View all sales<ArrowUpRight size={15} /></NavLink></div>
        <DataTable columns={['Receipt', 'Time', 'Cashier', 'Items', 'Payment', 'Total']} rows={pageContent.sales.rows.slice(0, 4)} />
      </section>
    </>
  )
}

function DataTable({ columns, rows, query = '' }) {
  const filteredRows = rows.filter((row) => row.join(' ').toLowerCase().includes(query.toLowerCase()))
  return (
    <div className="table-wrap"><table><thead><tr>{columns.map((column, index) => <th key={`${column}-${index}`}>{column}</th>)}</tr></thead><tbody>
      {filteredRows.map((row, rowIndex) => <tr key={`${row[0]}-${rowIndex}`}>{row.map((value, columnIndex) => <td key={`${columnIndex}-${value}`}>{columnIndex === row.length - 1 && ['Active', 'Healthy', 'Reorder', 'Low stock'].includes(value) ? <span className={`status-pill ${value === 'Active' || value === 'Healthy' ? 'status-good' : 'status-warning'}`}><i />{value}</span> : value}</td>)}</tr>)}
      {filteredRows.length === 0 && <tr><td colSpan={columns.length} className="empty-state">No matching records.</td></tr>}
    </tbody></table></div>
  )
}

function FeaturePage({ type, query }) {
  const content = pageContent[type]
  const [rows, setRows] = useState(content.rows)
  const [showForm, setShowForm] = useState(false)
  const [draft, setDraft] = useState('')
  const [notice, setNotice] = useState('')

  function submitNewRecord(event) {
    event.preventDefault()
    if (!draft.trim()) return
    setRows([[draft.trim(), ...content.columns.slice(1).map(() => '—')], ...rows])
    setDraft('')
    setShowForm(false)
    setNotice(`${content.title.slice(0, -1)} added`)
    window.setTimeout(() => setNotice(''), 2600)
  }

  return (
    <>
      <PageHeading title={content.title} description={content.description} action={content.action} onAction={() => setShowForm((visible) => !visible)} />
      {notice && <div className="inline-notice"><Check size={16} />{notice}</div>}
      {showForm && <form className="quick-form" onSubmit={submitNewRecord}><label>{content.title === 'Inventory' ? 'Product or SKU' : `${content.title.slice(0, -1)} name`}<input autoFocus value={draft} onChange={(event) => setDraft(event.target.value)} placeholder="Enter a name" /></label><div><button type="button" className="button-secondary" onClick={() => setShowForm(false)}>Cancel</button><button className="button-primary" type="submit"><Check size={16} />Save</button></div></form>}
      <div className="metric-grid feature-metrics">{content.stats.map(([label, value, note]) => <Metric key={label} label={label} value={value} note={note} />)}</div>
      <section className="panel data-panel">
        <div className="panel-heading"><div><h2>{type === 'sales' ? 'Recent transactions' : type === 'reports' ? 'Available reports' : `All ${content.title.toLowerCase()}`}</h2><p>{rows.length} records</p></div><button type="button" className="select-button"><ListFilter size={15} />Filter</button></div>
        <DataTable columns={content.columns} rows={rows} query={query} />
        <div className="table-footer"><span>Showing {rows.filter((row) => row.join(' ').toLowerCase().includes(query.toLowerCase())).length} of {rows.length} records</span><div><button type="button" disabled>Previous</button><span className="page-number">1</span><button type="button" disabled>Next</button></div></div>
      </section>
    </>
  )
}

function CheckoutPage() {
  const [cart, setCart] = useState([])
  const [filter, setFilter] = useState('All items')
  const [completed, setCompleted] = useState(false)
  const categories = ['All items', 'Produce', 'Dairy', 'Bakery', 'Beverages']
  const shownProducts = products.filter((product) => filter === 'All items' || product.category === filter)
  const subtotal = cart.reduce((total, item) => total + item.price * item.quantity, 0)
  const tax = subtotal * 0.0825

  function addProduct(product) {
    setCompleted(false)
    setCart((current) => {
      const existing = current.find((item) => item.name === product.name)
      return existing ? current.map((item) => item.name === product.name ? { ...item, quantity: item.quantity + 1 } : item) : [...current, { ...product, quantity: 1 }]
    })
  }

  function changeQuantity(name, change) {
    setCart((current) => current.map((item) => item.name === name ? { ...item, quantity: item.quantity + change } : item).filter((item) => item.quantity > 0))
  }

  return (
    <>
      <PageHeading title="Checkout" description="Create a sale and take payment." />
      <div className="checkout-layout">
        <section className="panel product-picker">
          <div className="picker-toolbar"><label className="picker-search"><Search size={16} /><input placeholder="Find a product" /></label><button className="scan-button" type="button"><span className="scan-glyph">▥</span>Scan barcode</button></div>
          <div className="category-tabs">{categories.map((category) => <button key={category} type="button" className={filter === category ? 'selected' : ''} onClick={() => setFilter(category)}>{category}</button>)}</div>
          <div className="product-grid">{shownProducts.map((product, index) => <button className="product-tile" type="button" key={product.name} onClick={() => addProduct(product)}><span className={`product-color product-tone-${index % 6}`}><Package size={22} strokeWidth={1.6} /></span><span className="tile-category">{product.category}</span><strong>{product.name}</strong><small>{product.stock}</small><span className="tile-price">${product.price.toFixed(2)}</span></button>)}</div>
        </section>
        <section className="panel cart-panel">
          <div className="cart-heading"><div><h2>Current sale</h2><p>Receipt #10483 <span className="live-dot" />Open</p></div><button type="button" className="icon-button quiet" aria-label="Clear cart" onClick={() => setCart([])}><Trash2 size={17} /></button></div>
          {completed ? <div className="sale-complete"><span><Check size={22} /></span><h3>Sale complete</h3><p>Payment was recorded successfully.</p><button type="button" className="button-secondary" onClick={() => setCompleted(false)}>Start next sale</button></div> : <>
            <div className="cart-items">{cart.length === 0 ? <div className="cart-empty"><ShoppingCart size={24} /><p>Your sale is empty</p><small>Select products to add them here</small></div> : cart.map((item) => <div className="cart-line" key={item.name}><span className="cart-line-icon"><Package size={16} /></span><span className="cart-line-info"><strong>{item.name}</strong><small>${item.price.toFixed(2)} each</small></span><div className="quantity-control"><button type="button" aria-label={`Remove one ${item.name}`} onClick={() => changeQuantity(item.name, -1)}>−</button><span>{item.quantity}</span><button type="button" aria-label={`Add one ${item.name}`} onClick={() => changeQuantity(item.name, 1)}>+</button></div><strong className="line-total">${(item.price * item.quantity).toFixed(2)}</strong></div>)}</div>
            <div className="cart-bottom"><div className="totals-row"><span>Subtotal</span><strong>${subtotal.toFixed(2)}</strong></div><div className="totals-row"><span>Tax <small>(8.25%)</small></span><strong>${tax.toFixed(2)}</strong></div><div className="totals-row total-due"><span>Total due</span><strong>${(subtotal + tax).toFixed(2)}</strong></div><p className="payment-label">PAYMENT METHOD</p><div className="payment-options"><button className="payment-option selected" type="button"><CreditCard size={17} />Card</button><button className="payment-option" type="button"><Banknote size={17} />Cash</button></div><button type="button" className="charge-button" disabled={cart.length === 0} onClick={() => { setCart([]); setCompleted(true) }}>Charge ${(subtotal + tax).toFixed(2)}<ArrowUpRight size={17} /></button></div>
          </>}
        </section>
      </div>
    </>
  )
}

function AuthPage() {
  const navigate = useNavigate()
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  function signIn(event) {
    event.preventDefault()
    navigate('/')
  }

  return <main className="auth-screen"><div className="auth-aside"><NavLink to="/" className="brand"><span className="brand-mark"><Boxes size={19} /></span><span>grove<span className="brand-light">market</span><small>STORE OPERATIONS</small></span></NavLink><div className="auth-message"><span className="auth-accent-line" /><p>YOUR STORE, IN GOOD HANDS</p><h1>Make every<br />day run <em>smoothly.</em></h1><span>One clear view of your products, people, and sales.</span></div><small className="auth-copyright">Grove Market POS · 2026</small></div><section className="auth-form-side"><form className="auth-form" onSubmit={signIn}><div className="auth-mobile-brand"><span className="brand-mark"><Boxes size={19} /></span>Grove Market</div><p className="eyebrow">WELCOME BACK</p><h2>Sign in to your store</h2><p className="auth-subtitle">Use your manager account to continue.</p><label>Email address<input type="email" required autoComplete="username" value={email} onChange={(event) => setEmail(event.target.value)} placeholder="you@store.com" /></label><label>Password<div className="password-input"><input type="password" required autoComplete="current-password" value={password} onChange={(event) => setPassword(event.target.value)} placeholder="Enter your password" /><LockKeyhole size={16} /></div></label><div className="remember-row"><label><input type="checkbox" />Keep me signed in</label><button type="button" className="text-button">Forgot password?</button></div><button type="submit" className="button-primary sign-in-button">Sign in<ArrowUpRight size={17} /></button><p className="auth-help">Need access? Contact your store administrator.</p></form></section></main>
}

function PosApp() {
  const location = useLocation()
  const [search, setSearch] = useState('')
  const [mobileNavOpen, setMobileNavOpen] = useState(false)
  const route = location.pathname.split('/')[1] || 'overview'
  const pageTitles = { overview: 'Overview', checkout: 'Checkout', ...Object.fromEntries(Object.entries(pageContent).map(([key, value]) => [key, value.title])) }
  const title = pageTitles[route] || (route === 'auth' ? 'Sign in' : 'Overview')

  if (route === 'auth') return <AuthPage />
  let view
  if (route === 'overview') view = <OverviewPage />
  else if (route === 'checkout') view = <CheckoutPage />
  else if (pageContent[route]) view = <FeaturePage key={route} type={route} query={search} />
  else view = <OverviewPage />

  return <div className="app-shell"><div className={`sidebar-backdrop${mobileNavOpen ? ' visible' : ''}`} onClick={() => setMobileNavOpen(false)} /><div className={`sidebar-frame${mobileNavOpen ? ' open' : ''}`}><AppSidebar onNavigate={() => setMobileNavOpen(false)} /></div><div className="main-column"><Topbar title={title} search={search} setSearch={setSearch} onMenu={() => setMobileNavOpen(true)} /><main className="page-content">{view}</main><footer className="app-footer"><span>Grove Market POS</span><span><Clock3 size={14} />Last synced just now</span></footer></div></div>
}

export default PosApp