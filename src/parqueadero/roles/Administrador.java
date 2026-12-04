package parqueadero.roles;

import parqueadero.servicio.ServicioParqueadero;

public class Administrador implements CierreCaja, ReportesParqueadero, NotificacionesPromocionales {

    private ServicioParqueadero servicio;

    public Administrador(String nombre, ServicioParqueadero servicio) {
        this.servicio = servicio;
    }

    @Override
    public void cerrarCaja() {
        servicio.cerrarCaja();
    }

    @Override
    public void generarReporteMensual() {
        servicio.generarReporteMensual();
    }

    @Override
    public void enviarCorreoPromocional(String mensaje) {
        servicio.enviarCorreoPromocional(mensaje);
    }
}
