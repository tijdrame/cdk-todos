package com.todo;

import software.amazon.awscdk.CfnOutput;
import software.amazon.awscdk.services.apigateway.*;
import software.amazon.awscdk.services.lambda.Runtime;
import software.amazon.awscdk.Duration;
import software.amazon.awscdk.RemovalPolicy;
import software.amazon.awscdk.Stack;
import software.amazon.awscdk.services.dynamodb.Attribute;
import software.amazon.awscdk.services.dynamodb.AttributeType;
import software.amazon.awscdk.services.dynamodb.BillingMode;
import software.amazon.awscdk.services.dynamodb.Table;
import software.amazon.awscdk.services.lambda.Code;
import software.amazon.awscdk.services.lambda.Function;
import software.amazon.awscdk.services.logs.RetentionDays;
import software.constructs.Construct;

import java.util.HashMap;
import java.util.Map;

public class TodoStack extends Stack {
    public TodoStack(final Construct scope, final String id) {
        super(scope, id);

        // 1. DynamoDB - PAY_PER_REQUEST = gratuit en dev
        Table table = Table.Builder.create(this, "TodosTable")
                .tableName("Todos")
                .partitionKey(Attribute.builder()
                        .name("id")
                        .type(AttributeType.STRING).build())
                .billingMode(BillingMode.PAY_PER_REQUEST)
                .removalPolicy(RemovalPolicy.DESTROY)
                .build();

        Map<String,String> env = new HashMap<>();
        env.put("TABLE_NAME", table.getTableName());

        // 2. Lambdas - Java 21, 512MB pour éviter cold start
        Function createFn = Function.Builder.create(this, "CreateTodoFn")
                .runtime(Runtime.JAVA_25)
                .code(Code.fromAsset("../lambda/target/lambda-1.0.jar"))
                .handler("com.todo.handler.CreateTodoHandler::handleRequest")
                .memorySize(512)
                .timeout(Duration.seconds(15))
                .environment(env)
                .logRetention(RetentionDays.ONE_WEEK)
                .build();

        Function listFn = Function.Builder.create(this, "ListTodosFn")
                .runtime(Runtime.JAVA_25)
                .code(Code.fromAsset("../lambda/target/lambda-1.0.jar"))
                .handler("com.todo.handler.ListTodosHandler::handleRequest")
                .memorySize(512)
                .timeout(Duration.seconds(15))
                .environment(env)
                .build();

        Function deleteFn = Function.Builder.create(this, "DeleteTodoFn")
                .runtime(Runtime.JAVA_25)
                .code(Code.fromAsset("../lambda/target/lambda-1.0.jar"))
                .handler("com.todo.handler.DeleteTodoHandler::handleRequest")
                .memorySize(512)
                .timeout(Duration.seconds(15))
                .environment(env)
                .build();

        Function updateFn = Function.Builder.create(this, "UpdateTodoFn")
                .runtime(Runtime.JAVA_25)
                .code(Code.fromAsset("../lambda/target/lambda-1.0.jar"))
                .handler("com.todo.handler.UpdateTodoHandler::handleRequest")
                .memorySize(512)
                .timeout(Duration.seconds(15))
                .environment(env)
                .build();

        Function getFn = Function.Builder.create(this, "GetTodoFn")
                .runtime(Runtime.JAVA_25)
                .code(Code.fromAsset("../lambda/target/lambda-1.0.jar"))
                .handler("com.todo.handler.GetTodoHandler::handleRequest")
                .memorySize(512)
                .timeout(Duration.seconds(15))
                .environment(env)
                .build();

        // 3. Permissions - CDK gère l'IAM pour toi
        table.grantReadWriteData(createFn);
        table.grantReadData(listFn);
        table.grantReadWriteData(deleteFn);
        table.grantReadWriteData(updateFn);
        table.grantReadData(getFn);

        // 4. API Gateway
        RestApi api = RestApi.Builder.create(this, "TodosApi")
                .restApiName("TodosApi")
                .defaultCorsPreflightOptions(CorsOptions.builder()
                        .allowOrigins(Cors.ALL_ORIGINS)
                        .allowMethods(Cors.ALL_METHODS).build())
                .build();

        Resource todos = api.getRoot().addResource("todos");
        Resource todoById = todos.addResource("{id}");

        todos.addMethod("POST", new LambdaIntegration(createFn));
        todos.addMethod("GET", new LambdaIntegration(listFn));

        todoById.addMethod("GET", new LambdaIntegration(getFn));
        todoById.addMethod("DELETE", new LambdaIntegration(deleteFn));
        todoById.addMethod("PUT", new LambdaIntegration(updateFn));
        //todos.addResource("{id}").addMethod("DELETE", new LambdaIntegration(deleteFn));

        CfnOutput.Builder.create(this, "ApiUrl")
                .value(api.getUrl()).build();
    }
}
