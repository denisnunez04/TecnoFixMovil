/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */

package modelo;

/**
 *
 * @author lab.infovs
 */

import java.time.LocalDate;

public abstract class EquipoReparacion {

    private static int contador = 101;
    private final String codigoOrden;
    private String nombreCliente;
    private String fallaReportada;
    private Estado estado;
    private Urgencia urgencia;
    private int horasManoObra;
    private boolean respaldoDatos;
    private boolean limpiezaInterna;
    private final LocalDate fechaRecepcion;

    public EquipoReparacion(String nombreCliente,
            String fallaReportada, Urgencia urgencia,
            int horasManoObra, boolean respaldoDatos,
            boolean limpiezaInterna) {

        setNombreCliente(nombreCliente);
        setFallaReportada(fallaReportada);
        setEstado(Estado.RECIBIDO);
        setUrgencia(urgencia);
        setHorasManoObra(horasManoObra);
        setRespaldoDatos(respaldoDatos);
        setLimpiezaInterna(limpiezaInterna);

        this.codigoOrden = "ORD-" + contador;
        contador++;

        this.fechaRecepcion = LocalDate.now();
    }

    public String getCodigoOrden() {
        return this.codigoOrden;
    }

    public String getNombreCliente() {
        return this.nombreCliente;
    }

    public void setNombreCliente(String nombreCliente) {
        if (nombreCliente == null || nombreCliente.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre del cliente es obligatorio");
        }

        this.nombreCliente = nombreCliente;
    }

    public String getFallaReportada() {
        return this.fallaReportada;
    }

    public void setFallaReportada(String fallaReportada) {
        if (fallaReportada == null ||
                fallaReportada.trim().length() < 5) {

            throw new IllegalArgumentException(
                    "La falla debe tener al menos 5 caracteres");
        }

        this.fallaReportada = fallaReportada;
    }

    public Estado getEstado() {
        return this.estado;
    }

    public void setEstado(Estado estado) {
        if (estado == null) {
            throw new IllegalArgumentException(
                    "El estado es obligatorio");
        }

        this.estado = estado;
    }

    public Urgencia getUrgencia() {
        return this.urgencia;
    }

    public void setUrgencia(Urgencia urgencia) {
        if (urgencia == null) {
            throw new IllegalArgumentException(
                    "La urgencia es obligatoria");
        }

        this.urgencia = urgencia;
    }

    public int getHorasManoObra() {
        return this.horasManoObra;
    }

    public void setHorasManoObra(int horasManoObra) {
        if (horasManoObra < 1 || horasManoObra > 40) {
            throw new IllegalArgumentException(
                    "Las horas deben estar entre 1 y 40");
        }

        this.horasManoObra = horasManoObra;
    }

    public boolean getRespaldoDatos() {
        return this.respaldoDatos;
    }

    public void setRespaldoDatos(boolean respaldoDatos) {
        this.respaldoDatos = respaldoDatos;
    }

    public boolean getLimpiezaInterna() {
        return this.limpiezaInterna;
    }

    public void setLimpiezaInterna(boolean limpiezaInterna) {
        this.limpiezaInterna = limpiezaInterna;
    }

    public LocalDate getFechaRecepcion() {
        return this.fechaRecepcion;
    }

    public double aplicarServiciosYUrgencia(double subtotal) {

        if (this.respaldoDatos) {
            subtotal += 200;
        }

        if (this.limpiezaInterna) {
            subtotal += 150;
        }

        if (this.urgencia == Urgencia.GARANTIA) {
            return 0.0;
        }

        if (this.urgencia == Urgencia.PRIORITARIO) {
            subtotal += subtotal * 0.25;
        }

        return subtotal;
    }

    public abstract double calcularPresupuesto();

    public abstract String getEspecificacionTecnica();

    public abstract String getTipoEquipo();

}
