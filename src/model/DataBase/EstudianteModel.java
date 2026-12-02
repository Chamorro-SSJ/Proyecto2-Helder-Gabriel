
package model.DataBase;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.sql.Types;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import static model.DataBase.Conexion.conectar;
import pojo.Estudiante;
import pojo.Carreras;

/**
 * Clase encargada de gestionar las operaciones CRUD
 * de los estudiantes registrados en el Sistema de
 * Beneficios Complementarios de la UTN.
 *
 * Permite insertar, modificar, eliminar, consultar
 * y filtrar estudiantes mediante la base de datos MySQL.
 *
 * Utiliza transacciones para garantizar la integridad
 * de los registros de las tablas persona y estudiante.
 *
 * Forma parte del modelo de la arquitectura MVC.
 *
 * @author Helder Chamorro y Gabriel
 * @version 1.0
 */
public class EstudianteModel {

    /**
     * Registra un nuevo estudiante en la base de datos.
     *
     * Primero almacena los datos personales en la tabla
     * persona y posteriormente los datos académicos
     * en la tabla estudiante.
     *
     * Si ocurre un error, se cancela la transacción
     * para evitar registros incompletos.
     *
     * @param est Objeto Estudiante que contiene los
     * datos personales y académicos.
     * @return true si el estudiante fue registrado
     * correctamente, false si ocurrió un error.
     */
    public boolean insertarEstudiante(Estudiante est) {

        String sqlPersona = "INSERT INTO persona "
                + "(cedula, nombre, fechNac, direccion, "
                + "telefono, email) VALUES (?, ?, ?, ?, ?, ?)";

        String sqlEstudiante = "INSERT INTO estudiante "
                + "(carnet, cedula, fechIngreso, "
                + "fechEgreso, idCarrera) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection bd = conectar()) {

            bd.setAutoCommit(false);

            try (PreparedStatement pstPersona =
                    bd.prepareStatement(sqlPersona);
                    PreparedStatement pstEstudiante =
                    bd.prepareStatement(sqlEstudiante)) {

                pstPersona.setString(1, est.getCedula());
                pstPersona.setString(2, est.getNombre());

                pstPersona.setDate(3,
                        Date.valueOf(est.getFechNac()));

                pstPersona.setString(4, est.getDireccion());
                pstPersona.setString(5, est.getTelefono());
                pstPersona.setString(6, est.getEmail());

                pstPersona.executeUpdate();

                pstEstudiante.setString(1, est.getCarnet());
                pstEstudiante.setString(2, est.getCedula());

                pstEstudiante.setDate(3,
                        Date.valueOf(est.getFechIngreso()));

                if (est.getFechEgreso() == null) {

                    pstEstudiante.setNull(4, Types.DATE);

                } else {

                    pstEstudiante.setDate(4,
                            Date.valueOf(est.getFechEgreso()));
                }

                pstEstudiante.setInt(5, est.getIdCarrera());

                pstEstudiante.executeUpdate();

                bd.commit();

                return true;

            } catch (SQLException | RuntimeException e) {

                bd.rollback();

                JOptionPane.showMessageDialog(null,
                        "Error al insertar estudiante: "
                        + e.getMessage());

                return false;
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(null,
                    "Error de conexión: "
                    + e.getMessage());

            return false;
        }
    }

    /**
     * Modifica los datos personales y académicos
     * de un estudiante registrado.
     *
     * Actualiza las tablas persona y estudiante
     * mediante una transacción.
     *
     * Conserva la cédula y el carnet como identificadores
     * de los registros existentes.
     *
     * @param est Objeto Estudiante que contiene
     * la información actualizada.
     * @return true si el estudiante fue modificado
     * correctamente, false si ocurrió un error.
     */
    public boolean modificarEstudiante(Estudiante est) {

        String sqlPersona = "UPDATE persona SET "
                + "nombre = ?, fechNac = ?, direccion = ?, "
                + "telefono = ?, email = ? "
                + "WHERE cedula = ?";

        String sqlEstudiante = "UPDATE estudiante SET "
                + "fechIngreso = ?, fechEgreso = ?, "
                + "idCarrera = ? "
                + "WHERE carnet = ? AND cedula = ?";

        try (Connection bd = conectar()) {

            bd.setAutoCommit(false);

            try (PreparedStatement pstPersona =
                    bd.prepareStatement(sqlPersona);
                    PreparedStatement pstEstudiante =
                    bd.prepareStatement(sqlEstudiante)) {

                pstPersona.setString(1, est.getNombre());

                pstPersona.setDate(2,
                        Date.valueOf(est.getFechNac()));

                pstPersona.setString(3, est.getDireccion());
                pstPersona.setString(4, est.getTelefono());
                pstPersona.setString(5, est.getEmail());
                pstPersona.setString(6, est.getCedula());

                pstPersona.executeUpdate();

                pstEstudiante.setDate(1,
                        Date.valueOf(est.getFechIngreso()));

                if (est.getFechEgreso() == null) {

                    pstEstudiante.setNull(2, Types.DATE);

                } else {

                    pstEstudiante.setDate(2,
                            Date.valueOf(est.getFechEgreso()));
                }

                pstEstudiante.setInt(3, est.getIdCarrera());
                pstEstudiante.setString(4, est.getCarnet());
                pstEstudiante.setString(5, est.getCedula());

                pstEstudiante.executeUpdate();

                bd.commit();

                return true;

            } catch (SQLException | RuntimeException e) {

                bd.rollback();

                JOptionPane.showMessageDialog(null,
                        "Error al modificar estudiante: "
                        + e.getMessage());

                return false;
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(null,
                    "Error de conexión: "
                    + e.getMessage());

            return false;
        }
    }

    /**
     * Elimina un estudiante de la base de datos.
     *
     * Primero elimina el registro académico de la tabla
     * estudiante y posteriormente el registro personal
     * de la tabla persona.
     *
     * Las restricciones de integridad referencial impiden
     * eliminar estudiantes con beneficios asignados
     * o pagos mensuales asociados.
     *
     * @param carnet Número de carnet del estudiante.
     * @param cedula Número de identificación del estudiante.
     * @return true si el estudiante fue eliminado
     * correctamente, false si ocurrió un error.
     */
    public boolean eliminarEstudiante(String carnet,
            String cedula) {

        String sqlEstudiante = "DELETE FROM estudiante "
                + "WHERE carnet = ? AND cedula = ?";

        String sqlPersona = "DELETE FROM persona "
                + "WHERE cedula = ?";

        try (Connection bd = conectar()) {

            bd.setAutoCommit(false);

            try (PreparedStatement pstEstudiante =
                    bd.prepareStatement(sqlEstudiante);
                    PreparedStatement pstPersona =
                    bd.prepareStatement(sqlPersona)) {

                pstEstudiante.setString(1, carnet);
                pstEstudiante.setString(2, cedula);

                if (pstEstudiante.executeUpdate() == 0) {

                    bd.rollback();
                    return false;
                }

                pstPersona.setString(1, cedula);
                pstPersona.executeUpdate();

                bd.commit();

                return true;

            } catch (SQLException e) {

                bd.rollback();

                JOptionPane.showMessageDialog(null,
                        "Error al eliminar estudiante: "
                        + e.getMessage());

                return false;
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(null,
                    "Error de conexión: "
                    + e.getMessage());

            return false;
        }
    }

    /**
     * Consulta todos los estudiantes registrados
     * en la base de datos.
     *
     * Relaciona las tablas persona, estudiante y carreras
     * para obtener la información personal y académica.
     *
     * @return DefaultTableModel con todos los
     * estudiantes registrados.
     */
    public DefaultTableModel mostrarEstudiantes() {

        return consultarEstudiantes("");
    }

    /**
     * Filtra los estudiantes registrados según
     * el texto ingresado por el usuario.
     *
     * Permite realizar búsquedas por carnet, cédula,
     * nombre, correo electrónico y carrera.
     *
     * @param txtBusca Texto utilizado como criterio
     * de búsqueda.
     * @return DefaultTableModel con los estudiantes
     * que coinciden con el criterio de búsqueda.
     */
    public DefaultTableModel filtrarEstudiantes(
            String txtBusca) {

        return consultarEstudiantes(txtBusca);
    }

    /**
     * Ejecuta una consulta de estudiantes y construye
     * el modelo de tabla correspondiente.
     *
     * Mantiene el orden de las columnas utilizado
     * por el controlador de estudiantes.
     *
     * @param txtBusca Texto utilizado para filtrar
     * los registros.
     * @return Modelo de tabla no editable que contiene
     * los resultados de la consulta.
     */
    private DefaultTableModel consultarEstudiantes(
            String txtBusca) {

        String[] titulos = {
            "Carnet", "Cédula", "Nombre",
            "Fecha Nacimiento", "Dirección",
            "Teléfono", "Email", "Fecha Ingreso",
            "Fecha Egreso", "ID Carrera", "Carrera"
        };

        DefaultTableModel modelo =
                new DefaultTableModel(null, titulos) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        String sql = "SELECT e.carnet, p.cedula, p.nombre, "
                + "p.fechNac, p.direccion, p.telefono, "
                + "p.email, e.fechIngreso, e.fechEgreso, "
                + "e.idCarrera, "
                + "CONCAT(c.nomCarrera, ' - ', c.grado) "
                + "AS carrera "
                + "FROM estudiante e "
                + "INNER JOIN persona p "
                + "ON e.cedula = p.cedula "
                + "INNER JOIN carreras c "
                + "ON e.idCarrera = c.idCarrera "
                + "WHERE e.carnet LIKE ? "
                + "OR p.cedula LIKE ? "
                + "OR p.nombre LIKE ? "
                + "OR p.email LIKE ? "
                + "OR c.nomCarrera LIKE ? "
                + "ORDER BY p.nombre";

        try (Connection bd = conectar();
                PreparedStatement pst = bd.prepareStatement(sql)) {

            for (int i = 1; i <= 5; i++) {

                pst.setString(i, "%" + txtBusca + "%");
            }

            try (ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {

                    Object[] registro = new Object[11];

                    registro[0] = rs.getString("carnet");
                    registro[1] = rs.getString("cedula");
                    registro[2] = rs.getString("nombre");
                    registro[3] = rs.getString("fechNac");
                    registro[4] = rs.getString("direccion");
                    registro[5] = rs.getString("telefono");
                    registro[6] = rs.getString("email");
                    registro[7] = rs.getString("fechIngreso");
                    registro[8] = rs.getString("fechEgreso");
                    registro[9] = rs.getInt("idCarrera");
                    registro[10] = rs.getString("carrera");

                    modelo.addRow(registro);
                }
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(null,
                    "Error al consultar estudiantes: "
                    + e.getMessage());
        }

        return modelo;
    }

    /**
     * Consulta las carreras universitarias registradas
     * en la base de datos.
     *
     * Los resultados se almacenan en una colección
     * ArrayList de objetos Carreras para cargar el
     * JComboBox del formulario de estudiantes.
     *
     * @return ArrayList que contiene las carreras
     * universitarias disponibles.
     */
    public ArrayList<Carreras> cargarCarreras() {

        ArrayList<Carreras> lista = new ArrayList<>();

        String sql = "SELECT idCarrera, nomCarrera, grado "
                + "FROM carreras ORDER BY nomCarrera";

        try (Connection bd = conectar();
                PreparedStatement pst = bd.prepareStatement(sql);
                ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {

                Carreras carrera = new Carreras();

                carrera.setIdCarrera(
                        rs.getInt("idCarrera"));

                carrera.setNomCarrera(
                        rs.getString("nomCarrera"));

                carrera.setGrado(
                        rs.getString("grado"));

                lista.add(carrera);
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(null,
                    "Error al cargar carreras: "
                    + e.getMessage());
        }

        return lista;
    }
}
