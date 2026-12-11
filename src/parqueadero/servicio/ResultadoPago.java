package parqueadero.servicio;

public class ResultadoPago {

    private final double valor;
    private final String referencia;

    public ResultadoPago(double valor, String referencia) {
        this.valor = valor;
        this.referencia = referencia;
    }

    public double getValor() {
        return valor;
    }

    public String getReferencia() {
        return referencia;
    }
}
