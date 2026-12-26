package com.newspaperanalyzer.newspaperanalyzer;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import java.io.File;
import java.io.IOException;

public class PDFProcessor {

    public String extractText(File pdfFile) throws IOException {

        if (pdfFile == null || !pdfFile.isFile()) {
            throw new IllegalArgumentException("Please select a valid PDF file.");
        }

        try (PDDocument document = Loader.loadPDF(pdfFile)) {

            if (!document.getCurrentAccessPermission().canExtractContent()) {
                throw new IOException("Text extraction is not permitted for this PDF.");
            }

            PDFTextStripper stripper = new PDFTextStripper();

            return stripper.getText(document);
        }
    }

    public int getPageCount(File pdfFile) throws IOException {

        if (pdfFile == null || !pdfFile.isFile()) {
            throw new IllegalArgumentException("Please select a valid PDF file.");
        }

        try (PDDocument document = Loader.loadPDF(pdfFile)) {

            return document.getNumberOfPages();
        }
    }
}