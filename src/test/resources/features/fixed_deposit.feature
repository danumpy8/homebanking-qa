@fixed-deposit
Feature: Fixed deposits

  Background:
    Given the user is logged in
    And the user navigates to "Plazos Fijos"

  Scenario Outline: Interest simulation for <days> days
    When the user simulates a fixed deposit of "<amount>" for "<days>" days
    Then the estimated interest is "<interest>" and the total at maturity is "<total>"

    Examples:
      | amount | days | interest  | total      |
      | 10000  | 30   | 287,67    | 10.287,67  |
      | 100000 | 360  | 49.315,07 | 149.315,07 |

  @smoke
  Scenario: Create a fixed deposit
    When the user creates a fixed deposit from "Cuenta Corriente" of "5432" for "90" days
    Then the "Confirmar Plazo Fijo" modal is displayed
    When the user confirms the operation
    Then the message "Plazo fijo creado exitosamente" is displayed
    And an active fixed deposit of "5.432,00" is listed

  Scenario: Cancel an active fixed deposit
    When the user creates a fixed deposit from "Cuenta Corriente" of "5432" for "30" days
    And the user confirms the operation
    And the user cancels the fixed deposit of "5.432,00"
    And the user confirms the operation
    Then the message "Plazo fijo cancelado exitosamente" is displayed
    And the fixed deposit of "5.432,00" is no longer listed

  Scenario: Insufficient balance
    When the user creates a fixed deposit from "Caja de Ahorro" of "1000000" for "30" days
    And the user confirms the operation
    Then the fixed deposit error "Saldo insuficiente en la cuenta origen" is displayed

  Scenario: An amount below the minimum is rejected by the form
    When the user creates a fixed deposit from "Cuenta Corriente" of "500" for "30" days
    Then the fixed deposit amount is invalid
