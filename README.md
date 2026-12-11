# Refactorización SOLID del sistema de parqueadero

El proyecto refactoriza el sistema de parqueadero conservando el comportamiento del escenario original y agrega camionetas y pagos por Daviplata.

## Parte 1. Análisis del código base

| Principio | Clase y método | Problema identificado | Cambio futuro que se vuelve difícil |
|---|---|---|---|
| **SRP — Responsabilidad única** | `ParqueaderoService`: `registrarEntrada`, `registrarSalida`, `cerrarCaja`, `generarReporteMensual`, `enviarCorreoPromocional` | La clase gestiona cupos, calcula tarifas, procesa pagos, imprime tiquetes, notifica clientes y genera reportes, además de coordinar el flujo. | Cambiar tarifas, impresión, notificaciones o reportes requiere modificar la misma clase y aumenta el riesgo de afectar otras funciones. |
| **OCP — Abierto/cerrado** | `ParqueaderoService`: entrada, salida, caja y reporte | Las reglas de vehículos y medios de pago se deciden con condicionales y `switch` sobre tipos y textos concretos. | Agregar un vehículo o un medio de pago obliga a editar las decisiones y acumuladores existentes. |
| **LSP — Sustitución de Liskov** | `Bicicleta.getPlaca`; `ClienteMensualidad.pagar` | La bicicleta heredaba una operación de placa que no podía cumplir y el cliente mensual lanzaba `UnsupportedOperationException` al pagar. | Usar esos subtipos donde se espera el tipo base podía causar fallos durante la ejecución. |
| **ISP — Segregación de interfaces** | `OperacionesParqueadero`; `Taquillero` y `Administrador` | La interfaz exigía a ambos roles implementar funciones ajenas; algunos métodos lanzaban excepciones y otros estaban vacíos. | Cambiar una capacidad administrativa podía forzar modificaciones en roles que no la usan. |
| **DIP — Inversión de dependencias** | `ParqueaderoService` y `Main.main` | El servicio creaba directamente el repositorio y el notificador, y dependía de sus implementaciones concretas. | Cambiar almacenamiento o notificación requería modificar la lógica del servicio. |

## Cambios realizados

| Etapa y commit | Qué cambió | Por qué y resultado |
|---|---|---|
| **SRP** — `86d6579` `refactor: separar responsabilidades del parqueadero` | Se extrajeron `CalculadoraTarifa`, `GestorCaja`, `ImpresorTiquetes` y `GeneradorReporteMensual`. | Cada componente se ocupa de una tarea; `ParqueaderoService` coordina el proceso. Esto reduce el alcance de los cambios futuros. |
| **OCP** — `0bf4cac` `refactor: extender reglas de vehículos y pagos` | Los vehículos proporcionan identificador, cupos y tarifa; el gestor de caja usa procesadores configurados por medio de pago; el reporte cuenta tipos dinámicamente. | Se pueden incorporar reglas sin ampliar las decisiones centralizadas para cada tipo. |
| **LSP** — `7cb00ea` `refactor: respetar contratos de vehículos y clientes` | Se quitó `getPlaca()` de la clase común `Vehiculo`; bicicletas usan su identificador de ficha. `ClienteMensualidad` informa su modalidad con `isMensualidad()` y no lanza excepciones al pagar. | Los subtipos ya no prometen operaciones que no pueden cumplir. |
| **ISP** — `e0e1ac5` `refactor: separar interfaces por capacidad` | Se reemplazó `OperacionesParqueadero` por interfaces específicas de registro, caja, reportes y promociones. | `Taquillero` y `Administrador` solo exponen las capacidades que les corresponden; se eliminaron métodos vacíos y excepciones de rol. |
| **DIP** — `b6ca459` `refactor: inyectar dependencias del parqueadero` | `ParqueaderoService` recibe interfaces para repositorio, notificación, tarifas, caja, tiquetes y reportes. Los roles reciben `ServicioParqueadero`; `Main` construye las implementaciones. | Las dependencias se pueden reemplazar sin cambiar la lógica de negocio. |
| **Camioneta** — `e60cad3` `feat: agregar camionetas al parqueadero` | Se agregó `Camioneta`, con un cupo y tarifa de $5.000 por hora o fracción; se incorporó `JKL321` y la línea `Camionetas` al reporte. | La salida de 13:00 a 15:30 cobra tres horas: **$15.000**. |
| **Daviplata** — `ab982e8` `feat: agregar pagos por Daviplata` | Se añadió el pago sin recargo, con consecutivo inicial 2000, y la línea de Daviplata en caja. El procesador devuelve valor y referencia, incluido el recargo de tarjeta; el servicio no decide según el medio de pago. | El primer pago genera `DAVIPLATA-2001`. El escenario de la camioneta queda pagado por Daviplata. |

## Verificación

- El código compila con Java 17.
- La salida base se conservó durante las etapas de refactorización.
- La salida final incorpora camioneta y Daviplata; el tiquete de `JKL321` muestra **$15.000** y `DAVIPLATA-2001`.
- El cierre de caja y el reporte muestran ingresos por **$30.654**; el reporte incluye `Camionetas: 1`.
- No quedan usos de `instanceof` ni `UnsupportedOperationException` en `src`.
- Las dependencias concretas del servicio se construyen en `Main`.
