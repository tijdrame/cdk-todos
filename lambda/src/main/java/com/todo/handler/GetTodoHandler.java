package com.todo.handler;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.GetItemRequest;
import software.amazon.awssdk.services.dynamodb.model.GetItemResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.todo.model.Todo;

import java.util.HashMap;
import java.util.Map;

public class GetTodoHandler implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {

    private final DynamoDbClient db = DynamoDbClient.create();
    private final ObjectMapper mapper = new ObjectMapper();
    private final String table = System.getenv("TABLE_NAME");

    @Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent input, Context context) {
        Map<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");
        headers.put("Access-Control-Allow-Origin", "*");

        try {
            String id = input.getPathParameters().get("id");

            Map<String, AttributeValue> key = new HashMap<>();
            key.put("id", AttributeValue.builder().s(id).build());

            GetItemResponse response = db.getItem(GetItemRequest.builder()
                    .tableName(table)
                    .key(key)
                    .build());

            // Si pas trouvé -> 404 propre, pas un crash
            if (!response.hasItem()) {
                return new APIGatewayProxyResponseEvent()
                        .withStatusCode(404)
                        .withHeaders(headers)
                        .withBody("{\"error\":\"Todo not found: " + id + "\"}");
            }

            Map<String, AttributeValue> item = response.item();
            Todo todo = new Todo();
            todo.id = item.get("id").s();
            todo.title = item.get("title").s();
            todo.completed = item.get("completed").bool();
            todo.createdAt = item.get("createdAt").s();

            return new APIGatewayProxyResponseEvent()
                    .withStatusCode(200)
                    .withHeaders(headers)
                    .withBody(mapper.writeValueAsString(todo));

        } catch (Exception e) {
            e.printStackTrace();
            return new APIGatewayProxyResponseEvent()
                    .withStatusCode(500)
                    .withHeaders(headers)
                    .withBody("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }
}