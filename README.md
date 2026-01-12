# Functional Programming Examples with Spring Boot & LocalStack S3

A Java 21 Spring Boot project showcasing functional programming with Person entities, featuring REST API endpoints and LocalStack S3 for JSON-based storage.

## Features
- ✅ Spring Boot REST API with CRUD operations
- ✅ LocalStack S3 - Store persons as JSON in S3 bucket
- ✅ No database required - simple JSON file storage
- ✅ Docker Compose for local development
- ✅ Functional programming patterns (predicates, filters, streams)
- ✅ Unit tests with JUnit 5
- ✅ AWS S3 ready for production deployment

## Prerequisites
- JDK 21
- Docker and Docker Compose
- (Optional) AWS CLI for testing S3 operations

## Quick Start

### 1. Start LocalStack S3
```bash
./start-local.sh
```

### 2. Run the Application
```bash
./gradlew bootRun
```

### 3. Test the API
```bash
# Get all persons
curl http://localhost:8080/api/persons

# Create a person
curl -X POST http://localhost:8080/api/persons \
  -H "Content-Type: application/json" \
  -d '{"name":"Alice","age":28,"tags":["developer"]}'

# Get by ID
curl http://localhost:8080/api/persons/1

# Update
curl -X PUT http://localhost:8080/api/persons/1 \
  -H "Content-Type: application/json" \
  -d '{"name":"Updated","age":29,"tags":["senior"]}'

# Delete
curl -X DELETE http://localhost:8080/api/persons/1

# Get adults only
curl http://localhost:8080/api/persons/adults

# Search by name
curl "http://localhost:8080/api/persons/search?name=John"
```

## S3 Storage Details

### Configuration
- **Bucket Name:** `persons-bucket`
- **File Key:** `persons.json`
- **Endpoint:** `http://localhost:4566` (LocalStack)

### View the JSON File
```bash
# Using AWS CLI with LocalStack
awslocal s3 cp s3://persons-bucket/persons.json -

# Or using curl
curl http://localhost:4566/persons-bucket/persons.json
```

### Sample JSON Structure
```json
[
  {
    "id": 1,
    "name": "John",
    "age": 25,
    "tags": ["developer", "java"]
  },
  {
    "id": 2,
    "name": "Maria",
    "age": 30,
    "tags": ["tester", "qa"]
  }
]
```

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/persons` | Get all persons |
| GET | `/api/persons/{id}` | Get person by ID |
| POST | `/api/persons` | Create new person |
| PUT | `/api/persons/{id}` | Update person |
| DELETE | `/api/persons/{id}` | Delete person |
| GET | `/api/persons/adults` | Get adults only (age >= 18) |
| GET | `/api/persons/search?name={name}` | Search by name |

## Project Structure

```
src/main/java/demo/fp/
├── Person.java              # Immutable record (DTO)
├── PersonS3Repository.java  # S3-based repository
├── PersonService.java       # Business logic
├── PersonController.java    # REST API endpoints
├── S3Config.java           # AWS S3 configuration
├── FilterUtils.java         # Functional programming utilities
└── DemoApplication.java     # Spring Boot main

src/main/resources/
└── application.properties   # S3 and LocalStack configuration

docker-compose.yml          # LocalStack S3 setup
start-local.sh              # Helper script
```

## How It Works

### Data Storage
Instead of using a database, persons are stored as a JSON array in an S3 bucket:
1. All persons are loaded from `persons.json` when needed
2. Operations (create, update, delete) modify the in-memory list
3. The entire list is written back to S3 as JSON
4. Automatic ID generation using AtomicLong

### Benefits
- ✅ **Simple** - No database schemas or migrations
- ✅ **Portable** - JSON file can be easily backed up or moved
- ✅ **Human-readable** - View and edit persons.json directly
- ✅ **Cost-effective** - S3 is cheaper than RDS for small datasets
- ✅ **Serverless-ready** - Perfect for AWS Lambda functions

### Considerations
- ⚠️ **Concurrency** - Not suitable for high-concurrency scenarios
- ⚠️ **Scale** - Best for small to medium datasets (<1000 records)
- ⚠️ **Transactions** - No ACID guarantees
- ⚠️ **Queries** - Limited query capabilities (in-memory filtering)

## Docker Commands

```bash
# Start LocalStack S3
docker-compose up -d

# Stop LocalStack
docker-compose down

# View logs
docker-compose logs -f localstack

# Clean everything (including data)
docker-compose down -v

# Restart
docker-compose restart
```

## Development

### Run Tests
```bash
./gradlew test
```

### Build
```bash
./gradlew clean build
```

## S3 Operations

### Using AWS CLI (LocalStack)
```bash
# List buckets
awslocal s3 ls

# List objects in bucket
awslocal s3 ls s3://persons-bucket/

# Download the JSON file
awslocal s3 cp s3://persons-bucket/persons.json ./persons.json

# View file content
awslocal s3 cp s3://persons-bucket/persons.json -

# Upload a modified file
awslocal s3 cp ./persons.json s3://persons-bucket/persons.json
```

### Using curl (Direct)
```bash
# Get the JSON file
curl http://localhost:4566/persons-bucket/persons.json

# Pretty print with jq
curl -s http://localhost:4566/persons-bucket/persons.json | jq .
```

## Troubleshooting

### Port Already in Use
```bash
# Check port 4566 (LocalStack)
lsof -i :4566
kill -9 <PID>

# Check port 8080 (application)
lsof -i :8080
kill -9 <PID>
```

### S3 Bucket Issues
```bash
# Check LocalStack is running
docker-compose ps

# Check LocalStack health
curl http://localhost:4566/_localstack/health

# Check if bucket exists
awslocal s3 ls

# Create bucket manually if needed
awslocal s3 mb s3://persons-bucket
```

### Cannot Connect to LocalStack
```bash
# Restart LocalStack
docker-compose restart

# Or recreate from scratch
docker-compose down -v
./start-local.sh
```

### Application Won't Start
1. Ensure LocalStack is running: `docker-compose ps`
2. Check LocalStack health: `curl http://localhost:4566/_localstack/health`
3. Check application logs for S3 connection errors
4. Verify port 4566 is accessible

## AWS S3 Production Deployment

When ready to deploy to AWS S3:

1. Create an S3 bucket in AWS Console or via CLI:
```bash
aws s3 mb s3://your-production-bucket
```

2. Update `application.properties`:
```properties
aws.s3.endpoint=https://s3.amazonaws.com
aws.s3.region=us-east-1
aws.s3.bucket.name=your-production-bucket
aws.s3.file.key=persons.json
```

3. Configure AWS credentials:
```bash
export AWS_ACCESS_KEY_ID=your-key
export AWS_SECRET_ACCESS_KEY=your-secret
```

4. Deploy your application to:
   - AWS Lambda + API Gateway (serverless)
   - AWS Elastic Beanstalk
   - AWS ECS/Fargate
   - AWS EC2

## Technologies

- **Java 21** - Modern Java with records
- **Spring Boot 3.2.2** - Application framework
- **AWS S3 SDK** - S3 client library
- **LocalStack** - AWS service emulation (free tier)
- **Docker** - Containerization
- **Gradle** - Build tool
- **Jackson** - JSON serialization

## License
MIT

