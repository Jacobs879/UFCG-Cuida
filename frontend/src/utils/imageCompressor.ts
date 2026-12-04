const ALLOWED_IMAGE_TYPES = ['image/jpeg', 'image/jpg', 'image/png', 'image/webp'];
const MAX_DIMENSION_PX = 800;
const JPEG_QUALITY = 0.75;

/**
 * Redimensiona e comprime uma imagem no navegador antes do envio (RF-04, RNF/PER-07).
 */
export async function compressImageFile(file: File): Promise<string> {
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
  const compressed = canvas.toDataURL('image/jpeg', JPEG_QUALITY);
  if (compressed.length > 680_000) {
    return canvas.toDataURL('image/jpeg', 0.55);
  }
  return compressed;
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
