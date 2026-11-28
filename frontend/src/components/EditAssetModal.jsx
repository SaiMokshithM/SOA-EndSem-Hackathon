import { useState } from 'react'
import { X, Edit } from 'lucide-react'
import { assetsApi } from '../api/client'
import toast from 'react-hot-toast'

const CATEGORIES = ['IMAGE', 'AUDIO', 'VIDEO', 'DOCUMENT', 'SOFTWARE', 'OTHER']

export default function EditAssetModal({ asset, onClose, onUpdated }) {
  const [form, setForm] = useState({
    title: asset.title || '',
    description: asset.description || '',
    price: asset.price || '',
    fileName: asset.fileName || '',
    fileUrl: asset.fileUrl || '',
    category: asset.category || 'IMAGE',
  })
  const [loading, setLoading] = useState(false)

  const set = (k) => (e) => setForm(f => ({ ...f, [k]: e.target.value }))

  const submit = async (e) => {
    e.preventDefault()
    if (!form.title || !form.price || !form.fileName) {
      return toast.error('Title, price, and file name are required')
    }
    setLoading(true)
    try {
      await assetsApi.update(asset.id, { ...form, price: parseFloat(form.price) })
      toast.success('Asset updated successfully!')
      onUpdated?.()
      onClose()
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to update asset')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal-content" onClick={e => e.stopPropagation()}>
        <div className="flex items-center justify-between mb-6">
          <div className="flex items-center gap-3">
            <div className="p-2 rounded-xl bg-violet-500/20">
              <Edit className="h-5 w-5 text-violet-400" />
            </div>
            <h2 className="text-xl font-bold text-white">Edit Asset</h2>
          </div>
          <button onClick={onClose} className="p-2 rounded-xl text-slate-400 hover:text-white hover:bg-slate-800 transition-colors">
            <X className="h-5 w-5" />
          </button>
        </div>

        <form onSubmit={submit} className="space-y-4">
          <div>
            <label className="block text-xs font-medium text-slate-400 mb-1.5">Title *</label>
            <input className="input-field w-full" value={form.title} onChange={set('title')} required />
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-400 mb-1.5">Description</label>
            <textarea className="input-field w-full h-24 resize-none" value={form.description} onChange={set('description')} />
          </div>
          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-medium text-slate-400 mb-1.5">Price (USD) *</label>
              <input className="input-field w-full" type="number" min="0.01" step="0.01" value={form.price} onChange={set('price')} required />
            </div>
            <div>
              <label className="block text-xs font-medium text-slate-400 mb-1.5">Category</label>
              <select className="input-field w-full" value={form.category} onChange={set('category')}>
                {CATEGORIES.map(c => <option key={c} value={c}>{c}</option>)}
              </select>
            </div>
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-400 mb-1.5">File Name *</label>
            <input className="input-field w-full" value={form.fileName} onChange={set('fileName')} required />
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-400 mb-1.5">File URL</label>
            <input className="input-field w-full" value={form.fileUrl} onChange={set('fileUrl')} />
          </div>
          <div className="flex gap-3 pt-2">
            <button type="button" onClick={onClose} className="btn-secondary flex-1">Cancel</button>
            <button type="submit" disabled={loading} className="btn-primary flex-1">
              {loading ? 'Saving...' : 'Save Changes'}
            </button>
          </div>
        </form>
      </div>
    </div>
  )
}
