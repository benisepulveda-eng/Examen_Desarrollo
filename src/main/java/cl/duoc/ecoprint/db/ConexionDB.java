package cl.duoc.ecoprint.db;


import cl.duoc.ecoprint.exception.PersistenciaException;


import java.sql.Connection;

import java.sql.DriverManager;

import java.sql.SQLException;


public class ConexionDB {


    private static final String URL = "jdbc:mysql://127.0.0.1:3306/eco_print" + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Santiago";

    private static final String USER = "alumno_java";

    private static final String PASSWORD = "hikari1348.";


    public static Connection obtenerConexion() throws PersistenciaException {

        try {

            return DriverManager.getConnection(URL, USER, PASSWORD);

        } catch (SQLException e) {

            e.printStackTrace();

            throw new PersistenciaException(

                    "No se pudo conectar a la base de datos eco_print.\nDetalle: " + e.getMessage(), e

            );

        }

    }

}