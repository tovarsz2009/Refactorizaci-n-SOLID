package parqueadero.servicio;

import java.util.Locale;

import parqueadero.modelo.Cliente;
import parqueadero.modelo.Registro;
import parqueadero.modelo.Vehiculo;

/** Presenta los tiquetes de entrada y salida en consola. */
public class ImpresorTiquetes implements ImpresionTiquetes {

    public void imprimirEntrada(Vehiculo vehiculo, String identificador, Cliente cliente, java.time.LocalDateTime hora) {
        System.out.println("==============================");
        System.out.println("     PARQUEADERO EL PARQUE");
        System.out.println("      TIQUETE DE ENTRADA");
        System.out.println("==============================");
        System.out.println("Vehiculo: " + vehiculo.getTipo() + " " + identificador);
        System.out.println("Cliente:  " + cliente.getNombre());
        System.out.println("Entrada:  " + hora.toLocalTime());
        System.out.println("==============================");
        System.out.println();
    }

    public void imprimirSalida(Registro registro, java.time.LocalDateTime hora, long horas, double valor,
            String medioPago, String referencia, boolean mensualidad) {
        System.out.println("==============================");
        System.out.println("     PARQUEADERO EL PARQUE");
        System.out.println("      TIQUETE DE SALIDA");
        System.out.println("==============================");
        System.out.println("Vehiculo: " + registro.tipo + " " + registro.identificador);
        System.out.println("Cliente:  " + registro.cliente.getNombre());
        System.out.println("Entrada:  " + registro.horaEntrada.toLocalTime());
        System.out.println("Salida:   " + hora.toLocalTime());
        System.out.println("Tiempo:   " + horas + " h");
        if (mensualidad) {
            System.out.println("Valor:    Mensualidad");
        } else {
            System.out.println("Valor:    " + formato(valor));
        }
        System.out.println("Pago:     " + medioPago);
        if (!referencia.isEmpty()) {
            System.out.println("Ref.:     " + referencia);
        }
        System.out.println("==============================");
    }

    private String formato(double valor) {
        return String.format(Locale.ROOT, "$%,.0f", valor).replace(',', '.');
    }
}
