
package controller;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import model.DataBase.CarrerasModel;
import model.DataBase.BeneficiosModel;
import model.DataBase.EstudianteModel;
import model.DataBase.BeneficiosEstudiantesModel;
import model.DataBase.PagosMensualesModel;

import pojo.Carreras;
import pojo.Beneficios;
import pojo.Estudiante;

import view.FrmPrincipalView;
import view.FrmCarrerasView;
import view.FrmNuevaCarreraView;
import view.FrmBeneficiosView;
import view.FrmNuevoBeneficioView;
import view.FrmEstudianteView;
import view.FrmNuevoEstudianteView;
import view.FrmAsignarBeneficiosView;
import view.FrmPagosMensualesView;
import view.FrmPlanillaView;

/**
 * Controlador principal del Sistema de Beneficios
 * Complementarios de la Universidad Técnica Nacional.
 *
 * Se encarga de inicializar los modelos, las vistas
 * y los controladores correspondientes a cada módulo
 * del sistema.
 *
 * Gestiona los eventos de los botones y las opciones
 * del menú principal, permitiendo la navegación entre
 * los diferentes formularios de la aplicación.
 *
 * Forma parte del controlador de la arquitectura MVC.
 *
 * @author Helder Chamorro y Gabriel
 * @version 1.0
 */
public class MainController implements ActionListener {

    private FrmPrincipalView frmPrincipal;

    // Módulo Carreras

    Carreras car;
    CarrerasModel carModel;
    FrmCarrerasView frmCarMain;
    FrmNuevaCarreraView frmCarNew;
    CarrerasController carController;

    // Módulo Beneficios

    Beneficios ben;
    BeneficiosModel benModel;
    FrmBeneficiosView frmBenMain;
    FrmNuevoBeneficioView frmBenNew;
    BeneficiosController benController;

    // Módulo Estudiantes

    Estudiante est;
    EstudianteModel estModel;
    FrmEstudianteView frmEstMain;
    FrmNuevoEstudianteView frmEstNew;
    EstudianteController estController;

    // Módulo Asignación de Beneficios

    BeneficiosEstudiantesModel asigModel;
    FrmAsignarBeneficiosView frmAsignar;
    BeneficiosEstudiantesController asigController;

    // Módulo Pagos Mensuales

    PagosMensualesModel pagosModel;
    FrmPagosMensualesView frmPagos;
    FrmPlanillaView frmPlanilla;
    PagosMensualesController pagosController;

    /**
     * Constructor del controlador principal.
     *
     * Inicializa los objetos POJO, modelos, vistas
     * y controladores correspondientes a los módulos
     * del sistema.
     *
     * Registra los eventos de los botones y las opciones
     * del menú principal mediante ActionListener.
     *
     * Finalmente, inicializa y muestra el formulario
     * principal de la aplicación.
     *
     * @param frmPrincipal Formulario principal del sistema.
     */
    public MainController(FrmPrincipalView frmPrincipal) {

        this.frmPrincipal = frmPrincipal;

        // Inicializar módulo Carreras

        car = new Carreras();

        carModel = new CarrerasModel();

        frmCarMain = new FrmCarrerasView(
                frmPrincipal, false);

        frmCarNew = new FrmNuevaCarreraView(
                frmPrincipal, true);

        carController = new CarrerasController(
                car, carModel, frmCarMain, frmCarNew);

        // Inicializar módulo Beneficios

        ben = new Beneficios();

        benModel = new BeneficiosModel();

        frmBenMain = new FrmBeneficiosView(
                frmPrincipal, false);

        frmBenNew = new FrmNuevoBeneficioView(
                frmPrincipal, true);

        benController = new BeneficiosController(
                ben, benModel, frmBenMain, frmBenNew);

        // Inicializar módulo Estudiantes

        est = new Estudiante();

        estModel = new EstudianteModel();

        frmEstMain = new FrmEstudianteView(
                frmPrincipal, false);

        frmEstNew = new FrmNuevoEstudianteView(
                frmPrincipal, true);

        estController = new EstudianteController(
                est, estModel, frmEstMain, frmEstNew);

        // Inicializar módulo Asignación de Beneficios

        asigModel = new BeneficiosEstudiantesModel();

        frmAsignar = new FrmAsignarBeneficiosView(
                frmPrincipal, true);

        asigController = new BeneficiosEstudiantesController(
                asigModel, frmAsignar);

        estController.setAsignacionController(asigController);

        // Inicializar módulo Pagos Mensuales

        pagosModel = new PagosMensualesModel();

        frmPagos = new FrmPagosMensualesView(
                frmPrincipal, false);

        frmPlanilla = new FrmPlanillaView(
                frmPrincipal, true);

        pagosController = new PagosMensualesController(
                pagosModel, frmPagos, frmPlanilla);

        // Registrar eventos de los botones principales

        this.frmPrincipal.btnCarreras.addActionListener(this);

        this.frmPrincipal.btnBeneficios.addActionListener(this);

        this.frmPrincipal.btnEstudiantes.addActionListener(this);

        this.frmPrincipal.btnAsignarBeneficios.addActionListener(this);

        this.frmPrincipal.btnPagosMensuales.addActionListener(this);

        this.frmPrincipal.btnSalir.addActionListener(this);

        // Registrar eventos de las opciones del JMenuBar

        this.frmPrincipal.mniCarreras.addActionListener(this);

        this.frmPrincipal.mniBeneficios.addActionListener(this);

        this.frmPrincipal.mniEstudiantes.addActionListener(this);

        this.frmPrincipal.mniAsignarBeneficios.addActionListener(this);

        this.frmPrincipal.mniPagosMensuales.addActionListener(this);

        this.frmPrincipal.mniSalir.addActionListener(this);

        iniciarVistaPrincipal(
                "Sistema de Beneficios Complementarios - UTN");
    }

    /**
     * Configura e inicializa el formulario principal
     * de la aplicación.
     *
     * Establece el título de la ventana, la posiciona
     * en el centro de la pantalla y permite visualizarla.
     *
     * @param titulo Texto que se mostrará como título
     * del formulario principal.
     */
    private void iniciarVistaPrincipal(String titulo) {

        frmPrincipal.setTitle(titulo);

        frmPrincipal.setLocationRelativeTo(null);

        frmPrincipal.setVisible(true);
    }

    /**
     * Gestiona los eventos generados por los botones
     * y las opciones del menú principal.
     *
     * Identifica el componente que originó el evento
     * y ejecuta la acción correspondiente.
     *
     * Permite acceder a los módulos de Carreras,
     * Beneficios, Estudiantes, Asignación de Beneficios
     * y Pagos Mensuales.
     *
     * También permite finalizar la ejecución del sistema
     * mediante el botón o la opción Salir.
     *
     * @param e Evento generado por el componente
     * de la interfaz gráfica.
     */
    @Override
    public void actionPerformed(ActionEvent e) {

        // Abrir módulo Carreras

        if (e.getSource() == frmPrincipal.btnCarreras
                || e.getSource() == frmPrincipal.mniCarreras) {

            frmCarMain.setLocationRelativeTo(frmPrincipal);

            carController.actualizarTabla();

            frmCarMain.setVisible(true);
        }

        // Abrir módulo Beneficios

        if (e.getSource() == frmPrincipal.btnBeneficios
                || e.getSource() == frmPrincipal.mniBeneficios) {

            frmBenMain.setLocationRelativeTo(frmPrincipal);

            benController.actualizarTabla();

            frmBenMain.setVisible(true);
        }

        // Abrir módulo Estudiantes

        if (e.getSource() == frmPrincipal.btnEstudiantes
                || e.getSource() == frmPrincipal.mniEstudiantes) {

            frmEstMain.setLocationRelativeTo(frmPrincipal);

            estController.actualizarTabla();

            frmEstMain.setVisible(true);
        }

        // Abrir módulo Asignación de Beneficios

        if (e.getSource() == frmPrincipal.btnAsignarBeneficios
                || e.getSource() == frmPrincipal.mniAsignarBeneficios) {

            asigController.abrir(null);
        }

        // Abrir módulo Pagos Mensuales

        if (e.getSource() == frmPrincipal.btnPagosMensuales
                || e.getSource() == frmPrincipal.mniPagosMensuales) {

            pagosController.abrir();
        }

        // Finalizar la ejecución del sistema

        if (e.getSource() == frmPrincipal.btnSalir
                || e.getSource() == frmPrincipal.mniSalir) {

            frmPrincipal.dispose();

            System.exit(0);
        }
    }
}
