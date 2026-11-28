import { useState } from 'react'
import { X, ShoppingCart, DollarSign } from 'lucide-react'
import { ordersApi } from '../api/client'
import toast from 'react-hot-toast'

export default function CreateOrderModal({ asset, onClose, onOrdered }) {
  const [loading, setLoading] = useState(false)

  const confirm = async () => {
    setLoading(true)
    try {
      await ordersApi.create({ assetId: asset.id })
      toast.success('Order placed! Go to Orders to confirm it.')
      onOrdered?.()
      onClose()
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to place order')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal-content max-w-sm" onClick={e => e.stopPropagation()}>
        <div className="flex items-center justify-between mb-6">
          <div className="flex items-center gap-3">
            <div className="p-2 rounded-xl bg-emerald-500/20">
              <ShoppingCart className="h-5 w-5 text-emerald-400" />
            </div>
            <h2 className="text-xl font-bold text-white">Confirm Purchase</h2>
          </div>
          <button onClick={onClose} className="p-2 rounded-xl text-slate-400 hover:text-white hover:bg-slate-800 transition-colors">
            <X className="h-5 w-5" />
          </button>
        </div>

        <div className="glass rounded-xl border border-slate-700/50 p-4 mb-6">
          <h3 className="font-semibold text-white mb-1">{asset.title}</h3>
          <p className="text-sm text-slate-400 mb-3">{asset.description}</p>
          <div className="flex items-center justify-between">
            <span className="text-slate-500 text-sm">Total</span>
            <span className="flex items-center gap-1 text-brand-400 font-bold text-xl">
              <DollarSign className="h-5 w-5" />
              {Number(asset.price).toFixed(2)}
            </span>
          </div>
        </div>

        <p className="text-xs text-slate-500 mb-4">
          After placing the order, go to <strong className="text-slate-300">My Orders</strong> and click <strong className="text-slate-300">Confirm</strong> to complete the purchase and receive your license.
        </p>

        <div className="flex gap-3">
          <button onClick={onClose} className="btn-secondary flex-1">Cancel</button>
          <button onClick={confirm} disabled={loading} className="btn-primary flex-1">
            {loading ? 'Placing...' : 'Place Order'}
          </button>
        </div>
      </div>
    </div>
  )
}
