# Quick Start Guide

## 🚀 Running the Application

### Step 1: Build the project
Open a terminal in the project root directory and run:
```bash
mvn clean package
```

### Step 2: Run the application
```bash
mvn spring-boot:run
```

Or run the JAR directly:
```bash
java -jar target/pwc-0.0.1-SNAPSHOT.jar
```

### Step 3: Test the endpoint

Open a new terminal and test with curl:

#### Test 1: Czech Republic to Italy
```bash
curl http://localhost:8080/routing/CZE/ITA
```

Expected output:
```json
{
  "route": ["CZE", "AUT", "ITA"]
}
```

#### Test 2: No land route (should return 400)
```bash
curl http://localhost:8080/routing/USA/AUS
```

Expected output (HTTP 400):
```json
{
  "error": "No land route found from USA to AUS"
}
```

## 📝 Using the HTTP Test File

If you're using IntelliJ IDEA or another JetBrains IDE:

1. Open `src/test/resources/test.http`
2. Click the green play button next to any request
3. View the response in the editor

## 🧪 Running Tests

Run all tests:
```bash
mvn test
```

Run specific test:
```bash
mvn test -Dtest=RoutingServiceTest
```

## 🔍 Verify the Implementation

After starting the application, try these routes:

| Origin | Destination | Expected | Description |
|--------|-------------|----------|-------------|
| CZE | ITA | ✅ Route found | Czech Republic → Italy |
| ESP | CHN | ✅ Route found | Spain → China (long route) |
| DEU | DEU | ✅ Single country | Germany → Germany |
| USA | AUS | ❌ HTTP 400 | No land connection |
| JPN | BRA | ❌ HTTP 400 | No land connection |

## ⚡ Quick Verification

Run this command to quickly verify the main endpoint:
```bash
curl http://localhost:8080/routing/CZE/ITA && echo
```

You should see the route printed to your terminal!

## 🛠️ Troubleshooting

### Issue: "JAVA_HOME not found"
Make sure Java 21 is installed and JAVA_HOME is set:
```bash
# Windows
setx JAVA_HOME "C:\Program Files\Java\jdk-21"

# Check Java version
java -version
```

### Issue: "Cannot find countries.json"
Ensure the file exists at `assignment/countries.json` relative to the project root.

### Issue: Port 8080 already in use
Change the port in `application.properties`:
```properties
server.port=8081
```

## 📚 API Documentation

See `README.md` for complete API documentation and implementation details.

## ✅ Success Indicators

When the application starts successfully, you should see:
```
INFO ... : Loading countries data...
INFO ... : Loaded 250 countries
INFO ... : Started PwcApplication in X.XXX seconds
```

Happy routing! 🗺️

