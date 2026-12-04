package parqueadero.servicio;

import java.util.Locale;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public class GestorCaja implements GestionCaja {

    private double totalEfectivo;
    private double totalTarjeta;
    private double totalNequi;
    private int consecutivoNequi = 1000;
    private final Map<String, Function<Double, String>> pagos = new HashMap<>();

    public GestorCaja() {
        pagos.put("EFECTIVO", valor -> { totalEfectivo += valor; return ""; });
        pagos.put("TARJETA", valor -> { totalTarjeta += valor; return ""; });
        pagos.put("NEQUI", valor -> { consecutivoNequi++; totalNequi += valor; return "NEQUI-" + consecutivoNequi; });
    }

    public String registrarPago(String medioPago, double valor) {
        Function<Double, String> pago = pagos.get(medioPago);
        return pago == null ? null : pago.apply(valor);
    }

    public void cerrarCaja() {
        double total = totalEfectivo + totalTarjeta + totalNequi;
        System.out.println("======= CIERRE DE CAJA =======");
        System.out.println("Efectivo: " + formato(totalEfectivo));
        System.out.println("Tarjeta:  " + formato(totalTarjeta));
        System.out.println("Nequi:    " + formato(totalNequi));
        System.out.println("Total:    " + formato(total));
        System.out.println("==============================");
        System.out.println();
        totalEfectivo = 0;
        totalTarjeta = 0;
        totalNequi = 0;
    }

    private String formato(double valor) {
        return String.format(Locale.ROOT, "$%,.0f", valor).replace(',', '.');
    }
}
