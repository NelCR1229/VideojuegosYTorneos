package com.mycompany.proyectoavance1;

import javax.swing.JOptionPane;
import java.util.ArrayList;
import javax.swing.table.DefaultTableModel;
import javax.swing.DefaultComboBoxModel;
import java.io.IOException;

public class GestionCompetencia extends javax.swing.JFrame {

    private DatosSistema datos;
    private DefaultTableModel modeloTabla;
    private Principal principal;
    private Usuario usuario;

    private ArrayList<Partida> partidasMostradas = new ArrayList<>();

    //Consstructor 
    public GestionCompetencia(DatosSistema datos, Principal principal, Usuario usuario) {
        initComponents();
        this.datos = datos;
        this.principal = principal;
        this.usuario = usuario;
        setLocationRelativeTo(null);
        if (cargarDatosServidor()) {
            cargarListasDesplegables();
            actualizarJugadoresPorTorneo();
            actualizarTabla();
            aplicarPermisos();
        } else {
            aplicarPermisos();
            btnInscribir.setEnabled(false);
            btnRegistrar.setEnabled(false);
            btnGuardarGanador.setEnabled(false);

        }
    }

    private void accionInscribir() {
        Torneo torneoSel = (Torneo) cbTorneo.getSelectedItem();
        Usuario usuarioSel;
        if (usuario.getRol() == Rol.Participante) {
            usuarioSel = usuario;
        } else {
            usuarioSel = (Usuario) cbUsuarioInscribir.getSelectedItem();
        }
        JOptionPane.showMessageDialog(this, registrarInscripcion(torneoSel, usuarioSel));
    }
    
    private boolean cargarDatosServidor() {
        try {
            Cliente cliente = new Cliente();
            datos.actualizarDatos(cliente.cargarDatos());
            return true;
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,"No se pudo conectar con el servidor.","Error de conexion",JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,"No se pudieron cargar los datos de competencia.","Error del sistema",JOptionPane.ERROR_MESSAGE);
        }
        return false;
    }
    
    private void actualizarComboGanador() {
        Partida partidaSel = (Partida) cbPartidaGanador.getSelectedItem();
        if (partidaSel == null) {
            cbGanador.setModel(new DefaultComboBoxModel<>(new Usuario[0]));
            return;
        }
        Usuario[] opciones = new Usuario[]{partidaSel.getJugador1(), partidaSel.getJugador2()};
        cbGanador.setModel(new DefaultComboBoxModel<>(opciones));
        if (partidaSel.getGanador() != null) {
            cbGanador.setSelectedItem(partidaSel.getGanador());
        }
    }

    private void accionGuardarGanador() {
        if (usuario.getRol() != Rol.Administrador && usuario.getRol() != Rol.Organizador) {
            JOptionPane.showMessageDialog(this,"Su rol no permite registrar ganadores.");
            return;
        }
        Partida partidaSel = (Partida) cbPartidaGanador.getSelectedItem();
        Usuario ganadorSel = (Usuario) cbGanador.getSelectedItem();
        if (partidaSel == null || ganadorSel == null) {
            JOptionPane.showMessageDialog(this,"Seleccione una partida y un ganador.");
            return;
        }

        try {
            Cliente cliente = new Cliente();
            String respuesta = cliente.registrarGanador(partidaSel.getCodigo(),ganadorSel.getCodigo());
            if (respuesta.equals("ERROR_SQL")) {
                JOptionPane.showMessageDialog(this,"No se pudo registrar el ganador en la base de datos.","Error MySQL",JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (respuesta.equals("Ganador registrado exitosamente.")) {
                if (cargarDatosServidor()) {
                    cargarListasDesplegables();
                    actualizarJugadoresPorTorneo();
                    actualizarTabla();
                    aplicarPermisos();
                    JOptionPane.showMessageDialog(this,"Ganador guardado: " + ganadorSel.getNombre());
                } else {
                    JOptionPane.showMessageDialog(this,"El ganador fue guardado, pero no se pudieron actualizar los datos.");
                }

            } else {
                JOptionPane.showMessageDialog(this,respuesta,"Error",JOptionPane.ERROR_MESSAGE);}
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,"No se pudo conectar con el servidor.","Error de conexion",JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,"Error al registrar el ganador.","Error del sistema",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarListasDesplegables() {
        String torneoAnterior = null;
        if (cbTorneo.getSelectedItem() != null) {
            torneoAnterior = ((Torneo) cbTorneo.getSelectedItem()).getCodigo();
        }
        Torneo[] listaTorneos = new Torneo[datos.getTorneos().size()];
        for (int i = 0; i < datos.getTorneos().size(); i++) {
            listaTorneos[i] = datos.getTorneos().get(i);
        }
        cbTorneo.setModel(new DefaultComboBoxModel<>(listaTorneos));
        for (int i = 0; i < listaTorneos.length; i++) {
            if (listaTorneos[i].getCodigo().equals(torneoAnterior)) {
                cbTorneo.setSelectedIndex(i);
                break;
            }
        }
        int cantidad = 0;
        for (Usuario participante : datos.getUsuarios()) {
            if (participante.getRol() == Rol.Participante) {
                cantidad++;
            }
        }
        Usuario[] listaParticipantes = new Usuario[cantidad];
        int posicion = 0;
        for (Usuario participante : datos.getUsuarios()) {
            if (participante.getRol() == Rol.Participante) {
                listaParticipantes[posicion] = participante;
                posicion++;
            }
        }
        cbUsuarioInscribir.setModel(new DefaultComboBoxModel<>(listaParticipantes));
    }
    
    private void actualizarJugadoresPorTorneo() {
        Torneo torneoSeleccionado = (Torneo) cbTorneo.getSelectedItem();
        if (torneoSeleccionado == null) {
            cbJugador1.setModel(new DefaultComboBoxModel<>(new Usuario[0]));
            cbJugador2.setModel(new DefaultComboBoxModel<>(new Usuario[0]));
            return;
        }
        ArrayList<Usuario> usuariosInscritos = new ArrayList<>();
        for (Inscripcion inscripcion : datos.getInscripciones()) {
            if (inscripcion.getTorneo().getCodigo()
                    .equals(torneoSeleccionado.getCodigo())) {
                usuariosInscritos.add(inscripcion.getUsuario());
            }
        }
        Usuario[] listaInscritos = new Usuario[usuariosInscritos.size()];
        for (int i = 0; i < usuariosInscritos.size(); i++) {
            listaInscritos[i] = usuariosInscritos.get(i);
        }
        cbJugador1.setModel(new DefaultComboBoxModel<>(listaInscritos));
        cbJugador2.setModel(new DefaultComboBoxModel<>(listaInscritos));
    }

    public String registrarInscripcion(Torneo torneoSeleccionado, Usuario usuarioSeleccionado) {
        if (torneoSeleccionado == null || usuarioSeleccionado == null) {
            return "Debe seleccionar un torneo y un usuario válidos.";
        }
        try {
            Cliente cliente = new Cliente();
            String respuesta = cliente.registrarInscripcion(torneoSeleccionado.getCodigo(),usuarioSeleccionado.getCodigo());
            if (respuesta.equals("ERROR_SQL")) {
                return "No se pudo procesar la inscripcion en la base de datos.";
            }
            if (respuesta.equals("Inscripción registrada con éxito.")) {
                if (cargarDatosServidor()) {
                    cargarListasDesplegables();
                    actualizarJugadoresPorTorneo();
                    actualizarTabla();
                    aplicarPermisos();
                } else {
                    return "Inscripcion guardada, pero no se pudieron actualizar los datos.";
                }
            }

            return respuesta;
        } catch (IOException ex) {
            return "No se pudo conectar con el servidor.";
        } catch (Exception ex) {
            return "Error al procesar la inscripcion.";
        }
    }

    private void actualizarTabla() {
        partidasMostradas = new ArrayList<>();
        modeloTabla = new DefaultTableModel();
        modeloTabla.addColumn("Codigo Partida");
        modeloTabla.addColumn("Torneo");
        modeloTabla.addColumn("Jugador 1");
        modeloTabla.addColumn("Jugador 2");
        modeloTabla.addColumn("Ganador");
        for (Partida partida : datos.getPartidas()) {
            // El participante solo consulta partidas donde aparece como jugador.
            if (usuario.getRol() == Rol.Participante) {
                boolean participa = false;
                if (partida.getJugador1() != null) {
                    if (partida.getJugador1().getCodigo().equals(usuario.getCodigo())) {
                        participa = true;
                    }
                }
                if (partida.getJugador2() != null) {
                    if (partida.getJugador2().getCodigo().equals(usuario.getCodigo())) {
                        participa = true;
                    }
                }
                if (!participa) {
                    continue;
                }
            }
            partidasMostradas.add(partida);
            String nombreTorneo = "";
            String nombreJugador1 = "";
            String nombreJugador2 = "";
            String nombreGanador = "Pendiente";
            if (partida.getTorneo() != null) {
                nombreTorneo = partida.getTorneo().getNombre();
            }
            if (partida.getJugador1() != null) {
                nombreJugador1 = partida.getJugador1().getNombre();
            }
            if (partida.getJugador2() != null) {
                nombreJugador2 = partida.getJugador2().getNombre();
            }
            if (partida.getGanador() != null) {
                nombreGanador = partida.getGanador().getNombre();
            }
            modeloTabla.addRow(new Object[]{
                partida.getCodigo(),
                nombreTorneo,
                nombreJugador1,
                nombreJugador2,
                nombreGanador
            });
        }
        tbRegistros.setModel(modeloTabla);
        // Solo visualizacion durante este avance.
        tbRegistros.setEnabled(false);
        Partida[] listaPartidas = new Partida[partidasMostradas.size()];
        for (int i = 0; i < partidasMostradas.size(); i++) {
            listaPartidas[i] = partidasMostradas.get(i);
        }
        cbPartidaGanador.setModel(new DefaultComboBoxModel<>(listaPartidas));
        actualizarComboGanador();
    }

    public void volverPrincipal() {
        principal.setVisible(true);
        dispose();
    }

    public void aplicarPermisos() {
        boolean puedeGestionar = usuario.getRol() == Rol.Administrador || usuario.getRol() == Rol.Organizador;
        btnRegistrar.setEnabled(puedeGestionar);
        txtCodigoPartida.setEnabled(puedeGestionar);
        cbJugador1.setEnabled(puedeGestionar);
        cbJugador2.setEnabled(puedeGestionar);
        cbUsuarioInscribir.setEnabled(puedeGestionar);
        if (usuario.getRol() == Rol.Participante) {
            for (int i = 0; i < cbUsuarioInscribir.getItemCount(); i++) {
                if (cbUsuarioInscribir.getItemAt(i).getCodigo().equals(usuario.getCodigo())) {
                    cbUsuarioInscribir.setSelectedIndex(i);
                    break;
                }
            }
        }

        cbPartidaGanador.setEnabled(puedeGestionar);
        cbGanador.setEnabled(puedeGestionar);
        btnGuardarGanador.setEnabled(puedeGestionar);
    }

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(GestionCompetencia.class.getName());

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        txtCodigoPartida = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        cbTorneo = new javax.swing.JComboBox<>();
        jLabel4 = new javax.swing.JLabel();
        cbJugador1 = new javax.swing.JComboBox<>();
        cbJugador2 = new javax.swing.JComboBox<>();
        jLabel5 = new javax.swing.JLabel();
        btnRegistrar = new javax.swing.JButton();
        btnRegresar = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tbRegistros = new javax.swing.JTable();
        lblInscribir = new javax.swing.JLabel();
        lblPartidaGan = new javax.swing.JLabel();
        lblGanador = new javax.swing.JLabel();
        cbUsuarioInscribir = new javax.swing.JComboBox<>();
        cbPartidaGanador = new javax.swing.JComboBox<>();
        cbGanador = new javax.swing.JComboBox<>();
        btnInscribir = new javax.swing.JButton();
        btnGuardarGanador = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent evt) {
                asd(evt);
            }
        });

        jPanel1.setBackground(new java.awt.Color(245, 238, 224));

        jLabel1.setBackground(new java.awt.Color(122, 72, 38));
        jLabel1.setFont(new java.awt.Font("Verdana", 1, 36)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(122, 72, 38));
        jLabel1.setText("Gestion de competencia");

        jLabel2.setFont(new java.awt.Font("Stencil", 0, 18)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(122, 72, 38));
        jLabel2.setText("Codigo de Partida:");

        txtCodigoPartida.setBackground(new java.awt.Color(255, 157, 101));

        jLabel3.setFont(new java.awt.Font("Stencil", 0, 18)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(122, 72, 38));
        jLabel3.setText("Seleccionar Torneo:");

        cbTorneo.setBackground(new java.awt.Color(255, 157, 101));
        cbTorneo.addItemListener(this::cbTorneoItemStateChanged);

        jLabel4.setFont(new java.awt.Font("Stencil", 0, 18)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(122, 72, 38));
        jLabel4.setText("Jugador 1:");

        cbJugador1.setBackground(new java.awt.Color(255, 157, 101));

        cbJugador2.setBackground(new java.awt.Color(255, 157, 101));

        jLabel5.setFont(new java.awt.Font("Stencil", 0, 18)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(122, 72, 38));
        jLabel5.setText("Jugador 2:");

        btnRegistrar.setBackground(new java.awt.Color(255, 195, 139));
        btnRegistrar.setFont(new java.awt.Font("Stencil", 0, 18)); // NOI18N
        btnRegistrar.setForeground(new java.awt.Color(122, 72, 38));
        btnRegistrar.setText("Registrar");
        btnRegistrar.addActionListener(this::btnRegistrarActionPerformed);

        btnRegresar.setBackground(new java.awt.Color(255, 195, 139));
        btnRegresar.setFont(new java.awt.Font("Stencil", 0, 18)); // NOI18N
        btnRegresar.setForeground(new java.awt.Color(122, 72, 38));
        btnRegresar.setText("Regresar");
        btnRegresar.addActionListener(this::btnRegresarActionPerformed);

        tbRegistros.setBackground(new java.awt.Color(255, 195, 139));
        tbRegistros.setFont(new java.awt.Font("Verdana", 0, 12)); // NOI18N
        tbRegistros.setForeground(new java.awt.Color(122, 72, 38));
        tbRegistros.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(tbRegistros);

        lblInscribir.setFont(new java.awt.Font("Stencil", 0, 16)); // NOI18N
        lblInscribir.setForeground(new java.awt.Color(122, 72, 38));
        lblInscribir.setText("Inscripción");

        lblPartidaGan.setFont(new java.awt.Font("Stencil", 0, 16)); // NOI18N
        lblPartidaGan.setForeground(new java.awt.Color(122, 72, 38));
        lblPartidaGan.setText("Partida");

        lblGanador.setFont(new java.awt.Font("Stencil", 0, 16)); // NOI18N
        lblGanador.setForeground(new java.awt.Color(122, 72, 38));
        lblGanador.setText("Ganador");

        cbUsuarioInscribir.setBackground(new java.awt.Color(255, 157, 101));
        cbUsuarioInscribir.setFont(new java.awt.Font("Stencil", 0, 14)); // NOI18N
        cbUsuarioInscribir.setForeground(new java.awt.Color(122, 72, 38));
        cbUsuarioInscribir.setModel(new javax.swing.DefaultComboBoxModel<Usuario>());
        cbUsuarioInscribir.setPreferredSize(new java.awt.Dimension(72, 24));

        cbPartidaGanador.setBackground(new java.awt.Color(255, 157, 101));
        cbPartidaGanador.setFont(new java.awt.Font("Stencil", 0, 14)); // NOI18N
        cbPartidaGanador.setForeground(new java.awt.Color(122, 72, 38));
        cbPartidaGanador.setModel(new javax.swing.DefaultComboBoxModel<Partida>());
        cbPartidaGanador.setPreferredSize(new java.awt.Dimension(72, 24));
        cbPartidaGanador.addItemListener(this::cbPartidaGanadorItemStateChanged);

        cbGanador.setBackground(new java.awt.Color(255, 157, 101));
        cbGanador.setFont(new java.awt.Font("Stencil", 0, 14)); // NOI18N
        cbGanador.setForeground(new java.awt.Color(122, 72, 38));
        cbGanador.setModel(new javax.swing.DefaultComboBoxModel<Usuario>());
        cbGanador.setPreferredSize(new java.awt.Dimension(72, 24));

        btnInscribir.setBackground(new java.awt.Color(255, 195, 139));
        btnInscribir.setFont(new java.awt.Font("Stencil", 0, 16)); // NOI18N
        btnInscribir.setForeground(new java.awt.Color(122, 72, 38));
        btnInscribir.setText("Inscribir");
        btnInscribir.addActionListener(this::btnInscribirActionPerformed);

        btnGuardarGanador.setBackground(new java.awt.Color(255, 195, 139));
        btnGuardarGanador.setFont(new java.awt.Font("Stencil", 0, 16)); // NOI18N
        btnGuardarGanador.setForeground(new java.awt.Color(122, 72, 38));
        btnGuardarGanador.setText("Guardar ganador");
        btnGuardarGanador.addActionListener(this::btnGuardarGanadorActionPerformed);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(60, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblInscribir)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(9, 9, 9)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(lblGanador)
                                    .addComponent(lblPartidaGan))))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(cbPartidaGanador, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cbGanador, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cbUsuarioInscribir, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(25, 25, 25)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btnGuardarGanador)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(26, 26, 26)
                                .addComponent(btnInscribir)))
                        .addGap(55, 55, 55))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addGap(93, 93, 93))))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jScrollPane1))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(127, 127, 127)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel2)
                                .addGap(18, 18, 18)
                                .addComponent(txtCodigoPartida, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                    .addComponent(btnRegistrar, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(btnRegresar, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                        .addComponent(jLabel4)
                                        .addComponent(jLabel3)
                                        .addComponent(jLabel5))
                                    .addGap(18, 18, 18)
                                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(cbTorneo, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(cbJugador1, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(cbJugador2, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap(22, Short.MAX_VALUE)
                .addComponent(jLabel1)
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(txtCodigoPartida, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(cbTorneo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(cbJugador1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(cbJugador2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnRegistrar, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnRegresar, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(27, 27, 27)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 251, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(27, 27, 27)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblInscribir)
                            .addComponent(cbUsuarioInscribir, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblPartidaGan)
                            .addComponent(cbPartidaGanador, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblGanador)
                            .addComponent(cbGanador, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(1, 1, 1)
                        .addComponent(btnInscribir)
                        .addGap(36, 36, 36)
                        .addComponent(btnGuardarGanador, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(24, 24, 24))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnRegistrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistrarActionPerformed
         if (usuario.getRol() != Rol.Administrador && usuario.getRol() != Rol.Organizador) {
            JOptionPane.showMessageDialog(this,"Su rol solo permite consultar sus partidas.");
            return;
        }
        String codigoPartida = txtCodigoPartida.getText().trim();
        Torneo torneoSel = (Torneo) cbTorneo.getSelectedItem();
        Usuario j1Sel = (Usuario) cbJugador1.getSelectedItem();
        Usuario j2Sel = (Usuario) cbJugador2.getSelectedItem();
        if (codigoPartida.equals("") || torneoSel == null|| j1Sel == null || j2Sel == null) {
            JOptionPane.showMessageDialog(this,"Debe completar todos los campos y seleccionar un torneo y dos jugadores.","Error",JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            Cliente cliente = new Cliente();
            String mensaje = cliente.registrarPartida(codigoPartida,torneoSel.getCodigo(),j1Sel.getCodigo(),j2Sel.getCodigo());
            if (mensaje.equals("ERROR_SQL")) {
                JOptionPane.showMessageDialog(this,"No se pudo registrar la partida en la base de datos.","Error MySQL",JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (mensaje.equals("Partida registrada exitosamente.")) {
                txtCodigoPartida.setText("");
                if (cargarDatosServidor()) {
                    cargarListasDesplegables();
                    actualizarJugadoresPorTorneo();
                    actualizarTabla();
                    aplicarPermisos();
                } else {
                    JOptionPane.showMessageDialog(this,"La partida fue guardada, pero no se pudieron actualizar los datos.");
                    return;
                }
            }

            JOptionPane.showMessageDialog(this, mensaje);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,"No se pudo conectar con el servidor.","Error de conexion",JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,"Error al registrar la partida.","Error del sistema",JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnRegistrarActionPerformed
    private void btnRegresarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegresarActionPerformed
        volverPrincipal();
    }//GEN-LAST:event_btnRegresarActionPerformed
    private void asd(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_asd
        volverPrincipal();
    }//GEN-LAST:event_asd
    private void cbTorneoItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cbTorneoItemStateChanged
        if (evt.getStateChange() == java.awt.event.ItemEvent.SELECTED) {
            actualizarJugadoresPorTorneo();
        }
    }//GEN-LAST:event_cbTorneoItemStateChanged

    private void btnInscribirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnInscribirActionPerformed
        accionInscribir();
    }//GEN-LAST:event_btnInscribirActionPerformed

    private void btnGuardarGanadorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarGanadorActionPerformed
        accionGuardarGanador();
    }//GEN-LAST:event_btnGuardarGanadorActionPerformed

    private void cbPartidaGanadorItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cbPartidaGanadorItemStateChanged
        if (evt.getStateChange() == java.awt.event.ItemEvent.SELECTED) {
            actualizarComboGanador();
        }
    }//GEN-LAST:event_cbPartidaGanadorItemStateChanged
    public static void main(String args[]) {
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        ProyectoAvance1.main(args);
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnGuardarGanador;
    private javax.swing.JButton btnInscribir;
    private javax.swing.JButton btnRegistrar;
    private javax.swing.JButton btnRegresar;
    private javax.swing.JComboBox<Usuario> cbGanador;
    private javax.swing.JComboBox<Usuario> cbJugador1;
    private javax.swing.JComboBox<Usuario> cbJugador2;
    private javax.swing.JComboBox<Partida> cbPartidaGanador;
    private javax.swing.JComboBox<Torneo> cbTorneo;
    private javax.swing.JComboBox<Usuario> cbUsuarioInscribir;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblGanador;
    private javax.swing.JLabel lblInscribir;
    private javax.swing.JLabel lblPartidaGan;
    private javax.swing.JTable tbRegistros;
    private javax.swing.JTextField txtCodigoPartida;
    // End of variables declaration//GEN-END:variables
}
