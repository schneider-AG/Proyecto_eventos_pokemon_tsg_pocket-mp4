package vista;

import controlador.ControladorJuego;
import modelo.EstadoJuego;

/** Contrato entre el controlador y una vista sin exponer entidades mutables. */
public interface VistaJuego {
    void iniciar(ControladorJuego controlador);
    void mostrarEstado(EstadoJuego estado);
    void mostrarCambioTurno(String nombre);
    void mostrarMensaje(String mensaje);
    void mostrarError(String error);
    void solicitarRetirada();
    void solicitarReemplazoActivo();
    void anunciarGanador(String nombreGanador, String texto);
}
