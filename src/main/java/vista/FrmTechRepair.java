package vista;

import java.util.ArrayList;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.awt.Font;
import javax.swing.JTextArea;
import javax.swing.JScrollPane;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import modelo.EquipoReparacion;
import modelo.Smartphone;
import modelo.Laptop;
import modelo.ConsolaVideojuegos;
import modelo.Estado;
import modelo.Urgencia;
import servicio.GestorTaller;

public class FrmTechRepair extends javax.swing.JFrame {

    private GestorTaller gestor;
    private DefaultTableModel modeloTabla;

    private ArrayList<DatosComprobante> comprobantes = new ArrayList<>();

    // Datos adicionales de cada orden, conservados mientras el programa está abierto.
    private static class DatosComprobante {
        private final String codigo;
        private final String detalles;

        public DatosComprobante(String codigo, String detalles) {
            this.codigo = codigo;
            this.detalles = detalles;
        }
    }

    public FrmTechRepair() {
        initComponents();
        gestor = new GestorTaller();
        modeloTabla = (DefaultTableModel) tblOrdenes.getModel();
        habilitarControles();
        actualizarTabla();
        btnComprobante.setToolTipText("Seleccione una orden para ver su comprobante");
    }

    private void habilitarControles() {
        String tipo = cmbTipoEquipo.getSelectedItem().toString();
        cmbSistemaOperativo.setEnabled(tipo.equals("Smartphone"));
        chkCambioPantalla.setEnabled(tipo.equals("Smartphone"));
        chkEsGamer.setEnabled(tipo.equals("Laptop"));
        chkRepuestoImportado.setEnabled(tipo.equals("Laptop"));
        spnCantidadControles.setEnabled(tipo.equals("Consola de Videojuegos"));
    }

    private Urgencia obtenerUrgencia() {
        if (rbPrioritario.isSelected()) {
            return Urgencia.PRIORITARIO;
        } else if (rbGarantia.isSelected()) {
            return Urgencia.GARANTIA;
        } else {
            return Urgencia.NORMAL;
        }
    }

    private EquipoReparacion crearEquipo() throws java.text.ParseException {
        String cliente = txtNombreCliente.getText().trim();
        String falla = txtFallaReportada.getText().trim();
        String tipo = cmbTipoEquipo.getSelectedItem().toString();
        Urgencia urgencia = obtenerUrgencia();
        spnHorasManoObra.commitEdit();
        int horas = (int) spnHorasManoObra.getValue();
        boolean respaldo = chkRespaldoDatos.isSelected();
        boolean limpieza = chkLimpiezaInterna.isSelected();

        if (tipo.equals("Smartphone")) {
            String sistema = cmbSistemaOperativo.getSelectedItem().toString();
            boolean pantalla = chkCambioPantalla.isSelected();
            return new Smartphone(cliente, falla, urgencia, horas,
                    respaldo, limpieza, sistema, pantalla);
        } else if (tipo.equals("Laptop")) {
            boolean gamer = chkEsGamer.isSelected();
            boolean repuesto = chkRepuestoImportado.isSelected();
            return new Laptop(cliente, falla, urgencia, horas,
                    respaldo, limpieza, gamer, repuesto);
        } else {
            spnCantidadControles.commitEdit();
            int controles = (int) spnCantidadControles.getValue();
            return new ConsolaVideojuegos(cliente, falla, urgencia, horas,
                    respaldo, limpieza, controles);
        }
    }

    private String formatoMoneda(double monto) {
        return String.format("L %,.2f", monto);
    }

    private void actualizarTabla() {
        modeloTabla.setRowCount(0);
        String filtro = cmbFiltroEstado.getSelectedItem().toString();
        ArrayList<EquipoReparacion> ordenes;

        if (filtro.equals("TODOS")) {
            ordenes = gestor.getOrdenes();
        } else {
            ordenes = gestor.filtrarPorEstado(Estado.valueOf(filtro));
        }

        for (EquipoReparacion equipo : ordenes) {
            Object[] fila = {
                equipo.getCodigoOrden(),
                equipo.getNombreCliente(),
                equipo.getTipoEquipo(),
                equipo.getEspecificacionTecnica(),
                equipo.getUrgencia(),
                equipo.getEstado(),
                formatoMoneda(equipo.calcularPresupuesto())
            };
            modeloTabla.addRow(fila);
        }
        lblRecaudacionTotal.setText(formatoMoneda(gestor.calcularRecaudacionTotal()));
    }

    private void limpiarCampos() {
        txtNombreCliente.setText("");
        txtFallaReportada.setText("");
        cmbTipoEquipo.setSelectedIndex(0);
        cmbSistemaOperativo.setSelectedIndex(0);
        spnHorasManoObra.setValue(1);
        spnCantidadControles.setValue(0);
        chkCambioPantalla.setSelected(false);
        chkEsGamer.setSelected(false);
        chkRepuestoImportado.setSelected(false);
        chkRespaldoDatos.setSelected(false);
        chkLimpiezaInterna.setSelected(false);
        rbNormal.setSelected(true);
        lblPresupuestoValor.setText("L 0.00");
        habilitarControles();
        txtNombreCliente.requestFocusInWindow();
    }

    private void cmbTipoEquipoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbTipoEquipoActionPerformed
        habilitarControles();
    }//GEN-LAST:event_cmbTipoEquipoActionPerformed

    private void btnRegistrarOrdenActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistrarOrdenActionPerformed
        try {
            EquipoReparacion equipo = crearEquipo();
            String detalles = obtenerDetallesComprobante();
            gestor.registrarOrden(equipo);
            comprobantes.add(new DatosComprobante(equipo.getCodigoOrden(), detalles));
            cmbFiltroEstado.setSelectedIndex(0);
            actualizarTabla();
            limpiarCampos();
            lblPresupuestoValor.setText(formatoMoneda(equipo.calcularPresupuesto()));
            JOptionPane.showMessageDialog(this,
                    "Orden registrada: " + equipo.getCodigoOrden());
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Datos incorrectos", JOptionPane.ERROR_MESSAGE);
        } catch (java.text.ParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "Revise las horas (1 a 40) y controles (0 a 4).",
                    "Datos incorrectos", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnRegistrarOrdenActionPerformed

    private void cmbFiltroEstadoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbFiltroEstadoActionPerformed
        actualizarTabla();
    }//GEN-LAST:event_cmbFiltroEstadoActionPerformed

    private void btnAvanzarEstadoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAvanzarEstadoActionPerformed
        int fila = tblOrdenes.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una orden en la tabla.");
            return;
        }
        int filaModelo = tblOrdenes.convertRowIndexToModel(fila);
        String codigo = modeloTabla.getValueAt(filaModelo, 0).toString();
        try {
            gestor.avanzarEstado(codigo);
            actualizarTabla();
            JOptionPane.showMessageDialog(this, "Estado actualizado correctamente.");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "No se pudo avanzar", JOptionPane.WARNING_MESSAGE);
        }
    }//GEN-LAST:event_btnAvanzarEstadoActionPerformed

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        limpiarCampos();
    }//GEN-LAST:event_btnLimpiarActionPerformed

    private String obtenerDetallesComprobante() {
        String fecha = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        return "Fecha de recepción: " + fecha + "\n"
                + "Falla reportada: " + txtFallaReportada.getText().trim() + "\n"
                + "Horas de mano de obra: " + spnHorasManoObra.getValue() + "\n"
                + "Respaldo de datos: " + (chkRespaldoDatos.isSelected() ? "Sí" : "No") + "\n"
                + "Limpieza interna: " + (chkLimpiezaInterna.isSelected() ? "Sí" : "No") + "\n";
    }

    private String buscarDetallesComprobante(String codigo) {
        for (DatosComprobante datos : comprobantes) {
            if (datos.codigo.equals(codigo)) {
                return datos.detalles;
            }
        }
        return "Datos adicionales no disponibles.\n";
    }

    private String construirComprobante(EquipoReparacion equipo) {
        return "TF  |  TecnoFix Móvil\n"
                + "CENTRO DE SERVICIO TÉCNICO\n"
                + "COMPROBANTE DE SERVICIO\n"
                + "------------------------------------------\n"
                + "Orden: " + equipo.getCodigoOrden() + "\n"
                + "Cliente: " + equipo.getNombreCliente() + "\n"
                + buscarDetallesComprobante(equipo.getCodigoOrden())
                + "Equipo: " + equipo.getTipoEquipo() + "\n"
                + "Especificación: " + equipo.getEspecificacionTecnica() + "\n"
                + "Urgencia: " + equipo.getUrgencia() + "\n"
                + "Estado actual: " + equipo.getEstado() + "\n"
                + "------------------------------------------\n"
                + "PRESUPUESTO ESTIMADO: " + formatoMoneda(equipo.calcularPresupuesto()) + "\n"
                + "\nGracias por confiar en nosotros.\n"
                + "Tu tecnología en buenas manos.";
    }

    private void btnComprobanteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnComprobanteActionPerformed
        int fila = tblOrdenes.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una orden en la tabla.");
            return;
        }
        int filaModelo = tblOrdenes.convertRowIndexToModel(fila);
        String codigo = modeloTabla.getValueAt(filaModelo, 0).toString();
        EquipoReparacion equipo = gestor.buscarOrden(codigo);
        if (equipo == null) {
            JOptionPane.showMessageDialog(this, "No se encontró la orden.");
            return;
        }
        JTextArea comprobante = new JTextArea(construirComprobante(equipo), 19, 46);
        comprobante.setEditable(false);
        comprobante.setFont(new Font("Monospaced", Font.PLAIN, 13));
        comprobante.setLineWrap(true);
        comprobante.setWrapStyleWord(true);
        comprobante.setCaretPosition(0);
        JScrollPane scroll = new JScrollPane(comprobante);
        JOptionPane.showMessageDialog(this, scroll,
                "TF | Comprobante de servicio", JOptionPane.PLAIN_MESSAGE);
    }//GEN-LAST:event_btnComprobanteActionPerformed

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        setTitle("TecnoFix Móvil | Gestión de Servicio Técnico");
        setDefaultCloseOperation(3);
        setResizable(false);
        
        grpUrgencia = new javax.swing.ButtonGroup();
        pnlPrincipal = new javax.swing.JPanel();
        pnlEncabezado = new javax.swing.JPanel();
        lblLogo = new javax.swing.JLabel();
        lblTitulo = new javax.swing.JLabel();
        lblSubtitulo = new javax.swing.JLabel();
        lblModulo = new javax.swing.JLabel();
        pnlRegistro = new javax.swing.JPanel();
        lblRegistro = new javax.swing.JLabel();
        lblCliente = new javax.swing.JLabel();
        txtNombreCliente = new javax.swing.JTextField();
        lblFalla = new javax.swing.JLabel();
        txtFallaReportada = new javax.swing.JTextField();
        lblTipo = new javax.swing.JLabel();
        lblHoras = new javax.swing.JLabel();
        cmbTipoEquipo = new javax.swing.JComboBox<>();
        spnHorasManoObra = new javax.swing.JSpinner();
        lblRangoHoras = new javax.swing.JLabel();
        pnlServicio = new javax.swing.JPanel();
        lblServicio = new javax.swing.JLabel();
        lblSO = new javax.swing.JLabel();
        cmbSistemaOperativo = new javax.swing.JComboBox<>();
        chkCambioPantalla = new javax.swing.JCheckBox();
        chkEsGamer = new javax.swing.JCheckBox();
        chkRepuestoImportado = new javax.swing.JCheckBox();
        lblControles = new javax.swing.JLabel();
        spnCantidadControles = new javax.swing.JSpinner();
        lblRangoControles = new javax.swing.JLabel();
        chkRespaldoDatos = new javax.swing.JCheckBox();
        chkLimpiezaInterna = new javax.swing.JCheckBox();
        lblUrgencia = new javax.swing.JLabel();
        rbNormal = new javax.swing.JRadioButton();
        rbPrioritario = new javax.swing.JRadioButton();
        rbGarantia = new javax.swing.JRadioButton();
        pnlAcciones = new javax.swing.JPanel();
        btnRegistrarOrden = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        btnAvanzarEstado = new javax.swing.JButton();
        lblPresupuesto = new javax.swing.JLabel();
        lblPresupuestoValor = new javax.swing.JLabel();
        pnlOrdenes = new javax.swing.JPanel();
        lblOrdenes = new javax.swing.JLabel();
        lblFiltro = new javax.swing.JLabel();
        cmbFiltroEstado = new javax.swing.JComboBox<>();
        scpOrdenes = new javax.swing.JScrollPane();
        tblOrdenes = new javax.swing.JTable();
        pnlPie = new javax.swing.JPanel();
        lblPie = new javax.swing.JLabel();
        btnComprobante = new javax.swing.JButton();
        lblRecaudacion = new javax.swing.JLabel();
        lblRecaudacionTotal = new javax.swing.JLabel();
        
        pnlPrincipal.setBackground(new java.awt.Color(237, 242, 246));
        
        pnlEncabezado.setBackground(new java.awt.Color(20, 38, 62));
        
        lblLogo.setText("TF");
        lblLogo.setFont(new java.awt.Font("Dialog", 1, 27));
        lblLogo.setForeground(new java.awt.Color(128, 225, 228));
        lblLogo.setHorizontalAlignment(0);
        
        lblTitulo.setText("TecnoFix Móvil");
        lblTitulo.setFont(new java.awt.Font("Dialog", 1, 27));
        lblTitulo.setForeground(new java.awt.Color(255, 255, 255));
        
        lblSubtitulo.setText("CENTRO DE SERVICIO TÉCNICO");
        lblSubtitulo.setFont(new java.awt.Font("Dialog", 1, 12));
        lblSubtitulo.setForeground(new java.awt.Color(128, 225, 228));
        
        lblModulo.setText("GESTIÓN DE ÓRDENES");
        lblModulo.setFont(new java.awt.Font("Dialog", 1, 14));
        lblModulo.setForeground(new java.awt.Color(255, 255, 255));
        lblModulo.setHorizontalAlignment(4);
        
        pnlRegistro.setBackground(new java.awt.Color(255, 255, 255));
        
        lblRegistro.setText("01  /  Registro del equipo");
        lblRegistro.setFont(new java.awt.Font("Dialog", 1, 18));
        lblRegistro.setForeground(new java.awt.Color(20, 38, 62));
        
        lblCliente.setText("Nombre del cliente");
        lblCliente.setFont(new java.awt.Font("Dialog", 0, 13));
        lblCliente.setForeground(new java.awt.Color(36, 54, 74));
        
        txtNombreCliente.setFont(new java.awt.Font("Dialog", 0, 13));
        
        lblFalla.setText("Falla reportada");
        lblFalla.setFont(new java.awt.Font("Dialog", 0, 13));
        lblFalla.setForeground(new java.awt.Color(36, 54, 74));
        
        txtFallaReportada.setFont(new java.awt.Font("Dialog", 0, 13));
        
        lblTipo.setText("Tipo de equipo");
        lblTipo.setFont(new java.awt.Font("Dialog", 0, 13));
        lblTipo.setForeground(new java.awt.Color(36, 54, 74));
        
        lblHoras.setText("Horas de mano de obra");
        lblHoras.setFont(new java.awt.Font("Dialog", 0, 13));
        lblHoras.setForeground(new java.awt.Color(36, 54, 74));
        
        cmbTipoEquipo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Smartphone", "Laptop", "Consola de Videojuegos" }));
        cmbTipoEquipo.setFont(new java.awt.Font("Dialog", 0, 13));
        
        spnHorasManoObra.setModel(new javax.swing.SpinnerNumberModel(1, 1, 40, 1));
        spnHorasManoObra.setEnabled(true);
        
        lblRangoHoras.setText("Rango: 1 a 40 horas");
        lblRangoHoras.setFont(new java.awt.Font("Dialog", 0, 11));
        lblRangoHoras.setForeground(new java.awt.Color(83, 101, 121));
        
        pnlServicio.setBackground(new java.awt.Color(255, 255, 255));
        
        lblServicio.setText("02  /  Detalles del servicio");
        lblServicio.setFont(new java.awt.Font("Dialog", 1, 18));
        lblServicio.setForeground(new java.awt.Color(20, 38, 62));
        
        lblSO.setText("Sistema operativo");
        lblSO.setFont(new java.awt.Font("Dialog", 0, 13));
        lblSO.setForeground(new java.awt.Color(36, 54, 74));
        
        cmbSistemaOperativo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Android", "iOS" }));
        cmbSistemaOperativo.setFont(new java.awt.Font("Dialog", 0, 13));
        
        chkCambioPantalla.setText("Cambio de pantalla");
        chkCambioPantalla.setFont(new java.awt.Font("Dialog", 0, 13));
        chkCambioPantalla.setForeground(new java.awt.Color(36, 54, 74));
        chkCambioPantalla.setOpaque(false);
        chkCambioPantalla.setEnabled(true);
        
        chkEsGamer.setText("Es Laptop Gamer");
        chkEsGamer.setFont(new java.awt.Font("Dialog", 0, 13));
        chkEsGamer.setForeground(new java.awt.Color(36, 54, 74));
        chkEsGamer.setOpaque(false);
        chkEsGamer.setEnabled(false);
        
        chkRepuestoImportado.setText("Repuesto importado");
        chkRepuestoImportado.setFont(new java.awt.Font("Dialog", 0, 13));
        chkRepuestoImportado.setForeground(new java.awt.Color(36, 54, 74));
        chkRepuestoImportado.setOpaque(false);
        chkRepuestoImportado.setEnabled(false);
        
        lblControles.setText("Cantidad de controles");
        lblControles.setFont(new java.awt.Font("Dialog", 0, 13));
        lblControles.setForeground(new java.awt.Color(36, 54, 74));
        
        spnCantidadControles.setModel(new javax.swing.SpinnerNumberModel(0, 0, 4, 1));
        spnCantidadControles.setEnabled(false);
        
        lblRangoControles.setText("0 a 4");
        lblRangoControles.setFont(new java.awt.Font("Dialog", 0, 11));
        lblRangoControles.setForeground(new java.awt.Color(83, 101, 121));
        
        chkRespaldoDatos.setText("Respaldo de datos (+ L 200)");
        chkRespaldoDatos.setFont(new java.awt.Font("Dialog", 0, 13));
        chkRespaldoDatos.setForeground(new java.awt.Color(36, 54, 74));
        chkRespaldoDatos.setOpaque(false);
        chkRespaldoDatos.setEnabled(true);
        
        chkLimpiezaInterna.setText("Limpieza interna (+ L 150)");
        chkLimpiezaInterna.setFont(new java.awt.Font("Dialog", 0, 13));
        chkLimpiezaInterna.setForeground(new java.awt.Color(36, 54, 74));
        chkLimpiezaInterna.setOpaque(false);
        chkLimpiezaInterna.setEnabled(true);
        
        lblUrgencia.setText("Urgencia");
        lblUrgencia.setFont(new java.awt.Font("Dialog", 1, 13));
        lblUrgencia.setForeground(new java.awt.Color(20, 38, 62));
        
        rbNormal.setText("Normal");
        rbNormal.setFont(new java.awt.Font("Dialog", 0, 13));
        rbNormal.setForeground(new java.awt.Color(36, 54, 74));
        rbNormal.setOpaque(false);
        grpUrgencia.add(rbNormal);
        rbNormal.setSelected(true);
        
        rbPrioritario.setText("Prioritario");
        rbPrioritario.setFont(new java.awt.Font("Dialog", 0, 13));
        rbPrioritario.setForeground(new java.awt.Color(36, 54, 74));
        rbPrioritario.setOpaque(false);
        grpUrgencia.add(rbPrioritario);
        rbPrioritario.setSelected(false);
        
        rbGarantia.setText("Garantía");
        rbGarantia.setFont(new java.awt.Font("Dialog", 0, 13));
        rbGarantia.setForeground(new java.awt.Color(36, 54, 74));
        rbGarantia.setOpaque(false);
        grpUrgencia.add(rbGarantia);
        rbGarantia.setSelected(false);
        
        pnlAcciones.setBackground(new java.awt.Color(237, 242, 246));
        
        btnRegistrarOrden.setText("Registrar Orden");
        btnRegistrarOrden.setBackground(new java.awt.Color(0, 127, 139));
        btnRegistrarOrden.setForeground(new java.awt.Color(255, 255, 255));
        btnRegistrarOrden.setFont(new java.awt.Font("Dialog", 1, 13));
        btnRegistrarOrden.setFocusPainted(false);
        
        btnLimpiar.setText("Limpiar");
        btnLimpiar.setBackground(new java.awt.Color(255, 255, 255));
        btnLimpiar.setForeground(new java.awt.Color(20, 38, 62));
        btnLimpiar.setFont(new java.awt.Font("Dialog", 1, 13));
        btnLimpiar.setFocusPainted(false);
        
        btnAvanzarEstado.setText("Avanzar Estado");
        btnAvanzarEstado.setBackground(new java.awt.Color(20, 38, 62));
        btnAvanzarEstado.setForeground(new java.awt.Color(255, 255, 255));
        btnAvanzarEstado.setFont(new java.awt.Font("Dialog", 1, 13));
        btnAvanzarEstado.setFocusPainted(false);
        
        lblPresupuesto.setText("Último presupuesto");
        lblPresupuesto.setFont(new java.awt.Font("Dialog", 0, 12));
        lblPresupuesto.setForeground(new java.awt.Color(83, 101, 121));
        lblPresupuesto.setHorizontalAlignment(4);
        
        lblPresupuestoValor.setText("L 0.00");
        lblPresupuestoValor.setFont(new java.awt.Font("Dialog", 1, 27));
        lblPresupuestoValor.setForeground(new java.awt.Color(0, 127, 139));
        lblPresupuestoValor.setHorizontalAlignment(4);
        
        pnlOrdenes.setBackground(new java.awt.Color(255, 255, 255));
        
        lblOrdenes.setText("03  /  Órdenes de servicio");
        lblOrdenes.setFont(new java.awt.Font("Dialog", 1, 18));
        lblOrdenes.setForeground(new java.awt.Color(20, 38, 62));
        
        lblFiltro.setText("Filtrar por estado");
        lblFiltro.setFont(new java.awt.Font("Dialog", 0, 13));
        lblFiltro.setForeground(new java.awt.Color(83, 101, 121));
        
        cmbFiltroEstado.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "TODOS", "RECIBIDO", "EN_DIAGNOSTICO", "LISTO_ENTREGA" }));
        cmbFiltroEstado.setFont(new java.awt.Font("Dialog", 0, 13));
        
        
        tblOrdenes.setModel(new javax.swing.table.DefaultTableModel(new Object[][] {}, new String[] { "Orden", "Cliente", "Tipo", "Especificación", "Urgencia", "Estado", "Presupuesto" }) {
            @Override
            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return false;
            }
        });
        tblOrdenes.setRowHeight(25);
        tblOrdenes.setFont(new java.awt.Font("Dialog", 0, 12));
        tblOrdenes.setFillsViewportHeight(true);
        
        pnlPie.setBackground(new java.awt.Color(20, 38, 62));
        
        lblPie.setText("TecnoFix Móvil  |  Taller de reparaciones");
        lblPie.setFont(new java.awt.Font("Dialog", 0, 12));
        lblPie.setForeground(new java.awt.Color(255, 255, 255));
        
        btnComprobante.setText("Ver comprobante");
        btnComprobante.setBackground(new java.awt.Color(0, 127, 139));
        btnComprobante.setForeground(new java.awt.Color(255, 255, 255));
        btnComprobante.setFont(new java.awt.Font("Dialog", 1, 13));
        btnComprobante.setFocusPainted(false);
        
        lblRecaudacion.setText("Recaudación proyectada total");
        lblRecaudacion.setFont(new java.awt.Font("Dialog", 1, 13));
        lblRecaudacion.setForeground(new java.awt.Color(255, 255, 255));
        lblRecaudacion.setHorizontalAlignment(4);
        
        lblRecaudacionTotal.setText("L 0.00");
        lblRecaudacionTotal.setFont(new java.awt.Font("Dialog", 1, 24));
        lblRecaudacionTotal.setForeground(new java.awt.Color(128, 225, 228));
        lblRecaudacionTotal.setHorizontalAlignment(4);
        
        cmbTipoEquipo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbTipoEquipoActionPerformed(evt);
            }
        });
        btnRegistrarOrden.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRegistrarOrdenActionPerformed(evt);
            }
        });
        cmbFiltroEstado.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbFiltroEstadoActionPerformed(evt);
            }
        });
        btnAvanzarEstado.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAvanzarEstadoActionPerformed(evt);
            }
        });
        btnLimpiar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLimpiarActionPerformed(evt);
            }
        });
        btnComprobante.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnComprobanteActionPerformed(evt);
            }
        });
        javax.swing.GroupLayout pnlEncabezadoLayout = new javax.swing.GroupLayout(pnlEncabezado);
        pnlEncabezado.setLayout(pnlEncabezadoLayout);
        pnlEncabezadoLayout.setHorizontalGroup(
            pnlEncabezadoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(pnlEncabezadoLayout.createSequentialGroup()
                    .addGap(20)
                    .addComponent(lblLogo, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(930))
                .addGroup(pnlEncabezadoLayout.createSequentialGroup()
                    .addGap(80)
                    .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 480, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(440))
                .addGroup(pnlEncabezadoLayout.createSequentialGroup()
                    .addGap(82)
                    .addComponent(lblSubtitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 500, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(418))
                .addGroup(pnlEncabezadoLayout.createSequentialGroup()
                    .addGap(730)
                    .addComponent(lblModulo, javax.swing.GroupLayout.PREFERRED_SIZE, 245, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(25))
        );
        pnlEncabezadoLayout.setVerticalGroup(
            pnlEncabezadoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(pnlEncabezadoLayout.createSequentialGroup()
                    .addGap(15)
                    .addComponent(lblLogo, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(15))
                .addGroup(pnlEncabezadoLayout.createSequentialGroup()
                    .addGap(10)
                    .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(31))
                .addGroup(pnlEncabezadoLayout.createSequentialGroup()
                    .addGap(45)
                    .addComponent(lblSubtitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(12))
                .addGroup(pnlEncabezadoLayout.createSequentialGroup()
                    .addGap(25)
                    .addComponent(lblModulo, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(26))
        );
        
        javax.swing.GroupLayout pnlRegistroLayout = new javax.swing.GroupLayout(pnlRegistro);
        pnlRegistro.setLayout(pnlRegistroLayout);
        pnlRegistroLayout.setHorizontalGroup(
            pnlRegistroLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(pnlRegistroLayout.createSequentialGroup()
                    .addGap(14)
                    .addComponent(lblRegistro, javax.swing.GroupLayout.PREFERRED_SIZE, 440, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(21))
                .addGroup(pnlRegistroLayout.createSequentialGroup()
                    .addGap(14)
                    .addComponent(lblCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 225, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(236))
                .addGroup(pnlRegistroLayout.createSequentialGroup()
                    .addGap(14)
                    .addComponent(txtNombreCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 445, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(16))
                .addGroup(pnlRegistroLayout.createSequentialGroup()
                    .addGap(14)
                    .addComponent(lblFalla, javax.swing.GroupLayout.PREFERRED_SIZE, 440, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(21))
                .addGroup(pnlRegistroLayout.createSequentialGroup()
                    .addGap(14)
                    .addComponent(txtFallaReportada, javax.swing.GroupLayout.PREFERRED_SIZE, 445, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(16))
                .addGroup(pnlRegistroLayout.createSequentialGroup()
                    .addGap(14)
                    .addComponent(lblTipo, javax.swing.GroupLayout.PREFERRED_SIZE, 270, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(191))
                .addGroup(pnlRegistroLayout.createSequentialGroup()
                    .addGap(302)
                    .addComponent(lblHoras, javax.swing.GroupLayout.PREFERRED_SIZE, 157, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(16))
                .addGroup(pnlRegistroLayout.createSequentialGroup()
                    .addGap(14)
                    .addComponent(cmbTipoEquipo, javax.swing.GroupLayout.PREFERRED_SIZE, 275, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(186))
                .addGroup(pnlRegistroLayout.createSequentialGroup()
                    .addGap(302)
                    .addComponent(spnHorasManoObra, javax.swing.GroupLayout.PREFERRED_SIZE, 157, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(16))
                .addGroup(pnlRegistroLayout.createSequentialGroup()
                    .addGap(302)
                    .addComponent(lblRangoHoras, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(13))
        );
        pnlRegistroLayout.setVerticalGroup(
            pnlRegistroLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(pnlRegistroLayout.createSequentialGroup()
                    .addGap(8)
                    .addComponent(lblRegistro, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(204))
                .addGroup(pnlRegistroLayout.createSequentialGroup()
                    .addGap(42)
                    .addComponent(lblCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(176))
                .addGroup(pnlRegistroLayout.createSequentialGroup()
                    .addGap(64)
                    .addComponent(txtNombreCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(145))
                .addGroup(pnlRegistroLayout.createSequentialGroup()
                    .addGap(98)
                    .addComponent(lblFalla, javax.swing.GroupLayout.PREFERRED_SIZE, 19, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(121))
                .addGroup(pnlRegistroLayout.createSequentialGroup()
                    .addGap(119)
                    .addComponent(txtFallaReportada, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(90))
                .addGroup(pnlRegistroLayout.createSequentialGroup()
                    .addGap(156)
                    .addComponent(lblTipo, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(62))
                .addGroup(pnlRegistroLayout.createSequentialGroup()
                    .addGap(156)
                    .addComponent(lblHoras, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(62))
                .addGroup(pnlRegistroLayout.createSequentialGroup()
                    .addGap(180)
                    .addComponent(cmbTipoEquipo, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(29))
                .addGroup(pnlRegistroLayout.createSequentialGroup()
                    .addGap(180)
                    .addComponent(spnHorasManoObra, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(29))
                .addGroup(pnlRegistroLayout.createSequentialGroup()
                    .addGap(211)
                    .addComponent(lblRangoHoras, javax.swing.GroupLayout.PREFERRED_SIZE, 17, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(10))
        );
        
        javax.swing.GroupLayout pnlServicioLayout = new javax.swing.GroupLayout(pnlServicio);
        pnlServicio.setLayout(pnlServicioLayout);
        pnlServicioLayout.setHorizontalGroup(
            pnlServicioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(pnlServicioLayout.createSequentialGroup()
                    .addGap(14)
                    .addComponent(lblServicio, javax.swing.GroupLayout.PREFERRED_SIZE, 450, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(17))
                .addGroup(pnlServicioLayout.createSequentialGroup()
                    .addGap(14)
                    .addComponent(lblSO, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(247))
                .addGroup(pnlServicioLayout.createSequentialGroup()
                    .addGap(14)
                    .addComponent(cmbSistemaOperativo, javax.swing.GroupLayout.PREFERRED_SIZE, 205, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(262))
                .addGroup(pnlServicioLayout.createSequentialGroup()
                    .addGap(231)
                    .addComponent(chkCambioPantalla, javax.swing.GroupLayout.PREFERRED_SIZE, 235, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(15))
                .addGroup(pnlServicioLayout.createSequentialGroup()
                    .addGap(14)
                    .addComponent(chkEsGamer, javax.swing.GroupLayout.PREFERRED_SIZE, 205, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(262))
                .addGroup(pnlServicioLayout.createSequentialGroup()
                    .addGap(231)
                    .addComponent(chkRepuestoImportado, javax.swing.GroupLayout.PREFERRED_SIZE, 235, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(15))
                .addGroup(pnlServicioLayout.createSequentialGroup()
                    .addGap(14)
                    .addComponent(lblControles, javax.swing.GroupLayout.PREFERRED_SIZE, 190, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(277))
                .addGroup(pnlServicioLayout.createSequentialGroup()
                    .addGap(180)
                    .addComponent(spnCantidadControles, javax.swing.GroupLayout.PREFERRED_SIZE, 67, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(234))
                .addGroup(pnlServicioLayout.createSequentialGroup()
                    .addGap(255)
                    .addComponent(lblRangoControles, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(146))
                .addGroup(pnlServicioLayout.createSequentialGroup()
                    .addGap(14)
                    .addComponent(chkRespaldoDatos, javax.swing.GroupLayout.PREFERRED_SIZE, 230, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(237))
                .addGroup(pnlServicioLayout.createSequentialGroup()
                    .addGap(244)
                    .addComponent(chkLimpiezaInterna, javax.swing.GroupLayout.PREFERRED_SIZE, 226, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(11))
                .addGroup(pnlServicioLayout.createSequentialGroup()
                    .addGap(14)
                    .addComponent(lblUrgencia, javax.swing.GroupLayout.PREFERRED_SIZE, 76, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(391))
                .addGroup(pnlServicioLayout.createSequentialGroup()
                    .addGap(95)
                    .addComponent(rbNormal, javax.swing.GroupLayout.PREFERRED_SIZE, 105, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(281))
                .addGroup(pnlServicioLayout.createSequentialGroup()
                    .addGap(205)
                    .addComponent(rbPrioritario, javax.swing.GroupLayout.PREFERRED_SIZE, 117, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(159))
                .addGroup(pnlServicioLayout.createSequentialGroup()
                    .addGap(329)
                    .addComponent(rbGarantia, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(22))
        );
        pnlServicioLayout.setVerticalGroup(
            pnlServicioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(pnlServicioLayout.createSequentialGroup()
                    .addGap(8)
                    .addComponent(lblServicio, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(204))
                .addGroup(pnlServicioLayout.createSequentialGroup()
                    .addGap(40)
                    .addComponent(lblSO, javax.swing.GroupLayout.PREFERRED_SIZE, 19, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(179))
                .addGroup(pnlServicioLayout.createSequentialGroup()
                    .addGap(61)
                    .addComponent(cmbSistemaOperativo, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(148))
                .addGroup(pnlServicioLayout.createSequentialGroup()
                    .addGap(63)
                    .addComponent(chkCambioPantalla, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(151))
                .addGroup(pnlServicioLayout.createSequentialGroup()
                    .addGap(96)
                    .addComponent(chkEsGamer, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(118))
                .addGroup(pnlServicioLayout.createSequentialGroup()
                    .addGap(96)
                    .addComponent(chkRepuestoImportado, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(118))
                .addGroup(pnlServicioLayout.createSequentialGroup()
                    .addGap(125)
                    .addComponent(lblControles, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(90))
                .addGroup(pnlServicioLayout.createSequentialGroup()
                    .addGap(123)
                    .addComponent(spnCantidadControles, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(86))
                .addGroup(pnlServicioLayout.createSequentialGroup()
                    .addGap(125)
                    .addComponent(lblRangoControles, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(90))
                .addGroup(pnlServicioLayout.createSequentialGroup()
                    .addGap(157)
                    .addComponent(chkRespaldoDatos, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(57))
                .addGroup(pnlServicioLayout.createSequentialGroup()
                    .addGap(157)
                    .addComponent(chkLimpiezaInterna, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(57))
                .addGroup(pnlServicioLayout.createSequentialGroup()
                    .addGap(197)
                    .addComponent(lblUrgencia, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(17))
                .addGroup(pnlServicioLayout.createSequentialGroup()
                    .addGap(197)
                    .addComponent(rbNormal, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(16))
                .addGroup(pnlServicioLayout.createSequentialGroup()
                    .addGap(197)
                    .addComponent(rbPrioritario, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(16))
                .addGroup(pnlServicioLayout.createSequentialGroup()
                    .addGap(197)
                    .addComponent(rbGarantia, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(16))
        );
        
        javax.swing.GroupLayout pnlAccionesLayout = new javax.swing.GroupLayout(pnlAcciones);
        pnlAcciones.setLayout(pnlAccionesLayout);
        pnlAccionesLayout.setHorizontalGroup(
            pnlAccionesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(pnlAccionesLayout.createSequentialGroup()
                    .addComponent(btnRegistrarOrden, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(793))
                .addGroup(pnlAccionesLayout.createSequentialGroup()
                    .addGap(185)
                    .addComponent(btnLimpiar, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(668))
                .addGroup(pnlAccionesLayout.createSequentialGroup()
                    .addGap(310)
                    .addComponent(btnAvanzarEstado, javax.swing.GroupLayout.PREFERRED_SIZE, 171, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(487))
                .addGroup(pnlAccionesLayout.createSequentialGroup()
                    .addGap(605)
                    .addComponent(lblPresupuesto, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(193))
                .addGroup(pnlAccionesLayout.createSequentialGroup()
                    .addGap(790)
                    .addComponent(lblPresupuestoValor, javax.swing.GroupLayout.PREFERRED_SIZE, 178, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        pnlAccionesLayout.setVerticalGroup(
            pnlAccionesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(pnlAccionesLayout.createSequentialGroup()
                    .addGap(4)
                    .addComponent(btnRegistrarOrden, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(5))
                .addGroup(pnlAccionesLayout.createSequentialGroup()
                    .addGap(4)
                    .addComponent(btnLimpiar, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(5))
                .addGroup(pnlAccionesLayout.createSequentialGroup()
                    .addGap(4)
                    .addComponent(btnAvanzarEstado, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(5))
                .addGroup(pnlAccionesLayout.createSequentialGroup()
                    .addComponent(lblPresupuesto, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(31))
                .addGroup(pnlAccionesLayout.createSequentialGroup()
                    .addComponent(lblPresupuestoValor, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(6))
        );
        scpOrdenes.setViewportView(tblOrdenes);
        
        javax.swing.GroupLayout pnlOrdenesLayout = new javax.swing.GroupLayout(pnlOrdenes);
        pnlOrdenes.setLayout(pnlOrdenesLayout);
        pnlOrdenesLayout.setHorizontalGroup(
            pnlOrdenesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(pnlOrdenesLayout.createSequentialGroup()
                    .addGap(14)
                    .addComponent(lblOrdenes, javax.swing.GroupLayout.PREFERRED_SIZE, 420, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(534))
                .addGroup(pnlOrdenesLayout.createSequentialGroup()
                    .addGap(535)
                    .addComponent(lblFiltro, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(288))
                .addGroup(pnlOrdenesLayout.createSequentialGroup()
                    .addGap(681)
                    .addComponent(cmbFiltroEstado, javax.swing.GroupLayout.PREFERRED_SIZE, 273, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(14))
                .addGroup(pnlOrdenesLayout.createSequentialGroup()
                    .addGap(14)
                    .addComponent(scpOrdenes, javax.swing.GroupLayout.PREFERRED_SIZE, 940, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(14))
        );
        pnlOrdenesLayout.setVerticalGroup(
            pnlOrdenesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(pnlOrdenesLayout.createSequentialGroup()
                    .addGap(8)
                    .addComponent(lblOrdenes, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(144))
                .addGroup(pnlOrdenesLayout.createSequentialGroup()
                    .addGap(11)
                    .addComponent(lblFiltro, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(146))
                .addGroup(pnlOrdenesLayout.createSequentialGroup()
                    .addGap(8)
                    .addComponent(cmbFiltroEstado, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(142))
                .addGroup(pnlOrdenesLayout.createSequentialGroup()
                    .addGap(43)
                    .addComponent(scpOrdenes, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(13))
        );
        
        javax.swing.GroupLayout pnlPieLayout = new javax.swing.GroupLayout(pnlPie);
        pnlPie.setLayout(pnlPieLayout);
        pnlPieLayout.setHorizontalGroup(
            pnlPieLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(pnlPieLayout.createSequentialGroup()
                    .addGap(12)
                    .addComponent(lblPie, javax.swing.GroupLayout.PREFERRED_SIZE, 340, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(616))
                .addGroup(pnlPieLayout.createSequentialGroup()
                    .addGap(350)
                    .addComponent(btnComprobante, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(458))
                .addGroup(pnlPieLayout.createSequentialGroup()
                    .addGap(525)
                    .addComponent(lblRecaudacion, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(193))
                .addGroup(pnlPieLayout.createSequentialGroup()
                    .addGap(786)
                    .addComponent(lblRecaudacionTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 166, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(16))
        );
        pnlPieLayout.setVerticalGroup(
            pnlPieLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(pnlPieLayout.createSequentialGroup()
                    .addGap(4)
                    .addComponent(lblPie, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(4))
                .addGroup(pnlPieLayout.createSequentialGroup()
                    .addGap(6)
                    .addComponent(btnComprobante, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(6))
                .addGroup(pnlPieLayout.createSequentialGroup()
                    .addGap(4)
                    .addComponent(lblRecaudacion, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(4))
                .addGroup(pnlPieLayout.createSequentialGroup()
                    .addGap(4)
                    .addComponent(lblRecaudacionTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(4))
        );
        
        javax.swing.GroupLayout pnlPrincipalLayout = new javax.swing.GroupLayout(pnlPrincipal);
        pnlPrincipal.setLayout(pnlPrincipalLayout);
        pnlPrincipalLayout.setHorizontalGroup(
            pnlPrincipalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(pnlPrincipalLayout.createSequentialGroup()
                    .addComponent(pnlEncabezado, javax.swing.GroupLayout.PREFERRED_SIZE, 1000, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGroup(pnlPrincipalLayout.createSequentialGroup()
                    .addGap(16)
                    .addComponent(pnlRegistro, javax.swing.GroupLayout.PREFERRED_SIZE, 475, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(509))
                .addGroup(pnlPrincipalLayout.createSequentialGroup()
                    .addGap(503)
                    .addComponent(pnlServicio, javax.swing.GroupLayout.PREFERRED_SIZE, 481, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(16))
                .addGroup(pnlPrincipalLayout.createSequentialGroup()
                    .addGap(16)
                    .addComponent(pnlAcciones, javax.swing.GroupLayout.PREFERRED_SIZE, 968, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(16))
                .addGroup(pnlPrincipalLayout.createSequentialGroup()
                    .addGap(16)
                    .addComponent(pnlOrdenes, javax.swing.GroupLayout.PREFERRED_SIZE, 968, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(16))
                .addGroup(pnlPrincipalLayout.createSequentialGroup()
                    .addGap(16)
                    .addComponent(pnlPie, javax.swing.GroupLayout.PREFERRED_SIZE, 968, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(16))
        );
        pnlPrincipalLayout.setVerticalGroup(
            pnlPrincipalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(pnlPrincipalLayout.createSequentialGroup()
                    .addComponent(pnlEncabezado, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(555))
                .addGroup(pnlPrincipalLayout.createSequentialGroup()
                    .addGap(87)
                    .addComponent(pnlRegistro, javax.swing.GroupLayout.PREFERRED_SIZE, 238, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(305))
                .addGroup(pnlPrincipalLayout.createSequentialGroup()
                    .addGap(87)
                    .addComponent(pnlServicio, javax.swing.GroupLayout.PREFERRED_SIZE, 238, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(305))
                .addGroup(pnlPrincipalLayout.createSequentialGroup()
                    .addGap(334)
                    .addComponent(pnlAcciones, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(247))
                .addGroup(pnlPrincipalLayout.createSequentialGroup()
                    .addGap(391)
                    .addComponent(pnlOrdenes, javax.swing.GroupLayout.PREFERRED_SIZE, 179, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(60))
                .addGroup(pnlPrincipalLayout.createSequentialGroup()
                    .addGap(579)
                    .addComponent(pnlPie, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(9))
        );
        
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addComponent(pnlPrincipal, javax.swing.GroupLayout.PREFERRED_SIZE, 1000, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addComponent(pnlPrincipal, javax.swing.GroupLayout.PREFERRED_SIZE, 630, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new FrmTechRepair().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.ButtonGroup grpUrgencia;
    private javax.swing.JButton btnAvanzarEstado;
    private javax.swing.JButton btnComprobante;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnRegistrarOrden;
    private javax.swing.JCheckBox chkCambioPantalla;
    private javax.swing.JCheckBox chkEsGamer;
    private javax.swing.JCheckBox chkLimpiezaInterna;
    private javax.swing.JCheckBox chkRepuestoImportado;
    private javax.swing.JCheckBox chkRespaldoDatos;
    private javax.swing.JComboBox<String> cmbFiltroEstado;
    private javax.swing.JComboBox<String> cmbSistemaOperativo;
    private javax.swing.JComboBox<String> cmbTipoEquipo;
    private javax.swing.JLabel lblCliente;
    private javax.swing.JLabel lblControles;
    private javax.swing.JLabel lblFalla;
    private javax.swing.JLabel lblFiltro;
    private javax.swing.JLabel lblHoras;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JLabel lblModulo;
    private javax.swing.JLabel lblOrdenes;
    private javax.swing.JLabel lblPie;
    private javax.swing.JLabel lblPresupuesto;
    private javax.swing.JLabel lblPresupuestoValor;
    private javax.swing.JLabel lblRangoControles;
    private javax.swing.JLabel lblRangoHoras;
    private javax.swing.JLabel lblRecaudacion;
    private javax.swing.JLabel lblRecaudacionTotal;
    private javax.swing.JLabel lblRegistro;
    private javax.swing.JLabel lblSO;
    private javax.swing.JLabel lblServicio;
    private javax.swing.JLabel lblSubtitulo;
    private javax.swing.JLabel lblTipo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblUrgencia;
    private javax.swing.JPanel pnlAcciones;
    private javax.swing.JPanel pnlEncabezado;
    private javax.swing.JPanel pnlOrdenes;
    private javax.swing.JPanel pnlPie;
    private javax.swing.JPanel pnlPrincipal;
    private javax.swing.JPanel pnlRegistro;
    private javax.swing.JPanel pnlServicio;
    private javax.swing.JRadioButton rbGarantia;
    private javax.swing.JRadioButton rbNormal;
    private javax.swing.JRadioButton rbPrioritario;
    private javax.swing.JScrollPane scpOrdenes;
    private javax.swing.JSpinner spnCantidadControles;
    private javax.swing.JSpinner spnHorasManoObra;
    private javax.swing.JTable tblOrdenes;
    private javax.swing.JTextField txtFallaReportada;
    private javax.swing.JTextField txtNombreCliente;
    // End of variables declaration//GEN-END:variables
}
