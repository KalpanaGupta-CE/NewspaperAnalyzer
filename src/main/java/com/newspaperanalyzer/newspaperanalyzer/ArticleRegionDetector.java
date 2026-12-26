package com.newspaperanalyzer.newspaperanalyzer;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.text.PDFTextStripperByArea;

import java.awt.geom.Rectangle2D;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ArticleRegionDetector {

    public List<Rectangle2D.Double> detectEducationRegions(
            File pdfFile, int pageNumber) throws IOException {

        List<Rectangle2D.Double> matchingRegions =
                new ArrayList<>();

        if (pdfFile == null || !pdfFile.isFile()) {
            throw new IllegalArgumentException(
                    "Please select a valid PDF file."
            );
        }

        EducationDetector detector = new EducationDetector();

        try (PDDocument document = Loader.loadPDF(pdfFile)) {

            if (pageNumber < 1 ||
                    pageNumber > document.getNumberOfPages()) {

                throw new IllegalArgumentException(
                        "Invalid page number: " + pageNumber
                );
            }

            PDPage page = document.getPage(pageNumber - 1);

            double pageWidth = page.getCropBox().getWidth();
            double pageHeight = page.getCropBox().getHeight();

            // Initial assumption: split the page into three columns.
            int columnCount = 3;
            double columnWidth = pageWidth / columnCount;

            for (int column = 0; column < columnCount; column++) {

                double x = column * columnWidth;

                Rectangle2D.Double region =
                        new Rectangle2D.Double(
                                x,
                                0,
                                columnWidth,
                                pageHeight
                        );

                PDFTextStripperByArea stripper =
                        new PDFTextStripperByArea();

                stripper.setSortByPosition(true);
                stripper.addRegion("column", region);
                stripper.extractRegions(page);

                String text =
                        stripper.getTextForRegion("column");

                if (detector.isEducationRelated(text)) {
                    matchingRegions.add(region);
                }
            }
        }

        return matchingRegions;
    }
}