import { DollarSign, Tag, User, Edit, Trash2, ShoppingCart, Eye } from 'lucide-react'
import { useAuth } from '../context/AuthContext'

const categoryColors = {
  IMAGE: 'bg-sky-500/20 text-sky-400 border border-sky-500/30',
  AUDIO: 'bg-purple-500/20 text-purple-400 border border-purple-500/30',
  VIDEO: 'bg-rose-500/20 text-rose-400 border border-rose-500/30',
  DOCUMENT: 'bg-amber-500/20 text-amber-400 border border-amber-500/30',
  SOFTWARE: 'bg-emerald-500/20 text-emerald-400 border border-emerald-500/30',
  OTHER: 'bg-slate-500/20 text-slate-400 border border-slate-500/30',
}

export default function AssetCard({ asset, onBuy, onEdit, onDelete, onView }) {
  const { user } = useAuth()
  const isOwner = user?.userId === asset.creatorId
  const isCreator = user?.role === 'CREATOR'
  const isBuyer = user?.role === 'BUYER'
  const isAdmin = user?.role === 'ADMIN'

  return (
    <div className="glass rounded-2xl border border-slate-700/50 overflow-hidden hover:border-brand-500/40 transition-all duration-200 hover:-translate-y-1 group flex flex-col justify-between">
      <div>
        {/* Header banner */}
        <div className="h-2 bg-gradient-to-r from-brand-500 to-violet-500 opacity-60 group-hover:opacity-100 transition-opacity" />

        <div className="p-5">
          {/* Top row */}
          <div className="flex items-start justify-between mb-3">
            <span className={`inline-flex items-center gap-1 px-2.5 py-1 rounded-lg text-xs font-medium ${categoryColors[asset.category] || categoryColors.OTHER}`}>
              <Tag className="h-3 w-3" />
              {asset.category || 'OTHER'}
            </span>
            <span className="flex items-center gap-1 text-brand-400 font-bold text-lg">
              <DollarSign className="h-4 w-4" />
              {Number(asset.price || 0).toFixed(2)}
            </span>
          </div>

          {/* Title & description */}
          <h3 className="font-semibold text-white text-base mb-1 line-clamp-1">{asset.title}</h3>
          <p className="text-sm text-slate-400 line-clamp-2 mb-4 min-h-[40px]">
            {asset.description || 'No description provided.'}
          </p>

          {/* Creator */}
          <div className="flex items-center gap-2 mb-4">
            <div className="h-6 w-6 rounded-full bg-brand-500/20 flex items-center justify-center">
              <User className="h-3 w-3 text-brand-400" />
            </div>
            <span className="text-xs text-slate-500">by <span className="text-slate-300">{asset.creatorUsername || `creator-${asset.creatorId}`}</span></span>
          </div>
        </div>
      </div>

      {/* Actions */}
      <div className="p-5 pt-0">
        <div className="flex gap-2">
          {/* View Details is available to all */}
          <button
            onClick={() => onView?.(asset)}
            className="flex-1 btn-secondary flex items-center justify-center gap-1.5 py-2 text-xs font-medium"
            title="View details"
          >
            <Eye className="h-3.5 w-3.5" />
            View
          </button>

          {/* Buyer Actions */}
          {isBuyer && (
            <button
              onClick={() => onBuy?.(asset)}
              className="flex-1 btn-primary flex items-center justify-center gap-1.5 py-2 text-xs font-medium"
            >
              <ShoppingCart className="h-3.5 w-3.5" />
              Buy Now
            </button>
          )}

          {/* Creator Own Asset Actions */}
          {isCreator && isOwner && (
            <>
              <button
                onClick={() => onEdit?.(asset)}
                className="btn-secondary flex items-center justify-center p-2 text-brand-400 hover:text-brand-300"
                title="Edit asset"
              >
                <Edit className="h-4 w-4" />
              </button>
              <button
                onClick={() => onDelete?.(asset)}
                className="btn-danger flex items-center justify-center p-2"
                title="Delete asset"
              >
                <Trash2 className="h-4 w-4" />
              </button>
            </>
          )}

          {/* Admin Actions */}
          {isAdmin && (
            <button
              onClick={() => onDelete?.(asset)}
              className="btn-danger flex items-center justify-center p-2"
              title="Delete asset (Admin)"
            >
              <Trash2 className="h-4 w-4" />
            </button>
          )}
        </div>
      </div>
    </div>
  )
}
