import { useEffect, useState } from 'react'
import { assetsApi } from '../api/client'
import AssetCard from '../components/AssetCard'
import CreateAssetModal from '../components/CreateAssetModal'
import CreateOrderModal from '../components/CreateOrderModal'
import ViewAssetModal from '../components/ViewAssetModal'
import EditAssetModal from '../components/EditAssetModal'
import LoadingSpinner from '../components/LoadingSpinner'
import { useAuth } from '../context/AuthContext'
import { Search, Plus, SlidersHorizontal, RefreshCw } from 'lucide-react'
import toast from 'react-hot-toast'

const CATEGORIES = ['ALL', 'IMAGE', 'AUDIO', 'VIDEO', 'DOCUMENT', 'SOFTWARE', 'OTHER']

export default function AssetsPage() {
  const { isCreator, isAdmin } = useAuth()
  const [assets, setAssets] = useState([])
  const [loading, setLoading] = useState(true)
  const [search, setSearch] = useState('')
  const [category, setCategory] = useState('ALL')
  const [createOpen, setCreateOpen] = useState(false)
  const [buyAsset, setBuyAsset] = useState(null)
  const [viewAsset, setViewAsset] = useState(null)
  const [editAsset, setEditAsset] = useState(null)

  const load = async () => {
    setLoading(true)
    try {
      const res = await assetsApi.getAll()
      setAssets(res.data)
    } catch {
      toast.error('Failed to load assets')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { load() }, [])

  const filtered = assets.filter(a => {
    const matchSearch = !search ||
      a.title?.toLowerCase().includes(search.toLowerCase()) ||
      a.description?.toLowerCase().includes(search.toLowerCase()) ||
      a.creatorUsername?.toLowerCase().includes(search.toLowerCase())
    const matchCat = category === 'ALL' || a.category === category
    return matchSearch && matchCat
  })

  const handleDelete = async (asset) => {
    if (!confirm(`Delete asset "${asset.title}"?`)) return
    try {
      await assetsApi.delete(asset.id)
      toast.success('Asset deleted successfully!')
      load()
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to delete asset')
    }
  }

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <h2 className="text-2xl font-bold text-white">Marketplace</h2>
          <p className="text-slate-400 text-sm mt-1">{filtered.length} digital assets available</p>
        </div>
        <div className="flex items-center gap-2 self-start sm:self-auto">
          <button
            onClick={load}
            className="btn-secondary p-2.5 rounded-xl text-slate-400 hover:text-white"
            title="Refresh assets"
          >
            <RefreshCw className={`h-4 w-4 ${loading ? 'animate-spin' : ''}`} />
          </button>
          {isCreator() && (
            <button onClick={() => setCreateOpen(true)} className="btn-primary flex items-center gap-2">
              <Plus className="h-4 w-4" />
              Create Asset
            </button>
          )}
        </div>
      </div>

      {/* Search & filters */}
      <div className="flex flex-col sm:flex-row gap-3">
        <div className="relative flex-1">
          <Search className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-slate-500" />
          <input
            className="input-field w-full pl-10"
            placeholder="Search by title, description, or creator..."
            value={search}
            onChange={e => setSearch(e.target.value)}
          />
        </div>
        <div className="flex items-center gap-2 overflow-x-auto pb-1 sm:pb-0">
          <SlidersHorizontal className="h-4 w-4 text-slate-500 flex-shrink-0" />
          <div className="flex gap-1.5">
            {CATEGORIES.map(c => (
              <button
                key={c}
                onClick={() => setCategory(c)}
                className={`px-3 py-1.5 rounded-lg text-xs font-medium whitespace-nowrap transition-all duration-150 ${
                  category === c
                    ? 'bg-brand-500/20 text-brand-300 border border-brand-500/30'
                    : 'text-slate-400 border border-slate-700/50 hover:border-slate-600 hover:text-slate-300'
                }`}
              >
                {c}
              </button>
            ))}
          </div>
        </div>
      </div>

      {/* Grid */}
      {loading ? (
        <div className="flex items-center justify-center h-64">
          <LoadingSpinner size="lg" text="Loading marketplace..." />
        </div>
      ) : filtered.length === 0 ? (
        <div className="text-center py-24 glass rounded-2xl border border-slate-700/50">
          <p className="text-4xl mb-3">📦</p>
          <p className="text-white font-semibold">No assets found</p>
          <p className="text-slate-400 text-sm mt-1">Try adjusting your search or category filter</p>
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-5">
          {filtered.map(asset => (
            <AssetCard
              key={asset.id}
              asset={asset}
              onBuy={setBuyAsset}
              onView={setViewAsset}
              onEdit={setEditAsset}
              onDelete={handleDelete}
            />
          ))}
        </div>
      )}

      {/* Modals */}
      {createOpen && <CreateAssetModal onClose={() => setCreateOpen(false)} onCreated={load} />}
      {buyAsset && <CreateOrderModal asset={buyAsset} onClose={() => setBuyAsset(null)} onOrdered={load} />}
      {viewAsset && (
        <ViewAssetModal
          asset={viewAsset}
          onClose={() => setViewAsset(null)}
          onBuy={setBuyAsset}
          onEdit={setEditAsset}
          onDelete={handleDelete}
        />
      )}
      {editAsset && <EditAssetModal asset={editAsset} onClose={() => setEditAsset(null)} onUpdated={load} />}
    </div>
  )
}
