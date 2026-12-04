import { useCallback, useEffect, useState } from 'react';
import { ClipboardCheck, MapPin, ThumbsUp } from 'lucide-react';
import { api } from '../services/api';
import { useAuth } from '../context/AuthContext';
import type { ReportItem, ReportStatusCode } from '../types';
import { StatusBadge } from '../components/StatusBadge';
import { CategoryIcon } from '../components/CategoryIcon';

interface TriagePageProps {
  onSelectReport: (id: number) => void;
  refreshSignal: number;
}

export function TriagePage({ onSelectReport, refreshSignal }: TriagePageProps) {
  const { metadata } = useAuth();
  const [statusFilter, setStatusFilter] = useState<ReportStatusCode | ''>('');
  const [reports, setReports] = useState<ReportItem[]>([]);
  const [loading, setLoading] = useState(true);

  const loadQueue = useCallback(async () => {
    setLoading(true);
    try {
      const list = await api.listReports({
        status: statusFilter,
        sortBy: 'relevance',
      });
      setReports(list);
    } finally {
      setLoading(false);
    }
  }, [statusFilter]);

  useEffect(() => {
    void loadQueue();
  }, [loadQueue, refreshSignal]);

  return (
    <div className="space-y-5">
      <div className="flex flex-col justify-between gap-3 sm:flex-row sm:items-center">
        <div>
          <h1 className="flex items-center gap-2 text-xl font-bold text-slate-900 sm:text-2xl">
            <ClipboardCheck className="h-6 w-6 text-purple-700" />
            Painel da Equipe de Triagem
          </h1>
          <p className="text-xs text-slate-500 sm:text-sm">
            Analise ocorrências ordenadas por relevância coletiva e atualize a situação com
            resposta institucional (RF-08).
          </p>
        </div>

        <select
          value={statusFilter}
          onChange={(e) => setStatusFilter(e.target.value as ReportStatusCode | '')}
          className="rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-sm"
        >
          <option value="">Todas as situações</option>
          {metadata?.statuses.map((s) => (
            <option key={s.value} value={s.value}>
              {s.label}
            </option>
          ))}
        </select>
      </div>

      {loading ? (
        <div className="rounded-2xl border border-slate-200 bg-white p-8 text-center text-xs text-slate-500">
          Carregando fila de triagem...
        </div>
      ) : (
        <div className="grid gap-3 md:grid-cols-2">
          {reports.map((report) => (
            <div
              key={report.id}
              onClick={() => onSelectReport(report.id)}
              className="cursor-pointer rounded-2xl border border-slate-200 bg-white p-4 shadow-xs transition hover:border-purple-500/50 hover:shadow-sm"
            >
              <div className="flex items-center justify-between gap-2">
                <StatusBadge status={report.status} label={report.statusLabel} />
                <span className="inline-flex items-center gap-1 rounded-full bg-slate-100 px-2.5 py-0.5 text-xs font-semibold text-slate-700">
                  <ThumbsUp className="h-3.5 w-3.5" /> {report.supportCount} apoios
                </span>
              </div>

              <h3 className="mt-2.5 text-sm font-bold text-slate-900">{report.title}</h3>
              {report.description && (
                <p className="mt-1 line-clamp-2 text-xs text-slate-600">{report.description}</p>
              )}

              <div className="mt-3 flex flex-wrap items-center justify-between gap-2 border-t border-slate-100 pt-2.5 text-xs text-slate-500">
                <span className="inline-flex items-center gap-1 font-medium text-slate-700">
                  <CategoryIcon category={report.category} className="h-3.5 w-3.5" />
                  {report.categoryLabel}
                </span>
                <span className="inline-flex items-center gap-1">
                  <MapPin className="h-3.5 w-3.5" />
                  {report.locationDetail || report.campusLabel}
                </span>
                <span className="font-semibold text-purple-700">Atualizar situação →</span>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
