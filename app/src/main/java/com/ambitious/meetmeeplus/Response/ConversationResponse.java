package com.ambitious.meetmeeplus.Response;

import com.ambitious.meetmeeplus.Result.ConversationResult;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class ConversationResponse {
    @SerializedName("result")
    @Expose
    private List<ConversationResult> result = null;
    @SerializedName("message")
    @Expose
    private String message;
    @SerializedName("status")
    @Expose
    private Integer status;

    public List<ConversationResult> getResult() {
        return result;
    }

    public void setResult(List<ConversationResult> result) {
        this.result = result;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
