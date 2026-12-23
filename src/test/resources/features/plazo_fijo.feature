# language: es
@plazo-fijo
Característica: Plazos fijos

  Antecedentes:
    Dado que el usuario inició sesión
    Y navega a "Plazos Fijos"

  Esquema del escenario: Simulación de intereses a <dias> días
    Cuando simula un plazo fijo de "<monto>" a "<dias>" días
    Entonces el interés estimado es "<interes>" y el total al vencimiento "<total>"

    Ejemplos:
      | monto  | dias | interes   | total      |
      | 10000  | 30   | 287,67    | 10.287,67  |
      | 100000 | 360  | 49.315,07 | 149.315,07 |

  @smoke
  Escenario: Constituir un plazo fijo
    Cuando constituye un plazo fijo desde "Cuenta Corriente" por "5432" a "90" días
    Entonces se muestra el modal "Confirmar Plazo Fijo"
    Cuando confirma la operación
    Entonces se muestra el mensaje "Plazo fijo creado exitosamente"
    Y se lista un plazo fijo activo de "5.432,00"

  Escenario: Cancelar un plazo fijo activo
    Cuando constituye un plazo fijo desde "Cuenta Corriente" por "5432" a "30" días
    Y confirma la operación
    Y cancela el plazo fijo de "5.432,00"
    Y confirma la operación
    Entonces se muestra el mensaje "Plazo fijo cancelado exitosamente"
    Y ya no se lista el plazo fijo de "5.432,00"

  Escenario: Saldo insuficiente
    Cuando constituye un plazo fijo desde "Caja de Ahorro" por "1000000" a "30" días
    Y confirma la operación
    Entonces se muestra el error de plazo fijo "Saldo insuficiente en la cuenta origen"

  Escenario: Monto menor al mínimo es rechazado por el formulario
    Cuando constituye un plazo fijo desde "Cuenta Corriente" por "500" a "30" días
    Entonces el monto del plazo fijo es inválido
