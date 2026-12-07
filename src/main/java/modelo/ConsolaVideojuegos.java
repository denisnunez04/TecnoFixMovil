/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

/**
 *
 * @author ADMIN 2
 */
public class ConsolaVideojuegos extends EquipoReparacion {

    private int cantidadControles;

    public ConsolaVideojuegos(String nombreCliente,
            String fallaReportada, Urgencia urgencia,
            int horasManoObra, boolean respaldoDatos,
            boolean limpiezaInterna, int cantidadControles) {

        super(nombreCliente, fallaReportada, urgencia,
                horasManoObra, respaldoDatos, limpiezaInterna);

        setCantidadControles(cantidadControles);
    }

    public int getCantidadControles() {
        return this.cantidadControles;
    }

    public void setCantidadControles(int cantidadControles) {

        if (cantidadControles < 0 || cantidadControles > 4) {
            throw new IllegalArgumentException(
                    "La cantidad de controles debe estar entre 0 y 4");
        }

        this.cantidadControles = cantidadControles;
    }

    @Override
    public double calcularPresupuesto() {

        double subtotal = getHorasManoObra() * 300;

        subtotal += this.cantidadControles * 150;

        return aplicarServiciosYUrgencia(subtotal);
    }

    @Override
    public String getEspecificacionTecnica() {

        return "Controles a revisar: " + this.cantidadControles;
    }

    @Override
    public String getTipoEquipo() {
        return "Consola de Videojuegos";
    }

}