package org.example.agendadb;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.*;


public class HelloController {
    @FXML private Label welcomeText;

    @FXML private TextField txtNombre;
    @FXML private TextField txtDireccion;

    @FXML private TableView<Persona> tablaPersonas;
    @FXML private TableColumn<Persona, Integer> colId;
    @FXML private TableColumn<Persona, String> colNombre;
    @FXML private TableColumn<Persona, String> colDirecciones;
    @FXML private TableColumn<Persona, String> colTelefonos;
    @FXML private TextField txtTelefono;



    private static final String URL = "jdbc:mariadb://localhost:3307/agenda";
    private static final String USER = "usuario1";
    private static final String PASSWORD = "superpassword";

    private ObservableList<Persona> listaPersonas = FXCollections.observableArrayList();

    @FXML
    protected void onHelloButtonClick() {
        welcomeText.setText("Welcome to JavaFX Application!");
    }

    // === MÉTODO PARA AGREGAR PERSONA ===
    @FXML
    private void agregarPersona() {
        String nombre = txtNombre.getText();
        String direccion = txtDireccion.getText();
        String telefono = txtTelefono.getText();

        if (nombre.isEmpty()) {
            mostrarAlerta("Error", "El nombre no puede estar vacío", Alert.AlertType.ERROR);
            return;
        }



        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmtPersona = conn.prepareStatement(sqlPersona, Statement.RETURN_GENERATED_KEYS);
             PreparedStatement stmtTelefono = conn.prepareStatement(sqlTelefono);
             PreparedStatement stmtDireccion = conn.prepareStatement(sqlDireccion, Statement.RETURN_GENERATED_KEYS);
             PreparedStatement stmtPersonaDireccion = conn.prepareStatement(sqlPersonaDireccion)) {

            conn.setAutoCommit(false); //


            stmtPersona.setString(1, nombre);
            stmtPersona.executeUpdate();

            ResultSet rsPersona = stmtPersona.getGeneratedKeys();
            int personaId = 0;
            if (rsPersona.next()) personaId = rsPersona.getInt(1);


            int direccionId = 0;
            if (!direccion.isEmpty()) {
                stmtDireccion.setString(1, direccion);
                stmtDireccion.executeUpdate();

                ResultSet rsDir = stmtDireccion.getGeneratedKeys();
                if (rsDir.next()) direccionId = rsDir.getInt(1);


                stmtPersonaDireccion.setInt(1, personaId);
                stmtPersonaDireccion.setInt(2, direccionId);
                stmtPersonaDireccion.executeUpdate();
            }


            if (!telefono.isEmpty()) {
                stmtTelefono.setInt(1, personaId);
                stmtTelefono.setString(2, telefono);
                stmtTelefono.executeUpdate();
            }

            conn.commit();
            mostrarAlerta("Éxito", "Persona agregada correctamente", Alert.AlertType.INFORMATION);

            txtNombre.clear();
            txtDireccion.clear();
            txtTelefono.clear();
            cargarPersonas();

        } catch (SQLException e) {
            mostrarAlerta("Error DB", e.getMessage(), Alert.AlertType.ERROR);
        }
    }




    @FXML
    private void cargarPersonas() {
        listaPersonas.clear();

        String sql = "SELECT p.id, p.nombre, " +
                "GROUP_CONCAT(DISTINCT d.calle SEPARATOR ', ') AS direcciones, " +
                "GROUP_CONCAT(DISTINCT t.telefono SEPARATOR ', ') AS telefonos " +
                "FROM Personas p " +
                "LEFT JOIN Persona_Direccion pd ON p.id = pd.personaId " +
                "LEFT JOIN Direcciones d ON pd.direccionId = d.id_direccion " +
                "LEFT JOIN Telefonos t ON p.id = t.personaId\n" +
                "GROUP BY p.id, p.nombre";


        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String nombre = rs.getString("nombre");
                String direcciones = rs.getString("direcciones");
                if (direcciones == null) direcciones = "";
                String telefonos = rs.getString("telefonos");
                if (telefonos == null) telefonos = "";

                listaPersonas.add(new Persona(id, nombre, direcciones, telefonos));
            }

            tablaPersonas.setItems(listaPersonas);

        } catch (SQLException e) {
            mostrarAlerta("Error DB", e.getMessage(), Alert.AlertType.ERROR);
        }
    }



    // === INICIALIZACIÓN DE TABLA ===
    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colDirecciones.setCellValueFactory(new PropertyValueFactory<>("direccion"));
        colTelefonos.setCellValueFactory(new PropertyValueFactory<>("telefonos"));
        colDirecciones.setCellValueFactory(new PropertyValueFactory<>("direcciones"));


        cargarPersonas();
    }

    // === MÉTODO AUXILIAR PARA ALERTAS ===
    private void mostrarAlerta(String titulo, String mensaje, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    String sqlPersona = "INSERT INTO Personas(nombre) VALUES (?)";
    String sqlTelefono = "INSERT INTO Telefonos(personaId, telefono) VALUES (?, ?)";
    String sqlDireccion = "INSERT INTO Direcciones(calle) VALUES (?)";
    String sqlPersonaDireccion = "INSERT INTO Persona_Direccion(personaId, direccionId) VALUES (?, ?)";
}
