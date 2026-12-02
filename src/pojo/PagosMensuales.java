
package pojo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * Clase que representa los pagos mensuales de los
 * estudiantes beneficiados de la Universidad
 * Técnica Nacional.
 *
 * Almacena la información correspondiente al período
 * de pago, estudiante, total de beneficios, deducciones
 * y monto neto.
 *
 * @author Helder Chamorro y Gabriel
 * @version 1.0
 */
public class PagosMensuales {

    private int idPago;
    private LocalDate fechCreacion;
    private String mes;
    private int anio;
    private LocalDate fechaPago;
    private String estudiante;
    private BigDecimal totalBeneficios;
    private BigDecimal deducSeguro;
    private BigDecimal deducRenta;
    private BigDecimal pagoNeto;

    /**
     * Constructor vacío de la clase PagosMensuales.
     *
     * Inicializa la fecha de creación con la fecha
     * actual del sistema y los montos económicos en cero.
     */
    public PagosMensuales() {

        this.fechCreacion = LocalDate.now();
        this.totalBeneficios = BigDecimal.ZERO;
        this.deducSeguro = BigDecimal.ZERO;
        this.deducRenta = BigDecimal.ZERO;
        this.pagoNeto = BigDecimal.ZERO;
    }

    /**
     * Constructor que inicializa todos los atributos
     * correspondientes al pago mensual.
     *
     * @param idPago Identificador único del pago.
     * @param fechCreacion Fecha de creación del registro.
     * @param mes Mes correspondiente al pago.
     * @param anio Año correspondiente al pago.
     * @param fechaPago Fecha programada del pago.
     * @param estudiante Número de cédula del estudiante.
     * @param totalBeneficios Suma de los beneficios asignados.
     * @param deducSeguro Deducción correspondiente al seguro.
     * @param deducRenta Deducción correspondiente a la renta.
     * @param pagoNeto Monto final del pago mensual.
     */
    public PagosMensuales(int idPago, LocalDate fechCreacion,
            String mes, int anio, LocalDate fechaPago,
            String estudiante, BigDecimal totalBeneficios,
            BigDecimal deducSeguro, BigDecimal deducRenta,
            BigDecimal pagoNeto) {

        this.idPago = idPago;
        this.fechCreacion = fechCreacion;
        this.mes = mes;
        this.anio = anio;
        this.fechaPago = fechaPago;
        this.estudiante = estudiante;
        this.totalBeneficios = totalBeneficios;
        this.deducSeguro = deducSeguro;
        this.deducRenta = deducRenta;
        this.pagoNeto = pagoNeto;
    }

    /**
     * Obtiene el identificador del pago mensual.
     *
     * @return Identificador único del pago.
     */
    public int getIdPago() {
        return idPago;
    }

    /**
     * Establece el identificador del pago mensual.
     *
     * @param idPago Identificador del pago.
     */
    public void setIdPago(int idPago) {
        this.idPago = idPago;
    }

    /**
     * Obtiene la fecha de creación del pago mensual.
     *
     * @return Fecha de creación del registro.
     */
    public LocalDate getFechCreacion() {
        return fechCreacion;
    }

    /**
     * Establece la fecha de creación del pago mensual.
     *
     * @param fechCreacion Fecha de creación del registro.
     */
    public void setFechCreacion(LocalDate fechCreacion) {
        this.fechCreacion = fechCreacion;
    }

    /**
     * Obtiene el mes correspondiente al pago.
     *
     * @return Nombre del mes.
     */
    public String getMes() {
        return mes;
    }

    /**
     * Establece el mes correspondiente al pago.
     *
     * @param mes Nombre del mes.
     */
    public void setMes(String mes) {
        this.mes = mes;
    }

    /**
     * Obtiene el año correspondiente al pago.
     *
     * @return Año de la planilla.
     */
    public int getAnio() {
        return anio;
    }

    /**
     * Establece el año correspondiente al pago.
     *
     * @param anio Año de la planilla.
     */
    public void setAnio(int anio) {
        this.anio = anio;
    }

    /**
     * Obtiene la fecha programada del pago.
     *
     * @return Fecha de pago.
     */
    public LocalDate getFechaPago() {
        return fechaPago;
    }

    /**
     * Establece la fecha programada del pago.
     *
     * @param fechaPago Fecha de pago.
     */
    public void setFechaPago(LocalDate fechaPago) {
        this.fechaPago = fechaPago;
    }

    /**
     * Obtiene el número de identificación del
     * estudiante beneficiado.
     *
     * @return Número de cédula del estudiante.
     */
    public String getEstudiante() {
        return estudiante;
    }

    /**
     * Establece el estudiante al que corresponde
     * el pago mensual.
     *
     * @param estudiante Número de cédula del estudiante.
     */
    public void setEstudiante(String estudiante) {
        this.estudiante = estudiante;
    }

    /**
     * Obtiene la suma de los beneficios económicos
     * asignados al estudiante.
     *
     * @return Total de beneficios.
     */
    public BigDecimal getTotalBeneficios() {
        return totalBeneficios;
    }

    /**
     * Establece la suma de los beneficios económicos
     * asignados al estudiante.
     *
     * @param totalBeneficios Total de beneficios.
     */
    public void setTotalBeneficios(BigDecimal totalBeneficios) {
        this.totalBeneficios = totalBeneficios;
    }

    /**
     * Obtiene el monto correspondiente a la deducción
     * del seguro del 10 %.
     *
     * @return Monto de la deducción del seguro.
     */
    public BigDecimal getDeducSeguro() {
        return deducSeguro;
    }

    /**
     * Establece el monto correspondiente a la
     * deducción del seguro.
     *
     * @param deducSeguro Monto de la deducción del seguro.
     */
    public void setDeducSeguro(BigDecimal deducSeguro) {
        this.deducSeguro = deducSeguro;
    }

    /**
     * Obtiene el monto correspondiente a la deducción
     * de renta del 5 %.
     *
     * @return Monto de la deducción de renta.
     */
    public BigDecimal getDeducRenta() {
        return deducRenta;
    }

    /**
     * Establece el monto correspondiente a la
     * deducción de renta.
     *
     * @param deducRenta Monto de la deducción de renta.
     */
    public void setDeducRenta(BigDecimal deducRenta) {
        this.deducRenta = deducRenta;
    }

    /**
     * Obtiene el monto neto correspondiente al
     * pago mensual del estudiante.
     *
     * @return Monto final después de las deducciones.
     */
    public BigDecimal getPagoNeto() {
        return pagoNeto;
    }

    /**
     * Establece el monto neto del pago mensual.
     *
     * @param pagoNeto Monto final del pago.
     */
    public void setPagoNeto(BigDecimal pagoNeto) {
        this.pagoNeto = pagoNeto;
    }

    /**
     * Calcula las deducciones y el pago neto mensual
     * correspondiente al estudiante.
     *
     * Aplica una deducción del 10 % por concepto de
     * seguro y un 5 % por concepto de renta sobre
     * el total de beneficios asignados.
     *
     * Utiliza BigDecimal y redondeo HALF_UP para
     * mantener dos posiciones decimales en los
     * resultados económicos.
     */
    public void calcularPago() {

        deducSeguro = totalBeneficios
                .multiply(new BigDecimal("0.10"))
                .setScale(2, RoundingMode.HALF_UP);

        deducRenta = totalBeneficios
                .multiply(new BigDecimal("0.05"))
                .setScale(2, RoundingMode.HALF_UP);

        pagoNeto = totalBeneficios
                .subtract(deducSeguro)
                .subtract(deducRenta)
                .setScale(2, RoundingMode.HALF_UP);
    }
}
