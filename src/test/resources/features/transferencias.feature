# language: es
@transferencias
Característica: Transferencias

  Antecedentes:
    Dado que el usuario inició sesión
    Y navega a "Transferencias"

  @smoke
  Escenario: Transferencia exitosa entre cuentas propias
    Cuando completa una transferencia "Entre mis cuentas" desde "Cuenta Corriente" hacia "Caja de Ahorro" por "1500"
    Entonces se muestra el modal "Confirmar Transferencia"
    Y el resumen de confirmación incluye "Caja de Ahorro **** **** **** 5678"
    Cuando confirma la operación
    Entonces se muestra el mensaje "Transferencia realizada exitosamente"

  Escenario: Transferencia exitosa a terceros
    Cuando completa una transferencia "A terceros" desde "Caja de Ahorro" hacia "0170009999888877776666" por "2500"
    Y confirma la operación
    Entonces se muestra el mensaje "Transferencia realizada exitosamente"

  Escenario: No se permite transferir a la misma cuenta
    Cuando completa una transferencia "Entre mis cuentas" desde "Cuenta Corriente" hacia "Cuenta Corriente" por "100"
    Entonces se muestra el error de transferencia "La cuenta origen y destino no pueden ser la misma"

  Esquema del escenario: Transferencia rechazada - <caso>
    Cuando completa una transferencia "A terceros" desde "Cuenta Corriente" hacia "<destino>" por "<monto>"
    Y confirma la operación
    Entonces se muestra el error de transferencia "<mensaje>"

    Ejemplos:
      | caso                | destino                | monto | mensaje                                                       |
      | CBU inválido        | 12345                  | 100   | CBU o Alias de destino no válido                              |
      | cuenta inexistente  | 0000000000000000000000 | 100   | La cuenta destino no existe o no puede recibir transferencias |
      | supera monto máximo | 0170009999888877776666 | 60000 | El monto máximo por transferencia es $50.000                  |

  Escenario: Cancelar la transferencia en la confirmación
    Cuando completa una transferencia "Entre mis cuentas" desde "Cuenta Corriente" hacia "Caja de Ahorro" por "1500"
    Y cancela la operación
    Entonces el modal de confirmación se cierra
