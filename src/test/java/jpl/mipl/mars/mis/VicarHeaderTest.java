package jpl.mipl.mars.mis;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;

import org.junit.jupiter.api.Test;

/** {@link SparseImage#parseVICARHeader(String)}: the system label items the sampler reads. */
class VicarHeaderTest {

    @Test
    void systemItems() {
        Map<String, String> h = SparseImage.parseVICARHeader(
            "LBLSIZE=1024 FORMAT='HALF' TYPE='IMAGE' ORG='BSQ' NL=1200 NS=1648 NB=1 NBB=0 NLB=0 "
            + "INTFMT='LOW' REALFMT='RIEEE' COMPRESS='NONE' PROPERTY='IDENTIFICATION' NL=99");
        assertEquals("HALF", h.get("FORMAT"));
        assertEquals("BSQ", h.get("ORG"));
        assertEquals("1200", h.get("NL"), "items after the first PROPERTY are not system items");
        assertEquals("1648", h.get("NS"));
        assertEquals("LOW", h.get("INTFMT"));
        assertEquals("RIEEE", h.get("REALFMT"));
        assertEquals("NONE", h.get("COMPRESS"));
    }

    @Test
    void quotedValuesWithDoubledQuotesAndSpaces() {
        Map<String, String> h = SparseImage.parseVICARHeader(
            "X='it''s' FORMAT=' BYTE ' Y='a''''b' ORG=BSQ NL=8");
        assertEquals("BYTE", h.get("FORMAT"), "quoted values are trimmed");
        assertEquals("BSQ", h.get("ORG"), "unquoted values are read too");
        assertEquals("8", h.get("NL"), "doubled quotes inside earlier values do not end them");
    }

    @Test
    void unclosedQuoteFallsBackToAWord() {
        Map<String, String> h = SparseImage.parseVICARHeader("FORMAT='BYTE NL=8");
        assertEquals("'BYTE", h.get("FORMAT"));
        assertEquals("8", h.get("NL"));
    }

    /** NASA-AMMOS/mis_rest_service#6: the previous pattern overflowed the stack at about 3,000 doubled quotes. */
    @Test
    void manyDoubledQuotesInOneValue() {
        Map<String, String> h = SparseImage.parseVICARHeader(
            "LBLSIZE=100 X='" + "ab''".repeat(100_000) + "' NL=8 NS=16");
        assertEquals("8", h.get("NL"));
        assertEquals("16", h.get("NS"));
    }
}
