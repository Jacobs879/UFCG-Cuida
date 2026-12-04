import {
  Bell,
  ClipboardCheck,
  FilePlus2,
  LogOut,
  MapPinned,
  ShieldCheck,
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';

export type ActiveTab = 'map' | 'new' | 'mine' | 'triage';

interface NavbarProps {
  activeTab: ActiveTab;
  onSelectTab: (tab: ActiveTab) => void;
}

export function Navbar({ activeTab, onSelectTab }: NavbarProps) {
  const { user, unreadNotifications, logout } = useAuth();
  if (!user) return null;

  const navItems: Array<{
    id: ActiveTab;
    label: string;
    icon: typeof MapPinned;
    badge?: number;
    triageOnly?: boolean;
  }> = [
    { id: 'map', label: 'Mapa', icon: MapPinned },
    { id: 'new', label: 'Relatar problema', icon: FilePlus2 },
    {
      id: 'mine',
      label: 'Meus relatos',
      icon: Bell,
      badge: unreadNotifications > 0 ? unreadNotifications : undefined,
    },
    { id: 'triage', label: 'Triagem', icon: ClipboardCheck, triageOnly: true },
  ];

  const visibleItems = navItems.filter(
    (item) => !item.triageOnly || user.role === 'TRIAGE'
  );

  return (
    <header className="sticky top-0 z-30 border-b border-slate-200 bg-white/95 backdrop-blur">
      <div className="mx-auto flex max-w-7xl items-center justify-between gap-3 px-4 py-3 sm:px-6">
        <button
          type="button"
          onClick={() => onSelectTab('map')}
          className="flex items-center gap-2.5 text-left"
        >
          <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-ufcg-700 text-white shadow-sm">
            <MapPinned className="h-5 w-5" />
          </div>
          <div>
            <div className="flex items-center gap-2">
              <span className="text-base font-bold tracking-tight text-slate-900">
                UFCG Cuida
              </span>
              {user.role === 'TRIAGE' && (
                <span className="hidden items-center gap-1 rounded-full bg-purple-50 px-2 py-0.5 text-[11px] font-semibold text-purple-700 sm:inline-flex">
                  <ShieldCheck className="h-3 w-3" /> Triagem
                </span>
              )}
            </div>
            <p className="hidden text-xs text-slate-500 sm:block">
              Zeladoria participativa dos campi
            </p>
          </div>
        </button>

        <nav className="hidden items-center gap-1 md:flex">
          {visibleItems.map((item) => {
            const Icon = item.icon;
            const active = activeTab === item.id;
            return (
              <button
                key={item.id}
                type="button"
                onClick={() => onSelectTab(item.id)}
                className={`relative flex items-center gap-2 rounded-lg px-3 py-2 text-sm font-medium transition ${
                  active
                    ? 'bg-ufcg-50 text-ufcg-700'
                    : 'text-slate-600 hover:bg-slate-100 hover:text-slate-900'
                }`}
              >
                <Icon className="h-4 w-4" />
                <span>{item.label}</span>
                {item.badge != null && (
                  <span className="rounded-full bg-red-600 px-1.5 py-0.5 text-[11px] font-bold leading-none text-white">
                    {item.badge}
                  </span>
                )}
              </button>
            );
          })}
        </nav>

        <div className="flex items-center gap-3">
          <div className="hidden text-right sm:block">
            <div className="text-sm font-semibold text-slate-800">{user.firstName}</div>
            <div className="text-xs text-slate-500">{user.email}</div>
          </div>
          <button
            type="button"
            onClick={logout}
            title="Sair"
            className="inline-flex items-center gap-1.5 rounded-lg border border-slate-200 px-3 py-1.5 text-xs font-semibold text-slate-700 transition hover:bg-slate-100"
          >
            <LogOut className="h-3.5 w-3.5" />
            <span>Sair</span>
          </button>
        </div>
      </div>

      {/* Navegacao mobile */}
      <nav className="flex items-center justify-around border-t border-slate-100 bg-white px-2 py-1.5 md:hidden">
        {visibleItems.map((item) => {
          const Icon = item.icon;
          const active = activeTab === item.id;
          return (
            <button
              key={item.id}
              type="button"
              onClick={() => onSelectTab(item.id)}
              className={`relative flex flex-col items-center gap-0.5 rounded-lg px-2.5 py-1 text-[11px] font-medium ${
                active ? 'text-ufcg-700' : 'text-slate-500'
              }`}
            >
              <Icon className="h-4 w-4" />
              <span>{item.label}</span>
              {item.badge != null && (
                <span className="absolute right-1 top-0.5 rounded-full bg-red-600 px-1 text-[10px] font-bold text-white">
                  {item.badge}
                </span>
              )}
            </button>
          );
        })}
      </nav>
    </header>
  );
}
