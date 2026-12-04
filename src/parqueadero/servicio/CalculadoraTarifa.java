package parqueadero.servicio;

import java.time.Duration;
import java.time.LocalDateTime;

import parqueadero.modelo.Cliente;


public class CalculadoraTarifa implements CalculadoraEstadias {

    public long calcularHoras(LocalDateTime entrada, LocalDateTime salida) {
        long minutos = Duration.between(entrada, salida).toMinutes();
        return minutos / 60 + (minutos % 60 == 0 ? 0 : 1);
    }

    public double calcularValor(double tarifaPorHora, long horas, Cliente cliente, boolean mensualidad) {
        double valor = horas * tarifaPorHora;
        if (cliente.isEstudiante()) {
            valor -= valor * 0.10;
        }
        return mensualidad ? 0 : valor;
    }
}
