import { useEffect, useRef } from 'react';
import { AlertTriangle, Loader2 } from 'lucide-react';

interface FoliumMapFrameProps {
  html: string | null;
  loading: boolean;
  error: string | null;
  heightClass?: string;
  onSelectReport?: (reportId: number) => void;
  onPickLocation?: (lat: number, lng: number, distanceMeters?: number) => void;
  onPickOutOfBounds?: (distanceMeters: number, maxDistanceMeters: number) => void;
  gpsTarget?: { lat: number; lng: number; nonce: number } | null;
  title: string;
}

export function FoliumMapFrame({
  html,
  loading,
  error,
  heightClass = 'h-[460px]',
  onSelectReport,
  onPickLocation,
  onPickOutOfBounds,
  gpsTarget,
  title,
}: FoliumMapFrameProps) {
  const iframeRef = useRef<HTMLIFrameElement | null>(null);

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
        const dist = typeof data.distanceMeters === 'number' ? data.distanceMeters : undefined;
        onPickLocation?.(data.lat, data.lng, dist);
      } else if (
        data.type === 'UFCG_CUIDA_PICK_OUT_OF_BOUNDS' &&
        typeof data.distanceMeters === 'number'
      ) {
        const maxDist = typeof data.maxDistanceMeters === 'number' ? data.maxDistanceMeters : 100;
        onPickOutOfBounds?.(data.distanceMeters, maxDist);
      }
    };

    window.addEventListener('message', handleMessage);
    return () => window.removeEventListener('message', handleMessage);
  }, [onSelectReport, onPickLocation, onPickOutOfBounds]);

  useEffect(() => {
    if (!gpsTarget || !iframeRef.current?.contentWindow) return;
    iframeRef.current.contentWindow.postMessage(
      {
        type: 'UFCG_CUIDA_SET_GPS_LOCATION',
        lat: gpsTarget.lat,
        lng: gpsTarget.lng,
      },
      '*'
    );
  }, [gpsTarget]);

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
            ref={iframeRef}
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
