
package controller;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.time.LocalDate;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import model.DataBase.EstudianteModel;
import pojo.Estudiante;
import pojo.Carreras;
import view.FrmEstudianteView;
import view.FrmNuevoEstudianteView;

/**
 * Clase encargada de controlar las operaciones CRUD
 * de los estudiantes registrados en el Sistema de
 * Beneficios Complementarios de la UTN.
 *
 * Gestiona los eventos de los formularios, valida
 * los datos personales y académicos de los estudiantes
 * y establece la comunicación entre las vistas y el modelo.
 *
 * También permite acceder al módulo de asignación
 * de beneficios del estudiante seleccionado.
 *
 * Forma parte del controlador de la arquitectura MVC.
 *
 * @author Helder Chamorro y Gabriel
 * @version 1.0
 */
public class EstudianteController implements ActionListener,
        KeyListener, WindowListener {

    private Estudiante estudiante;
    private EstudianteModel estModel;
    private FrmEstudianteView frmA;
    private FrmNuevoEstudianteView frmB;

    private BeneficiosEstudiantesController asigController;

    private int operacion;
    private DefaultTableModel modelT;

    /**
     * Constructor del controlador de estudiantes.
     *
     * Inicializa el objeto POJO, el modelo y las vistas
     * correspondientes al módulo de estudiantes.
     *
     * Registra los eventos de los botones, campos de
     * búsqueda y ventanas de la interfaz gráfica.
     *
     * @param est Objeto Estudiante utilizado para almacenar
     * la información personal y académica.
     * @param model Modelo encargado de gestionar los
     * estudiantes en la base de datos MySQL.
     * @param frmMain Formulario principal de estudiantes.
     * @param frmNew Formulario utilizado para registrar
     * y modificar estudiantes.
     */
    public EstudianteController(Estudiante est,
            EstudianteModel model,
            FrmEstudianteView frmMain,
            FrmNuevoEstudianteView frmNew) {

        this.estudiante = est;
        this.estModel = model;
        this.frmA = frmMain;
        this.frmB = frmNew;

        this.frmA.btnNuevo.addActionListener(this);
        this.frmA.btnEditar.addActionListener(this);
        this.frmA.btnEliminar.addActionListener(this);
        this.frmA.btnBeneficios.addActionListener(this);

        this.frmA.txtBuscar.addKeyListener(this);

        this.frmB.btnGuardar.addActionListener(this);
        this.frmB.btnLimpiar.addActionListener(this);
        this.frmB.btnCancelar.addActionListener(this);

        this.frmA.addWindowListener(this);
        this.frmB.addWindowListener(this);
    }

    /**
     * Establece el controlador encargado del módulo
     * de asignación de beneficios.
     *
     * Permite acceder al formulario de asignación
     * desde el mantenimiento de estudiantes.
     *
     * @param controller Controlador de asignación
     * de beneficios a estudiantes.
     */
    public void setAsignacionController(
            BeneficiosEstudiantesController controller) {

        this.asigController = controller;
    }

    /**
     * Configura y muestra el formulario utilizado
     * para registrar o modificar estudiantes.
     *
     * @param titulo Texto que se mostrará como título
     * del formulario.
     */
    private void iniciarVistaNuevo(String titulo) {

        frmB.setTitle(titulo);
        frmB.setLocationRelativeTo(frmA);
        frmB.setVisible(true);
    }

    /**
     * Carga las carreras universitarias registradas
     * en la base de datos.
     *
     * Utiliza una colección ArrayList de objetos Carreras
     * para llenar el JComboBox del formulario de estudiantes.
     */
    public void cargarCarreras() {

        frmB.cmbCarrera.removeAllItems();

        ArrayList<Carreras> lista =
                estModel.cargarCarreras();

        for (Carreras carrera : lista) {

            frmB.cmbCarrera.addItem(carrera);
        }

        frmB.cmbCarrera.setSelectedIndex(-1);
    }

    /**
     * Selecciona una carrera dentro del JComboBox
     * mediante su identificador.
     *
     * Se utiliza al modificar la información académica
     * de un estudiante previamente registrado.
     *
     * @param idCarrera Identificador de la carrera
     * que se desea seleccionar.
     */
    public void seleccionarCarrera(int idCarrera) {

        for (int i = 0;
                i < frmB.cmbCarrera.getItemCount(); i++) {

            Carreras carrera =
                    frmB.cmbCarrera.getItemAt(i);

            if (carrera.getIdCarrera() == idCarrera) {

                frmB.cmbCarrera.setSelectedIndex(i);

                break;
            }
        }
    }

    /**
     * Gestiona los eventos generados por los botones
     * de los formularios de estudiantes.
     *
     * Permite registrar, modificar, eliminar estudiantes,
     * limpiar los campos, cancelar las operaciones y
     * acceder al módulo de asignación de beneficios.
     *
     * Utiliza la variable operacion para identificar
     * el tipo de operación que se está realizando.
     *
     * El valor 1 representa una inserción y el valor 2
     * representa una modificación.
     *
     * @param e Evento generado por el componente
     * de la interfaz gráfica.
     */
    @Override
    public void actionPerformed(ActionEvent e) {

        // Registrar un nuevo estudiante

        if (e.getSource() == frmA.btnNuevo) {

            operacion = 1;

            cargarCarreras();

            limpiarVistaNuevo();

            frmB.txtCarnet.setEnabled(true);
            frmB.txtCedula.setEnabled(true);

            iniciarVistaNuevo("Nuevo Estudiante");
        }

        // Modificar un estudiante existente

        if (e.getSource() == frmA.btnEditar) {

            if (frmA.tblEstudiantes.getSelectedRowCount() == 1) {

                operacion = 2;

                cargarCarreras();

                limpiarVistaNuevo();

                int fila = frmA.tblEstudiantes.getSelectedRow();

                int filaModelo =
                        frmA.tblEstudiantes
                                .convertRowIndexToModel(fila);

                DefaultTableModel tabla =
                        (DefaultTableModel)
                        frmA.tblEstudiantes.getModel();

                frmB.txtCarnet.setText(
                        tabla.getValueAt(filaModelo, 0)
                                .toString());

                frmB.txtCedula.setText(
                        tabla.getValueAt(filaModelo, 1)
                                .toString());

                frmB.txtNombre.setText(
                        tabla.getValueAt(filaModelo, 2)
                                .toString());

                frmB.dpFechNac.setDate(
                        LocalDate.parse(
                                tabla.getValueAt(filaModelo, 3)
                                        .toString()));

                frmB.txtDireccion.setText(
                        tabla.getValueAt(filaModelo, 4)
                                .toString());

                frmB.txtTelefono.setText(
                        tabla.getValueAt(filaModelo, 5)
                                .toString());

                frmB.txtEmail.setText(
                        tabla.getValueAt(filaModelo, 6)
                                .toString());

                frmB.calFechIngreso.setSelectedDate(
                        LocalDate.parse(
                                tabla.getValueAt(filaModelo, 7)
                                        .toString()));

                Object fechaEgreso =
                        tabla.getValueAt(filaModelo, 8);

                if (fechaEgreso == null
                        || fechaEgreso.toString().isEmpty()) {

                    frmB.dpFechEgreso.setDate(null);

                } else {

                    frmB.dpFechEgreso.setDate(
                            LocalDate.parse(
                                    fechaEgreso.toString()));
                }

                int idCarrera = Integer.parseInt(
                        tabla.getValueAt(filaModelo, 9)
                                .toString());

                seleccionarCarrera(idCarrera);

                frmB.txtCarnet.setEnabled(false);
                frmB.txtCedula.setEnabled(false);

                iniciarVistaNuevo("Modificar Estudiante");

            } else {

                JOptionPane.showMessageDialog(frmA,
                        "Debe seleccionar un estudiante");
            }
        }

        // Eliminar un estudiante

        if (e.getSource() == frmA.btnEliminar) {

            if (frmA.tblEstudiantes.getSelectedRowCount() == 1) {

                int fila = frmA.tblEstudiantes.getSelectedRow();

                int filaModelo =
                        frmA.tblEstudiantes
                                .convertRowIndexToModel(fila);

                String carnet =
                        frmA.tblEstudiantes.getModel()
                                .getValueAt(filaModelo, 0)
                                .toString();

                String cedula =
                        frmA.tblEstudiantes.getModel()
                                .getValueAt(filaModelo, 1)
                                .toString();

                int resp = JOptionPane.showConfirmDialog(frmA,
                        "¿Desea eliminar el estudiante seleccionado?",
                        "Confirmar eliminación",
                        JOptionPane.YES_NO_OPTION);

                if (resp == JOptionPane.YES_OPTION) {

                    if (estModel.eliminarEstudiante(
                            carnet, cedula)) {

                        JOptionPane.showMessageDialog(frmA,
                                "Estudiante eliminado correctamente");

                        actualizarTabla();

                    } else {

                        JOptionPane.showMessageDialog(frmA,
                                "No se pudo eliminar el estudiante");
                    }
                }

            } else {

                JOptionPane.showMessageDialog(frmA,
                        "Debe seleccionar un estudiante");
            }
        }

        // Guardar los datos del estudiante

        if (e.getSource() == frmB.btnGuardar) {

            if (!validarCampos()) {

                return;
            }

            try {

                estudiante.setCarnet(
                        frmB.txtCarnet.getText().trim());

                estudiante.setCedula(
                        frmB.txtCedula.getText().trim());

                estudiante.setNombre(
                        frmB.txtNombre.getText().trim());

                estudiante.setFechNac(
                        frmB.dpFechNac.getDate());

                estudiante.setDireccion(
                        frmB.txtDireccion.getText().trim());

                estudiante.setTelefono(
                        frmB.txtTelefono.getText().trim());

                estudiante.setEmail(
                        frmB.txtEmail.getText().trim());

                estudiante.setFechIngreso(
                        frmB.calFechIngreso.getSelectedDate());

                estudiante.setFechEgreso(
                        frmB.dpFechEgreso.getDate());

                Carreras carrera = (Carreras)
                        frmB.cmbCarrera.getSelectedItem();

                estudiante.setIdCarrera(
                        carrera.getIdCarrera());

                boolean resultado = false;

                if (operacion == 1) {

                    resultado =
                            estModel.insertarEstudiante(estudiante);
                }

                if (operacion == 2) {

                    resultado =
                            estModel.modificarEstudiante(estudiante);
                }

                if (resultado) {

                    JOptionPane.showMessageDialog(frmB,
                            "Estudiante guardado correctamente");

                    actualizarTabla();

                    limpiarVistaNuevo();

                    frmB.dispose();

                } else {

                    JOptionPane.showMessageDialog(frmB,
                            "No se pudo guardar el estudiante");
                }

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(frmB,
                        "Error al guardar estudiante: "
                        + ex.getMessage());
            }
        }

        // Limpiar el formulario

        if (e.getSource() == frmB.btnLimpiar) {

            if (operacion == 1) {

                limpiarVistaNuevo();

            } else {

                frmB.txtNombre.setText("");
                frmB.dpFechNac.setDate(null);
                frmB.txtDireccion.setText("");
                frmB.txtTelefono.setValue(null);
                frmB.txtEmail.setText("");

                frmB.calFechIngreso.setSelectedDate(
                        LocalDate.now());

                frmB.dpFechEgreso.setDate(null);
                frmB.cmbCarrera.setSelectedIndex(-1);
            }
        }

        // Cancelar la operación

        if (e.getSource() == frmB.btnCancelar) {

            limpiarVistaNuevo();

            frmB.dispose();
        }

        // Abrir el módulo de asignación de beneficios

        if (e.getSource() == frmA.btnBeneficios) {

            if (frmA.tblEstudiantes.getSelectedRowCount() == 1) {

                int fila = frmA.tblEstudiantes.getSelectedRow();

                int filaModelo =
                        frmA.tblEstudiantes
                                .convertRowIndexToModel(fila);

                String cedula =
                        frmA.tblEstudiantes.getModel()
                                .getValueAt(filaModelo, 1)
                                .toString();

                if (asigController != null) {

                    asigController.abrir(cedula);

                } else {

                    JOptionPane.showMessageDialog(frmA,
                            "El módulo de beneficios no está disponible");
                }

            } else {

                JOptionPane.showMessageDialog(frmA,
                        "Debe seleccionar un estudiante");
            }
        }
    }

    /**
     * Valida la información personal y académica
     * ingresada en el formulario de estudiantes.
     *
     * Comprueba los campos obligatorios, la longitud
     * de los datos, el formato del teléfono, el correo
     * electrónico y la selección de una carrera.
     *
     * También verifica que las fechas sean coherentes.
     * La fecha de egreso es opcional.
     *
     * @return true si todos los campos son válidos,
     * false si alguno contiene información incorrecta.
     */
    private boolean validarCampos() {

        String carnet = frmB.txtCarnet.getText().trim();
        String cedula = frmB.txtCedula.getText().trim();
        String nombre = frmB.txtNombre.getText().trim();
        String direccion = frmB.txtDireccion.getText().trim();
        String telefono = frmB.txtTelefono.getText().trim();
        String email = frmB.txtEmail.getText().trim();

        LocalDate nacimiento = frmB.dpFechNac.getDate();

        LocalDate ingreso =
                frmB.calFechIngreso.getSelectedDate();

        LocalDate egreso = frmB.dpFechEgreso.getDate();

        if (carnet.isEmpty()
                || cedula.isEmpty()
                || nombre.isEmpty()
                || direccion.isEmpty()
                || telefono.isEmpty()
                || email.isEmpty()) {

            JOptionPane.showMessageDialog(frmB,
                    "Debe completar todos los campos obligatorios");

            return false;
        }

        if (carnet.length() > 20
                || cedula.length() > 20
                || nombre.length() > 150
                || direccion.length() > 250
                || email.length() > 150) {

            JOptionPane.showMessageDialog(frmB,
                    "Uno o varios campos superan la longitud permitida");

            return false;
        }

        if (!telefono.matches("\\d{4}-\\d{4}")) {

            JOptionPane.showMessageDialog(frmB,
                    "Debe ingresar un teléfono válido");

            return false;
        }

        if (!email.matches(
                "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            JOptionPane.showMessageDialog(frmB,
                    "Debe ingresar un correo electrónico válido");

            return false;
        }

        if (nacimiento == null) {

            JOptionPane.showMessageDialog(frmB,
                    "Debe seleccionar la fecha de nacimiento");

            return false;
        }

        if (nacimiento.isAfter(LocalDate.now())) {

            JOptionPane.showMessageDialog(frmB,
                    "La fecha de nacimiento no puede ser futura");

            return false;
        }

        if (ingreso == null) {

            JOptionPane.showMessageDialog(frmB,
                    "Debe seleccionar la fecha de ingreso");

            return false;
        }

        if (ingreso.isBefore(nacimiento)) {

            JOptionPane.showMessageDialog(frmB,
                    "La fecha de ingreso no puede ser anterior "
                    + "a la fecha de nacimiento");

            return false;
        }

        if (egreso != null && egreso.isBefore(ingreso)) {

            JOptionPane.showMessageDialog(frmB,
                    "La fecha de egreso no puede ser anterior "
                    + "a la fecha de ingreso");

            return false;
        }

        if (frmB.cmbCarrera.getSelectedIndex() == -1) {

            JOptionPane.showMessageDialog(frmB,
                    "Debe seleccionar una carrera");

            return false;
        }

        return true;
    }

    /**
     * Actualiza la tabla de estudiantes con los
     * registros almacenados en la base de datos MySQL.
     *
     * También actualiza el campo que muestra
     * la cantidad de registros encontrados.
     */
    public void actualizarTabla() {

        modelT = estModel.mostrarEstudiantes();

        frmA.tblEstudiantes.setModel(modelT);

        frmA.txtRegs.setText(
                String.valueOf(modelT.getRowCount()));
    }

    /**
     * Limpia los campos del formulario utilizado
     * para registrar o modificar estudiantes.
     *
     * Restablece los datos personales, académicos,
     * fechas y selección de carrera.
     */
    public void limpiarVistaNuevo() {

        frmB.txtCarnet.setText("");
        frmB.txtCedula.setText("");
        frmB.txtNombre.setText("");
        frmB.dpFechNac.setDate(null);
        frmB.txtDireccion.setText("");
        frmB.txtTelefono.setValue(null);
        frmB.txtEmail.setText("");

        frmB.calFechIngreso.setSelectedDate(
                LocalDate.now());

        frmB.dpFechEgreso.setDate(null);
        frmB.cmbCarrera.setSelectedIndex(-1);

        frmB.txtCarnet.setEnabled(true);
        frmB.txtCedula.setEnabled(true);

        frmB.txtCedula.requestFocus();
    }

    /**
     * Gestiona el evento producido cuando el usuario
     * libera una tecla en el campo de búsqueda.
     *
     * Filtra los estudiantes según el texto ingresado
     * y actualiza la cantidad de registros encontrados.
     *
     * @param e Evento generado por el teclado.
     */
    @Override
    public void keyReleased(KeyEvent e) {

        if (e.getSource() == frmA.txtBuscar) {

            modelT = estModel.filtrarEstudiantes(
                    frmA.txtBuscar.getText().trim());

            frmA.tblEstudiantes.setModel(modelT);

            frmA.txtRegs.setText(
                    String.valueOf(modelT.getRowCount()));
        }
    }

    /**
     * Actualiza los registros cuando el formulario
     * principal de estudiantes se convierte en
     * la ventana activa.
     *
     * @param e Evento generado por la ventana.
     */
    @Override
    public void windowActivated(WindowEvent e) {

        if (e.getSource() == frmA) {

            actualizarTabla();
        }
    }

    /**
     * Evento ejecutado al presionar una tecla.
     *
     * @param e Evento generado por el teclado.
     */
    @Override
    public void keyPressed(KeyEvent e) {
    }

    /**
     * Evento ejecutado al escribir un carácter.
     *
     * @param e Evento generado por el teclado.
     */
    @Override
    public void keyTyped(KeyEvent e) {
    }

    /**
     * Evento ejecutado al abrir una ventana.
     *
     * @param e Evento generado por la ventana.
     */
    @Override
    public void windowOpened(WindowEvent e) {
    }

    /**
     * Evento ejecutado cuando se solicita cerrar
     * una ventana.
     *
     * @param e Evento generado por la ventana.
     */
    @Override
    public void windowClosing(WindowEvent e) {
    }

    /**
     * Evento ejecutado después de cerrar una ventana.
     *
     * @param e Evento generado por la ventana.
     */
    @Override
    public void windowClosed(WindowEvent e) {
    }

    /**
     * Evento ejecutado cuando una ventana se minimiza.
     *
     * @param e Evento generado por la ventana.
     */
    @Override
    public void windowIconified(WindowEvent e) {
    }

    /**
     * Evento ejecutado cuando una ventana se restaura
     * después de haber sido minimizada.
     *
     * @param e Evento generado por la ventana.
     */
    @Override
    public void windowDeiconified(WindowEvent e) {
    }

    /**
     * Evento ejecutado cuando una ventana deja
     * de estar activa.
     *
     * @param e Evento generado por la ventana.
     */
    @Override
    public void windowDeactivated(WindowEvent e) {
    }
}
