import { useEffect } from 'react';
import { AlertTriangle, Loader2 } from 'lucide-react';

interface FoliumMapFrameProps {
  html: string | null;
  loading: boolean;
  error: string | null;
  heightClass?: string;
  onSelectReport?: (reportId: number) => void;
  onPickLocation?: (lat: number, lng: number) => void;
  title: string;
}

export function FoliumMapFrame({
  html,
  loading,
  error,
  heightClass = 'h-[460px]',
  onSelectReport,
  onPickLocation,
  title,
}: FoliumMapFrameProps) {
  useEffect(() => {
    const handleMessage = (event: MessageEvent) => {
      const data = event.data;
      if (!data || typeof data !== 'object') return;
      if (data.type === 'UFCG_CUIDA_SELECT_REPORT' && typeof data.reportId === 'number') {
        onSelectReport?.(data.reportId);
      } else if (
        data.type === 'UFCG_CUIDA_PICK_LOCATION' &&
        typeof data.lat === 'number' &&
        typeof data.lng === 'number'
      ) {
        onPickLocation?.(data.lat, data.lng);
      }
    };

    window.addEventListener('message', handleMessage);
    return () => window.removeEventListener('message', handleMessage);
  }, [onSelectReport, onPickLocation]);

  return (
    <div
      className={`relative w-full overflow-hidden rounded-2xl border border-slate-200 bg-slate-100 shadow-sm ${heightClass}`}
    >
      {loading && (
        <div className="absolute inset-0 z-10 flex flex-col items-center justify-center gap-2 bg-white/80 backdrop-blur-sm">
          <Loader2 className="h-6 w-6 animate-spin text-ufcg-700" />
          <span className="text-xs font-medium text-slate-600">
            Gerando mapa interativo (Python Folium)...
          </span>
        </div>
      )}

      {error ? (
        <div className="flex h-full flex-col items-center justify-center gap-2 p-6 text-center">
          <AlertTriangle className="h-8 w-8 text-amber-500" />
          <p className="text-sm font-semibold text-slate-800">
            Mapa interativo indisponível no momento
          </p>
          <p className="max-w-md text-xs text-slate-500">{error}</p>
        </div>
      ) : (
        html && (
          <iframe
            title={title}
            srcDoc={html}
            className="h-full w-full border-0"
            sandbox="allow-scripts allow-same-origin"
          />
        )
      )}
    </div>
  );
}
