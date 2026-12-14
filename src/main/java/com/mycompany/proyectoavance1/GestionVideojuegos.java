package com.mycompany.proyectoavance1;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class GestionVideojuegos extends javax.swing.JFrame {

    private Principal principal;
    private DatosSistema datos;
    private Usuario usuario;   
    private Videojuego videojuegoSeleccionado;

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(GestionVideojuegos.class.getName());
    public GestionVideojuegos(Principal principal, DatosSistema datos, Usuario usuario) {
        initComponents();
        this.principal = principal;
        this.datos = datos;
        this.usuario = usuario;
        setTitle("Gestión de Videojuegos");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                volverPrincipal();
            }
        });

        if (usuario.getRol() != Rol.Administrador) {
            txtCodigo.setEnabled(false);
            txtNombre.setEnabled(false);
            txtGenero.setEnabled(false);
            txtPlataforma.setEnabled(false);
            btnAgregar.setEnabled(false);
            btnEditar.setEnabled(false);
            btnEliminar.setEnabled(false);
        }

        cargarTabla();
        limpiar();
        setLocationRelativeTo(null);
    }
    

    public void volverPrincipal() {
        principal.setVisible(true);
        dispose();
    }
    public void limpiar() {
        videojuegoSeleccionado = null;
        tbVideojuegos.clearSelection();

        boolean esAdministrador = usuario != null && usuario.getRol() == Rol.Administrador;
        txtCodigo.setEnabled(esAdministrador);
        txtCodigo.setEditable(esAdministrador);
        txtCodigo.setText("");
        txtNombre.setText("");
        txtGenero.setText("");
        txtPlataforma.setText("");

        if (esAdministrador) {
            btnAgregar.setEnabled(true);
            btnEditar.setEnabled(false);
            btnEliminar.setEnabled(false);
        }

        txtCodigo.requestFocusInWindow();
    }
    private void cargarTabla() {
        if (ConexionSQL.USAR_BD) {
            try {
                datos.cargarVideojuegosDesdeBD();
                tbVideojuegos.setModel(Videojuego.consultar(this));
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,"No se pudieron cargar los videojuegos.","Error de base de datos",JOptionPane.ERROR_MESSAGE);
            }
        } else {
            DefaultTableModel modelo = new DefaultTableModel() {
                @Override
                public boolean isCellEditable(int fila, int columna) {
                    return false;
                }
            };
            modelo.addColumn("CODIGO");
            modelo.addColumn("NOMBRE");
            modelo.addColumn("GENERO");
            modelo.addColumn("PLATAFORMA");
            for (Videojuego videojuego : datos.getVideojuegos()) {
                modelo.addRow(new Object[]{
                    videojuego.getCodigo(),
                    videojuego.getNombre(),
                    videojuego.getGenero(),
                    videojuego.getPlataforma()
                });
            }
            tbVideojuegos.setModel(modelo);
        }
    }
    private Videojuego buscarVideojuego(String codigo) {
        if (codigo == null) {
            return null;
        }
        for (Videojuego videojuego : datos.getVideojuegos()) {
            if (videojuego.getCodigo() != null
                    && videojuego.getCodigo().equalsIgnoreCase(codigo.trim())) {
                return videojuego;
            }
        }
        return null;
    }
    private String texto(int fila, int columna) {
        Object valor = tbVideojuegos.getValueAt(fila, columna);
        if (valor == null) {
            return "";
        }
        return valor.toString();
    }
    private String validar() {
        if (txtCodigo.getText().trim().equals("")
                || txtNombre.getText().trim().equals("")
                || txtGenero.getText().trim().equals("")
                || txtPlataforma.getText().trim().equals("")) {
            return "Todos los campos son obligatorios.";
        }
        return null;
    }

    private ArrayList<Torneo> torneosEnMemoria(String codigo){
        ArrayList<Torneo> asociados = new ArrayList<>();
        for (Torneo torneo : datos.getTorneos()) {
            if (torneo.getVideojuego() != null
                    && torneo.getVideojuego().getCodigo() != null
                    && torneo.getVideojuego().getCodigo().equalsIgnoreCase(codigo)) {
                asociados.add(torneo);
            }
        }
        return asociados;
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        txtCodigo = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        txtNombre = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        txtGenero = new javax.swing.JTextField();
        txtPlataforma = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        btnAgregar = new javax.swing.JButton();
        btnEditar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        btnVolver = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tbVideojuegos = new javax.swing.JTable();
        jLabel5 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(245, 238, 224));

        jPanel1.setBackground(new java.awt.Color(245, 238, 224));
        jPanel1.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 1, 1, 1, new java.awt.Color(122, 72, 38)));
        jPanel1.setForeground(new java.awt.Color(255, 204, 153));

        jLabel1.setFont(new java.awt.Font("Verdana", 0, 12)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(122, 72, 38));
        jLabel1.setText("Código:");

        txtCodigo.setBackground(new java.awt.Color(255, 195, 139));
        txtCodigo.setFont(new java.awt.Font("Verdana", 0, 12)); // NOI18N
        txtCodigo.setForeground(new java.awt.Color(122, 72, 38));
        txtCodigo.setPreferredSize(new java.awt.Dimension(64, 24));
        txtCodigo.addActionListener(this::txtCodigoActionPerformed);

        jLabel2.setFont(new java.awt.Font("Verdana", 0, 12)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(122, 72, 38));
        jLabel2.setText("Nombre:");

        txtNombre.setBackground(new java.awt.Color(255, 195, 139));
        txtNombre.setFont(new java.awt.Font("Verdana", 0, 12)); // NOI18N
        txtNombre.setForeground(new java.awt.Color(122, 72, 38));
        txtNombre.setPreferredSize(new java.awt.Dimension(64, 24));

        jLabel3.setFont(new java.awt.Font("Verdana", 0, 12)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(122, 72, 38));
        jLabel3.setText("Género:");

        txtGenero.setBackground(new java.awt.Color(255, 195, 139));
        txtGenero.setFont(new java.awt.Font("Verdana", 0, 12)); // NOI18N
        txtGenero.setForeground(new java.awt.Color(122, 72, 38));
        txtGenero.setPreferredSize(new java.awt.Dimension(64, 24));

        txtPlataforma.setBackground(new java.awt.Color(255, 195, 139));
        txtPlataforma.setFont(new java.awt.Font("Verdana", 0, 12)); // NOI18N
        txtPlataforma.setForeground(new java.awt.Color(122, 72, 38));
        txtPlataforma.setPreferredSize(new java.awt.Dimension(64, 24));

        jLabel4.setFont(new java.awt.Font("Verdana", 0, 12)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(122, 72, 38));
        jLabel4.setText("Plataforma:");

        btnAgregar.setBackground(new java.awt.Color(255, 195, 139));
        btnAgregar.setFont(new java.awt.Font("Verdana", 0, 14)); // NOI18N
        btnAgregar.setForeground(new java.awt.Color(122, 72, 38));
        btnAgregar.setText("Agregar");
        btnAgregar.addActionListener(this::btnAgregarActionPerformed);

        btnEditar.setBackground(new java.awt.Color(255, 195, 139));
        btnEditar.setFont(new java.awt.Font("Verdana", 0, 14)); // NOI18N
        btnEditar.setForeground(new java.awt.Color(122, 72, 38));
        btnEditar.setText("Editar");
        btnEditar.addActionListener(this::btnEditarActionPerformed);

        btnEliminar.setBackground(new java.awt.Color(255, 195, 139));
        btnEliminar.setFont(new java.awt.Font("Verdana", 0, 14)); // NOI18N
        btnEliminar.setForeground(new java.awt.Color(122, 72, 38));
        btnEliminar.setText("Eliminar");
        btnEliminar.addActionListener(this::btnEliminarActionPerformed);

        btnLimpiar.setBackground(new java.awt.Color(255, 195, 139));
        btnLimpiar.setFont(new java.awt.Font("Verdana", 0, 14)); // NOI18N
        btnLimpiar.setForeground(new java.awt.Color(122, 72, 38));
        btnLimpiar.setText("Limpiar");
        btnLimpiar.addActionListener(this::btnLimpiarActionPerformed);

        btnVolver.setBackground(new java.awt.Color(255, 195, 139));
        btnVolver.setFont(new java.awt.Font("Verdana", 0, 14)); // NOI18N
        btnVolver.setForeground(new java.awt.Color(122, 72, 38));
        btnVolver.setText("Volver");
        btnVolver.addActionListener(this::btnVolverActionPerformed);

        tbVideojuegos.setBackground(new java.awt.Color(255, 195, 139));
        tbVideojuegos.setFont(new java.awt.Font("Verdana", 0, 12)); // NOI18N
        tbVideojuegos.setForeground(new java.awt.Color(74, 51, 34));
        tbVideojuegos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Código", "Nombre", "Género", "Plataforma"
            }
        ));
        tbVideojuegos.setRowHeight(25);
        tbVideojuegos.getTableHeader().setReorderingAllowed(false);
        tbVideojuegos.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                tbVideojuegosMousePressed(evt);
            }
        });
        jScrollPane1.setViewportView(tbVideojuegos);

        jLabel5.setBackground(new java.awt.Color(122, 72, 38));
        jLabel5.setFont(new java.awt.Font("Verdana", 1, 24)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(122, 72, 38));
        jLabel5.setText("GESTION DE VIDEOJUEGOS");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1)
                .addContainerGap())
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel5)
                .addGap(170, 170, 170))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(35, 35, 35)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel2)
                            .addComponent(jLabel1)
                            .addComponent(jLabel3)
                            .addComponent(jLabel4))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtNombre, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtCodigo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtGenero, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtPlataforma, javax.swing.GroupLayout.PREFERRED_SIZE, 154, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(65, 65, 65)
                        .addComponent(btnAgregar)
                        .addGap(40, 40, 40)
                        .addComponent(btnEditar)
                        .addGap(49, 49, 49)
                        .addComponent(btnEliminar)
                        .addGap(46, 46, 46)
                        .addComponent(btnLimpiar)
                        .addGap(46, 46, 46)
                        .addComponent(btnVolver)))
                .addContainerGap(68, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(txtCodigo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(txtNombre, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(txtGenero, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(txtPlataforma, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(30, 30, 30)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAgregar)
                    .addComponent(btnEditar)
                    .addComponent(btnEliminar)
                    .addComponent(btnLimpiar)
                    .addComponent(btnVolver))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 322, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(11, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtCodigoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCodigoActionPerformed

    }//GEN-LAST:event_txtCodigoActionPerformed

    private void btnAgregarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAgregarActionPerformed
        if (usuario.getRol() != Rol.Administrador) {
            JOptionPane.showMessageDialog(this, "Su rol solo permite consultar videojuegos.");
            return;
        }

        String error = validar();
        if (error != null) {
            JOptionPane.showMessageDialog(this, error);
            return;
        }

        String codigo = txtCodigo.getText().trim();

        if (buscarVideojuego(codigo) != null) {
            JOptionPane.showMessageDialog(this, "Ya existe un videojuego con ese código.");
            return;
        }

        Videojuego nuevo = new Videojuego(
                codigo,
                txtNombre.getText().trim(),
                txtGenero.getText().trim(),
                txtPlataforma.getText().trim());

        String mensaje = nuevo.agregar();
        if (!mensaje.equals("Videojuego agregado con exito.")) {
            JOptionPane.showMessageDialog(this, mensaje);
            return;
        }

        datos.getVideojuegos().add(nuevo);
        cargarTabla();
        limpiar();
        JOptionPane.showMessageDialog(this, mensaje);
    }//GEN-LAST:event_btnAgregarActionPerformed
    private void btnVolverActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVolverActionPerformed
        volverPrincipal();
    }//GEN-LAST:event_btnVolverActionPerformed
    private void btnEditarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditarActionPerformed
        if (usuario.getRol() != Rol.Administrador) {
            JOptionPane.showMessageDialog(this, "Su rol solo permite consultar videojuegos.");
            return;
        }
        if (videojuegoSeleccionado == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un videojuego de la tabla para editarlo.");
            return;
        }
        String error = validar();
        if (error != null) {
            JOptionPane.showMessageDialog(this, error);
            return;
        }
         String codigoOriginal = videojuegoSeleccionado.getCodigo();
        if (!codigoOriginal.equalsIgnoreCase(txtCodigo.getText().trim())) {
            JOptionPane.showMessageDialog(this,"El código no se puede modificar. Se conserva: " + codigoOriginal);txtCodigo.setText(codigoOriginal);
            return;
        }
        Videojuego cambios = new Videojuego(
                codigoOriginal,
                txtNombre.getText().trim(),
                txtGenero.getText().trim(),
                txtPlataforma.getText().trim());

        String mensaje = cambios.editar();
        if (!mensaje.equals("Videojuego modificado con exito.")) {
            JOptionPane.showMessageDialog(this, mensaje);
            return;
        }

        
        videojuegoSeleccionado.setNombre(cambios.getNombre());
        videojuegoSeleccionado.setGenero(cambios.getGenero());
        videojuegoSeleccionado.setPlataforma(cambios.getPlataforma());

        cargarTabla();
        limpiar();
        JOptionPane.showMessageDialog(this, mensaje);
    }//GEN-LAST:event_btnEditarActionPerformed
    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
        if (usuario.getRol() != Rol.Administrador) {
            JOptionPane.showMessageDialog(this, "Su rol solo permite consultar videojuegos.");
            return;
        }

        if (videojuegoSeleccionado == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un videojuego de la tabla para eliminarlo.");
            return;
        }
        String codigo = videojuegoSeleccionado.getCodigo();

        ArrayList<Torneo> asociados = torneosEnMemoria(codigo);
        if (asociados.size() > 0) {
            String detalle = "";
            for (Torneo torneo : asociados) {
                detalle = detalle + "\n- " + torneo.getCodigo()+ ": " + torneo.getNombre();
            }
            JOptionPane.showMessageDialog(this,
                    "No se puede eliminar el videojuego " + codigo + ".\n"
                    + "Está asociado a " + asociados.size() + " torneo(s):" + detalle);
            return;
        }
        if (Videojuego.torneosAsociados(codigo) > 0) {
            JOptionPane.showMessageDialog(this,
                    "No se puede eliminar el videojuego " + codigo + ".\n"
                    + "La base de datos registra torneos que lo utilizan.");
            return;
        }

        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Desea eliminar el videojuego " + codigo + " - "
                + videojuegoSeleccionado.getNombre() + "?",
                "ELIMINAR VIDEOJUEGO",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

        String mensaje = new Videojuego(codigo).eliminar();
        if (!mensaje.equals("Videojuego eliminado con exito.")) {
            JOptionPane.showMessageDialog(this, mensaje);
            return;
        }

        datos.getVideojuegos().remove(videojuegoSeleccionado);

        cargarTabla();
        limpiar();
        JOptionPane.showMessageDialog(this, mensaje);
    }//GEN-LAST:event_btnEliminarActionPerformed
    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        limpiar();
    }//GEN-LAST:event_btnLimpiarActionPerformed
    private void tbVideojuegosMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tbVideojuegosMousePressed
        int fila = tbVideojuegos.getSelectedRow();
        if (fila < 0) {
            return;
        }

        String codigo = texto(fila, 0);
        if (codigo.equals("")) {
            return;
        }

        Videojuego encontrado = buscarVideojuego(codigo);
        if (encontrado == null) {

            encontrado = new Videojuego(codigo, texto(fila, 1), texto(fila, 2), texto(fila, 3));
            datos.getVideojuegos().add(encontrado);
        }

        videojuegoSeleccionado = encontrado;

        txtCodigo.setText(encontrado.getCodigo());
        txtNombre.setText(encontrado.getNombre());
        txtGenero.setText(encontrado.getGenero());
        txtPlataforma.setText(encontrado.getPlataforma());

        txtCodigo.setEnabled(false);
        txtCodigo.setEditable(false);

        if (usuario.getRol() == Rol.Administrador) {
            btnAgregar.setEnabled(false);
            btnEditar.setEnabled(true);
            btnEliminar.setEnabled(true);
        }
    }//GEN-LAST:event_tbVideojuegosMousePressed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAgregar;
    private javax.swing.JButton btnEditar;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnVolver;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tbVideojuegos;
    private javax.swing.JTextField txtCodigo;
    private javax.swing.JTextField txtGenero;
    private javax.swing.JTextField txtNombre;
    private javax.swing.JTextField txtPlataforma;
    // End of variables declaration//GEN-END:variables
}
