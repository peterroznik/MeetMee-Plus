package com.ambitious.meetmeeplus.Result;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class ConversationResult {
    @SerializedName("receiver_id")
    @Expose
    private String receiverId;
    @SerializedName("sender_id")
    @Expose
    private String senderId;
    @SerializedName("sender_name")
    @Expose
    private String senderName;
    @SerializedName("sender_image")
    @Expose
    private String senderImage;
    @SerializedName("last_message")
    @Expose
    private String lastMessage;
    @SerializedName("last_image")
    @Expose
    private String lastImage;
    @SerializedName("time_ago")
    @Expose
    private String timeAgo;
    @SerializedName("no_of_message")
    @Expose
    private Integer noOfMessage;
    @SerializedName("category_name")
    @Expose
    private Object categoryName;

    public String getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(String receiverId) {
        this.receiverId = receiverId;
    }

    public String getSenderId() {
        return senderId;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    public String getSenderName() {
        return senderName;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    public String getSenderImage() {
        return senderImage;
    }

    public void setSenderImage(String senderImage) {
        this.senderImage = senderImage;
    }

    public String getLastMessage() {
        return lastMessage;
    }

    public void setLastMessage(String lastMessage) {
        this.lastMessage = lastMessage;
    }

    public String getLastImage() {
        return lastImage;
    }

    public void setLastImage(String lastImage) {
        this.lastImage = lastImage;
    }

    public String getTimeAgo() {
        return timeAgo;
    }

    public void setTimeAgo(String timeAgo) {
        this.timeAgo = timeAgo;
    }

    public Integer getNoOfMessage() {
        return noOfMessage;
    }

    public void setNoOfMessage(Integer noOfMessage) {
        this.noOfMessage = noOfMessage;
    }

    public Object getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(Object categoryName) {
        this.categoryName = categoryName;
    }
}
