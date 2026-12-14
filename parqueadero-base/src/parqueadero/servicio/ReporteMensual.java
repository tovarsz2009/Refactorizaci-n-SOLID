package parqueadero.servicio;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import parqueadero.modelo.Registro;
import parqueadero.modelo.TipoVehiculo;

public class ReporteMensual {

    private final Map<TipoVehiculo, Integer> cantidades;
    private final double ingresos;

    private ReporteMensual(Map<TipoVehiculo, Integer> cantidades, double ingresos) {
        this.cantidades = cantidades;
        this.ingresos = ingresos;
    }

    public static ReporteMensual generar(List<Registro> registros) {
        Map<TipoVehiculo, Integer> cantidades = new EnumMap<>(TipoVehiculo.class);
        for (TipoVehiculo tipo : TipoVehiculo.values()) {
            cantidades.put(tipo, 0);
        }

        double ingresos = 0;
        for (Registro registro : registros) {
            cantidades.merge(registro.getTipo(), 1, Integer::sum);
            if (!registro.isActivo()) {
                ingresos = ingresos + registro.getValor();
            }
        }

        return new ReporteMensual(cantidades, ingresos);
    }

    public int cantidad(TipoVehiculo tipo) {
        return cantidades.getOrDefault(tipo, 0);
    }

    public double getIngresos() {
        return ingresos;
    }
}
