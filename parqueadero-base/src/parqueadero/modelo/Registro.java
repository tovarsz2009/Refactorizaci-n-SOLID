package parqueadero.modelo;

import java.time.LocalDateTime;

/**
 * Registro de una visita al parqueadero.
 *
 * Los campos antes eran public y cualquiera podia cambiar el valor o marcar el
 * registro como inactivo. Ahora el cambio de estado solo ocurre en cerrar().
 */
public class Registro {

    private final Vehiculo vehiculo;
    private final Cliente cliente;
    private final LocalDateTime horaEntrada;
    private LocalDateTime horaSalida;
    private double valor;
    private MedioPago medioPago;
    private boolean activo;

    public Registro(Vehiculo vehiculo, Cliente cliente, LocalDateTime horaEntrada) {
        this.vehiculo = vehiculo;
        this.cliente = cliente;
        this.horaEntrada = horaEntrada;
        this.activo = true;
    }

    public void cerrar(LocalDateTime horaSalida, double valor, MedioPago medioPago) {
        this.horaSalida = horaSalida;
        this.valor = valor;
        this.medioPago = medioPago;
        this.activo = false;
    }

    public String getIdentificador() {
        return vehiculo.getIdentificador();
    }

    public TipoVehiculo getTipo() {
        return vehiculo.getTipo();
    }

    public Cliente getCliente() {
        return cliente;
    }

    public LocalDateTime getHoraEntrada() {
        return horaEntrada;
    }

    public LocalDateTime getHoraSalida() {
        return horaSalida;
    }

    public double getValor() {
        return valor;
    }

    public MedioPago getMedioPago() {
        return medioPago;
    }

    public boolean isActivo() {
        return activo;
    }
}
