@loans
Feature: Personal loans

  Background:
    Given the user is logged in
    And the user navigates to "Préstamos"

  @smoke
  Scenario: Request a loan
    When the user requests a loan of "12345" in "12" installments credited to "Cuenta Corriente"
    Then the "Confirmar Préstamo" modal is displayed
    When the user confirms the operation
    Then the message "Préstamo acreditado exitosamente" is displayed
    And an active loan of "12.345,00" is listed

  Scenario Outline: Manage an active loan - <action>
    When the user requests a loan of "12345" in "12" installments credited to "Cuenta Corriente"
    And the user confirms the operation
    And the user selects "<action>" on the loan of "12.345,00"
    Then the "<modal>" modal is displayed
    When the user confirms the operation
    Then the message "<message>" is displayed
    And the loan of "12.345,00" is no longer listed

    Examples:
      | action      | modal                 | message                                 |
      | Desistir    | Desistir del Préstamo | Has desistido del préstamo exitosamente |
      | Pagar Total | Cancelar Préstamo     | Préstamo cancelado exitosamente         |

  Scenario Outline: An out of range amount is rejected by the form (<amount>)
    When the user requests a loan of "<amount>" in "6" installments credited to "Caja de Ahorro"
    Then the loan amount is invalid

    Examples:
      | amount |
      | 999    |
      | 600000 |
