package parqueadero.servicio;
import java.util.List;
import parqueadero.modelo.Registro;
public interface ReporteMensual { void generar(List<Registro> registros); }
