package com.fatibot;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.json.JSONArray;
import org.json.JSONObject;

@WebServlet("/chat")
public class ChatServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        // Leer JSON del body
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = request.getReader().readLine()) != null) {
            sb.append(line);
        }

        String mensaje = "";
        JSONArray historial = null;
        try {
            JSONObject jsonReq = new JSONObject(sb.toString());
            mensaje = jsonReq.optString("mensaje", "").trim();
            historial = jsonReq.optJSONArray("historial");
        } catch (Exception e) {
            out.print("{\"respuesta\": \"Error al procesar la solicitud.\"}");
            return;
        }

        if (mensaje.isEmpty()) {
            out.print("{\"respuesta\": \"Por favor escribí tu pregunta.\"}");
            return;
        }

        // 1. Consultar la BD y armar el contexto
        String contexto = obtenerContextoBD();

        // 2. Llamar a la IA (Groq con fallback a Mistral)
        String respuesta = AIClient.consultar(contexto, mensaje, historial);

        // 3. Devolver JSON al frontend
        JSONObject json = new JSONObject();
        json.put("respuesta", respuesta);
        out.print(json.toString());
    }

    // ----------------------------------------------------------
    // Consulta la BD y arma un texto de contexto COMPACTO
    // ----------------------------------------------------------
    private String obtenerContextoBD() {
        StringBuilder ctx = new StringBuilder();
        ctx.append("Eres Fati, asistente del Instituto Técnico Ntra. Sra. de Fátima, Villa Soldati, Buenos Aires. ")
           .append("Respondés amable y conciso en español argentino. ")
           .append("Solo respondés sobre info del instituto. ")
           .append("Usá el historial para inferir contexto. SIN pedir aclaraciones si podés inferirlo. ")
           .append("Nombres exactos, sin abreviar.\n\n");
        ctx.append("Cuando menciones nombres de personas, materias, horarios o aulas, usalos en negrita con **texto**. El resto de la respuesta en texto plano sin formato.\n\n");
        ctx.append("CRÍTICO: Solo respondés con información que esté explícitamente en los datos que te doy. Si no hay datos disponibles o la sección de datos está vacía, decís 'Lo siento, no puedo acceder a la información en este momento' y NO inventás nada.\n\n");
     
        try (Connection con = ConectorBD.obtenerConexion()) {

            // Materias TC agrupadas por materia
            ctx.append("=MATERIAS TC=\n");
            String sql =
                "SELECT m.id, m.nombre, m.anio, m.es_taller, " +
                "       GROUP_CONCAT(DISTINCT CONCAT(p.nombre,' ',p.apellido) ORDER BY p.apellido SEPARATOR '/') AS profesores, " +
                "       GROUP_CONCAT(CONCAT(hm.dia,' ',TIME_FORMAT(hm.hora_inicio,'%H:%i'),'-',TIME_FORMAT(hm.hora_fin,'%H:%i'),' ',hm.aula) ORDER BY hm.dia SEPARATOR ' | ') AS horarios " +
                "FROM materias m " +
                "LEFT JOIN materia_profesor mp ON mp.materia_id = m.id " +
                "LEFT JOIN profesores p ON p.id = mp.profesor_id " +
                "LEFT JOIN horarios_materias hm ON hm.materia_id = m.id " +
                "JOIN especialidades e ON e.id = m.especialidad_id " +
                "WHERE e.codigo = 'TC' " +
                "GROUP BY m.id, m.nombre, m.anio, m.es_taller " +
                "ORDER BY m.anio, m.nombre";

            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                ctx.append("[").append(rs.getInt("anio")).append("toTC")
                   .append(rs.getBoolean("es_taller") ? "-Taller" : "").append("] ")
                   .append(rs.getString("nombre")).append(" | ")
                   .append("Prof: ").append(rs.getString("profesores") != null ? rs.getString("profesores") : "Sin asignar").append(" | ")
                   .append(rs.getString("horarios") != null ? rs.getString("horarios") : "Sin horario")
                   .append("\n");
            }
            rs.close();
            ps.close();

            // Alumnos compactos por curso
            ctx.append("\n=ALUMNOS TC=\n");
            String sqlAlumnos =
                "SELECT c.nombre_display AS curso, " +
                "       GROUP_CONCAT(CONCAT(a.apellido,', ',a.nombre) ORDER BY a.apellido SEPARATOR ' / ') AS alumnos " +
                "FROM alumnos a " +
                "JOIN cursos c ON c.id = a.curso_id " +
                "JOIN especialidades e ON e.id = c.especialidad_id " +
                "WHERE e.codigo = 'TC' AND a.activo = TRUE " +
                "GROUP BY c.id, c.nombre_display " +
                "ORDER BY c.anio";

            PreparedStatement psA = con.prepareStatement(sqlAlumnos);
            ResultSet rsA = psA.executeQuery();

            while (rsA.next()) {
                ctx.append("[").append(rsA.getString("curso")).append("] ")
                   .append(rsA.getString("alumnos"))
                   .append("\n");
            }
            rsA.close();
            psA.close();

        } catch (SQLException e) {
            ctx.append("[Error BD: ").append(e.getMessage()).append("]\n");
        }

        return ctx.toString();
    }
}