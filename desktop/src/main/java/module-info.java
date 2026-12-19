module com.budget.desktop {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.net.http;
    requires com.fasterxml.jackson.databind;
    requires java.desktop;

    exports com.budget.desktop;
    opens com.budget.desktop to javafx.fxml;
}
