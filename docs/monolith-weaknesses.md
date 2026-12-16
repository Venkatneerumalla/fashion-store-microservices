\# Monolith weaknesses



1\. Checkout trusts the price and totals sent by the client. Proved: an order was saved with total\_price 1.00.

2\. Stock is never checked or reduced. units\_in\_stock stayed 100 after an order.

3\. The checkout request has no input validation.

4\. There is no authentication or authorisation.

5\. One application and one database, so catalog and checkout cannot scale or fail independently.

