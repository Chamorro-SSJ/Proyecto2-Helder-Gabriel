
package model.DataBase;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import static model.DataBase.Conexion.conectar;
import pojo.Carreras;

/**
 * Clase encargada de gestionar las operaciones CRUD
 * de las carreras universitarias registradas en el
 * Sistema de Beneficios Complementarios de la UTN.
 *
 * Permite insertar, modificar, eliminar, consultar
 * y filtrar carreras mediante la base de datos MySQL.
 *
 * Forma parte del modelo de la arquitectura MVC.
 *
 * @author Helder Chamorro y Gabriel
 * @version 1.0
 */
public class CarrerasModel {

    /**
     * Inserta una nueva carrera universitaria
     * en la base de datos.
     *
     * @param car Objeto Carreras que contiene el nombre
     * y grado académico de la carrera.
     * @return true si la carrera fue registrada
     * correctamente, false si ocurrió un error.
     */
    public boolean insertarCarrera(Carreras car) {

        String sql = "INSERT INTO carreras "
                + "(nomCarrera, grado) VALUES (?, ?)";

        try (Connection bd = conectar();
                PreparedStatement pst = bd.prepareStatement(sql)) {

            pst.setString(1, car.getNomCarrera());
            pst.setString(2, car.getGrado());

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(null,
                    "Error al insertar carrera: "
                    + e.getMessage());

            return false;
        }
    }

    /**
     * Elimina una carrera universitaria de la base
     * de datos mediante su identificador.
     *
     * La base de datos impide eliminar carreras
     * que se encuentren relacionadas con estudiantes.
     *
     * @param idCarrera Identificador de la carrera
     * que se desea eliminar.
     * @return true si la carrera fue eliminada
     * correctamente, false si ocurrió un error.
     */
    public boolean eliminarCarrera(int idCarrera) {

        String sql = "DELETE FROM carreras "
                + "WHERE idCarrera = ?";

        try (Connection bd = conectar();
                PreparedStatement pst = bd.prepareStatement(sql)) {

            pst.setInt(1, idCarrera);

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(null,
                    "Error al eliminar carrera: "
                    + e.getMessage());

            return false;
        }
    }

    /**
     * Consulta todas las carreras universitarias
     * registradas en la base de datos.
     *
     * Los registros se almacenan en un modelo de tabla
     * para mostrarlos en la interfaz gráfica.
     *
     * @return DefaultTableModel que contiene las
     * carreras universitarias registradas.
     */
    public DefaultTableModel mostrarCarreras() {

        String[] titulos = {
            "ID Carrera", "Nombre Carrera", "Grado"
        };

        DefaultTableModel modelo =
                new DefaultTableModel(null, titulos) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        String sql = "SELECT * FROM carreras";

        try (Connection bd = conectar();
                PreparedStatement pst = bd.prepareStatement(sql);
                ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {

                Object[] registro = new Object[3];

                registro[0] = rs.getInt("idCarrera");
                registro[1] = rs.getString("nomCarrera");
                registro[2] = rs.getString("grado");

                modelo.addRow(registro);
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(null,
                    "Error al mostrar carreras: "
                    + e.getMessage());
        }

        return modelo;
    }

    /**
     * Filtra las carreras universitarias registradas
     * según el texto ingresado por el usuario.
     *
     * Permite realizar búsquedas por identificador,
     * nombre de carrera o grado académico.
     *
     * @param txtBusca Texto utilizado como criterio
     * de búsqueda.
     * @return DefaultTableModel con las carreras
     * que coinciden con el criterio de búsqueda.
     */
    public DefaultTableModel filtrarCarreras(String txtBusca) {

        String[] titulos = {
            "ID Carrera", "Nombre Carrera", "Grado"
        };

        DefaultTableModel modelo =
                new DefaultTableModel(null, titulos) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        String sql = "SELECT * FROM carreras "
                + "WHERE idCarrera LIKE ? "
                + "OR nomCarrera LIKE ? "
                + "OR grado LIKE ?";

        try (Connection bd = conectar();
                PreparedStatement pst = bd.prepareStatement(sql)) {

            pst.setString(1, "%" + txtBusca + "%");
            pst.setString(2, "%" + txtBusca + "%");
            pst.setString(3, "%" + txtBusca + "%");

            try (ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {

                    Object[] registro = new Object[3];

                    registro[0] = rs.getInt("idCarrera");
                    registro[1] = rs.getString("nomCarrera");
                    registro[2] = rs.getString("grado");

                    modelo.addRow(registro);
                }
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(null,
                    "Error al filtrar carreras: "
                    + e.getMessage());
        }

        return modelo;
    }

    /**
     * Modifica la información de una carrera
     * universitaria existente en la base de datos.
     *
     * Utiliza el identificador de la carrera para
     * localizar el registro que será actualizado.
     *
     * @param car Objeto Carreras que contiene el
     * identificador y los datos actualizados.
     * @return true si la carrera fue modificada
     * correctamente, false si ocurrió un error.
     */
    public boolean modificarCarrera(Carreras car) {

        String sql = "UPDATE carreras "
                + "SET nomCarrera = ?, grado = ? "
                + "WHERE idCarrera = ?";

        try (Connection bd = conectar();
                PreparedStatement pst = bd.prepareStatement(sql)) {

            pst.setString(1, car.getNomCarrera());
            pst.setString(2, car.getGrado());
            pst.setInt(3, car.getIdCarrera());

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(null,
                    "Error al modificar carrera: "
                    + e.getMessage());

            return false;
        }
    }
}
