package parqueadero.modelo;

public abstract class Vehiculo {

    private final String identificador;
    private final TipoVehiculo tipo;

    protected Vehiculo(String identificador, TipoVehiculo tipo) {
        this.identificador = identificador;
        this.tipo = tipo;
    }

    public String getIdentificador() {
        return identificador;
    }

    public TipoVehiculo getTipo() {
        return tipo;
    }
}
