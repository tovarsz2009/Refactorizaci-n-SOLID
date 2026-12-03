package parqueadero.servicio;

import java.util.Locale;

/** Registra los recaudos por medio de pago y presenta el cierre de caja. */
public class GestorCaja {

    private double totalEfectivo;
    private double totalTarjeta;
    private double totalNequi;
    private int consecutivoNequi = 1000;

    public String registrarPago(String medioPago, double valor) {
        switch (medioPago) {
            case "EFECTIVO":
                totalEfectivo += valor;
                return "";
            case "TARJETA":
                totalTarjeta += valor;
                return "";
            case "NEQUI":
                consecutivoNequi++;
                totalNequi += valor;
                return "NEQUI-" + consecutivoNequi;
            default:
                return null;
        }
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
