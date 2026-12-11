# Refactorización SOLID del sistema de parqueadero

## Parte 1. Análisis del código base

| Principio | Clase y método | Problema identificado | Cambio futuro que se vuelve difícil |
|---|---|---|---|
| **SRP (Responsabilidad única)** | `ParqueaderoService`: `registrarEntrada`, `registrarSalida`, `cerrarCaja`, `generarReporteMensual`, `enviarCorreoPromocional` | La clase coordina el flujo y además decide cupos y tarifas, calcula cobros, procesa pagos, imprime tiquetes, notifica clientes y genera reportes. | Cambiar una tarifa, el formato del tiquete, la notificación o el reporte obliga a modificar una clase grande y aumenta el riesgo de afectar otras tareas. |
| **OCP (Abierto/cerrado)** | `ParqueaderoService`: `registrarEntrada`, `registrarSalida`, `cerrarCaja`, `generarReporteMensual` | Los tipos de vehículo, tarifas, cupos y medios de pago se resuelven con `switch`, `if/else` y comparaciones de texto. | Agregar camionetas o Daviplata exige editar las decisiones existentes y también los acumuladores y reportes. |
| **LSP (Sustitución de Liskov)** | `Bicicleta.getPlaca`; `ClienteMensualidad.pagar` | `Bicicleta` hereda de `Vehiculo` una operación de placa que no puede cumplir; `ClienteMensualidad` hereda `pagar` y lanza `UnsupportedOperationException`. | Usar esos subtipos donde se espera su tipo base puede fallar en ejecución, y agregar comportamientos a la jerarquía se vuelve frágil. |
| **ISP (Segregación de interfaces)** | `OperacionesParqueadero`; implementaciones `Taquillero` y `Administrador` | La interfaz obliga a ambos roles a declarar operaciones que no les corresponden. Algunas lanzan `UnsupportedOperationException` y otras quedan vacías. | Cambiar una capacidad de administración puede obligar a modificar roles que no la usan y deja métodos inválidos o sin comportamiento. |
| **DIP (Inversión de dependencias)** | `ParqueaderoService` (atributos e inicialización); `Main.main` | El servicio crea directamente `RepositorioMemoria` y `NotificadorCorreo`, y el punto de entrada depende de implementaciones concretas. | Sustituir almacenamiento o notificación, o aislar esas dependencias, requiere modificar la lógica de negocio. |

## Plan de trabajo

Se realizará un cambio pequeño por etapa, compilando y verificando la salida después de cada una. En la Parte 2, cada etapa debe conservar exactamente la salida de `salida-esperada.txt`. Se guardará cada etapa en un commit con formato Conventional Commits.

1. [x] **SRP:** separar cálculo de tarifas, pagos y presentación de tiquetes/reportes del servicio coordinador.
2. [x] **OCP:** introducir contratos y estrategias para identificación, tarifa, cupo y medios de pago, evitando condicionales por tipo.
3. [x] **LSP:** corregir las abstracciones de vehículos y clientes para que ningún subtipo lance `UnsupportedOperationException` al cumplir su contrato.
4. [x] **ISP:** dividir las operaciones por capacidades y asignar a cada rol solo las interfaces que necesita.
5. [x] **DIP:** inyectar dependencias mediante abstracciones y construir las implementaciones concretas en `Main`.
6. [x] **Extensión de camioneta:** agregar el tipo con cupo 1 y tarifa de $5.000 por hora o fracción; actualizar el escenario y el reporte.
7. [x] **Extensión de Daviplata:** agregar el pago sin recargo, con referencia `DAVIPLATA-2001` y línea independiente en el cierre de caja.

## Cambios realizados

- **SRP — `refactor: separar responsabilidades del parqueadero`:** se extrajeron `CalculadoraTarifa`, `GestorCaja`, `ImpresorTiquetes` y `GeneradorReporteMensual`. `ParqueaderoService` coordina el flujo y delega esas tareas para que modificar tarifas, caja, presentación o reportes no concentre cambios en una sola clase.
- **OCP — `refactor: extender reglas de vehículos y pagos`:** cada vehículo expone su identificador, cupo y tarifa, y `GestorCaja` registra pagos mediante acciones configuradas en un mapa. El reporte acumula vehículos por tipo. Así nuevas reglas pueden incorporarse sin ampliar los `switch` anteriores.
- **LSP — `refactor: respetar contratos de vehículos y clientes`:** se quitó `getPlaca()` de `Vehiculo`, ya que no todos los vehículos tienen placa; bicicleta usa el identificador de ficha. `ClienteMensualidad` ya no lanza una excepción en `pagar()` y comunica su modalidad con `isMensualidad()`. Los subtipos pueden usarse sin prometer operaciones que no pueden cumplir.
- **ISP — `refactor: separar interfaces por capacidad`:** se reemplazó `OperacionesParqueadero` por interfaces pequeñas para registrar vehículos, cerrar caja, generar reportes y enviar promociones. `Taquillero` implementa solo registro, mientras que `Administrador` implementa las capacidades administrativas. Se eliminaron métodos vacíos y excepciones que antes representaban operaciones ajenas a cada rol.
- **DIP — `refactor: inyectar dependencias del parqueadero`:** el servicio recibe por constructor interfaces para repositorio, notificación, tarifas, caja, tiquetes y reportes; los roles dependen de `ServicioParqueadero`. `Main` arma las implementaciones concretas. Esto permite reemplazar adaptadores sin editar la lógica de negocio y concentra la creación de dependencias en el punto de composición.
- **Camioneta — `feat: agregar camionetas al parqueadero`:** se agregó `Camioneta` con un cupo y tarifa de $5.000 por hora o fracción. El reporte cuenta camionetas y el escenario registra `JKL321` de Jorge Perez a las 13:00 y su salida a las 15:30.

- **Daviplata — `feat: agregar pagos por Daviplata`:** se añadió un procesador en el mapa de medios de pago, sin recargo y con consecutivo inicial 2000, de modo que el primer pago produce `DAVIPLATA-2001`. El procesador devuelve valor y referencia; `ParqueaderoService` ya no necesita una condición específica para tarjeta. El cierre incluye `Daviplata`, y el escenario paga con este medio la salida de `JKL321`.
