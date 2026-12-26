# Newspaper Analyzer

**Education News Detection and Article Extraction System**

Newspaper Analyzer is a Java-based desktop application developed to identify, analyze, and extract education-related news articles from newspapers and magazines.

The project is collaboratively developed by **Kalpana Aparbal Gupta** and **Bhavana Aparbal Gupta**, both Computer Engineering students.

The application uses JavaFX, Apache PDFBox, and Tesseract OCR to process PDF documents and images, detect education-related content, identify relevant pages, and assist users in highlighting and extracting newspaper articles.

## 1. Project Overview

Newspapers and magazines contain large amounts of information covering education, business, politics, technology, sports, and other topics. Manually searching through multiple pages to locate education-related articles can be time-consuming.

Newspaper Analyzer aims to simplify this process by providing a desktop application that automatically identifies potentially relevant education news and helps users locate and extract articles.

The system combines PDF text extraction, Optical Character Recognition (OCR), keyword-based classification, text layout analysis, headline detection, and preliminary article segmentation.

## 2. Objectives

The main objectives of this project are:

- Develop a desktop application for analyzing newspapers and magazines.
- Extract text from PDF documents and image files.
- Identify education-related news using text analysis.
- Detect newspaper pages containing relevant content.
- Analyze newspaper layouts to identify candidate article regions.
- Highlight potentially relevant education articles.
- Allow users to manually select and save newspaper articles.
- Improve automatic article segmentation and clipping accuracy.
- Reduce the manual effort required to locate education-related information.

## 3. Features

### 3.1 PDF Processing

- Upload and process newspaper and magazine PDF files.
- Extract text using Apache PDFBox.
- Identify the total number of pages.
- Support multi-page PDF documents.

### 3.2 OCR-Based Text Extraction

- Extract text from JPG, JPEG, and PNG images.
- Use Tesseract OCR through Tess4J.
- Process image-based newspaper content.

### 3.3 Education News Detection

- Analyze extracted text for education-related content.
- Identify pages containing potentially relevant news.
- Display matching page numbers.
- Allow users to select detected pages for viewing.

### 3.4 Newspaper Layout Analysis

- Extract text coordinates and font information.
- Identify potential headlines.
- Group nearby text fragments.
- Analyze the positions of text blocks.
- Generate candidate article regions.

### 3.5 Article Segmentation

- Associate text fragments with potential headlines.
- Group related text into candidate articles.
- Classify candidate articles based on education-related content.
- Represent articles using multiple text regions when necessary.

### 3.6 Article Highlighting

- Display candidate education-related regions using green highlights.
- Visualize detected text regions in the newspaper preview.
- Support manual selection when automatic detection is inaccurate.

### 3.7 Article Clipping

- Manually select article regions.
- Save selected content as PNG images.
- Export automatically detected candidate regions.

## 4. Technologies Used

| Technology | Purpose |
|---|---|
| Java | Core application development |
| JavaFX | Desktop graphical user interface |
| Apache PDFBox | PDF processing and text extraction |
| Tesseract OCR | Optical character recognition |
| Tess4J | Java integration with Tesseract |
| Apache Maven | Dependency management and build automation |
| IntelliJ IDEA | Development environment |

## 5. Development Environment

The project has been developed using the following environment:

- Programming Language: Java
- JDK Version: 24
- JavaFX Version: 25.0.2
- Apache PDFBox Version: 3.0.8
- Tess4J Version: 5.19.0
- Build Tool: Maven
- IDE: IntelliJ IDEA
- Operating System: Windows

## 6. Project Structure

The application contains the following main Java classes:

| Class | Description |
|---|---|
| HelloApplication.java | Main application entry point |
| HelloController.java | Handles user interactions and file uploads |
| PDFProcessor.java | Extracts text from PDF documents |
| OCRProcessor.java | Performs OCR on image files |
| EducationDetector.java | Identifies education-related content |
| EducationPageFinder.java | Detects relevant newspaper pages |
| EducationContentExtractor.java | Extracts content from matching pages |
| PDFPageRenderer.java | Converts PDF pages into images |
| PDFPageViewer.java | Displays pages and supports highlighting and clipping |
| ArticleLayoutAnalyzer.java | Extracts positioned text fragments |
| TextBlockGrouper.java | Groups nearby text regions |
| HeadlineDetector.java | Identifies potential newspaper headlines |
| ArticleAssembler.java | Assembles preliminary article candidates |
| ArticleSegmentationEngine.java | Performs candidate article segmentation |

## 7. Installation and Setup

### Prerequisites

Before running the application, ensure the following are available:

- Java Development Kit (JDK 24)
- IntelliJ IDEA or another compatible Java IDE
- Apache Maven
- Git
- Tesseract OCR language data

### Step 1: Clone the Repository

Clone the project repository from GitHub.

### Step 2: Open the Project

1. Open IntelliJ IDEA.
2. Select **File > Open**.
3. Navigate to the cloned project directory.
4. Open the project.
5. Allow Maven to download and configure the required dependencies.

### Step 3: Configure Tesseract OCR

1. Ensure that the required Tesseract OCR files are available.
2. Download the appropriate language data if necessary.
3. Configure the OCR data directory according to the local system.
4. Verify that the English language file, `eng.traineddata`, is available.

### Step 4: Build the Project

In IntelliJ IDEA:

1. Open the project.
2. Select **Build > Rebuild Project**.
3. Verify that the project builds successfully.

### Step 5: Run the Application

1. Locate `HelloApplication.java`.
2. Run the application using IntelliJ IDEA.
3. The Newspaper Analyzer desktop interface should open.

## 8. How to Use

1. Launch the Newspaper Analyzer application.
2. Upload a supported PDF document or image file.
3. Allow the application to extract and analyze the text.
4. Review the education-related detection results.
5. For PDF documents, select a detected education-related page.
6. View the highlighted candidate article regions.
7. Manually select an article region if necessary.
8. Save the selected or detected regions as PNG images.

## 9. Application Workflow

The application follows this general workflow:

**Document Upload → Text Extraction/OCR → Education Content Detection → Relevant Page Identification → Layout Analysis → Headline Detection → Candidate Article Segmentation → Highlighting → Article Clipping**

## 10. Application Screenshots

Screenshots of the application interface and its main features can be added here.

### Main Application Interface

*A potentially unsafe link has been removed*

### Education News Detection

*A potentially unsafe link has been removed*

### Article Highlighting

*A potentially unsafe link has been removed*

### Manual Article Clipping

*A potentially unsafe link has been removed*

## 11. Current Limitations

The project is currently under development.

Some existing limitations include:

- Automatic article segmentation is based on geometric and keyword-based heuristics.
- Highlighted regions may not always correspond to complete newspaper articles.
- Complex newspaper layouts may affect detection accuracy.
- Articles spanning multiple columns may not be reconstructed correctly.
- OCR accuracy depends on the quality of the input image.
- Automatic article-region detection is currently focused on PDFs containing extractable text.
- Automatically exported regions may require manual verification.

## 12. Future Enhancements

Planned improvements include:

- More accurate complete article-boundary detection.
- Improved newspaper column identification.
- Multi-line headline recognition.
- Better paragraph grouping and reading-order analysis.
- Support for articles spanning multiple columns.
- Improved scanned-document layout analysis.
- More accurate education-related article classification.
- Exporting multiple article regions as a single complete article.
- Improved user interface and navigation.
- Evaluation of detection accuracy using manually annotated newspaper samples.

## 13. Project Status

**Under Development**

The application currently supports PDF processing, image OCR, education-related page detection, preliminary article segmentation, candidate-region highlighting, and article clipping.

The primary development focus is improving the accuracy of complete education-related article detection.

## 14. Project Developers

This project is collaboratively developed by:

**Kalpana Aparbal Gupta**  
Computer Engineering Student

**Bhavana Aparbal Gupta**  
Computer Engineering Student

Both developers are contributing to the development of Newspaper Analyzer as an academic project.

## 15. License

A license has not yet been specified for this project.

The project is currently intended for academic learning and development.