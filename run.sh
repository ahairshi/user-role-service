#!/bin/bash

# User Role Service Build and Run Script

echo "🚀 User Role Service"
echo "==================="

# Function to check if command exists
command_exists() {
    command -v "$1" >/dev/null 2>&1
}

# Check prerequisites
echo "Checking prerequisites..."

if ! command_exists java; then
    echo "❌ Java is not installed. Please install Java 17 or higher."
    exit 1
fi

JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | cut -d. -f1)
if [ "$JAVA_VERSION" -lt 17 ]; then
    echo "❌ Java 17 or higher is required. Found Java $JAVA_VERSION"
    exit 1
fi

if ! command_exists mvn; then
    echo "❌ Maven is not installed. Please install Maven 3.6 or higher."
    exit 1
fi

echo "✅ Java $(java -version 2>&1 | head -1 | cut -d'"' -f2) found"
echo "✅ Maven $(mvn -version 2>&1 | head -1 | awk '{print $3}') found"

# Build the application
echo ""
echo "Building application..."
mvn clean compile

if [ $? -ne 0 ]; then
    echo "❌ Build failed"
    exit 1
fi

echo "✅ Build successful"

# Check Redis availability
echo ""
echo "Checking Redis availability..."
if command_exists redis-cli && redis-cli ping >/dev/null 2>&1; then
    echo "✅ Redis is available"
    REDIS_PROFILE=""
else
    echo "⚠️  Redis is not available, running in fallback mode"
    REDIS_PROFILE="-Dspring.profiles.active=no-redis"
fi

# Run the application
echo ""
echo "Starting User Role Service..."
echo "Application will be available at: http://localhost:8080"
echo "API documentation: http://localhost:8080/api/v1/user-roles"
echo ""
echo "Press Ctrl+C to stop the application"
echo ""

mvn spring-boot:run $REDIS_PROFILE