# Chunguza KYC Service

A Spring Boot backend for KYC verification integrating with MetaMap.

## Tech Stack
- Java 17
- Spring Boot 3.5.x
- Spring Data JPA
- H2 (Local) / PostgreSQL (Optional)
- Lombok
- WireMock (Testing)

## Features
- **Backend-Heavy Integration:** Backend handles MetaMap OAuth, verification creation, and document uploads.
- **Webhook Handling:** Asynchronous updates from MetaMap with HMAC signature verification.
- **REST APIs:** Endpoints to start verification, upload documents, and check status.

## Getting Started

### 1. Prerequisites
- Java 17+
- Maven 3.8+

### 2. Configuration
Update `src/main/resources/application.yml` with your MetaMap credentials:
```yaml
metamap:
  client-id: your_client_id
  client-secret: your_client_secret
  webhook-secret: your_webhook_secret
  flow-id: your_flow_id
```

### 3. Running the Application
```bash
./mvnw spring-boot:run
```

### 4. API Usage

#### Start Verification & Upload Document
```bash
curl -X POST http://localhost:8080/api/kyc/upload \
  -F "userId=user_123" \
  -F "country=KE" \
  -F "documentType=national-id" \
  -F "front=@path/to/id_front.jpg"
```

#### Check Status
```bash
curl http://localhost:8080/api/kyc/status/user_123
```

#### Webhook (Simulated)
```bash
curl -X POST http://localhost:8080/api/kyc/webhook \
  -H "Content-Type: application/json" \
  -H "X-Signature: <hmac-signature>" \
  -d '{
    "eventName": "verification_completed",
    "identityId": "identity_id_from_metamap",
    "status": "verified",
    "metadata": { "userId": "user_123" }
  }'
```

## Testing
Run tests using:
```bash
./mvnw test
```
The project uses WireMock to mock MetaMap APIs for reliable testing without external dependencies.
