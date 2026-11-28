import { useEffect, useState } from 'react'
import { authApi } from '../api/client'
import LoadingSpinner from '../components/LoadingSpinner'
import { Shield, Users, Trash2, Edit, X, Check, UserPlus, RefreshCw } from 'lucide-react'
import toast from 'react-hot-toast'

const roleColors = {
  ADMIN: 'bg-rose-500/20 text-rose-400 border-rose-500/30',
  CREATOR: 'bg-violet-500/20 text-violet-400 border-violet-500/30',
  BUYER: 'bg-emerald-500/20 text-emerald-400 border-emerald-500/30',
}

export default function AdminPage() {
  const [users, setUsers] = useState([])
  const [loading, setLoading] = useState(true)
  const [editingUser, setEditingUser] = useState(null)
  const [editForm, setEditForm] = useState({ email: '', password: '' })
  const [saving, setSaving] = useState(false)
  const [createOpen, setCreateOpen] = useState(false)
  const [createForm, setCreateForm] = useState({ username: '', email: '', password: '', role: 'BUYER' })
  const [creating, setCreating] = useState(false)

  const load = async () => {
    setLoading(true)
    try {
      const res = await authApi.getUsers()
      setUsers(res.data)
    } catch {
      toast.error('Failed to load users')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { load() }, [])

  const startEdit = (u) => {
    setEditingUser(u.userId || u.id)
    setEditForm({ email: u.email || '', password: '' })
  }

  const cancelEdit = () => {
    setEditingUser(null)
    setEditForm({ email: '', password: '' })
  }

  const saveEdit = async (u) => {
    setSaving(true)
    try {
      const payload = {}
      if (editForm.email) payload.email = editForm.email
      if (editForm.password) payload.password = editForm.password
      await authApi.updateUser(u.userId || u.id, payload)
      toast.success('User updated successfully!')
      setEditingUser(null)
      load()
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to update user')
    } finally {
      setSaving(false)
    }
  }

  const handleDelete = async (u) => {
    if (!confirm(`Delete user "${u.username}"? This cannot be undone.`)) return
    if (u.username === 'admin') return toast.error('Cannot delete the primary admin account!')
    try {
      await authApi.deleteUser(u.userId || u.id)
      toast.success('User deleted successfully!')
      load()
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to delete user')
    }
  }

  const handleCreateUser = async (e) => {
    e.preventDefault()
    if (!createForm.username || !createForm.email || !createForm.password) {
      return toast.error('All fields are required')
    }
    setCreating(true)
    try {
      await authApi.register(createForm)
      toast.success(`User "${createForm.username}" created successfully!`)
      setCreateForm({ username: '', email: '', password: '', role: 'BUYER' })
      setCreateOpen(false)
      load()
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to create user')
    } finally {
      setCreating(false)
    }
  }

  const stats = {
    total: users.length,
    admins: users.filter(u => u.role === 'ADMIN').length,
    creators: users.filter(u => u.role === 'CREATOR').length,
    buyers: users.filter(u => u.role === 'BUYER').length,
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div className="flex items-center gap-3">
          <div className="p-2.5 rounded-xl bg-rose-500/20">
            <Shield className="h-6 w-6 text-rose-400" />
          </div>
          <div>
            <h2 className="text-2xl font-bold text-white">Admin Panel</h2>
            <p className="text-slate-400 text-sm">System administration and user access control</p>
          </div>
        </div>

        <div className="flex items-center gap-2 self-start sm:self-auto">
          <button
            onClick={load}
            className="btn-secondary p-2.5 rounded-xl text-slate-400 hover:text-white"
            title="Refresh users"
          >
            <RefreshCw className={`h-4 w-4 ${loading ? 'animate-spin' : ''}`} />
          </button>
          <button
            onClick={() => setCreateOpen(true)}
            className="btn-primary flex items-center gap-2"
          >
            <UserPlus className="h-4 w-4" />
            Add User
          </button>
        </div>
      </div>

      {/* User stats */}
      <div className="grid grid-cols-2 sm:grid-cols-4 gap-4">
        {[
          { label: 'Total Users', value: stats.total, color: 'text-white' },
          { label: 'Admins', value: stats.admins, color: 'text-rose-400' },
          { label: 'Creators', value: stats.creators, color: 'text-violet-400' },
          { label: 'Buyers', value: stats.buyers, color: 'text-emerald-400' },
        ].map(s => (
          <div key={s.label} className="glass rounded-xl border border-slate-700/50 p-4 text-center">
            <p className={`text-2xl font-bold ${s.color}`}>{s.value}</p>
            <p className="text-xs text-slate-500 mt-1">{s.label}</p>
          </div>
        ))}
      </div>

      {/* Users table */}
      {loading ? (
        <div className="flex items-center justify-center h-64">
          <LoadingSpinner size="lg" text="Loading users..." />
        </div>
      ) : (
        <div className="glass rounded-2xl border border-slate-700/50 overflow-hidden">
          <div className="flex items-center gap-3 px-6 py-4 border-b border-slate-700/50">
            <Users className="h-4 w-4 text-slate-400" />
            <span className="text-sm font-medium text-white">{users.length} Registered Accounts</span>
          </div>
          <div className="overflow-x-auto">
            <table className="w-full">
              <thead>
                <tr className="border-b border-slate-700/30">
                  <th className="text-left text-xs font-medium text-slate-400 uppercase tracking-wider px-6 py-3">User ID</th>
                  <th className="text-left text-xs font-medium text-slate-400 uppercase tracking-wider px-6 py-3">Username</th>
                  <th className="text-left text-xs font-medium text-slate-400 uppercase tracking-wider px-6 py-3">Email</th>
                  <th className="text-left text-xs font-medium text-slate-400 uppercase tracking-wider px-6 py-3">Role</th>
                  <th className="text-right text-xs font-medium text-slate-400 uppercase tracking-wider px-6 py-3">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-700/30">
                {users.map(u => {
                  const uid = u.userId || u.id
                  const isEditing = editingUser === uid
                  return (
                    <tr key={uid} className="hover:bg-slate-800/30 transition-colors">
                      <td className="px-6 py-4 font-mono text-xs text-slate-500">#{uid}</td>
                      <td className="px-6 py-4 font-medium text-white text-sm">{u.username}</td>
                      <td className="px-6 py-4 text-sm text-slate-300">
                        {isEditing ? (
                          <input
                            className="input-field text-sm py-1.5 w-52"
                            value={editForm.email}
                            onChange={e => setEditForm(f => ({ ...f, email: e.target.value }))}
                            placeholder="New email"
                          />
                        ) : (u.email || '—')}
                      </td>
                      <td className="px-6 py-4">
                        <span className={`inline-flex items-center px-2.5 py-1 rounded-lg text-xs font-medium border ${roleColors[u.role] || roleColors.BUYER}`}>
                          {u.role}
                        </span>
                      </td>
                      <td className="px-6 py-4 text-right">
                        <div className="flex items-center justify-end gap-2">
                          {isEditing ? (
                            <>
                              <input
                                className="input-field text-sm py-1.5 w-36"
                                type="password"
                                value={editForm.password}
                                onChange={e => setEditForm(f => ({ ...f, password: e.target.value }))}
                                placeholder="New password"
                              />
                              <button
                                onClick={() => saveEdit(u)}
                                disabled={saving}
                                className="p-1.5 rounded-lg bg-emerald-500/20 text-emerald-400 hover:bg-emerald-500/30 transition-colors border border-emerald-500/30"
                                title="Save"
                              >
                                <Check className="h-4 w-4" />
                              </button>
                              <button
                                onClick={cancelEdit}
                                className="p-1.5 rounded-lg bg-slate-700/50 text-slate-400 hover:text-white transition-colors"
                                title="Cancel"
                              >
                                <X className="h-4 w-4" />
                              </button>
                            </>
                          ) : (
                            <>
                              {u.username !== 'admin' && (
                                <>
                                  <button
                                    onClick={() => startEdit(u)}
                                    className="p-1.5 rounded-lg text-brand-400 hover:bg-brand-500/10 transition-colors"
                                    title="Edit user"
                                  >
                                    <Edit className="h-4 w-4" />
                                  </button>
                                  <button
                                    onClick={() => handleDelete(u)}
                                    className="p-1.5 rounded-lg text-rose-400 hover:bg-rose-500/10 transition-colors"
                                    title="Delete user"
                                  >
                                    <Trash2 className="h-4 w-4" />
                                  </button>
                                </>
                              )}
                              {u.username === 'admin' && (
                                <span className="text-xs text-slate-600 italic">Protected</span>
                              )}
                            </>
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

      {/* Create User Modal */}
      {createOpen && (
        <div className="modal-overlay" onClick={() => setCreateOpen(false)}>
          <div className="modal-content max-w-md" onClick={e => e.stopPropagation()}>
            <div className="flex items-center justify-between mb-5">
              <div className="flex items-center gap-3">
                <div className="p-2 rounded-xl bg-brand-500/20">
                  <UserPlus className="h-5 w-5 text-brand-400" />
                </div>
                <h3 className="text-xl font-bold text-white">Create New User</h3>
              </div>
              <button onClick={() => setCreateOpen(false)} className="p-2 rounded-xl text-slate-400 hover:text-white hover:bg-slate-800 transition-colors">
                <X className="h-5 w-5" />
              </button>
            </div>

            <form onSubmit={handleCreateUser} className="space-y-4">
              <div>
                <label className="block text-xs font-medium text-slate-400 mb-1.5">Username *</label>
                <input
                  className="input-field w-full"
                  placeholder="username"
                  value={createForm.username}
                  onChange={e => setCreateForm(f => ({ ...f, username: e.target.value }))}
                  required
                />
              </div>

              <div>
                <label className="block text-xs font-medium text-slate-400 mb-1.5">Email Address *</label>
                <input
                  className="input-field w-full"
                  type="email"
                  placeholder="user@example.com"
                  value={createForm.email}
                  onChange={e => setCreateForm(f => ({ ...f, email: e.target.value }))}
                  required
                />
              </div>

              <div>
                <label className="block text-xs font-medium text-slate-400 mb-1.5">Password *</label>
                <input
                  className="input-field w-full"
                  type="password"
                  placeholder="••••••••"
                  value={createForm.password}
                  onChange={e => setCreateForm(f => ({ ...f, password: e.target.value }))}
                  required
                  minLength={6}
                />
              </div>

              <div>
                <label className="block text-xs font-medium text-slate-400 mb-1.5">Role *</label>
                <select
                  className="input-field w-full"
                  value={createForm.role}
                  onChange={e => setCreateForm(f => ({ ...f, role: e.target.value }))}
                >
                  <option value="BUYER">BUYER (Purchases assets & downloads)</option>
                  <option value="CREATOR">CREATOR (Uploads & sells assets)</option>
                  <option value="ADMIN">ADMIN (Full platform control)</option>
                </select>
              </div>

              <div className="flex gap-3 pt-3">
                <button type="button" onClick={() => setCreateOpen(false)} className="btn-secondary flex-1">
                  Cancel
                </button>
                <button type="submit" disabled={creating} className="btn-primary flex-1">
                  {creating ? 'Creating...' : 'Create Account'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  )
}
