

## Tabla de análisis SOLID

| Principio | Clase y método | Problema identificado | Cambio futuro que se vuelve difícil |
|---|---|---|---|
| **SRP** | `ParqueaderoService.registrarSalida` | Un solo método calculaba el tiempo, la tarifa, el descuento, el recargo del medio de pago, los totales de caja, el tiquete y el correo. | Cambiar el formato del tiquete, la fórmula de cobro o el canal de notificación obligaba a editar y volver a probar todo el flujo de salida; el cálculo no se podía reutilizar sin imprimir ni enviar correo. |
| **SRP** | `ParqueaderoService.generarReporteMensual` | Mezclaba el conteo de vehículos, la suma de ingresos y el formato de consola. | Agregar un reporte semanal, exportar a CSV o cambiar los filtros obligaba a duplicar o reescribir el método completo. |
| **SRP** | `ParqueaderoService.cerrarCaja` y campos `totalEfectivo`, `totalTarjeta`, `totalNequi` | La contabilidad estaba dispersa en el servicio y cada medio de pago era una variable más. | Un arqueo por turno o un nuevo medio de pago obligaba a crear otra variable, otro `case`, otra línea de impresión y otro reinicio. |
| **SRP** | `ParqueaderoService` (formato `$%,.0f` repetido) | La misma expresión de formato de moneda estaba copiada en cinco lugares. | Cambiar el formato (símbolo, decimales, separador) exigía encontrar y corregir todas las copias, con riesgo de dejar alguna inconsistente. |
| **OCP** | `ParqueaderoService.registrarEntrada` | Un `switch` por tipo de vehículo fijaba los cupos (2, 3 y 5) con números mágicos. | Agregar un tipo nuevo (por ejemplo, camión) obligaba a modificar el servicio; olvidar el `case` compila pero falla en ejecución. |
| **OCP** | `ParqueaderoService.registrarSalida` (tarifas) | Un `switch` repetía las tarifas 4000, 2000 y 500 por tipo de vehículo. | Cambiar una tarifa o agregar un tipo/sede obligaba a editar el servicio; no se podían tener tarifas distintas por parqueadero. |
| **OCP** | `ParqueaderoService.registrarSalida` (medios de pago) | Los medios eran `String` y cada uno agregaba un `case` y una variable de total. | Un medio nuevo (transferencia, bono, Daviplata) obligaba a tocar el cálculo, la caja y el tiquete; un error de escritura solo se descubría al ejecutar. |
| **OCP** | `Caja.registrar` y `Caja.totalGeneral` | La referencia de Nequi estaba codificada como `"NEQUI-" + consecutivoNequi` y el total enumeraba solo tres medios. | Agregar Daviplata obligaba a modificar la caja con otro contador, otro `if` y otro sumando; era fácil olvidar el nuevo medio en el total. |
| **OCP** | `ImpresoraTiquetes.cierreCaja` y `reporteMensual` | Tenían líneas fijas para tres medios de pago y tres tipos de vehículo. | Agregar Daviplata o Camioneta obligaba a editar la impresora y duplicar el formato; cualquier tipo nuevo quedaba fuera del reporte hasta recordarlo. |
| **LSP** | `Bicicleta.getPlaca` | La bicicleta heredaba `getPlaca()` pero lo lanzaba como `UnsupportedOperationException`; el servicio la esquivaba con `instanceof Bicicleta`. | Cualquier código que tratara un `Vehiculo` de forma uniforme fallaba con bicicletas; cada nuevo consumidor necesitaba su propio `instanceof`. |
| **LSP** | `ClienteMensualidad.pagar` | Sobrescribía `pagar()` para lanzar una excepción; el servicio consultaba `instanceof ClienteMensualidad` antes de cobrar. | Cualquier cobro nuevo debía recordar el caso especial; un olvido producía una excepción en producción. |
| **ISP** | `OperacionesParqueadero` implementada por `Taquillero` | El taquillero estaba obligado a implementar cierre de caja y reportes que no puede realizar: unos métodos lanzaban excepción y otros quedaban vacíos. | Un método vacío ocultaba errores en silencio; agregar una operación administrativa obligaba a modificar también al taquillero. |
| **ISP** | `OperacionesParqueadero` implementada por `Administrador` | El administrador estaba obligado a implementar entrada y salida de vehículos que no le corresponden. | La interfaz crecía para todos los roles y cada rol arrastraba métodos que solo podían fallar. |
| **DIP** | `ParqueaderoService` (`new RepositorioMemoria()`, `new NotificadorCorreo()`) | El servicio creaba sus dependencias concretas dentro de sí mismo. | Cambiar a base de datos, a un correo real o a un doble de prueba exigía modificar el servicio; las pruebas unitarias quedaban acopladas a la infraestructura. |
| **Encapsulación** | `RepositorioMemoria.listar` | Devolvía la lista interna mutable del repositorio. | Cualquier consumidor podía alterar el historial sin pasar por el repositorio; migrar a otra persistencia obligaba a revisar todos los usos. |
| **Encapsulación** | `Registro` (campos `public`) | Cualquier clase podía cambiar el valor, el medio de pago o marcar un registro como inactivo. | Validar transiciones (entrada → salida), auditar cambios o impedir cobros dobles se volvía imposible. |

---

## Qué se hizo, principio por principio

### 1. SRP — Single Responsibility Principle

Antes `ParqueaderoService` era una clase de 211 líneas que persistía, calculaba,
cobraba, imprimía y notificaba. Se dividió en colaboradores con una sola razón
para cambiar:

| Antes (dentro del servicio) | Ahora | Responsabilidad |
|---|---|---|
| Cálculo de horas y tarifa | `CalculadoraTarifa` | Tiempo y valor de la estadía |
| Totales y referencias | `Caja` | Contabilidad de la caja |
| Conteo e ingresos del reporte | `ReporteMensual` | Datos del reporte |
| Tiquetes, cierre y reporte en consola | `ImpresoraTiquetes` | Presentación |
| Formato `$12.000` | `Moneda` | Formato de moneda |

`ParqueaderoService` quedó como orquestador: recibe la petición, valida, delega y
decide el siguiente paso.

### 2. OCP — Open/Closed Principle

Los dos `switch` de cupos y tarifas desaparecieron. Ahora `TipoVehiculo` es un
`enum` que conoce su etiqueta, su tarifa por hora y su cupo máximo:

```java
public enum TipoVehiculo {
    CARRO("CARRO", "Carros", 4000.0, 2),
    MOTO("MOTO", "Motos", 2000.0, 3),
    BICICLETA("BICICLETA", "Bicicletas", 500.0, 5),
    CAMIONETA("CAMIONETA", "Camionetas", 5000.0, 1);
}
```

El servicio ya no pregunta "¿qué tipo es?"; pregunta "¿cuál es tu tarifa y tu
cupo?". Agregar un tipo nuevo es agregar un valor al enum (y su subclase), sin
modificar el servicio. Los medios de pago siguen la misma idea con `MedioPago`,
que encapsula el recargo, el prefijo de la referencia y el consecutivo inicial:

```java
EFECTIVO("Efectivo", 0.0, null, 0),
TARJETA("Tarjeta", 0.03, null, 0),
NEQUI("Nequi", 0.0, "NEQUI-", 1000),
DAVIPLATA("Daviplata", 0.0, "DAVIPLATA-", 2000);
```

La caja y la impresora recorren `MedioPago.values()` y `TipoVehiculo.values()`,
así que no conocen ningún medio ni tipo en particular. Esta fue una corrección
necesaria al aplicar la extensión: en la primera refactorización la caja todavía
tenía `"NEQUI-"` codificado y el cierre imprimía tres líneas fijas. Sin ese
ajuste, agregar Daviplata habría exigido condicionales o métodos nuevos.

### Prueba de extensión: Camioneta y Daviplata

Para incorporar los dos cambios no se agregó ningún `if` por tipo de vehículo ni
por medio de pago:

- Se agregó `Camioneta` (subclase de `Vehiculo`), el valor `CAMIONETA` en
  `TipoVehiculo` y dos líneas en `Main`.
- Se agregó el valor `DAVIPLATA` en `MedioPago` con su prefijo y consecutivo
  inicial.
- `ParqueaderoService` no cambió: sigue usando `getTipo()`, `getCupoMaximo()`,
  `getTarifaPorHora()`, `aplicarRecargo()` y `Caja.registrar()`.
- `ReporteMensual` tampoco cambió: ya recorría todos los tipos del enum.
- `Caja` y `ImpresoraTiquetes` se generalizaron una sola vez para que cualquier
  medio o tipo nuevo aparezca automáticamente.

### 3. LSP — Liskov Substitution Principle

Todos los vehículos se usan a través del mismo contrato:

```java
public abstract class Vehiculo {
    private final String identificador;
    private final TipoVehiculo tipo;

    public String getIdentificador() { return identificador; }
    public TipoVehiculo getTipo() { return tipo; }
}
```

`Carro`, `Moto` y `Camioneta` reciben la placa; `Bicicleta` recibe el código de
ficha. Ya no existe un `getPlaca()` que falle para bicicletas ni un `instanceof`
en el servicio.

En los clientes ocurre lo mismo: `ClienteMensualidad` ya no lanza excepción al
cobrar. En su lugar sobrescribe `valorACobrar()` para devolver 0 y
`esMensualidad()` para responder verdadero. El servicio trata a todos los
clientes igual.

### 4. ISP — Interface Segregation Principle

La interfaz única `OperacionesParqueadero` se partió en dos:

```java
public interface OperacionesTaquilla {
    void registrarEntrada(...);
    void registrarSalida(...);
}

public interface OperacionesAdministracion {
    void cerrarCaja();
    void generarReporteMensual();
    void enviarCorreoPromocional(String mensaje);
}
```

`Taquillero` implementa solo la primera y `Administrador` solo la segunda. Ya no
hay métodos vacíos ni métodos que solo lanzan `UnsupportedOperationException`.

### 5. DIP — Dependency Inversion Principle

El servicio depende de interfaces, no de clases concretas:

```java
public ParqueaderoService(Repositorio repositorio, Notificador notificador) {
    this.repositorio = repositorio;
    this.notificador = notificador;
}
```

Las implementaciones (`RepositorioMemoria`, `NotificadorCorreo`) se eligen una
sola vez en `Main`, que actúa como compositor. Para probar el servicio se puede
inyectar un repositorio en memoria y un notificador que no envíe nada.

---

## Reglas de negocio del programa

| Concepto | Regla |
|---|---|
| Cupos | 2 carros, 3 motos, 5 bicicletas, 1 camioneta |
| Tarifa por hora | Carro $4.000, moto $2.000, bicicleta $500, camioneta $5.000 |
| Fracción de hora | Se cobra la hora completa |
| Estudiante | 10 % de descuento |
| Tarjeta | 3 % de recargo |
| Nequi | Referencia consecutiva `NEQUI-1001`, `NEQUI-1002`, ... |
| Daviplata | Sin recargo; referencia `DAVIPLATA-2001`, `DAVIPLATA-2002`, ... |
| Mensualidad | No paga por evento; el tiquete muestra "Mensualidad" |

