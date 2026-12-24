@api
Feature: Shady Meadows B&B Booking & Auth API

  @smoke
  Scenario: Admin can authenticate with valid credentials
    When the admin logs in via API with valid credentials
    Then the API response status code should be 200
    And an authentication token should be returned

  @regression
  Scenario: Guest cannot double-book an already reserved room
    Given an authenticated admin has created a test room
    And a booking exists for that room from 10 days from now for 3 nights
    When a guest attempts to book the same room for overlapping dates
    Then the API response status code should be 409

  @regression
  Scenario: Guest booking with missing required fields is rejected
    Given an authenticated admin has created a test room
    When a guest submits a booking with missing firstname and invalid email
    Then the API response status code should be 400
