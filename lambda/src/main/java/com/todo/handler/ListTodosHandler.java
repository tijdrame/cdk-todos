package com.todo.handler;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.ScanRequest;
import software.amazon.awssdk.services.dynamodb.model.ScanResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.todo.model.Todo;

import java.util.*;

public class ListTodosHandler implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {

    private final DynamoDbClient db = DynamoDbClient.create();
    private final ObjectMapper mapper = new ObjectMapper();
    private final String table = System.getenv("TABLE_NAME");

    @Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent input, Context context) {
        try {
            ScanResponse response = db.scan(ScanRequest.builder()
                    .tableName(table)
                    .build());

            List<Todo> todos = new ArrayList<>();
            for (Map<String, AttributeValue> item : response.items()) {
                Todo todo = new Todo();
                todo.id = item.get("id").s();
                todo.title = item.get("title").s();
                // Attention : si le champ n'existe pas, ça crash. On vérifie.
                if (item.containsKey("completed")) {
                    todo.completed = item.get("completed").bool();
                }
                if (item.containsKey("createdAt")) {
                    todo.createdAt = item.get("createdAt").s();
                }
                todos.add(todo);
            }

            // Tri par date, le plus récent en premier
            todos.sort((a, b) -> b.createdAt.compareTo(a.createdAt));

            Map<String, String> headers = new HashMap<>();
            headers.put("Content-Type", "application/json");
            headers.put("Access-Control-Allow-Origin", "*");

            return new APIGatewayProxyResponseEvent()
                    .withStatusCode(200)
                    .withHeaders(headers)
                    .withBody(mapper.writeValueAsString(todos));

        } catch (Exception e) {
            e.printStackTrace();
            return new APIGatewayProxyResponseEvent()
                    .withStatusCode(500)
                    .withBody("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }
}
