package com.livraisonexpress.dto;

public class StompAlerteUrgence {

    private Long livraisonId;
    private String typeAlerte;
    private String description;
    private String contactClient;
    private String timestamp;

    public StompAlerteUrgence() {
    }

    public StompAlerteUrgence(Long livraisonId, String typeAlerte, String description, String contactClient, String timestamp) {
        this.livraisonId = livraisonId;
        this.typeAlerte = typeAlerte;
        this.description = description;
        this.contactClient = contactClient;
        this.timestamp = timestamp;
    }

    public Long getLivraisonId() {
        return livraisonId;
    }

    public void setLivraisonId(Long livraisonId) {
        this.livraisonId = livraisonId;
    }

    public String getTypeAlerte() {
        return typeAlerte;
    }

    public void setTypeAlerte(String typeAlerte) {
        this.typeAlerte = typeAlerte;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getContactClient() {
        return contactClient;
    }

    public void setContactClient(String contactClient) {
        this.contactClient = contactClient;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }
}
