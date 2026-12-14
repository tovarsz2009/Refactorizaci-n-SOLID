package parqueadero.servicio;

import java.util.EnumMap;
import java.util.Map;

import parqueadero.modelo.MedioPago;

public class Caja {

    private final Map<MedioPago, Double> totales = new EnumMap<>(MedioPago.class);
    private final Map<MedioPago, Integer> consecutivos = new EnumMap<>(MedioPago.class);

    public Caja() {
        for (MedioPago medio : MedioPago.values()) {
            consecutivos.put(medio, medio.getConsecutivoInicial());
        }
        reiniciar();
    }

    public String registrar(MedioPago medio, double valor) {
        totales.merge(medio, valor, Double::sum);
        if (!medio.generaReferencia()) {
            return "";
        }
        int consecutivo = consecutivos.merge(medio, 1, Integer::sum);
        return medio.getPrefijoReferencia() + consecutivo;
    }

    public double total(MedioPago medio) {
        return totales.getOrDefault(medio, 0.0);
    }

    public double totalGeneral() {
        double total = 0;
        for (MedioPago medio : MedioPago.values()) {
            total = total + total(medio);
        }
        return total;
    }

    public void reiniciar() {
        for (MedioPago medio : MedioPago.values()) {
            totales.put(medio, 0.0);
        }
    }
}
