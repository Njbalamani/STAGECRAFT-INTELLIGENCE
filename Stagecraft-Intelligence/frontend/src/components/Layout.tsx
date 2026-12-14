import {
  Activity, Boxes, Building2, CalendarClock, CheckSquare, Clapperboard, Image, LayoutDashboard,
  Layers, Lightbulb, LogOut, Menu, ScrollText, Settings, ShieldAlert, Sparkles, Truck, Users,
  Wallet, Wrench, X,
} from 'lucide-react';
import { useEffect, useState } from 'react';
import { NavLink, Outlet, useLocation, useNavigate } from 'react-router-dom';
import { api } from '../lib/api';
import { titleCase } from '../lib/format';
import { useAuth } from '../hooks/useAuth';
import { useFetch } from '../hooks/useFetch';
import { Avatar, cx } from './ui';

const navGroups = [
  {
    label: 'Operate',
    items: [
      { to: '/', label: 'Command Center', icon: LayoutDashboard, end: true },
      { to: '/productions', label: 'Productions', icon: Clapperboard },
      { to: '/rehearsals', label: 'Rehearsals', icon: CalendarClock },
    ],
  },
  {
    label: 'Spaces',
    items: [
      { to: '/venues', label: 'Venues', icon: Building2 },
      { to: '/stages', label: 'Stages', icon: Layers },
      { to: '/designer', label: 'Stage Designer', icon: Boxes },
      { to: '/lighting', label: 'Lighting Studio', icon: Lightbulb },
    ],
  },
  {
    label: 'Resources',
    items: [
      { to: '/crew', label: 'Crew', icon: Users },
      { to: '/equipment', label: 'Equipment', icon: Wrench },
      { to: '/vendors', label: 'Vendors', icon: Truck },
      { to: '/budgets', label: 'Budgets', icon: Wallet },
    ],
  },
  {
    label: 'Governance',
    items: [
      { to: '/safety', label: 'Safety & Risk', icon: ShieldAlert },
      { to: '/approvals', label: 'Approvals', icon: CheckSquare },
      { to: '/ai', label: 'AI Studio', icon: Sparkles },
      { to: '/media', label: 'Media Library', icon: Image },
      { to: '/audit', label: 'Audit Trail', icon: ScrollText },
      { to: '/settings', label: 'Workspace', icon: Settings },
    ],
  },
];

export function Layout() {
  const { user, tenant, logout } = useAuth();
  const location = useLocation();
  const navigate = useNavigate();
  const [sidebarOpen, setSidebarOpen] = useState(false);
  const ai = useFetch(() => api.get<{ status?: string }>('/api/ai/models'), [], true);

  useEffect(() => {
    setSidebarOpen(false);
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }, [location.pathname]);

  const aiOnline = ai.data?.status === 'online' || Boolean(ai.data && 'models' in ai.data && (ai.data as { models?: unknown[] }).models && ((ai.data as { models?: unknown[] }).models?.length ?? 0) > 0);

  const currentLabel =
    navGroups.flatMap((group) => group.items).find((item) =>
      item.end ? location.pathname === item.to : location.pathname.startsWith(item.to),
    )?.label ?? 'Stagecraft';

  async function handleLogout() {
    logout();
    navigate('/login', { replace: true });
  }

  return (
    <div className="app-shell">
      <div className="ambient" aria-hidden="true">
        <span className="orb orb-a" />
        <span className="orb orb-b" />
        <span className="orb orb-c" />
        <span className="grid-overlay" />
      </div>

      <aside className={cx('sidebar', sidebarOpen && 'sidebar-open')}>
        <div className="brand">
          <div className="brand-mark">
            <span />
            <span />
            <span />
          </div>
          <div className="brand-text">
            <strong>STAGECRAFT</strong>
            <em>INTELLIGENCE</em>
          </div>
          <button type="button" className="sidebar-close" onClick={() => setSidebarOpen(false)} aria-label="Close navigation">
            <X size={18} />
          </button>
        </div>

        <nav className="nav">
          {navGroups.map((group) => (
            <div key={group.label} className="nav-group">
              <div className="nav-label">{group.label}</div>
              {group.items.map((item) => (
                <NavLink
                  key={item.to}
                  to={item.to}
                  end={item.end}
                  className={({ isActive }) => cx('nav-item', isActive && 'nav-item-active')}
                >
                  <item.icon size={17} />
                  <span>{item.label}</span>
                </NavLink>
              ))}
            </div>
          ))}
        </nav>

        <div className="sidebar-foot">
          <div className="side-status">
            <span className={cx('status-dot', aiOnline ? 'dot-online' : 'dot-offline')} />
            <div>
              <strong>AI engine</strong>
              <span>{aiOnline ? 'Connected' : 'Local fallback'}</span>
            </div>
            <Activity size={15} />
          </div>
          <div className="side-tenant">
            <span className="tenant-chip" style={{ borderColor: `${tenant?.accentColor ?? '#7c5cff'}55`, color: tenant?.accentColor ?? '#b9a7ff' }}>
              {tenant?.logoText ?? 'SI'}
            </span>
            <div>
              <strong>{tenant?.name ?? 'Workspace'}</strong>
              <span>{tenant?.plan ?? 'ENTERPRISE'} · {tenant?.region ?? 'us-east'}</span>
            </div>
          </div>
        </div>
      </aside>

      {sidebarOpen && <button type="button" className="sidebar-scrim" onClick={() => setSidebarOpen(false)} aria-label="Close navigation" />}

      <div className="main-shell">
        <header className="topbar">
          <button type="button" className="menu-btn" onClick={() => setSidebarOpen(true)} aria-label="Open navigation">
            <Menu size={19} />
          </button>
          <div className="topbar-title">
            <span className="crumb">Stagecraft /</span>
            <strong>{currentLabel}</strong>
          </div>
          <div className="topbar-right">
            <span className="live-pill">
              <span className="pulse" /> LIVE DATA
            </span>
            <div className="topbar-user">
              <div className="user-meta">
                <strong>{user?.fullName ?? 'Operator'}</strong>
                <span>{titleCase(user?.role)}</span>
              </div>
              <Avatar name={user?.fullName} color={user?.avatarColor} size={36} />
            </div>
            <button type="button" className="icon-btn" onClick={handleLogout} title="Sign out" aria-label="Sign out">
              <LogOut size={17} />
            </button>
          </div>
        </header>

        <main className="content">
          <Outlet />
        </main>

        <footer className="app-footer">
          <span>Stagecraft Intelligence v1.0</span>
          <span>Lighting previews are simulations — not validated photometric calculations.</span>
          <span>Venue models are layout visualizations, not certified safety simulations.</span>
        </footer>
      </div>
    </div>
  );
}
