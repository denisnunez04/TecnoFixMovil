/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package modelo;

/**
 *
 * @author lab.infovs
 */
public class Smartphone extends EquipoReparacion {

    private String sistemaOperativo;
    private boolean cambioPantalla;

    public Smartphone(String nombreCliente,
            String fallaReportada, Urgencia urgencia,
            int horasManoObra, boolean respaldoDatos,
            boolean limpiezaInterna, String sistemaOperativo,
            boolean cambioPantalla) {

        super(nombreCliente, fallaReportada, urgencia,
                horasManoObra, respaldoDatos, limpiezaInterna);

        setSistemaOperativo(sistemaOperativo);
        setCambioPantalla(cambioPantalla);
    }

    public String getSistemaOperativo() {
        return this.sistemaOperativo;
    }

    public void setSistemaOperativo(String sistemaOperativo) {

        if (!"Android".equals(sistemaOperativo) &&
                !"iOS".equals(sistemaOperativo)) {

            throw new IllegalArgumentException(
                    "El sistema operativo debe ser Android o iOS");
        }

        this.sistemaOperativo = sistemaOperativo;
    }

    public boolean getCambioPantalla() {
        return this.cambioPantalla;
    }

    public void setCambioPantalla(boolean cambioPantalla) {
        this.cambioPantalla = cambioPantalla;
    }

    @Override
    public double calcularPresupuesto() {

        double subtotal = getHorasManoObra() * 250;

        if (this.cambioPantalla) {
            subtotal += 1800;
        }

        return aplicarServiciosYUrgencia(subtotal);
    }

    @Override
    public String getEspecificacionTecnica() {

        if (this.cambioPantalla) {
            return this.sistemaOperativo + " - Cambio de pantalla";
        }

        return this.sistemaOperativo + " - Sin cambio de pantalla";
    }

    @Override
    public String getTipoEquipo() {
        return "Smartphone";
    }

}