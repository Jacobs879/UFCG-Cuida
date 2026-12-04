import {
  Accessibility,
  Armchair,
  Droplets,
  Lightbulb,
  MonitorCog,
  Sparkles,
} from 'lucide-react';
import type { ReportCategoryCode } from '../types';

export function CategoryIcon({
  category,
  className = 'h-4 w-4',
}: {
  category: ReportCategoryCode;
  className?: string;
}) {
  switch (category) {
    case 'BANHEIROS_HIGIENE':
      return <Sparkles className={className} />;
    case 'ILUMINACAO':
      return <Lightbulb className={className} />;
    case 'AGUA_INSTALACOES':
      return <Droplets className={className} />;
    case 'EQUIPAMENTOS':
      return <MonitorCog className={className} />;
    case 'ACESSIBILIDADE':
      return <Accessibility className={className} />;
    case 'ESTRUTURA_MOBILIARIO':
      return <Armchair className={className} />;
    default:
      return <MonitorCog className={className} />;
  }
}
