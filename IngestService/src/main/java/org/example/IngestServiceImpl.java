package org.example;


import java.io.IOException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.cloud.pubsub.v1.Publisher;
import com.google.protobuf.ByteString;
import com.google.pubsub.v1.PubsubMessage;
import org.springframework.stereotype.Service;

@Service
public class IngestServiceImpl implements IngestService {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Publisher publisher;

    public IngestServiceImpl(Publisher publisher) {
        this.publisher = publisher;
    }

    @Override
    public void handleIngest(String contentType, String tenantHeader, String body)
      throws BadRequestException, InternalErrorException {
        //STEP 1-3: validation + normalization + tenant enforcement
        NormalizedLog normalizedLog = validateAndNormalize(contentType, tenantHeader, body);

        //STEP 4: publish to pub/sub
        publishToPubSub(normalizedLog);
    }

    private NormalizedLog validateAndNormalize(String contentType, String tenantHeader, String body)
      throws BadRequestException {
      if (contentType == null || contentType.isBlank()) {
        throw new IllegalArgumentException("Content type cannot be blank");
      }

      if (contentType.contains("application/json")) {
          return handleJsonRequest(body);
      } else if (contentType.contains("text/plain")) {
          return handleTextRequest(tenantHeader,body);
      } else {
          throw new BadRequestException("Unsupported Content-Type: " + contentType);
      }

    }

    // Json path
    private NormalizedLog handleJsonRequest(String body) throws BadRequestException {
        if (body == null || body.isBlank()) {
            throw new IllegalArgumentException("Body cannot be blank");
        }

        try {
            JsonNode jsonNode = objectMapper.readTree(body);
            String tenantId = getTextOrThrow(jsonNode, "tenant_id");
            String logId =  getTextOrThrow(jsonNode, "log_id");
            String text = getTextOrThrow(jsonNode, "text");

            ensureTenantPresent(tenantId);

            return new NormalizedLog(tenantId,logId,text,"json");
        } catch (IOException e) {
            throw new BadRequestException("Invalid JSON format");
        }
    }

    private String getTextOrThrow(JsonNode json, String field)
    throws BadRequestException {
        if (!json.has(field) || json.get(field).asText().isBlank()) {
            throw new BadRequestException("Missing or empty field:" + field);
        }
        return json.get(field).asText();
    }

    // Plain path
    private NormalizedLog handleTextRequest(String tenantHeader, String body)
            throws BadRequestException {
        if (body == null || body.isBlank()) {
            throw new IllegalArgumentException("Body cannot be blank");
        }

        ensureTenantPresent(tenantHeader);

        String logId = java.util.UUID.randomUUID().toString();

        return new NormalizedLog(tenantHeader,logId, body,"text_upload");
    }

    // Tenant Validation
    private void ensureTenantPresent(String tenantId) throws BadRequestException {
        if (tenantId == null || tenantId.isBlank()) {
            throw new IllegalArgumentException("TenantId cannot be blank");
        }
    }

    //4. publish to pub/sub
    private void publishToPubSub(NormalizedLog log) throws InternalErrorException {
          try {
              String json = objectMapper.writeValueAsString(log);
              ByteString data = ByteString.copyFromUtf8(json);

              PubsubMessage message = PubsubMessage.newBuilder()
                      .setData(data).build();

              publisher.publish(message);

          } catch (Exception e) {
              throw new InternalErrorException("Failed to publish message to Pub/Sub", e);
          }


    }





























}
