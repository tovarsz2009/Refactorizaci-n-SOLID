package parqueadero.modelo;

public class Moto extends Vehiculo {

    public Moto(String placa) {
        super(placa, "MOTO");
    }
    @Override public int getCuposDisponibles() { return 3; }
    @Override public double getTarifaPorHora() { return 2000; }
}
