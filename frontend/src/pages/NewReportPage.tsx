import { useEffect, useState } from 'react';
import {
  AlertTriangle,
  BookOpen,
  Camera,
  CheckCircle2,
  LocateFixed,
  MapPin,
  Send,
  ShieldCheck,
} from 'lucide-react';
import { api } from '../services/api';
import { useAuth } from '../context/AuthContext';
import { FoliumMapFrame } from '../components/FoliumMapFrame';
import { CampusGuideModal } from '../components/CampusGuideModal';
import { CAMPUS_GUIDES } from '../data/campusGuides';
import { compressImageFile } from '../utils/imageCompressor';
import type { CampusCode, ReportCategoryCode, ReportItem } from '../types';

interface NewReportPageProps {
  onCreated: () => void;
  onCancel: () => void;
  onSelectExistingReport: (id: number) => void;
}

export function NewReportPage({
  onCreated,
  onCancel,
  onSelectExistingReport,
}: NewReportPageProps) {
  const { metadata } = useAuth();
  const [campus, setCampus] = useState<CampusCode>('CAMPINA_GRANDE');
  const [category, setCategory] = useState<ReportCategoryCode>('BANHEIROS_HIGIENE');
  const [title, setTitle] = useState('');
  const [description, setDescription] = useState('');
  const [locationDetail, setLocationDetail] = useState('');
  const [latitude, setLatitude] = useState<number | null>(null);
  const [longitude, setLongitude] = useState<number | null>(null);
  const [photoData, setPhotoData] = useState<string | null>(null);
  const [showFirstName, setShowFirstName] = useState(false);

  const [pickerHtml, setPickerHtml] = useState<string | null>(null);
  const [loadingPicker, setLoadingPicker] = useState(true);
  const [pickerError, setPickerError] = useState<string | null>(null);

  const [similarReports, setSimilarReports] = useState<ReportItem[]>([]);
  const [submitting, setSubmitting] = useState(false);
  const [compressingPhoto, setCompressingPhoto] = useState(false);
  const [locatingGps, setLocatingGps] = useState(false);
  const [gpsTarget, setGpsTarget] = useState<{ lat: number; lng: number; nonce: number } | null>(null);
  const [locationWarning, setLocationWarning] = useState<string | null>(null);
  const [guideOpen, setGuideOpen] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    setLoadingPicker(true);
    setPickerError(null);
    api
      .fetchPickerMapHtml({ campus })
      .then(setPickerHtml)
      .catch((err: Error) => setPickerError(err.message))
      .finally(() => setLoadingPicker(false));
  }, [campus]);

  useEffect(() => {
    if (latitude == null || longitude == null) {
      setSimilarReports([]);
      return;
    }
    api
      .findSimilarReports({ campus, category, lat: latitude, lng: longitude })
      .then(setSimilarReports)
      .catch(() => setSimilarReports([]));
  }, [campus, category, latitude, longitude]);

  const handleFileChange = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    setError(null);
    setCompressingPhoto(true);
    try {
      const compressed = await compressImageFile(file);
      setPhotoData(compressed);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Arquivo de imagem inválido.');
      setPhotoData(null);
    } finally {
      setCompressingPhoto(false);
    }
  };

  const handleUseCampusCenter = () => {
    const found = metadata?.campuses.find((c) => c.value === campus);
    if (found) {
      setLocationWarning(null);
      setLatitude(found.latitude);
      setLongitude(found.longitude);
      setGpsTarget({ lat: found.latitude, lng: found.longitude, nonce: Date.now() });
    }
  };

  const handleUseMyGps = () => {
    if (!navigator.geolocation) {
      setLocationWarning('Seu navegador não suporta geolocalização por GPS.');
      return;
    }
    setLocatingGps(true);
    setLocationWarning(null);
    navigator.geolocation.getCurrentPosition(
      (position) => {
        setLocatingGps(false);
        setGpsTarget({
          lat: position.coords.latitude,
          lng: position.coords.longitude,
          nonce: Date.now(),
        });
      },
      () => {
        setLocatingGps(false);
        setLocationWarning(
          'Não foi possível obter sua localização GPS. Verifique a permissão de localização do navegador ou marque o ponto clicando no mapa.'
        );
      },
      { enableHighAccuracy: true, timeout: 10000 }
    );
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);

    if (latitude == null || longitude == null) {
      setError('Marque o ponto exato do problema no mapa antes de enviar o relato (RF-03).');
      return;
    }

    setSubmitting(true);
    try {
      await api.createReport({
        title,
        description: description || undefined,
        campus,
        category,
        latitude,
        longitude,
        locationDetail: locationDetail || undefined,
        photoData,
        showFirstName,
      });
      onCreated();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erro ao registrar relato.');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="mx-auto max-w-4xl space-y-5">
      <div className="flex flex-wrap items-center justify-between gap-2">
        <div>
          <h1 className="text-xl font-bold text-slate-900 sm:text-2xl">Relatar problema</h1>
          <p className="text-xs text-slate-500 sm:text-sm">
            Apenas categoria, título e ponto no mapa são obrigatórios (RNF/USA-03).
          </p>
        </div>
        <button
          type="button"
          onClick={onCancel}
          className="rounded-xl border border-slate-200 bg-white px-4 py-2 text-xs font-semibold text-slate-700 hover:bg-slate-50"
        >
          Voltar ao mapa
        </button>
      </div>

      {error && (
        <div className="rounded-xl border border-red-200 bg-red-50 p-3.5 text-sm text-red-700">
          {error}
        </div>
      )}

      <form
        onSubmit={handleSubmit}
        className="space-y-6 rounded-2xl border border-slate-200 bg-white p-5 shadow-xs sm:p-6"
      >
        <div className="grid gap-4 sm:grid-cols-2">
          <div>
            <label className="mb-1 block text-xs font-semibold text-slate-700">
              Campus *
            </label>
            <select
              value={campus}
              onChange={(e) => {
                setCampus(e.target.value as CampusCode);
                setLatitude(null);
                setLongitude(null);
                setGpsTarget(null);
                setLocationWarning(null);
              }}
              className="w-full rounded-xl border border-slate-300 bg-white px-3.5 py-2.5 text-sm"
            >
              {metadata?.campuses.map((c) => (
                <option key={c.value} value={c.value}>
                  {c.label}
                </option>
              ))}
            </select>
          </div>

          <div>
            <label className="mb-1 block text-xs font-semibold text-slate-700">
              Categoria *
            </label>
            <select
              value={category}
              onChange={(e) => setCategory(e.target.value as ReportCategoryCode)}
              className="w-full rounded-xl border border-slate-300 bg-white px-3.5 py-2.5 text-sm"
            >
              {metadata?.categories.map((cat) => (
                <option key={cat.value} value={cat.value}>
                  {cat.label}
                </option>
              ))}
            </select>
          </div>
        </div>

        <div className="grid gap-4 sm:grid-cols-2">
          <div>
            <label className="mb-1 block text-xs font-semibold text-slate-700">
              Título do problema *
            </label>
            <input
              type="text"
              required
              minLength={4}
              maxLength={140}
              value={title}
              onChange={(e) => setTitle(e.target.value)}
              placeholder="Ex.: Banheiro sem sabonete no Bloco CN"
              className="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:border-ufcg-600 focus:outline-none"
            />
          </div>

          <div>
            <div className="mb-1 flex items-center justify-between">
              <label className="block text-xs font-semibold text-slate-700">
                Prédio ou área (opcional)
              </label>
              <button
                type="button"
                onClick={() => setGuideOpen(true)}
                className="inline-flex items-center gap-1 text-[11px] font-semibold text-ufcg-700 hover:underline"
              >
                <BookOpen className="h-3 w-3" />
                Ver guia de blocos
              </button>
            </div>
            <input
              type="text"
              list="campus-block-suggestions"
              maxLength={160}
              value={locationDetail}
              onChange={(e) => setLocationDetail(e.target.value)}
              placeholder="Ex.: Bloco CAA - 2º andar"
              className="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:border-ufcg-600 focus:outline-none"
            />
            <datalist id="campus-block-suggestions">
              {(CAMPUS_GUIDES[campus]?.blockSuggestions ?? []).map((suggestion) => (
                <option key={suggestion} value={suggestion} />
              ))}
            </datalist>
          </div>
        </div>

        <div>
          <label className="mb-1 block text-xs font-semibold text-slate-700">
            Descrição adicional (opcional)
          </label>
          <textarea
            rows={3}
            maxLength={2000}
            value={description}
            onChange={(e) => setDescription(e.target.value)}
            placeholder="Descreva detalhes que ajudem a equipe a localizar e resolver..."
            className="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:border-ufcg-600 focus:outline-none"
          />
        </div>

        {/* Mapa seletor Folium (RF-03) */}
        <div className="space-y-2">
          <div className="flex flex-wrap items-center justify-between gap-2">
            <label className="flex items-center gap-1.5 text-xs font-semibold text-slate-700">
              <MapPin className="h-4 w-4 text-ufcg-700" />
              Localização no mapa *
            </label>
            <div className="flex flex-wrap items-center gap-2">
              {latitude != null && longitude != null && (
                <span className="inline-flex items-center gap-1 rounded-full bg-emerald-50 px-2.5 py-1 text-xs font-semibold text-emerald-700">
                  <CheckCircle2 className="h-3.5 w-3.5" />
                  Ponto marcado ({latitude.toFixed(5)}, {longitude.toFixed(5)})
                </span>
              )}
              <button
                type="button"
                onClick={handleUseMyGps}
                disabled={locatingGps}
                className="inline-flex items-center gap-1 rounded-lg border border-ufcg-600/30 bg-ufcg-50 px-2.5 py-1 text-xs font-semibold text-ufcg-700 hover:bg-ufcg-100 disabled:opacity-60"
              >
                <LocateFixed className="h-3.5 w-3.5" />
                {locatingGps ? 'Localizando...' : 'Usar meu GPS'}
              </button>
              {latitude == null && (
                <button
                  type="button"
                  onClick={handleUseCampusCenter}
                  className="text-xs font-semibold text-ufcg-700 hover:underline"
                >
                  Usar centro do campus
                </button>
              )}
            </div>
          </div>

          {locationWarning && (
            <div className="rounded-xl border border-amber-200 bg-amber-50 p-3 text-xs font-medium text-amber-900">
              {locationWarning}
            </div>
          )}

          <FoliumMapFrame
            title="Seletor de ponto no mapa Folium"
            html={pickerHtml}
            loading={loadingPicker}
            error={pickerError}
            heightClass="h-[340px]"
            gpsTarget={gpsTarget}
            onPickLocation={(lat, lng) => {
              setLocationWarning(null);
              setLatitude(lat);
              setLongitude(lng);
            }}
            onPickOutOfBounds={(distanceMeters, maxDistanceMeters) => {
              setLocationWarning(
                `O ponto selecionado está a ${distanceMeters} m do perímetro do campus (limite máximo permitido: ${maxDistanceMeters} m).`
              );
            }}
          />
        </div>

        {similarReports.length > 0 && (
          <div className="rounded-xl border border-amber-200 bg-amber-50 p-3.5">
            <div className="flex items-center gap-2 text-xs font-bold text-amber-900">
              <AlertTriangle className="h-4 w-4" />
              <span>
                Encontramos {similarReports.length} relato(s) parecidos próximos deste ponto!
              </span>
            </div>
            <p className="mt-1 text-xs text-amber-800">
              Você pode apoiar com "Eu também" em vez de criar um chamado duplicado:
            </p>
            <div className="mt-2 flex flex-wrap gap-2">
              {similarReports.map((sim) => (
                <button
                  key={sim.id}
                  type="button"
                  onClick={() => onSelectExistingReport(sim.id)}
                  className="rounded-lg border border-amber-300 bg-white px-2.5 py-1 text-xs font-semibold text-amber-900 hover:bg-amber-100"
                >
                  {sim.title} ({sim.supportCount} apoios)
                </button>
              ))}
            </div>
          </div>
        )}

        {/* Anexo de foto com reducao (RF-04 / RNF/PER-07) */}
        <div className="space-y-2 rounded-xl border border-slate-200 bg-slate-50/70 p-4">
          <label className="flex items-center gap-2 text-xs font-semibold text-slate-700">
            <Camera className="h-4 w-4 text-ufcg-700" />
            Anexar foto (opcional — reduzida automaticamente antes do envio)
          </label>
          <p className="text-[11px] text-amber-800">
            <b>Aviso de privacidade (RF-04):</b> não fotografe pessoas, documentos ou rostos.
            Registre apenas o local ou equipamento afetado.
          </p>
          <input
            type="file"
            accept="image/jpeg,image/png,image/webp"
            onChange={handleFileChange}
            className="block w-full text-xs text-slate-600 file:mr-3 file:rounded-lg file:border-0 file:bg-ufcg-50 file:px-3 file:py-1.5 file:text-xs file:font-semibold file:text-ufcg-700 hover:file:bg-ufcg-100"
          />
          {compressingPhoto && (
            <p className="text-xs text-slate-500">Reduzindo imagem para envio rápido...</p>
          )}
          {photoData && (
            <div className="flex items-center gap-3 pt-1">
              <img
                src={photoData}
                alt="Prévia da foto comprimida"
                className="h-20 w-28 rounded-lg border border-slate-200 object-cover"
              />
              <button
                type="button"
                onClick={() => setPhotoData(null)}
                className="text-xs font-semibold text-red-600 hover:underline"
              >
                Remover foto
              </button>
            </div>
          )}
        </div>

        {/* Opcao de anonimato (RF-05, RNF/SEG-05) */}
        <label className="flex cursor-pointer items-start gap-3 rounded-xl border border-slate-200 p-3.5">
          <input
            type="checkbox"
            checked={showFirstName}
            onChange={(e) => setShowFirstName(e.target.checked)}
            className="mt-0.5 h-4 w-4 rounded border-slate-300 text-ufcg-700"
          />
          <div className="text-xs">
            <div className="flex items-center gap-1.5 font-semibold text-slate-800">
              <ShieldCheck className="h-4 w-4 text-ufcg-700" />
              Mostrar meu primeiro nome no relato
            </div>
            <p className="mt-0.5 text-slate-500">
              Por padrão, seu relato é publicado como <b>Anônimo</b>. E-mail e matrícula nunca
              são exibidos.
            </p>
          </div>
        </label>

        <div className="flex justify-end gap-3">
          <button
            type="button"
            onClick={onCancel}
            className="rounded-xl border border-slate-200 px-4 py-2.5 text-sm font-semibold text-slate-700 hover:bg-slate-50"
          >
            Cancelar
          </button>
          <button
            type="submit"
            disabled={submitting || compressingPhoto}
            className="inline-flex items-center gap-2 rounded-xl bg-ufcg-700 px-5 py-2.5 text-sm font-semibold text-white shadow-sm transition hover:bg-ufcg-800 disabled:opacity-50"
          >
            <Send className="h-4 w-4" />
            {submitting ? 'Enviando...' : 'Publicar relato'}
          </button>
        </div>
      </form>

      {guideOpen && (
        <CampusGuideModal campus={campus} onClose={() => setGuideOpen(false)} />
      )}
    </div>
  );
}
