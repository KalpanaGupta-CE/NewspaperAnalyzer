package com.newspaperanalyzer.newspaperanalyzer;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import java.io.File;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

public class EducationContentExtractor {

    public Map<Integer, String> extractEducationContent(File pdfFile)
            throws IOException {

        Map<Integer, String> educationContent =
                new LinkedHashMap<>();

        if (pdfFile == null || !pdfFile.isFile()) {
            throw new IllegalArgumentException(
                    "Please select a valid PDF file."
            );
        }

        EducationDetector detector = new EducationDetector();

        try (PDDocument document = Loader.loadPDF(pdfFile)) {

            PDFTextStripper stripper = new PDFTextStripper();

            for (int page = 1;
                 page <= document.getNumberOfPages();
                 page++) {

                stripper.setStartPage(page);
                stripper.setEndPage(page);

                String pageText = stripper.getText(document);

                if (detector.isEducationRelated(pageText)) {

                    educationContent.put(
                            page,
                            pageText
                    );
                }
            }
        }

        return educationContent;
    }
}