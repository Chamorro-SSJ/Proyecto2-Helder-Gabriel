
package model.DataBase;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import static model.DataBase.Conexion.conectar;
import pojo.Beneficios;

/**
 * Clase encargada de gestionar las operaciones CRUD
 * de los beneficios económicos registrados en el
 * Sistema de Beneficios Complementarios de la UTN.
 *
 * Permite insertar, modificar, eliminar, consultar
 * y filtrar beneficios mediante la base de datos MySQL.
 *
 * Forma parte del modelo de la arquitectura MVC.
 *
 * @author Helder Chamorro y Gabriel
 * @version 1.0
 */
public class BeneficiosModel {

    /**
     * Inserta un nuevo beneficio económico
     * en la base de datos.
     *
     * @param ben Objeto Beneficios que contiene el
     * nombre, descripción y monto del beneficio.
     * @return true si el beneficio fue registrado
     * correctamente, false si ocurrió un error.
     */
    public boolean insertarBeneficio(Beneficios ben) {

        String sql = "INSERT INTO beneficios "
                + "(nomBeneficio, descripcion, montoBeneficio) "
                + "VALUES (?, ?, ?)";

        try (Connection bd = conectar();
                PreparedStatement pst = bd.prepareStatement(sql)) {

            pst.setString(1, ben.getNomBeneficio());
            pst.setString(2, ben.getDescripcion());
            pst.setBigDecimal(3, ben.getMontoBeneficio());

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(null,
                    "Error al insertar beneficio: "
                    + e.getMessage());

            return false;
        }
    }

    /**
     * Elimina un beneficio económico de la base
     * de datos mediante su identificador.
     *
     * La base de datos impide eliminar beneficios
     * que se encuentren asignados a estudiantes.
     *
     * @param idBeneficio Identificador del beneficio
     * que se desea eliminar.
     * @return true si el beneficio fue eliminado
     * correctamente, false si ocurrió un error.
     */
    public boolean eliminarBeneficio(int idBeneficio) {

        String sql = "DELETE FROM beneficios "
                + "WHERE idBeneficio = ?";

        try (Connection bd = conectar();
                PreparedStatement pst = bd.prepareStatement(sql)) {

            pst.setInt(1, idBeneficio);

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(null,
                    "Error al eliminar beneficio: "
                    + e.getMessage());

            return false;
        }
    }

    /**
     * Consulta todos los beneficios económicos
     * registrados en la base de datos.
     *
     * Los registros se almacenan en un modelo de
     * tabla no editable para mostrarlos en la
     * interfaz gráfica.
     *
     * @return DefaultTableModel que contiene todos
     * los beneficios económicos registrados.
     */
    public DefaultTableModel mostrarBeneficios() {

        String[] titulos = {
            "ID Beneficio", "Nombre Beneficio",
            "Descripción", "Monto"
        };

        DefaultTableModel modelo =
                new DefaultTableModel(null, titulos) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        String sql = "SELECT * FROM beneficios";

        try (Connection bd = conectar();
                PreparedStatement pst = bd.prepareStatement(sql);
                ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {

                Object[] registro = new Object[4];

                registro[0] = rs.getInt("idBeneficio");
                registro[1] = rs.getString("nomBeneficio");
                registro[2] = rs.getString("descripcion");
                registro[3] = rs.getBigDecimal("montoBeneficio");

                modelo.addRow(registro);
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(null,
                    "Error al mostrar beneficios: "
                    + e.getMessage());
        }

        return modelo;
    }

    /**
     * Filtra los beneficios económicos registrados
     * según el texto ingresado por el usuario.
     *
     * Permite realizar búsquedas por identificador,
     * nombre, descripción o monto del beneficio.
     *
     * @param txtBusca Texto utilizado como criterio
     * de búsqueda.
     * @return DefaultTableModel con los beneficios
     * que coinciden con el criterio de búsqueda.
     */
    public DefaultTableModel filtrarBeneficios(String txtBusca) {

        String[] titulos = {
            "ID Beneficio", "Nombre Beneficio",
            "Descripción", "Monto"
        };

        DefaultTableModel modelo =
                new DefaultTableModel(null, titulos) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        String sql = "SELECT * FROM beneficios "
                + "WHERE idBeneficio LIKE ? "
                + "OR nomBeneficio LIKE ? "
                + "OR descripcion LIKE ? "
                + "OR montoBeneficio LIKE ?";

        try (Connection bd = conectar();
                PreparedStatement pst = bd.prepareStatement(sql)) {

            pst.setString(1, "%" + txtBusca + "%");
            pst.setString(2, "%" + txtBusca + "%");
            pst.setString(3, "%" + txtBusca + "%");
            pst.setString(4, "%" + txtBusca + "%");

            try (ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {

                    Object[] registro = new Object[4];

                    registro[0] = rs.getInt("idBeneficio");
                    registro[1] = rs.getString("nomBeneficio");
                    registro[2] = rs.getString("descripcion");
                    registro[3] = rs.getBigDecimal("montoBeneficio");

                    modelo.addRow(registro);
                }
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(null,
                    "Error al filtrar beneficios: "
                    + e.getMessage());
        }

        return modelo;
    }

    /**
     * Modifica la información de un beneficio
     * económico existente en la base de datos.
     *
     * Utiliza el identificador del beneficio para
     * localizar el registro que será actualizado.
     *
     * @param ben Objeto Beneficios que contiene el
     * identificador y los datos actualizados.
     * @return true si el beneficio fue modificado
     * correctamente, false si ocurrió un error.
     */
    public boolean modificarBeneficio(Beneficios ben) {

        String sql = "UPDATE beneficios "
                + "SET nomBeneficio = ?, descripcion = ?, "
                + "montoBeneficio = ? "
                + "WHERE idBeneficio = ?";

        try (Connection bd = conectar();
                PreparedStatement pst = bd.prepareStatement(sql)) {

            pst.setString(1, ben.getNomBeneficio());
            pst.setString(2, ben.getDescripcion());
            pst.setBigDecimal(3, ben.getMontoBeneficio());
            pst.setInt(4, ben.getIdBeneficio());

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(null,
                    "Error al modificar beneficio: "
                    + e.getMessage());

            return false;
        }
    }
}
