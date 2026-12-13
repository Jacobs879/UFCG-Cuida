import { CheckCircle2, ClipboardList, Inbox, Loader } from 'lucide-react';
import type { ComponentType } from 'react';
import type { ReportSummary } from '../types';

interface SummaryCardsProps {
  summary: ReportSummary | null;
  loading: boolean;
  error: string | null;
}

interface CardConfig {
  key: string;
  label: string;
  value: (summary: ReportSummary) => number;
  icon: ComponentType<{ className?: string }>;
  accent: string;
}

const CARDS: CardConfig[] = [
  {
    key: 'total',
    label: 'Total',
    value: (s) => s.total,
    icon: ClipboardList,
    accent: 'bg-slate-100 text-slate-700',
  },
  {
    key: 'recebidos',
    label: 'Recebidos',
    value: (s) => s.recebido,
    icon: Inbox,
    accent: 'bg-blue-50 text-blue-700',
  },
  {
    key: 'andamento',
    label: 'Em andamento',
    value: (s) => s.emAnalise + s.encaminhado,
    icon: Loader,
    accent: 'bg-amber-50 text-amber-700',
  },
  {
    key: 'resolvidos',
    label: 'Resolvidos',
    value: (s) => s.resolvido,
    icon: CheckCircle2,
    accent: 'bg-emerald-50 text-emerald-700',
  },
];

export function SummaryCards({ summary, loading, error }: SummaryCardsProps) {
  if (error) {
    return (
      <div className="rounded-xl border border-red-200 bg-red-50 p-3 text-xs text-red-700">
        Não foi possível carregar o resumo: {error}
      </div>
    );
  }

  return (
    <div className="grid grid-cols-2 gap-3 lg:grid-cols-4" aria-live="polite">
      {CARDS.map(({ key, label, value, icon: Icon, accent }) => (
        <div
          key={key}
          className="flex items-center gap-3 rounded-2xl border border-slate-200 bg-white p-3 shadow-xs"
        >
          <span className={`rounded-xl p-2 ${accent}`}>
            <Icon className="h-4 w-4" />
          </span>
          <div className="min-w-0">
            <p className="truncate text-[11px] font-semibold uppercase tracking-wide text-slate-500">
              {label}
            </p>
            <p className="text-lg font-bold leading-tight text-slate-900">
              {loading || !summary ? '–' : value(summary)}
            </p>
          </div>
        </div>
      ))}
    </div>
  );
}
