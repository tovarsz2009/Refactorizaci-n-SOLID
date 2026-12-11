package parqueadero.servicio;

import java.time.LocalDateTime;

import parqueadero.modelo.Cliente;
import parqueadero.modelo.Registro;
import parqueadero.modelo.Vehiculo;
import parqueadero.notificacion.Notificador;
import parqueadero.repositorio.RepositorioRegistros;

public class ParqueaderoService implements ServicioParqueadero {

    private final RepositorioRegistros repositorio;
    private final Notificador notificador;
    private final CalculadoraEstadias calculadoraTarifa;
    private final GestionCaja gestorCaja;
    private final ImpresionTiquetes impresorTiquetes;
    private final ReporteMensual generadorReporte;

    public ParqueaderoService(RepositorioRegistros repositorio, Notificador notificador,
            CalculadoraEstadias calculadoraTarifa, GestionCaja gestorCaja,
            ImpresionTiquetes impresorTiquetes, ReporteMensual generadorReporte) {
        this.repositorio = repositorio;
        this.notificador = notificador;
        this.calculadoraTarifa = calculadoraTarifa;
        this.gestorCaja = gestorCaja;
        this.impresorTiquetes = impresorTiquetes;
        this.generadorReporte = generadorReporte;
    }

    public void registrarEntrada(Vehiculo vehiculo, Cliente cliente, LocalDateTime hora) {
        String identificador = vehiculo.getIdentificador();
        int cupos = vehiculo.getCuposDisponibles();

        if (repositorio.contarActivosPorTipo(vehiculo.getTipo()) >= cupos) {
            System.out.println("No hay cupo para " + vehiculo.getTipo() + " (" + identificador + ")");
            System.out.println();
            return;
        }

        Registro registro = new Registro();
        registro.identificador = identificador;
        registro.tipo = vehiculo.getTipo();
        registro.tarifaPorHora = vehiculo.getTarifaPorHora();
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
        boolean mensualidad = registro.cliente.isMensualidad();
        double valor = calculadoraTarifa.calcularValor(registro.tarifaPorHora, horas, registro.cliente, mensualidad);
        ResultadoPago resultadoPago = gestorCaja.registrarPago(medioPago, valor);
        if (resultadoPago == null) {
            System.out.println("Medio de pago no valido: " + medioPago);
            System.out.println();
            return;
        }

        valor = resultadoPago.getValor();
        String referencia = resultadoPago.getReferencia();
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
