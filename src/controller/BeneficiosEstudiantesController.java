
package controller;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import javax.swing.JOptionPane;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import model.DataBase.BeneficiosEstudiantesModel;
import pojo.BeneficiosEstudiantes;
import view.FrmAsignarBeneficiosView;

/**
 * Clase encargada de controlar la asignación y
 * eliminación de beneficios económicos a los
 * estudiantes de la Universidad Técnica Nacional.
 *
 * Gestiona los eventos del formulario, permite
 * seleccionar estudiantes y beneficios, actualiza
 * las tablas y calcula el total de beneficios asignados.
 *
 * Permite acceder al módulo desde el menú principal
 * y desde el mantenimiento de estudiantes.
 *
 * Forma parte del controlador de la arquitectura MVC.
 *
 * @author Helder Chamorro y Gabriel
 * @version 1.0
 */
public class BeneficiosEstudiantesController
        implements ActionListener {

    private BeneficiosEstudiantesModel benModel;
    private FrmAsignarBeneficiosView frm;

    /**
     * Constructor del controlador de asignación
     * de beneficios.
     *
     * Inicializa el modelo y la vista correspondiente,
     * registra los eventos de los botones y configura
     * los modos de selección de las tablas.
     *
     * Permite seleccionar un estudiante y varios
     * beneficios simultáneamente.
     *
     * @param model Modelo encargado de gestionar
     * las asignaciones en la base de datos MySQL.
     * @param vista Formulario de asignación de beneficios.
     */
    public BeneficiosEstudiantesController(
            BeneficiosEstudiantesModel model,
            FrmAsignarBeneficiosView vista) {

        this.benModel = model;
        this.frm = vista;

        this.frm.btnAsignar.addActionListener(this);
        this.frm.btnQuitar.addActionListener(this);
        this.frm.btnCerrar.addActionListener(this);

        frm.tblEstudiantes.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        frm.tblDisponibles.setSelectionMode(
                ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);

        frm.tblAsignados.setSelectionMode(
                ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);

        frm.tblEstudiantes.getTableHeader()
                .setReorderingAllowed(false);

        frm.tblDisponibles.getTableHeader()
                .setReorderingAllowed(false);

        frm.tblAsignados.getTableHeader()
                .setReorderingAllowed(false);

        frm.tblEstudiantes.getSelectionModel()
                .addListSelectionListener(e -> {

                    if (!e.getValueIsAdjusting()) {

                        actualizarBeneficios();
                    }
                });
    }

    /**
     * Abre el formulario de asignación de beneficios.
     *
     * Carga los estudiantes registrados y limpia
     * las tablas de beneficios disponibles y asignados.
     *
     * Si recibe una cédula, selecciona automáticamente
     * al estudiante correspondiente.
     *
     * @param cedula Número de identificación del estudiante
     * o null para abrir el formulario sin una selección.
     */
    public void abrir(String cedula) {

        frm.setTitle("Asignación de Beneficios");

        frm.tblEstudiantes.setModel(
                benModel.mostrarEstudiantes());

        frm.tblEstudiantes.clearSelection();

        limpiarTablas();

        if (cedula != null) {

            seleccionarEstudiante(cedula);
        }

        frm.setLocationRelativeTo(null);
        frm.setVisible(true);
    }

    /**
     * Selecciona un estudiante dentro de la tabla
     * mediante su número de identificación.
     *
     * Se utiliza principalmente cuando se accede
     * al módulo desde el mantenimiento de estudiantes.
     *
     * @param cedula Número de identificación del
     * estudiante que se desea seleccionar.
     */
    public void seleccionarEstudiante(String cedula) {

        for (int i = 0;
                i < frm.tblEstudiantes.getRowCount(); i++) {

            String ced = frm.tblEstudiantes
                    .getValueAt(i, 0).toString();

            if (ced.equals(cedula)) {

                frm.tblEstudiantes.setRowSelectionInterval(i, i);

                break;
            }
        }
    }

    /**
     * Obtiene el número de identificación del
     * estudiante seleccionado en la tabla.
     *
     * @return Número de cédula del estudiante
     * o null si no existe una selección.
     */
    public String obtenerCedula() {

        int fila = frm.tblEstudiantes.getSelectedRow();

        if (fila == -1) {

            return null;
        }

        return frm.tblEstudiantes
                .getValueAt(fila, 0).toString();
    }

    /**
     * Actualiza las tablas de beneficios disponibles
     * y beneficios asignados al estudiante seleccionado.
     *
     * Consulta la información mediante el modelo,
     * calcula el monto total de beneficios y habilita
     * los botones correspondientes.
     *
     * Si no existe un estudiante seleccionado,
     * limpia las tablas y deshabilita los botones.
     */
    public void actualizarBeneficios() {

        String cedula = obtenerCedula();

        if (cedula == null) {

            limpiarTablas();

            return;
        }

        frm.tblDisponibles.setModel(
                benModel.mostrarDisponibles(cedula));

        frm.tblAsignados.setModel(
                benModel.mostrarAsignados(cedula));

        calcularTotal();

        frm.btnAsignar.setEnabled(true);
        frm.btnQuitar.setEnabled(true);
    }

    /**
     * Calcula el monto total de los beneficios
     * económicos asignados al estudiante.
     *
     * Recorre los registros de la tabla de beneficios
     * asignados y suma sus montos mediante BigDecimal
     * para mantener la precisión de los valores.
     *
     * El resultado se muestra con dos posiciones
     * decimales en el campo de texto correspondiente.
     */
    public void calcularTotal() {

        BigDecimal total = BigDecimal.ZERO;

        for (int i = 0;
                i < frm.tblAsignados.getRowCount(); i++) {

            BigDecimal monto = new BigDecimal(
                    frm.tblAsignados
                            .getValueAt(i, 3).toString());

            total = total.add(monto);
        }

        frm.txtTotal.setText(
                total.setScale(2).toPlainString());
    }

    /**
     * Limpia las tablas de beneficios disponibles
     * y beneficios asignados.
     *
     * Restablece los encabezados de las columnas,
     * establece el total de beneficios en cero
     * y deshabilita los botones Asignar y Quitar.
     *
     * Se utiliza cuando no existe un estudiante
     * seleccionado.
     */
    public void limpiarTablas() {

        String[] disponibles = {
            "ID Beneficio", "Beneficio", "Monto"
        };

        String[] asignados = {
            "ID Asignación", "ID Beneficio",
            "Beneficio", "Monto"
        };

        frm.tblDisponibles.setModel(
                new DefaultTableModel(null, disponibles));

        frm.tblAsignados.setModel(
                new DefaultTableModel(null, asignados));

        frm.txtTotal.setText("0.00");

        frm.btnAsignar.setEnabled(false);
        frm.btnQuitar.setEnabled(false);
    }

    /**
     * Gestiona los eventos generados por los botones
     * del formulario de asignación de beneficios.
     *
     * Permite asignar uno o varios beneficios al
     * estudiante seleccionado, eliminar asignaciones
     * existentes y cerrar el formulario.
     *
     * Valida que exista un estudiante seleccionado
     * y que se hayan seleccionado los beneficios
     * correspondientes antes de realizar las operaciones.
     *
     * Solicita confirmación antes de eliminar beneficios
     * y actualiza las tablas después de cada operación.
     *
     * @param e Evento generado por el componente
     * de la interfaz gráfica.
     */
    @Override
    public void actionPerformed(ActionEvent e) {

        // Asignar beneficios al estudiante

        if (e.getSource() == frm.btnAsignar) {

            String cedula = obtenerCedula();

            if (cedula == null) {

                JOptionPane.showMessageDialog(frm,
                        "Debe seleccionar un estudiante");

                return;
            }

            int[] filas =
                    frm.tblDisponibles.getSelectedRows();

            if (filas.length == 0) {

                JOptionPane.showMessageDialog(frm,
                        "Debe seleccionar al menos un beneficio");

                return;
            }

            int registrados = 0;

            for (int fila : filas) {

                int idBeneficio = Integer.parseInt(
                        frm.tblDisponibles
                                .getValueAt(fila, 0).toString());

                BeneficiosEstudiantes beneficio =
                        new BeneficiosEstudiantes();

                beneficio.setCedula(cedula);
                beneficio.setIdBeneficio(idBeneficio);

                if (benModel.asignarBeneficio(beneficio)) {

                    registrados++;
                }
            }

            JOptionPane.showMessageDialog(frm,
                    "Beneficios asignados: " + registrados
                    + " de " + filas.length);

            actualizarBeneficios();
        }

        // Quitar beneficios asignados al estudiante

        if (e.getSource() == frm.btnQuitar) {

            String cedula = obtenerCedula();

            if (cedula == null) {

                JOptionPane.showMessageDialog(frm,
                        "Debe seleccionar un estudiante");

                return;
            }

            int[] filas =
                    frm.tblAsignados.getSelectedRows();

            if (filas.length == 0) {

                JOptionPane.showMessageDialog(frm,
                        "Debe seleccionar al menos un beneficio");

                return;
            }

            int resp = JOptionPane.showConfirmDialog(frm,
                    "¿Desea quitar los beneficios seleccionados?",
                    "Confirmar eliminación",
                    JOptionPane.YES_NO_OPTION);

            if (resp == JOptionPane.YES_OPTION) {

                int eliminados = 0;

                for (int fila : filas) {

                    int idAsignacion = Integer.parseInt(
                            frm.tblAsignados
                                    .getValueAt(fila, 0).toString());

                    if (benModel.quitarBeneficio(
                            idAsignacion, cedula)) {

                        eliminados++;
                    }
                }

                JOptionPane.showMessageDialog(frm,
                        "Beneficios eliminados: " + eliminados
                        + " de " + filas.length);

                actualizarBeneficios();
            }
        }

        // Cerrar el formulario

        if (e.getSource() == frm.btnCerrar) {

            frm.dispose();
        }
    }
}
