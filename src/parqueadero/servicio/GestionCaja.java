package parqueadero.servicio;
public interface GestionCaja {
    String registrarPago(String medioPago, double valor);
    void cerrarCaja();
}
