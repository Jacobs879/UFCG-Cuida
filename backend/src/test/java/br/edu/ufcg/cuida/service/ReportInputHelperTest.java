package br.edu.ufcg.cuida.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.ufcg.cuida.exception.BusinessException;
import br.edu.ufcg.cuida.model.Campus;
import org.junit.jupiter.api.Test;

class ReportInputHelperTest {

    private final ReportInputHelper helper = new ReportInputHelper();

    @Test
    void shouldTrimStringsToNullWhenBlank() {
        assertNull(helper.trimToNull(null));
        assertNull(helper.trimToNull("   "));
        assertEquals("Bloco CN", helper.trimToNull("  Bloco CN  "));
    }

    @Test
    void shouldValidateSupportedImageDataUrlsAndRejectInvalidOnes() {
        assertNull(helper.validateAndNormalizePhoto(null));
        assertNull(helper.validateAndNormalizePhoto("   "));
        assertEquals("data:image/png;base64,AQID",
                helper.validateAndNormalizePhoto(" data:image/png;base64,AQID "));

        final String exactMaxPrefix = "data:image/jpeg;base64,";
        final String exactMax = exactMaxPrefix + "A".repeat(700_000 - exactMaxPrefix.length());
        assertEquals(exactMax, helper.validateAndNormalizePhoto(exactMax));

        final String overMax = exactMaxPrefix + "A".repeat(700_001 - exactMaxPrefix.length());
        assertThrows(BusinessException.class, () -> helper.validateAndNormalizePhoto(overMax));

        assertThrows(BusinessException.class,
                () -> helper.validateAndNormalizePhoto("data:image/gif;base64,AQID"));
    }

    @Test
    void shouldComputeDuplicateRadiusAccurately() {
        assertTrue(helper.isWithinDuplicateRadius(-7.2145, -35.9088, -7.2145, -35.9088));
        assertTrue(helper.isWithinDuplicateRadius(-7.2145, -35.9088, -7.2155, -35.9088));
        assertFalse(helper.isWithinDuplicateRadius(-7.2145, -35.9088, -7.2156, -35.9088));
    }

    @Test
    void shouldEnforce100MeterCampusPerimeterRule() {
        assertEquals(0.0, helper.distanceToCampusPerimeterMeters(
                Campus.CAMPINA_GRANDE, -7.2145, -35.9088), 0.01);
        assertEquals(0.0, helper.distanceToCampusPerimeterMeters(
                Campus.CAMPINA_GRANDE_CCBS, -7.21132, -35.91898), 0.01);
        assertEquals(0.0, helper.distanceToCampusPerimeterMeters(
                Campus.SOUSA_CENTRO, -6.762716, -38.228152), 0.01);

        // ~55 m ao sul da borda da Sede -> permitido
        helper.validateLocationWithinCampus(Campus.CAMPINA_GRANDE, -7.2176, -35.9088);

        // ~210 m ao sul da borda da Sede -> rejeitado
        final BusinessException ex = assertThrows(BusinessException.class,
                () -> helper.validateLocationWithinCampus(Campus.CAMPINA_GRANDE, -7.2190, -35.9088));
        assertTrue(ex.getMessage().contains("máximo 100 m"));

        // Ponto na Sede nao pode ser marcado como pertencendo ao CCBS (~1 km de distancia)
        assertThrows(BusinessException.class,
                () -> helper.validateLocationWithinCampus(Campus.CAMPINA_GRANDE_CCBS, -7.2145, -35.9088));
    }
}
