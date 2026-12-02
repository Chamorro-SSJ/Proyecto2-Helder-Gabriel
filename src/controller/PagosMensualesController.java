
package controller;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.regex.Pattern;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.RowFilter;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import model.DataBase.PagosMensualesModel;
import view.FrmPagosMensualesView;
import view.FrmPlanillaView;

/**
 * Clase encargada de controlar la generación y consulta
 * de las planillas mensuales de los estudiantes
 * beneficiados de la Universidad Técnica Nacional.
 *
 * Gestiona los eventos de los formularios, valida los
 * períodos seleccionados, calcula los totales generales
 * y permite filtrar los registros de pagos mensuales.
 *
 * Establece la comunicación entre las vistas y el
 * modelo de pagos mensuales.
 *
 * Forma parte del controlador de la arquitectura MVC.
 *
 * @author Helder Chamorro y Gabriel
 * @version 1.0
 */
public class PagosMensualesController
        implements ActionListener, KeyListener {

    private PagosMensualesModel pagosModel;

    private FrmPagosMensualesView frmA;
    private FrmPlanillaView frmB;

    private DefaultTableModel modelT;

    private TableRowSorter<DefaultTableModel> sorter;

    /**
     * Constructor del controlador de pagos mensuales.
     *
     * Inicializa el modelo y los formularios
     * correspondientes al módulo de pagos.
     *
     * Registra los eventos de los botones, casillas
     * de selección y campo de búsqueda.
     *
     * También carga los meses disponibles en los
     * JComboBox de generación y consulta de planillas.
     *
     * @param model Modelo encargado de gestionar
     * los pagos mensuales en MySQL.
     * @param frmMain Formulario principal de pagos.
     * @param frmPlanilla Formulario utilizado para
     * consultar una planilla mensual.
     */
    public PagosMensualesController(
            PagosMensualesModel model,
            FrmPagosMensualesView frmMain,
            FrmPlanillaView frmPlanilla) {

        this.pagosModel = model;
        this.frmA = frmMain;
        this.frmB = frmPlanilla;

        frmA.btnGenerar.addActionListener(this);
        frmA.btnMostrarPlanilla.addActionListener(this);
        frmA.btnCerrar.addActionListener(this);

        frmA.chkEstudiante.addActionListener(this);
        frmA.chkMes.addActionListener(this);
        frmA.chkAnio.addActionListener(this);

        frmA.txtBuscar.addKeyListener(this);

        frmB.btnCerrar.addActionListener(this);

        cargarMeses();
    }

    /**
     * Carga los nombres de los doce meses del año
     * en los JComboBox del formulario principal.
     *
     * Utiliza el arreglo MESES definido en el modelo
     * de pagos mensuales para mantener la consistencia
     * de los períodos utilizados en el sistema.
     */
    public void cargarMeses() {

        frmA.cmbMesGenerar.setModel(
                new DefaultComboBoxModel<>(
                        PagosMensualesModel.MESES));

        frmA.cmbMesMostrar.setModel(
                new DefaultComboBoxModel<>(
                        PagosMensualesModel.MESES));
    }

    /**
     * Configura y muestra el formulario principal
     * de gestión de pagos mensuales.
     *
     * Obtiene la fecha actual del sistema y establece
     * automáticamente el mes y año correspondientes
     * en los campos de generación y consulta.
     *
     * Actualiza la tabla con los pagos registrados
     * y posiciona el formulario en el centro
     * de la pantalla.
     */
    public void abrir() {

        LocalDate hoy = LocalDate.now();

        frmA.txtFechaActual.setText(
                hoy.format(DateTimeFormatter.ofPattern(
                        "dd/MM/yyyy")));

        frmA.cmbMesGenerar.setSelectedIndex(
                hoy.getMonthValue() - 1);

        frmA.cmbMesMostrar.setSelectedIndex(
                hoy.getMonthValue() - 1);

        frmA.txtAnioGenerar.setText(
                String.valueOf(hoy.getYear()));

        frmA.txtAnioMostrar.setText(
                String.valueOf(hoy.getYear()));

        frmA.setTitle("Gestión de Pagos Mensuales");

        actualizarTabla();

        frmA.setLocationRelativeTo(null);
        frmA.setVisible(true);
    }

    /**
     * Gestiona la generación de una planilla mensual
     * correspondiente al mes y año seleccionados.
     *
     * Valida los datos ingresados y solicita confirmación
     * al usuario antes de ejecutar la operación.
     *
     * Utiliza el modelo para generar los pagos de los
     * estudiantes que tienen beneficios asignados.
     *
     * Controla las excepciones relacionadas con períodos
     * inválidos, planillas duplicadas, meses anteriores
     * y errores de comunicación con la base de datos.
     *
     * Actualiza la tabla después de generar correctamente
     * la planilla mensual.
     */
    public void generarPlanilla() {

        try {

            int mes = frmA.cmbMesGenerar
                    .getSelectedIndex() + 1;

            int anio = Integer.parseInt(
                    frmA.txtAnioGenerar.getText().trim());

            if (anio < 1000 || anio > 9999
                    || mes < 1 || mes > 12) {

                JOptionPane.showMessageDialog(frmA,
                        "Seleccione un mes y año válidos");

                return;
            }

            int resp = JOptionPane.showConfirmDialog(frmA,
                    "¿Desea generar la planilla de "
                    + frmA.cmbMesGenerar.getSelectedItem()
                    + " de " + anio + "?",
                    "Confirmar planilla",
                    JOptionPane.YES_NO_OPTION);

            if (resp != JOptionPane.YES_OPTION) {

                return;
            }

            int registros =
                    pagosModel.generarPlanilla(mes, anio);

            if (registros > 0) {

                JOptionPane.showMessageDialog(frmA,
                        "Planilla generada correctamente.\n"
                        + "Estudiantes beneficiados: "
                        + registros);

                actualizarTabla();

            } else {

                JOptionPane.showMessageDialog(frmA,
                        "No existen estudiantes con beneficios asignados");
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(frmA,
                    "Debe ingresar un año válido");

        } catch (IllegalArgumentException |
                IllegalStateException e) {

            JOptionPane.showMessageDialog(frmA,
                    e.getMessage());

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(frmA,
                    "Error al generar planilla: "
                    + e.getMessage());
        }
    }

    /**
     * Consulta y muestra la planilla mensual
     * correspondiente al mes y año seleccionados.
     *
     * Valida el período ingresado y consulta los pagos
     * registrados mediante el modelo.
     *
     * Calcula la sumatoria general de los beneficios
     * y de los pagos netos utilizando BigDecimal
     * para mantener la precisión de los montos.
     *
     * Muestra los resultados en el formulario
     * FrmPlanillaView y ajusta las columnas de la tabla.
     */
    public void mostrarPlanilla() {

        try {

            String mes = (String)
                    frmA.cmbMesMostrar.getSelectedItem();

            int anio = Integer.parseInt(
                    frmA.txtAnioMostrar.getText().trim());

            if (mes == null || anio < 1000
                    || anio > 9999) {

                JOptionPane.showMessageDialog(frmA,
                        "Seleccione un mes y año válidos");

                return;
            }

            DefaultTableModel modelo =
                    pagosModel.mostrarPlanilla(mes, anio);

            if (modelo.getRowCount() == 0) {

                JOptionPane.showMessageDialog(frmA,
                        "No existe una planilla para "
                        + mes + " de " + anio);

                return;
            }

            frmB.tblPlanilla.setModel(modelo);

            ajustarColumnas(frmB.tblPlanilla);

            frmB.lblPeriodo.setText(
                    "Planilla - " + mes + " de " + anio);

            BigDecimal totalBeneficios = BigDecimal.ZERO;
            BigDecimal totalNeto = BigDecimal.ZERO;

            for (int i = 0; i < modelo.getRowCount(); i++) {

                BigDecimal beneficio = new BigDecimal(
                        modelo.getValueAt(i, 6).toString());

                BigDecimal neto = new BigDecimal(
                        modelo.getValueAt(i, 9).toString());

                totalBeneficios =
                        totalBeneficios.add(beneficio);

                totalNeto = totalNeto.add(neto);
            }

            frmB.txtTotalBeneficios.setText(
                    totalBeneficios.setScale(2).toPlainString());

            frmB.txtTotalNeto.setText(
                    totalNeto.setScale(2).toPlainString());

            frmB.setTitle("Planilla Mensual");

            frmB.setLocationRelativeTo(frmA);
            frmB.setVisible(true);

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(frmA,
                    "Debe ingresar un año válido");

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(frmA,
                    "Error al mostrar planilla: "
                    + e.getMessage());
        }
    }

    /**
     * Actualiza la tabla principal de pagos mensuales
     * con todos los registros almacenados en MySQL.
     *
     * Configura un TableRowSorter para permitir
     * el filtrado de los registros desde la interfaz
     * gráfica sin realizar consultas adicionales
     * a la base de datos por cada búsqueda.
     *
     * Ajusta el tamaño de las columnas y aplica
     * los filtros seleccionados por el usuario.
     */
    public void actualizarTabla() {

        try {

            modelT = pagosModel.mostrarPagos();

            frmA.tblPagos.setRowSorter(null);

            frmA.tblPagos.setModel(modelT);

            ajustarColumnas(frmA.tblPagos);

            sorter = new TableRowSorter<>(modelT);

            frmA.tblPagos.setRowSorter(sorter);

            filtrarPagos();

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(frmA,
                    "Error al mostrar pagos: "
                    + e.getMessage());
        }
    }

    /**
     * Filtra los registros de pagos mensuales según
     * el texto ingresado y los criterios seleccionados.
     *
     * Permite realizar búsquedas por estudiante,
     * mes y año mediante los JCheckBox del formulario.
     *
     * Cuando se seleccionan varios criterios, muestra
     * los registros que coinciden con cualquiera
     * de las columnas seleccionadas.
     *
     * Utiliza Pattern.quote para interpretar el texto
     * ingresado como texto literal y realiza búsquedas
     * sin distinguir mayúsculas de minúsculas.
     *
     * Si no existe texto o ningún criterio está
     * seleccionado, muestra todos los registros.
     */
    public void filtrarPagos() {

        if (sorter == null) {

            return;
        }

        String buscar = frmA.txtBuscar.getText().trim();

        ArrayList<Integer> columnas = new ArrayList<>();

        if (frmA.chkEstudiante.isSelected()) {

            columnas.add(5);
        }

        if (frmA.chkMes.isSelected()) {

            columnas.add(2);
        }

        if (frmA.chkAnio.isSelected()) {

            columnas.add(3);
        }

        if (buscar.isEmpty() || columnas.isEmpty()) {

            sorter.setRowFilter(null);

            return;
        }

        int[] indices = new int[columnas.size()];

        for (int i = 0; i < columnas.size(); i++) {

            indices[i] = columnas.get(i);
        }

        sorter.setRowFilter(
                RowFilter.regexFilter(
                        "(?iu)" + Pattern.quote(buscar),
                        indices));
    }

    /**
     * Configura el tamaño de las columnas de las
     * tablas utilizadas en el módulo de pagos mensuales.
     *
     * Establece anchos específicos para mejorar
     * la visualización de los encabezados, nombres
     * de estudiantes y montos económicos.
     *
     * También configura la altura de las filas,
     * permite el desplazamiento horizontal e impide
     * cambiar el orden de las columnas.
     *
     * @param tabla JTable cuyas columnas serán ajustadas.
     */
    private void ajustarColumnas(JTable tabla) {

        tabla.setAutoResizeMode(
                JTable.AUTO_RESIZE_OFF);

        int[] anchos = {
            65, 125, 100, 65, 110,
            280, 135, 125, 125, 125
        };

        for (int i = 0; i < tabla.getColumnCount()
                && i < anchos.length; i++) {

            tabla.getColumnModel().getColumn(i)
                    .setPreferredWidth(anchos[i]);
        }

        tabla.setRowHeight(25);

        tabla.getTableHeader()
                .setReorderingAllowed(false);
    }

    /**
     * Gestiona los eventos generados por los botones
     * y las casillas de selección de los formularios
     * de pagos mensuales.
     *
     * Permite generar planillas, consultar períodos,
     * aplicar filtros de búsqueda y cerrar las
     * ventanas correspondientes.
     *
     * @param e Evento generado por el componente
     * de la interfaz gráfica.
     */
    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == frmA.btnGenerar) {

            generarPlanilla();
        }

        if (e.getSource() == frmA.btnMostrarPlanilla) {

            mostrarPlanilla();
        }

        if (e.getSource() == frmA.chkEstudiante
                || e.getSource() == frmA.chkMes
                || e.getSource() == frmA.chkAnio) {

            filtrarPagos();
        }

        if (e.getSource() == frmA.btnCerrar) {

            frmA.dispose();
        }

        if (e.getSource() == frmB.btnCerrar) {

            frmB.dispose();
        }
    }

    /**
     * Gestiona el evento producido cuando el usuario
     * libera una tecla en el campo de búsqueda.
     *
     * Actualiza automáticamente los filtros de la
     * tabla de pagos mensuales.
     *
     * @param e Evento generado por el teclado.
     */
    @Override
    public void keyReleased(KeyEvent e) {

        filtrarPagos();
    }

    /**
     * Evento ejecutado cuando el usuario escribe
     * un carácter mediante el teclado.
     *
     * No requiere una acción adicional en este módulo.
     *
     * @param e Evento generado por el teclado.
     */
    @Override
    public void keyTyped(KeyEvent e) {
    }

    /**
     * Evento ejecutado cuando el usuario presiona
     * una tecla.
     *
     * No requiere una acción adicional en este módulo.
     *
     * @param e Evento generado por el teclado.
     */
    @Override
    public void keyPressed(KeyEvent e) {
    }
}
