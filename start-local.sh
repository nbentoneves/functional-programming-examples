#!/bin/bash

# Local Development Setup Script with LocalStack S3
echo "🚀 Starting LocalStack S3 environment..."

# Load .env file if it exists
if [ -f .env ]; then
    echo "📄 Loading environment variables from .env file..."
    # Export variables from .env file
    while IFS='=' read -r key value; do
        # Skip comments and empty lines
        if [[ ! $key =~ ^#.* ]] && [[ -n $key ]]; then
            # Remove any quotes and whitespace
            value=$(echo "$value" | sed -e 's/^"//' -e 's/"$//' -e "s/^'//" -e "s/'$//" | xargs)
            export "$key"="$value"
        fi
    done < .env
    echo "✅ Environment variables loaded from .env"
fi

# Check if Docker is running
if ! docker info > /dev/null 2>&1; then
    echo "❌ Docker is not running. Please start Docker and try again."
    exit 1
fi

echo "✅ Docker is running"

# Note: S3 is in the free tier, no auth token required
if [ -n "$LOCALSTACK_AUTH_TOKEN" ]; then
    echo "✅ LocalStack Pro auth token configured (${LOCALSTACK_AUTH_TOKEN:0:10}...)"
else
    echo "ℹ️  No LocalStack Pro token set (not required for S3)"
fi

# Start LocalStack
echo "📦 Starting LocalStack with S3..."
docker-compose up -d

# Wait for LocalStack to be ready
echo "⏳ Waiting for LocalStack to be ready..."
sleep 5

until curl -s http://localhost:4566/_localstack/health > /dev/null 2>&1; do
    echo "Waiting for LocalStack..."
    sleep 2
done

echo "✅ LocalStack is ready!"

# Display service information
echo ""
echo "🎉 LocalStack S3 is up and running!"
echo ""
echo "📊 Service Information:"
echo "  LocalStack Gateway: http://localhost:4566"
echo "  S3 Endpoint:        http://localhost:4566"
echo ""
echo "🗄️  S3 Configuration:"
echo "  Bucket Name:  persons-bucket"
echo "  File Key:     persons.json"
echo ""
echo "🏃 Next steps:"
echo "  1. Run: ./gradlew bootRun"
echo "  2. Test API: curl http://localhost:8080/api/persons"
echo "  3. View S3 file: awslocal s3 cp s3://persons-bucket/persons.json -"
echo ""

