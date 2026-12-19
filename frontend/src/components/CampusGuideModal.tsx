import { createPortal } from 'react-dom';
import { ExternalLink, Map, X } from 'lucide-react';
import { CAMPUS_GUIDES } from '../data/campusGuides';
import type { CampusCode } from '../types';

interface CampusGuideModalProps {
  campus: CampusCode;
  onClose: () => void;
}

export function CampusGuideModal({ campus, onClose }: CampusGuideModalProps) {
  const guide = CAMPUS_GUIDES[campus] ?? CAMPUS_GUIDES.CAMPINA_GRANDE;

  return createPortal(
    <div
      className="fixed inset-0 z-50 m-0 flex items-center justify-center bg-slate-900/60 p-4 backdrop-blur-xs"
      onClick={onClose}
    >
      <div
        className="flex max-h-[92vh] w-full max-w-3xl flex-col overflow-hidden rounded-2xl border border-slate-200 bg-white shadow-xl"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="flex items-center justify-between border-b border-slate-100 px-5 py-4">
          <div className="flex items-center gap-2.5">
            <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-ufcg-50 text-ufcg-700">
              <Map className="h-5 w-5" />
            </div>
            <div>
              <h2 className="text-base font-bold text-slate-900">
                Mapa Oficial: {guide.title}
              </h2>
              <p className="text-xs text-slate-500">{guide.subtitle}</p>
            </div>
          </div>

          <button
            type="button"
            onClick={onClose}
            className="rounded-lg p-1.5 text-slate-500 hover:bg-slate-100 hover:text-slate-700"
            aria-label="Fechar guia do campus"
          >
            <X className="h-5 w-5" />
          </button>
        </div>

        <div className="flex flex-col items-center space-y-3 overflow-y-auto p-5">
          {guide.imageUrl ? (
            <>
              <div className="flex w-full justify-center overflow-hidden rounded-xl border border-slate-200 bg-slate-50 p-2">
                <img
                  src={guide.imageUrl}
                  alt={`Mapa oficial da Prefeitura Universitária - ${guide.title}`}
                  className="max-h-[70vh] w-full object-contain"
                />
              </div>
              <div className="flex w-full items-center justify-between text-xs text-slate-500">
                <span>Fonte: Prefeitura Universitária da UFCG</span>
                <a
                  href={guide.imageUrl}
                  target="_blank"
                  rel="noreferrer"
                  className="inline-flex items-center gap-1 font-semibold text-ufcg-700 hover:underline"
                >
                  Abrir em tamanho real <ExternalLink className="h-3.5 w-3.5" />
                </a>
              </div>
            </>
          ) : (
            <div className="flex h-64 w-full flex-col items-center justify-center rounded-xl border border-dashed border-slate-300 bg-slate-50 p-6 text-center">
              <Map className="mb-2 h-8 w-8 text-slate-400" />
              <p className="text-sm font-semibold text-slate-700">
                Planta ilustrada ainda não disponibilizada para este campus
              </p>
              <p className="mt-1 text-xs text-slate-500">
                Utilize o perímetro oficial delimitado no mapa interativo.
              </p>
            </div>
          )}
        </div>
      </div>
    </div>,
    document.body
  );
}
