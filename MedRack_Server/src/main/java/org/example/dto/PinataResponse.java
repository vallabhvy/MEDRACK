package org.example.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class PinataResponse {
    @JsonProperty("IpfsHash")
    private String ipfsHash;

    @JsonProperty("PinSize")
    private Long pinSize;

    @JsonProperty("Timestamp")
    private String timestamp;

    public String getIpfsHash() { return ipfsHash; }
    public void setIpfsHash(String ipfsHash) { this.ipfsHash = ipfsHash; }

    public Long getPinSize() { return pinSize; }
    public void setPinSize(Long pinSize) { this.pinSize = pinSize; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
}
