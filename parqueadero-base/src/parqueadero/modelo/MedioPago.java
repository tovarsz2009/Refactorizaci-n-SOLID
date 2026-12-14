package parqueadero.modelo;

public enum MedioPago {

    EFECTIVO("Efectivo", 0.0, null, 0),
    TARJETA("Tarjeta", 0.03, null, 0),
    NEQUI("Nequi", 0.0, "NEQUI-", 1000),
    DAVIPLATA("Daviplata", 0.0, "DAVIPLATA-", 2000);

    private final String etiqueta;
    private final double recargo;
    private final String prefijoReferencia;
    private final int consecutivoInicial;

    MedioPago(String etiqueta, double recargo, String prefijoReferencia, int consecutivoInicial) {
        this.etiqueta = etiqueta;
        this.recargo = recargo;
        this.prefijoReferencia = prefijoReferencia;
        this.consecutivoInicial = consecutivoInicial;
    }

    public double aplicarRecargo(double valor) {
        return valor + (valor * recargo);
    }

    public boolean generaReferencia() {
        return prefijoReferencia != null;
    }

    public String getPrefijoReferencia() {
        return prefijoReferencia;
    }

    public int getConsecutivoInicial() {
        return consecutivoInicial;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public static MedioPago desde(String texto) {
        for (MedioPago medio : values()) {
            if (medio.name().equals(texto)) {
                return medio;
            }
        }
        return null;
    }
}
