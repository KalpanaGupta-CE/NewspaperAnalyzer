package com.newspaperanalyzer.newspaperanalyzer;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class EducationPageFinder {

    public List<Integer> findEducationPages(File pdfFile)
            throws IOException {

        List<Integer> educationPages = new ArrayList<>();

        if (pdfFile == null || !pdfFile.isFile()) {
            throw new IllegalArgumentException(
                    "Please select a valid PDF file."
            );
        }

        EducationDetector detector = new EducationDetector();

        try (PDDocument document = Loader.loadPDF(pdfFile)) {

            PDFTextStripper stripper = new PDFTextStripper();

            int totalPages = document.getNumberOfPages();

            for (int page = 1; page <= totalPages; page++) {

                stripper.setStartPage(page);
                stripper.setEndPage(page);

                String pageText = stripper.getText(document);

                if (detector.isEducationRelated(pageText)) {
                    educationPages.add(page);
                }
            }
        }

        return educationPages;
    }
}