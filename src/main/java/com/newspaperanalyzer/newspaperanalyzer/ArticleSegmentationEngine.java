package com.newspaperanalyzer.newspaperanalyzer;

import java.awt.geom.Rectangle2D;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ArticleSegmentationEngine {

    private final ArticleLayoutAnalyzer layoutAnalyzer =
            new ArticleLayoutAnalyzer();

    private final HeadlineDetector headlineDetector =
            new HeadlineDetector();

    private final EducationDetector educationDetector =
            new EducationDetector();

    public static class SegmentedArticle {

        public final String headline;
        public final String content;
        public final List<Rectangle2D.Double> regions;
        public final boolean educationRelated;

        public SegmentedArticle(
                String headline,
                String content,
                List<Rectangle2D.Double> regions,
                boolean educationRelated) {

            this.headline = headline;
            this.content = content;
            this.regions = regions;
            this.educationRelated = educationRelated;
        }
    }

    public List<SegmentedArticle> segmentArticles(
            File pdfFile,
            int pageNumber) throws IOException {

        List<SegmentedArticle> results =
                new ArrayList<>();

        List<ArticleLayoutAnalyzer.TextFragment> fragments =
                layoutAnalyzer.extractTextFragments(
                        pdfFile, pageNumber
                );

        List<HeadlineDetector.Headline> headlines =
                headlineDetector.detectHeadlines(
                        pdfFile, pageNumber
                );

        if (fragments.isEmpty() || headlines.isEmpty()) {
            return results;
        }

        // Each fragment can belong to at most one article.
        List<List<ArticleLayoutAnalyzer.TextFragment>> groups =
                new ArrayList<>();

        for (int i = 0; i < headlines.size(); i++) {
            groups.add(new ArrayList<>());
        }

        for (ArticleLayoutAnalyzer.TextFragment fragment
                : fragments) {

            if (fragment.bounds == null ||
                    fragment.text == null ||
                    fragment.text.isBlank()) {
                continue;
            }

            if (isHeadline(fragment, headlines)) {
                continue;
            }

            int bestHeadline = -1;
            double bestScore = Double.MAX_VALUE;

            for (int i = 0; i < headlines.size(); i++) {

                HeadlineDetector.Headline headline =
                        headlines.get(i);

                double verticalDistance =
                        fragment.bounds.getMinY()
                                - headline.bounds.getMaxY();

                // Candidate body text must be below
                // the headline.
                if (verticalDistance < -2 ||
                        verticalDistance > 300) {
                    continue;
                }

                // Prevent unrelated text from being
                // assigned across distant columns.
                double overlap = horizontalOverlap(
                        headline.bounds,
                        fragment.bounds
                );

                double minimumWidth = Math.min(
                        headline.bounds.width,
                        fragment.bounds.width
                );

                if (minimumWidth <= 0 ||
                        overlap < minimumWidth * 0.35) {
                    continue;
                }

                if (fragment.fontSize >
                        headline.fontSize * 1.1) {
                    continue;
                }

                double horizontalDistance = Math.abs(
                        centerX(fragment.bounds)
                                - centerX(headline.bounds)
                );

                // Prefer nearby, aligned headlines.
                double score =
                        verticalDistance
                                + horizontalDistance * 0.5;

                if (score < bestScore) {
                    bestScore = score;
                    bestHeadline = i;
                }
            }

            if (bestHeadline >= 0) {
                groups.get(bestHeadline).add(fragment);
            }
        }

        for (int i = 0; i < headlines.size(); i++) {

            List<ArticleLayoutAnalyzer.TextFragment> body =
                    groups.get(i);

            if (body.isEmpty()) {
                continue;
            }

            HeadlineDetector.Headline headline =
                    headlines.get(i);

            body.sort(
                    Comparator
                            .comparingDouble(
                                    (ArticleLayoutAnalyzer.TextFragment f)
                                            -> f.bounds.y
                            )
                            .thenComparingDouble(f -> f.bounds.x)
            );

            StringBuilder content =
                    new StringBuilder(headline.text);

            List<Rectangle2D.Double> regions =
                    new ArrayList<>();

            regions.add(copy(headline.bounds));

            Rectangle2D.Double currentRegion = null;

            for (ArticleLayoutAnalyzer.TextFragment fragment
                    : body) {

                content.append("\n")
                        .append(fragment.text);

                Rectangle2D.Double bounds =
                        fragment.bounds;

                if (currentRegion == null) {

                    currentRegion = copy(bounds);

                } else if (canJoin(currentRegion, bounds)) {

                    Rectangle2D.union(
                            currentRegion,
                            bounds,
                            currentRegion
                    );

                } else {

                    regions.add(currentRegion);
                    currentRegion = copy(bounds);
                }
            }

            if (currentRegion != null) {
                regions.add(currentRegion);
            }

            boolean educationRelated =
                    educationDetector.isEducationRelated(
                            content.toString()
                    );

            results.add(
                    new SegmentedArticle(
                            headline.text,
                            content.toString(),
                            regions,
                            educationRelated
                    )
            );
        }

        return results;
    }

    public List<SegmentedArticle> getEducationArticles(
            File pdfFile,
            int pageNumber) throws IOException {

        List<SegmentedArticle> matches =
                new ArrayList<>();

        for (SegmentedArticle article :
                segmentArticles(pdfFile, pageNumber)) {

            if (article.educationRelated) {
                matches.add(article);
            }
        }

        return matches;
    }

    private boolean isHeadline(
            ArticleLayoutAnalyzer.TextFragment fragment,
            List<HeadlineDetector.Headline> headlines) {

        for (HeadlineDetector.Headline headline : headlines) {

            if (fragment.text.equals(headline.text) &&
                    fragment.bounds.intersects(
                            headline.bounds
                    )) {
                return true;
            }
        }

        return false;
    }

    private boolean canJoin(
            Rectangle2D.Double first,
            Rectangle2D.Double second) {

        double overlap =
                horizontalOverlap(first, second);

        double minimumWidth =
                Math.min(first.width, second.width);

        double verticalGap = Math.max(
                0,
                Math.max(
                        first.getMinY() - second.getMaxY(),
                        second.getMinY() - first.getMaxY()
                )
        );

        double allowedGap =
                Math.max(first.height, second.height) * 1.5;

        return minimumWidth > 0 &&
                overlap >= minimumWidth * 0.5 &&
                verticalGap <= allowedGap;
    }

    private double horizontalOverlap(
            Rectangle2D.Double first,
            Rectangle2D.Double second) {

        return Math.max(
                0,
                Math.min(first.getMaxX(), second.getMaxX())
                        - Math.max(
                        first.getMinX(),
                        second.getMinX()
                )
        );
    }

    private double centerX(Rectangle2D.Double bounds) {

        return bounds.getCenterX();
    }

    private Rectangle2D.Double copy(
            Rectangle2D.Double source) {

        return new Rectangle2D.Double(
                source.x,
                source.y,
                source.width,
                source.height
        );
    }
}