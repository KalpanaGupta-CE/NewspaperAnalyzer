package com.newspaperanalyzer.newspaperanalyzer;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.TextArea;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class HelloController {

    private File selectedFile;

    @FXML
    private void handleUpload() {

        FileChooser fileChooser = new FileChooser();

        fileChooser.setTitle("Select Newspaper or Magazine");

        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter(
                        "Supported Documents",
                        "*.pdf", "*.png", "*.jpg", "*.jpeg"
                ),
                new FileChooser.ExtensionFilter(
                        "PDF Files", "*.pdf"
                ),
                new FileChooser.ExtensionFilter(
                        "Image Files",
                        "*.png", "*.jpg", "*.jpeg"
                )
        );

        File file = fileChooser.showOpenDialog(null);

        if (file == null) {
            return;
        }

        selectedFile = file;

        String filename = selectedFile.getName();

        if (filename.toLowerCase().endsWith(".pdf")) {

            processPDF(filename);

        } else {

            processImage(filename);
        }
    }

    private void processPDF(String filename) {

        try {

            PDFProcessor processor = new PDFProcessor();

            int pageCount =
                    processor.getPageCount(selectedFile);

            String extractedText =
                    processor.extractText(selectedFile);

            // Detect education-related content.
            EducationDetector detector =
                    new EducationDetector();

            boolean educationFound =
                    detector.isEducationRelated(extractedText);

            String educationResult = educationFound
                    ? "Education-related content detected."
                    : "No education-related content detected.";

            // Identify matching pages.
            EducationPageFinder pageFinder =
                    new EducationPageFinder();

            List<Integer> educationPages =
                    pageFinder.findEducationPages(selectedFile);

            String educationPageResult =
                    educationPages.isEmpty()
                            ? "No education-related pages detected."
                            : "Matching pages: " + educationPages;

            // Prepare extracted text preview.
            String preview;

            if (extractedText == null ||
                    extractedText.isBlank()) {

                preview =
                        "No embedded text found. OCR may be required.";

            } else {

                preview = extractedText.substring(
                        0,
                        Math.min(extractedText.length(), 500)
                );
            }

            // Display PDF processing results.
            Alert pdfAlert =
                    new Alert(Alert.AlertType.INFORMATION);

            pdfAlert.setTitle("PDF Processing Result");
            pdfAlert.setHeaderText(
                    "PDF Loaded Successfully"
            );

            pdfAlert.setContentText(
                    "File: " + filename +
                            "\nTotal Pages: " + pageCount +
                            "\n\nEducation Detection:\n" +
                            educationResult +
                            "\n\nEducation Pages:\n" +
                            educationPageResult +
                            "\n\nExtracted Text Preview:\n" +
                            preview
            );

            pdfAlert.getDialogPane().setPrefWidth(700);
            pdfAlert.showAndWait();

            // Extract text from education-related pages.
            if (!educationPages.isEmpty()) {

                EducationContentExtractor contentExtractor =
                        new EducationContentExtractor();

                Map<Integer, String> educationContent =
                        contentExtractor.extractEducationContent(
                                selectedFile
                        );

                if (!educationContent.isEmpty()) {

                    StringBuilder result =
                            new StringBuilder();

                    for (Map.Entry<Integer, String> entry
                            : educationContent.entrySet()) {

                        result.append("PAGE ")
                                .append(entry.getKey())
                                .append("\n\n");

                        result.append(entry.getValue());

                        result.append(
                                "\n\n--------------------\n\n"
                        );
                    }

                    TextArea textArea =
                            new TextArea(result.toString());

                    textArea.setEditable(false);
                    textArea.setWrapText(true);
                    textArea.setPrefSize(750, 500);

                    Alert contentAlert =
                            new Alert(Alert.AlertType.INFORMATION);

                    contentAlert.setTitle("Education Content");
                    contentAlert.setHeaderText(
                            "Education-Related Newspaper Pages"
                    );

                    contentAlert.getDialogPane()
                            .setContent(textArea);

                    contentAlert.getDialogPane()
                            .setPrefWidth(800);

                    contentAlert.showAndWait();
                }

                // The dropdown contains ONLY matching pages.
                ChoiceDialog<Integer> pageDialog =
                        new ChoiceDialog<>(
                                educationPages.get(0),
                                educationPages
                        );

                pageDialog.setTitle(
                        "Select Education News Page"
                );

                pageDialog.setHeaderText(
                        "Education-Related Newspaper Pages"
                );

                pageDialog.setContentText(
                        "Select a page:"
                );

                Optional<Integer> selectedPage =
                        pageDialog.showAndWait();

                if (selectedPage.isPresent()) {

                    PDFPageViewer viewer =
                            new PDFPageViewer();

                    viewer.showPage(
                            selectedFile,
                            selectedPage.get()
                    );
                }

            } else {

                Alert noEducationAlert =
                        new Alert(Alert.AlertType.INFORMATION);

                noEducationAlert.setTitle(
                        "Education Detection"
                );

                noEducationAlert.setHeaderText(
                        "No Matching Pages"
                );

                noEducationAlert.setContentText(
                        "No education-related pages were detected."
                );

                noEducationAlert.showAndWait();
            }

        } catch (IOException | IllegalArgumentException e) {

            Alert errorAlert =
                    new Alert(Alert.AlertType.ERROR);

            errorAlert.setTitle("PDF Processing Error");
            errorAlert.setHeaderText(
                    "Unable to process PDF"
            );

            errorAlert.setContentText(e.getMessage());
            errorAlert.showAndWait();
        }
    }

    private void processImage(String filename) {

        try {

            OCRProcessor ocrProcessor =
                    new OCRProcessor();

            String extractedText =
                    ocrProcessor.extractTextFromImage(
                            selectedFile
                    );

            String preview;

            if (extractedText == null ||
                    extractedText.isBlank()) {

                preview =
                        "No text could be extracted from this image.";

            } else {

                preview = extractedText.substring(
                        0,
                        Math.min(extractedText.length(), 500)
                );
            }

            Alert imageAlert =
                    new Alert(Alert.AlertType.INFORMATION);

            imageAlert.setTitle("Image OCR Result");
            imageAlert.setHeaderText(
                    "Image Processed Successfully"
            );

            imageAlert.setContentText(
                    "File: " + filename +
                            "\n\nExtracted Text Preview:\n" +
                            preview
            );

            imageAlert.getDialogPane().setPrefWidth(650);
            imageAlert.showAndWait();

        } catch (Exception e) {

            Alert errorAlert =
                    new Alert(Alert.AlertType.ERROR);

            errorAlert.setTitle("OCR Processing Error");
            errorAlert.setHeaderText(
                    "Unable to extract text from image"
            );

            errorAlert.setContentText(e.getMessage());
            errorAlert.showAndWait();
        }
    }
}