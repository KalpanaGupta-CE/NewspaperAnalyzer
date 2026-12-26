package com.newspaperanalyzer.newspaperanalyzer;

import java.awt.geom.Rectangle2D;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ArticleAssembler {

    private final EducationDetector educationDetector =
            new EducationDetector();

    // Stores a candidate article.
    public static class Article {

        public final String headline;
        public final String content;
        public final Rectangle2D.Double bounds;
        public final boolean educationRelated;

        public Article(
                String headline,
                String content,
                Rectangle2D.Double bounds,
                boolean educationRelated) {

            this.headline = headline;
            this.content = content;
            this.bounds = bounds;
            this.educationRelated = educationRelated;
        }
    }

    public List<Article> assembleArticles(
            File pdfFile,
            int pageNumber) throws IOException {

        List<Article> articles = new ArrayList<>();

        ArticleLayoutAnalyzer analyzer =
                new ArticleLayoutAnalyzer();

        HeadlineDetector headlineDetector =
                new HeadlineDetector();

        List<ArticleLayoutAnalyzer.TextFragment> fragments =
                analyzer.extractTextFragments(
                        pdfFile,
                        pageNumber
                );

        List<HeadlineDetector.Headline> headlines =
                headlineDetector.detectHeadlines(
                        pdfFile,
                        pageNumber
                );

        if (fragments.isEmpty() || headlines.isEmpty()) {
            return articles;
        }

        fragments.sort(
                Comparator
                        .comparingDouble(
                                (ArticleLayoutAnalyzer.TextFragment f)
                                        -> f.bounds.y
                        )
                        .thenComparingDouble(f -> f.bounds.x)
        );

        for (HeadlineDetector.Headline headline : headlines) {

            StringBuilder articleText =
                    new StringBuilder(headline.text);

            Rectangle2D.Double articleBounds =
                    new Rectangle2D.Double(
                            headline.bounds.x,
                            headline.bounds.y,
                            headline.bounds.width,
                            headline.bounds.height
                    );

            double headlineBottom =
                    headline.bounds.getMaxY();

            // Stop at a subsequent headline in the same area.
            double nextHeadlineY = Double.MAX_VALUE;

            for (HeadlineDetector.Headline other : headlines) {

                if (other == headline) {
                    continue;
                }

                if (other.bounds.y > headline.bounds.y &&
                        horizontallyRelated(
                                headline.bounds,
                                other.bounds
                        )) {

                    nextHeadlineY = Math.min(
                            nextHeadlineY,
                            other.bounds.y
                    );
                }
            }

            double lastBottom = headlineBottom;
            int paragraphCount = 0;

            // Conservative maximum distance from headline.
            double maximumBottom =
                    Math.min(
                            headlineBottom + 250,
                            nextHeadlineY
                    );

            for (ArticleLayoutAnalyzer.TextFragment fragment
                    : fragments) {

                Rectangle2D.Double bounds = fragment.bounds;

                if (bounds == null ||
                        bounds.width <= 0 ||
                        bounds.height <= 0) {
                    continue;
                }

                // Ignore the headline itself and text above it.
                if (bounds.y <= headline.bounds.y + 1) {
                    continue;
                }

                if (bounds.y >= maximumBottom) {
                    break;
                }

                // Avoid including other detected headlines.
                if (isHeadlineFragment(fragment, headlines)) {
                    continue;
                }

                // Fragment should be horizontally related
                // to the candidate article.
                if (!horizontallyRelated(
                        headline.bounds,
                        bounds
                )) {
                    continue;
                }

                // Avoid jumping across large vertical gaps.
                double verticalGap =
                        bounds.y - lastBottom;

                if (verticalGap > 35) {
                    continue;
                }

                // Avoid treating distant, larger text
                // as ordinary article paragraphs.
                if (fragment.fontSize > headline.fontSize * 1.1) {
                    continue;
                }

                articleText.append("\n");
                articleText.append(fragment.text);

                Rectangle2D.union(
                        articleBounds,
                        bounds,
                        articleBounds
                );

                lastBottom = Math.max(
                        lastBottom,
                        bounds.getMaxY()
                );

                paragraphCount++;
            }

            // Do not report a headline alone as a full article.
            if (paragraphCount == 0) {
                continue;
            }

            String completeText =
                    articleText.toString();

            boolean educationRelated =
                    educationDetector.isEducationRelated(
                            completeText
                    );

            articles.add(
                    new Article(
                            headline.text,
                            completeText,
                            articleBounds,
                            educationRelated
                    )
            );
        }

        return articles;
    }

    // Check whether two text regions overlap horizontally.
    private boolean horizontallyRelated(
            Rectangle2D.Double first,
            Rectangle2D.Double second) {

        double overlap = Math.max(
                0,
                Math.min(first.getMaxX(), second.getMaxX())
                        - Math.max(first.getMinX(), second.getMinX())
        );

        double smallerWidth = Math.min(
                first.width,
                second.width
        );

        return smallerWidth > 0 &&
                overlap >= smallerWidth * 0.35;
    }

    // Check whether a fragment belongs to a detected headline.
    private boolean isHeadlineFragment(
            ArticleLayoutAnalyzer.TextFragment fragment,
            List<HeadlineDetector.Headline> headlines) {

        for (HeadlineDetector.Headline headline : headlines) {

            if (fragment.bounds.intersects(headline.bounds) &&
                    fragment.text.equals(headline.text)) {
                return true;
            }
        }

        return false;
    }

    // Return only education-related candidate articles.
    public List<Article> getEducationArticles(
            File pdfFile,
            int pageNumber) throws IOException {

        List<Article> educationArticles =
                new ArrayList<>();

        for (Article article :
                assembleArticles(pdfFile, pageNumber)) {

            if (article.educationRelated) {
                educationArticles.add(article);
            }
        }

        return educationArticles;
    }
}
