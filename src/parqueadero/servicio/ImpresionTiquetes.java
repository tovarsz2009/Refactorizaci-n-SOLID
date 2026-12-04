package parqueadero.servicio;
import java.time.LocalDateTime;
import parqueadero.modelo.Cliente;
import parqueadero.modelo.Registro;
import parqueadero.modelo.Vehiculo;
public interface ImpresionTiquetes {
    void imprimirEntrada(Vehiculo vehiculo, String identificador, Cliente cliente, LocalDateTime hora);
    void imprimirSalida(Registro registro, LocalDateTime hora, long horas, double valor, String medioPago, String referencia, boolean mensualidad);
}
