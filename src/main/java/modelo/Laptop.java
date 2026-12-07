/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

/**
 *
 * @author ADMIN 2
 */
public class Laptop extends EquipoReparacion {

    private boolean esGamer;
    private boolean requiereRepuestoImportado;

    public Laptop(String nombreCliente,
            String fallaReportada, Urgencia urgencia,
            int horasManoObra, boolean respaldoDatos,
            boolean limpiezaInterna, boolean esGamer,
            boolean requiereRepuestoImportado) {

        super(nombreCliente, fallaReportada, urgencia,
                horasManoObra, respaldoDatos, limpiezaInterna);

        setEsGamer(esGamer);
        setRequiereRepuestoImportado(requiereRepuestoImportado);
    }

    public boolean getEsGamer() {
        return this.esGamer;
    }

    public void setEsGamer(boolean esGamer) {
        this.esGamer = esGamer;
    }

    public boolean getRequiereRepuestoImportado() {
        return this.requiereRepuestoImportado;
    }

    public void setRequiereRepuestoImportado(
            boolean requiereRepuestoImportado) {

        this.requiereRepuestoImportado = requiereRepuestoImportado;
    }

    @Override
    public double calcularPresupuesto() {

        double subtotal = getHorasManoObra() * 350;

        if (this.esGamer) {
            subtotal = getHorasManoObra() * 500;
        }

        if (this.requiereRepuestoImportado) {
            subtotal += 1200;
        }

        return aplicarServiciosYUrgencia(subtotal);
    }

    @Override
    public String getEspecificacionTecnica() {

        String especificacion = "Laptop normal";

        if (this.esGamer) {
            especificacion = "Laptop Gamer";
        }

        if (this.requiereRepuestoImportado) {
            especificacion += " - Repuesto importado";
        }

        return especificacion;
    }

    @Override
    public String getTipoEquipo() {
        return "Laptop";
    }

}