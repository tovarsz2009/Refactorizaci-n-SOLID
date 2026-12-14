package parqueadero.modelo;

public class Cliente {

    private final String nombre;
    private final String correo;
    private final boolean estudiante;
    private double totalPagado;

    public Cliente(String nombre, String correo, boolean estudiante) {
        this.nombre = nombre;
        this.correo = correo;
        this.estudiante = estudiante;
    }

    public double valorACobrar(double valorBase) {
        if (estudiante) {
            return valorBase - (valorBase * 0.10);
        }
        return valorBase;
    }

    public boolean esMensualidad() {
        return false;
    }

    public void registrarPago(double valor) {
        totalPagado = totalPagado + valor;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public boolean isEstudiante() {
        return estudiante;
    }

    public double getTotalPagado() {
        return totalPagado;
    }
}
