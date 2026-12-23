# language: es
@dashboard
Característica: Panel principal

  Antecedentes:
    Dado que el usuario inició sesión

  @smoke
  Escenario: El panel muestra saldos y movimientos recientes
    Entonces el saldo de "Cuenta Corriente" es "125.450,75"
    Y el saldo de "Caja de Ahorro" es "89.320,50"
    Y se listan 10 movimientos recientes

  Escenario: Ocultar el saldo de una cuenta
    Cuando oculta el saldo de "Cuenta Corriente"
    Entonces el saldo de "Cuenta Corriente" está oculto

  Escenario: Restablecer saldos del simulador
    Cuando restablece los saldos
    Entonces se muestra el modal "Restablecer Simulador"
    Cuando confirma la operación
    Entonces se muestra el mensaje "Simulador restablecido: Fondos recargados"
    Y el saldo de "Cuenta Corriente" es "500.000,00"
