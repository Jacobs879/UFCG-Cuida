import { useCallback, useEffect, useState } from 'react';
import {
  BookOpen,
  Crosshair,
  Filter,
  List,
  Map as MapIcon,
  MapPin,
  Plus,
  Search,
  ThumbsUp,
} from 'lucide-react';
import { api } from '../services/api';
import { useAuth } from '../context/AuthContext';
import type {
  CampusCode,
  ReportCategoryCode,
  ReportItem,
  ReportStatusCode,
  ReportSummary,
} from '../types';
import { FoliumMapFrame } from '../components/FoliumMapFrame';
import { CampusGuideModal } from '../components/CampusGuideModal';
import { StatusBadge } from '../components/StatusBadge';
import { CategoryIcon } from '../components/CategoryIcon';
import { SummaryCards } from '../components/SummaryCards';
import { CustomSelect } from '../components/CustomSelect';

interface MapDashboardPageProps {
  onOpenNewReport: () => void;
  onSelectReport: (id: number) => void;
  refreshSignal: number;
}

export function MapDashboardPage({
  onOpenNewReport,
  onSelectReport,
  refreshSignal,
}: MapDashboardPageProps) {
  const { metadata } = useAuth();
  const [campus, setCampus] = useState<CampusCode>('CAMPINA_GRANDE');
  const [category, setCategory] = useState<ReportCategoryCode | ''>('');
  const [status, setStatus] = useState<ReportStatusCode | ''>('');
  const [sortBy, setSortBy] = useState<'recent' | 'relevance'>('recent');
  const [searchQuery, setSearchQuery] = useState('');

  const [reports, setReports] = useState<ReportItem[]>([]);
  const [loadingReports, setLoadingReports] = useState(true);
  const [reportsError, setReportsError] = useState<string | null>(null);

  const [mapHtml, setMapHtml] = useState<string | null>(null);
  const [loadingMap, setLoadingMap] = useState(true);
  const [mapError, setMapError] = useState<string | null>(null);

  const [summary, setSummary] = useState<ReportSummary | null>(null);
  const [loadingSummary, setLoadingSummary] = useState(true);
  const [summaryError, setSummaryError] = useState<string | null>(null);

  const [mobileView, setMobileView] = useState<'map' | 'list'>('map');
  const [guideOpen, setGuideOpen] = useState(false);
  const [focus, setFocus] = useState<{ reportId: number; lat: number; lng: number } | null>(null);

  const loadReports = useCallback(async () => {
    setLoadingReports(true);
    setReportsError(null);

    const filterParams = { campus, category, status };

    await api
      .listReports({ ...filterParams, sortBy })
      .then((data) => {
        setReports(data);
        setFocus((prev) =>
          prev && data.some((item) => item.id === prev.reportId) ? prev : null
        );
      })
      .catch((err: Error) => setReportsError(err.message))
      .finally(() => setLoadingReports(false));
  }, [campus, category, status, sortBy]);

  useEffect(() => {
    void loadReports();
  }, [loadReports, refreshSignal]);

  // Separado da lista: focar um relato ou alterar ordenação não mistura fluxos.
  useEffect(() => {
    let cancelled = false;
    setLoadingMap(true);
    setMapError(null);

    api
      .fetchReportsMapHtml({
        campus,
        category,
        status,
        focusLat: focus?.lat,
        focusLng: focus?.lng,
      })
      .then((html) => {
        if (!cancelled) setMapHtml(html);
      })
      .catch((err: Error) => {
        if (cancelled) return;
        setMapHtml(null);
        setMapError(err.message);
      })
      .finally(() => {
        if (!cancelled) setLoadingMap(false);
      });

    // Ignora respostas antigas quando o usuário clica em vários relatos seguidos.
    return () => {
      cancelled = true;
    };
  }, [campus, category, status, focus, refreshSignal]);

  const handleFocusReport = (e: React.MouseEvent, report: ReportItem) => {
    e.stopPropagation();
    setFocus({ reportId: report.id, lat: report.latitude, lng: report.longitude });
    setMobileView('map');
  };

  const normalizedSearchQuery = searchQuery.trim().toLowerCase();
  const filteredReports = normalizedSearchQuery
    ? reports.filter((report) =>
        [report.title, report.locationDetail, report.description].some((value) =>
          value?.toLowerCase().includes(normalizedSearchQuery)
        )
      )
    : reports;
  const hasClearableFilters = Boolean(category || status || searchQuery.trim());

  useEffect(() => {
    let active = true;
    setLoadingSummary(true);
    setSummaryError(null);
    api
      .getReportsSummary(campus)
      .then((data) => {
        if (active) setSummary(data);
      })
      .catch((err: Error) => {
        if (active) {
          setSummary(null);
          setSummaryError(err.message);
        }
      })
      .finally(() => {
        if (active) setLoadingSummary(false);
      });
    return () => {
      active = false;
    };
  }, [campus, refreshSignal]);

  const handleToggleSupport = async (e: React.MouseEvent, reportId: number) => {
    e.stopPropagation();
    try {
      const updated = await api.toggleSupport(reportId);
      setReports((prev) =>
        prev.map((item) =>
          item.id === reportId
            ? {
                ...item,
                supportCount: updated.supportCount,
                supportedByCurrentUser: updated.supportedByCurrentUser,
              }
            : item
        )
      );
    } catch {
      // Silencioso no card rapido; modal exibe erro detalhado.
    }
  };

  return (
    <div className="space-y-5">
      <div className="flex flex-col justify-between gap-3 sm:flex-row sm:items-center">
        <div>
          <h1 className="text-xl font-bold text-slate-900 sm:text-2xl">
            Mapa de Ocorrências
          </h1>
          <p className="text-xs text-slate-500 sm:text-sm">
            Explore problemas relatados no campus ou clique em um marcador para apoiar e ver
            detalhes.
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-2">
          <button
            type="button"
            onClick={() => setGuideOpen(true)}
            className="inline-flex items-center justify-center gap-2 rounded-xl border border-slate-200 bg-white px-3.5 py-2.5 text-sm font-semibold text-slate-700 shadow-xs transition hover:bg-slate-50"
          >
            <BookOpen className="h-4 w-4 text-ufcg-700" />
            Guia do Campus
          </button>

          <button
            type="button"
            onClick={onOpenNewReport}
            className="inline-flex items-center justify-center gap-2 rounded-xl bg-ufcg-700 px-4 py-2.5 text-sm font-semibold text-white shadow-sm transition hover:bg-ufcg-800"
          >
            <Plus className="h-4 w-4" />
            Relatar problema
          </button>
        </div>
      </div>

      <SummaryCards summary={summary} loading={loadingSummary} error={summaryError} />

      {/* Barra de filtros */}
      <div className="grid gap-3 rounded-2xl border border-slate-200 bg-white p-4 shadow-xs sm:grid-cols-2 lg:grid-cols-4">
        <div>
          <label className="mb-1 flex items-center gap-1 text-xs font-semibold text-slate-600">
            <Filter className="h-3.5 w-3.5" /> Campus
          </label>
          <CustomSelect
            ariaLabel="Campus"
            value={campus}
            onChange={(value) => {
              setCampus(value);
              setFocus(null);
            }}
            options={metadata?.campuses ?? []}
          />
        </div>

        <div>
          <label className="mb-1 block text-xs font-semibold text-slate-600">Categoria</label>
          <CustomSelect
            ariaLabel="Categoria"
            value={category}
            onChange={(value) => {
              setCategory(value);
              setFocus(null);
            }}
            options={[
              { value: '', label: 'Todas as categorias' },
              ...(metadata?.categories ?? []),
            ]}
          />
        </div>

        <div>
          <label className="mb-1 block text-xs font-semibold text-slate-600">Situação</label>
          <CustomSelect
            ariaLabel="Situação"
            value={status}
            onChange={(value) => {
              setStatus(value);
              setFocus(null);
            }}
            options={[
              { value: '', label: 'Todas as situações' },
              ...(metadata?.statuses ?? []),
            ]}
          />
        </div>

        <div>
          <label className="mb-1 block text-xs font-semibold text-slate-600">Ordenar lista</label>
          <CustomSelect
            ariaLabel="Ordenar lista"
            value={sortBy}
            onChange={setSortBy}
            options={[
              { value: 'recent', label: 'Mais recentes' },
              { value: 'relevance', label: 'Mais apoiados ("Eu também")' },
            ]}
          />
        </div>
      </div>

      {/* Alternador mobile Mapa vs Lista */}
      <div className="flex rounded-xl border border-slate-200 bg-white p-1 lg:hidden">
        <button
          type="button"
          onClick={() => setMobileView('map')}
          className={`flex flex-1 items-center justify-center gap-1.5 rounded-lg py-2 text-xs font-semibold ${
            mobileView === 'map' ? 'bg-ufcg-700 text-white' : 'text-slate-600'
          }`}
        >
          <MapIcon className="h-4 w-4" /> Mapa Interativo
        </button>
        <button
          type="button"
          onClick={() => setMobileView('list')}
          className={`flex flex-1 items-center justify-center gap-1.5 rounded-lg py-2 text-xs font-semibold ${
            mobileView === 'list' ? 'bg-ufcg-700 text-white' : 'text-slate-600'
          }`}
        >
          <List className="h-4 w-4" /> Lista ({filteredReports.length})
        </button>
      </div>

      <div className="grid gap-5 lg:grid-cols-12">
        <div
          className={`lg:col-span-7 ${mobileView === 'map' ? 'block' : 'hidden lg:block'}`}
        >
          <FoliumMapFrame
            title="Mapa interativo de ocorrências UFCG Cuida"
            html={mapHtml}
            loading={loadingMap}
            error={mapError}
            heightClass="h-[520px]"
            onSelectReport={onSelectReport}
          />
          {focus && (
            <button
              type="button"
              onClick={() => setFocus(null)}
              className="mt-2 w-full rounded-xl border border-slate-300 bg-white px-3 py-2 text-xs font-semibold text-slate-700 transition hover:bg-slate-50"
            >
              Resetar visão do campus
            </button>
          )}
        </div>

        <div
          className={`space-y-3 lg:col-span-5 ${
            mobileView === 'list' ? 'block' : 'hidden lg:block'
          }`}
        >
          <div className="flex items-center justify-between">
            <h2 className="text-sm font-bold text-slate-800">
              Relatos recentes ({filteredReports.length})
            </h2>
            {filteredReports.length === 0 && !loadingReports && (
              <span className="text-xs text-slate-500">Nenhuma ocorrência no filtro</span>
            )}
          </div>

          <div className="flex flex-col gap-2 sm:flex-row">
            <label className="relative block flex-1">
              <Search className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-400" />
              <input
                type="search"
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                placeholder="Buscar por título, bloco ou descrição"
                aria-label="Buscar relatos"
                className="w-full rounded-xl border border-slate-300 bg-white py-2 pl-9 pr-3 text-sm focus:border-ufcg-600 focus:outline-none focus:ring-2 focus:ring-ufcg-100"
              />
            </label>
            {hasClearableFilters && (
              <button
                type="button"
                onClick={() => {
                  setCategory('');
                  setStatus('');
                  setSearchQuery('');
                  setFocus(null);
                }}
                className="rounded-xl px-3 py-2 text-xs font-semibold text-slate-500 transition hover:bg-slate-100 hover:text-slate-700"
              >
                Limpar filtros
              </button>
            )}
          </div>

          {reportsError && (
            <div className="rounded-xl border border-red-200 bg-red-50 p-3 text-xs text-red-700">
              {reportsError}
            </div>
          )}

          <div className="max-h-[436px] space-y-3 overflow-y-auto pr-1">
            {loadingReports ? (
              <div className="rounded-2xl border border-slate-200 bg-white p-8 text-center text-xs text-slate-500">
                Carregando ocorrências...
              </div>
            ) : filteredReports.length === 0 ? (
              <div className="rounded-2xl border border-dashed border-slate-300 bg-white p-8 text-center">
                <p className="text-sm font-semibold text-slate-700">
                  {reports.length === 0
                    ? 'Não há ocorrências para os filtros selecionados.'
                    : 'Nenhum relato corresponde à busca.'}
                </p>
                <p className="mt-1 text-xs text-slate-500">
                  Ajuste os filtros acima ou registre um novo problema no campus.
                </p>
              </div>
            ) : (
              filteredReports.map((report) => (
                <div
                  key={report.id}
                  onClick={() => onSelectReport(report.id)}
                  className="cursor-pointer rounded-2xl border border-slate-200 bg-white p-4 shadow-xs transition hover:border-ufcg-600/50 hover:shadow-sm"
                >
                  <div className="flex items-start justify-between gap-2">
                    <StatusBadge status={report.status} label={report.statusLabel} />
                    <button
                      type="button"
                      onClick={(e) => handleToggleSupport(e, report.id)}
                      className={`inline-flex items-center gap-1 rounded-lg border px-2.5 py-1 text-xs font-semibold transition ${
                        report.supportedByCurrentUser
                          ? 'border-ufcg-600 bg-ufcg-50 text-ufcg-700'
                          : 'border-slate-200 text-slate-600 hover:bg-slate-50'
                      }`}
                    >
                      <ThumbsUp className="h-3.5 w-3.5" />
                      <span>{report.supportCount}</span>
                    </button>
                  </div>

                  <h3 className="mt-2.5 text-sm font-bold text-slate-900">{report.title}</h3>

                  <div className="mt-2 flex flex-wrap items-center gap-x-3 gap-y-1 text-xs text-slate-500">
                    <span className="inline-flex items-center gap-1 font-medium text-slate-700">
                      <CategoryIcon category={report.category} className="h-3.5 w-3.5" />
                      {report.categoryLabel}
                    </span>
                    <span className="inline-flex items-center gap-1">
                      <MapPin className="h-3.5 w-3.5 text-slate-400" />
                      {report.locationDetail || report.campusLabel}
                    </span>
                  </div>

                  <button
                    type="button"
                    onClick={(e) => handleFocusReport(e, report)}
                    className="mt-2.5 inline-flex items-center gap-1 rounded-lg border border-slate-200 px-2.5 py-1 text-xs font-semibold text-ufcg-700 transition hover:bg-slate-50"
                  >
                    <Crosshair className="h-3.5 w-3.5" />
                    Ver no mapa
                  </button>

                  <div className="mt-2.5 flex items-center justify-between border-t border-slate-100 pt-2 text-[11px] text-slate-400">
                    <span>Por: {report.authorDisplayName}</span>
                    <span>{new Date(report.createdAt).toLocaleDateString('pt-BR')}</span>
                  </div>
                </div>
              ))
            )}
          </div>
        </div>
      </div>
      {guideOpen && (
        <CampusGuideModal
          campus={campus}
          onClose={() => setGuideOpen(false)}
        />
      )}
    </div>
  );
}