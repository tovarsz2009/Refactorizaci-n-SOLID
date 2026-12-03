package parqueadero.servicio;

import java.time.LocalDateTime;

import parqueadero.modelo.Bicicleta;
import parqueadero.modelo.Cliente;
import parqueadero.modelo.ClienteMensualidad;
import parqueadero.modelo.Registro;
import parqueadero.modelo.Vehiculo;
import parqueadero.notificacion.NotificadorCorreo;
import parqueadero.repositorio.RepositorioMemoria;

/** Coordina las operaciones del parqueadero y delega tareas especializadas. */
public class ParqueaderoService {

    private RepositorioMemoria repositorio = new RepositorioMemoria();
    private NotificadorCorreo notificador = new NotificadorCorreo();
    private CalculadoraTarifa calculadoraTarifa = new CalculadoraTarifa();
    private GestorCaja gestorCaja = new GestorCaja();
    private ImpresorTiquetes impresorTiquetes = new ImpresorTiquetes();
    private GeneradorReporteMensual generadorReporte = new GeneradorReporteMensual();

    public void registrarEntrada(Vehiculo vehiculo, Cliente cliente, LocalDateTime hora) {
        String identificador;
        if (vehiculo instanceof Bicicleta) {
            identificador = ((Bicicleta) vehiculo).getCodigoFicha();
        } else {
            identificador = vehiculo.getPlaca();
        }

        int cupos;
        switch (vehiculo.getTipo()) {
            case "CARRO":
                cupos = 2;
                break;
            case "MOTO":
                cupos = 3;
                break;
            case "BICICLETA":
                cupos = 5;
                break;
            default:
                System.out.println("Tipo de vehiculo no soportado: " + vehiculo.getTipo());
                return;
        }

        if (repositorio.contarActivosPorTipo(vehiculo.getTipo()) >= cupos) {
            System.out.println("No hay cupo para " + vehiculo.getTipo() + " (" + identificador + ")");
            System.out.println();
            return;
        }

        Registro registro = new Registro();
        registro.identificador = identificador;
        registro.tipo = vehiculo.getTipo();
        registro.cliente = cliente;
        registro.horaEntrada = hora;
        registro.activo = true;
        repositorio.guardar(registro);

        impresorTiquetes.imprimirEntrada(vehiculo, identificador, cliente, hora);
    }

    public void registrarSalida(String identificador, LocalDateTime hora, String medioPago) {
        Registro registro = repositorio.buscarActivo(identificador);
        if (registro == null) {
            System.out.println("No se encontro el vehiculo " + identificador);
            System.out.println();
            return;
        }

        long horas = calculadoraTarifa.calcularHoras(registro.horaEntrada, hora);
        boolean mensualidad = registro.cliente instanceof ClienteMensualidad;
        double valor = calculadoraTarifa.calcularValor(registro.tipo, horas, registro.cliente, mensualidad);
        if (medioPago.equals("TARJETA")) {
            valor += valor * 0.03;
        }

        String referencia = gestorCaja.registrarPago(medioPago, valor);
        if (referencia == null) {
            System.out.println("Medio de pago no valido: " + medioPago);
            System.out.println();
            return;
        }

        if (!mensualidad) {
            registro.cliente.pagar(valor);
        }

        registro.horaSalida = hora;
        registro.valor = valor;
        registro.medioPago = medioPago;
        registro.activo = false;

        impresorTiquetes.imprimirSalida(registro, hora, horas, valor, medioPago, referencia, mensualidad);

        if (registro.cliente.getCorreo() != null) {
            notificador.enviar(registro.cliente.getCorreo(), "Salida registrada",
                    "Su vehiculo " + registro.identificador + " salio a las " + hora.toLocalTime() + ".");
        }
        System.out.println();
    }

    public void cerrarCaja() {
        gestorCaja.cerrarCaja();
    }

    public void generarReporteMensual() {
        generadorReporte.generar(repositorio.listar());
    }

    public void enviarCorreoPromocional(String mensaje) {
        for (Registro registro : repositorio.listar()) {
            if (registro.cliente.getCorreo() != null) {
                notificador.enviar(registro.cliente.getCorreo(), "Promocion", mensaje);
            }
        }
        System.out.println();
    }
}
