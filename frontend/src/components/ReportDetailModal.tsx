
import { useEffect, useState } from 'react';
import {
  Calendar,
  MapPin,
  MessageSquareText,
  ThumbsUp,
  Trash2,
  User as UserIcon,
  X,
} from 'lucide-react';

import { api } from '../services/api';
import { useAuth } from '../context/AuthContext';
import type { ReportDetail, ReportStatusCode } from '../types';
import { StatusBadge } from './StatusBadge';
import { CategoryIcon } from './CategoryIcon';

interface ReportDetailModalProps {
  reportId: number | null;
  onClose: () => void;
  onUpdated: (message?: string) => void;
}

export function ReportDetailModal({
  reportId,
  onClose,
  onUpdated,
}: ReportDetailModalProps) {
  const { user, metadata, refreshUnreadCount } = useAuth();
  const [detail, setDetail] = useState<ReportDetail | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const [newStatus, setNewStatus] = useState<ReportStatusCode | ''>('');
  const [responseText, setResponseText] = useState('');
  const [submittingStatus, setSubmittingStatus] = useState(false);
  const [togglingSupport, setTogglingSupport] = useState(false);
  const [confirmingDelete, setConfirmingDelete] = useState(false);
  const [deleting, setDeleting] = useState(false);

  useEffect(() => {
    setConfirmingDelete(false);
    setDeleting(false);
    if (reportId == null) {
      setDetail(null);
      return;
    }

    setLoading(true);
    setError(null);

    api
      .getReportDetail(reportId)
      .then((res) => {
        setDetail(res);
        setNewStatus(res.report.status);
        setResponseText('');
      })
      .catch((err: Error) => setError(err.message))
      .finally(() => setLoading(false));
  }, [reportId]);

  if (reportId == null) return null;

  // Registrar ou remover apoio de um relato
  const handleToggleSupport = async () => {
    if (!detail) return;

    setTogglingSupport(true);

    try {
      const updated = await api.toggleSupport(detail.report.id);

      setDetail({
        ...detail,
        report: {
          ...detail.report,
          supportCount: updated.supportCount,
          supportedByCurrentUser: updated.supportedByCurrentUser,
        },
      });

      onUpdated();
    } catch (err) {
      setError(
        err instanceof Error
          ? err.message
          : 'Erro ao registrar apoio.'
      );
    } finally {
      setTogglingSupport(false);
    }
  };

  // Atualizar situação do relato
  const handleUpdateStatus = async (e: React.FormEvent) => {
    e.preventDefault();

    if (!detail || !newStatus) return;

    setSubmittingStatus(true);
    setError(null);

    try {
      const updated = await api.updateReportStatus(detail.report.id, {
        status: newStatus,
        institutionalResponse: responseText,
      });

      setDetail(updated);
      setResponseText('');

      // Notificar sucesso após atualização da situação
      onUpdated('Situação atualizada com sucesso!');
    } catch (err) {
      setError(
        err instanceof Error
          ? err.message
          : 'Erro ao atualizar situação.'
      );
    } finally {
      setSubmittingStatus(false);
    }
  };

  const handleDeleteReport = async () => {
    if (!detail) return;
    setDeleting(true);
    setError(null);
    try {
      await api.deleteReport(detail.report.id);
      void refreshUnreadCount();
      onUpdated('Relato excluído com sucesso!');
      onClose();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erro ao excluir relato.');
      setDeleting(false);
      setConfirmingDelete(false);
    }
  };

  const canDelete = Boolean(
    detail && (detail.report.authoredByCurrentUser || user?.role === 'TRIAGE')
  );

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4 backdrop-blur-xs">
      <div className="max-h-[90vh] w-full max-w-2xl overflow-y-auto rounded-2xl bg-white shadow-xl">

        {/* Cabeçalho */}
        <div className="sticky top-0 z-10 flex items-center justify-between border-b border-slate-100 bg-white px-5 py-4">
          <h2 className="text-base font-bold text-slate-900">
            Detalhes do Relato
          </h2>

          <button
            type="button"
            onClick={onClose}
            className="rounded-lg p-1.5 text-slate-500 hover:bg-slate-100 hover:text-slate-800"
          >
            <X className="h-5 w-5" />
          </button>
        </div>

        <div className="space-y-5 p-5">

          {/* Carregamento */}
          {loading && (
            <p className="py-8 text-center text-sm text-slate-500">
              Carregando relato...
            </p>
          )}

          {/* Erros */}
          {error && (
            <div className="rounded-xl border border-red-200 bg-red-50 p-3 text-sm text-red-700">
              {error}
            </div>
          )}

          {detail && !loading && (
            <>
              {/* Situação, categoria e apoio */}
              <div className="flex flex-wrap items-center justify-between gap-2">
                <div className="flex items-center gap-2">
                  <StatusBadge
                    status={detail.report.status}
                    label={detail.report.statusLabel}
                  />

                  <span className="inline-flex items-center gap-1 rounded-full bg-slate-100 px-2.5 py-0.5 text-xs font-medium text-slate-700">
                    <CategoryIcon
                      category={detail.report.category}
                      className="h-3.5 w-3.5"
                    />
                    {detail.report.categoryLabel}
                  </span>
                </div>

                <div className="flex flex-wrap items-center gap-2">
                  <button
                    type="button"
                    disabled={togglingSupport || deleting}
                    onClick={handleToggleSupport}
                    className={`inline-flex items-center gap-1.5 rounded-xl border px-3 py-1.5 text-xs font-semibold transition ${
                      detail.report.supportedByCurrentUser
                        ? 'border-ufcg-600 bg-ufcg-50 text-ufcg-700'
                        : 'border-slate-200 bg-white text-slate-700 hover:bg-slate-50'
                    }`}
                  >
                    <ThumbsUp className="h-3.5 w-3.5" />
                    <span>Eu também ({detail.report.supportCount})</span>
                  </button>

                  {canDelete && !confirmingDelete && (
                    <button
                      type="button"
                      disabled={deleting}
                      onClick={() => setConfirmingDelete(true)}
                      className="inline-flex items-center gap-1.5 rounded-xl border border-red-200 bg-white px-3 py-1.5 text-xs font-semibold text-red-700 transition hover:bg-red-50 disabled:opacity-50"
                    >
                      <Trash2 className="h-3.5 w-3.5" />
                      <span>Excluir relato</span>
                    </button>
                  )}
                </div>
              </div>

              {canDelete && confirmingDelete && (
                <div className="flex flex-wrap items-center justify-between gap-3 rounded-xl border border-red-200 bg-red-50 p-3.5">
                  <p className="text-xs font-semibold text-red-900">
                    Tem certeza que deseja excluir este relato permanentemente?
                  </p>
                  <div className="flex items-center gap-2">
                    <button
                      type="button"
                      disabled={deleting}
                      onClick={() => setConfirmingDelete(false)}
                      className="rounded-lg border border-slate-300 bg-white px-3 py-1.5 text-xs font-semibold text-slate-700 hover:bg-slate-50 disabled:opacity-50"
                    >
                      Cancelar
                    </button>
                    <button
                      type="button"
                      disabled={deleting}
                      onClick={handleDeleteReport}
                      className="rounded-lg bg-red-600 px-3 py-1.5 text-xs font-semibold text-white transition hover:bg-red-700 disabled:opacity-50"
                    >
                      {deleting ? 'Excluindo...' : 'Confirmar exclusão'}
                    </button>
                  </div>
                </div>
              )}

              {/* Informações principais */}
              <div>
                <h3 className="text-lg font-bold text-slate-900">
                  {detail.report.title}
                </h3>

                {detail.report.description && (
                  <p className="mt-2 whitespace-pre-line text-sm text-slate-600">
                    {detail.report.description}
                  </p>
                )}
              </div>

              {/* Informações complementares */}
              <div className="grid gap-2 rounded-xl bg-slate-50 p-3.5 text-xs text-slate-600 sm:grid-cols-2">
                <div className="flex items-center gap-2">
                  <MapPin className="h-4 w-4 text-ufcg-700" />
                  <span>
                    <b>{detail.report.campusLabel}</b>
                    {detail.report.locationDetail
                      ? ` • ${detail.report.locationDetail}`
                      : ''}
                  </span>
                </div>

                <div className="flex items-center gap-2">
                  <UserIcon className="h-4 w-4 text-slate-500" />
                  <span>
                    Publicado por: {detail.report.authorDisplayName}
                  </span>
                </div>

                <div className="flex items-center gap-2">
                  <Calendar className="h-4 w-4 text-slate-500" />
                  <span>
                    Criado em{' '}
                    {new Date(detail.report.createdAt).toLocaleString('pt-BR')}
                  </span>
                </div>

                <div className="text-slate-500">
                  Coordenadas: {detail.report.latitude.toFixed(5)},{' '}
                  {detail.report.longitude.toFixed(5)}
                </div>
              </div>

              {/* Foto anexada */}
              {detail.report.photoData && (
                <div>
                  <p className="mb-1.5 text-xs font-semibold uppercase tracking-wide text-slate-500">
                    Foto anexada
                  </p>

                  <img
                    src={detail.report.photoData}
                    alt={detail.report.title}
                    className="max-h-72 w-full rounded-xl border border-slate-200 object-cover"
                  />
                </div>
              )}

              {/* Histórico */}
              <div>
                <h4 className="mb-2 flex items-center gap-1.5 text-xs font-bold uppercase tracking-wide text-slate-500">
                  <MessageSquareText className="h-3.5 w-3.5" />
                  Histórico e Respostas Institucionais
                </h4>

                {detail.history.length === 0 ? (
                  <p className="rounded-xl border border-dashed border-slate-200 p-3 text-xs text-slate-500">
                    Relato aguardando análise inicial da equipe de triagem.
                  </p>
                ) : (
                  <div className="space-y-2.5">
                    {detail.history.map((item) => (
                      <div
                        key={item.id}
                        className="rounded-xl border border-slate-200 bg-slate-50/70 p-3 text-xs"
                      >
                        <div className="flex flex-wrap items-center justify-between gap-2">
                          <span className="font-semibold text-slate-800">
                            {item.previousStatusLabel} → {item.newStatusLabel}
                          </span>

                          <span className="text-slate-400">
                            {new Date(item.changedAt).toLocaleString('pt-BR')}
                          </span>
                        </div>

                        {item.institutionalResponse && (
                          <p className="mt-1.5 text-slate-700">
                            {item.institutionalResponse}
                          </p>
                        )}
                      </div>
                    ))}
                  </div>
                )}
              </div>

              {/* Formulário de atualização da situação */}
              {user?.role === 'TRIAGE' && (
                <form
                  onSubmit={handleUpdateStatus}
                  className="space-y-3 rounded-xl border border-purple-200 bg-purple-50/40 p-4"
                >
                  <h4 className="text-sm font-bold text-purple-900">
                    Atualizar situação (Equipe de triagem)
                  </h4>

                  <div className="grid gap-3 sm:grid-cols-2">
                    <div>
                      <label className="mb-1 block text-xs font-semibold text-slate-700">
                        Nova situação
                      </label>

                      <select
                        required
                        value={newStatus}
                        onChange={(e) =>
                          setNewStatus(e.target.value as ReportStatusCode)
                        }
                        className="w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm"
                      >
                        <option value="">
                          Selecione...
                        </option>

                        {metadata?.statuses.map((st) => (
                          <option key={st.value} value={st.value}>
                            {st.label}
                          </option>
                        ))}
                      </select>
                    </div>
                  </div>

                  <div>
                    <label className="mb-1 block text-xs font-semibold text-slate-700">
                      Resposta / justificativa institucional
                    </label>

                    <textarea
                      rows={2}
                      value={responseText}
                      onChange={(e) => setResponseText(e.target.value)}
                      placeholder="Ex.: Ordem de serviço encaminhada para manutenção..."
                      className="w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm"
                    />
                  </div>

                  <button
                    type="submit"
                    disabled={submittingStatus || !newStatus}
                    className="rounded-lg bg-purple-700 px-4 py-2 text-xs font-semibold text-white transition hover:bg-purple-800 disabled:opacity-50"
                  >
                    {submittingStatus
                      ? 'Salvando...'
                      : 'Confirmar alteração'}
                  </button>
                </form>
              )}
            </>
          )}
        </div>
      </div>
    </div>
  );
}
