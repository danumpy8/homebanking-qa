@transfers
Feature: Transfers

  Background:
    Given the user is logged in
    And the user navigates to "Transferencias"

  @smoke
  Scenario: Successful transfer between own accounts
    When the user submits a transfer "Entre mis cuentas" from "Cuenta Corriente" to "Caja de Ahorro" of "1500"
    Then the "Confirmar Transferencia" modal is displayed
    And the confirmation summary includes "Caja de Ahorro **** **** **** 5678"
    When the user confirms the operation
    Then the message "Transferencia realizada exitosamente" is displayed

  Scenario: Successful transfer to a third party
    When the user submits a transfer "A terceros" from "Caja de Ahorro" to "0170009999888877776666" of "2500"
    And the user confirms the operation
    Then the message "Transferencia realizada exitosamente" is displayed

  Scenario: Transferring to the same account is not allowed
    When the user submits a transfer "Entre mis cuentas" from "Cuenta Corriente" to "Cuenta Corriente" of "100"
    Then the transfer error "La cuenta origen y destino no pueden ser la misma" is displayed

  Scenario Outline: Rejected transfer - <case>
    When the user submits a transfer "A terceros" from "Cuenta Corriente" to "<destination>" of "<amount>"
    And the user confirms the operation
    Then the transfer error "<message>" is displayed

    Examples:
      | case                   | destination            | amount | message                                                       |
      | invalid CBU            | 12345                  | 100    | CBU o Alias de destino no válido                              |
      | nonexistent account    | 0000000000000000000000 | 100    | La cuenta destino no existe o no puede recibir transferencias |
      | exceeds maximum amount | 0170009999888877776666 | 60000  | El monto máximo por transferencia es $50.000                  |

  Scenario: Cancel the transfer at confirmation
    When the user submits a transfer "Entre mis cuentas" from "Cuenta Corriente" to "Caja de Ahorro" of "1500"
    And the user cancels the operation
    Then the confirmation modal is closed
