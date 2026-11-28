import { useEffect, useState } from 'react'
import { useAuth } from '../context/AuthContext'
import StatCard from '../components/StatCard'
import LoadingSpinner from '../components/LoadingSpinner'
import CreateAssetModal from '../components/CreateAssetModal'
import ViewAssetModal from '../components/ViewAssetModal'
import { assetsApi, ordersApi, licensesApi, authApi } from '../api/client'
import {
  Package, ShoppingCart, FileText, Users, TrendingUp, DollarSign,
  ArrowRight, Plus, CheckCircle, Clock, Shield, Server, RefreshCw
} from 'lucide-react'
import { Link } from 'react-router-dom'
import toast from 'react-hot-toast'

export default function DashboardPage() {
  const { user, isAdmin, isCreator, isBuyer } = useAuth()
  const [stats, setStats] = useState(null)
  const [recentOrders, setRecentOrders] = useState([])
  const [recentAssets, setRecentAssets] = useState([])
  const [recentLicenses, setRecentLicenses] = useState([])
  const [loading, setLoading] = useState(true)
  const [createOpen, setCreateOpen] = useState(false)
  const [selectedAsset, setSelectedAsset] = useState(null)

  const loadData = async () => {
    setLoading(true)
    try {
      if (isAdmin()) {
        const [usersRes, ordersRes, assetsRes] = await Promise.allSettled([
          authApi.getUsers(),
          ordersApi.getAll(),
          assetsApi.getAll(),
        ])
        const users = usersRes.status === 'fulfilled' ? usersRes.value.data : []
        const orders = ordersRes.status === 'fulfilled' ? ordersRes.value.data : []
        const assets = assetsRes.status === 'fulfilled' ? assetsRes.value.data : []

        setStats({
          totalUsers: users.length,
          totalOrders: orders.length,
          totalAssets: assets.length,
          revenue: orders.filter(o => o.status === 'CONFIRMED').reduce((s, o) => s + (o.amount || 0), 0),
        })
        setRecentOrders(orders.slice(0, 5))
        setRecentAssets(assets.slice(0, 4))
      } else if (isCreator()) {
        const assetsRes = await assetsApi.getMy().catch(() => ({ data: [] }))
        const assets = assetsRes.data || []
        const categories = [...new Set(assets.map(a => a.category))].filter(Boolean)
        const totalValue = assets.reduce((s, a) => s + (Number(a.price) || 0), 0)

        setStats({
          myAssets: assets.length,
          categories: categories.length,
          totalValue: totalValue,
        })
        setRecentAssets(assets.slice(0, 4))
      } else if (isBuyer()) {
        const [ordersRes, licensesRes] = await Promise.allSettled([
          ordersApi.getMy(),
          licensesApi.getMy(),
        ])
        const orders = ordersRes.status === 'fulfilled' ? ordersRes.value.data : []
        const licenses = licensesRes.status === 'fulfilled' ? licensesRes.value.data : []

        setStats({
          totalOrders: orders.length,
          pendingOrders: orders.filter(o => o.status === 'PENDING').length,
          activeLicenses: licenses.filter(l => l.status === 'ACTIVE').length,
          totalSpent: orders.filter(o => o.status === 'CONFIRMED').reduce((s, o) => s + (o.amount || 0), 0),
        })
        setRecentOrders(orders.slice(0, 5))
        setRecentLicenses(licenses.slice(0, 4))
      }
    } catch {
      toast.error('Failed to load some dashboard statistics')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { loadData() }, [])

  const services = [
    { name: 'Eureka Server', port: '9000', status: 'Online' },
    { name: 'API Gateway', port: '8000', status: 'Online' },
    { name: 'Auth Service', port: '8001', status: 'Online' },
    { name: 'Asset Catalog', port: '8002', status: 'Online' },
    { name: 'Rights & Licensing', port: '8003', status: 'Online' },
    { name: 'Order Service', port: '8004', status: 'Online' },
    { name: 'Delivery Service', port: '8005', status: 'Online' },
  ]

  if (loading) return (
    <div className="flex items-center justify-center h-64">
      <LoadingSpinner size="lg" text="Loading your dashboard..." />
    </div>
  )

  return (
    <div className="space-y-8">
      {/* Welcome Banner */}
      <div className="glass rounded-2xl border border-slate-700/50 p-6 bg-gradient-to-r from-brand-500/10 via-violet-500/10 to-transparent flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <div className="flex items-center gap-2 mb-1">
            <span className="text-xs px-2.5 py-0.5 rounded-full font-medium bg-brand-500/20 text-brand-300 border border-brand-500/30">
              {user?.role} DASHBOARD
            </span>
          </div>
          <h2 className="text-2xl font-bold text-white">
            Welcome back, <span className="text-brand-400">{user?.username}</span> 👋
          </h2>
          <p className="text-slate-400 text-sm mt-1">
            Everything is synchronized with the microservices backend architecture.
          </p>
        </div>
        <div className="flex items-center gap-2">
          <button
            onClick={loadData}
            className="btn-secondary p-2.5 rounded-xl text-slate-400 hover:text-white"
            title="Refresh dashboard"
          >
            <RefreshCw className={`h-4 w-4 ${loading ? 'animate-spin' : ''}`} />
          </button>
          {isCreator() && (
            <button onClick={() => setCreateOpen(true)} className="btn-primary flex items-center gap-2 text-sm">
              <Plus className="h-4 w-4" />
              New Asset
            </button>
          )}
          {isBuyer() && (
            <Link to="/assets" className="btn-primary flex items-center gap-2 text-sm">
              <ShoppingCart className="h-4 w-4" />
              Shop Assets
            </Link>
          )}
          {isAdmin() && (
            <Link to="/admin" className="btn-primary flex items-center gap-2 text-sm">
              <Shield className="h-4 w-4" />
              Manage Users
            </Link>
          )}
        </div>
      </div>

      {/* Stats grid */}
      {isAdmin() && stats && (
        <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-4 gap-4">
          <Link to="/admin" className="block">
            <StatCard icon={Users} label="Total Users" value={stats.totalUsers} color="brand" sub="Manage accounts" />
          </Link>
          <Link to="/assets" className="block">
            <StatCard icon={Package} label="Total Assets" value={stats.totalAssets} color="violet" sub="Live on catalog" />
          </Link>
          <Link to="/orders" className="block">
            <StatCard icon={ShoppingCart} label="Total Orders" value={stats.totalOrders} color="amber" sub="Across all buyers" />
          </Link>
          <div className="block">
            <StatCard icon={DollarSign} label="Confirmed Revenue" value={`$${stats.revenue.toFixed(2)}`} color="emerald" sub="Processed payments" />
          </div>
        </div>
      )}

      {isCreator() && stats && (
        <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
          <Link to="/my-assets" className="block">
            <StatCard icon={Package} label="My Published Assets" value={stats.myAssets} color="brand" sub="In catalog" />
          </Link>
          <div className="block">
            <StatCard icon={TrendingUp} label="Asset Categories" value={stats.categories} color="violet" sub="Product diversity" />
          </div>
          <div className="block">
            <StatCard icon={DollarSign} label="Inventory Value" value={`$${Number(stats.totalValue || 0).toFixed(2)}`} color="emerald" sub="Combined list price" />
          </div>
        </div>
      )}

      {isBuyer() && stats && (
        <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-4 gap-4">
          <Link to="/orders" className="block">
            <StatCard icon={ShoppingCart} label="Total Orders" value={stats.totalOrders} color="brand" sub="All orders" />
          </Link>
          <Link to="/orders" className="block">
            <StatCard icon={Clock} label="Pending Orders" value={stats.pendingOrders} color="amber" sub="Awaiting confirmation" />
          </Link>
          <Link to="/licenses" className="block">
            <StatCard icon={FileText} label="Active Licenses" value={stats.activeLicenses} color="emerald" sub="Ready to download" />
          </Link>
          <div className="block">
            <StatCard icon={DollarSign} label="Total Spent" value={`$${stats.totalSpent.toFixed(2)}`} color="violet" sub="Confirmed purchases" />
          </div>
        </div>
      )}

      {/* Main Content Sections per Role */}

      {/* ─── ADMIN SECTION ────────────────────────────────────────── */}
      {isAdmin() && (
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
          {/* Microservices Health Panel */}
          <div className="glass rounded-2xl border border-slate-700/50 p-6 space-y-4">
            <div className="flex items-center justify-between border-b border-slate-700/50 pb-3">
              <div className="flex items-center gap-2">
                <Server className="h-5 w-5 text-brand-400" />
                <h3 className="font-semibold text-white">System Architecture</h3>
              </div>
              <span className="text-xs px-2 py-0.5 rounded-full bg-emerald-500/20 text-emerald-400 border border-emerald-500/30">
                7 Services
              </span>
            </div>
            <div className="space-y-2.5">
              {services.map(s => (
                <div key={s.name} className="flex items-center justify-between text-xs p-2 rounded-xl bg-slate-900/40 border border-slate-800">
                  <span className="text-slate-300 font-medium">{s.name}</span>
                  <div className="flex items-center gap-2">
                    <span className="font-mono text-slate-500">:{s.port}</span>
                    <span className="inline-flex items-center gap-1 text-emerald-400">
                      <span className="h-1.5 w-1.5 rounded-full bg-emerald-400 animate-pulse" />
                      {s.status}
                    </span>
                  </div>
                </div>
              ))}
            </div>
          </div>

          {/* Recent Orders Overview */}
          <div className="glass rounded-2xl border border-slate-700/50 p-6 lg:col-span-2 space-y-4">
            <div className="flex items-center justify-between border-b border-slate-700/50 pb-3">
              <h3 className="font-semibold text-white">Recent Marketplace Transactions</h3>
              <Link to="/orders" className="text-xs text-brand-400 hover:text-brand-300 flex items-center gap-1 font-medium">
                View All <ArrowRight className="h-3 w-3" />
              </Link>
            </div>
            {recentOrders.length === 0 ? (
              <p className="text-sm text-slate-500 py-8 text-center">No transactions recorded yet.</p>
            ) : (
              <div className="space-y-2">
                {recentOrders.map(o => (
                  <div key={o.orderId} className="flex items-center justify-between p-3 rounded-xl bg-slate-900/40 border border-slate-800 text-sm">
                    <div className="flex items-center gap-3">
                      <div className="p-2 rounded-lg bg-slate-800">
                        <ShoppingCart className="h-4 w-4 text-brand-400" />
                      </div>
                      <div>
                        <p className="font-medium text-white">Asset #{o.assetId}</p>
                        <p className="text-xs text-slate-500 font-mono">Order #{o.orderId?.slice(0, 8)}</p>
                      </div>
                    </div>
                    <div className="text-right">
                      <p className="font-semibold text-brand-400">${Number(o.amount || 0).toFixed(2)}</p>
                      <span className={`text-[10px] uppercase font-semibold px-2 py-0.5 rounded-full ${
                        o.status === 'CONFIRMED' ? 'bg-emerald-500/20 text-emerald-400' : 'bg-amber-500/20 text-amber-400'
                      }`}>
                        {o.status}
                      </span>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      )}

      {/* ─── CREATOR SECTION ────────────────────────────────────────── */}
      {isCreator() && (
        <div className="space-y-4">
          <div className="flex items-center justify-between">
            <h3 className="font-semibold text-white text-lg">My Recent Digital Assets</h3>
            <Link to="/my-assets" className="text-xs text-brand-400 hover:text-brand-300 flex items-center gap-1 font-medium">
              Open Creator Studio <ArrowRight className="h-3 w-3" />
            </Link>
          </div>
          {recentAssets.length === 0 ? (
            <div className="text-center py-12 glass rounded-2xl border border-slate-700/50">
              <p className="text-3xl mb-2">🎨</p>
              <p className="text-white font-medium">You haven't uploaded any assets yet.</p>
              <button onClick={() => setCreateOpen(true)} className="btn-primary mt-4 inline-flex items-center gap-2 text-sm">
                <Plus className="h-4 w-4" />
                Upload First Asset
              </button>
            </div>
          ) : (
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
              {recentAssets.map(asset => (
                <div key={asset.id} className="glass p-4 rounded-xl border border-slate-700/50 flex flex-col justify-between hover:border-brand-500/30 transition-all">
                  <div>
                    <span className="text-[10px] px-2 py-0.5 rounded-md bg-violet-500/20 text-violet-300 border border-violet-500/30 font-medium">
                      {asset.category || 'OTHER'}
                    </span>
                    <h4 className="font-semibold text-white text-sm mt-2 truncate">{asset.title}</h4>
                    <p className="text-xs text-slate-400 line-clamp-2 mt-1">{asset.description || 'No description'}</p>
                  </div>
                  <div className="flex items-center justify-between pt-3 mt-3 border-t border-slate-800">
                    <span className="font-bold text-brand-400 text-sm">${Number(asset.price || 0).toFixed(2)}</span>
                    <button
                      onClick={() => setSelectedAsset(asset)}
                      className="text-xs text-brand-300 hover:text-white"
                    >
                      View Details
                    </button>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      )}

      {/* ─── BUYER SECTION ────────────────────────────────────────── */}
      {isBuyer() && (
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
          {/* Recent Orders */}
          <div className="glass rounded-2xl border border-slate-700/50 p-6 space-y-4">
            <div className="flex items-center justify-between border-b border-slate-700/50 pb-3">
              <h3 className="font-semibold text-white">Recent Orders</h3>
              <Link to="/orders" className="text-xs text-brand-400 hover:text-brand-300 flex items-center gap-1 font-medium">
                View All <ArrowRight className="h-3 w-3" />
              </Link>
            </div>
            {recentOrders.length === 0 ? (
              <p className="text-sm text-slate-500 py-8 text-center">No orders placed yet.</p>
            ) : (
              <div className="space-y-2">
                {recentOrders.map(o => (
                  <div key={o.orderId} className="flex items-center justify-between p-3 rounded-xl bg-slate-900/40 border border-slate-800 text-sm">
                    <div>
                      <p className="font-medium text-white">Asset #{o.assetId}</p>
                      <p className="text-xs text-slate-500 font-mono">#{o.orderId?.slice(0, 8)}</p>
                    </div>
                    <div className="text-right">
                      <p className="font-semibold text-brand-400">${Number(o.amount || 0).toFixed(2)}</p>
                      <span className={`text-[10px] font-semibold px-2 py-0.5 rounded-full ${
                        o.status === 'CONFIRMED' ? 'bg-emerald-500/20 text-emerald-400' : 'bg-amber-500/20 text-amber-400'
                      }`}>
                        {o.status}
                      </span>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>

          {/* Active Licenses */}
          <div className="glass rounded-2xl border border-slate-700/50 p-6 space-y-4">
            <div className="flex items-center justify-between border-b border-slate-700/50 pb-3">
              <h3 className="font-semibold text-white">Active Download Licenses</h3>
              <Link to="/licenses" className="text-xs text-brand-400 hover:text-brand-300 flex items-center gap-1 font-medium">
                View All <ArrowRight className="h-3 w-3" />
              </Link>
            </div>
            {recentLicenses.length === 0 ? (
              <p className="text-sm text-slate-500 py-8 text-center">No licenses issued yet. Confirm an order to get one!</p>
            ) : (
              <div className="space-y-2">
                {recentLicenses.map(l => (
                  <div key={l.id} className="flex items-center justify-between p-3 rounded-xl bg-slate-900/40 border border-slate-800 text-sm">
                    <div className="flex items-center gap-2.5">
                      <CheckCircle className="h-4 w-4 text-emerald-400 flex-shrink-0" />
                      <div>
                        <p className="font-medium text-white">License #{l.id}</p>
                        <p className="text-xs text-slate-500">Asset #{l.assetId}</p>
                      </div>
                    </div>
                    <Link
                      to="/licenses"
                      className="px-2.5 py-1 rounded-lg bg-emerald-500/20 text-emerald-400 hover:bg-emerald-500/30 text-xs font-medium border border-emerald-500/30"
                    >
                      Download
                    </Link>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      )}

      {/* Modals */}
      {createOpen && <CreateAssetModal onClose={() => setCreateOpen(false)} onCreated={loadData} />}
      {selectedAsset && (
        <ViewAssetModal
          asset={selectedAsset}
          onClose={() => setSelectedAsset(null)}
          onBuy={() => {}}
          onEdit={() => {}}
          onDelete={() => {}}
        />
      )}
    </div>
  )
}
