package br.edu.ufcg.cuida.service;

import br.edu.ufcg.cuida.exception.BusinessException;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

/**
 * Utilitario de validacao de midia e calculo de proximidade geografica para relatos (RF-04, RNF/PER-07).
 */
@Component
public class ReportInputHelper {

    private static final Pattern IMAGE_DATA_URL_PATTERN =
            Pattern.compile("^data:image/(jpeg|jpg|png|webp);base64,[A-Za-z0-9+/=]+$");
    private static final int MAX_PHOTO_DATA_LENGTH = 700_000;
    private static final double EARTH_RADIUS_METERS = 6_371_000.0;
    private static final double DUPLICATE_RADIUS_METERS = 120.0;

    public String validateAndNormalizePhoto(final String photoData) {
        final String trimmed = trimToNull(photoData);
        if (trimmed == null) {
            return null;
        }
        if (!IMAGE_DATA_URL_PATTERN.matcher(trimmed).matches()) {
            throw new BusinessException("Formato de imagem inválido. Envie apenas JPEG, PNG ou WebP.");
        }
        if (trimmed.length() > MAX_PHOTO_DATA_LENGTH) {
            throw new BusinessException("A imagem deve ser reduzida para no máximo 500 KB antes do envio.");
        }
        return trimmed;
    }

    public String trimToNull(final String value) {
        if (value == null) {
            return null;
        }
        final String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    public boolean isWithinDuplicateRadius(final double lat1, final double lon1,
            final double lat2, final double lon2) {
        final double dLat = Math.toRadians(lat2 - lat1);
        final double dLon = Math.toRadians(lon2 - lon1);
        final double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        final double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return EARTH_RADIUS_METERS * c <= DUPLICATE_RADIUS_METERS;
    }
}
