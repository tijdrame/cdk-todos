# Todo API - Serverless CRUD on AWS

A fully serverless REST API built with **Java 25, AWS Lambda, API Gateway, DynamoDB, and AWS CDK (Java)**.

No servers to manage, infrastructure defined as code, and a complete CRUD implementation following REST best practices.

![Java](https://img.shields.io/badge/Java-25-orange)
![AWS Lambda](https://img.shields.io/badge/AWS-Lambda-yellow)
![AWS CDK](https://img.shields.io/badge/AWS-CDK-blue)
![DynamoDB](https://img.shields.io/badge/Amazon-DynamoDB-blueviolet)

## Architecture

```
Client (Postman / curl / Frontend)
        |
        v
 Amazon API Gateway (REST)
        |
        +-- POST   /todos       -> CreateTodoHandler
        +-- GET    /todos       -> ListTodosHandler
        +-- GET    /todos/{id}  -> GetTodoHandler
        +-- PUT    /todos/{id}  -> UpdateTodoHandler
        +-- DELETE /todos/{id}  -> DeleteTodoHandler
        |
        v
   AWS Lambda (Java 25)
        |
        v
   Amazon DynamoDB
```

All infrastructure is provisioned with AWS CDK in Java. One command deploys the API, the 5 Lambda functions, the DynamoDB table, and all IAM permissions.

## Tech Stack

- **Language:** Java 25
- **Compute:** AWS Lambda
- **API:** Amazon API Gateway (REST, Lambda Proxy Integration)
- **Database:** Amazon DynamoDB (on-demand, partition key: `id`)
- **IaC:** AWS CDK v2 (Java)
- **Build:** Maven
- **JSON:** Jackson
- **AWS SDK:** AWS SDK for Java v2

## API Endpoints

| Method | Endpoint | Description | Status Codes |
| --- | --- | --- | --- |
| POST | `/todos` | Create a new todo | 201, 400, 500 |
| GET | `/todos` | List all todos | 200, 500 |
| GET | `/todos/{id}` | Get a todo by id | 200, 404, 500 |
| PUT | `/todos/{id}` | Update a todo | 200, 400, 500 |
| DELETE | `/todos/{id}` | Delete a todo | 200, 500 |

### Data Model

```json
{
  "id": "60cef276-5806-42ab-aefd-2e4b8975a110",
  "title": "My first task",
  "completed": true,
  "createdAt": "2026-12-20T15:30:00Z"
}
```

## Examples

Base URL: `https://YOUR-API.execute-api.ca-central-1.amazonaws.com/prod`

**Create a todo**
```bash
curl -X POST https://YOUR-API/prod/todos \
  -H "Content-Type: application/json" \
  -d '{"title":"Learn AWS CDK"}'
```

**List todos**
```bash
curl https://YOUR-API/prod/todos
```

**Get one todo**
```bash
curl https://YOUR-API/prod/todos/60cef276-5806-42ab-aefd-2e4b8975a110
```

**Update a todo**
```bash
curl -X PUT https://YOUR-API/prod/todos/60cef276-5806-42ab-aefd-2e4b8975a110 \
  -H "Content-Type: application/json" \
  -d '{"title":"Learn AWS CDK","completed":true}'
```

**Delete a todo**
```bash
curl -X DELETE https://YOUR-API/prod/todos/60cef276-5806-42ab-aefd-2e4b8975a110
```

## Project Structure

```
.
├── todo/
│   └── src/main/java/com/todo/
│       ├── TodoApp.java
│       └── TodoStack.java       # All AWS infrastructure
├── lambda/
│   └── src/main/java/com/todo/
│       ├── handler/
│       │   ├── CreateTodoHandler.java
│       │   ├── ListTodosHandler.java
│       │   ├── GetTodoHandler.java
│       │   ├── UpdateTodoHandler.java
│       │   └── DeleteTodoHandler.java
│       └── model/
│           └── Todo.java
└── README.md
```

## Getting Started

### Prerequisites

- Java 25
- Maven 3.9+
- AWS CLI configured (`aws configure`)
- AWS CDK CLI (`npm install -g aws-cdk`)

### Deploy

```bash
# 1. Build the Lambda jar
cd lambda
mvn package

# 2. Deploy the infrastructure
cd ../todo
cdk bootstrap   # only the first time
cdk deploy
```

CDK will output your API URL:
```
TodoStack.ApiUrl = https://xxxx.execute-api.ca-central-1.amazonaws.com/prod/
```

### Destroy

To avoid any AWS costs:
```bash
cd todo
cdk destroy
```

## Key Concepts Demonstrated

- Infrastructure as Code with CDK in Java, no YAML or console clicking
- One Lambda function per endpoint (single responsibility)
- Least-privilege IAM with `grantReadData` / `grantReadWriteData`
- Lambda Proxy Integration and path parameters (`/todos/{id}`)
- Proper HTTP status codes, including 404 handling
- Environment variables to pass the DynamoDB table name to Lambda
- Handling DynamoDB reserved keywords with expression attribute names

## Roadmap

- [ ] Input validation (empty title, missing fields)
- [ ] CORS configuration for a frontend
- [ ] Authentication with Amazon Cognito
- [ ] Unit tests with JUnit and Mockito
- [ ] CI/CD with GitHub Actions

## Author

Built as a learning project to practice serverless development on AWS with Java.

## License

MIT