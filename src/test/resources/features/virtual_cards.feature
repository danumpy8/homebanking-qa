@virtual-cards
Feature: Virtual cards

  Background:
    Given the user is logged in
    And the user navigates to "Tarjeta Virtual"

  Scenario: The empty state is displayed when there are no cards
    Then there are no virtual cards

  @smoke
  Scenario: Generate a virtual card
    When the user generates a virtual card for "Caja de Ahorro"
    Then the message "Tarjeta virtual generada exitosamente" is displayed
    And a card linked to "5678" is displayed

  Scenario: Delete a virtual card
    When the user generates a virtual card for "Cuenta Corriente"
    And the user deletes the first card
    Then the "Baja de Tarjeta Virtual" modal is displayed
    When the user confirms the operation
    Then the message "Tarjeta virtual eliminada exitosamente" is displayed
    And there are no virtual cards

  Scenario: No more cards can be generated when every account is linked
    When the user generates a virtual card for "Cuenta Corriente"
    And the user generates a virtual card for "Caja de Ahorro"
    Then 2 virtual cards are listed
    And generating another card is not allowed
