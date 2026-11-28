import { useLocation } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { Bell } from 'lucide-react'

const titles = {
  '/dashboard': 'Dashboard',
  '/assets': 'Marketplace',
  '/my-assets': 'Creator Studio',
  '/orders': 'Orders',
  '/licenses': 'My Licenses',
  '/admin': 'Admin Panel',
}

export default function Navbar() {
  const { user } = useAuth()
  const { pathname } = useLocation()

  const initials = user?.username?.slice(0, 2).toUpperCase() || 'U'
  const title = titles[pathname] || 'AssetVault'

  return (
    <header className="h-16 bg-slate-900/60 border-b border-slate-700/50 flex items-center justify-between px-6 backdrop-blur-sm sticky top-0 z-10">
      <div>
        <h1 className="text-lg font-semibold text-white">{title}</h1>
        <p className="text-xs text-slate-500">Digital Asset Marketplace</p>
      </div>
      <div className="flex items-center gap-3">
        <button className="p-2 rounded-xl text-slate-400 hover:text-white hover:bg-slate-800 transition-colors">
          <Bell className="h-5 w-5" />
        </button>
        <div className="flex items-center gap-2">
          <div className="h-9 w-9 rounded-xl bg-gradient-to-br from-brand-400 to-brand-600 flex items-center justify-center text-white text-sm font-bold">
            {initials}
          </div>
          <div className="hidden sm:block">
            <p className="text-sm font-medium text-white leading-none">{user?.username}</p>
            <p className="text-xs text-slate-500 mt-0.5">{user?.role}</p>
          </div>
        </div>
      </div>
    </header>
  )
}
