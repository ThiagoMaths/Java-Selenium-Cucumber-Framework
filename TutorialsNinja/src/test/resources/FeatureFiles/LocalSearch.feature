@local
Feature: Search through a controlled local UI fixture
  These scenarios validate the shared Selenium page objects against an owned
  minimal page. They do not validate the external TutorialsNinja application.

  Scenario Outline: Local search returns the named product
    Given I launch the application
    When I search for product "<product>"
    Then I should see product "<product>" in the search results

    Examples:
      | product |
      | MacBook |
      | iPhone  |

  Scenario: Local search reports an unknown product
    Given I launch the application
    When I search for a product missing
    Then I should see the page displaying the message
