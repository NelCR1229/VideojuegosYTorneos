package com.mycompany.proyectoavance1;

public class ControladorCompetencia {

    public static synchronized DatosSistema cargarDatos() throws Exception {
        DatosSistema datos = new DatosSistema();
        // Cargar usuarios y videojuegos.
        datos.cargarUsuariosDesdeBD();
        datos.cargarVideojuegosDesdeBD();
        // Cargar torneos.
        String mensajeTorneos = Torneo.cargarEn(datos);
        if (!mensajeTorneos.equals("Torneos cargados con exito.")) {
            throw new Exception(mensajeTorneos);
        }
        // Cargar inscripciones.
        String mensajeInscripciones = Inscripcion.cargarEn(datos);
        if (!mensajeInscripciones.equals("Inscripciones cargadas con éxito.")) {
            throw new Exception(mensajeInscripciones);
        }
        // Cargar partidas.
        String mensajePartidas = Partida.cargarEn(datos);
        if (!mensajePartidas.equals("Partidas cargadas con éxito.")) {
            throw new Exception(mensajePartidas);
        }

        return datos;
    }
    public static synchronized String registrarInscripcion(String codigoTorneo, String codigoUsuario) throws Exception {
        DatosSistema datos = cargarDatos();
        Torneo torneoSeleccionado = null;
        for (Torneo torneo : datos.getTorneos()) {
            if (torneo.getCodigo().equals(codigoTorneo)) {
                torneoSeleccionado = torneo;
                break;
            }
        }
        Usuario usuarioSeleccionado = datos.buscarUsuarioPorCodigo(codigoUsuario);
        if (torneoSeleccionado == null || usuarioSeleccionado == null) {
            return "Debe seleccionar un torneo y un usuario válidos.";
        }
        if (usuarioSeleccionado.getRol() != Rol.Participante) {
            return "Solo se pueden inscribir participantes.";
        }
        if (torneoSeleccionado.getEstado() != EstadoTorneo.Abierto) {
            return "El torneo no está abierto para inscripciones.";
        }
        int inscritosActuales = 0;
        for (Inscripcion ins : datos.getInscripciones()) {
            if (ins.getTorneo().getCodigo().equals(codigoTorneo)) {
                inscritosActuales++;
                if (ins.getUsuario().getCodigo().equals(codigoUsuario)) {
                    return "El usuario ya se encuentra inscrito en este torneo.";
                }
            }
        }
        if (inscritosActuales >= torneoSeleccionado.getCupoMaximo()) {
            return "Error: El torneo ha alcanzado su límite de cupo lleno.";
        }
        int numeroInscripcion = datos.getInscripciones().size() + 1;
        String codigoInscripcion = "INS-" + numeroInscripcion;
        boolean codigoRepetido = true;
        while (codigoRepetido) {
            codigoRepetido = false;
            for (Inscripcion inscripcion : datos.getInscripciones()) {
                if (inscripcion.getCodigo().equals(codigoInscripcion)) {
                    codigoRepetido = true;
                }
            }
            if (codigoRepetido) {
                numeroInscripcion++;
                codigoInscripcion = "INS-" + numeroInscripcion;
            }
        }
        Inscripcion nuevaInscripcion = new Inscripcion(codigoInscripcion,usuarioSeleccionado,torneoSeleccionado);
        return nuevaInscripcion.agregar();
    }
    public static synchronized String registrarPartida(String codigoPartida, String codigoTorneo,String codigoJugador1, String codigoJugador2) throws Exception {
        DatosSistema datos = cargarDatos();
        if (codigoPartida == null || codigoPartida.trim().equals("")) {
            return "Debe ingresar el codigo de la partida.";
        }
        Torneo torneoSeleccionado = null;
        for (Torneo torneo : datos.getTorneos()) {
            if (torneo.getCodigo().equals(codigoTorneo)) {
                torneoSeleccionado = torneo;
                break;
            }
        }
        Usuario jugador1 = datos.buscarUsuarioPorCodigo(codigoJugador1);
        Usuario jugador2 = datos.buscarUsuarioPorCodigo(codigoJugador2);
        if (torneoSeleccionado == null || jugador1 == null || jugador2 == null) {
            return "Debe seleccionar un torneo y dos jugadores validos.";
        }
        for (Partida partida : datos.getPartidas()) {
            if (partida.getCodigo().equalsIgnoreCase(codigoPartida)) {
                return "Ya existe una partida con ese codigo.";
            }
        }
        if (jugador1.getCodigo().equals(jugador2.getCodigo())) {
            return "Un jugador no puede enfrentarse a si mismo.";
        }
        boolean jugador1Inscrito = false;
        boolean jugador2Inscrito = false;

        for (Inscripcion inscripcion : datos.getInscripciones()) {
            if (inscripcion.getTorneo().getCodigo().equals(codigoTorneo)) {
                if (inscripcion.getUsuario().getCodigo().equals(codigoJugador1)) {
                    jugador1Inscrito = true;
                }
                if (inscripcion.getUsuario().getCodigo().equals(codigoJugador2)) {
                    jugador2Inscrito = true;
                }
            }
        }
        if (!jugador1Inscrito || !jugador2Inscrito) {
            return "Los dos jugadores deben estar inscritos en el torneo.";
        }
        Partida nuevaPartida = new Partida(codigoPartida,torneoSeleccionado,jugador1,jugador2);
        return nuevaPartida.agregar();
    }

    public static synchronized String registrarGanador(String codigoPartida, String codigoGanador) throws Exception {
        DatosSistema datos = cargarDatos();
        Partida partidaSeleccionada = null;
        for (Partida partida : datos.getPartidas()) {
            if (partida.getCodigo().equals(codigoPartida)) {
                partidaSeleccionada = partida;
                break;
            }
        }
        if (partidaSeleccionada == null) {
            return "No se encontro la partida.";
        }
        Usuario ganadorSeleccionado= datos.buscarUsuarioPorCodigo(codigoGanador);
        if (ganadorSeleccionado == null) {
            return "No se encontro el jugador.";
        }
        boolean valido = ganadorSeleccionado.getCodigo().equals(partidaSeleccionada.getJugador1().getCodigo())|| ganadorSeleccionado.getCodigo().equals(partidaSeleccionada.getJugador2().getCodigo());
        if (!valido) {
            return "El ganador debe ser Jugador 1 o Jugador 2 de la partida.";
        }
        partidaSeleccionada.setGanador(ganadorSeleccionado);
        return partidaSeleccionada.actualizarGanador();
    }
    
    public static boolean puedeGestionar(String codigoUsuario)throws Exception {
        UsuarioDAO dao = new UsuarioDAO();
        Usuario usuario = dao.buscarUsuarioPorCodigo(codigoUsuario);
        if (usuario == null) {
            return false;
        }
        return usuario.getRol() == Rol.Administrador || usuario.getRol() == Rol.Organizador;
    }
    public static boolean puedeInscribir(String codigoSolicitante, String codigoParticipante)throws Exception {
        UsuarioDAO dao = new UsuarioDAO();
        Usuario usuario = dao.buscarUsuarioPorCodigo(codigoSolicitante);
        if (usuario == null) {
            return false;
        }
        if (usuario.getRol() == Rol.Administrador || usuario.getRol() == Rol.Organizador) {
            return true;
        }
        if (usuario.getRol() == Rol.Participante) {
            return usuario.getCodigo().equals(codigoParticipante);
        }
        return false;
    }

}
