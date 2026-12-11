package parqueadero.servicio;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;

public class GestorCaja implements GestionCaja {

    private double totalEfectivo;
    private double totalTarjeta;
    private double totalNequi;
    private double totalDaviplata;
    private int consecutivoNequi = 1000;
    private int consecutivoDaviplata = 2000;
    private final Map<String, Function<Double, ResultadoPago>> pagos = new HashMap<>();

    public GestorCaja() {
        pagos.put("EFECTIVO", valor -> {
            totalEfectivo += valor;
            return new ResultadoPago(valor, "");
        });
        pagos.put("TARJETA", valor -> {
            double valorConRecargo = valor + (valor * 0.03);
            totalTarjeta += valorConRecargo;
            return new ResultadoPago(valorConRecargo, "");
        });
        pagos.put("NEQUI", valor -> {
            consecutivoNequi++;
            totalNequi += valor;
            return new ResultadoPago(valor, "NEQUI-" + consecutivoNequi);
        });
        pagos.put("DAVIPLATA", valor -> {
            consecutivoDaviplata++;
            totalDaviplata += valor;
            return new ResultadoPago(valor, "DAVIPLATA-" + consecutivoDaviplata);
        });
    }

    @Override
    public ResultadoPago registrarPago(String medioPago, double valor) {
        Function<Double, ResultadoPago> pago = pagos.get(medioPago);
        return pago == null ? null : pago.apply(valor);
    }

    @Override
    public void cerrarCaja() {
        double total = totalEfectivo + totalTarjeta + totalNequi + totalDaviplata;
        System.out.println("======= CIERRE DE CAJA =======");
        System.out.println("Efectivo: " + formato(totalEfectivo));
        System.out.println("Tarjeta:  " + formato(totalTarjeta));
        System.out.println("Nequi:    " + formato(totalNequi));
        System.out.println("Daviplata: " + formato(totalDaviplata));
        System.out.println("Total:    " + formato(total));
        System.out.println("==============================");
        System.out.println();
        totalEfectivo = 0;
        totalTarjeta = 0;
        totalNequi = 0;
        totalDaviplata = 0;
    }

    private String formato(double valor) {
        return String.format(Locale.ROOT, "$%,.0f", valor).replace(',', '.');
    }
}
