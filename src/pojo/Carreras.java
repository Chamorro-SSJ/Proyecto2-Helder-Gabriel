
package pojo;

/**
 * Clase que representa las carreras universitarias
 * de la Universidad Técnica Nacional dentro del
 * Sistema de Beneficios Complementarios.
 *
 * Almacena el identificador, nombre y grado académico
 * correspondiente a cada carrera.
 *
 * @author Helder Chamorro y Gabriel
 * @version 1.0
 */
public class Carreras {

    private int idCarrera;
    private String nomCarrera;
    private String grado;

    /**
     * Constructor vacío de la clase Carreras.
     * Permite inicializar los atributos posteriormente
     * mediante los métodos set.
     */
    public Carreras() {
    }

    /**
     * Constructor que inicializa todos los atributos
     * de la carrera universitaria.
     *
     * @param idCarrera Identificador único de la carrera.
     * @param nomCarrera Nombre de la carrera.
     * @param grado Grado académico de la carrera.
     */
    public Carreras(int idCarrera, String nomCarrera,
            String grado) {

        this.idCarrera = idCarrera;
        this.nomCarrera = nomCarrera;
        this.grado = grado;
    }

    /**
     * Obtiene el identificador de la carrera.
     *
     * @return Identificador único de la carrera.
     */
    public int getIdCarrera() {
        return idCarrera;
    }

    /**
     * Establece el identificador de la carrera.
     *
     * @param idCarrera Identificador de la carrera.
     */
    public void setIdCarrera(int idCarrera) {
        this.idCarrera = idCarrera;
    }

    /**
     * Obtiene el nombre de la carrera universitaria.
     *
     * @return Nombre de la carrera.
     */
    public String getNomCarrera() {
        return nomCarrera;
    }

    /**
     * Establece el nombre de la carrera universitaria.
     *
     * @param nomCarrera Nombre de la carrera.
     */
    public void setNomCarrera(String nomCarrera) {
        this.nomCarrera = nomCarrera;
    }

    /**
     * Obtiene el grado académico de la carrera.
     *
     * @return Grado académico correspondiente.
     */
    public String getGrado() {
        return grado;
    }

    /**
     * Establece el grado académico de la carrera.
     *
     * @param grado Grado académico correspondiente.
     */
    public void setGrado(String grado) {
        this.grado = grado;
    }

    /**
     * Devuelve una representación textual de la carrera,
     * incluyendo su nombre y grado académico.
     *
     * Este método permite mostrar la información de
     * la carrera dentro del JComboBox de estudiantes.
     *
     * @return Nombre y grado académico de la carrera.
     */
    @Override
    public String toString() {
        return nomCarrera + " - " + grado;
    }
}
