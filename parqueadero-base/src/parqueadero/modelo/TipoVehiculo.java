package parqueadero.modelo;

public enum TipoVehiculo {

    CARRO("CARRO", "Carros", 4000.0, 2),
    MOTO("MOTO", "Motos", 2000.0, 3),
    BICICLETA("BICICLETA", "Bicicletas", 500.0, 5),
    CAMIONETA("CAMIONETA", "Camionetas", 5000.0, 1);

    private final String etiqueta;
    private final String etiquetaPlural;
    private final double tarifaPorHora;
    private final int cupoMaximo;

    TipoVehiculo(String etiqueta, String etiquetaPlural, double tarifaPorHora, int cupoMaximo) {
        this.etiqueta = etiqueta;
        this.etiquetaPlural = etiquetaPlural;
        this.tarifaPorHora = tarifaPorHora;
        this.cupoMaximo = cupoMaximo;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public String getEtiquetaPlural() {
        return etiquetaPlural;
    }

    public double getTarifaPorHora() {
        return tarifaPorHora;
    }

    public int getCupoMaximo() {
        return cupoMaximo;
    }
}
