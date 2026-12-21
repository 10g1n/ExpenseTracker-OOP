module md.project.expensetracker {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;
    requires eu.hansolo.tilesfx;
    requires java.sql;
    requires static lombok;
    requires jbcrypt;

    opens md.project.expensetracker to javafx.fxml;
    exports md.project.expensetracker;
    exports md.project.expensetracker.app;
    opens md.project.expensetracker.app to javafx.fxml;
}