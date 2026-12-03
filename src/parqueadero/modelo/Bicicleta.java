package parqueadero.modelo;

public class Bicicleta extends Vehiculo {

    private String codigoFicha;

    public Bicicleta(String codigoFicha) {
        super(null, "BICICLETA");
        this.codigoFicha = codigoFicha;
    }

    @Override
    public String getPlaca() {
        throw new UnsupportedOperationException("Las bicicletas no tienen placa");
    }

    public String getCodigoFicha() {
        return codigoFicha;
    }
    @Override public String getIdentificador() { return codigoFicha; }
    @Override public int getCuposDisponibles() { return 5; }
    @Override public double getTarifaPorHora() { return 500; }
}
