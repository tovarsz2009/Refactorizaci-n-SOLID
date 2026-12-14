package parqueadero.servicio;

import java.io.PrintStream;

import parqueadero.modelo.MedioPago;
import parqueadero.modelo.Registro;
import parqueadero.modelo.TipoVehiculo;
import parqueadero.util.Moneda;

public class ImpresoraTiquetes {

    private static final String SEPARADOR = "==============================";

    private final PrintStream salida;

    public ImpresoraTiquetes() {
        this(System.out);
    }

    public ImpresoraTiquetes(PrintStream salida) {
        this.salida = salida;
    }

    public void tiqueteEntrada(Registro registro) {
        salida.println(SEPARADOR);
        salida.println("     PARQUEADERO EL PARQUE");
        salida.println("      TIQUETE DE ENTRADA");
        salida.println(SEPARADOR);
        salida.println("Vehiculo: " + registro.getTipo().getEtiqueta() + " " + registro.getIdentificador());
        salida.println("Cliente:  " + registro.getCliente().getNombre());
        salida.println("Entrada:  " + registro.getHoraEntrada().toLocalTime());
        salida.println(SEPARADOR);
        salida.println();
    }

    public void tiqueteSalida(Registro registro, long horas, String valorTexto, String referencia) {
        salida.println(SEPARADOR);
        salida.println("     PARQUEADERO EL PARQUE");
        salida.println("      TIQUETE DE SALIDA");
        salida.println(SEPARADOR);
        salida.println("Vehiculo: " + registro.getTipo().getEtiqueta() + " " + registro.getIdentificador());
        salida.println("Cliente:  " + registro.getCliente().getNombre());
        salida.println("Entrada:  " + registro.getHoraEntrada().toLocalTime());
        salida.println("Salida:   " + registro.getHoraSalida().toLocalTime());
        salida.println("Tiempo:   " + horas + " h");
        salida.println("Valor:    " + valorTexto);
        salida.println("Pago:     " + registro.getMedioPago().name());
        if (!referencia.isEmpty()) {
            salida.println("Ref.:     " + referencia);
        }
        salida.println(SEPARADOR);
    }

    public void cierreCaja(Caja caja) {
        salida.println("======= CIERRE DE CAJA =======");
        for (MedioPago medio : MedioPago.values()) {
            salida.println(etiquetaAlineada(medio.getEtiqueta(), 10)
                    + Moneda.formatear(caja.total(medio)));
        }
        salida.println(etiquetaAlineada("Total", 10)
                + Moneda.formatear(caja.totalGeneral()));
        salida.println(SEPARADOR);
        salida.println();
    }

    public void reporteMensual(ReporteMensual reporte) {
        salida.println("====== REPORTE MENSUAL =======");
        for (TipoVehiculo tipo : TipoVehiculo.values()) {
            salida.println(etiquetaAlineada(tipo.getEtiquetaPlural(), 12)
                    + reporte.cantidad(tipo));
        }
        salida.println(etiquetaAlineada("Ingresos", 12)
                + Moneda.formatear(reporte.getIngresos()));
        salida.println(SEPARADOR);
        salida.println();
    }

    public void aviso(String mensaje) {
        salida.println(mensaje);
        salida.println();
    }

    public void lineaEnBlanco() {
        salida.println();
    }

    private String etiquetaAlineada(String etiqueta, int ancho) {
        String texto = etiqueta + ":";
        int espacios = Math.max(1, ancho - texto.length());
        return texto + " ".repeat(espacios);
    }
}
