# language: es
@servicios
Característica: Pago de servicios

  Antecedentes:
    Dado que el usuario inició sesión
    Y navega a "Pago de Servicios"

  Esquema del escenario: Al elegir un servicio se sugiere el monto - <servicio>
    Cuando selecciona el servicio "<servicio>"
    Entonces se muestra el detalle del servicio "<servicio>" de "<empresa>" con monto sugerido "<monto>"

    Ejemplos:
      | servicio     | empresa  | monto |
      | Electricidad | Edenor   | 8500  |
      | Gas Natural  | MetroGAS | 4200  |
      | Internet     | Fibertel | 12000 |

  @smoke
  Escenario: Pagar un servicio y descargar el comprobante
    Cuando paga el servicio "Electricidad" desde "Cuenta Corriente"
    Entonces se muestra el mensaje "¡Pago Finalizado!"
    Y se muestra la confirmación del pago
    Y puede descargar el comprobante "Comprobante_Pago_Electricidad"

  Escenario: Pago rechazado por saldo insuficiente
    Cuando paga el servicio "Agua" desde "Caja de Ahorro" por "999999"
    Entonces se muestra el error de pago "Saldo insuficiente"
