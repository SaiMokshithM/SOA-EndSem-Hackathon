import { useEffect, useState } from 'react'
import { licensesApi } from '../api/client'
import LoadingSpinner from '../components/LoadingSpinner'
import { FileText, Download, CheckCircle, XCircle, ExternalLink } from 'lucide-react'
import toast from 'react-hot-toast'

export default function LicensesPage() {
  const [licenses, setLicenses] = useState([])
  const [loading, setLoading] = useState(true)
  const [fetchingLink, setFetchingLink] = useState(null)
  const [links, setLinks] = useState({})

  useEffect(() => {
    licensesApi.getMy()
      .then(res => setLicenses(res.data))
      .catch(() => toast.error('Failed to load licenses'))
      .finally(() => setLoading(false))
  }, [])

  const getLink = async (license) => {
    setFetchingLink(license.id)
    try {
      const res = await licensesApi.getDownloadLink(license.id)
      const url = res.data?.downloadUrl || res.data
      setLinks(l => ({ ...l, [license.id]: url }))
      toast.success('Download link ready!')
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to get download link')
    } finally {
      setFetchingLink(null)
    }
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center gap-3">
        <div className="p-2.5 rounded-xl bg-emerald-500/20">
          <FileText className="h-6 w-6 text-emerald-400" />
        </div>
        <div>
          <h2 className="text-2xl font-bold text-white">My Licenses</h2>
          <p className="text-slate-400 text-sm">{licenses.length} licenses</p>
        </div>
      </div>

      {loading ? (
        <div className="flex items-center justify-center h-64">
          <LoadingSpinner size="lg" text="Loading licenses..." />
        </div>
      ) : licenses.length === 0 ? (
        <div className="text-center py-24 glass rounded-2xl border border-slate-700/50">
          <p className="text-5xl mb-4">📄</p>
          <p className="text-white font-semibold">No licenses yet</p>
          <p className="text-slate-400 text-sm mt-1">Confirm an order to receive a license</p>
        </div>
      ) : (
        <div className="glass rounded-2xl border border-slate-700/50 overflow-hidden">
          <div className="overflow-x-auto">
            <table className="w-full">
              <thead>
                <tr className="border-b border-slate-700/50">
                  <th className="text-left text-xs font-medium text-slate-400 uppercase tracking-wider px-6 py-4">License ID</th>
                  <th className="text-left text-xs font-medium text-slate-400 uppercase tracking-wider px-6 py-4">Asset</th>
                  <th className="text-left text-xs font-medium text-slate-400 uppercase tracking-wider px-6 py-4">Status</th>
                  <th className="text-left text-xs font-medium text-slate-400 uppercase tracking-wider px-6 py-4">Downloads</th>
                  <th className="text-left text-xs font-medium text-slate-400 uppercase tracking-wider px-6 py-4">Expires</th>
                  <th className="text-right text-xs font-medium text-slate-400 uppercase tracking-wider px-6 py-4">Download</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-700/30">
                {licenses.map(lic => {
                  const isActive = lic.status === 'ACTIVE'
                  const StatusIcon = isActive ? CheckCircle : XCircle
                  const link = links[lic.id]
                  return (
                    <tr key={lic.id} className="hover:bg-slate-800/30 transition-colors">
                      <td className="px-6 py-4 font-mono text-xs text-slate-400">{lic.id?.slice(0, 8)}...</td>
                      <td className="px-6 py-4 text-sm text-white font-medium">{lic.assetId?.slice(0, 8)}...</td>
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
                          <div className="flex-1 bg-slate-700/50 rounded-full h-1.5 max-w-20">
                            <div
                              className="bg-brand-500 h-1.5 rounded-full"
                              style={{ width: `${Math.min(100, ((lic.downloadCount || 0) / (lic.maxDownloads || 1)) * 100)}%` }}
                            />
                          </div>
                          <span className="text-xs text-slate-400">{lic.downloadCount || 0}/{lic.maxDownloads || '∞'}</span>
                        </div>
                      </td>
                      <td className="px-6 py-4 text-xs text-slate-500">
                        {lic.expiresAt ? new Date(lic.expiresAt).toLocaleDateString() : 'Never'}
                      </td>
                      <td className="px-6 py-4 text-right">
                        {link ? (
                          <a
                            href={link}
                            target="_blank"
                            rel="noopener noreferrer"
                            className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg bg-brand-500/20 text-brand-400 hover:bg-brand-500/30 text-xs font-medium transition-colors border border-brand-500/30"
                          >
                            <ExternalLink className="h-3 w-3" />
                            Open Link
                          </a>
                        ) : (
                          <button
                            onClick={() => getLink(lic)}
                            disabled={!isActive || fetchingLink === lic.id}
                            className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg bg-emerald-500/20 text-emerald-400 hover:bg-emerald-500/30 text-xs font-medium transition-colors border border-emerald-500/30 disabled:opacity-40 disabled:cursor-not-allowed"
                          >
                            <Download className="h-3 w-3" />
                            {fetchingLink === lic.id ? 'Getting...' : 'Get Link'}
                          </button>
                        )}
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
