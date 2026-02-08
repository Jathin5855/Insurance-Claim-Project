# API Documentation

Complete REST API documentation for the Insurance Claims Processing Agent.

## Base URL

```
http://localhost:8080/api/claims
```

## Endpoints

### 1. Health Check

Check if the service is running.

**Endpoint:** `GET /health`

**Request:**
```bash
curl http://localhost:8080/api/claims/health
```

**Response:**
```
Status: 200 OK
Body: Claims Processing Service is running
```

---

### 2. Process Claim (File Upload)

Upload and process a FNOL document.

**Endpoint:** `POST /process`

**Content-Type:** `multipart/form-data`

**Request Parameters:**
- `file` (required): The FNOL document (PDF or TXT format)

**cURL Example:**
```bash
curl -X POST http://localhost:8080/api/claims/process \
  -F "file=@/path/to/claim_document.txt" \
  -H "Accept: application/json"
```

**Success Response:**

Status: `200 OK`

```json
{
  "extractedFields": {
    "policyNumber": "AUTO-2024-001234",
    "policyholderName": "Sarah Michelle Johnson",
    "effectiveDates": null,
    "dateOfLoss": "01/10/2024",
    "timeOfLoss": "10:45 AM",
    "locationOfLoss": "1500 NW Market Street",
    "descriptionOfAccident": "I was driving northbound on NW Market Street...",
    "claimantName": null,
    "driverName": "Sarah Michelle Johnson",
    "contactDetails": {
      "phone": "(503) 555-0123",
      "email": "sarah.johnson@email.com"
    },
    "assetType": "Automobile",
    "vehicleVin": "1HGCV1F30MA123456",
    "vehicleMakeModel": "2024",
    "estimatedDamage": 8500.0,
    "claimType": "injury",
    "attachments": [
      "photos",
      "police_report",
      "estimate"
    ],
    "initialEstimate": 8500.0
  },
  "missingFields": [],
  "recommendedRoute": "Specialist Queue",
  "reasoning": "Claim involves personal injury requiring specialist review"
}
```

**Error Response:**

Status: `400 Bad Request` or `500 Internal Server Error`

```json
{
  "extractedFields": null,
  "missingFields": [],
  "recommendedRoute": "Manual Review",
  "reasoning": "Error processing document: [error message]"
}
```

---

### 3. Process Claim (File Path)

Process a document already on the server (useful for internal systems).

**Endpoint:** `POST /process-path`

**Request Parameters:**
- `filePath` (required): Absolute path to the document on server

**cURL Example:**
```bash
curl -X POST "http://localhost:8080/api/claims/process-path?filePath=/tmp/claim.txt"
```

**Response:** Same format as the file upload endpoint

---

## Response Model

### ClaimProcessingResult

| Field | Type | Description |
|-------|------|-------------|
| `extractedFields` | ClaimData | All extracted field data |
| `missingFields` | String[] | List of missing mandatory fields |
| `recommendedRoute` | String | Routing decision |
| `reasoning` | String | Explanation for routing |

### ClaimData Fields

| Field | Type | Description |
|-------|------|-------------|
| `policyNumber` | String | Insurance policy number |
| `policyholderName` | String | Name of insured person |
| `effectiveDates` | String | Policy effective dates |
| `dateOfLoss` | String | Date of incident |
| `timeOfLoss` | String | Time of incident |
| `locationOfLoss` | String | Location where incident occurred |
| `descriptionOfAccident` | String | Detailed description |
| `claimantName` | String | Name of claimant |
| `driverName` | String | Name of driver |
| `contactDetails` | Map<String,String> | Phone and email |
| `assetType` | String | Type of asset (e.g., "Automobile") |
| `vehicleVin` | String | Vehicle identification number |
| `vehicleMakeModel` | String | Vehicle make, model, year |
| `estimatedDamage` | Double | Estimated damage amount |
| `claimType` | String | Type of claim |
| `attachments` | String[] | List of attachments |
| `initialEstimate` | Double | Initial estimate amount |

### Routing Decisions

| Route | Condition | Description |
|-------|-----------|-------------|
| `Fast-Track` | Damage < $25,000 | Expedited processing |
| `Standard Processing` | Damage ≥ $25,000 | Normal workflow |
| `Manual Review` | Missing fields | Human review required |
| `Investigation Queue` | Fraud keywords | Requires investigation |
| `Specialist Queue` | Injury claims | Specialist handling |

---

## Example Requests

### Example 1: Fast-Track Claim

**Request:**
```bash
curl -X POST http://localhost:8080/api/claims/process \
  -F "file=@claim_low_value.txt"
```

**Document Content:**
```
POLICY NUMBER: AUTO-123456
NAME OF INSURED: John Doe
DATE OF LOSS: 01/15/2024
LOCATION OF LOSS: 123 Main St
DESCRIPTION OF ACCIDENT: Minor fender bender
ESTIMATE AMOUNT: $2,500.00
```

**Response:**
```json
{
  "recommendedRoute": "Fast-Track",
  "reasoning": "Estimated damage $2,500.00 is below fast-track threshold of $25,000.00"
}
```

---

### Example 2: Fraud Detection

**Document Content:**
```
DESCRIPTION OF ACCIDENT: The accident seems staged and 
the damage pattern is inconsistent with the reported story.
```

**Response:**
```json
{
  "recommendedRoute": "Investigation Queue",
  "reasoning": "Fraud indicators detected: staged, inconsistent"
}
```

---

### Example 3: Injury Claim

**Document Content:**
```
DESCRIPTION OF ACCIDENT: Collision resulted in driver injury.
Patient transported to hospital.
```

**Response:**
```json
{
  "recommendedRoute": "Specialist Queue",
  "reasoning": "Claim involves personal injury requiring specialist review"
}
```

---

### Example 4: Missing Fields

**Document Content:**
```
POLICY NUMBER: AUTO-999
NAME OF INSURED: Test User
```

**Response:**
```json
{
  "missingFields": [
    "date_of_loss",
    "location_of_loss",
    "description_of_accident",
    "estimated_damage"
  ],
  "recommendedRoute": "Manual Review",
  "reasoning": "Missing mandatory fields: date_of_loss, location_of_loss, description_of_accident, estimated_damage"
}
```

---

## Integration Examples

### Java (RestTemplate)

```java
@Autowired
private RestTemplate restTemplate;

public ClaimProcessingResult processClaim(File file) {
    MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
    body.add("file", new FileSystemResource(file));
    
    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.MULTIPART_FORM_DATA);
    
    HttpEntity<MultiValueMap<String, Object>> request = 
        new HttpEntity<>(body, headers);
    
    return restTemplate.postForObject(
        "http://localhost:8080/api/claims/process",
        request,
        ClaimProcessingResult.class
    );
}
```

### JavaScript (Fetch API)

```javascript
async function processClaim(file) {
    const formData = new FormData();
    formData.append('file', file);
    
    const response = await fetch('http://localhost:8080/api/claims/process', {
        method: 'POST',
        body: formData
    });
    
    return await response.json();
}
```

### Python (Requests)

```python
import requests

def process_claim(file_path):
    url = 'http://localhost:8080/api/claims/process'
    
    with open(file_path, 'rb') as f:
        files = {'file': f}
        response = requests.post(url, files=files)
    
    return response.json()
```

---

## Error Handling

### HTTP Status Codes

| Code | Description |
|------|-------------|
| 200 | Success - claim processed |
| 400 | Bad Request - invalid input |
| 500 | Internal Server Error - processing failed |

### Error Response Format

```json
{
  "extractedFields": null,
  "missingFields": [],
  "recommendedRoute": "Manual Review",
  "reasoning": "Error processing document: [detailed error message]"
}
```

---

## Rate Limiting

Currently no rate limiting is implemented. For production:
- Consider adding Spring Security
- Implement rate limiting per IP/user
- Add authentication/authorization

---

## Testing the API

### Using Postman

1. Create new POST request
2. URL: `http://localhost:8080/api/claims/process`
3. Body → form-data
4. Key: `file` (type: File)
5. Select your document
6. Send

### Using Swagger (Optional)

Add SpringDoc OpenAPI dependency for interactive API docs:

```xml
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.2.0</version>
</dependency>
```

Access at: `http://localhost:8080/swagger-ui.html`

---

## Performance Considerations

- **Concurrent Processing**: Spring Boot handles multiple requests concurrently
- **File Size Limit**: 10 MB max (configurable in `application.properties`)
- **Processing Time**: Typically < 1 second per document
- **Memory Usage**: ~100-200 MB base + uploaded file size

---

## Security Recommendations

For production deployment:

1. **HTTPS**: Use SSL/TLS certificates
2. **Authentication**: Add Spring Security with JWT
3. **File Validation**: Validate file types and contents
4. **Input Sanitization**: Prevent injection attacks
5. **Rate Limiting**: Prevent abuse
6. **CORS**: Configure allowed origins

---

## Monitoring & Logging

Access logs via:
```bash
# Application logs
tail -f logs/spring-boot.log

# Or via console output when running
mvn spring-boot:run
```

Log levels configurable in `application.properties`:
```properties
logging.level.com.synapx.claims=DEBUG
```

---

For additional support, see the main README.md or examine the source code.
