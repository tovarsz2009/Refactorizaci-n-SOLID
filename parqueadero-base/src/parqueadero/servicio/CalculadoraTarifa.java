package parqueadero.servicio;

import java.time.Duration;
import java.time.LocalDateTime;

import parqueadero.modelo.Cliente;
import parqueadero.modelo.TipoVehiculo;

public class CalculadoraTarifa {

    public long calcularHoras(LocalDateTime entrada, LocalDateTime salida) {
        long minutos = Duration.between(entrada, salida).toMinutes();
        long horas = minutos / 60;
        if (minutos % 60 != 0) {
            horas = horas + 1;
        }
        return horas;
    }

    public double calcularValor(TipoVehiculo tipo, Cliente cliente, long horas) {
        double valorBase = horas * tipo.getTarifaPorHora();
        return cliente.valorACobrar(valorBase);
    }
}
