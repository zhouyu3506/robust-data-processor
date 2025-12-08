# robust-data-processor

A scalable, cloud-native data ingestion and processing pipeline built on Java Spring Boot and Google Cloud Run.
The system demonstrates reliable ingestion, normalization, and asynchronous worker processing.

 Architecture Overview


mermaid
flowchart LR
A[Client Request / curl / Postman] --> B[Ingest Service / Cloud Run]
B -->|Publishes JSON| C[Pub/Sub Topic]
C -->|Push Subscription| D[Worker Service / Cloud Run]
D -->|Normalized Logs| E[GCS Bucket / processed-logs]

 Project Structure

robust-data-processor/
│
├── IngestService/ # Receives HTTP requests, normalizes envelope, publishes to Pub/Sub
│ ├── src/main/java/org.example/
│ │ ├── IngestController.java
│ │ ├── IngestServiceImpl.java
│ │ └── PubSubConfig.java
│ └── Dockerfile
│
├── WorkerService/ # Pulls messages from Pub/Sub, decodes JSON, writes to GCS
│ ├── src/main/java/org.example/
│ │ ├── PubSubMessageReceiver.java
│ │ ├── NormalizedLog.java
│ │ └── GcsWriter.java
│ └── Dockerfile
│
└── README.md

 Component Responsibilities
1. Ingest Service (Cloud Run HTTP API)

Accepts POST /ingest

Validates tenant_id, log_id, text, etc.

Wraps incoming data into PubSubEnvelope

Encodes JSON into Base64

Publishes message to Pub/Sub topic

Example published message:

{
"msg": {
"data": "eyAidGVuYW50X2lkIjoiMTIzIiwgInRleHQiOiAiSGVsbG8iIH0="
}
}

2. Worker Service (Cloud Run subscriber)

Triggered via Pub/Sub push subscription

Decodes Base64 → JSON

Converts into NormalizedLog object

Writes JSON log file into GCS bucket

Structured output is stored under:

gs://processed-logs/tenant-1/log-xxx.json

☁️ Deployment Guide (Cloud Run + Pub/Sub + GCS)
Enable required APIs:

gcloud services enable run.googleapis.com pubsub.googleapis.com storage.googleapis.com

1️⃣ Create Pub/Sub Topic & Subscription

gcloud pubsub topics create ingest-topic

gcloud pubsub subscriptions create ingest-topic-sub
--topic=ingest-topic
--push-endpoint="https://worker-service-xxxx.run.app/pubsub/push
"
--push-auth-service-account=worker-sa@YOUR_PROJECT_ID.iam.gserviceaccount.com

2️⃣ Create GCS Bucket

gsutil mb -l us-central1 gs://processed-logs-YOUR_PROJECT_ID/

3️⃣ Build & Push Docker Images
Ingest Service

docker buildx build --platform linux/amd64 -t ingest-service:v1 .
docker tag ingest-service:v1 us-central1-docker.pkg.dev/YOUR_PROJECT_ID/services/ingest-service:v1
docker push us-central1-docker.pkg.dev/YOUR_PROJECT_ID/services/ingest-service:v1

Worker Service

docker buildx build --platform linux/amd64 -t worker-service:v1 .
docker tag worker-service:v1 us-central1-docker.pkg.dev/YOUR_PROJECT_ID/services/worker-service:v1
docker push us-central1-docker.pkg.dev/YOUR_PROJECT_ID/services/worker-service:v1

4️⃣ Deploy Cloud Run
Ingest API

gcloud run deploy ingest-service
--image=us-central1-docker.pkg.dev/YOUR_PROJECT_ID/services/ingest-service:v1
--region=us-central1
--allow-unauthenticated

Worker Service

gcloud run deploy worker-service
--image=us-central1-docker.pkg.dev/YOUR_PROJECT_ID/services/worker-service:v1
--region=us-central1
--no-traffic

 Testing Flow
Send test log:

curl -X POST https://ingest-service-xxxx.run.app/ingest

-H "Content-Type: application/json"
-d '{
"tenant_id": "tenant-1",
"tenant_name": "John",
"log_id": "log-001",
"text": "hello from client",
"source": "curl-test"
}'

Expected Worker Logs:

Raw pubsub message = { ... }
Decoded JSON = {...}
Parsed log = NormalizedLog(...)

Expected GCS output:

gs://processed-logs/tenant-1/log-001.json

 Example Normalized Output

{
"tenant_id": "tenant-1",
"tenant_name": "John",
"log_id": "log-001",
"text": "hello from client",
"source": "curl-test",
"timestamp": "2025-12-08T04:00:00Z"
}
