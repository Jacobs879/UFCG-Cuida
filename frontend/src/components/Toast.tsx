
import { useEffect } from 'react';
import { CheckCircle2, X } from 'lucide-react';

interface ToastProps {
  message: string;
  onClose: () => void;
}

export function Toast({ message, onClose }: ToastProps) {
  useEffect(() => {
    const timer = window.setTimeout(() => {
      onClose();
    }, 3500);

    return () => window.clearTimeout(timer);
  }, [onClose]);

  return (
    <div
      role="status"
      className="fixed bottom-5 right-5 z-[100] flex
        items-center gap-3 rounded-xl border border-green-200
        bg-white px-4 py-3 shadow-lg animate-in fade-in
        slide-in-from-bottom-2"
    >
      <CheckCircle2 className="h-5 w-5 text-green-600" />

      <span className="text-sm font-semibold text-slate-800">
        {message}
      </span>

      <button
        type="button"
        onClick={onClose}
        aria-label="Fechar notificação"
        className="ml-2 rounded-lg p-1 text-slate-400
          hover:bg-slate-100 hover:text-slate-700"
      >
        <X className="h-4 w-4" />
      </button>
    </div>
  );
}
