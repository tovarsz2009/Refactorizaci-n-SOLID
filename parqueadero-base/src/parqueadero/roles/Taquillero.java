package parqueadero.roles;

import java.time.LocalDateTime;

import parqueadero.modelo.Cliente;
import parqueadero.modelo.Vehiculo;
import parqueadero.servicio.ParqueaderoService;

public class Taquillero implements OperacionesTaquilla {

    private final String nombre;
    private final ParqueaderoService servicio;

    public Taquillero(String nombre, ParqueaderoService servicio) {
        this.nombre = nombre;
        this.servicio = servicio;
    }

    @Override
    public void registrarEntrada(Vehiculo vehiculo, Cliente cliente, LocalDateTime hora) {
        servicio.registrarEntrada(vehiculo, cliente, hora);
    }

    @Override
    public void registrarSalida(String identificador, LocalDateTime hora, String medioPago) {
        servicio.registrarSalida(identificador, hora, medioPago);
    }

    public String getNombre() {
        return nombre;
    }
}
