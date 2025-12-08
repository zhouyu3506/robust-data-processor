package org.example;

import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.FirestoreOptions;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Service
public class WorkerServiceImpl implements WorkerService {

    private final Firestore firestore;

    public WorkerServiceImpl() {

        this.firestore = FirestoreOptions.getDefaultInstance().getService();
    }

    @Override
    public void process(NormalizedLog log) throws Exception {
        if (log == null) {
            return;
        }

        String tenantId = log.getTenantId();
        String logId = log.getLogId();
        String text = log.getText();

        if (tenantId == null || tenantId.isBlank()) {
            throw new IllegalArgumentException("tenantId cannot be blank");
        }
        if (logId == null || logId.isBlank()) {
            throw new IllegalArgumentException("logId cannot be blank");
        }

        // 1) simulate heavy CPU work: 0.05s per char
        simulateHeavyProcessing(text);

        // 2) standard the text
        String modified = redactText(text);

        // 3) build Firestore document
        Map<String, Object> data = new HashMap<>();
        data.put("source", log.getSource());
        data.put("original_text", text);
        data.put("modified_data", modified);
        data.put("processed_at", Instant.now().toString());

        // 4) multi-tenant path: tenants/{tenant_id}/processed_logs/{log_id}
        DocumentReference docRef = firestore
                .collection("tenants")
                .document(tenantId)
                .collection("processed_logs")
                .document(logId);

        docRef.set(data).get();

        System.out.println(" Stored processed log: tenant=" + tenantId + ", logId=" + logId);
    }

    private void simulateHeavyProcessing(String text) {
        int len = (text == null) ? 0 : text.length();
        long sleepMillis = (long) (len * 50); // 0.05s per char
        try {
            Thread.sleep(sleepMillis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private String redactText(String text) {
        if (text == null) {
            return null;
        }
        // naive example: mask all digits
        return text.replaceAll("\\d", "*");
    }
}

