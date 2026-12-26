package com.newspaperanalyzer.newspaperanalyzer;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.rendering.ImageType;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class PDFPageRenderer {

    public BufferedImage renderPage(
            File pdfFile, int pageNumber) throws IOException {

        if (pdfFile == null || !pdfFile.isFile()) {
            throw new IllegalArgumentException(
                    "Please select a valid PDF file."
            );
        }

        try (PDDocument document = Loader.loadPDF(pdfFile)) {

            if (pageNumber < 1 ||
                    pageNumber > document.getNumberOfPages()) {

                throw new IllegalArgumentException(
                        "Invalid page number: " + pageNumber
                );
            }

            PDFRenderer renderer = new PDFRenderer(document);

            return renderer.renderImageWithDPI(
                    pageNumber - 1,
                    200,
                    ImageType.RGB
            );
        }
    }
}