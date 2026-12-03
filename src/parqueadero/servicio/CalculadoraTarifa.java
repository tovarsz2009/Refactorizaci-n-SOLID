package parqueadero.servicio;

import java.time.Duration;
import java.time.LocalDateTime;

import parqueadero.modelo.Cliente;

/** Calcula el tiempo facturable y el valor de una estadía. */
public class CalculadoraTarifa {

    public long calcularHoras(LocalDateTime entrada, LocalDateTime salida) {
        long minutos = Duration.between(entrada, salida).toMinutes();
        return minutos / 60 + (minutos % 60 == 0 ? 0 : 1);
    }

    public double calcularValor(String tipo, long horas, Cliente cliente, boolean mensualidad) {
        double tarifaPorHora;
        if (tipo.equals("CARRO")) {
            tarifaPorHora = 4000;
        } else if (tipo.equals("MOTO")) {
            tarifaPorHora = 2000;
        } else if (tipo.equals("BICICLETA")) {
            tarifaPorHora = 500;
        } else {
            tarifaPorHora = 0;
        }

        double valor = horas * tarifaPorHora;
        if (cliente.isEstudiante()) {
            valor -= valor * 0.10;
        }
        return mensualidad ? 0 : valor;
    }
}
