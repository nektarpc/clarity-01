package com.budget.util;

import com.budget.dto.CategoryTotal;
import com.budget.dto.MonthlyReportResponse;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class ReportWriterTest {
    private final MonthlyReportResponse sample = new MonthlyReportResponse("2026-12", new BigDecimal("2500.00"),
            new BigDecimal("900.00"), new BigDecimal("1600.00"), new BigDecimal("64.00"),
            new BigDecimal("29.03"), "Housing", List.of(new CategoryTotal("Housing", new BigDecimal("500.00"))),
            new BigDecimal("2200.00"), new BigDecimal("1000.00"));

    @Test
    void csvEscapesAndIncludesCategoryBreakdown() {
        String csv = new String(CsvReportWriter.write(sample), java.nio.charset.StandardCharsets.UTF_8);
        assertTrue(csv.contains("Monthly financial report"));
        assertTrue(csv.contains("\"Housing\",500.00"));
        assertTrue(csv.contains("Savings percentage,64.00%"));
    }

    @Test
    void pdfWriterReturnsDocumentWithCrossReferenceAndTrailer() {
        String pdf = new String(PdfReportWriter.write(sample), java.nio.charset.StandardCharsets.ISO_8859_1);
        assertTrue(pdf.startsWith("%PDF-1.4"));
        assertTrue(pdf.contains("xref\n"));
        assertTrue(pdf.contains("Monthly Report"));
        assertTrue(pdf.endsWith("%%EOF"));
    }
}
