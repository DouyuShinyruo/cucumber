Feature: gRPC Agent Demo

  Demonstrates gRPC connection management through the GrpcAgent.

  Scenario: Connect to gRPC server and verify connection
    Given MyGrpcAgent has connected to gRPC server at localhost port 9090
    Then MyGrpcAgent should have an active connection

  Scenario: Connect and disconnect from gRPC server
    Given MyGrpcAgent has connected to gRPC server at localhost port 9090
    Then MyGrpcAgent should have an active connection
    Then MyGrpcAgent disconnect from gRPC server
