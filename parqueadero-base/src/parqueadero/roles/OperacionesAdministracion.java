package parqueadero.roles;

public interface OperacionesAdministracion {

    void cerrarCaja();

    void generarReporteMensual();

    void enviarCorreoPromocional(String mensaje);
}
