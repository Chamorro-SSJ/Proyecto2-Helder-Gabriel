
package pojo;

import java.time.LocalDate;

/**
 * Clase que representa a un estudiante de la Universidad
 * Técnica Nacional dentro del Sistema de Beneficios
 * Complementarios.
 *
 * Hereda los atributos y métodos de la clase Persona
 * e incorpora la información académica del estudiante.
 *
 * @author Helder Chamorro y Gabriel
 * @version 1.0
 */
public class Estudiante extends persona {

    private String carnet;
    private LocalDate fechIngreso;
    private LocalDate fechEgreso;
    private int idCarrera;

    /**
     * Constructor vacío de la clase Estudiante.
     * Permite inicializar los atributos posteriormente
     * mediante los métodos set.
     */
    public Estudiante() {
    }

    /**
     * Constructor que inicializa los datos personales
     * y académicos del estudiante.
     *
     * @param carnet Número de carnet del estudiante.
     * @param fechIngreso Fecha de ingreso a la universidad.
     * @param fechEgreso Fecha de egreso de la universidad.
     * @param idCarrera Identificador de la carrera.
     * @param cedula Número de identificación del estudiante.
     * @param nombre Nombre completo del estudiante.
     * @param fechNac Fecha de nacimiento.
     * @param direccion Dirección de residencia.
     * @param telefono Número telefónico de contacto.
     * @param email Correo electrónico del estudiante.
     */
    public Estudiante(String carnet, LocalDate fechIngreso,
            LocalDate fechEgreso, int idCarrera,
            String cedula, String nombre, LocalDate fechNac,
            String direccion, String telefono, String email) {

        super(cedula, nombre, fechNac, direccion, telefono, email);

        this.carnet = carnet;
        this.fechIngreso = fechIngreso;
        this.fechEgreso = fechEgreso;
        this.idCarrera = idCarrera;
    }

    /**
     * Obtiene el número de carnet del estudiante.
     *
     * @return Número de carnet.
     */
    public String getCarnet() {
        return carnet;
    }

    /**
     * Establece el número de carnet del estudiante.
     *
     * @param carnet Número de carnet.
     */
    public void setCarnet(String carnet) {
        this.carnet = carnet;
    }

    /**
     * Obtiene la fecha de ingreso del estudiante
     * a la universidad.
     *
     * @return Fecha de ingreso.
     */
    public LocalDate getFechIngreso() {
        return fechIngreso;
    }

    /**
     * Establece la fecha de ingreso del estudiante.
     *
     * @param fechIngreso Fecha de ingreso.
     */
    public void setFechIngreso(LocalDate fechIngreso) {
        this.fechIngreso = fechIngreso;
    }

    /**
     * Obtiene la fecha de egreso del estudiante.
     *
     * @return Fecha de egreso o null si el estudiante
     * todavía no ha egresado.
     */
    public LocalDate getFechEgreso() {
        return fechEgreso;
    }

    /**
     * Establece la fecha de egreso del estudiante.
     *
     * @param fechEgreso Fecha de egreso o null si
     * el estudiante continúa cursando su carrera.
     */
    public void setFechEgreso(LocalDate fechEgreso) {
        this.fechEgreso = fechEgreso;
    }

    /**
     * Obtiene el identificador de la carrera
     * que cursa el estudiante.
     *
     * @return Identificador de la carrera.
     */
    public int getIdCarrera() {
        return idCarrera;
    }

    /**
     * Establece el identificador de la carrera
     * asociada al estudiante.
     *
     * @param idCarrera Identificador de la carrera.
     */
    public void setIdCarrera(int idCarrera) {
        this.idCarrera = idCarrera;
    }
}
