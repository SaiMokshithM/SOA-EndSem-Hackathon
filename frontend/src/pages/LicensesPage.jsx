import { useEffect, useState } from 'react'
import { licensesApi } from '../api/client'
import api from '../api/client'
import LoadingSpinner from '../components/LoadingSpinner'
import { FileText, Download, CheckCircle, XCircle, RefreshCw, Key } from 'lucide-react'
import toast from 'react-hot-toast'

export default function LicensesPage() {
  const [licenses, setLicenses] = useState([])
  const [loading, setLoading] = useState(true)
  const [downloadingId, setDownloadingId] = useState(null)

  const load = async () => {
    setLoading(true)
    try {
      const res = await licensesApi.getMy()
      setLicenses(res.data)
    } catch {
      toast.error('Failed to load licenses')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { load() }, [])

  const handleDownload = async (license) => {
    setDownloadingId(license.id)
    try {
      // Step 1: Generate signed HMAC delivery token
      const res = await licensesApi.getDownloadLink(license.id)
      const downloadPath = res.data?.downloadUrl || res.data

      // Step 2: Download file via authenticated api client (sends Authorization header)
      const fileRes = await api.get(downloadPath, { responseType: 'blob' })

      // Step 3: Trigger real browser file download
      const blob = new Blob([fileRes.data], { type: 'application/octet-stream' })
      const blobUrl = window.URL.createObjectURL(blob)
      const link = document.createElement('a')
      link.href = blobUrl
      link.download = `asset-license-${license.id}.txt`
      document.body.appendChild(link)
      link.click()
      link.remove()
      window.URL.revokeObjectURL(blobUrl)

      toast.success('Asset downloaded successfully!')
      // Refresh to update download counter in real time
      load()
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to download asset file')
    } finally {
      setDownloadingId(null)
    }
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div className="flex items-center gap-3">
          <div className="p-2.5 rounded-xl bg-emerald-500/20">
            <FileText className="h-6 w-6 text-emerald-400" />
          </div>
          <div>
            <h2 className="text-2xl font-bold text-white">My Licenses</h2>
            <p className="text-slate-400 text-sm">{licenses.length} active licenses & rights</p>
          </div>
        </div>
        <button
          onClick={load}
          className="btn-secondary p-2.5 rounded-xl text-slate-400 hover:text-white"
          title="Refresh licenses"
        >
          <RefreshCw className={`h-4 w-4 ${loading ? 'animate-spin' : ''}`} />
        </button>
      </div>

      {loading ? (
        <div className="flex items-center justify-center h-64">
          <LoadingSpinner size="lg" text="Loading your licenses..." />
        </div>
      ) : licenses.length === 0 ? (
        <div className="text-center py-24 glass rounded-2xl border border-slate-700/50">
          <p className="text-5xl mb-4">📄</p>
          <p className="text-white font-semibold">No licenses yet</p>
          <p className="text-slate-400 text-sm mt-1 mb-4">Place and confirm an order to receive a digital license</p>
          <a href="/assets" className="btn-primary inline-flex items-center gap-2">
            Browse Marketplace
          </a>
        </div>
      ) : (
        <div className="glass rounded-2xl border border-slate-700/50 overflow-hidden">
          <div className="overflow-x-auto">
            <table className="w-full">
              <thead>
                <tr className="border-b border-slate-700/50">
                  <th className="text-left text-xs font-medium text-slate-400 uppercase tracking-wider px-6 py-4">License ID</th>
                  <th className="text-left text-xs font-medium text-slate-400 uppercase tracking-wider px-6 py-4">Asset ID</th>
                  <th className="text-left text-xs font-medium text-slate-400 uppercase tracking-wider px-6 py-4">Status</th>
                  <th className="text-left text-xs font-medium text-slate-400 uppercase tracking-wider px-6 py-4">Downloads Used</th>
                  <th className="text-left text-xs font-medium text-slate-400 uppercase tracking-wider px-6 py-4">Expires</th>
                  <th className="text-right text-xs font-medium text-slate-400 uppercase tracking-wider px-6 py-4">Action</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-700/30">
                {licenses.map(lic => {
                  const isActive = lic.status === 'ACTIVE'
                  const StatusIcon = isActive ? CheckCircle : XCircle
                  const isDownloading = downloadingId === lic.id
                  const maxDl = lic.maxDownloads || 10
                  const countDl = lic.downloadCount || 0
                  const percentage = Math.min(100, (countDl / maxDl) * 100)

                  return (
                    <tr key={lic.id} className="hover:bg-slate-800/30 transition-colors">
                      <td className="px-6 py-4 font-mono text-xs text-brand-300">
                        <span className="flex items-center gap-1.5">
                          <Key className="h-3 w-3 text-brand-400" />
                          #{lic.id}
                        </span>
                      </td>
                      <td className="px-6 py-4 text-sm text-white font-medium">Asset #{lic.assetId}</td>
                      <td className="px-6 py-4">
                        <span className={`inline-flex items-center gap-1.5 px-2.5 py-1 rounded-lg text-xs font-medium border ${
                          isActive
                            ? 'bg-emerald-500/20 text-emerald-400 border-emerald-500/30'
                            : 'bg-slate-500/20 text-slate-400 border-slate-500/30'
                        }`}>
                          <StatusIcon className="h-3 w-3" />
                          {lic.status}
                        </span>
                      </td>
                      <td className="px-6 py-4">
                        <div className="flex items-center gap-2">
                          <div className="flex-1 bg-slate-800 rounded-full h-1.5 max-w-24 overflow-hidden">
                            <div
                              className="bg-brand-500 h-1.5 rounded-full transition-all duration-300"
                              style={{ width: `${percentage}%` }}
                            />
                          </div>
                          <span className="text-xs font-mono text-slate-400">{countDl}/{maxDl}</span>
                        </div>
                      </td>
                      <td className="px-6 py-4 text-xs text-slate-400">
                        {lic.expiresAt ? new Date(lic.expiresAt).toLocaleDateString() : 'Lifetime'}
                      </td>
                      <td className="px-6 py-4 text-right">
                        <button
                          onClick={() => handleDownload(lic)}
                          disabled={!isActive || isDownloading}
                          className="inline-flex items-center gap-1.5 px-3.5 py-1.5 rounded-lg bg-emerald-500/20 text-emerald-400 hover:bg-emerald-500/30 text-xs font-medium transition-colors border border-emerald-500/30 disabled:opacity-40 disabled:cursor-not-allowed"
                        >
                          <Download className={`h-3.5 w-3.5 ${isDownloading ? 'animate-bounce' : ''}`} />
                          {isDownloading ? 'Downloading...' : 'Download File'}
                        </button>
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
