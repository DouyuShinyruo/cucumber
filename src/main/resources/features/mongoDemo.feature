Feature: MongoDB Agent Demo

  Scenario: Insert and query documents in MongoDB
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

  Scenario: Delete document from MongoDB
    Given MyMongoAgent has connected to MongoDB
    Then MyMongoAgent inserts document "{\"product\":\"Laptop\",\"price\":999}" into collection "products" in database "testdb"
    Then MyMongoAgent collection "products" in database "testdb" should have 1 documents
    Then MyMongoAgent deletes document from collection "products" in database "testdb" matching "{\"product\":\"Laptop\"}"
    Then MyMongoAgent collection "products" in database "testdb" should have 0 documents
    Then MyMongoAgent disconnect from MongoDB
