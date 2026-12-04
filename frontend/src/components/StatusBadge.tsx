import type { ReportStatusCode } from '../types';

const STATUS_STYLES: Record<ReportStatusCode, string> = {
  RECEBIDO: 'bg-blue-50 text-blue-700 border-blue-200',
  EM_ANALISE: 'bg-amber-50 text-amber-800 border-amber-200',
  ENCAMINHADO: 'bg-purple-50 text-purple-700 border-purple-200',
  RESOLVIDO: 'bg-emerald-50 text-emerald-700 border-emerald-200',
  REJEITADO: 'bg-red-50 text-red-700 border-red-200',
};

const DOT_STYLES: Record<ReportStatusCode, string> = {
  RECEBIDO: 'bg-blue-600',
  EM_ANALISE: 'bg-amber-500',
  ENCAMINHADO: 'bg-purple-600',
  RESOLVIDO: 'bg-emerald-600',
  REJEITADO: 'bg-red-600',
};

export function StatusBadge({
  status,
  label,
}: {
  status: ReportStatusCode;
  label: string;
}) {
  return (
    <span
      className={`inline-flex items-center gap-1.5 rounded-full border px-2.5 py-0.5 text-xs font-semibold ${
        STATUS_STYLES[status] ?? 'bg-slate-100 text-slate-700 border-slate-200'
      }`}
    >
      <span className={`h-1.5 w-1.5 rounded-full ${DOT_STYLES[status] ?? 'bg-slate-500'}`} />
      {label}
    </span>
  );
}
