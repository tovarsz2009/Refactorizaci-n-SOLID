package parqueadero.servicio;

import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.Locale;

import parqueadero.modelo.Registro;

public class GeneradorReporteMensual implements ReporteMensual {

    public void generar(List<Registro> registros) {
        Map<String, Integer> cantidades = new HashMap<>();
        double ingresos = 0;
        for (Registro registro : registros) {
            cantidades.merge(registro.tipo, 1, Integer::sum);
            if (!registro.activo) {
                ingresos += registro.valor;
            }
        }
        System.out.println("====== REPORTE MENSUAL =======");
        System.out.println("Carros:     " + cantidades.getOrDefault("CARRO", 0));
        System.out.println("Motos:      " + cantidades.getOrDefault("MOTO", 0));
        System.out.println("Bicicletas: " + cantidades.getOrDefault("BICICLETA", 0));
        System.out.println("Camionetas: " + cantidades.getOrDefault("CAMIONETA", 0));
        System.out.println("Ingresos:   " + String.format(Locale.ROOT, "$%,.0f", ingresos).replace(',', '.'));
        System.out.println("==============================");
        System.out.println();
    }
}
