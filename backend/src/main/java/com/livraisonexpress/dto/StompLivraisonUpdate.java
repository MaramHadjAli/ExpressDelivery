package com.livraisonexpress.dto;

public class StompLivraisonUpdate {

    private Long livraisonId;
    private String newStatus;
    private String remark;
    private Long userId;
    private String timestamp;

    public StompLivraisonUpdate() {
    }

    public StompLivraisonUpdate(Long livraisonId, String newStatus, String remark, Long userId, String timestamp) {
        this.livraisonId = livraisonId;
        this.newStatus = newStatus;
        this.remark = remark;
        this.userId = userId;
        this.timestamp = timestamp;
    }

    public Long getLivraisonId() {
        return livraisonId;
    }

    public void setLivraisonId(Long livraisonId) {
        this.livraisonId = livraisonId;
    }

    public String getNewStatus() {
        return newStatus;
    }

    public void setNewStatus(String newStatus) {
        this.newStatus = newStatus;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }
}
