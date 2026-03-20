Feature: Ticket purchase on TicketRush

  @positive
  Scenario: Buyer navigates to event detail from purchase list
    Given the buyer is on the ticket purchase page
    When the buyer selects an available event
    Then the purchase form is displayed

  @negative
  Scenario: Buyer cannot purchase a ticket without providing an email
    Given the buyer is on the purchase form of an available event
    When the buyer attempts to purchase without entering an email
    Then the system notifies that the email is required
