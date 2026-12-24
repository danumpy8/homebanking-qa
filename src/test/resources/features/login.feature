@login
Feature: Login
  As a bank customer
  I want to log in to my home banking
  So that I can operate with my accounts

  Background:
    Given the user is on the login page

  @smoke
  Scenario: Successful login with valid credentials
    When the user logs in with valid credentials
    Then the user enters the home banking as "Juan Pérez"

  Scenario Outline: Failed login - <case>
    When the user logs in with username "<username>" and password "<password>"
    Then the login error "<message>" is displayed

    Examples:
      | case             | username | password | message                                                          |
      | invalid password | wrong    | wrong    | Usuario o contraseña incorrectos. Intentos restantes: 2          |
      | nonexistent user | noexiste | 123456   | Usuario o contraseña incorrectos                                 |
      | locked account   | locked   | locked   | Tu cuenta ha sido bloqueada temporalmente. Contacta con soporte. |

  Scenario: The account is locked after 3 failed attempts
    When the user logs in 3 times with username "wrong" and password "wrong"
    Then the login error "Demasiados intentos fallidos. Tu cuenta ha sido bloqueada." is displayed

  Scenario: "Remember me" keeps the session after reloading the page
    When the user logs in with valid credentials and remembers the session
    And the user reloads the page
    Then the user enters the home banking as "Juan Pérez"

  Scenario: Without "Remember me" the session is lost after reloading the page
    When the user logs in with valid credentials
    And the user enters the home banking as "Juan Pérez"
    And the user reloads the page
    Then the login page is displayed

  @smoke
  Scenario: Log out
    When the user logs in with valid credentials
    And the user logs out
    Then the message "Sesión cerrada correctamente" is displayed
    And the login page is displayed
