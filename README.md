# Home Banking – QA Automation

Pruebas E2E de <https://homebanking-demo-tests.netlify.app/> con **Java 21+ · Gradle · Playwright · Cucumber (Gherkin: palabras clave en inglés, pasos en español) · Page Object Model · Allure**.

## Ejecutar

```powershell
./gradlew test                                  # toda la suite, 4 ventanas visibles en paralelo
./gradlew test -Ptags="@smoke"                  # por tags (@login, @transfers, @fixed-deposit, ...)
./gradlew test -PslowMo=1500                    # más lento (milisegundos de pausa por acción)
./gradlew test -Pthreads=1                      # una sola ventana a la vez
./gradlew test -Pheadless=true                  # oculto y sin pausas: lo más rápido, y necesario en CI
./gradlew test -Pbrowser=firefox                # otro navegador (sin cuadrícula: las ventanas se superponen)
./gradlew allureReport                          # genera build/reports/allure-report/allureReport/index.html
./gradlew allureServe                           # genera y abre el reporte
./gradlew installBrowsers                       # descarga los navegadores (opcional, útil en CI)
```

Configuración por defecto en `src/test/resources/config.properties` (cualquier clave se puede sobrescribir con `-D`).

## Integración continua

Cada vez que se suben cambios a `main`, GitHub Actions ejecuta todas las pruebas (`.github/workflows/tests.yml`). También se puede lanzar a mano desde la pestaña **Actions → Pruebas E2E → Run workflow**.

El reporte de Allure queda al final de cada ejecución, en **Artifacts → allure-report**: se descarga, se descomprime y se abre `index.html`. Se conserva 14 días.

## Estructura

```
src/test/java/com/homebanking
├── runner/RunCucumberTest.java   # Suite JUnit Platform → motor Cucumber
├── support/
│   ├── Config.java               # config.properties + overrides por -D
│   ├── BrowserManager.java       # Playwright + Browser por hilo (ThreadLocal)
│   ├── TestContext.java          # BrowserContext + Page por escenario (inyectado con PicoContainer)
│   └── Hooks.java                # @After: screenshot si falla → Allure; cierra el contexto
├── pages/                        # Page Objects (localizadores + acciones)
└── steps/                        # Step definitions (aserciones con Playwright assertThat)
src/test/resources
├── features/*.feature            # Gherkin (palabras clave en inglés, pasos en español)
├── junit-platform.properties     # paralelismo + plugin Allure
└── config.properties
```

**Paralelismo:** cada escenario usa su propio `BrowserContext`, y el sitio guarda su estado en memoria por carga de página, así que los escenarios son independientes entre sí.

## Localizadores identificados

Criterio: **`getByLabel`** para campos de formulario, **`getByRole`** para botones con texto y **`locator`** (CSS) para lo que no tiene etiqueta ni rol claro. Las etiquetas y botones se buscan dentro de su formulario o sección, porque algunos textos se repiten (p. ej. "Cuenta origen"). En la tabla, *label* = `getByLabel` y *botón* = `getByRole(BUTTON)`.

| Vista | Elemento | Localizador |
|---|---|---|
| Login | Usuario / Contraseña / Recordarme | `#login-form` → label "Usuario" · "Contraseña" · "Recordarme" |
| | Botón Ingresar / Error | botón "Ingresar" · `#login-error` |
| Layout | Nombre de usuario / Salir | `#user-name` · `.navbar` → botón "Salir" |
| | Menú lateral | `.menu-item[data-view=dashboard\|transfer\|fixed-deposit\|loans\|services\|cards\|client-data]` |
| | Sección activa | `#<data-view>-section.active` |
| | Modal confirmación | `#modal.show` · `#modal-title` · `#modal-body` · botón "Confirmar" · "Cancelar" |
| | Toast | `#toast-container .toast-message` |
| Inicio | Saldo / ocultar saldo | `[data-balance=checking\|savings\|credit] .balance-amount` · `.toggle-balance[data-account=…]` |
| | Movimientos / Restablecer saldos | `#recent-transactions .transaction-item` · `#dashboard-section` → botón "Restablecer Saldos" |
| Transferencias | Tipo / Origen | `#transfer-form` → label "Tipo de transferencia" · "Cuenta origen" |
| | Destino propio / terceros | label "Cuenta destino" · "CBU/Alias destino" |
| | Monto / Descripción / Enviar / Error | label "Monto" · "Descripción" · botón "Transferir" · `#transfer-error` |
| Plazos fijos | Origen / Monto / Plazo | `#fixed-deposit-form` → label "Cuenta origen" · "Monto a invertir" · "Plazo" |
| | Simulación | `#estimated-interest` · `#total-maturity` · `#maturity-date` |
| | Enviar / Error / Activos | botón "Crear Plazo Fijo" · `#deposit-error` · `#active-deposits-list .deposit-item` (botón "Cancelar") |
| Préstamos | Destino / Monto / Cuotas | `#loan-form` → label "Cuenta destino" · "Monto a solicitar" · "Cuotas" |
| | Enviar / Error / Activos | botón "Solicitar Préstamo" · `#loan-error` · `#active-loans-list .deposit-item` (botones "Desistir" · "Pagar Total") |
| | Cuenta en modal | `#retract-source-account` · `#payoff-source-account` |
| Servicios | Servicio / Monto / Cuenta | `#service-payment-form` → label "Selecciona el Servicio" · "Monto a Pagar" · "Cuenta a Debitar" |
| | Detalle | `#service-details` · `#service-name-display` · `#service-company-display` · `#suggested-amount-text` |
| | Enviar / Error / Éxito / PDF | botón "Pagar Servicio" · `#service-error` · `.payment-success-msg` · botón "Descargar Comprobante PDF" |
| Tarjetas virtuales | Cuenta / Generar | `#cards-section` → label "Sincronizar con cuenta" · botón "Generar Nueva Tarjeta" |
| | Tarjetas / Vacío | `#virtual-cards-list .premium-virtual-card` · `#virtual-cards-list .empty-state` |
| | Número / Estado / Copiar / Eliminar | `.card-number-display` · `.card-status-badge` · botón "Copiar" · "Eliminar" |
| Mis datos | Datos personales | `#client-name` · `#client-dni` · `#client-email` · `#client-phone` · `#client-address` |
| | Cuentas / Tarjetas | `#client-accounts-list .account-info` · `#client-cards-list .card-info` |

## Datos de prueba del sitio

- `demo / demo123` → usuario válido · `wrong / wrong` → error (se bloquea al 3er intento) · `locked / locked` → cuenta bloqueada.
- CBU `0000000000000000000000` → cuenta destino inexistente; CBU de menos de 10 caracteres → inválido.
- Límites: transferencia máx. $50.000 (diario $100.000); plazo fijo mín. $1.000 (máx. 5 activos); préstamo $1.000–$500.000.
- El usuario demo ya trae 2 plazos fijos y 1 préstamo activos; por eso los escenarios identifican sus registros por un monto único.
