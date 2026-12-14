package parqueadero.servicio;

import java.time.LocalDateTime;

import parqueadero.modelo.Cliente;
import parqueadero.modelo.MedioPago;
import parqueadero.modelo.Registro;
import parqueadero.modelo.Vehiculo;
import parqueadero.notificacion.Notificador;
import parqueadero.repositorio.Repositorio;
import parqueadero.util.Moneda;

public class ParqueaderoService {

    private final Repositorio repositorio;
    private final Notificador notificador;
    private final CalculadoraTarifa calculadora;
    private final Caja caja;
    private final ImpresoraTiquetes impresora;

    public ParqueaderoService(Repositorio repositorio, Notificador notificador) {
        this.repositorio = repositorio;
        this.notificador = notificador;
        this.calculadora = new CalculadoraTarifa();
        this.caja = new Caja();
        this.impresora = new ImpresoraTiquetes();
    }

    public void registrarEntrada(Vehiculo vehiculo, Cliente cliente, LocalDateTime hora) {
        int cupos = vehiculo.getTipo().getCupoMaximo();
        if (repositorio.contarActivosPorTipo(vehiculo.getTipo()) >= cupos) {
            impresora.aviso("No hay cupo para " + vehiculo.getTipo().getEtiqueta()
                    + " (" + vehiculo.getIdentificador() + ")");
            return;
        }

        Registro registro = new Registro(vehiculo, cliente, hora);
        repositorio.guardar(registro);
        impresora.tiqueteEntrada(registro);
    }

    public void registrarSalida(String identificador, LocalDateTime hora, String medioPagoTexto) {
        Registro registro = repositorio.buscarActivo(identificador);
        if (registro == null) {
            impresora.aviso("No se encontro el vehiculo " + identificador);
            return;
        }

        MedioPago medioPago = MedioPago.desde(medioPagoTexto);
        if (medioPago == null) {
            impresora.aviso("Medio de pago no valido: " + medioPagoTexto);
            return;
        }

        long horas = calculadora.calcularHoras(registro.getHoraEntrada(), hora);
        double valor = calculadora.calcularValor(registro.getTipo(), registro.getCliente(), horas);
        valor = medioPago.aplicarRecargo(valor);

        String referencia = caja.registrar(medioPago, valor);

        if (!registro.getCliente().esMensualidad()) {
            registro.getCliente().registrarPago(valor);
        }
        registro.cerrar(hora, valor, medioPago);

        String valorTexto = registro.getCliente().esMensualidad()
                ? "Mensualidad"
                : Moneda.formatear(valor);
        impresora.tiqueteSalida(registro, horas, valorTexto, referencia);

        if (registro.getCliente().getCorreo() != null) {
            notificador.enviar(registro.getCliente().getCorreo(), "Salida registrada",
                    "Su vehiculo " + registro.getIdentificador() + " salio a las " + hora.toLocalTime() + ".");
        }
        impresora.lineaEnBlanco();
    }

    public void cerrarCaja() {
        impresora.cierreCaja(caja);
        caja.reiniciar();
    }

    public void generarReporteMensual() {
        impresora.reporteMensual(ReporteMensual.generar(repositorio.listar()));
    }

    public void enviarCorreoPromocional(String mensaje) {
        for (Registro registro : repositorio.listar()) {
            if (registro.getCliente().getCorreo() != null) {
                notificador.enviar(registro.getCliente().getCorreo(), "Promocion", mensaje);
            }
        }
        impresora.lineaEnBlanco();
    }
}
