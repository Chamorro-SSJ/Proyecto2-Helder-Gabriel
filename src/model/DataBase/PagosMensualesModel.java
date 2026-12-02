
package model.DataBase;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import javax.swing.table.DefaultTableModel;
import static model.DataBase.Conexion.conectar;
import pojo.PagosMensuales;

/**
 * Clase encargada de gestionar las planillas mensuales
 * de los estudiantes beneficiados de la Universidad
 * Técnica Nacional.
 *
 * Permite generar, registrar y consultar los pagos
 * mensuales mediante la base de datos MySQL.
 *
 * Utiliza transacciones para garantizar la integridad
 * de los registros e impedir la generación de
 * planillas incompletas.
 *
 * Forma parte del modelo de la arquitectura MVC.
 *
 * @author Helder Chamorro y Gabriel
 * @version 1.0
 */
public class PagosMensualesModel {

    /**
     * Arreglo que contiene los nombres de los doce
     * meses del año.
     *
     * Se utiliza para cargar los JComboBox y almacenar
     * el nombre del mes correspondiente a cada pago.
     */
    public static final String[] MESES = {
        "Enero", "Febrero", "Marzo", "Abril",
        "Mayo", "Junio", "Julio", "Agosto",
        "Septiembre", "Octubre", "Noviembre",
        "Diciembre"
    };

    /**
     * Genera la planilla mensual correspondiente
     * a los estudiantes que tienen beneficios asignados.
     *
     * Calcula el total de beneficios, la deducción
     * del seguro del 10 %, la deducción de renta
     * del 5 % y el pago neto de cada estudiante.
     *
     * Valida que el período seleccionado no sea anterior
     * al actual y que no exista una planilla registrada
     * para el mismo mes y año.
     *
     * Utiliza una transacción para registrar todos
     * los pagos y un bloqueo de MySQL para evitar
     * la generación simultánea de planillas.
     *
     * @param numeroMes Número del mes correspondiente,
     * comprendido entre 1 y 12.
     * @param anio Año correspondiente a la planilla.
     * @return Cantidad de pagos registrados o cero
     * si no existen estudiantes con beneficios asignados.
     * @throws SQLException Si ocurre un error durante
     * la comunicación con la base de datos.
     * @throws IllegalArgumentException Si el período
     * seleccionado es inválido o anterior al actual.
     * @throws IllegalStateException Si ya existe una
     * planilla para el mes y año seleccionados.
     */
    public int generarPlanilla(int numeroMes, int anio)
            throws SQLException {

        if (anio < 1000 || anio > 9999
                || numeroMes < 1 || numeroMes > 12) {

            throw new IllegalArgumentException(
                    "El mes o año no es válido");
        }

        YearMonth periodo = YearMonth.of(anio, numeroMes);

        if (periodo.isBefore(YearMonth.now())) {

            throw new IllegalArgumentException(
                    "No se pueden generar planillas de meses anteriores");
        }

        String mes = MESES[numeroMes - 1];

        String sqlVerificar = "SELECT COUNT(*) "
                + "FROM pagosmensuales "
                + "WHERE mes = ? AND anio = ?";

        String sqlBeneficios = "SELECT be.cedula, "
                + "SUM(b.montoBeneficio) AS total "
                + "FROM beneficiosestudiantes be "
                + "INNER JOIN beneficios b "
                + "ON be.idBeneficio = b.idBeneficio "
                + "GROUP BY be.cedula";

        String sqlInsertar = "INSERT INTO pagosmensuales "
                + "(fechCreacion, mes, anio, fechaPago, estudiante, "
                + "totalBeneficios, deducSeguro, deducRenta, pagoNeto) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection bd = conectar()) {

            // Evita generar dos planillas simultáneamente.

            try (PreparedStatement bloqueo = bd.prepareStatement(
                    "SELECT GET_LOCK('gestionbeneficiosutn_planilla', 5)");
                    ResultSet rs = bloqueo.executeQuery()) {

                if (!rs.next() || rs.getInt(1) != 1) {

                    throw new SQLException(
                            "No se pudo obtener el bloqueo de planillas");
                }
            }

            bd.setAutoCommit(false);

            try {

                // Verificar si ya existe la planilla.

                try (PreparedStatement pst =
                        bd.prepareStatement(sqlVerificar)) {

                    pst.setString(1, mes);
                    pst.setInt(2, anio);

                    try (ResultSet rs = pst.executeQuery()) {

                        if (rs.next() && rs.getInt(1) > 0) {

                            throw new IllegalStateException(
                                    "Ya existe una planilla para "
                                    + mes + " de " + anio);
                        }
                    }
                }

                ArrayList<PagosMensuales> lista =
                        new ArrayList<>();

                // Obtener los beneficios de cada estudiante.

                try (PreparedStatement pst =
                        bd.prepareStatement(sqlBeneficios);
                        ResultSet rs = pst.executeQuery()) {

                    while (rs.next()) {

                        PagosMensuales pago =
                                new PagosMensuales();

                        pago.setFechCreacion(LocalDate.now());
                        pago.setMes(mes);
                        pago.setAnio(anio);

                        pago.setFechaPago(periodo.atEndOfMonth());

                        pago.setEstudiante(
                                rs.getString("cedula"));

                        pago.setTotalBeneficios(
                                rs.getBigDecimal("total"));

                        pago.calcularPago();

                        lista.add(pago);
                    }
                }

                if (lista.isEmpty()) {

                    bd.rollback();
                    return 0;
                }

                int registros = 0;

                // Guardar los pagos de todos los estudiantes.

                try (PreparedStatement pst =
                        bd.prepareStatement(sqlInsertar)) {

                    for (PagosMensuales pago : lista) {

                        pst.setDate(1, Date.valueOf(
                                pago.getFechCreacion()));

                        pst.setString(2, pago.getMes());
                        pst.setInt(3, pago.getAnio());

                        pst.setDate(4, Date.valueOf(
                                pago.getFechaPago()));

                        pst.setString(5,
                                pago.getEstudiante());

                        pst.setBigDecimal(6,
                                pago.getTotalBeneficios());

                        pst.setBigDecimal(7,
                                pago.getDeducSeguro());

                        pst.setBigDecimal(8,
                                pago.getDeducRenta());

                        pst.setBigDecimal(9,
                                pago.getPagoNeto());

                        registros += pst.executeUpdate();
                    }
                }

                bd.commit();

                return registros;

            } catch (SQLException | RuntimeException e) {

                bd.rollback();
                throw e;
            }
        }
    }

    /**
     * Consulta todos los pagos mensuales registrados
     * en la base de datos.
     *
     * Permite mostrar el historial de pagos de todos
     * los estudiantes beneficiados, independientemente
     * del mes y año correspondiente.
     *
     * @return DefaultTableModel que contiene todos
     * los pagos mensuales registrados.
     * @throws SQLException Si ocurre un error al
     * consultar la base de datos.
     */
    public DefaultTableModel mostrarPagos()
            throws SQLException {

        return consultarPagos(null, 0);
    }

    /**
     * Consulta la planilla mensual correspondiente
     * a un mes y año determinados.
     *
     * Permite obtener los pagos registrados de todos
     * los estudiantes beneficiados durante el período
     * seleccionado.
     *
     * @param mes Nombre del mes que se desea consultar.
     * @param anio Año correspondiente a la planilla.
     * @return DefaultTableModel con los pagos
     * correspondientes al período seleccionado.
     * @throws SQLException Si ocurre un error al
     * consultar la base de datos.
     */
    public DefaultTableModel mostrarPlanilla(String mes,
            int anio) throws SQLException {

        return consultarPagos(mes, anio);
    }

    /**
     * Ejecuta una consulta de los pagos mensuales
     * registrados en la base de datos.
     *
     * Relaciona las tablas pagosmensuales, estudiante
     * y persona para obtener la información del pago
     * y los datos de identificación del estudiante.
     *
     * Permite consultar todos los registros o filtrar
     * los resultados por un mes y año específicos.
     *
     * Construye un modelo de tabla no editable para
     * impedir la modificación directa de los pagos
     * desde la interfaz gráfica.
     *
     * @param mes Nombre del mes que se desea consultar
     * o null para mostrar todos los registros.
     * @param anio Año correspondiente al período
     * seleccionado.
     * @return DefaultTableModel con los resultados
     * obtenidos de la consulta.
     * @throws SQLException Si ocurre un error al
     * ejecutar la consulta SQL.
     */
    private DefaultTableModel consultarPagos(String mes,
            int anio) throws SQLException {

        String[] titulos = {
            "ID Pago", "Fecha Creación", "Mes", "Año",
            "Fecha Pago", "Estudiante", "Total Beneficios",
            "Deduc. Seguro", "Deduc. Renta", "Pago Neto"
        };

        DefaultTableModel modelo =
                new DefaultTableModel(null, titulos) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        String sql = "SELECT pm.idPago, pm.fechCreacion, "
                + "pm.mes, pm.anio, pm.fechaPago, "
                + "CONCAT(p.nombre, ' - ', p.cedula) AS estudiante, "
                + "pm.totalBeneficios, pm.deducSeguro, "
                + "pm.deducRenta, pm.pagoNeto "
                + "FROM pagosmensuales pm "
                + "INNER JOIN estudiante e "
                + "ON pm.estudiante = e.cedula "
                + "INNER JOIN persona p "
                + "ON e.cedula = p.cedula ";

        if (mes != null) {

            sql += "WHERE pm.mes = ? AND pm.anio = ? ";
        }

        sql += "ORDER BY pm.idPago DESC";

        try (Connection bd = conectar();
                PreparedStatement pst = bd.prepareStatement(sql)) {

            if (mes != null) {

                pst.setString(1, mes);
                pst.setInt(2, anio);
            }

            try (ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {

                    Object[] registro = new Object[10];

                    registro[0] = rs.getInt("idPago");

                    registro[1] =
                            rs.getDate("fechCreacion");

                    registro[2] = rs.getString("mes");

                    registro[3] = rs.getInt("anio");

                    registro[4] = rs.getDate("fechaPago");

                    registro[5] =
                            rs.getString("estudiante");

                    registro[6] =
                            rs.getBigDecimal("totalBeneficios");

                    registro[7] =
                            rs.getBigDecimal("deducSeguro");

                    registro[8] =
                            rs.getBigDecimal("deducRenta");

                    registro[9] =
                            rs.getBigDecimal("pagoNeto");

                    modelo.addRow(registro);
                }
            }
        }

        return modelo;
    }
}
