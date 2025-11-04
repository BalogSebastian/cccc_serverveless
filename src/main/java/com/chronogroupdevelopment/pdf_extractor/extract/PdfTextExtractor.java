package com.chronogroupdevelopment.pdf_extractor.extract;

import java.io.IOException;
import java.io.InputStream;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

public final class PdfTextExtractor {
    private PdfTextExtractor(){}

    public static String extract(byte[] pdf) throws IOException {
        try (InputStream in = new java.io.ByteArrayInputStream(pdf);
             PDDocument doc = PDDocument.load(in)) {
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(doc);
            return normalize(text);
        }
    }

    private static String normalize(String s) {
        if (s == null) return "";
        // kemény sortörések/space-ek kisimítása
        String t = s.replace('\u00A0',' ')
                .replaceAll("[\\t\\r]+"," ")
                .replaceAll(" +"," ")
                .replaceAll("\\s*\\n\\s*", "\n")
                .trim();
        return java.text.Normalizer.normalize(t, java.text.Normalizer.Form.NFKC);
    }
}
