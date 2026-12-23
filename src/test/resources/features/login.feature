# language: es
@login
Característica: Inicio de sesión
  Como cliente del banco
  Quiero ingresar a mi home banking
  Para operar con mis cuentas

  Antecedentes:
    Dado que el usuario está en la página de login

  @smoke
  Escenario: Login exitoso con credenciales válidas
    Cuando ingresa con las credenciales válidas
    Entonces accede al home banking como "Juan Pérez"

  Esquema del escenario: Login fallido - <caso>
    Cuando ingresa con usuario "<usuario>" y contraseña "<clave>"
    Entonces se muestra el error de login "<mensaje>"

    Ejemplos:
      | caso                 | usuario   | clave  | mensaje                                                          |
      | contraseña inválida  | wrong     | wrong  | Usuario o contraseña incorrectos. Intentos restantes: 2          |
      | usuario inexistente  | noexiste  | 123456 | Usuario o contraseña incorrectos                                 |
      | cuenta bloqueada     | locked    | locked | Tu cuenta ha sido bloqueada temporalmente. Contacta con soporte. |

  Escenario: La cuenta se bloquea tras 3 intentos fallidos
    Cuando ingresa 3 veces con usuario "wrong" y contraseña "wrong"
    Entonces se muestra el error de login "Demasiados intentos fallidos. Tu cuenta ha sido bloqueada."

  Escenario: "Recordarme" mantiene la sesión al recargar la página
    Cuando ingresa con las credenciales válidas recordando la sesión
    Y recarga la página
    Entonces accede al home banking como "Juan Pérez"

  Escenario: Sin "Recordarme" la sesión no se mantiene al recargar
    Cuando ingresa con las credenciales válidas
    Y accede al home banking como "Juan Pérez"
    Y recarga la página
    Entonces se muestra la página de login

  @smoke
  Escenario: Cerrar sesión
    Cuando ingresa con las credenciales válidas
    Y cierra sesión
    Entonces se muestra el mensaje "Sesión cerrada correctamente"
    Y se muestra la página de login
