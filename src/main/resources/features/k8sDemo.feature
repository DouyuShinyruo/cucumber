Feature: Kubernetes Agent Demo

  Demonstrates Kubernetes operations: Namespace and Pod management.

  Scenario: Create and verify namespace
    Given MyKubernetesAgent has connected to cluster
    When MyKubernetesAgent creates namespace "cucumber-test"
    Then MyKubernetesAgent namespace "cucumber-test" should exist
    Then MyKubernetesAgent namespace "cucumber-test" should be in "Active" status
    When MyKubernetesAgent deletes namespace "cucumber-test"

  Scenario: Create pod and check status
    Given MyKubernetesAgent has connected to cluster
    When MyKubernetesAgent creates namespace "cucumber-pod-test"
    When MyKubernetesAgent creates pod "nginx-pod" in namespace "cucumber-pod-test" from image "nginx:alpine"
    Then MyKubernetesAgent pod "nginx-pod" in namespace "cucumber-pod-test" should be in "running" status within 60 seconds
    When MyKubernetesAgent gets logs from pod "nginx-pod" in namespace "cucumber-pod-test"
    Then MyKubernetesAgent pod logs should contain "nginx"
    When MyKubernetesAgent deletes pod "nginx-pod" in namespace "cucumber-pod-test"
    When MyKubernetesAgent deletes namespace "cucumber-pod-test"
