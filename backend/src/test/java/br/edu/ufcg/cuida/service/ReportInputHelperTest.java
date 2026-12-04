package br.edu.ufcg.cuida.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.ufcg.cuida.exception.BusinessException;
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
}
