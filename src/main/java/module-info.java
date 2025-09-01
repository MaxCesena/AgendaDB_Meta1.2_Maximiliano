module org.example.agendadb {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.mariadb.jdbc;



    opens org.example.agendadb to javafx.fxml;
    exports org.example.agendadb;
    exports org.example.agendadb.config;
    opens org.example.agendadb.config to javafx.fxml;
    exports org.example.agendadb.dao;
    opens org.example.agendadb.dao to javafx.fxml;
    exports org.example.agendadb.model;
    opens org.example.agendadb.model to javafx.fxml;
}