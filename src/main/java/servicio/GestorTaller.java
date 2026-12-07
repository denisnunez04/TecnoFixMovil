/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package servicio;

/**
 *
 * @author ADMIN 2
 */
import java.util.ArrayList;
import modelo.EquipoReparacion;
import modelo.Estado;

public class GestorTaller {

    private ArrayList<EquipoReparacion> ordenes;

    public GestorTaller() {
        this.ordenes = new ArrayList<>();
    }

    public void registrarOrden(EquipoReparacion equipo) {

        if (equipo == null) {
            throw new IllegalArgumentException(
                    "Debe ingresar un equipo valido");
        }

        this.ordenes.add(equipo);
    }

    public ArrayList<EquipoReparacion> getOrdenes() {
        return this.ordenes;
    }

    public EquipoReparacion buscarOrden(String codigoOrden) {

        for (EquipoReparacion equipo : this.ordenes) {

            if (equipo.getCodigoOrden().equals(codigoOrden)) {
                return equipo;
            }
        }

        return null;
    }

    public ArrayList<EquipoReparacion> filtrarPorEstado(
            Estado estado) {

        ArrayList<EquipoReparacion> resultado = new ArrayList<>();

        for (EquipoReparacion equipo : this.ordenes) {

            if (equipo.getEstado() == estado) {
                resultado.add(equipo);
            }
        }

        return resultado;
    }

    public void avanzarEstado(String codigoOrden) {

        EquipoReparacion equipo = buscarOrden(codigoOrden);

        if (equipo == null) {
            throw new IllegalArgumentException(
                    "No se encontro la orden");
        }

        if (equipo.getEstado() == Estado.RECIBIDO) {

            equipo.setEstado(Estado.EN_DIAGNOSTICO);

        } else if (equipo.getEstado() == Estado.EN_DIAGNOSTICO) {

            equipo.setEstado(Estado.LISTO_ENTREGA);

        } else {

            throw new IllegalArgumentException(
                    "El equipo ya esta listo para entrega");
        }
    }

    public double calcularRecaudacionTotal() {

        double total = 0;

        for (EquipoReparacion equipo : this.ordenes) {

            total += equipo.calcularPresupuesto();
        }

        return total;
    }

}