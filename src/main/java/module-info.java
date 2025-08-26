module org.example.agendadb {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.mariadb.jdbc;



    opens org.example.agendadb to javafx.fxml;
    exports org.example.agendadb;
}