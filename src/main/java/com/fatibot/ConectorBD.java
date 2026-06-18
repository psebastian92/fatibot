package com.fatibot;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConectorBD {

    private static final String URL      = "jdbc:mysql://localhost:3306/fatima?useSSL=false&serverTimezone=America/Argentina/Buenos_Aires";
   // private static final String USUARIO  = "root";
   // private static final String PASSWORD = "";
    private static final String USUARIO  = "proyectos";
    private static final String PASSWORD = "Fatima5totc";
    public static Connection obtenerConexion() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver MySQL no encontrado", e);
        }
        return DriverManager.getConnection(URL, USUARIO, PASSWORD);
    }
}