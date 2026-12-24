@client-data
Feature: Client data

  @smoke
  Scenario: The personal data and products of the client are displayed
    Given the user is logged in
    When the user navigates to "Mis Datos"
    Then the following personal data is displayed:
      | name    | Juan Pérez                           |
      | dni     | 12.345.678                           |
      | email   | juan.perez@email.com                 |
      | phone   | +54 11 1234-5678                     |
      | address | Av. Corrientes 1234, CABA, Argentina |
    And 3 accounts and 3 cards are listed
