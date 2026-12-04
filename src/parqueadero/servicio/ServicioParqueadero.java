package parqueadero.servicio;

import java.time.LocalDateTime;
import parqueadero.modelo.Cliente;
import parqueadero.modelo.Vehiculo;

public interface ServicioParqueadero {
    void registrarEntrada(Vehiculo vehiculo, Cliente cliente, LocalDateTime hora);
    void registrarSalida(String identificador, LocalDateTime hora, String medioPago);
    void cerrarCaja();
    void generarReporteMensual();
    void enviarCorreoPromocional(String mensaje);
}
