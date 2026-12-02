

package proyecto2;

import controller.MainController;
import javax.swing.SwingUtilities;
import view.FrmPrincipalView;

/**
 * Clase principal del Sistema de Beneficios
 * Complementarios de la Universidad Técnica Nacional.
 *
 * Se encarga de iniciar la ejecución de la aplicación,
 * crear el formulario principal e inicializar el
 * controlador principal del sistema.
 *
 * El proyecto utiliza la arquitectura MVC, Java Swing
 * para la interfaz gráfica y MySQL para el
 * almacenamiento de la información.
 *
 * @author Helder Chamorro y Gabriel
 * @version 1.0
 */
public class Proyecto2 {

    /**
     * Método principal encargado de iniciar la
     * ejecución del sistema.
     *
     * Utiliza SwingUtilities.invokeLater para ejecutar
     * la interfaz gráfica dentro del hilo de eventos
     * de Java Swing.
     *
     * Crea una instancia del formulario principal
     * y la proporciona al controlador principal.
     *
     * @param args Argumentos de la línea de comandos.
     */
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            FrmPrincipalView frmPrincipal =
                    new FrmPrincipalView();

            MainController controller =
                    new MainController(frmPrincipal);
        });
    }
}
