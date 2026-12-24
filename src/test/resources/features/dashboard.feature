@dashboard
Feature: Dashboard

  Background:
    Given the user is logged in

  @smoke
  Scenario: The dashboard shows balances and recent transactions
    Then the balance of "Cuenta Corriente" is "125.450,75"
    And the balance of "Caja de Ahorro" is "89.320,50"
    And 10 recent transactions are listed

  Scenario: Hide the balance of an account
    When the user hides the balance of "Cuenta Corriente"
    Then the balance of "Cuenta Corriente" is hidden

  Scenario: Reset the simulator balances
    When the user resets the balances
    Then the "Restablecer Simulador" modal is displayed
    When the user confirms the operation
    Then the message "Simulador restablecido: Fondos recargados" is displayed
    And the balance of "Cuenta Corriente" is "500.000,00"
