module com.newspaperanalyzer.newspaperanalyzer {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;
    requires org.apache.pdfbox;
    requires tess4j;


    opens com.newspaperanalyzer.newspaperanalyzer to javafx.fxml;
    exports com.newspaperanalyzer.newspaperanalyzer;
}