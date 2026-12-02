
package model.DataBase;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import static model.DataBase.Conexion.conectar;
import pojo.BeneficiosEstudiantes;

/**
 * Clase encargada de gestionar las asignaciones de
 * beneficios económicos a los estudiantes de la
 * Universidad Técnica Nacional.
 *
 * Permite asignar, quitar y consultar los beneficios
 * disponibles y asignados a cada estudiante mediante
 * la base de datos MySQL.
 *
 * Forma parte del modelo de la arquitectura MVC.
 *
 * @author Helder Chamorro y Gabriel
 * @version 1.0
 */
public class BeneficiosEstudiantesModel {

    /**
     * Registra la asignación de un beneficio económico
     * a un estudiante en la base de datos.
     *
     * La restricción de unicidad de la base de datos
     * impide asignar el mismo beneficio más de una vez
     * al mismo estudiante.
     *
     * @param ben Objeto BeneficiosEstudiantes que contiene
     * la cédula del estudiante y el identificador del beneficio.
     * @return true si el beneficio fue asignado correctamente,
     * false si ocurrió un error.
     */
    public boolean asignarBeneficio(BeneficiosEstudiantes ben) {

        String sql = "INSERT INTO beneficiosestudiantes "
                + "(cedula, idBeneficio) VALUES (?, ?)";

        try (Connection bd = conectar();
                PreparedStatement pst = bd.prepareStatement(sql)) {

            pst.setString(1, ben.getCedula());
            pst.setInt(2, ben.getIdBeneficio());

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {

            System.err.println("Error al asignar beneficio: "
                    + e.getMessage());

            return false;
        }
    }

    /**
     * Elimina la asignación de un beneficio económico
     * correspondiente a un estudiante.
     *
     * Utiliza el identificador de la asignación y la
     * cédula del estudiante para localizar el registro.
     *
     * @param idBeneficioEstud Identificador de la asignación
     * que se desea eliminar.
     * @param cedula Número de identificación del estudiante.
     * @return true si la asignación fue eliminada correctamente,
     * false si ocurrió un error.
     */
    public boolean quitarBeneficio(int idBeneficioEstud,
            String cedula) {

        String sql = "DELETE FROM beneficiosestudiantes "
                + "WHERE idBeneficioEstud = ? AND cedula = ?";

        try (Connection bd = conectar();
                PreparedStatement pst = bd.prepareStatement(sql)) {

            pst.setInt(1, idBeneficioEstud);
            pst.setString(2, cedula);

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {

            System.err.println("Error al quitar beneficio: "
                    + e.getMessage());

            return false;
        }
    }

    /**
     * Consulta todos los estudiantes registrados
     * en la base de datos.
     *
     * Relaciona las tablas estudiante y persona para
     * obtener la cédula, carnet y nombre completo
     * de cada estudiante.
     *
     * @return DefaultTableModel con los estudiantes
     * disponibles para la asignación de beneficios.
     */
    public DefaultTableModel mostrarEstudiantes() {

        String[] titulos = {
            "Cédula", "Carnet", "Nombre"
        };

        String sql = "SELECT p.cedula, e.carnet, p.nombre "
                + "FROM estudiante e "
                + "INNER JOIN persona p "
                + "ON e.cedula = p.cedula "
                + "ORDER BY p.nombre";

        return consultar(sql, titulos, null);
    }

    /**
     * Consulta los beneficios económicos disponibles
     * para un estudiante determinado.
     *
     * Utiliza la instrucción NOT EXISTS para excluir
     * los beneficios que ya se encuentran asignados
     * al estudiante seleccionado.
     *
     * @param cedula Número de identificación del estudiante.
     * @return DefaultTableModel con los beneficios que
     * todavía no han sido asignados al estudiante.
     */
    public DefaultTableModel mostrarDisponibles(String cedula) {

        String[] titulos = {
            "ID Beneficio", "Beneficio", "Monto"
        };

        String sql = "SELECT b.idBeneficio, "
                + "b.nomBeneficio, b.montoBeneficio "
                + "FROM beneficios b "
                + "WHERE NOT EXISTS ("
                + "SELECT 1 FROM beneficiosestudiantes be "
                + "WHERE be.idBeneficio = b.idBeneficio "
                + "AND be.cedula = ?) "
                + "ORDER BY b.nomBeneficio";

        return consultar(sql, titulos, cedula);
    }

    /**
     * Consulta los beneficios económicos que tiene
     * asignados un estudiante.
     *
     * Relaciona las tablas beneficiosestudiantes y
     * beneficios para obtener los identificadores,
     * nombres y montos correspondientes.
     *
     * @param cedula Número de identificación del estudiante.
     * @return DefaultTableModel con los beneficios
     * asignados al estudiante seleccionado.
     */
    public DefaultTableModel mostrarAsignados(String cedula) {

        String[] titulos = {
            "ID Asignación", "ID Beneficio",
            "Beneficio", "Monto"
        };

        String sql = "SELECT be.idBeneficioEstud, "
                + "b.idBeneficio, b.nomBeneficio, "
                + "b.montoBeneficio "
                + "FROM beneficiosestudiantes be "
                + "INNER JOIN beneficios b "
                + "ON be.idBeneficio = b.idBeneficio "
                + "WHERE be.cedula = ? "
                + "ORDER BY b.nomBeneficio";

        return consultar(sql, titulos, cedula);
    }

    /**
     * Ejecuta una consulta SQL y construye el modelo
     * de tabla correspondiente a sus resultados.
     *
     * Permite reutilizar el código de consulta para
     * mostrar estudiantes, beneficios disponibles
     * y beneficios asignados.
     *
     * Genera un modelo de tabla no editable para
     * impedir la modificación directa de los registros
     * desde la interfaz gráfica.
     *
     * @param sql Instrucción SQL que será ejecutada.
     * @param titulos Arreglo con los nombres de las columnas.
     * @param cedula Número de identificación del estudiante
     * o null cuando la consulta no requiere parámetros.
     * @return DefaultTableModel con los resultados obtenidos
     * de la base de datos.
     */
    private DefaultTableModel consultar(String sql,
            String[] titulos, String cedula) {

        DefaultTableModel modelo =
                new DefaultTableModel(null, titulos) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        try (Connection bd = conectar();
                PreparedStatement pst = bd.prepareStatement(sql)) {

            if (cedula != null) {
                pst.setString(1, cedula);
            }

            try (ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {

                    Object[] registro =
                            new Object[titulos.length];

                    for (int i = 0; i < titulos.length; i++) {

                        registro[i] = rs.getObject(i + 1);
                    }

                    modelo.addRow(registro);
                }
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(null,
                    "Error al consultar beneficios: "
                    + e.getMessage());
        }

        return modelo;
    }
}
