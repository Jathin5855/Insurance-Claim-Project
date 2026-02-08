# Quick Start Guide - Spring Boot Version

Get the Insurance Claims Processing Agent running in 5 minutes!

## 🚀 Prerequisites

Before you start, ensure you have:
- ✅ Java 17 or higher installed
- ✅ Maven 3.6+ installed
- ✅ A terminal/command prompt

### Check Your Environment

```bash
# Check Java version (should be 17+)
java -version

# Check Maven version
mvn -version
```

If you don't have Java 17:
- **Windows/Mac**: Download from [adoptium.net](https://adoptium.net/)
- **Linux**: `sudo apt install openjdk-17-jdk`

If you don't have Maven:
- **Windows/Mac**: Download from [maven.apache.org](https://maven.apache.org/)
- **Linux**: `sudo apt install maven`

---

## 🎯 3-Step Setup

### Step 1: Navigate to Project

```bash
cd insurance-claims-springboot
```

### Step 2: Build the Application

```bash
mvn clean install
```

This will:
- Download all dependencies
- Compile the code
- Run tests
- Create executable JAR

**Wait for:** `BUILD SUCCESS` message (takes 1-2 minutes first time)

### Step 3: Run the Application

```bash
mvn spring-boot:run
```

**Look for:**
```
Started InsuranceClaimsApplication in X.XXX seconds
```

The application is now running on `http://localhost:8080`!

---

## ✅ Verify It's Working

Open a new terminal and test:

```bash
curl http://localhost:8080/api/claims/health
```

**Expected response:**
```
Claims Processing Service is running
```

---

## 🎮 Try Your First Claim

### Option 1: Using cURL (Command Line)

```bash
curl -X POST http://localhost:8080/api/claims/process \
  -F "file=@src/test/resources/sample_documents/claim_001_standard.txt"
```

### Option 2: Using a Browser Extension

1. Install [Postman](https://www.postman.com/downloads/) or [Insomnia](https://insomnia.rest/)
2. Create POST request to `http://localhost:8080/api/claims/process`
3. Body → form-data
4. Key: `file`, Type: File
5. Select: `src/test/resources/sample_documents/claim_001_standard.txt`
6. Send!

### Expected Output

```json
{
  "extractedFields": {
    "policyNumber": "AUTO-2024-001234",
    "policyholderName": "Sarah Michelle Johnson",
    "dateOfLoss": "01/10/2024",
    "estimatedDamage": 8500.0,
    ...
  },
  "missingFields": [],
  "recommendedRoute": "Specialist Queue",
  "reasoning": "Claim involves personal injury requiring specialist review"
}
```

---

## 🧪 Run Tests

```bash
mvn test
```

**You should see:**
- 6 tests executed
- All tests passing ✅
- BUILD SUCCESS

---

## 📁 Sample Documents

Three sample documents are provided in `src/test/resources/sample_documents/`:

1. **claim_001_standard.txt** 
   - Standard injury claim
   - Expected Route: Specialist Queue

2. **claim_002_high_value.txt**
   - High-value collision ($52,000)
   - Expected Route: Specialist Queue (injury)

3. **claim_003_fraud_flag.txt**
   - Contains fraud keywords
   - Expected Route: Investigation Queue

Try processing each one!

---

## 🔍 View Logs

The application logs everything to the console. Watch for:

```
INFO  - Processing document: /path/to/document.txt
INFO  - Received file upload: claim_001_standard.txt
```

---

## 🛑 Stop the Application

Press `Ctrl+C` in the terminal where Spring Boot is running.

---

## 🎓 Next Steps

Now that it's running, explore:

1. **API Documentation** → Read `API_DOCUMENTATION.md`
2. **Code Structure** → Browse `src/main/java/com/synapx/claims/`
3. **Tests** → Check `src/test/java/com/synapx/claims/`
4. **Configuration** → See `src/main/resources/application.properties`

---

## 🐛 Troubleshooting

### Problem: Port 8080 Already in Use

**Solution 1:** Stop the other application using port 8080

**Solution 2:** Change the port in `application.properties`:
```properties
server.port=8081
```

Or run with custom port:
```bash
mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8081
```

### Problem: Maven Build Fails

**Check:**
1. Java version is 17 or higher: `java -version`
2. Maven is properly installed: `mvn -version`
3. Internet connection (Maven needs to download dependencies)

**Try:**
```bash
mvn clean install -U  # Force update dependencies
```

### Problem: Tests Fail

**Run with details:**
```bash
mvn test -X  # Shows detailed test output
```

### Problem: OutOfMemoryError

**Increase memory:**
```bash
export MAVEN_OPTS="-Xmx2g"
mvn spring-boot:run
```

---

## 💡 Pro Tips

### Run Without Tests
```bash
mvn spring-boot:run -DskipTests
```

### Run as JAR
```bash
# Build JAR
mvn package

# Run JAR
java -jar target/insurance-claims-agent-1.0.0.jar
```

### Use Different Profiles
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

### Watch Logs in Real-Time
```bash
tail -f logs/spring-boot.log
```

---

## 🎯 Quick Reference

| Command | Purpose |
|---------|---------|
| `mvn clean install` | Build project |
| `mvn spring-boot:run` | Run application |
| `mvn test` | Run tests |
| `mvn package` | Create JAR file |
| `mvn clean` | Clean build artifacts |
| `Ctrl+C` | Stop application |

---

## 📚 Useful URLs

When application is running:

- **Health Check**: http://localhost:8080/api/claims/health
- **API Endpoint**: http://localhost:8080/api/claims/process

---

## 🎪 Demo Scenario

Perfect for assessment demonstration:

1. **Start app**: `mvn spring-boot:run`
2. **Check health**: `curl http://localhost:8080/api/claims/health`
3. **Process standard claim**: Upload `claim_001_standard.txt`
4. **Show response**: Point out routing to "Specialist Queue"
5. **Process fraud claim**: Upload `claim_003_fraud_flag.txt`
6. **Show detection**: Point out "Investigation Queue" routing
7. **Run tests**: `mvn test` → Show all passing
8. **Show code**: Walk through `ClaimsProcessingService.java`

---

## ✨ You're Ready!

The application is:
- ✅ Built and running
- ✅ Responding to API calls
- ✅ Processing claims correctly
- ✅ Ready for your assessment

**Questions?** Check the main README.md or API_DOCUMENTATION.md

**Happy Processing! 🎉**
