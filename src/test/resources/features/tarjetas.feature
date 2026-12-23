# language: es
@tarjetas
Característica: Tarjetas virtuales

  Antecedentes:
    Dado que el usuario inició sesión
    Y navega a "Tarjeta Virtual"

  Escenario: Sin tarjetas se muestra el estado vacío
    Entonces no hay tarjetas virtuales

  @smoke
  Escenario: Generar una tarjeta virtual
    Cuando genera una tarjeta virtual para "Caja de Ahorro"
    Entonces se muestra el mensaje "Tarjeta virtual generada exitosamente"
    Y se muestra una tarjeta vinculada a "5678"

  Escenario: Eliminar una tarjeta virtual
    Cuando genera una tarjeta virtual para "Cuenta Corriente"
    Y elimina la primera tarjeta
    Entonces se muestra el modal "Baja de Tarjeta Virtual"
    Cuando confirma la operación
    Entonces se muestra el mensaje "Tarjeta virtual eliminada exitosamente"
    Y no hay tarjetas virtuales

  Escenario: Con todas las cuentas vinculadas no se pueden generar más tarjetas
    Cuando genera una tarjeta virtual para "Cuenta Corriente"
    Y genera una tarjeta virtual para "Caja de Ahorro"
    Entonces se listan 2 tarjetas virtuales
    Y no se permite generar otra tarjeta
