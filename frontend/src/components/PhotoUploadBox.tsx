import { useRef, useState } from 'react';
import { Camera, CheckCircle2, ImagePlus, ShieldAlert, Trash2 } from 'lucide-react';
import {
  ALLOWED_IMAGE_TYPES,
  compressImageWithStats,
  type CompressedImageStats,
} from '../utils/imageCompressor';

export interface PhotoUploadData extends CompressedImageStats {
  fileName: string;
}

export type PhotoUploadValue = PhotoUploadData;

interface PhotoUploadBoxProps {
  value: PhotoUploadValue | null;
  onChange: (value: PhotoUploadValue | null) => void;
  onProcessingChange?: (processing: boolean) => void;
}

function formatKb(sizeKb: number): string {
  return `${sizeKb.toLocaleString('pt-BR')} KB`;
}

export function PhotoUploadBox({
  value,
  onChange,
  onProcessingChange,
}: PhotoUploadBoxProps) {
  const inputRef = useRef<HTMLInputElement | null>(null);
  const [isDragging, setIsDragging] = useState(false);
  const [isCompressing, setIsCompressing] = useState(false);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  const handleFile = async (file: File | undefined) => {
    if (!file) return;

    if (!ALLOWED_IMAGE_TYPES.includes(file.type)) {
      setErrorMessage('Formato não suportado. Envie uma imagem JPEG, PNG ou WebP.');
      return;
    }

    setErrorMessage(null);
    setIsCompressing(true);
    onProcessingChange?.(true);

    try {
      const stats = await compressImageWithStats(file);
      onChange({
        ...stats,
        fileName: file.name,
      });
    } catch (err) {
      setErrorMessage(err instanceof Error ? err.message : 'Falha ao processar a imagem.');
      onChange(null);
    } finally {
      setIsCompressing(false);
      onProcessingChange?.(false);
    }
  };

  const handleDragOver = (e: React.DragEvent<HTMLDivElement>) => {
    e.preventDefault();
    e.stopPropagation();
    if (!isDragging) {
      setIsDragging(true);
    }
  };

  const handleDragLeave = (e: React.DragEvent<HTMLDivElement>) => {
    e.preventDefault();
    e.stopPropagation();
    setIsDragging(false);
  };

  const handleDrop = (e: React.DragEvent<HTMLDivElement>) => {
    e.preventDefault();
    e.stopPropagation();
    setIsDragging(false);
    const droppedFile = e.dataTransfer.files?.[0];
    void handleFile(droppedFile);
  };

  const handleRemove = () => {
    setErrorMessage(null);
    if (inputRef.current) {
      inputRef.current.value = '';
    }
    onChange(null);
  };

  const savedPercent =
    value && value.originalSizeKb > value.compressedSizeKb
      ? Math.round(((value.originalSizeKb - value.compressedSizeKb) / value.originalSizeKb) * 100)
      : 0;

  return (
    <div className="space-y-3 rounded-xl border border-slate-200 bg-slate-50/70 p-4">
      <div className="flex items-center justify-between gap-2">
        <span className="flex items-center gap-2 text-xs font-semibold text-slate-700">
          <Camera className="h-4 w-4 text-ufcg-700" />
          Anexar foto (opcional)
        </span>
        <span className="text-[11px] font-medium text-slate-500">JPEG, PNG ou WebP</span>
      </div>

      {/* Banner de alerta para não fotografar pessoas */}
      <div
        role="alert"
        className="flex items-start gap-2.5 rounded-xl border border-amber-300 bg-amber-50 px-3.5 py-2.5 text-amber-950"
      >
        <ShieldAlert className="mt-0.5 h-4 w-4 shrink-0 text-amber-700" />
        <div className="text-xs leading-relaxed">
          <p className="font-bold text-amber-900">Não fotografe pessoas</p>
          <p className="text-amber-800">
            Evite registrar rostos, pessoas ou documentos para proteger a privacidade. Fotografe
            apenas o local ou equipamento do problema.
          </p>
        </div>
      </div>

      <input
        ref={inputRef}
        type="file"
        accept="image/jpeg,image/png,image/webp"
        className="hidden"
        onChange={(e) => void handleFile(e.target.files?.[0])}
      />

      {!value ? (
        <div
          role="button"
          tabIndex={0}
          onClick={() => inputRef.current?.click()}
          onKeyDown={(e) => {
            if (e.key === 'Enter' || e.key === ' ') {
              e.preventDefault();
              inputRef.current?.click();
            }
          }}
          onDragOver={handleDragOver}
          onDragLeave={handleDragLeave}
          onDrop={handleDrop}
          className={`flex min-h-[144px] cursor-pointer flex-col items-center justify-center rounded-xl border-2 border-dashed px-4 py-5 text-center transition ${
            isDragging
              ? 'border-ufcg-600 bg-ufcg-50 ring-2 ring-ufcg-200'
              : 'border-slate-300 bg-white hover:border-ufcg-500 hover:bg-slate-50'
          }`}
        >
          <div className="mb-2 flex h-10 w-10 items-center justify-center rounded-full bg-ufcg-50 text-ufcg-700">
            <ImagePlus className="h-5 w-5" />
          </div>

          {isCompressing ? (
            <p className="text-xs font-semibold text-ufcg-700">
              Reduzindo imagem para envio rápido...
            </p>
          ) : (
            <>
              <p className="text-xs font-semibold text-slate-800 sm:text-sm">
                Arraste e solte uma foto aqui ou{' '}
                <span className="text-ufcg-700 underline">clique para selecionar</span>
              </p>
              <p className="mt-1 text-[11px] text-slate-500">
                Comparativo automático de compressão (RNF/PER-07)
              </p>
            </>
          )}
        </div>
      ) : (
        <div className="space-y-3 rounded-xl border border-slate-200 bg-white p-3.5 shadow-2xs">
          <div className="flex flex-wrap items-center justify-between gap-2">
            <span className="inline-flex items-center gap-1.5 rounded-full bg-emerald-50 px-3 py-1 text-xs font-semibold text-emerald-800 ring-1 ring-inset ring-emerald-200">
              <CheckCircle2 className="h-3.5 w-3.5 text-emerald-600" />
              Reduzida de {formatKb(value.originalSizeKb)} para {formatKb(value.compressedSizeKb)}
              {savedPercent > 0 ? ` (${savedPercent}% menor)` : ''}
            </span>

            <button
              type="button"
              onClick={handleRemove}
              className="inline-flex items-center gap-1.5 rounded-lg border border-red-200 bg-red-50 px-2.5 py-1 text-xs font-semibold text-red-700 transition hover:bg-red-100"
            >
              <Trash2 className="h-3.5 w-3.5" />
              Remover foto
            </button>
          </div>

          <div className="overflow-hidden rounded-lg border border-slate-200 bg-slate-900">
            <img
              src={value.dataUrl}
              alt={`Prévia de ${value.fileName}`}
              className="max-h-56 w-full object-contain"
            />
          </div>

          <p className="truncate text-[11px] text-slate-500" title={value.fileName}>
            Arquivo: <span className="font-medium text-slate-700">{value.fileName}</span>
          </p>
        </div>
      )}

      {errorMessage && (
        <p className="text-xs font-medium text-red-600">{errorMessage}</p>
      )}
    </div>
  );
}