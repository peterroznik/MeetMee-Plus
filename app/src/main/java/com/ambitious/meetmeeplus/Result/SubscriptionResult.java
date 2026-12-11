package com.ambitious.meetmeeplus.Result;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class SubscriptionResult {
    @SerializedName("plan_id")
    @Expose
    private String planId;
    @SerializedName("plan_title")
    @Expose
    private String planTitle;
    @SerializedName("validity")
    @Expose
    private String validity;
    @SerializedName("price")
    @Expose
    private String price;
    @SerializedName("max_questions")
    @Expose
    private String maxQuestions;
    @SerializedName("details")
    @Expose
    private String details;
    @SerializedName("description")
    @Expose
    private String description;
    @SerializedName("plan_title_sk")
    @Expose
    private String planTitleSk;
    @SerializedName("description_sk")
    @Expose
    private String descriptionSk;
    @SerializedName("details_sk")
    @Expose
    private String detailsSk;
    @SerializedName("status")
    @Expose
    private String status;
    @SerializedName("entrydt")
    @Expose
    private String entrydt;
    @SerializedName("isSelected")
    @Expose
    private Integer isSelected;

    public String getPlanId() {
        return planId;
    }

    public void setPlanId(String planId) {
        this.planId = planId;
    }

    public String getPlanTitle() {
        return planTitle;
    }

    public void setPlanTitle(String planTitle) {
        this.planTitle = planTitle;
    }

    public String getValidity() {
        return validity;
    }

    public void setValidity(String validity) {
        this.validity = validity;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    public String getMaxQuestions() {
        return maxQuestions;
    }

    public void setMaxQuestions(String maxQuestions) {
        this.maxQuestions = maxQuestions;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPlanTitleSk() {
        return planTitleSk;
    }

    public void setPlanTitleSk(String planTitleSk) {
        this.planTitleSk = planTitleSk;
    }

    public String getDescriptionSk() {
        return descriptionSk;
    }

    public void setDescriptionSk(String descriptionSk) {
        this.descriptionSk = descriptionSk;
    }

    public String getDetailsSk() {
        return detailsSk;
    }

    public void setDetailsSk(String detailsSk) {
        this.detailsSk = detailsSk;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getEntrydt() {
        return entrydt;
    }

    public void setEntrydt(String entrydt) {
        this.entrydt = entrydt;
    }

    public Integer getIsSelected() {
        return isSelected;
    }

    public void setIsSelected(Integer isSelected) {
        this.isSelected = isSelected;
    }
}
