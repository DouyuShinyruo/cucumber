Feature: WebRequest Agent Demo

  Demonstrates HTTP request operations: GET/POST, auth, JSON path assertions.

  Scenario: Basic GET request
    Then MyWebRequestAgent send a GET request to "https://httpbin.org/get"
    Then MyWebRequestAgent should receive a response with status code 200
    Then MyWebRequestAgent receive a response with body contains "httpbin"

  Scenario: POST with JSON body
    Then MyWebRequestAgent sets the request header
      | Content-Type | application/json |
    Then MyWebRequestAgent sets the request body "{\"name\":\"John\",\"age\":30}"
    Then MyWebRequestAgent send a POST request to "https://httpbin.org/post"
    Then MyWebRequestAgent should receive a response with status code 200
    Then MyWebRequestAgent response JSON path "$.json.name" should be "John"
    Then MyWebRequestAgent response JSON path "$.json.age" should be 30

  Scenario: Bearer token authentication
    Then MyWebRequestAgent sets the authorization header to Bearer "test-token-123"
    Then MyWebRequestAgent send a GET request to "https://httpbin.org/bearer"
    Then MyWebRequestAgent response header "Content-Type" should contain "application/json"

  Scenario: Response header and timing
    Then MyWebRequestAgent send a GET request to "https://httpbin.org/delay/1"
    Then MyWebRequestAgent should receive a response with status code 200
    Then MyWebRequestAgent response header "Content-Type" should contain "application/json"
    Then MyWebRequestAgent response time should be less than 5000 milliseconds
