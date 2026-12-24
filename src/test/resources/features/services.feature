@services
Feature: Service payments

  Background:
    Given the user is logged in
    And the user navigates to "Pago de Servicios"

  Scenario Outline: Selecting a service suggests the amount - <service>
    When the user selects the service "<service>"
    Then the details of the service "<service>" from "<company>" are displayed with suggested amount "<amount>"

    Examples:
      | service      | company  | amount |
      | Electricidad | Edenor   | 8500   |
      | Gas Natural  | MetroGAS | 4200   |
      | Internet     | Fibertel | 12000  |

  @smoke
  Scenario: Pay a service and download the receipt
    When the user pays the service "Electricidad" from "Cuenta Corriente"
    Then the message "¡Pago Finalizado!" is displayed
    And the payment confirmation is displayed
    And the user can download the receipt "Comprobante_Pago_Electricidad"

  Scenario: Payment rejected due to insufficient balance
    When the user pays the service "Agua" from "Caja de Ahorro" with amount "999999"
    Then the payment error "Saldo insuficiente" is displayed
