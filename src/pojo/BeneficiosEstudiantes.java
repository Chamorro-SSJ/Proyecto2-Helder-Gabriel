
package pojo;

/**
 * Clase que representa la asignación de beneficios
 * económicos a los estudiantes de la Universidad
 * Técnica Nacional.
 *
 * Establece la relación entre un estudiante y un
 * beneficio mediante sus respectivos identificadores.
 *
 * @author Helder Chamorro y Gabriel
 * @version 1.0
 */
public class BeneficiosEstudiantes {

    private int idBeneficioEstud;
    private String cedula;
    private int idBeneficio;

    /**
     * Constructor vacío de la clase BeneficiosEstudiantes.
     * Permite inicializar los atributos posteriormente
     * mediante los métodos set.
     */
    public BeneficiosEstudiantes() {
    }

    /**
     * Constructor que inicializa todos los atributos
     * correspondientes a la asignación de un beneficio.
     *
     * @param idBeneficioEstud Identificador único de la asignación.
     * @param cedula Número de identificación del estudiante.
     * @param idBeneficio Identificador del beneficio asignado.
     */
    public BeneficiosEstudiantes(int idBeneficioEstud,
            String cedula, int idBeneficio) {

        this.idBeneficioEstud = idBeneficioEstud;
        this.cedula = cedula;
        this.idBeneficio = idBeneficio;
    }

    /**
     * Obtiene el identificador de la asignación
     * del beneficio al estudiante.
     *
     * @return Identificador único de la asignación.
     */
    public int getIdBeneficioEstud() {
        return idBeneficioEstud;
    }

    /**
     * Establece el identificador de la asignación
     * del beneficio al estudiante.
     *
     * @param idBeneficioEstud Identificador de la asignación.
     */
    public void setIdBeneficioEstud(int idBeneficioEstud) {
        this.idBeneficioEstud = idBeneficioEstud;
    }

    /**
     * Obtiene el número de identificación del
     * estudiante beneficiado.
     *
     * @return Número de cédula del estudiante.
     */
    public String getCedula() {
        return cedula;
    }

    /**
     * Establece el número de identificación del
     * estudiante al que se asignará el beneficio.
     *
     * @param cedula Número de cédula del estudiante.
     */
    public void setCedula(String cedula) {
        this.cedula = cedula;
    }

    /**
     * Obtiene el identificador del beneficio
     * asignado al estudiante.
     *
     * @return Identificador del beneficio.
     */
    public int getIdBeneficio() {
        return idBeneficio;
    }

    /**
     * Establece el identificador del beneficio
     * que será asignado al estudiante.
     *
     * @param idBeneficio Identificador del beneficio.
     */
    public void setIdBeneficio(int idBeneficio) {
        this.idBeneficio = idBeneficio;
    }
}
