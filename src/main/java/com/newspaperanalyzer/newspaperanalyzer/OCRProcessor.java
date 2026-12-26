package com.newspaperanalyzer.newspaperanalyzer;

import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class OCRProcessor {

    public String extractTextFromImage(File imageFile)
            throws TesseractException {

        if (imageFile == null || !imageFile.isFile()) {
            throw new IllegalArgumentException(
                    "Please select a valid image file."
            );
        }

        Tesseract tesseract = new Tesseract();

        String tessdataPath =
                "C:/Users/KALPANA GUPTA/OneDrive/Desktop/IP SEM 5/NewspaperAnalyzer/tessdata";

        File languageFile = new File(
                tessdataPath, "eng.traineddata"
        );

        if (!languageFile.isFile() || languageFile.length() == 0) {
            throw new IllegalStateException(
                    "English language data not found or empty: "
                            + languageFile.getAbsolutePath()
            );
        }

        tesseract.setDatapath(tessdataPath);
        tesseract.setLanguage("eng");

        try {

            BufferedImage originalImage =
                    ImageIO.read(imageFile);

            if (originalImage == null) {
                throw new IllegalArgumentException(
                        "Unsupported or invalid image."
                );
            }

            BufferedImage grayscaleImage =
                    new BufferedImage(
                            originalImage.getWidth(),
                            originalImage.getHeight(),
                            BufferedImage.TYPE_BYTE_GRAY
                    );

            Graphics2D graphics =
                    grayscaleImage.createGraphics();

            try {
                graphics.drawImage(
                        originalImage,
                        0,
                        0,
                        null
                );
            } finally {
                graphics.dispose();
            }

            return tesseract.doOCR(grayscaleImage);

        } catch (IOException e) {

            throw new IllegalArgumentException(
                    "Unable to read image: " + e.getMessage(),
                    e
            );

        }
    }
}