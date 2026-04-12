Feature: MongoDB Agent Demo

  Demonstrates MongoDB operations: CRUD, update, aggregation, sorted find.

  Scenario: Insert and query documents
    Given MyMongoAgent has connected to MongoDB
    Then MyMongoAgent inserts document "{\"name\":\"John Doe\",\"age\":30,\"city\":\"New York\"}" into collection "users" in database "testdb"
    Then MyMongoAgent collection "users" in database "testdb" should have 1 documents
    Then MyMongoAgent should find document in collection "users" in database "testdb" matching "{\"name\":\"John Doe\"}"
    Then MyMongoAgent disconnect from MongoDB

  Scenario: Insert multiple documents and count
    Given MyMongoAgent has connected to MongoDB
    Then MyMongoAgent inserts document "{\"name\":\"Alice\",\"age\":25}" into collection "employees" in database "testdb"
    Then MyMongoAgent inserts document "{\"name\":\"Bob\",\"age\":35}" into collection "employees" in database "testdb"
    Then MyMongoAgent inserts document "{\"name\":\"Charlie\",\"age\":28}" into collection "employees" in database "testdb"
    Then MyMongoAgent collection "employees" in database "testdb" should have 3 documents
    Then MyMongoAgent disconnect from MongoDB

  Scenario: Update document
    Given MyMongoAgent has connected to MongoDB
    Then MyMongoAgent inserts document "{\"name\":\"Alice\",\"age\":25}" into collection "users" in database "testdb"
    When MyMongoAgent updates document in collection "users" in database "testdb" matching "{\"name\":\"Alice\"}" with "{\"$set\":{\"age\":26}}"
    Then MyMongoAgent should have modified 1 documents
    Then MyMongoAgent should find document in collection "users" in database "testdb" matching "{\"name\":\"Alice\"}"
    Then MyMongoAgent deletes document from collection "users" in database "testdb" matching "{\"name\":\"Alice\"}"
    Then MyMongoAgent disconnect from MongoDB

  Scenario: Aggregation pipeline
    Given MyMongoAgent has connected to MongoDB
    Then MyMongoAgent inserts document "{\"dept\":\"Engineering\",\"salary\":8000}" into collection "salaries" in database "testdb"
    Then MyMongoAgent inserts document "{\"dept\":\"Engineering\",\"salary\":9000}" into collection "salaries" in database "testdb"
    Then MyMongoAgent inserts document "{\"dept\":\"Sales\",\"salary\":7000}" into collection "salaries" in database "testdb"
    When MyMongoAgent performs aggregation on collection "salaries" in database "testdb" with pipeline:
      """
      {"pipeline":[{"$group":{"_id":"$dept","total":{"$sum":"$salary"}}}]}
      """
    Then MyMongoAgent aggregation result should have 2 documents
    Then MyMongoAgent disconnect from MongoDB

  Scenario: Sorted find
    Given MyMongoAgent has connected to MongoDB
    Then MyMongoAgent inserts document "{\"name\":\"Charlie\",\"score\":85}" into collection "scores" in database "testdb"
    Then MyMongoAgent inserts document "{\"name\":\"Alice\",\"score\":95}" into collection "scores" in database "testdb"
    Then MyMongoAgent inserts document "{\"name\":\"Bob\",\"score\":88}" into collection "scores" in database "testdb"
    When MyMongoAgent finds documents in collection "scores" in database "testdb" matching "{}" sorted by "{\"score\":-1}"
    Then MyMongoAgent find result should have 3 documents
    Then MyMongoAgent disconnect from MongoDB
