
package pojo;

import java.time.LocalDate;

/**
 * Clase abstracta que representa la información personal
 * de una persona dentro del Sistema de Beneficios
 * Complementarios de la Universidad Técnica Nacional.
 *
 * Esta clase sirve como base para la clase Estudiante,
 * permitiendo reutilizar sus atributos y métodos mediante
 * el principio de herencia.
 *
 * @author Helder Chamorro y Gabriel
 * @version 1.0
 */
public abstract class persona {

    private String cedula;
    private String nombre;
    private LocalDate fechNac;
    private String direccion;
    private String telefono;
    private String email;

    /**
     * Constructor vacío de la clase Persona.
     * Permite inicializar los atributos posteriormente
     * mediante los métodos set.
     */
    public persona() {
    }

    /**
     * Constructor que inicializa todos los atributos
     * correspondientes a los datos personales.
     *
     * @param cedula Número de identificación de la persona.
     * @param nombre Nombre completo de la persona.
     * @param fechNac Fecha de nacimiento de la persona.
     * @param direccion Dirección de residencia.
     * @param telefono Número telefónico de contacto.
     * @param email Correo electrónico de la persona.
     */
    public persona(String cedula, String nombre,
            LocalDate fechNac, String direccion,
            String telefono, String email) {

        this.cedula = cedula;
        this.nombre = nombre;
        this.fechNac = fechNac;
        this.direccion = direccion;
        this.telefono = telefono;
        this.email = email;
    }

    /**
     * Obtiene el número de identificación de la persona.
     *
     * @return Número de cédula.
     */
    public String getCedula() {
        return cedula;
    }

    /**
     * Establece el número de identificación de la persona.
     *
     * @param cedula Número de cédula.
     */
    public void setCedula(String cedula) {
        this.cedula = cedula;
    }

    /**
     * Obtiene el nombre completo de la persona.
     *
     * @return Nombre completo.
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Establece el nombre completo de la persona.
     *
     * @param nombre Nombre completo.
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /**
     * Obtiene la fecha de nacimiento de la persona.
     *
     * @return Fecha de nacimiento.
     */
    public LocalDate getFechNac() {
        return fechNac;
    }

    /**
     * Establece la fecha de nacimiento de la persona.
     *
     * @param fechNac Fecha de nacimiento.
     */
    public void setFechNac(LocalDate fechNac) {
        this.fechNac = fechNac;
    }

    /**
     * Obtiene la dirección de residencia de la persona.
     *
     * @return Dirección de residencia.
     */
    public String getDireccion() {
        return direccion;
    }

    /**
     * Establece la dirección de residencia de la persona.
     *
     * @param direccion Dirección de residencia.
     */
    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    /**
     * Obtiene el número telefónico de la persona.
     *
     * @return Número telefónico.
     */
    public String getTelefono() {
        return telefono;
    }

    /**
     * Establece el número telefónico de la persona.
     *
     * @param telefono Número telefónico.
     */
    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    /**
     * Obtiene el correo electrónico de la persona.
     *
     * @return Correo electrónico.
     */
    public String getEmail() {
        return email;
    }

    /**
     * Establece el correo electrónico de la persona.
     *
     * @param email Correo electrónico.
     */
    public void setEmail(String email) {
        this.email = email;
    }
}
