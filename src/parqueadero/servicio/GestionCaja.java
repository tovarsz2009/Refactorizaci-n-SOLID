package parqueadero.servicio;

public interface GestionCaja {
    ResultadoPago registrarPago(String medioPago, double valor);
    void cerrarCaja();
}
