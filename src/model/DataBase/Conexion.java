
package model.DataBase;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Clase encargada de establecer la conexión con la
 * base de datos MySQL del Sistema de Beneficios
 * Complementarios de la Universidad Técnica Nacional.
 *
 * Utiliza JDBC para permitir la comunicación entre
 * la aplicación Java y la base de datos.
 *
 * @author Helder Chamorro y Gabriel
 * @version 1.0
 */
public class Conexion {

    private static final String URL =
            "jdbc:mysql://127.0.0.1:3307/gestionbeneficiosutn";

    private static final String USER = "root";

    private static final String PASSWORD = "123456";

    /**
     * Establece una conexión con la base de datos
     * utilizando la dirección del servidor, el nombre
     * de usuario y la contraseña correspondiente.
     *
     * @return Objeto Connection que representa la
     * conexión establecida con la base de datos.
     *
     * @throws SQLException Si ocurre un error al
     * establecer la conexión con MySQL.
     */
    public static Connection conectar() throws SQLException {

        return DriverManager.getConnection(
                URL, USER, PASSWORD);
    }
}
