# language: es
@prestamos
Característica: Préstamos personales

  Antecedentes:
    Dado que el usuario inició sesión
    Y navega a "Préstamos"

  @smoke
  Escenario: Solicitar un préstamo
    Cuando solicita un préstamo de "12345" en "12" cuotas acreditado en "Cuenta Corriente"
    Entonces se muestra el modal "Confirmar Préstamo"
    Cuando confirma la operación
    Entonces se muestra el mensaje "Préstamo acreditado exitosamente"
    Y se lista un préstamo activo de "12.345,00"

  Esquema del escenario: Gestionar un préstamo activo - <accion>
    Cuando solicita un préstamo de "12345" en "12" cuotas acreditado en "Cuenta Corriente"
    Y confirma la operación
    Y elige "<accion>" en el préstamo de "12.345,00"
    Entonces se muestra el modal "<modal>"
    Cuando confirma la operación
    Entonces se muestra el mensaje "<mensaje>"
    Y ya no se lista el préstamo de "12.345,00"

    Ejemplos:
      | accion      | modal                 | mensaje                                 |
      | Desistir    | Desistir del Préstamo | Has desistido del préstamo exitosamente |
      | Pagar Total | Cancelar Préstamo     | Préstamo cancelado exitosamente         |

  Esquema del escenario: Monto fuera de rango es rechazado por el formulario (<monto>)
    Cuando solicita un préstamo de "<monto>" en "6" cuotas acreditado en "Caja de Ahorro"
    Entonces el monto del préstamo es inválido

    Ejemplos:
      | monto  |
      | 999    |
      | 600000 |
