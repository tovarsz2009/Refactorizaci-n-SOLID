package parqueadero.repositorio;

import java.util.List;

import parqueadero.modelo.Registro;
import parqueadero.modelo.TipoVehiculo;

public interface Repositorio {

    void guardar(Registro registro);

    Registro buscarActivo(String identificador);

    int contarActivosPorTipo(TipoVehiculo tipo);

    List<Registro> listar();
}
