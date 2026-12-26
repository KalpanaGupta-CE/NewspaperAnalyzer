package com.newspaperanalyzer.newspaperanalyzer;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.pdfbox.text.TextPosition;

import java.awt.geom.Rectangle2D;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ArticleLayoutAnalyzer {

    private final EducationDetector educationDetector =
            new EducationDetector();

    // Represents a text fragment and its position.
    public static class TextFragment {

        public final String text;
        public final Rectangle2D.Double bounds;
        public final double fontSize;

        public TextFragment(
                String text,
                Rectangle2D.Double bounds,
                double fontSize) {

            this.text = text;
            this.bounds = bounds;
            this.fontSize = fontSize;
        }
    }

    // Collect ALL text fragments, not just education text.
    public List<TextFragment> extractTextFragments(
            File pdfFile, int pageNumber) throws IOException {

        if (pdfFile == null || !pdfFile.isFile()) {
            throw new IllegalArgumentException(
                    "Please select a valid PDF file."
            );
        }

        List<TextFragment> fragments =
                new ArrayList<>();

        try (PDDocument document = Loader.loadPDF(pdfFile)) {

            if (pageNumber < 1 ||
                    pageNumber > document.getNumberOfPages()) {

                throw new IllegalArgumentException(
                        "Invalid page number: " + pageNumber
                );
            }

            PDFTextStripper stripper =
                    new PDFTextStripper() {

                        @Override
                        protected void writeString(
                                String text,
                                List<TextPosition> positions)
                                throws IOException {

                            if (text == null ||
                                    text.isBlank() ||
                                    positions == null ||
                                    positions.isEmpty()) {
                                return;
                            }

                            double minX = Double.MAX_VALUE;
                            double minY = Double.MAX_VALUE;

                            double maxX = -Double.MAX_VALUE;
                            double maxY = -Double.MAX_VALUE;

                            double totalFontSize = 0;
                            int validPositions = 0;

                            for (TextPosition position : positions) {

                                double x = position.getXDirAdj();

                                double height =
                                        position.getHeightDir();

                                double y =
                                        position.getYDirAdj() - height;

                                double width =
                                        position.getWidthDirAdj();

                                if (width <= 0 || height <= 0) {
                                    continue;
                                }

                                minX = Math.min(minX, x);
                                minY = Math.min(minY, y);

                                maxX = Math.max(
                                        maxX, x + width
                                );

                                maxY = Math.max(
                                        maxY, y + height
                                );

                                totalFontSize +=
                                        position.getFontSizeInPt();

                                validPositions++;
                            }

                            if (validPositions == 0 ||
                                    maxX <= minX ||
                                    maxY <= minY) {
                                return;
                            }

                            Rectangle2D.Double bounds =
                                    new Rectangle2D.Double(
                                            minX,
                                            minY,
                                            maxX - minX,
                                            maxY - minY
                                    );

                            double averageFontSize =
                                    totalFontSize / validPositions;

                            fragments.add(
                                    new TextFragment(
                                            text.trim(),
                                            bounds,
                                            averageFontSize
                                    )
                            );
                        }
                    };

            stripper.setSortByPosition(true);
            stripper.setStartPage(pageNumber);
            stripper.setEndPage(pageNumber);

            stripper.getText(document);
        }

        return fragments;
    }

    // Preserve the earlier education-text detection method.
    public List<Rectangle2D.Double> findEducationTextRegions(
            File pdfFile, int pageNumber) throws IOException {

        List<Rectangle2D.Double> educationRegions =
                new ArrayList<>();

        List<TextFragment> fragments =
                extractTextFragments(pdfFile, pageNumber);

        for (TextFragment fragment : fragments) {

            if (educationDetector.isEducationRelated(
                    fragment.text)) {

                educationRegions.add(fragment.bounds);
            }
        }

        return educationRegions;
    }

    // Group all text fragment rectangles into candidate blocks.
    public List<Rectangle2D.Double> findTextBlocks(
            File pdfFile, int pageNumber) throws IOException {

        List<TextFragment> fragments =
                extractTextFragments(pdfFile, pageNumber);

        List<Rectangle2D.Double> regions =
                new ArrayList<>();

        for (TextFragment fragment : fragments) {
            regions.add(fragment.bounds);
        }

        TextBlockGrouper grouper =
                new TextBlockGrouper();

        return grouper.groupTextBlocks(regions);
    }
}