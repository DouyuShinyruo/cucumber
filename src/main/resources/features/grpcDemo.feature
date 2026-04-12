Feature: gRPC Agent Demo

  Demonstrates gRPC connection management and RPC calls through the GrpcAgent.

  Scenario: Connect to gRPC server and verify connection
    Given MyGrpcAgent has connected to gRPC server at localhost port 9090
    Then MyGrpcAgent should have an active connection

  Scenario: Connect and disconnect from gRPC server
    Given MyGrpcAgent has connected to gRPC server at localhost port 9090
    Then MyGrpcAgent should have an active connection
    Then MyGrpcAgent disconnect from gRPC server

  Scenario: Call gRPC method with JSON request
    Given MyGrpcAgent has connected to gRPC server at localhost port 9090
    When MyGrpcAgent calls method "SayHello" on service "helloworld.Greeter" with request "{\"name\": \"World\"}"
    Then MyGrpcAgent gRPC response should not be null
    Then MyGrpcAgent disconnect from gRPC server

  Scenario: Handle gRPC error
    Given MyGrpcAgent has connected to gRPC server at localhost port 9090
    When MyGrpcAgent calls method "GetUnknown" on service "test.Service" with request "{}"
    Then MyGrpcAgent should receive gRPC error containing "NOT_FOUND"
    Then MyGrpcAgent disconnect from gRPC server
