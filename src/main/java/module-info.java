module md.ceiti.retailmusic {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens md.ceiti.retailmusic to javafx.fxml;
    exports md.ceiti.retailmusic;
}