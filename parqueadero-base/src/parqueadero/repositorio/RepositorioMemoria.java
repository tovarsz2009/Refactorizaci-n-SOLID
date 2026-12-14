package parqueadero.repositorio;

import java.util.ArrayList;
import java.util.List;

import parqueadero.modelo.Registro;
import parqueadero.modelo.TipoVehiculo;

public class RepositorioMemoria implements Repositorio {

    private final List<Registro> registros = new ArrayList<>();

    @Override
    public void guardar(Registro registro) {
        registros.add(registro);
    }

    @Override
    public Registro buscarActivo(String identificador) {
        for (Registro registro : registros) {
            if (registro.getIdentificador().equals(identificador) && registro.isActivo()) {
                return registro;
            }
        }
        return null;
    }

    @Override
    public int contarActivosPorTipo(TipoVehiculo tipo) {
        int cantidad = 0;
        for (Registro registro : registros) {
            if (registro.getTipo() == tipo && registro.isActivo()) {
                cantidad++;
            }
        }
        return cantidad;
    }

    @Override
    public List<Registro> listar() {
        return List.copyOf(registros);
    }
}
