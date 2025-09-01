package org.example.agendadb;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.example.agendadb.dao.IPersonaDAO;
import org.example.agendadb.dao.PersonaDAO;
import org.example.agendadb.model.Persona;

public class HelloController {
    @FXML private Label welcomeText;
    @FXML private TextField txtNombre;
    @FXML private TextField txtDireccion;
    @FXML private TextField txtTelefono;
    @FXML private TableView<Persona> tablaPersonas;
    @FXML private TableColumn<Persona, Integer> colId;
    @FXML private TableColumn<Persona, String> colNombre;
    @FXML private TableColumn<Persona, String> colDirecciones;
    @FXML private TableColumn<Persona, String> colTelefonos;

    private final IPersonaDAO personaDAO = new PersonaDAO();
    private final ObservableList<Persona> listaPersonas = FXCollections.observableArrayList();

    @FXML
    private void agregarPersona() {
        String nombre = txtNombre.getText();
        String direccion = txtDireccion.getText();
        String telefono = txtTelefono.getText();

        if (nombre.isEmpty()) {
            mostrarAlerta("Error", "El nombre no puede estar vacío", Alert.AlertType.ERROR);
            return;
        }

        try {
            personaDAO.agregarPersona(new Persona(0, nombre, "", ""), direccion, telefono);
            mostrarAlerta("Éxito", "Persona agregada correctamente", Alert.AlertType.INFORMATION);
            txtNombre.clear();
            txtDireccion.clear();
            txtTelefono.clear();
            cargarPersonas();
        } catch (Exception e) {
            mostrarAlerta("Error DB", e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void cargarPersonas() {
        listaPersonas.clear();
        try {
            listaPersonas.addAll(personaDAO.obtenerPersonas());
            tablaPersonas.setItems(listaPersonas);
        } catch (Exception e) {
            mostrarAlerta("Error DB", e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colDirecciones.setCellValueFactory(new PropertyValueFactory<>("direcciones"));
        colTelefonos.setCellValueFactory(new PropertyValueFactory<>("telefonos"));
        cargarPersonas();
    }

    private void mostrarAlerta(String titulo, String mensaje, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
