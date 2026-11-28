import { useEffect, useState } from 'react'
import { assetsApi } from '../api/client'
import AssetCard from '../components/AssetCard'
import CreateAssetModal from '../components/CreateAssetModal'
import EditAssetModal from '../components/EditAssetModal'
import ViewAssetModal from '../components/ViewAssetModal'
import LoadingSpinner from '../components/LoadingSpinner'
import { Plus, Paintbrush, RefreshCw } from 'lucide-react'
import toast from 'react-hot-toast'

export default function CreatorStudioPage() {
  const [assets, setAssets] = useState([])
  const [loading, setLoading] = useState(true)
  const [createOpen, setCreateOpen] = useState(false)
  const [editAsset, setEditAsset] = useState(null)
  const [viewAsset, setViewAsset] = useState(null)

  const load = async () => {
    setLoading(true)
    try {
      const res = await assetsApi.getMy()
      setAssets(res.data)
    } catch {
      toast.error('Failed to load your assets')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { load() }, [])

  const handleDelete = async (asset) => {
    if (!confirm(`Delete "${asset.title}"? This cannot be undone.`)) return
    try {
      await assetsApi.delete(asset.id)
      toast.success('Asset deleted successfully!')
      load()
    } catch {
      toast.error('Failed to delete asset')
    }
  }

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div className="flex items-center gap-3">
          <div className="p-2.5 rounded-xl bg-violet-500/20">
            <Paintbrush className="h-6 w-6 text-violet-400" />
          </div>
          <div>
            <h2 className="text-2xl font-bold text-white">Creator Studio</h2>
            <p className="text-slate-400 text-sm">{assets.length} published assets</p>
          </div>
        </div>
        <div className="flex items-center gap-2 self-start sm:self-auto">
          <button
            onClick={load}
            className="btn-secondary p-2.5 rounded-xl text-slate-400 hover:text-white"
            title="Refresh assets"
          >
            <RefreshCw className={`h-4 w-4 ${loading ? 'animate-spin' : ''}`} />
          </button>
          <button onClick={() => setCreateOpen(true)} className="btn-primary flex items-center gap-2">
            <Plus className="h-4 w-4" />
            New Asset
          </button>
        </div>
      </div>

      {loading ? (
        <div className="flex items-center justify-center h-64">
          <LoadingSpinner size="lg" text="Loading your assets..." />
        </div>
      ) : assets.length === 0 ? (
        <div className="text-center py-24 glass rounded-2xl border border-slate-700/50">
          <p className="text-5xl mb-4">🎨</p>
          <p className="text-white font-semibold text-lg">No assets yet</p>
          <p className="text-slate-400 text-sm mt-1 mb-6">Start creating and monetizing your digital creations</p>
          <button onClick={() => setCreateOpen(true)} className="btn-primary inline-flex items-center gap-2">
            <Plus className="h-4 w-4" />
            Create Your First Asset
          </button>
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-5">
          {assets.map(asset => (
            <AssetCard
              key={asset.id}
              asset={asset}
              onView={setViewAsset}
              onEdit={setEditAsset}
              onDelete={handleDelete}
            />
          ))}
        </div>
      )}

      {/* Modals */}
      {createOpen && <CreateAssetModal onClose={() => setCreateOpen(false)} onCreated={load} />}
      {editAsset && <EditAssetModal asset={editAsset} onClose={() => setEditAsset(null)} onUpdated={load} />}
      {viewAsset && (
        <ViewAssetModal
          asset={viewAsset}
          onClose={() => setViewAsset(null)}
          onEdit={setEditAsset}
          onDelete={handleDelete}
        />
      )}
    </div>
  )
}
