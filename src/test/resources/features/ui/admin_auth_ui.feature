@ui
Feature: Shady Meadows B&B Admin Portal Authentication

  @regression
  Scenario: Admin login is rejected when invalid credentials are provided
    Given an admin opens the back-office login page
    When the admin attempts to log in with username "admin" and password "wrongpassword"
    Then access to the back-office portal should be denied
