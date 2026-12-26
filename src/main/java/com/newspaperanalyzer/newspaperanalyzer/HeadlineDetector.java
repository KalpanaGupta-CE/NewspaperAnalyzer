package com.newspaperanalyzer.newspaperanalyzer;

import java.awt.geom.Rectangle2D;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class HeadlineDetector {

    // Represents a possible newspaper headline.
    public static class Headline {

        public final String text;
        public final Rectangle2D.Double bounds;
        public final double fontSize;

        public Headline(
                String text,
                Rectangle2D.Double bounds,
                double fontSize) {

            this.text = text;
            this.bounds = bounds;
            this.fontSize = fontSize;
        }
    }

    public List<Headline> detectHeadlines(
            File pdfFile,
            int pageNumber) throws IOException {

        ArticleLayoutAnalyzer analyzer =
                new ArticleLayoutAnalyzer();

        List<ArticleLayoutAnalyzer.TextFragment> fragments =
                analyzer.extractTextFragments(
                        pdfFile,
                        pageNumber
                );

        List<Headline> headlines = new ArrayList<>();

        if (fragments.isEmpty()) {
            return headlines;
        }

        // Collect valid font sizes.
        List<Double> fontSizes = new ArrayList<>();

        for (ArticleLayoutAnalyzer.TextFragment fragment
                : fragments) {

            if (fragment.fontSize > 0 &&
                    Double.isFinite(fragment.fontSize)) {

                fontSizes.add(fragment.fontSize);
            }
        }

        if (fontSizes.isEmpty()) {
            return headlines;
        }

        // Calculate the median font size.
        Collections.sort(fontSizes);

        int count = fontSizes.size();

        double medianFontSize;

        if (count % 2 == 0) {

            medianFontSize =
                    (fontSizes.get(count / 2 - 1) +
                            fontSizes.get(count / 2)) / 2.0;

        } else {

            medianFontSize =
                    fontSizes.get(count / 2);
        }

        // A headline candidate should be noticeably
        // larger than ordinary text.
        double headlineThreshold = Math.max(
                medianFontSize * 1.35,
                medianFontSize + 2.0
        );

        for (ArticleLayoutAnalyzer.TextFragment fragment
                : fragments) {

            String text = fragment.text.trim();

            // Ignore empty, very short, or unusually long text.
            if (text.length() < 8 || text.length() > 160) {
                continue;
            }

            if (fragment.bounds == null ||
                    fragment.bounds.width <= 0 ||
                    fragment.bounds.height <= 0) {
                continue;
            }

            // Check font size.
            if (fragment.fontSize < headlineThreshold) {
                continue;
            }

            // Exclude fragments consisting only of numbers
            // or punctuation.
            if (!text.matches(".*\\p{L}.*")) {
                continue;
            }

            headlines.add(
                    new Headline(
                            text,
                            fragment.bounds,
                            fragment.fontSize
                    )
            );
        }

        // Sort headlines by their position on the page.
        headlines.sort(
                Comparator
                        .comparingDouble(
                                (Headline h) -> h.bounds.y
                        )
                        .thenComparingDouble(h -> h.bounds.x)
        );

        return headlines;
    }
}