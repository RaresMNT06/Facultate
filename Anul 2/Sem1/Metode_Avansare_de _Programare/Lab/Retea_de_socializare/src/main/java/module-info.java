module socialnetwork {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.postgresql.jdbc;

    opens controller to javafx.fxml;
    opens model to javafx.base;
    opens dto to javafx.base;

    exports app;
}