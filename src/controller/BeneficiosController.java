
package controller;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.math.BigDecimal;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import model.DataBase.BeneficiosModel;
import pojo.Beneficios;
import view.FrmBeneficiosView;
import view.FrmNuevoBeneficioView;

/**
 * Clase encargada de controlar las operaciones CRUD
 * de los beneficios económicos del Sistema de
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
public class BeneficiosController implements ActionListener,
        KeyListener, WindowListener {

    private Beneficios beneficio;
    private BeneficiosModel benModel;
    private FrmBeneficiosView frmA;
    private FrmNuevoBeneficioView frmB;

    private int operacion;
    private DefaultTableModel modelT;

    /**
     * Constructor del controlador de beneficios.
     *
     * Inicializa el objeto POJO, el modelo y las vistas
     * correspondientes al módulo de beneficios.
     *
     * Registra los eventos de los botones, campos de
     * búsqueda y ventanas de la interfaz gráfica.
     *
     * @param ben Objeto Beneficios utilizado para almacenar
     * la información del beneficio.
     * @param model Modelo encargado de gestionar los
     * beneficios en la base de datos MySQL.
     * @param frmMain Formulario principal de beneficios.
     * @param frmNew Formulario utilizado para registrar
     * y modificar beneficios.
     */
    public BeneficiosController(Beneficios ben,
            BeneficiosModel model,
            FrmBeneficiosView frmMain,
            FrmNuevoBeneficioView frmNew) {

        this.beneficio = ben;
        this.benModel = model;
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
     * para registrar o modificar beneficios.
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
     * de los formularios de beneficios.
     *
     * Permite registrar, modificar y eliminar beneficios,
     * limpiar los campos y cancelar las operaciones.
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

        if (e.getSource() == frmA.btnNuevo) {

            operacion = 1;

            limpiarVistaNuevo();

            iniciarVistaNuevo("Nuevo Beneficio");
        }

        if (e.getSource() == frmA.btnEditar) {

            if (frmA.tblBeneficios.getSelectedRowCount() == 1) {

                operacion = 2;

                int fila = frmA.tblBeneficios.getSelectedRow();

                frmB.txtIdBeneficio.setText(
                        frmA.tblBeneficios
                                .getValueAt(fila, 0).toString());

                frmB.txtNomBeneficio.setText(
                        frmA.tblBeneficios
                                .getValueAt(fila, 1).toString());

                frmB.txtDescripcion.setText(
                        frmA.tblBeneficios
                                .getValueAt(fila, 2).toString());

                frmB.txtMontoBeneficio.setText(
                        frmA.tblBeneficios
                                .getValueAt(fila, 3).toString());

                iniciarVistaNuevo("Modificar Beneficio");

            } else {

                JOptionPane.showMessageDialog(frmA,
                        "Debe seleccionar un beneficio");
            }
        }

        if (e.getSource() == frmA.btnEliminar) {

            if (frmA.tblBeneficios.getSelectedRowCount() == 1) {

                int fila = frmA.tblBeneficios.getSelectedRow();

                int idBeneficio = Integer.parseInt(
                        frmA.tblBeneficios
                                .getValueAt(fila, 0).toString());

                int resp = JOptionPane.showConfirmDialog(frmA,
                        "¿Desea eliminar el beneficio seleccionado?",
                        "Confirmar eliminación",
                        JOptionPane.YES_NO_OPTION);

                if (resp == JOptionPane.YES_OPTION) {

                    if (benModel.eliminarBeneficio(idBeneficio)) {

                        JOptionPane.showMessageDialog(frmA,
                                "Beneficio eliminado correctamente");

                        actualizarTabla();

                    } else {

                        JOptionPane.showMessageDialog(frmA,
                                "No se pudo eliminar el beneficio");
                    }
                }

            } else {

                JOptionPane.showMessageDialog(frmA,
                        "Debe seleccionar un beneficio");
            }
        }

        if (e.getSource() == frmB.btnGuardar) {

            if (!validarCampos()) {
                return;
            }

            try {

                beneficio.setNomBeneficio(
                        frmB.txtNomBeneficio.getText().trim());

                beneficio.setDescripcion(
                        frmB.txtDescripcion.getText().trim());

                beneficio.setMontoBeneficio(
                        new BigDecimal(
                                frmB.txtMontoBeneficio
                                        .getText().trim()));

                boolean resultado = false;

                if (operacion == 1) {

                    resultado =
                            benModel.insertarBeneficio(beneficio);
                }

                if (operacion == 2) {

                    beneficio.setIdBeneficio(
                            Integer.parseInt(
                                    frmB.txtIdBeneficio.getText()));

                    resultado =
                            benModel.modificarBeneficio(beneficio);
                }

                if (resultado) {

                    JOptionPane.showMessageDialog(frmB,
                            "Beneficio guardado correctamente");

                    actualizarTabla();

                    limpiarVistaNuevo();

                    frmB.dispose();

                } else {

                    JOptionPane.showMessageDialog(frmB,
                            "No se pudo guardar el beneficio");
                }

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(frmB,
                        "Error al guardar beneficio: "
                        + ex.getMessage());
            }
        }

        if (e.getSource() == frmB.btnLimpiar) {

            if (operacion == 1) {

                limpiarVistaNuevo();

            } else {

                frmB.txtNomBeneficio.setText("");
                frmB.txtDescripcion.setText("");
                frmB.txtMontoBeneficio.setText("");
            }
        }

        if (e.getSource() == frmB.btnCancelar) {

            limpiarVistaNuevo();

            frmB.dispose();
        }
    }

    /**
     * Valida la información ingresada en el formulario
     * de registro y modificación de beneficios.
     *
     * Comprueba que los campos obligatorios estén
     * completos, que el nombre y la descripción no
     * excedan la longitud permitida y que el monto
     * sea numérico, positivo y tenga como máximo
     * dos posiciones decimales.
     *
     * @return true si todos los campos son válidos,
     * false si alguno contiene información incorrecta.
     */
    private boolean validarCampos() {

        String nombre =
                frmB.txtNomBeneficio.getText().trim();

        String descripcion =
                frmB.txtDescripcion.getText().trim();

        String monto =
                frmB.txtMontoBeneficio.getText().trim();

        if (nombre.isEmpty() || descripcion.isEmpty()
                || monto.isEmpty()) {

            JOptionPane.showMessageDialog(frmB,
                    "Debe completar todos los campos");

            return false;
        }

        if (nombre.length() > 100) {

            JOptionPane.showMessageDialog(frmB,
                    "El nombre no puede superar los 100 caracteres");

            return false;
        }

        if (descripcion.length() > 250) {

            JOptionPane.showMessageDialog(frmB,
                    "La descripción no puede superar los 250 caracteres");

            return false;
        }

        if (!monto.matches("\\d+(\\.\\d{1,2})?")) {

            JOptionPane.showMessageDialog(frmB,
                    "Ingrese un monto numérico con máximo dos decimales");

            return false;
        }

        try {

            BigDecimal valor = new BigDecimal(monto);

            if (valor.compareTo(BigDecimal.ZERO) <= 0) {

                JOptionPane.showMessageDialog(frmB,
                        "El monto debe ser mayor que cero");

                return false;
            }

            if (valor.compareTo(
                    new BigDecimal("9999999999.99")) > 0) {

                JOptionPane.showMessageDialog(frmB,
                        "El monto supera el límite permitido");

                return false;
            }

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(frmB,
                    "Debe ingresar un monto válido");

            return false;
        }

        return true;
    }

    /**
     * Actualiza la tabla de beneficios económicos
     * con los registros almacenados en MySQL.
     *
     * También actualiza el campo que muestra la
     * cantidad de registros encontrados.
     */
    public void actualizarTabla() {

        modelT = benModel.mostrarBeneficios();

        frmA.tblBeneficios.setModel(modelT);

        frmA.txtRegs.setText(
                String.valueOf(modelT.getRowCount()));
    }

    /**
     * Limpia los campos del formulario utilizado
     * para registrar o modificar beneficios.
     *
     * Restablece el identificador, nombre,
     * descripción y monto del beneficio.
     */
    private void limpiarVistaNuevo() {

        frmB.txtIdBeneficio.setText("");

        frmB.txtNomBeneficio.setText("");

        frmB.txtDescripcion.setText("");

        frmB.txtMontoBeneficio.setText("");

        frmB.txtNomBeneficio.requestFocus();
    }

    /**
     * Gestiona el evento producido cuando el usuario
     * libera una tecla en el campo de búsqueda.
     *
     * Filtra los beneficios según el texto ingresado
     * y actualiza la cantidad de registros encontrados.
     *
     * @param e Evento generado por el teclado.
     */
    @Override
    public void keyReleased(KeyEvent e) {

        if (e.getSource() == frmA.txtBuscar) {

            modelT = benModel.filtrarBeneficios(
                    frmA.txtBuscar.getText().trim());

            frmA.tblBeneficios.setModel(modelT);

            frmA.txtRegs.setText(
                    String.valueOf(modelT.getRowCount()));
        }
    }

    /**
     * Actualiza los registros cuando el formulario
     * principal de beneficios se convierte en la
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
