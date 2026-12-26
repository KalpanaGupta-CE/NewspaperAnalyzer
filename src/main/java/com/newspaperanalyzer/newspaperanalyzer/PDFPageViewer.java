package com.newspaperanalyzer.newspaperanalyzer;

import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.awt.geom.Rectangle2D;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PDFPageViewer {

    public void showPage(File pdfFile, int pageNumber)
            throws IOException {

        PDFPageRenderer renderer = new PDFPageRenderer();

        BufferedImage pageImage =
                renderer.renderPage(pdfFile, pageNumber);

        double pdfWidth;
        double pdfHeight;

        try (PDDocument document = Loader.loadPDF(pdfFile)) {

            if (pageNumber < 1 ||
                    pageNumber > document.getNumberOfPages()) {
                throw new IllegalArgumentException(
                        "Invalid page number: " + pageNumber
                );
            }

            PDPage page = document.getPage(pageNumber - 1);

            pdfWidth = page.getCropBox().getWidth();
            pdfHeight = page.getCropBox().getHeight();

            // Approximate correction for rotated pages.
            int rotation = Math.floorMod(page.getRotation(), 360);

            if (rotation == 90 || rotation == 270) {
                double temporary = pdfWidth;
                pdfWidth = pdfHeight;
                pdfHeight = temporary;
            }
        }

        // Convert the rendered PDF page into a JavaFX image.
        ByteArrayOutputStream output =
                new ByteArrayOutputStream();

        if (!ImageIO.write(pageImage, "png", output)) {
            throw new IOException("Unable to convert PDF page.");
        }

        Image image = new Image(
                new ByteArrayInputStream(output.toByteArray())
        );

        if (image.isError()) {
            throw new IOException("Unable to display PDF page.");
        }

        double displayWidth = 800;

        double displayHeight =
                image.getHeight() * displayWidth / image.getWidth();

        ImageView imageView = new ImageView(image);
        imageView.setFitWidth(displayWidth);
        imageView.setPreserveRatio(true);
        imageView.setMouseTransparent(true);

        Pane imagePane = new Pane(imageView);

        imagePane.setPrefSize(displayWidth, displayHeight);
        imagePane.setMinSize(displayWidth, displayHeight);
        imagePane.setMaxSize(displayWidth, displayHeight);

        // STEP 30: Detect segmented education articles.
        ArticleSegmentationEngine segmentationEngine =
                new ArticleSegmentationEngine();

        List<ArticleSegmentationEngine.SegmentedArticle> detectedArticles =
                segmentationEngine.getEducationArticles(
                        pdfFile,
                        pageNumber
                );

        // Store valid candidate regions for clipping.
        List<Rectangle2D.Double> candidateRegions =
                new ArrayList<>();

        // Keep track of regions belonging to each article.
        List<List<Rectangle2D.Double>> articleRegionGroups =
                new ArrayList<>();

        // Convert PDF coordinates into displayed coordinates.
        double scaleX = displayWidth / pdfWidth;
        double scaleY = displayHeight / pdfHeight;

        for (ArticleSegmentationEngine.SegmentedArticle article
                : detectedArticles) {

            List<Rectangle2D.Double> articleRegions =
                    new ArrayList<>();

            // An article may contain several separate regions.
            for (Rectangle2D.Double bounds : article.regions) {

                if (bounds == null ||
                        bounds.width <= 0 ||
                        bounds.height <= 0) {
                    continue;
                }

                // Convert PDF coordinates to display coordinates.
                double x1 = Math.max(
                        0,
                        Math.min(
                                displayWidth,
                                bounds.getMinX() * scaleX
                        )
                );

                double y1 = Math.max(
                        0,
                        Math.min(
                                displayHeight,
                                bounds.getMinY() * scaleY
                        )
                );

                double x2 = Math.max(
                        0,
                        Math.min(
                                displayWidth,
                                bounds.getMaxX() * scaleX
                        )
                );

                double y2 = Math.max(
                        0,
                        Math.min(
                                displayHeight,
                                bounds.getMaxY() * scaleY
                        )
                );

                if (x2 <= x1 || y2 <= y1) {
                    continue;
                }

                Rectangle2D.Double displayRegion =
                        new Rectangle2D.Double(
                                x1,
                                y1,
                                x2 - x1,
                                y2 - y1
                        );

                candidateRegions.add(displayRegion);
                articleRegions.add(displayRegion);

                // Green highlight for a candidate article region.
                Rectangle highlight = new Rectangle(
                        x1,
                        y1,
                        x2 - x1,
                        y2 - y1
                );

                highlight.setStroke(Color.LIMEGREEN);
                highlight.setStrokeWidth(2);

                highlight.setFill(
                        Color.rgb(50, 205, 50, 0.12)
                );

                // Allow manual clipping mouse events.
                highlight.setMouseTransparent(true);

                imagePane.getChildren().add(highlight);
            }

            if (!articleRegions.isEmpty()) {
                articleRegionGroups.add(articleRegions);
            }
        }

        System.out.println(
                "Education articles detected: "
                        + articleRegionGroups.size()
        );

        System.out.println(
                "Candidate regions detected: "
                        + candidateRegions.size()
        );

        // Blue rectangle for manual article selection.
        Rectangle selection = new Rectangle();

        selection.setStroke(Color.DODGERBLUE);
        selection.setStrokeWidth(2);

        selection.setFill(
                Color.rgb(30, 144, 255, 0.15)
        );

        selection.setVisible(false);
        selection.setMouseTransparent(true);

        imagePane.getChildren().add(selection);

        // Toolbar.
        Label instruction = new Label(
                "Green: Candidate article | Blue: Manual selection"
        );

        Button saveManualButton =
                new Button("Save Selected Article");

        Button saveAutomaticButton =
                new Button("Save Candidate Regions");

        saveManualButton.setDisable(true);

        saveAutomaticButton.setDisable(
                candidateRegions.isEmpty()
        );

        HBox toolbar = new HBox(
                12,
                instruction,
                saveManualButton,
                saveAutomaticButton
        );

        toolbar.setStyle("-fx-padding: 12;");

        // Manual selection coordinates.
        final double[] startX = new double[1];
        final double[] startY = new double[1];

        imagePane.setOnMousePressed(event -> {

            if (!event.isPrimaryButtonDown()) {
                return;
            }

            startX[0] = clamp(
                    event.getX(), 0, displayWidth
            );

            startY[0] = clamp(
                    event.getY(), 0, displayHeight
            );

            selection.setX(startX[0]);
            selection.setY(startY[0]);

            selection.setWidth(0);
            selection.setHeight(0);

            selection.setVisible(true);
            saveManualButton.setDisable(true);
        });

        imagePane.setOnMouseDragged(event -> {

            if (!event.isPrimaryButtonDown()) {
                return;
            }

            double currentX = clamp(
                    event.getX(), 0, displayWidth
            );

            double currentY = clamp(
                    event.getY(), 0, displayHeight
            );

            selection.setX(
                    Math.min(startX[0], currentX)
            );

            selection.setY(
                    Math.min(startY[0], currentY)
            );

            selection.setWidth(
                    Math.abs(currentX - startX[0])
            );

            selection.setHeight(
                    Math.abs(currentY - startY[0])
            );
        });

        imagePane.setOnMouseReleased(event -> {

            boolean valid =
                    selection.getWidth() >= 5 &&
                            selection.getHeight() >= 5;

            saveManualButton.setDisable(!valid);
        });

        // Scrollable newspaper preview.
        ScrollPane scrollPane = new ScrollPane(imagePane);
        scrollPane.setPannable(false);

        BorderPane root = new BorderPane();
        root.setTop(toolbar);
        root.setCenter(scrollPane);

        Stage stage = new Stage();

        stage.setTitle(
                "Newspaper Analyzer - Page " + pageNumber
        );

        stage.setScene(new Scene(root, 1100, 750));

        // Save manually selected article.
        saveManualButton.setOnAction(event -> {

            try {

                Rectangle2D.Double region =
                        new Rectangle2D.Double(
                                selection.getX(),
                                selection.getY(),
                                selection.getWidth(),
                                selection.getHeight()
                        );

                BufferedImage cropped = cropImage(
                        pageImage,
                        region,
                        displayWidth,
                        displayHeight
                );

                FileChooser chooser = new FileChooser();

                chooser.setTitle("Save Newspaper Article");

                chooser.setInitialFileName(
                        "article_page_" + pageNumber + ".png"
                );

                chooser.getExtensionFilters().add(
                        new FileChooser.ExtensionFilter(
                                "PNG Image", "*.png"
                        )
                );

                File saveFile = chooser.showSaveDialog(stage);

                if (saveFile == null) {
                    return;
                }

                if (!saveFile.getName()
                        .toLowerCase(Locale.ROOT)
                        .endsWith(".png")) {

                    saveFile = new File(
                            saveFile.getAbsolutePath() + ".png"
                    );
                }

                if (saveFile.exists()) {
                    throw new IOException(
                            "File already exists: " + saveFile.getName()
                    );
                }

                if (!ImageIO.write(cropped, "png", saveFile)) {
                    throw new IOException("Unable to save PNG.");
                }

                showMessage(
                        "Success",
                        "Article clipping saved successfully."
                );

            } catch (Exception e) {
                showError(e.getMessage());
            }
        });

        // Save automatically detected candidate regions.
        saveAutomaticButton.setOnAction(event -> {

            try {

                DirectoryChooser chooser =
                        new DirectoryChooser();

                chooser.setTitle(
                        "Choose Folder for Candidate Regions"
                );

                File folder = chooser.showDialog(stage);

                if (folder == null) {
                    return;
                }

                // Ensure no output filenames already exist.
                for (int i = 0; i < candidateRegions.size(); i++) {

                    File target = new File(
                            folder,
                            "education_candidate_page_"
                                    + pageNumber
                                    + "_article_"
                                    + (i + 1)
                                    + ".png"
                    );

                    if (target.exists()) {
                        throw new IOException(
                                "File already exists: "
                                        + target.getName()
                        );
                    }
                }

                int savedCount = 0;

                for (Rectangle2D.Double region : candidateRegions) {

                    BufferedImage cropped = cropImage(
                            pageImage,
                            region,
                            displayWidth,
                            displayHeight
                    );

                    File target = new File(
                            folder,
                            "education_candidate_page_"
                                    + pageNumber
                                    + "_article_"
                                    + (savedCount + 1)
                                    + ".png"
                    );

                    if (!ImageIO.write(cropped, "png", target)) {
                        throw new IOException(
                                "Unable to save PNG: "
                                        + target.getName()
                        );
                    }

                    savedCount++;
                }

                showMessage(
                        "Candidate Clipping Complete",
                        savedCount + " candidate region(s) saved."
                );

            } catch (Exception e) {
                showError(e.getMessage());
            }
        });

        stage.show();
    }

    // Convert display coordinates to source-image coordinates.
    private BufferedImage cropImage(
            BufferedImage original,
            Rectangle2D.Double region,
            double displayWidth,
            double displayHeight) {

        double scaleX = original.getWidth() / displayWidth;
        double scaleY = original.getHeight() / displayHeight;

        int x = (int) Math.floor(region.getMinX() * scaleX);
        int y = (int) Math.floor(region.getMinY() * scaleY);

        int endX = (int) Math.ceil(region.getMaxX() * scaleX);
        int endY = (int) Math.ceil(region.getMaxY() * scaleY);

        x = Math.max(0, Math.min(x, original.getWidth() - 1));
        y = Math.max(0, Math.min(y, original.getHeight() - 1));

        endX = Math.max(
                x + 1,
                Math.min(endX, original.getWidth())
        );

        endY = Math.max(
                y + 1,
                Math.min(endY, original.getHeight())
        );

        return original.getSubimage(
                x,
                y,
                endX - x,
                endY - y
        );
    }

    private double clamp(
            double value,
            double minimum,
            double maximum) {

        return Math.max(
                minimum,
                Math.min(maximum, value)
        );
    }

    private void showMessage(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showError(String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle("Processing Error");
        alert.setHeaderText("Operation Failed");
        alert.setContentText(message);
        alert.showAndWait();
    }
}