package parqueadero.modelo;

public class Camioneta extends Vehiculo {

    public Camioneta(String placa) {
        super(placa, "CAMIONETA");
    }

    @Override
    public int getCuposDisponibles() {
        return 1;
    }

    @Override
    public double getTarifaPorHora() {
        return 5000;
    }
}
