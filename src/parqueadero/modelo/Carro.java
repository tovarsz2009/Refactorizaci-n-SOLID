package parqueadero.modelo;

public class Carro extends Vehiculo {

    public Carro(String placa) {
        super(placa, "CARRO");
    }
    public String getPlaca() { return placa; }

    @Override public int getCuposDisponibles() { return 2; }
    @Override public double getTarifaPorHora() { return 4000; }
}
