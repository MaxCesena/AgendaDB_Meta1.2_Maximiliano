package org.example.agendadb;

import org.example.agendadb.dao.IPersonaDAO;
import org.example.agendadb.dao.PersonaDAO;
import org.example.agendadb.model.Persona;

public class AppMain {
    public static void main(String[] args) {
        try {
            IPersonaDAO dao = new PersonaDAO();
            System.out.println("=== LISTADO DE PERSONAS ===");
            for (Persona p : dao.obtenerPersonas()) {
                System.out.println("ID: " + p.getId() + ", Nombre: " + p.getNombre() +
                        ", Direcciones: " + p.getDirecciones() +
                        ", Teléfonos: " + p.getTelefonos());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
