import { useEffect, useId, useRef, useState } from 'react';
import type { KeyboardEvent } from 'react';
import { Check, ChevronDown } from 'lucide-react';

export interface CustomSelectOption<T extends string = string> {
  value: T;
  label: string;
  colorHex?: string;
}

interface CustomSelectProps<T extends string> {
  value: T;
  onChange: (value: T) => void;
  options: CustomSelectOption<T>[];
  placeholder?: string;
  ariaLabel?: string;
  /** Classes extras do contêiner (largura, margem). */
  className?: string;
  /** Classes de espaçamento do botão, para casar com os inputs ao lado. */
  buttonClassName?: string;
}

/** Altura máxima do menu (max-h-64) mais o espaçamento até o botão. */
const MENU_MAX_HEIGHT_PX = 256 + 8;

/**
 * Decide se o menu deve abrir para cima: quando não cabe abaixo do botão, seja
 * pela borda da janela ou por um contêiner com rolagem que o cortaria (modal),
 * e há mais espaço acima.
 */
function shouldDropUp(button: HTMLElement | null): boolean {
  if (!button) return false;
  const rect = button.getBoundingClientRect();
  let top = 0;
  let bottom = window.innerHeight;

  for (let el = button.parentElement; el; el = el.parentElement) {
    const { overflowY } = getComputedStyle(el);
    if (overflowY === 'auto' || overflowY === 'scroll' || overflowY === 'hidden') {
      const box = el.getBoundingClientRect();
      top = Math.max(top, box.top);
      bottom = Math.min(bottom, box.bottom);
      break;
    }
  }

  const spaceBelow = bottom - rect.bottom;
  const spaceAbove = rect.top - top;
  return spaceBelow < MENU_MAX_HEIGHT_PX && spaceAbove > spaceBelow;
}

export function CustomSelect<T extends string>({
  value,
  onChange,
  options,
  placeholder = 'Selecione...',
  ariaLabel,
  className = '',
  buttonClassName = 'px-3 py-2',
}: CustomSelectProps<T>) {
  const [open, setOpen] = useState(false);
  const [activeIndex, setActiveIndex] = useState(-1);
  const [dropUp, setDropUp] = useState(false);
  const containerRef = useRef<HTMLDivElement>(null);
  const buttonRef = useRef<HTMLButtonElement>(null);
  const listRef = useRef<HTMLUListElement>(null);
  const listId = useId();

  const selectedIndex = options.findIndex((o) => o.value === value);
  const selected = selectedIndex >= 0 ? options[selectedIndex] : undefined;

  // Fecha ao clicar/tocar fora, ao apertar Escape ou quando o foco vai para o
  // <iframe> do mapa (cliques dentro do iframe não chegam ao documento).
  useEffect(() => {
    if (!open) return;

    const handlePointerOutside = (event: MouseEvent | TouchEvent) => {
      if (!containerRef.current?.contains(event.target as Node)) setOpen(false);
    };
    const handleEscape = (event: globalThis.KeyboardEvent) => {
      if (event.key === 'Escape') {
        setOpen(false);
        buttonRef.current?.focus();
      }
    };
    const handleWindowBlur = () => setOpen(false);

    document.addEventListener('mousedown', handlePointerOutside);
    document.addEventListener('touchstart', handlePointerOutside);
    document.addEventListener('keydown', handleEscape);
    window.addEventListener('blur', handleWindowBlur);
    return () => {
      document.removeEventListener('mousedown', handlePointerOutside);
      document.removeEventListener('touchstart', handlePointerOutside);
      document.removeEventListener('keydown', handleEscape);
      window.removeEventListener('blur', handleWindowBlur);
    };
  }, [open]);

  // Mantém o item ativo visível quando navegado pelo teclado.
  useEffect(() => {
    if (!open || activeIndex < 0) return;
    const item = listRef.current?.children[activeIndex] as HTMLElement | undefined;
    item?.scrollIntoView({ block: 'nearest' });
  }, [open, activeIndex]);

  const openMenu = () => {
    setActiveIndex(selectedIndex >= 0 ? selectedIndex : 0);
    setDropUp(shouldDropUp(buttonRef.current));
    setOpen(true);
  };

  const choose = (option: CustomSelectOption<T>) => {
    onChange(option.value);
    setOpen(false);
    buttonRef.current?.focus();
  };

  const handleButtonKeyDown = (event: KeyboardEvent<HTMLButtonElement>) => {
    if (options.length === 0) return;

    if (!open) {
      if (['ArrowDown', 'ArrowUp', 'Enter', ' '].includes(event.key)) {
        event.preventDefault();
        openMenu();
      }
      return;
    }

    switch (event.key) {
      case 'ArrowDown':
        event.preventDefault();
        setActiveIndex((i) => Math.min(i + 1, options.length - 1));
        break;
      case 'ArrowUp':
        event.preventDefault();
        setActiveIndex((i) => Math.max(i - 1, 0));
        break;
      case 'Home':
        event.preventDefault();
        setActiveIndex(0);
        break;
      case 'End':
        event.preventDefault();
        setActiveIndex(options.length - 1);
        break;
      case 'Enter':
      case ' ':
        event.preventDefault();
        if (activeIndex >= 0) choose(options[activeIndex]);
        break;
      case 'Tab':
        setOpen(false);
        break;
    }
  };

  return (
    <div ref={containerRef} className={`relative ${open ? 'z-20' : ''} ${className}`}>
      <button
        ref={buttonRef}
        type="button"
        aria-label={ariaLabel}
        aria-haspopup="listbox"
        aria-expanded={open}
        aria-controls={listId}
        aria-activedescendant={open && activeIndex >= 0 ? `${listId}-${activeIndex}` : undefined}
        onClick={() => (open ? setOpen(false) : openMenu())}
        onKeyDown={handleButtonKeyDown}
        className={`flex w-full items-center justify-between gap-2 rounded-xl border bg-white text-left text-sm transition-colors focus:outline-none focus:ring-2 focus:ring-ufcg-100 ${
          open ? 'border-ufcg-600' : 'border-slate-300 hover:border-slate-400'
        } ${buttonClassName}`}
      >
        <span className="flex min-w-0 items-center gap-2">
          {selected?.colorHex && (
            <span
              className="h-2.5 w-2.5 shrink-0 rounded-full"
              style={{ backgroundColor: selected.colorHex }}
            />
          )}
          <span className={`truncate ${selected ? 'text-slate-800' : 'text-slate-400'}`}>
            {selected?.label ?? placeholder}
          </span>
        </span>
        <ChevronDown
          className={`h-4 w-4 shrink-0 text-slate-500 transition-transform duration-200 ${
            open ? 'rotate-180' : ''
          }`}
        />
      </button>

      {open && (
        <ul
          ref={listRef}
          id={listId}
          role="listbox"
          aria-label={ariaLabel}
          className={`absolute left-0 right-0 ${dropUp ? 'bottom-full mb-1.5' : 'mt-1.5'} max-h-64 min-w-full overflow-y-auto rounded-xl border border-slate-200 bg-white p-1 shadow-lg`}
        >
          {options.map((option, index) => {
            const isSelected = option.value === value;
            const isActive = index === activeIndex;
            return (
              <li
                key={option.value}
                id={`${listId}-${index}`}
                role="option"
                aria-selected={isSelected}
                onMouseEnter={() => setActiveIndex(index)}
                onMouseDown={(e) => e.preventDefault()}
                onClick={() => choose(option)}
                className={`flex cursor-pointer items-center gap-2 rounded-lg px-3 py-2 text-sm ${
                  isSelected
                    ? 'bg-ufcg-50 font-semibold text-ufcg-700'
                    : isActive
                      ? 'bg-slate-50 text-slate-800'
                      : 'text-slate-700'
                }`}
              >
                {option.colorHex && (
                  <span
                    className="h-2.5 w-2.5 shrink-0 rounded-full"
                    style={{ backgroundColor: option.colorHex }}
                  />
                )}
                <span className="flex-1 truncate">{option.label}</span>
                {isSelected && <Check className="h-4 w-4 shrink-0 text-ufcg-700" />}
              </li>
            );
          })}
        </ul>
      )}
    </div>
  );
}
