# Guía del código, explicada paso a paso

Léela con el proyecto abierto en el IDE. En IntelliJ, **Ctrl + clic** sobre cualquier clase o método te lleva a su definición: es la mejor forma de ver las conexiones.

1. [La idea general](#1-la-idea-general)
2. [Java que necesitas para leer el proyecto](#2-java-que-necesitas-para-leer-el-proyecto)
3. [Cómo se conectan las clases](#3-cómo-se-conectan-las-clases)
4. [Un escenario completo, de principio a fin](#4-un-escenario-completo-de-principio-a-fin)
5. [Las decisiones del código: runner y support](#5-las-decisiones-del-código-runner-y-support)
6. [Las decisiones del código: pages](#6-las-decisiones-del-código-pages)
7. [Las decisiones del código: steps](#7-las-decisiones-del-código-steps)
8. [Preguntas para comprobar que lo entendiste](#8-preguntas-para-comprobar-que-lo-entendiste)

---

## 1. La idea general

El proyecto hace lo que haría una persona probando el banco a mano: abre el navegador, inicia sesión, hace clic, escribe y mira si el resultado es correcto.

Ese trabajo está repartido como en un restaurante:

| Capa | En el restaurante | Qué hace |
|---|---|---|
| `features/` | El pedido del cliente | Dice **qué** se quiere probar, en español |
| `steps/` | El mesero | Recibe cada frase, pide la acción y **comprueba** el resultado |
| `pages/` | El cocinero | Sabe **cómo** se hace: qué botón, qué campo |
| `support/` | La cocina y el gas | Navegador, configuración, limpieza |
| `runner/` | Abrir el local | Pone todo en marcha |

El mesero no cocina y el cocinero no atiende mesas. Por eso, si cambia un botón en la página, solo tocas `pages/`.

---

## 2. Java que necesitas para leer el proyecto

### `private final`

```java
private final LoginPage login;
```

- `private`: solo esta clase puede usarlo.
- `final`: se le da un valor una vez y no se puede reemplazar por otro.

### Constructor

Es el método que se ejecuta al crear un objeto. Se llama igual que la clase.

```java
public TransferSteps(TransferPage transfer) {
    this.transfer = transfer;
}
```

Se lee: "para crear un `TransferSteps` hay que darme un `TransferPage`, y me lo guardo". `this.transfer` es el campo de la clase; `transfer` a secas es el parámetro recibido.

**Este es el mecanismo que conecta casi todas las clases del proyecto.**

### `extends` y `super`

```java
public class LoginPage extends BasePage {
```

`LoginPage` **hereda** de `BasePage`: tiene todo lo suyo más lo de `BasePage`. `super(ctx)` significa "ejecuta primero el constructor de mi clase padre".

### `static`

Algo `static` pertenece a la clase, no a un objeto. Por eso se usa sin `new`:

```java
Config.get("baseUrl")
```

### Las colecciones: `Map`, `List` y el array

En el proyecto casi no hay arrays. Se usan estas estructuras, cada una por una razón:

| Estructura | Dónde | Por qué |
|---|---|---|
| `Map<String, String>` | `DashboardPage`, `ClientDataSteps` | Es un **diccionario**: das una clave y devuelve un valor. Traduce "Cuenta Corriente" a `checking` o "Nombre" a `name` |
| `List<Playwright>` | `BrowserManager` | Una lista que **crece**: se agrega un elemento por cada hilo |
| `byte[]` | `Hooks` | El **único array**. Una imagen es una secuencia de bytes, y así entrega Playwright el screenshot |

Un array tiene tamaño fijo y se busca por posición (`datos[0]`). Aquí normalmente se necesita buscar por nombre o ir agregando, y para eso sirven mejor `Map` y `List`.

### Lambdas y `::`

Son formas cortas de **pasar una acción como si fuera un dato**:

```java
page.waitForDownload(downloadReceipt::click);
```

`downloadReceipt::click` no hace clic todavía. Le entrega a Playwright la acción para que él la ejecute cuando esté listo. Es lo mismo que escribir `() -> downloadReceipt.click()`.

### Anotaciones (`@Given`, `@After`, `@Suite`)

Son etiquetas que otra herramienta lee. Nadie llama a `openLogin()` desde el código Java: Cucumber ve `@Given("...")` y lo ejecuta cuando encuentra esa frase.

---

## 3. Cómo se conectan las clases

Hay **cuatro tipos de conexión**. Si entiendes estos cuatro, entiendes el proyecto.

### Conexión 1: por texto (feature → steps)

```
transfers.feature:  And el usuario navega a "Transferencias"
CommonSteps.java:   @When("el usuario navega a {string}")
```

Cucumber compara el texto de la frase con el de la anotación. Lo que está entre comillas entra en `{string}` y llega como parámetro del método. `{int}` hace lo mismo con números enteros.

La palabra inicial (`Given`, `When`, `Then`, `And`) **no se usa para buscar**, solo ayuda a leer. Por eso `And el usuario accede al home banking como...` funciona aunque el método tenga `@Then`.

Las palabras clave (`Feature`, `Scenario`, `Given`, `When`, `Then`) van en inglés y el texto de cada paso, en español. Lo que va entre comillas ("Transferencias", "Cuenta Corriente") son los textos reales de la página, y la prueba los busca tal cual.

¿Dónde busca los métodos? En el paquete que indica `junit-platform.properties`:

```properties
cucumber.glue=com.homebanking
```

### Conexión 2: por constructor (steps → pages → TestContext)

En el código no existe `new LoginPage(...)`. Lo hace **PicoContainer**, una librería que mira qué pide cada constructor:

```
Necesito LoginSteps
  └─ su constructor pide LoginPage y DashboardPage
       └─ los constructores de ambas piden TestContext
            └─ su constructor no pide nada: se crea primero
```

Y construye de abajo hacia arriba: `TestContext` → `LoginPage` y `DashboardPage` → `LoginSteps`.

**La clave:** en cada escenario hay **un solo objeto de cada clase**, y se comparte. `CommonSteps` inicia sesión y `TransferSteps` transfiere en **la misma pestaña**, porque sus páginas recibieron el mismo `TestContext`. En el siguiente escenario se crean objetos nuevos.

### Conexión 3: por herencia (pages → BasePage)

Todas las páginas extienden `BasePage`. Por eso `dashboard.confirmModal()` funciona aunque `confirmModal()` no aparezca en `DashboardPage.java`: está en `BasePage`.

### Conexión 4: por llamada estática (TestContext → BrowserManager → Config)

`BrowserManager.browser()` y `Config.get(...)` se llaman directamente por el nombre de la clase. No pasan por PicoContainer porque no pertenecen a un escenario: se comparten durante toda la ejecución.

### El mapa completo

```
 RunCucumberTest ──► Cucumber ──► lee los .feature
                                      │ (1) por texto
                                      ▼
        LoginSteps  CommonSteps  TransferSteps  ...
                                      │ (2) por constructor
                                      ▼
        LoginPage  DashboardPage  TransferPage  ... ──(3) heredan──► BasePage
                                      │ (2) por constructor
                                      ▼
        Hooks ──(2)──►          TestContext
                                      │ (4) estática
                                      ▼
                                BrowserManager
                                      │ (4) estática
                                      ▼
                                   Config ──► config.properties
```

---

## 4. Un escenario completo, de principio a fin

```gherkin
Background:
  Given el usuario inició sesión
  And el usuario navega a "Transferencias"

Scenario: Transferencia exitosa a terceros
  When el usuario completa una transferencia "A terceros" desde "Caja de Ahorro" hacia "0170009999888877776666" por "2500"
  And el usuario confirma la operación
  Then se muestra el mensaje "Transferencia realizada exitosamente"
```

**Preparación**

1. Ejecutas `./gradlew test`. Gradle compila y arranca JUnit.
2. JUnit encuentra `RunCucumberTest`, que le dice: usa el motor de Cucumber con la carpeta `features`.
3. Cucumber reparte los escenarios entre 4 hilos.
4. Para este escenario se crea un `TestContext`. Su constructor pide el navegador a `BrowserManager`, que lo abre si ese hilo aún no tiene uno. Después abre una pestaña.
5. Con esa pestaña se crean las páginas, y con las páginas, los steps.

**Ejecución**

| Frase | Step | Página | En el navegador |
|---|---|---|---|
| `el usuario inició sesión` | `CommonSteps.userIsLoggedIn()` | `LoginPage.open()` y `login()` | Abre la web, escribe y hace clic en Ingresar |
| `el usuario navega a "Transferencias"` | `CommonSteps.navigateTo()` | `BasePage.goTo()` | Clic en el menú |
| `el usuario completa una transferencia...` | `TransferSteps.fillTransfer()` | `TransferPage`: varios métodos | Rellena el formulario y lo envía |
| `el usuario confirma la operación` | `CommonSteps.confirm()` | `BasePage.confirmModal()` | Clic en Confirmar |
| `se muestra el mensaje "..."` | `CommonSteps.toastIsShown()` | `BasePage.toast()` | Lee la notificación y la compara |

**Cierre**

6. Se ejecuta `Hooks.tearDown()`. Si falló, saca un screenshot. Siempre cierra la sesión.
7. El navegador queda abierto para el siguiente escenario de ese hilo.
8. Allure va guardando los resultados en `build/allure-results`. Con `./gradlew allureReport` se convierten en el reporte.

**¿Cuándo falla una prueba?** Cuando un `assertThat` no se cumple o Playwright no logra una acción en 15 segundos. Se lanza un error, Cucumber salta los pasos que quedan, marca el escenario como fallido y ejecuta igualmente `Hooks`.

---

## 5. Las decisiones del código: runner y support

Desde aquí, cada clase se explica por **las decisiones que toma**: qué problema había, qué se creó para resolverlo y qué pasaría sin eso.

### Antes de empezar: ¿por qué a veces hay `new` y a veces no?

"Instanciar" es crear un objeto. En el proyecto ocurre de cuatro maneras:

| Quién crea el objeto | Ejemplo | Por qué así |
|---|---|---|
| **Nosotros, con `new`** | `new Properties()` | Es un objeto simple que usamos ahí mismo |
| **Playwright, con un método** | `context.newPage()` | Una pestaña pertenece a una sesión: hay que pedírsela a ella |
| **PicoContainer** | `LoginPage`, `TestContext` | Se comparten entre clases; si cada una hiciera `new`, habría varias pestañas |
| **Nadie** | `Config`, `BrowserManager` | Todo es `static`, se usan sin crear un objeto |

Casi todos los `new` del proyecto son **objetos de opciones**:

```java
BrowserType.LaunchOptions options = new BrowserType.LaunchOptions().setHeadless(Config.headless());
```

- `new BrowserType.LaunchOptions()` crea una hoja de opciones en blanco.
- `.setHeadless(...)` rellena una casilla y devuelve la misma hoja, por eso se pueden encadenar varios `.set...`.
- `type.launch(options)` recibe la hoja completa.

Playwright lo hace así porque `launch` tiene muchas opciones y Java no permite escribir `launch(headless = true)`. Solo rellenas las que te interesan.

---

### `RunCucumberTest`: ¿por qué hay una clase vacía?

**Problema:** Gradle sabe ejecutar pruebas de JUnit, pero no sabe qué es un `.feature`.

```java
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
public class RunCucumberTest {
}
```

Es un puente: JUnit la encuentra y sus anotaciones le dicen "usa el motor de Cucumber" y "las pruebas están en la carpeta `features`". No necesita código porque todo el trabajo lo hace Cucumber.

---

### `Config`: ¿por qué no escribir la URL directamente?

**Problema:** la URL, el navegador y el tiempo de espera se usan en varios sitios. Escritos en el código, cambiar uno obligaría a buscarlo en todas partes.

#### ¿Por qué se crea un `Properties` y se guarda como `static final`?

```java
private static final Properties PROPS = load();
```

- `Properties` es un diccionario que ya sabe leer archivos `clave=valor`. Con un `Map` normal habría que programar esa lectura.
- `static` hace que haya **uno para todo el programa**, así el archivo se lee una vez y no en cada consulta.
- `final` evita que alguien lo reemplace por otro.

#### ¿Cómo se lee el archivo?

```java
try (InputStream in = Config.class.getResourceAsStream("/config.properties")) {
    Properties props = new Properties();
    props.load(in);
    return props;
} catch (IOException e) {
    throw new UncheckedIOException(e);
}
```

- `getResourceAsStream` busca el archivo en `src/test/resources`. No usa una ruta como `C:\...`, por eso funciona en cualquier computador.
- `InputStream` es el canal por el que llega el contenido. Al declararlo dentro de `try ( )`, se cierra solo.
- `catch` convierte el error en uno que no obliga a escribir `try/catch` en cada clase que use `Config`. Si el archivo no se puede leer, no tiene sentido seguir.

#### ¿Cómo se puede cambiar un valor sin editar el archivo?

```java
return System.getProperty(key, PROPS.getProperty(key));
```

`System.getProperty(clave, alternativa)` pregunta primero si alguien dio ese valor al ejecutar. Si no, usa el del archivo. Así funciona `./gradlew test -Pbrowser=firefox`.

Desde Gradle sirve para `-Pbrowser`, `-Pheadless`, `-PslowMo` y `-PbaseUrl`, que son las que `build.gradle` entrega a las pruebas.

#### ¿Por qué existen `headless()`, `slowMo()` y `timeoutMs()` si ya está `get()`?

En el archivo todo es texto. Playwright pide un `boolean` y números, así que estos métodos convierten `"false"` y `"15000"` en un solo lugar.

---

### `BrowserManager`: ¿cómo se abre el navegador?

**Problema:** hay 4 hilos ejecutando pruebas a la vez, y los objetos de Playwright **no se pueden compartir entre hilos**. Además, abrir un navegador es lento y conviene reutilizarlo.

#### ¿Cómo se define qué navegador se abre?

En cuatro pasos:

```
config.properties        browser=chromium
      ↓
Config.get("browser")    devuelve "chromium"
      ↓
switch                   elige playwright.chromium()
      ↓
type.launch(...)         lo abre
```

```java
Playwright playwright = Playwright.create();
```

Arranca Playwright. Es el motor que controla los navegadores; todavía no se abre ninguno.

```java
BrowserType type = switch (Config.get("browser")) {
    case "firefox" -> playwright.firefox();
    case "webkit" -> playwright.webkit();
    default -> playwright.chromium();
};
```

`BrowserType` es **el tipo de navegador, no el navegador abierto**: como elegir el modelo de auto antes de encenderlo. El `default` hace que cualquier otro valor, incluso uno mal escrito, use Chromium.

```java
BrowserType.LaunchOptions options = new BrowserType.LaunchOptions().setHeadless(Config.headless());
if (!Config.headless()) {
    options.setSlowMo(Config.slowMo());
    if (type.name().equals("chromium")) options.setArgs(windowArgs());
}
return type.launch(options);
```

`launch` sí lo abre y devuelve un `Browser`. `headless` decide si se ve la ventana: `true` la oculta (más rápido, y sirve en servidores sin pantalla); `false` la muestra.

#### ¿Cómo se logra ver las 4 pruebas a la vez?

**Problema:** sin ayuda, cada acción dura milisegundos y las 4 ventanas se abren una encima de otra.

- **`setSlowMo`** hace una pausa después de cada acción. El valor está en `config.properties` (`slowMo=700`, en milisegundos): súbelo para ver más lento.
- **`windowArgs()`** le pasa a Chromium dos opciones: el tamaño (`windowScale=0.57`, para que quepan 4) y la posición. `WINDOWS` cuenta las ventanas abiertas: la 0 va arriba a la izquierda, la 1 arriba a la derecha, y la 2 y la 3 abajo.
- **¿Por qué `AtomicInteger` y no un `int`?** Porque los 4 hilos cuentan al mismo tiempo. Con un `int`, dos podrían leer el mismo número y sus ventanas quedarían superpuestas.

La página sigue creyendo que mide 1440x900: solo se dibuja más pequeña. Por eso las pruebas no cambian. Firefox y WebKit no entienden esas dos opciones, así que con ellos las ventanas se superponen.

Con `headless=true` no se aplica nada de esto: no hay ventana que mirar y la suite corre a toda velocidad.

#### ¿Dónde se define la resolución?

**Aquí no.** El navegador no tiene resolución en este proyecto: la tiene cada sesión. Está en `TestContext`, con `setViewportSize(1440, 900)`.

#### ¿Por qué un `ThreadLocal` y no una variable normal?

```java
private static final ThreadLocal<Browser> BROWSER = ThreadLocal.withInitial(BrowserManager::launch);
```

| Parte | Significado |
|---|---|
| `ThreadLocal<Browser>` | Una variable con un casillero por hilo; en cada uno cabe un `Browser` |
| `withInitial(...)` | Qué hacer la primera vez que un hilo abra su casillero |
| `BrowserManager::launch` | La acción: abrir un navegador |

```
Hilo 1 → casillero 1 → navegador 1
Hilo 2 → casillero 2 → navegador 2
Hilo 3 → casillero 3 → navegador 3
Hilo 4 → casillero 4 → navegador 4
```

**Sin esto:** con una variable `static` normal, los 4 hilos usarían el mismo navegador y fallarían de forma aleatoria.

El navegador **no se abre en esta línea**. Se abre cuando alguien llama a `browser()` por primera vez en ese hilo:

```java
public static Browser browser() {
    return BROWSER.get();
}
```

#### ¿Por qué se usa una `List`?

```java
private static final List<Playwright> INSTANCES = new CopyOnWriteArrayList<>();
```

**Problema:** al terminar hay que cerrar todo lo que se abrió. Pero cada hilo solo ve su propio casillero, así que nadie tiene la vista completa.

La lista es ese registro. Cada vez que se abre un Playwright, se anota:

```java
INSTANCES.add(playwright);
```

- **¿Por qué `List` y no un array?** Un array exige saber el tamaño desde el principio. La cantidad depende de los hilos, que puedes cambiar con `-Pthreads`. La lista crece sola.
- **¿Por qué `CopyOnWriteArrayList` y no `ArrayList`?** Porque los hilos pueden anotar al mismo tiempo. `ArrayList` podría perder un dato en ese choque; esta versión está hecha para soportarlo.
- **¿Por qué guarda `Playwright` y no `Browser`?** Porque al cerrar Playwright se cierran también sus navegadores.

#### ¿Quién cierra los navegadores?

```java
static {
    Runtime.getRuntime().addShutdownHook(new Thread(() -> INSTANCES.forEach(Playwright::close)));
}
```

Se entiende mejor de dentro hacia fuera:

1. `INSTANCES.forEach(Playwright::close)`: cierra cada elemento de la lista.
2. `new Thread(() -> ...)`: mete esa acción en un hilo, porque Java la pide en ese formato.
3. `addShutdownHook(...)`: la deja programada para **cuando el programa vaya a terminar**.
4. `static { }`: hace que se programe una sola vez.

**Sin esto:** podrían quedar procesos de navegador abiertos en segundo plano.

#### ¿Por qué el constructor es privado?

```java
private BrowserManager() {
}
```

Para que nadie haga `new BrowserManager()`. Todo es `static`, así que un objeto no serviría de nada. `Config` hace lo mismo.

---

### `TestContext`: ¿dónde vive cada escenario?

**Problema:** el navegador se reutiliza, pero un escenario no debe heredar la sesión del anterior. Si uno inicia sesión, el siguiente debe empezar desconectado.

#### ¿Por qué un `BrowserContext` y además una `Page`?

```java
private final BrowserContext context;
private final Page page;
```

Son niveles distintos:

```
Browser            el programa abierto            (uno por hilo)
 └─ BrowserContext   una sesión de incógnito      (uno por escenario)
     └─ Page           una pestaña                (uno por escenario)
```

El contexto aísla las cookies y los datos guardados. La página es donde se hace clic. Se guardan ambos porque la página se usa durante la prueba y el contexto se necesita al final para cerrarlo.

#### ¿Cómo se define la resolución y lo demás?

```java
context = BrowserManager.browser().newContext(new Browser.NewContextOptions()
        .setViewportSize(1440, 900)
        .setAcceptDownloads(true));
```

- `BrowserManager.browser()` pide el navegador de este hilo.
- `.newContext(...)` abre en él una sesión limpia.
- `setViewportSize(1440, 900)` es el área visible: **1440 de ancho por 900 de alto**. Se fija para que la página se vea igual en cualquier computador; con un ancho pequeño podría mostrar el diseño de celular.
- `setAcceptDownloads(true)` deja descargar el comprobante PDF.

Para probar en otra resolución, cambia esos dos números.

#### ¿Por qué se definen dos tiempos de espera?

```java
context.setDefaultTimeout(Config.timeoutMs());
```

```java
PlaywrightAssertions.setDefaultAssertionTimeout(Config.timeoutMs());
```

Playwright los maneja por separado: el primero es para **acciones** (clic, escribir) y el segundo para **comprobaciones** (`assertThat`). Ambos usan los 15 segundos de la configuración.

#### ¿Por qué todo está en el constructor?

Porque así, cuando PicoContainer crea el `TestContext`, la pestaña ya queda lista. Nadie tiene que acordarse de llamar a un método "iniciar".

#### ¿Por qué `page()` y no hacer pública la variable?

`page()` permite **usar** la pestaña, pero no reemplazarla. `close()` cierra el contexto, y con él su pestaña; el navegador sigue abierto.

---

### `Hooks`: ¿qué pasa al terminar un escenario?

**Problema:** hay que cerrar la sesión siempre, y sacar una foto solo si algo falló. Escribirlo en cada step sería repetirlo decenas de veces.

```java
@After
public void tearDown(Scenario scenario) {
```

`@After` le dice a Cucumber que lo ejecute tras cada escenario. `Scenario` es el informe de lo que pasó, y lo entrega Cucumber.

#### ¿Por qué recibe `TestContext`?

Para fotografiar **la pestaña donde ocurrió el fallo**. PicoContainer le da el mismo objeto que usaron las páginas. Si creara uno nuevo, la foto saldría en blanco.

#### ¿Por qué el screenshot es un array `byte[]`?

```java
byte[] png = ctx.page().screenshot(new Page.ScreenshotOptions().setFullPage(true));
scenario.attach(png, "image/png", "Screenshot - " + scenario.getName());
```

Una imagen es una secuencia de números, y así la entrega Playwright. Se guarda en memoria y va directa al reporte, sin crear un archivo intermedio. `attach` necesita tres datos: el contenido, el tipo (`image/png`) y un nombre. `setFullPage(true)` captura toda la página, no solo lo visible.

#### ¿Por qué `try / finally`?

Si el screenshot diera error, sin `finally` la sesión quedaría abierta. Lo que está en `finally` se ejecuta pase lo que pase.

---

### Los archivos de configuración

**`junit-platform.properties`** le habla a Cucumber:

| Línea | Para qué |
|---|---|
| `cucumber.glue=com.homebanking` | En qué paquete están los steps y los hooks |
| `cucumber.plugin=...` | `pretty` muestra los pasos en consola; el de Allure guarda los resultados |
| `cucumber.execution.parallel.enabled=true` | Activa el paralelismo |
| `...fixed.parallelism=4` | Cuántos hilos, y por lo tanto cuántos navegadores |

**`build.gradle`** dice qué librerías se descargan y cómo se ejecutan las pruebas. Su bloque `test` es el que convierte `-Pbrowser=firefox` en un valor que `Config` puede leer.

---

## 6. Las decisiones del código: pages

### ¿Por qué los localizadores son campos y no se escriben en cada método?

```java
private final Locator form = page.locator("#transfer-form");
private final Locator amount = form.getByLabel("Monto");
```

- **Un solo lugar:** si cambia la etiqueta, se corrige una línea.
- **No cuesta nada crearlos antes:** un `Locator` no busca al crearse. Guarda la instrucción y busca cuando lo usas. Por eso se pueden definir antes de abrir la página.
- **`private`:** obliga a los steps a pasar por los métodos, sin tocar selectores.

### ¿Por qué primero `form` y después el campo?

Porque hay textos repetidos. "Cuenta origen" está en transferencias y en plazo fijo, y ambos formularios están en el HTML aunque solo se vea uno. `form.getByLabel(...)` busca solo dentro de ese formulario.

### ¿Por qué unos métodos actúan y otros devuelven un `Locator`?

```java
public void submit() {
    submit.click();
}
```

```java
public Locator error() {
    return error;
}
```

El primero es algo que **hace** el usuario. El segundo es algo que el usuario **mira**: la página entrega el elemento y el step decide qué debería decir. Así la misma página sirve para comprobar cualquier mensaje.

### ¿Cómo se puede usar `page` arriba si el constructor está abajo?

```java
public LoginPage(TestContext ctx) {
    super(ctx);
}
```

Java sigue este orden al crear un `LoginPage`:

1. `super(ctx)` ejecuta el constructor de `BasePage`, que guarda `page`.
2. Se crean los campos de `LoginPage`, que ya pueden usar `page`.
3. Se ejecuta el resto del constructor, que aquí está vacío.

---

### `BasePage`: ¿por qué existe una clase padre?

**Problema:** el menú, el modal y las notificaciones aparecen en todas las pantallas. Sin ella, ese código estaría copiado 8 veces.

Es `abstract` porque no representa una pantalla concreta: solo sirve para heredar. `page` es `protected` para que las hijas la usen, pero los steps no.

#### `goTo`: ¿cómo navega con un solo método?

```java
Locator item = page.locator(".menu-item").filter(new Locator.FilterOptions().setHasText(menuOption));
String view = item.getAttribute("data-view");
item.click();
return page.locator("#" + view + "-section");
```

Con `"Transferencias"`:

1. De todas las opciones del menú, se queda con la que tiene ese texto.
2. Lee su `data-view`, que vale `transfer`.
3. Hace clic.
4. Une las piezas y devuelve la sección `#transfer-section`.

**La alternativa** sería un método por pantalla. Aquí se aprovecha que la página nombra todo con el mismo patrón.

**¿Por qué lee `data-view` antes del clic?** Porque "Tarjeta Virtual" pasa a llamarse "Tarjetas Virtuales" al entrar. Después del clic ya no se encontraría.

**¿Por qué devuelve la sección?** Para que el step compruebe que quedó activa.

#### `modal()`: ¿por qué `#modal.show`?

El modal está siempre en el HTML, incluso cerrado. La clase `show` solo aparece al abrirlo, y así se distingue.

#### `button(...)`: ¿por qué un método propio?

```java
return scope.getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName(name));
```

Esta línea se repetiría en cada botón. Con el método queda `button(form, "Transferir")`. `scope` indica **dónde** buscar: "Cancelar" está en el modal y también en cada plazo fijo.

#### `selectByText`: ¿por qué no usar `selectOption` directamente?

```java
String value = select.locator("option")
        .filter(new Locator.FilterOptions().setHasText(text)).first()
        .getAttribute("value");
select.selectOption(value);
```

**Problema:** las opciones incluyen el saldo, que cambia. `selectOption` necesita el texto completo o el `value`.

**Solución:** encontrar la opción que contiene "Cuenta Corriente", leer su `value` interno y seleccionar con él. `.first()` toma una sola si hubiera varias coincidencias. Además, `getAttribute` espera a que la opción exista, y eso importa porque la página carga las cuentas con JavaScript.

---

### `LoginPage`: ¿por qué `login()` espera después del clic?

```java
page.locator("#login-btn.loading").waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.DETACHED));
```

| Parte | Significado |
|---|---|
| `#login-btn.loading` | El botón **mientras** está cargando |
| `waitFor` | Espera a que se cumpla un estado |
| `DETACHED` | El estado: que ya no exista nada que coincida |

Es decir: "espera a que el botón deje de cargar".

**Sin esto:** en el escenario de 3 intentos fallidos, el segundo empezaría antes de terminar el primero y el conteo sería incorrecto.

---

### `DashboardPage`: ¿por qué un `Map`?

```java
private static final Map<String, String> ACCOUNT_KEYS = Map.of(
        "Cuenta Corriente", "checking",
        "Caja de Ahorro", "savings",
        "Tarjeta de Crédito", "credit");
```

**Problema:** el `.feature` dice "Cuenta Corriente" y el HTML dice `checking`.

**Solución:** un diccionario. Se consulta con `ACCOUNT_KEYS.get("Cuenta Corriente")` y responde `checking`. Después se arma el selector:

```java
return page.locator("[data-balance='" + ACCOUNT_KEYS.get(accountName) + "'] .balance-amount");
```

- **¿Por qué no `if`?** Harían falta tres, y repetidos en `balance` y en `toggleBalance`.
- **¿Por qué no una `List`?** Una lista se consulta por posición (0, 1, 2). Aquí se busca por nombre.
- **¿Por qué `static final`?** La traducción es igual para todos y no cambia.

---

### `TransferPage`: ¿por qué dos métodos para el destino?

Porque la página muestra dos controles distintos: una lista para cuentas propias (`selectOwnDestination`) y un campo de texto para terceros (`fillThirdPartyDestination`). Seleccionar y escribir son acciones diferentes.

```java
type.selectOption(new SelectOption().setLabel(typeLabel));
```

Aquí sí se elige por el texto visible completo, porque "A terceros" es fijo y no incluye saldos.

---

### `FixedDepositPage` y `LoanPage`: ¿cómo encuentran "su" registro?

**Problema:** el usuario demo ya trae 2 plazos fijos y 1 préstamo. Si la prueba cancelara "el primero", podría cancelar uno que no creó.

**Solución:** crear uno con un monto poco común (5.432) y buscarlo por ese monto.

```java
return activeDeposits.filter(new Locator.FilterOptions()
        .setHas(page.locator(".deposit-amount-display", new Page.LocatorOptions().setHasText(amount))));
```

De dentro hacia fuera:

1. `page.locator(".deposit-amount-display", ...setHasText(amount))`: el elemento que muestra ese monto.
2. `.setHas(...)`: la condición "que contenga ese elemento".
3. `activeDeposits.filter(...)`: de todos los plazos fijos, los que la cumplen.

El resultado es **la tarjeta completa**, no solo el número. Por eso después se puede buscar dentro de ella su botón:

```java
button(depositByAmount(amount), "Cancelar").click();
```

#### ¿Por qué `isAmountValid()` ejecuta JavaScript?

```java
return (Boolean) amount.evaluate("e => e.checkValidity()");
```

**Problema:** con un monto de 500, quien lo rechaza es el navegador, por el `min="1000"` del campo. Ese globo de aviso no forma parte de la página y ningún localizador lo encuentra.

**Solución:** preguntarle al propio campo. `evaluate` ejecuta JavaScript sobre él (`e` es el campo) y `checkValidity()` responde verdadero o falso. `(Boolean)` es necesario porque `evaluate` puede devolver cualquier tipo y hay que decirle a Java cuál es.

---

### `ServicesPage`: ¿por qué el clic va dentro de `waitForDownload`?

```java
return page.waitForDownload(downloadReceipt::click);
```

**Problema:** si primero haces clic y después esperas, la descarga podría ocurrir en medio y no la verías.

**Solución:** entregar el clic como una acción. Playwright se pone a escuchar, **después** hace el clic y devuelve la descarga. Con `downloadReceipt.click()`, con paréntesis, el clic se ejecutaría antes.

---

### `CardsPage`: ¿`cards` es una lista?

```java
private final Locator cards = page.locator("#virtual-cards-list .premium-virtual-card");
```

Se comporta parecido, pero es un `Locator` que puede coincidir con varios elementos. La ventaja sobre una `List` es que **siempre está al día**: si se genera otra tarjeta, `cards` la incluye. Una `List` sería una foto del momento en que se creó.

`cards.first()` toma la primera, y `button(cards.first(), "Eliminar")` busca el botón solo en ella.

---

### `ClientDataPage`: ¿por qué un método para cinco datos?

```java
return page.locator("#client-" + field);
```

Los ids siguen un patrón (`#client-name`, `#client-dni`...). Con el nombre como parámetro, un método reemplaza a cinco casi iguales.

---

## 7. Las decisiones del código: steps

### ¿Por qué los steps reciben las páginas en el constructor?

```java
public CommonSteps(LoginPage login, DashboardPage dashboard) {
    this.login = login;
    this.dashboard = dashboard;
}
```

Si hicieran `new LoginPage(new TestContext())`, cada clase abriría **su propia pestaña**: `CommonSteps` iniciaría sesión en una y `TransferSteps` intentaría transferir en otra, sin sesión. Al recibirlas, PicoContainer se asegura de que todas compartan la misma.

### ¿Por qué hay dos `assertThat`?

| De dónde viene | Para qué | ¿Reintenta? |
|---|---|---|
| Playwright | Elementos de la página | Sí, hasta 15 segundos |
| AssertJ | Valores de Java (`boolean`, `String`) | No |

El de Playwright reintenta porque la página puede tardar en actualizarse. Por eso no hay esperas fijas (`Thread.sleep`) en el proyecto. Java elige cuál usar según lo que haya entre paréntesis:

```java
assertThat(loan.isAmountValid()).isFalse();
assertThat(loan.modal()).isHidden();
```

La primera línea recibe un `boolean` y usa AssertJ. La segunda recibe un `Locator` y usa Playwright.

### ¿Cuándo `hasText` y cuándo `containsText`?

- `hasText`: el texto debe ser **exactamente** ese. Se usa con el nombre del usuario o el título del modal.
- `containsText`: basta con que lo **incluya**. Se usa cuando hay algo más alrededor, como un ícono o el signo `$`.

---

### `CommonSteps`: ¿por qué está separada?

Cucumber no permite dos métodos con la misma frase. "El usuario inició sesión" se usa en 7 de las 8 features, así que debe vivir en un solo sitio.

#### ¿Por qué iniciar sesión termina con una comprobación?

```java
login.open();
login.login(Config.get("user"), Config.get("password"));
assertThat(dashboard.userName()).isVisible();
```

La última línea actúa como barrera: no se sigue hasta que el panel aparece. **Sin ella**, el siguiente paso podría empezar antes de tiempo, y un fallo de login parecería un fallo de transferencias.

#### ¿Por qué se usa `Pattern.compile("active")`?

```java
assertThat(dashboard.goTo(menuOption)).hasClass(Pattern.compile("active"));
```

La sección tiene varias clases: `content-section active`. Con un texto normal habría que escribirlas todas. `Pattern` permite comprobar que **contenga** `active`.

---

### `LoginSteps`: ¿por qué un `for`?

```java
for (int i = 0; i < times; i++) {
    login.login(user, password);
}
```

Para probar el bloqueo hay que fallar 3 veces. El número viene de la frase (`ingresa 3 veces...`), así que se puede probar con otro sin tocar el código.

#### ¿Por qué un step llama a otro método de la misma clase?

```java
login.checkRememberMe();
loginWithValidCredentials();
```

"Ingresa ... recordando la sesión" es lo mismo que ingresar, con una casilla más. Reutilizar evita tener dos copias que mantener.

---

### `TransferSteps`: ¿por qué un `if`?

```java
if (OWN_ACCOUNTS.equals(type)) {
    transfer.selectOwnDestination(destination);
} else {
    transfer.fillThirdPartyDestination(destination);
}
```

Una sola frase sirve para los dos tipos de transferencia, pero cada uno usa un control distinto. El `if` elige cuál.

- `OWN_ACCOUNTS` es una **constante**: da nombre al texto "Entre mis cuentas" para que se entienda la condición.
- `equals` compara el contenido. En Java, `==` entre textos pregunta si son el mismo objeto, y puede dar falso con textos iguales.

---

### `CardsSteps`: ¿por qué cuenta antes de generar?

```java
int before = cards.cards().count();
cards.selectAccount(account);
cards.generate();
assertThat(cards.cards()).hasCount(before + 1);
```

El mismo step se usa cuando no hay tarjetas y cuando ya hay una. En vez de suponer un número, comprueba que haya **una más que antes**. También sirve de espera: un escenario genera dos seguidas, y la segunda no empieza hasta que aparece la primera.

---

### `ClientDataSteps`: ¿por qué recibe un `Map`?

```java
public void personalData(Map<String, String> expected) {
    expected.forEach((label, value) -> assertThat(clientData.field(FIELDS.get(label))).hasText(value));
}
```

En el `.feature` hay una tabla de dos columnas:

```
| Nombre | Juan Pérez |     →  clave "Nombre", valor "Juan Pérez"
```

Cucumber la convierte en `Map` al ver ese tipo en el parámetro. Después, por cada fila:

1. `FIELDS.get(label)` traduce `Nombre` a `name`, igual que en `DashboardPage`.
2. `clientData.field(...)` encuentra `#client-name`.
3. `hasText(value)` lo compara con `Juan Pérez`.

Para comprobar otro dato basta con agregar una fila (y su traducción en `FIELDS` si es un campo nuevo).

---

### `FixedDepositSteps`, `LoanSteps`, `ServicesSteps` y `DashboardSteps`

Aplican las mismas decisiones. Lo propio de cada una:

- **`FixedDepositSteps`:** `create()` llama a `simulate()`, porque crear un plazo fijo empieza rellenando lo mismo que al simularlo.
- **`LoanSteps`:** `actionOnLoan` recibe el nombre del botón, y así una frase cubre "Desistir" y "Pagar Total".
- **`ServicesSteps`:** `pay` acepta el monto sugerido y `payAmount` escribe otro. Al descargar solo se comprueba cómo empieza y termina el nombre del archivo.
- **`DashboardSteps`:** cada método hace una acción o una comprobación, sin lógica extra.

---

## 8. Preguntas para comprobar que lo entendiste

Intenta responder antes de abrir cada una.

<details><summary>1. Si el botón "Transferir" pasa a llamarse "Enviar", ¿qué archivo cambias?</summary>

Solo `TransferPage.java`, en la línea de `submit`.
</details>

<details><summary>2. ¿Por qué TransferSteps puede trabajar en la sesión que inició CommonSteps?</summary>

Porque `LoginPage` y `TransferPage` recibieron el mismo `TestContext`, y por lo tanto la misma `Page`.
</details>

<details><summary>3. ¿Qué pasaría si BROWSER fuera una variable static normal, sin ThreadLocal?</summary>

Los 4 hilos compartirían un navegador. Playwright no lo permite y habría errores difíciles de reproducir.
</details>

<details><summary>4. ¿Dónde está escrito confirmModal() si lo llamas con dashboard?</summary>

En `BasePage`. `DashboardPage` lo hereda.
</details>

<details><summary>5. ¿Quién llama a Hooks.tearDown()?</summary>

Cucumber, porque tiene la anotación `@After`. Ninguna clase nuestra lo llama.
</details>

**Ejercicio práctico:** pon un punto de interrupción en `TransferSteps.fillTransfer()` y ejecuta en modo debug el escenario "Transferencia exitosa a terceros". Avanza con *Step Into* y verás el recorrido de la sección 4 mientras el navegador se mueve.
