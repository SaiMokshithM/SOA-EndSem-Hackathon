import { useEffect, useState } from 'react'
import { useAuth } from '../context/AuthContext'
import StatCard from '../components/StatCard'
import LoadingSpinner from '../components/LoadingSpinner'
import { assetsApi, ordersApi, licensesApi, authApi } from '../api/client'
import { Package, ShoppingCart, FileText, Users, TrendingUp, DollarSign } from 'lucide-react'

export default function DashboardPage() {
  const { user, isAdmin, isCreator, isBuyer } = useAuth()
  const [stats, setStats] = useState(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    const load = async () => {
      try {
        if (isAdmin()) {
          const [users, orders, assets] = await Promise.all([
            authApi.getUsers(),
            ordersApi.getAll(),
            assetsApi.getAll(),
          ])
          setStats({
            totalUsers: users.data.length,
            totalOrders: orders.data.length,
            totalAssets: assets.data.length,
            revenue: orders.data.filter(o => o.status === 'CONFIRMED').reduce((s, o) => s + (o.amount || 0), 0),
          })
        } else if (isCreator()) {
          const assets = await assetsApi.getMy()
          setStats({
            myAssets: assets.data.length,
            categories: [...new Set(assets.data.map(a => a.category))].length,
          })
        } else if (isBuyer()) {
          const [orders, licenses] = await Promise.all([
            ordersApi.getMy(),
            licensesApi.getMy(),
          ])
          setStats({
            totalOrders: orders.data.length,
            pendingOrders: orders.data.filter(o => o.status === 'PENDING').length,
            activeLicenses: licenses.data.filter(l => l.status === 'ACTIVE').length,
            totalSpent: orders.data.filter(o => o.status === 'CONFIRMED').reduce((s, o) => s + (o.amount || 0), 0),
          })
        }
      } catch {
        // silent fail — user sees empty stats
      } finally {
        setLoading(false)
      }
    }
    load()
  }, [])

  if (loading) return (
    <div className="flex items-center justify-center h-64">
      <LoadingSpinner size="lg" text="Loading dashboard..." />
    </div>
  )

  return (
    <div className="space-y-8">
      {/* Welcome */}
      <div className="glass rounded-2xl border border-slate-700/50 p-6 bg-gradient-to-r from-brand-500/10 to-violet-500/10">
        <h2 className="text-2xl font-bold text-white">
          Welcome back, <span className="text-brand-400">{user?.username}</span> 👋
        </h2>
        <p className="text-slate-400 mt-1">Here's what's happening in your marketplace today.</p>
      </div>

      {/* Stats grid */}
      {isAdmin() && stats && (
        <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-4 gap-4">
          <StatCard icon={Users} label="Total Users" value={stats.totalUsers} color="brand" />
          <StatCard icon={Package} label="Total Assets" value={stats.totalAssets} color="violet" />
          <StatCard icon={ShoppingCart} label="Total Orders" value={stats.totalOrders} color="amber" />
          <StatCard icon={DollarSign} label="Revenue" value={`$${stats.revenue.toFixed(2)}`} color="emerald" />
        </div>
      )}

      {isCreator() && stats && (
        <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <StatCard icon={Package} label="My Assets" value={stats.myAssets} color="brand" sub="Published assets" />
          <StatCard icon={TrendingUp} label="Categories" value={stats.categories} color="violet" sub="Unique categories" />
        </div>
      )}

      {isBuyer() && stats && (
        <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-4 gap-4">
          <StatCard icon={ShoppingCart} label="Total Orders" value={stats.totalOrders} color="brand" />
          <StatCard icon={TrendingUp} label="Pending" value={stats.pendingOrders} color="amber" sub="Awaiting confirmation" />
          <StatCard icon={FileText} label="Active Licenses" value={stats.activeLicenses} color="emerald" />
          <StatCard icon={DollarSign} label="Total Spent" value={`$${stats.totalSpent.toFixed(2)}`} color="violet" />
        </div>
      )}

      {/* Quick actions */}
      <div className="glass rounded-2xl border border-slate-700/50 p-6">
        <h3 className="text-base font-semibold text-white mb-4">Quick Actions</h3>
        <div className="grid grid-cols-1 sm:grid-cols-3 gap-3">
          {isAdmin() && <>
            <a href="/admin" className="btn-secondary text-center py-3 text-sm">Manage Users</a>
            <a href="/assets" className="btn-secondary text-center py-3 text-sm">Browse Assets</a>
            <a href="/orders" className="btn-secondary text-center py-3 text-sm">View All Orders</a>
          </>}
          {isCreator() && <>
            <a href="/my-assets" className="btn-primary text-center py-3 text-sm">Creator Studio</a>
            <a href="/assets" className="btn-secondary text-center py-3 text-sm">Marketplace</a>
          </>}
          {isBuyer() && <>
            <a href="/assets" className="btn-primary text-center py-3 text-sm">Browse & Buy</a>
            <a href="/orders" className="btn-secondary text-center py-3 text-sm">My Orders</a>
            <a href="/licenses" className="btn-secondary text-center py-3 text-sm">My Licenses</a>
          </>}
        </div>
      </div>
    </div>
  )
}
