package parqueadero.modelo;

public class Vehiculo {

    protected String placa;
    protected String tipo;

    public Vehiculo(String placa, String tipo) {
        this.placa = placa;
        this.tipo = tipo;
    }

    public String getTipo() {
        return tipo;
    }

    public String getIdentificador() { return placa; }
    public int getCuposDisponibles() { return 0; }
    public double getTarifaPorHora() { return 0; }
}
