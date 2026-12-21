package com.todo.handler;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.PutItemRequest;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.todo.model.Todo;
import java.util.*;

public class CreateTodoHandler implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {

    private final DynamoDbClient db = DynamoDbClient.create();
    private final ObjectMapper mapper = new ObjectMapper();
    private final String table = System.getenv("TABLE_NAME");

    @Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent input, Context context) {
        try {
            Todo todo = mapper.readValue(input.getBody(), Todo.class);
            todo.id = UUID.randomUUID().toString();
            todo.createdAt = java.time.Instant.now().toString();

            Map<String, AttributeValue> item = new HashMap<>();
            item.put("id", AttributeValue.builder().s(todo.id).build());
            item.put("title", AttributeValue.builder().s(todo.title).build());
            item.put("completed", AttributeValue.builder().bool(false).build());
            item.put("createdAt", AttributeValue.builder().s(todo.createdAt).build());

            db.putItem(PutItemRequest.builder().tableName(table).item(item).build());

            return new APIGatewayProxyResponseEvent()
                .withStatusCode(201)
                .withBody(mapper.writeValueAsString(todo));
        } catch (Exception e) {
            return new APIGatewayProxyResponseEvent().withStatusCode(500).withBody(e.getMessage());
        }
    }
}