package parqueadero.modelo;

public class ClienteMensualidad extends Cliente {

    public ClienteMensualidad(String nombre, String correo) {
        super(nombre, correo, false);
    }

    @Override
    public double valorACobrar(double valorBase) {
        return 0;
    }

    @Override
    public boolean esMensualidad() {
        return true;
    }
}
