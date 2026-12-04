package parqueadero.servicio;
import java.time.LocalDateTime;
import parqueadero.modelo.Cliente;
public interface CalculadoraEstadias {
    long calcularHoras(LocalDateTime entrada, LocalDateTime salida);
    double calcularValor(double tarifaPorHora, long horas, Cliente cliente, boolean mensualidad);
}
