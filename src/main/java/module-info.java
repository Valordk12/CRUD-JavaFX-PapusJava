module com.mycompany.crudpapu {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.base;
    requires java.sql;

    opens com.mycompany.crudpapu to javafx.fxml;
    exports com.mycompany.crudpapu;
}
