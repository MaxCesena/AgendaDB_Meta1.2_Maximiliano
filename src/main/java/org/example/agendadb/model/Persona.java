package org.example.agendadb.model;

import javafx.beans.property.*;

public class Persona {
    private final IntegerProperty id;
    private final StringProperty nombre;
    private final StringProperty direcciones;
    private final StringProperty telefonos;

    public Persona(int id, String nombre, String direcciones, String telefonos) {
        this.id = new SimpleIntegerProperty(id);
        this.nombre = new SimpleStringProperty(nombre);
        this.direcciones = new SimpleStringProperty(direcciones);
        this.telefonos = new SimpleStringProperty(telefonos);
    }

    public int getId() { return id.get(); }
    public String getNombre() { return nombre.get(); }
    public String getDirecciones() { return direcciones.get(); }
    public String getTelefonos() { return telefonos.get(); }

    public IntegerProperty idProperty() { return id; }
    public StringProperty nombreProperty() { return nombre; }
    public StringProperty direccionesProperty() { return direcciones; }
    public StringProperty telefonosProperty() { return telefonos; }
}
