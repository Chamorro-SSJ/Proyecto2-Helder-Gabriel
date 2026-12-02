
package controller;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import model.DataBase.CarrerasModel;
import pojo.Carreras;
import view.FrmCarrerasView;
import view.FrmNuevaCarreraView;

/**
 * Clase encargada de controlar las operaciones CRUD
 * de las carreras universitarias del Sistema de
 * Beneficios Complementarios de la UTN.
 *
 * Gestiona los eventos de los formularios, valida
 * la información ingresada por el usuario y establece
 * la comunicación entre las vistas y el modelo.
 *
 * Forma parte del controlador de la arquitectura MVC.
 *
 * @author Helder Chamorro y Gabriel
 * @version 1.0
 */
public class CarrerasController implements ActionListener,
        KeyListener, WindowListener {

    private Carreras carrera;
    private CarrerasModel carModel;
    private FrmCarrerasView frmA;
    private FrmNuevaCarreraView frmB;

    private int operacion;
    private DefaultTableModel modelT;

    /**
     * Constructor del controlador de carreras.
     *
     * Inicializa el objeto POJO, el modelo y las vistas
     * correspondientes al módulo de carreras.
     *
     * Registra los eventos de los botones, campos de
     * búsqueda y ventanas de la interfaz gráfica.
     *
     * @param car Objeto Carreras utilizado para almacenar
     * la información de una carrera.
     * @param model Modelo encargado de gestionar la
     * información de las carreras en MySQL.
     * @param frmMain Formulario principal de carreras.
     * @param frmNew Formulario utilizado para registrar
     * y modificar carreras.
     */
    public CarrerasController(Carreras car,
            CarrerasModel model,
            FrmCarrerasView frmMain,
            FrmNuevaCarreraView frmNew) {

        this.carrera = car;
        this.carModel = model;
        this.frmA = frmMain;
        this.frmB = frmNew;

        this.frmA.btnNuevo.addActionListener(this);
        this.frmA.btnEditar.addActionListener(this);
        this.frmA.btnEliminar.addActionListener(this);

        this.frmA.txtBuscar.addKeyListener(this);

        this.frmB.btnGuardar.addActionListener(this);
        this.frmB.btnLimpiar.addActionListener(this);
        this.frmB.btnCancelar.addActionListener(this);

        this.frmA.addWindowListener(this);
        this.frmB.addWindowListener(this);
    }

    /**
     * Configura y muestra el formulario utilizado
     * para registrar o modificar carreras.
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
     * Gestiona los eventos generados por los botones
     * de los formularios de carreras.
     *
     * Permite registrar, modificar y eliminar carreras,
     * limpiar los campos y cancelar las operaciones.
     *
     * Utiliza la variable operacion para identificar
     * si se está realizando una inserción o modificación.
     *
     * El valor 1 representa una inserción y el valor 2
     * representa una modificación.
     *
     * @param e Evento generado por el componente
     * de la interfaz gráfica.
     */
    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == frmA.btnNuevo) {

            operacion = 1;

            limpiarVistaNuevo();

            iniciarVistaNuevo("Nueva Carrera");
        }

        if (e.getSource() == frmA.btnEditar) {

            if (frmA.tblCarreras.getSelectedRowCount() == 1) {

                operacion = 2;

                int fila = frmA.tblCarreras.getSelectedRow();

                frmB.txtIdCarrera.setText(
                        frmA.tblCarreras
                                .getValueAt(fila, 0).toString());

                frmB.txtNomCarrera.setText(
                        frmA.tblCarreras
                                .getValueAt(fila, 1).toString());

                frmB.cmbGrado.setSelectedItem(
                        frmA.tblCarreras
                                .getValueAt(fila, 2).toString());

                iniciarVistaNuevo("Modificar Carrera");

            } else {

                JOptionPane.showMessageDialog(frmA,
                        "Debe seleccionar una carrera");
            }
        }

        if (e.getSource() == frmA.btnEliminar) {

            if (frmA.tblCarreras.getSelectedRowCount() == 1) {

                int fila = frmA.tblCarreras.getSelectedRow();

                int idCarrera = Integer.parseInt(
                        frmA.tblCarreras
                                .getValueAt(fila, 0).toString());

                int resp = JOptionPane.showConfirmDialog(frmA,
                        "¿Desea eliminar la carrera seleccionada?",
                        "Confirmar eliminación",
                        JOptionPane.YES_NO_OPTION);

                if (resp == JOptionPane.YES_OPTION) {

                    if (carModel.eliminarCarrera(idCarrera)) {

                        JOptionPane.showMessageDialog(frmA,
                                "Carrera eliminada correctamente");

                        actualizarTabla();

                    } else {

                        JOptionPane.showMessageDialog(frmA,
                                "No se pudo eliminar la carrera");
                    }
                }

            } else {

                JOptionPane.showMessageDialog(frmA,
                        "Debe seleccionar una carrera");
            }
        }

        if (e.getSource() == frmB.btnGuardar) {

            if (frmB.txtNomCarrera.getText().trim().isEmpty()
                    || frmB.cmbGrado.getSelectedIndex() == -1) {

                JOptionPane.showMessageDialog(frmB,
                        "Debe completar todos los campos");

                return;
            }

            try {

                carrera.setNomCarrera(
                        frmB.txtNomCarrera.getText().trim());

                carrera.setGrado(
                        frmB.cmbGrado.getSelectedItem().toString());

                boolean resultado = false;

                if (operacion == 1) {

                    resultado =
                            carModel.insertarCarrera(carrera);
                }

                if (operacion == 2) {

                    carrera.setIdCarrera(Integer.parseInt(
                            frmB.txtIdCarrera.getText()));

                    resultado =
                            carModel.modificarCarrera(carrera);
                }

                if (resultado) {

                    JOptionPane.showMessageDialog(frmB,
                            "Carrera guardada correctamente");

                    actualizarTabla();

                    limpiarVistaNuevo();

                    frmB.dispose();

                } else {

                    JOptionPane.showMessageDialog(frmB,
                            "No se pudo guardar la carrera");
                }

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(frmB,
                        "Error al guardar carrera: "
                        + ex.getMessage());
            }
        }

        if (e.getSource() == frmB.btnLimpiar) {

            if (operacion == 1) {

                limpiarVistaNuevo();

            } else {

                frmB.txtNomCarrera.setText("");
                frmB.cmbGrado.setSelectedIndex(0);
            }
        }

        if (e.getSource() == frmB.btnCancelar) {

            limpiarVistaNuevo();

            frmB.dispose();
        }
    }

    /**
     * Actualiza la tabla de carreras universitarias
     * con los registros almacenados en MySQL.
     *
     * También actualiza el campo que muestra la
     * cantidad de registros encontrados.
     */
    public void actualizarTabla() {

        modelT = carModel.mostrarCarreras();

        frmA.tblCarreras.setModel(modelT);

        frmA.txtRegs.setText(
                String.valueOf(modelT.getRowCount()));
    }

    /**
     * Gestiona el evento producido cuando el usuario
     * libera una tecla en el campo de búsqueda.
     *
     * Filtra las carreras según el texto ingresado
     * y actualiza la cantidad de registros encontrados.
     *
     * @param e Evento generado por el teclado.
     */
    @Override
    public void keyReleased(KeyEvent e) {

        if (e.getSource() == frmA.txtBuscar) {

            modelT = carModel.filtrarCarreras(
                    frmA.txtBuscar.getText().trim());

            frmA.tblCarreras.setModel(modelT);

            frmA.txtRegs.setText(
                    String.valueOf(modelT.getRowCount()));
        }
    }

    /**
     * Limpia los campos del formulario utilizado
     * para registrar o modificar carreras.
     *
     * Restablece el identificador, el nombre y
     * la selección del grado académico.
     */
    private void limpiarVistaNuevo() {

        frmB.txtIdCarrera.setText("");

        frmB.txtNomCarrera.setText("");

        frmB.cmbGrado.setSelectedIndex(0);

        frmB.txtNomCarrera.requestFocus();
    }

    /**
     * Actualiza los registros cuando el formulario
     * principal de carreras se convierte en la
     * ventana activa.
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
     * No requiere una acción adicional en este módulo.
     *
     * @param e Evento generado por el teclado.
     */
    @Override
    public void keyPressed(KeyEvent e) {
    }

    /**
     * Evento ejecutado al escribir un carácter.
     * No requiere una acción adicional en este módulo.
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
