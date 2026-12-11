package com.agroquantumledger.dto;

import java.time.LocalDateTime;
import java.util.List;

public class TraceHistoryEntry {

    private final LocalDateTime timestamp;
    private final String transactionType;
    private final String actorName;
    private final String userRole;
    private final boolean payloadEncrypted;
    private final List<TraceDetail> details;
    private final boolean detailsAvailable;

    public TraceHistoryEntry(LocalDateTime timestamp, String transactionType, String actorName, String userRole,
                             boolean payloadEncrypted, List<TraceDetail> details, boolean detailsAvailable) {
        this.timestamp = timestamp;
        this.transactionType = transactionType;
        this.actorName = actorName;
        this.userRole = userRole;
        this.payloadEncrypted = payloadEncrypted;
        this.details = List.copyOf(details);
        this.detailsAvailable = detailsAvailable;
    }

    public LocalDateTime getTimestamp() { return timestamp; }
    public String getTransactionType() { return transactionType; }
    public String getActorName() { return actorName; }
    public String getUserRole() { return userRole; }
    public boolean isPayloadEncrypted() { return payloadEncrypted; }
    public List<TraceDetail> getDetails() { return details; }
    public boolean isDetailsAvailable() { return detailsAvailable; }

    public static class TraceDetail {
        private final String label;
        private final String value;

        public TraceDetail(String label, String value) {
            this.label = label;
            this.value = value;
        }

        public String getLabel() { return label; }
        public String getValue() { return value; }
    }
}
