# Git Setup Guide

## Issue with Xcode License

The git commands are currently blocked by the Xcode license agreement. To proceed with git operations, you need to accept the Xcode license first.

## Steps to Complete Git Setup

### 1. Accept Xcode License

Run this command in your terminal:

```bash
sudo xcodebuild -license agree
```

Or accept it interactively:

```bash
sudo xcodebuild -license
```

Then scroll through the license and type `agree` at the end.

### 2. Initialize Git Repository

After accepting the license, run these commands in the project directory:

```bash
cd /Users/ahamedirshad/user-role-service
git init
```

### 3. Configure Git (if not already done)

Set your git user information:

```bash
git config --global user.name "Your Name"
git config --global user.email "your.email@example.com"
```

### 4. Add All Files to Git

```bash
git add .
```

### 5. Create Initial Commit

```bash
git commit -m "Initial commit: User Role Service with Redis caching

Features:
- Spring Boot application with Redis caching using Jedis
- Multi-level caching (Near cache + Redis cache)
- Connection pooling with retry logic
- Comprehensive error handling and fallback strategies
- REST API endpoints for user role management
- Support for ALL_ENTITLEMENT, NPNX_ENTITLEMENT, ASDS_ENTITLEMENT
- Configurable cache TTL and connection settings
- Health monitoring and cache statistics
- Mock backend service for demonstration"
```

### 6. Optional: Add Remote Repository

If you want to push to a remote repository (GitHub, GitLab, etc.):

```bash
git remote add origin <your-repository-url>
git branch -M main
git push -u origin main
```

## Project Structure Overview

The committed project includes:

```
user-role-service/
├── src/main/java/com/example/userrole/
│   ├── config/           # Redis configuration
│   ├── controller/       # REST controllers
│   ├── dto/             # Data transfer objects
│   ├── model/           # Domain models
│   ├── service/         # Business logic services
│   └── util/            # Utility classes
├── src/main/resources/  # Configuration files
├── src/test/           # Test files
├── pom.xml             # Maven dependencies
├── README.md           # Documentation
├── run.sh              # Startup script
├── sample-requests.http # API testing examples
├── .gitignore          # Git ignore rules
└── GIT_SETUP_GUIDE.md  # This guide
```

## Verification

After completing the setup, verify that git is working:

```bash
git status
git log --oneline
```

You should see your initial commit and a clean working directory.

## Next Steps

1. **Test the Application**: Run `./run.sh` to start the service
2. **Try API Endpoints**: Use the examples in `sample-requests.http`
3. **Customize Backend**: Replace `MockUserRoleBackendService` with your actual backend
4. **Configure Redis**: Update `application.properties` with your Redis settings
5. **Add Tests**: Extend the test suite for your specific requirements

## Troubleshooting

If you still encounter issues:

1. **Check Xcode Installation**: `xcode-select --install`
2. **Verify Git Version**: `git --version`
3. **Check Command Line Tools**: `xcode-select -p`

For more help, refer to the main README.md file in the project root.