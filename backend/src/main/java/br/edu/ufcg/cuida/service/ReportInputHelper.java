package br.edu.ufcg.cuida.service;

import br.edu.ufcg.cuida.exception.BusinessException;
import br.edu.ufcg.cuida.model.Campus;
import br.edu.ufcg.cuida.model.GeoPoint;
import java.util.List;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

/**
 * Utilitario de validacao de midia e calculo de proximidade geografica para relatos (RF-04, RNF/PER-07).
 */
@Component
public class ReportInputHelper {

    public static final double MAX_CAMPUS_PERIMETER_DISTANCE_METERS = 100.0;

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
        return haversineMeters(lat1, lon1, lat2, lon2) <= DUPLICATE_RADIUS_METERS;
    }

    public void validateLocationWithinCampus(final Campus campus, final double latitude, final double longitude) {
        final double distanceMeters = distanceToCampusPerimeterMeters(campus, latitude, longitude);
        if (distanceMeters > MAX_CAMPUS_PERIMETER_DISTANCE_METERS) {
            throw new BusinessException(
                    "O ponto marcado está a " + Math.round(distanceMeters)
                            + " m do perímetro do campus " + campus.getLabel()
                            + ". Relatos devem estar a no máximo 100 m do campus.");
        }
    }

    public double distanceToCampusPerimeterMeters(final Campus campus, final double latitude, final double longitude) {
        final List<GeoPoint> boundary = campus.getBoundary();
        if (boundary.size() < 3) {
            return haversineMeters(latitude, longitude, campus.getLatitude(), campus.getLongitude());
        }
        if (isPointInPolygon(latitude, longitude, boundary)) {
            return 0.0;
        }
        double minDistance = Double.MAX_VALUE;
        for (int i = 0; i < boundary.size() - 1; i++) {
            final double dist = distancePointToSegmentMeters(
                    latitude, longitude, boundary.get(i), boundary.get(i + 1));
            if (dist < minDistance) {
                minDistance = dist;
            }
        }
        return minDistance;
    }

    public double haversineMeters(final double lat1, final double lon1,
            final double lat2, final double lon2) {
        final double dLat = Math.toRadians(lat2 - lat1);
        final double dLon = Math.toRadians(lon2 - lon1);
        final double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        final double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return EARTH_RADIUS_METERS * c;
    }

    private boolean isPointInPolygon(final double lat, final double lng, final List<GeoPoint> polygon) {
        boolean inside = false;
        int prevIndex = polygon.size() - 1;
        for (int i = 0; i < polygon.size(); i++) {
            final GeoPoint curr = polygon.get(i);
            final GeoPoint prev = polygon.get(prevIndex);
            final boolean crossesLat = (curr.latitude() > lat) != (prev.latitude() > lat);
            if (crossesLat) {
                final double intersectLng = (prev.longitude() - curr.longitude()) * (lat - curr.latitude())
                        / (prev.latitude() - curr.latitude()) + curr.longitude();
                if (lng < intersectLng) {
                    inside = !inside;
                }
            }
            prevIndex = i;
        }
        return inside;
    }

    private double distancePointToSegmentMeters(final double lat, final double lng,
            final GeoPoint start, final GeoPoint end) {
        final double cosLat = Math.cos(Math.toRadians(lat));
        final double dx = (end.longitude() - start.longitude()) * cosLat;
        final double dy = end.latitude() - start.latitude();
        final double lenSq = dx * dx + dy * dy;
        if (lenSq == 0.0) {
            return haversineMeters(lat, lng, start.latitude(), start.longitude());
        }
        final double px = (lng - start.longitude()) * cosLat;
        final double py = lat - start.latitude();
        final double ratio = Math.max(0.0, Math.min(1.0, (px * dx + py * dy) / lenSq));
        final double projLat = start.latitude() + ratio * (end.latitude() - start.latitude());
        final double projLng = start.longitude() + ratio * (end.longitude() - start.longitude());
        return haversineMeters(lat, lng, projLat, projLng);
    }
}
