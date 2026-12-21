package com.todo.handler;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.UpdateItemRequest;
import software.amazon.awssdk.services.dynamodb.model.UpdateItemResponse;
import software.amazon.awssdk.services.dynamodb.model.ReturnValue;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.todo.model.Todo;

import java.util.HashMap;
import java.util.Map;

public class UpdateTodoHandler implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {

    private final DynamoDbClient db = DynamoDbClient.create();
    private final ObjectMapper mapper = new ObjectMapper();
    private final String table = System.getenv("TABLE_NAME");

    @Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent input, Context context) {
        try {
            String id = input.getPathParameters().get("id");
            Todo updated = mapper.readValue(input.getBody(), Todo.class);

            Map<String, AttributeValue> key = new HashMap<>();
            key.put("id", AttributeValue.builder().s(id).build());

            // On ne met à jour que title et completed
            Map<String, AttributeValue> values = new HashMap<>();
            values.put(":title", AttributeValue.builder().s(updated.title).build());
            values.put(":completed", AttributeValue.builder().bool(updated.completed).build());

            Map<String, String> names = new HashMap<>();
            names.put("#t", "title"); // title est un mot réservé DynamoDB

            UpdateItemResponse response = db.updateItem(UpdateItemRequest.builder()
                    .tableName(table)
                    .key(key)
                    .updateExpression("SET #t = :title, completed = :completed")
                    .expressionAttributeNames(names)
                    .expressionAttributeValues(values)
                    .returnValues(ReturnValue.ALL_NEW) // Renvoie l'objet modifié
                    .build());

            Map<String, AttributeValue> item = response.attributes();
            Todo result = new Todo();
            result.id = item.get("id").s();
            result.title = item.get("title").s();
            result.completed = item.get("completed").bool();
            result.createdAt = item.get("createdAt").s();

            Map<String, String> headers = new HashMap<>();
            headers.put("Content-Type", "application/json");
            headers.put("Access-Control-Allow-Origin", "*");

            return new APIGatewayProxyResponseEvent()
                    .withStatusCode(200)
                    .withHeaders(headers)
                    .withBody(mapper.writeValueAsString(result));

        } catch (Exception e) {
            e.printStackTrace();
            return new APIGatewayProxyResponseEvent()
                    .withStatusCode(500)
                    .withBody("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }
}
