
import { useCallback, useEffect, useState } from 'react';
import { Bell, CheckCheck, FileText, MapPin, ThumbsUp } from 'lucide-react';
import { api } from '../services/api';
import { useAuth } from '../context/AuthContext';
import type { NotificationItem, ReportItem } from '../types';
import { StatusBadge } from '../components/StatusBadge';
import { CategoryIcon } from '../components/CategoryIcon';

interface MyReportsPageProps {
  onSelectReport: (id: number) => void;
  refreshSignal: number;
  onToast: (message: string) => void;
}

export function MyReportsPage({
  onSelectReport,
  refreshSignal,
  onToast,
}: MyReportsPageProps) {
  const { refreshUnreadCount } = useAuth();

  const [reports, setReports] = useState<ReportItem[]>([]);
  const [notifications, setNotifications] = useState<NotificationItem[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const loadData = useCallback(async () => {
    setLoading(true);
    setError(null);

    try {
      const [myReps, notifs] = await Promise.all([
        api.listMyReports(),
        api.listNotifications(),
      ]);

      setReports(myReps);
      setNotifications(notifs);
    } catch (err) {
      setError(
        err instanceof Error
          ? err.message
          : 'Erro ao carregar seus relatos.'
      );
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    void loadData();
  }, [loadData, refreshSignal]);

  // Marcar uma notificação individualmente como lida e abrir o relato correspondente
  const handleMarkAsRead = async (notif: NotificationItem) => {
    if (!notif.read) {
      try {
        await api.markNotificationAsRead(notif.id);

        setNotifications((prev) =>
          prev.map((n) =>
            n.id === notif.id ? { ...n, read: true } : n
          )
        );

        await refreshUnreadCount();
      } catch (err) {
        setError(
          err instanceof Error
            ? err.message
            : 'Erro ao marcar notificação como lida.'
        );
      }
    }
    onSelectReport(notif.reportId);
  };

  // Marcar todas as notificações como lidas
  const handleMarkAllRead = async () => {
    try {
      await api.markAllNotificationsAsRead();

      setNotifications((prev) =>
        prev.map((n) => ({ ...n, read: true }))
      );

      await refreshUnreadCount();

      onToast('Todas as notificações foram marcadas como lidas!');
    } catch (err) {
      setError(
        err instanceof Error
          ? err.message
          : 'Erro ao marcar notificações como lidas.'
      );
    }
  };

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-xl font-bold text-slate-900 sm:text-2xl">
          Meus Relatos e Notificações
        </h1>
        <p className="text-xs text-slate-500 sm:text-sm">
          Acompanhe o andamento das ocorrências registradas por você.
        </p>
      </div>

      {error && (
        <div className="rounded-xl border border-red-200 bg-red-50 p-3 text-sm text-red-700">
          {error}
        </div>
      )}

      <section className="rounded-2xl border border-slate-200 bg-white p-5 shadow-xs">
        <div className="mb-3 flex flex-wrap items-center justify-between gap-2">
          <h2 className="flex items-center gap-2 text-sm font-bold text-slate-900">
            <Bell className="h-4 w-4 text-ufcg-700" />
            Avisos da equipe de triagem ({notifications.length})
          </h2>

          {notifications.some((n) => !n.read) && (
            <button
              type="button"
              onClick={handleMarkAllRead}
              className="inline-flex items-center gap-1 text-xs font-semibold text-ufcg-700 hover:underline"
            >
              <CheckCheck className="h-3.5 w-3.5" />
              Marcar todas como lidas
            </button>
          )}
        </div>

        {notifications.length === 0 ? (
          <p className="text-xs text-slate-500">
            Nenhuma atualização recebida até o momento.
          </p>
        ) : (
          <div className="space-y-2">
            {notifications.map((notif) => (
              <button
                key={notif.id}
                type="button"
                onClick={() => handleMarkAsRead(notif)}
                className={`w-full rounded-xl border p-3 text-left transition ${
                  notif.read
                    ? 'border-slate-200 bg-slate-50/50 hover:bg-slate-50'
                    : 'border-ufcg-600/40 bg-ufcg-50/60 hover:bg-ufcg-50'
                }`}
              >
                <div className="flex flex-wrap items-center justify-between gap-2">
                  <span className="text-xs font-bold text-slate-900">
                    {notif.message}
                  </span>

                  {!notif.read && (
                    <span className="rounded-full bg-ufcg-700 px-2 py-0.5 text-[10px] font-bold text-white">
                      Nova
                    </span>
                  )}
                </div>

                {notif.institutionalResponse && (
                  <p className="mt-1 text-xs text-slate-600">
                    Resposta: {notif.institutionalResponse}
                  </p>
                )}
              </button>
            ))}
          </div>
        )}
      </section>

      <section className="space-y-3">
        <h2 className="flex items-center gap-2 text-sm font-bold text-slate-900">
          <FileText className="h-4 w-4 text-ufcg-700" />
          Ocorrências registradas por mim ({reports.length})
        </h2>

        {loading ? (
          <div className="rounded-2xl border border-slate-200 bg-white p-8 text-center text-xs text-slate-500">
            Carregando seus relatos...
          </div>
        ) : reports.length === 0 ? (
          <div className="rounded-2xl border border-dashed border-slate-300 bg-white p-8 text-center">
            <p className="text-sm font-semibold text-slate-700">
              Nenhum relato encontrado para sua conta.
            </p>
            <p className="mt-1 text-xs text-slate-500">
              Quando você registrar um problema no campus, ele aparecerá aqui com o histórico
              completo.
            </p>
          </div>
        ) : (
          <div className="grid gap-3 sm:grid-cols-2">
            {reports.map((report) => (
              <div
                key={report.id}
                onClick={() => onSelectReport(report.id)}
                className="cursor-pointer rounded-2xl border border-slate-200 bg-white p-4 shadow-xs transition hover:border-ufcg-600/50 hover:shadow-sm"
              >
                <div className="flex items-center justify-between gap-2">
                  <StatusBadge
                    status={report.status}
                    label={report.statusLabel}
                  />

                  <span className="inline-flex items-center gap-1 text-xs font-semibold text-slate-500">
                    <ThumbsUp className="h-3.5 w-3.5" />
                    {report.supportCount}
                  </span>
                </div>

                <h3 className="mt-2.5 text-sm font-bold text-slate-900">
                  {report.title}
                </h3>

                <div className="mt-2 flex flex-wrap items-center gap-3 text-xs text-slate-500">
                  <span className="inline-flex items-center gap-1 font-medium text-slate-700">
                    <CategoryIcon
                      category={report.category}
                      className="h-3.5 w-3.5"
                    />
                    {report.categoryLabel}
                  </span>

                  <span className="inline-flex items-center gap-1">
                    <MapPin className="h-3.5 w-3.5" />
                    {report.locationDetail || report.campusLabel}
                  </span>
                </div>
              </div>
            ))}
          </div>
        )}
      </section>
    </div>
  );
}
