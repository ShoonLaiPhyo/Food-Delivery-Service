module com.example.fooddeliveryservice {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires java.desktop;
    requires javafx.web;
    requires jdk.jsobject;
    requires com.google.gson;
    requires java.sql;
    requires mysql.connector.j;


    opens com.example.fooddeliveryservice to javafx.fxml;
    exports com.example.fooddeliveryservice;
}