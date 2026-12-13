export const ALLOWED_IMAGE_TYPES = ['image/jpeg', 'image/jpg', 'image/png', 'image/webp'];
const MAX_DIMENSION_PX = 800;
const JPEG_QUALITY = 0.75;
const FALLBACK_JPEG_QUALITY = 0.55;
const MAX_DATA_URL_LENGTH = 680_000;

export interface CompressedImageStats {
  dataUrl: string;
  originalSizeKb: number;
  compressedSizeKb: number;
}

function bytesToKb(bytes: number): number {
  return Math.max(1, Math.round(bytes / 1024));
}

function getBase64ByteLength(dataUrl: string): number {
  const commaIndex = dataUrl.indexOf(',');
  if (commaIndex === -1) return 0;

  const base64 = dataUrl.slice(commaIndex + 1);
  const padding = base64.endsWith('==') ? 2 : base64.endsWith('=') ? 1 : 0;
  return Math.max(0, Math.floor((base64.length * 3) / 4) - padding);
}

function loadImage(file: File): Promise<HTMLImageElement> {
  return new Promise((resolve, reject) => {
    const objectUrl = URL.createObjectURL(file);
    const img = new Image();

    img.onload = () => {
      URL.revokeObjectURL(objectUrl);
      resolve(img);
    };

    img.onerror = () => {
      URL.revokeObjectURL(objectUrl);
      reject(new Error('Arquivo inválido. Selecione uma imagem válida.'));
    };

    img.src = objectUrl;
  });
}

/**
 * Redimensiona e comprime uma imagem no navegador antes do envio,
 * retornando o dataUrl e os tamanhos original e comprimido em KB (RF-04, RNF/PER-07).
 */
export async function compressImageWithStats(file: File): Promise<CompressedImageStats> {
  if (!ALLOWED_IMAGE_TYPES.includes(file.type)) {
    throw new Error('Selecione um arquivo de imagem válido (JPEG, PNG ou WebP).');
  }

  const image = await loadImage(file);
  const scale = Math.min(1, MAX_DIMENSION_PX / Math.max(image.width, image.height));
  const targetWidth = Math.max(1, Math.round(image.width * scale));
  const targetHeight = Math.max(1, Math.round(image.height * scale));

  const canvas = document.createElement('canvas');
  canvas.width = targetWidth;
  canvas.height = targetHeight;

  const ctx = canvas.getContext('2d');
  if (!ctx) {
    throw new Error('Não foi possível processar a imagem neste navegador.');
  }

  ctx.drawImage(image, 0, 0, targetWidth, targetHeight);

  let dataUrl = canvas.toDataURL('image/jpeg', JPEG_QUALITY);
  if (dataUrl.length > MAX_DATA_URL_LENGTH) {
    dataUrl = canvas.toDataURL('image/jpeg', FALLBACK_JPEG_QUALITY);
  }

  return {
    dataUrl,
    originalSizeKb: bytesToKb(file.size),
    compressedSizeKb: bytesToKb(getBase64ByteLength(dataUrl)),
  };
}

/**
 * Mantém compatibilidade retornando apenas o dataUrl comprimido.
 */
export async function compressImageFile(file: File): Promise<string> {
  const { dataUrl } = await compressImageWithStats(file);
  return dataUrl;
}
