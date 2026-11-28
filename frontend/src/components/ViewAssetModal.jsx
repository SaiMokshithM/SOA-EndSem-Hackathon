import { X, Tag, DollarSign, User, Calendar, FileText, ExternalLink, ShoppingCart, Edit, Trash2 } from 'lucide-react'
import { useAuth } from '../context/AuthContext'

const categoryColors = {
  IMAGE: 'bg-sky-500/20 text-sky-400 border-sky-500/30',
  AUDIO: 'bg-purple-500/20 text-purple-400 border-purple-500/30',
  VIDEO: 'bg-rose-500/20 text-rose-400 border-rose-500/30',
  DOCUMENT: 'bg-amber-500/20 text-amber-400 border-amber-500/30',
  SOFTWARE: 'bg-emerald-500/20 text-emerald-400 border-emerald-500/30',
  OTHER: 'bg-slate-500/20 text-slate-400 border-slate-500/30',
}

export default function ViewAssetModal({ asset, onClose, onBuy, onEdit, onDelete }) {
  const { user } = useAuth()
  if (!asset) return null

  const isOwner = user?.userId === asset.creatorId || user?.role === 'ADMIN'
  const isCreator = user?.role === 'CREATOR'
  const isBuyer = user?.role === 'BUYER'

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal-content max-w-lg" onClick={e => e.stopPropagation()}>
        {/* Header */}
        <div className="flex items-center justify-between pb-4 border-b border-slate-700/50">
          <div className="flex items-center gap-3">
            <span className={`px-2.5 py-1 rounded-lg text-xs font-medium border ${categoryColors[asset.category] || categoryColors.OTHER}`}>
              <Tag className="inline h-3 w-3 mr-1" />
              {asset.category || 'OTHER'}
            </span>
            <span className="text-xs text-slate-500 font-mono">ID: #{asset.id}</span>
          </div>
          <button onClick={onClose} className="p-2 rounded-xl text-slate-400 hover:text-white hover:bg-slate-800 transition-colors">
            <X className="h-5 w-5" />
          </button>
        </div>

        {/* Content */}
        <div className="py-4 space-y-4">
          <div>
            <h2 className="text-2xl font-bold text-white mb-2">{asset.title}</h2>
            <p className="text-sm text-slate-300 leading-relaxed bg-slate-900/50 p-3.5 rounded-xl border border-slate-800">
              {asset.description || 'No detailed description provided for this digital asset.'}
            </p>
          </div>

          <div className="grid grid-cols-2 gap-3">
            <div className="glass p-3 rounded-xl border border-slate-700/50">
              <span className="text-xs text-slate-500 block mb-1">Price</span>
              <span className="text-xl font-bold text-brand-400 flex items-center">
                <DollarSign className="h-5 w-5" />
                {Number(asset.price || 0).toFixed(2)}
              </span>
            </div>

            <div className="glass p-3 rounded-xl border border-slate-700/50">
              <span className="text-xs text-slate-500 block mb-1">Creator</span>
              <span className="text-sm font-medium text-white flex items-center gap-1.5 truncate">
                <User className="h-4 w-4 text-brand-400 flex-shrink-0" />
                {asset.creatorUsername || `Creator #${asset.creatorId}`}
              </span>
            </div>
          </div>

          {/* Technical metadata */}
          <div className="space-y-2 text-xs text-slate-400 bg-slate-900/40 p-3.5 rounded-xl border border-slate-800/80">
            {asset.fileName && (
              <div className="flex items-center justify-between py-1 border-b border-slate-800">
                <span className="flex items-center gap-1.5 text-slate-400">
                  <FileText className="h-3.5 w-3.5 text-slate-500" /> File Name
                </span>
                <span className="font-mono text-slate-200">{asset.fileName}</span>
              </div>
            )}
            {asset.fileUrl && (
              <div className="flex items-center justify-between py-1 border-b border-slate-800">
                <span className="flex items-center gap-1.5 text-slate-400">
                  <ExternalLink className="h-3.5 w-3.5 text-slate-500" /> File URL
                </span>
                <a href={asset.fileUrl} target="_blank" rel="noreferrer" className="text-brand-400 hover:underline max-w-[200px] truncate">
                  {asset.fileUrl}
                </a>
              </div>
            )}
            <div className="flex items-center justify-between py-1">
              <span className="flex items-center gap-1.5 text-slate-400">
                <Calendar className="h-3.5 w-3.5 text-slate-500" /> Published On
              </span>
              <span className="text-slate-300">
                {asset.createdAt ? new Date(asset.createdAt).toLocaleDateString(undefined, { year: 'numeric', month: 'short', day: 'numeric' }) : 'Recently'}
              </span>
            </div>
          </div>
        </div>

        {/* Action buttons */}
        <div className="pt-3 border-t border-slate-700/50 flex gap-3">
          {isBuyer && (
            <button
              onClick={() => { onClose(); onBuy?.(asset); }}
              className="flex-1 btn-primary flex items-center justify-center gap-2 py-2.5 text-sm"
            >
              <ShoppingCart className="h-4 w-4" />
              Purchase Asset
            </button>
          )}

          {isCreator && isOwner && (
            <button
              onClick={() => { onClose(); onEdit?.(asset); }}
              className="flex-1 btn-secondary flex items-center justify-center gap-2 py-2.5 text-sm"
            >
              <Edit className="h-4 w-4" />
              Edit Asset
            </button>
          )}

          {(isOwner || user?.role === 'ADMIN') && (
            <button
              onClick={() => { onClose(); onDelete?.(asset); }}
              className="btn-danger flex items-center justify-center gap-2 px-4 py-2.5 text-sm"
            >
              <Trash2 className="h-4 w-4" />
              Delete
            </button>
          )}

          <button onClick={onClose} className="btn-secondary px-5 py-2.5 text-sm">
            Close
          </button>
        </div>
      </div>
    </div>
  )
}
