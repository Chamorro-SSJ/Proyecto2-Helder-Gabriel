
package pojo;

import java.math.BigDecimal;

/**
 * Clase que representa los beneficios económicos
 * otorgados a los estudiantes de la Universidad
 * Técnica Nacional.
 *
 * Almacena el identificador, nombre, descripción
 * y monto correspondiente a cada beneficio.
 *
 * @author Helder Chamorro y Gabriel
 * @version 1.0
 */
public class Beneficios {

    private int idBeneficio;
    private String nomBeneficio;
    private String descripcion;
    private BigDecimal montoBeneficio;

    /**
     * Constructor vacío de la clase Beneficios.
     * Permite inicializar los atributos posteriormente
     * mediante los métodos set.
     */
    public Beneficios() {
    }

    /**
     * Constructor que inicializa todos los atributos
     * correspondientes al beneficio.
     *
     * @param idBeneficio Identificador único del beneficio.
     * @param nomBeneficio Nombre del beneficio.
     * @param descripcion Descripción del beneficio.
     * @param montoBeneficio Monto económico del beneficio.
     */
    public Beneficios(int idBeneficio, String nomBeneficio,
            String descripcion, BigDecimal montoBeneficio) {

        this.idBeneficio = idBeneficio;
        this.nomBeneficio = nomBeneficio;
        this.descripcion = descripcion;
        this.montoBeneficio = montoBeneficio;
    }

    /**
     * Obtiene el identificador del beneficio.
     *
     * @return Identificador único del beneficio.
     */
    public int getIdBeneficio() {
        return idBeneficio;
    }

    /**
     * Establece el identificador del beneficio.
     *
     * @param idBeneficio Identificador del beneficio.
     */
    public void setIdBeneficio(int idBeneficio) {
        this.idBeneficio = idBeneficio;
    }

    /**
     * Obtiene el nombre del beneficio.
     *
     * @return Nombre del beneficio.
     */
    public String getNomBeneficio() {
        return nomBeneficio;
    }

    /**
     * Establece el nombre del beneficio.
     *
     * @param nomBeneficio Nombre del beneficio.
     */
    public void setNomBeneficio(String nomBeneficio) {
        this.nomBeneficio = nomBeneficio;
    }

    /**
     * Obtiene la descripción del beneficio.
     *
     * @return Descripción del beneficio.
     */
    public String getDescripcion() {
        return descripcion;
    }

    /**
     * Establece la descripción del beneficio.
     *
     * @param descripcion Descripción del beneficio.
     */
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    /**
     * Obtiene el monto económico del beneficio.
     *
     * @return Monto del beneficio expresado en BigDecimal.
     */
    public BigDecimal getMontoBeneficio() {
        return montoBeneficio;
    }

    /**
     * Establece el monto económico del beneficio.
     *
     * @param montoBeneficio Monto económico del beneficio.
     */
    public void setMontoBeneficio(BigDecimal montoBeneficio) {
        this.montoBeneficio = montoBeneficio;
    }

    /**
     * Devuelve una representación textual del beneficio.
     *
     * @return Nombre del beneficio.
     */
    @Override
    public String toString() {
        return nomBeneficio;
    }
}
