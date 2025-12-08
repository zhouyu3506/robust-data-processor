package org.example;

import com.fasterxml.jackson.annotation.JsonProperty;

public class NormalizedLog {

    @JsonProperty("tenant_id")
    private String tenantId;

    @JsonProperty("tenant_name")
    private String tenantName;

    @JsonProperty("log_id")
    private String logId;

    @JsonProperty("text")
    private String text;

    @JsonProperty("source")
    private String source;

    public NormalizedLog() {
    }

    public NormalizedLog(String tenantId, String logId, String text, String source) {
        this.tenantId = tenantId;
        this.logId = logId;
        this.text = text;
        this.source = source;
    }

    // getter / setter 正常保留
    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }

    public String getTenantName() { return tenantName; }
    public void setTenantName(String tenantName) { this.tenantName = tenantName; }

    public String getLogId() { return logId; }
    public void setLogId(String logId) { this.logId = logId; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
}
