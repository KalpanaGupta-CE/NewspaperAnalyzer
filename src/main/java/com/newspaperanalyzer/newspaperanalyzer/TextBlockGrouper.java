package com.newspaperanalyzer.newspaperanalyzer;

import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class TextBlockGrouper {

    public List<Rectangle2D.Double> groupTextBlocks(
            List<Rectangle2D.Double> textRegions) {

        List<Rectangle2D.Double> blocks =
                new ArrayList<>();

        if (textRegions == null || textRegions.isEmpty()) {
            return blocks;
        }

        List<Rectangle2D.Double> sortedRegions =
                new ArrayList<>();

        for (Rectangle2D.Double region : textRegions) {
            if (region != null &&
                    region.width > 0 &&
                    region.height > 0) {

                sortedRegions.add(
                        new Rectangle2D.Double(
                                region.x,
                                region.y,
                                region.width,
                                region.height
                        )
                );
            }
        }

        sortedRegions.sort(
                Comparator
                        .comparingDouble(
                                (Rectangle2D.Double r) -> r.y
                        )
                        .thenComparingDouble(r -> r.x)
        );

        for (Rectangle2D.Double region : sortedRegions) {

            boolean merged = false;

            for (Rectangle2D.Double block : blocks) {

                if (shouldMerge(block, region)) {

                    Rectangle2D.union(block, region, block);

                    merged = true;
                    break;
                }
            }

            if (!merged) {
                blocks.add(region);
            }
        }

        // Merge blocks again if earlier merges
        // brought previously separate regions together.
        boolean changed;

        do {
            changed = false;

            for (int i = 0; i < blocks.size(); i++) {

                for (int j = i + 1; j < blocks.size(); j++) {

                    if (shouldMerge(
                            blocks.get(i),
                            blocks.get(j))) {

                        Rectangle2D.union(
                                blocks.get(i),
                                blocks.get(j),
                                blocks.get(i)
                        );

                        blocks.remove(j);
                        changed = true;
                        break;
                    }
                }

                if (changed) {
                    break;
                }
            }

        } while (changed);

        return blocks;
    }

    private boolean shouldMerge(
            Rectangle2D.Double first,
            Rectangle2D.Double second) {

        double horizontalOverlap = Math.max(
                0,
                Math.min(first.getMaxX(), second.getMaxX())
                        - Math.max(first.getMinX(), second.getMinX())
        );

        double minimumWidth = Math.min(
                first.getWidth(),
                second.getWidth()
        );

        boolean horizontallyAligned =
                horizontalOverlap >= minimumWidth * 0.5;

        double verticalGap = Math.max(
                0,
                Math.max(
                        first.getMinY() - second.getMaxY(),
                        second.getMinY() - first.getMaxY()
                )
        );

        double allowedGap =
                Math.min(first.getHeight(), second.getHeight()) * 0.75;

        return horizontallyAligned &&
                verticalGap <= allowedGap;
    }
}