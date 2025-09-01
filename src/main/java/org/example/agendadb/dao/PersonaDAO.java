package org.example.agendadb.dao;

import org.example.agendadb.config.DatabaseConnection;
import org.example.agendadb.model.Persona;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PersonaDAO implements IPersonaDAO {

    private final String sqlPersona = "INSERT INTO Personas(nombre) VALUES (?)";
    private final String sqlTelefono = "INSERT INTO Telefonos(personaId, telefono) VALUES (?, ?)";
    private final String sqlDireccion = "INSERT INTO Direcciones(calle) VALUES (?)";
    private final String sqlPersonaDireccion = "INSERT INTO Persona_Direccion(personaId, direccionId) VALUES (?, ?)";

    @Override
    public void agregarPersona(Persona persona, String direccion, String telefono) throws Exception {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmtPersona = conn.prepareStatement(sqlPersona, Statement.RETURN_GENERATED_KEYS);
             PreparedStatement stmtTelefono = conn.prepareStatement(sqlTelefono);
             PreparedStatement stmtDireccion = conn.prepareStatement(sqlDireccion, Statement.RETURN_GENERATED_KEYS);
             PreparedStatement stmtPersonaDireccion = conn.prepareStatement(sqlPersonaDireccion)) {

            conn.setAutoCommit(false);

            stmtPersona.setString(1, persona.getNombre());
            stmtPersona.executeUpdate();

            ResultSet rsPersona = stmtPersona.getGeneratedKeys();
            int personaId = 0;
            if (rsPersona.next()) personaId = rsPersona.getInt(1);

            int direccionId = 0;
            if (direccion != null && !direccion.isEmpty()) {
                stmtDireccion.setString(1, direccion);
                stmtDireccion.executeUpdate();
                ResultSet rsDir = stmtDireccion.getGeneratedKeys();
                if (rsDir.next()) direccionId = rsDir.getInt(1);

                stmtPersonaDireccion.setInt(1, personaId);
                stmtPersonaDireccion.setInt(2, direccionId);
                stmtPersonaDireccion.executeUpdate();
            }

            if (telefono != null && !telefono.isEmpty()) {
                stmtTelefono.setInt(1, personaId);
                stmtTelefono.setString(2, telefono);
                stmtTelefono.executeUpdate();
            }

            conn.commit();
        }
    }

    @Override
    public List<Persona> obtenerPersonas() throws Exception {
        List<Persona> personas = new ArrayList<>();
        String sql = "SELECT p.id, p.nombre, " +
                "GROUP_CONCAT(DISTINCT d.calle SEPARATOR ', ') AS direcciones, " +
                "GROUP_CONCAT(DISTINCT t.telefono SEPARATOR ', ') AS telefonos " +
                "FROM Personas p " +
                "LEFT JOIN Persona_Direccion pd ON p.id = pd.personaId " +
                "LEFT JOIN Direcciones d ON pd.direccionId = d.id_direccion " +
                "LEFT JOIN Telefonos t ON p.id = t.personaId " +
                "GROUP BY p.id, p.nombre";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String nombre = rs.getString("nombre");
                String direcciones = rs.getString("direcciones");
                if (direcciones == null) direcciones = "";
                String telefonos = rs.getString("telefonos");
                if (telefonos == null) telefonos = "";

                personas.add(new Persona(id, nombre, direcciones, telefonos));
            }
        }
        return personas;
    }
}
