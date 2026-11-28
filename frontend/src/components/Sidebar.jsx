import { NavLink, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import {
  LayoutDashboard, Package, Paintbrush, ShoppingCart,
  FileText, Shield, LogOut, Zap
} from 'lucide-react'

const navItems = {
  ADMIN: [
    { to: '/dashboard', icon: LayoutDashboard, label: 'Dashboard' },
    { to: '/assets', icon: Package, label: 'Marketplace' },
    { to: '/orders', icon: ShoppingCart, label: 'All Orders' },
    { to: '/admin', icon: Shield, label: 'Admin Panel' },
  ],
  CREATOR: [
    { to: '/dashboard', icon: LayoutDashboard, label: 'Dashboard' },
    { to: '/assets', icon: Package, label: 'Marketplace' },
    { to: '/my-assets', icon: Paintbrush, label: 'Creator Studio' },
  ],
  BUYER: [
    { to: '/dashboard', icon: LayoutDashboard, label: 'Dashboard' },
    { to: '/assets', icon: Package, label: 'Marketplace' },
    { to: '/orders', icon: ShoppingCart, label: 'My Orders' },
    { to: '/licenses', icon: FileText, label: 'My Licenses' },
  ],
}

export default function Sidebar() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()
  const links = navItems[user?.role] || []

  const handleLogout = () => {
    logout()
    navigate('/login')
  }

  return (
    <aside className="w-64 min-h-screen bg-slate-900/80 border-r border-slate-700/50 flex flex-col backdrop-blur-sm">
      {/* Logo */}
      <div className="px-6 py-5 border-b border-slate-700/50">
        <div className="flex items-center gap-2">
          <div className="p-2 rounded-xl bg-brand-500/20">
            <Zap className="h-5 w-5 text-brand-400" />
          </div>
          <div>
            <span className="font-bold text-white text-sm">AssetVault</span>
            <p className="text-xs text-slate-500">Digital Marketplace</p>
          </div>
        </div>
      </div>

      {/* Nav links */}
      <nav className="flex-1 px-3 py-4 space-y-1">
        {links.map(({ to, icon: Icon, label }) => (
          <NavLink
            key={to}
            to={to}
            className={({ isActive }) =>
              `flex items-center gap-3 px-3 py-2.5 rounded-xl text-sm font-medium transition-all duration-150 ${
                isActive
                  ? 'bg-brand-500/20 text-brand-300 border border-brand-500/30'
                  : 'text-slate-400 hover:text-white hover:bg-slate-800/60'
              }`
            }
          >
            <Icon className="h-4 w-4 flex-shrink-0" />
            {label}
          </NavLink>
        ))}
      </nav>

      {/* User + logout */}
      <div className="px-3 py-4 border-t border-slate-700/50">
        <div className="px-3 py-2 mb-2">
          <p className="text-xs font-semibold text-white truncate">{user?.username}</p>
          <span className={`inline-flex items-center px-2 py-0.5 rounded-full text-xs font-medium mt-1 ${
            user?.role === 'ADMIN' ? 'bg-rose-500/20 text-rose-400' :
            user?.role === 'CREATOR' ? 'bg-violet-500/20 text-violet-400' :
            'bg-emerald-500/20 text-emerald-400'
          }`}>
            {user?.role}
          </span>
        </div>
        <button
          onClick={handleLogout}
          className="w-full flex items-center gap-3 px-3 py-2.5 rounded-xl text-sm font-medium text-slate-400 hover:text-rose-400 hover:bg-rose-500/10 transition-all duration-150"
        >
          <LogOut className="h-4 w-4" />
          Sign Out
        </button>
      </div>
    </aside>
  )
}
