import { useEffect, useState } from 'react'
import { ordersApi } from '../api/client'
import { useAuth } from '../context/AuthContext'
import LoadingSpinner from '../components/LoadingSpinner'
import { ShoppingCart, CheckCircle, XCircle, Clock, Trash2, RefreshCw, ArrowRight } from 'lucide-react'
import { Link } from 'react-router-dom'
import toast from 'react-hot-toast'

const statusConfig = {
  PENDING:   { label: 'Pending',   cls: 'bg-amber-500/20 text-amber-400 border border-amber-500/30',   icon: Clock },
  CONFIRMED: { label: 'Confirmed', cls: 'bg-emerald-500/20 text-emerald-400 border border-emerald-500/30', icon: CheckCircle },
  FAILED:    { label: 'Failed',    cls: 'bg-rose-500/20 text-rose-400 border border-rose-500/30',      icon: XCircle },
  CANCELLED: { label: 'Cancelled', cls: 'bg-slate-500/20 text-slate-400 border border-slate-500/30',   icon: XCircle },
}

export default function OrdersPage() {
  const { isAdmin } = useAuth()
  const [orders, setOrders] = useState([])
  const [loading, setLoading] = useState(true)
  const [confirming, setConfirming] = useState(null)

  const load = async () => {
    setLoading(true)
    try {
      const res = isAdmin() ? await ordersApi.getAll() : await ordersApi.getMy()
      setOrders(res.data)
    } catch {
      toast.error('Failed to load orders')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { load() }, [])

  const handleConfirm = async (order) => {
    setConfirming(order.orderId)
    try {
      await ordersApi.confirm(order.orderId)
      toast.success('Order confirmed! License issued via Rights Service.')
      load()
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to confirm order')
    } finally {
      setConfirming(null)
    }
  }

  const handleCancel = async (order) => {
    if (!confirm('Cancel this order?')) return
    try {
      await ordersApi.cancel(order.orderId)
      toast.success('Order cancelled successfully')
      load()
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to cancel order')
    }
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div className="flex items-center gap-3">
          <div className="p-2.5 rounded-xl bg-amber-500/20">
            <ShoppingCart className="h-6 w-6 text-amber-400" />
          </div>
          <div>
            <h2 className="text-2xl font-bold text-white">{isAdmin() ? 'All Orders' : 'My Orders'}</h2>
            <p className="text-slate-400 text-sm">{orders.length} transaction records</p>
          </div>
        </div>
        <button
          onClick={load}
          className="btn-secondary p-2.5 rounded-xl text-slate-400 hover:text-white"
          title="Refresh orders"
        >
          <RefreshCw className={`h-4 w-4 ${loading ? 'animate-spin' : ''}`} />
        </button>
      </div>

      {loading ? (
        <div className="flex items-center justify-center h-64">
          <LoadingSpinner size="lg" text="Loading orders..." />
        </div>
      ) : orders.length === 0 ? (
        <div className="text-center py-24 glass rounded-2xl border border-slate-700/50">
          <p className="text-5xl mb-4">🛒</p>
          <p className="text-white font-semibold">No orders yet</p>
          <p className="text-slate-400 text-sm mt-1 mb-4">Head to the Marketplace to purchase digital assets</p>
          <Link to="/assets" className="btn-primary inline-flex items-center gap-2">
            Browse Marketplace
          </Link>
        </div>
      ) : (
        <div className="glass rounded-2xl border border-slate-700/50 overflow-hidden">
          <div className="overflow-x-auto">
            <table className="w-full">
              <thead>
                <tr className="border-b border-slate-700/50">
                  <th className="text-left text-xs font-medium text-slate-400 uppercase tracking-wider px-6 py-4">Order ID</th>
                  <th className="text-left text-xs font-medium text-slate-400 uppercase tracking-wider px-6 py-4">Asset ID</th>
                  {isAdmin() && <th className="text-left text-xs font-medium text-slate-400 uppercase tracking-wider px-6 py-4">Buyer ID</th>}
                  <th className="text-left text-xs font-medium text-slate-400 uppercase tracking-wider px-6 py-4">Amount</th>
                  <th className="text-left text-xs font-medium text-slate-400 uppercase tracking-wider px-6 py-4">Status</th>
                  <th className="text-left text-xs font-medium text-slate-400 uppercase tracking-wider px-6 py-4">Date</th>
                  <th className="text-right text-xs font-medium text-slate-400 uppercase tracking-wider px-6 py-4">Action</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-700/30">
                {orders.map(order => {
                  const cfg = statusConfig[order.status] || statusConfig.PENDING
                  const StatusIcon = cfg.icon
                  return (
                    <tr key={order.orderId} className="hover:bg-slate-800/30 transition-colors">
                      <td className="px-6 py-4 font-mono text-xs text-brand-300">#{order.orderId?.slice(0, 8)}...</td>
                      <td className="px-6 py-4 text-sm text-white font-medium">Asset #{order.assetId}</td>
                      {isAdmin() && <td className="px-6 py-4 text-xs font-mono text-slate-400">User #{order.buyerId}</td>}
                      <td className="px-6 py-4 text-sm font-semibold text-brand-400">${Number(order.amount || 0).toFixed(2)}</td>
                      <td className="px-6 py-4">
                        <span className={`inline-flex items-center gap-1.5 px-2.5 py-1 rounded-lg text-xs font-medium ${cfg.cls}`}>
                          <StatusIcon className="h-3 w-3" />
                          {cfg.label}
                        </span>
                      </td>
                      <td className="px-6 py-4 text-xs text-slate-400">
                        {order.createdAt ? new Date(order.createdAt).toLocaleDateString() : '—'}
                      </td>
                      <td className="px-6 py-4 text-right">
                        <div className="flex items-center justify-end gap-2">
                          {order.status === 'PENDING' && (
                            <>
                              <button
                                onClick={() => handleConfirm(order)}
                                disabled={confirming === order.orderId}
                                className="px-3.5 py-1.5 rounded-lg bg-emerald-500/20 text-emerald-400 hover:bg-emerald-500/30 text-xs font-medium transition-colors border border-emerald-500/30 disabled:opacity-50"
                              >
                                {confirming === order.orderId ? 'Confirming...' : 'Confirm Order'}
                              </button>
                              <button
                                onClick={() => handleCancel(order)}
                                className="p-1.5 rounded-lg text-rose-400 hover:bg-rose-500/10 transition-colors"
                                title="Cancel Order"
                              >
                                <Trash2 className="h-4 w-4" />
                              </button>
                            </>
                          )}
                          {order.status === 'CONFIRMED' && (
                            <Link
                              to="/licenses"
                              className="inline-flex items-center gap-1 text-xs text-emerald-400 hover:text-emerald-300 font-medium"
                            >
                              View License <ArrowRight className="h-3 w-3" />
                            </Link>
                          )}
                        </div>
                      </td>
                    </tr>
                  )
                })}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  )
}
