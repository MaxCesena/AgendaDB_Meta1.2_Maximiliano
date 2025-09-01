package org.example.agendadb.dao;

import org.example.agendadb.model.Persona;
import java.util.List;

public interface IPersonaDAO {
    void agregarPersona(Persona persona, String direccion, String telefono) throws Exception;
    List<Persona> obtenerPersonas() throws Exception;
}
