package com.ambitious.meetmeeplus.Result;

import com.google.firebase.Timestamp;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class ChatResult {
    @SerializedName("product_id")
    @Expose
    private String productId;
    @SerializedName("datetime")
    @Expose
    private String datetime;
    @SerializedName("chat_image")
    @Expose
    private String chatImage;
    @SerializedName("chat_audio")
    @Expose
    private String chatAudio;
    @SerializedName("chat_video")
    @Expose
    private String chatVideo;
    @SerializedName("chat_document")
    @Expose
    private String chatDocument;
    @SerializedName("lat")
    @Expose
    private String lat;
    @SerializedName("lng")
    @Expose
    private String lng;
    @SerializedName("name")
    @Expose
    private String name;
    @SerializedName("contact")
    @Expose
    private String contact;
    @SerializedName("clear_chat")
    @Expose
    private String clearChat;
    @SerializedName("on_date")
    @Expose
    private String onDate;
    @SerializedName("on_time")
    @Expose
    private String onTime;
    @SerializedName("status")
    @Expose
    private String status;
    @SerializedName("date")
    @Expose
    private String date;
    @SerializedName("time_ago")
    @Expose
    private String timeAgo;

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getDatetime() {
        return datetime;
    }

    public void setDatetime(String datetime) {
        this.datetime = datetime;
    }

    public String getChatImage() {
        return chatImage;
    }

    public void setChatImage(String chatImage) {
        this.chatImage = chatImage;
    }

    public String getChatAudio() {
        return chatAudio;
    }

    public void setChatAudio(String chatAudio) {
        this.chatAudio = chatAudio;
    }

    public String getChatVideo() {
        return chatVideo;
    }

    public void setChatVideo(String chatVideo) {
        this.chatVideo = chatVideo;
    }

    public String getChatDocument() {
        return chatDocument;
    }

    public void setChatDocument(String chatDocument) {
        this.chatDocument = chatDocument;
    }

    public String getLat() {
        return lat;
    }

    public void setLat(String lat) {
        this.lat = lat;
    }

    public String getLng() {
        return lng;
    }

    public void setLng(String lng) {
        this.lng = lng;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public String getClearChat() {
        return clearChat;
    }

    public void setClearChat(String clearChat) {
        this.clearChat = clearChat;
    }

    public String getOnDate() {
        return onDate;
    }

    public void setOnDate(String onDate) {
        this.onDate = onDate;
    }

    public String getOnTime() {
        return onTime;
    }

    public void setOnTime(String onTime) {
        this.onTime = onTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getTimeAgo() {
        return timeAgo;
    }

    public void setTimeAgo(String timeAgo) {
        this.timeAgo = timeAgo;
    }

    // 1. Uisti sa, že na vrchu triedy máš zadefinovanú premennú (ak tam chýba):

    // Zmeň premennú timestamp na univerzálny typ Object (dokáže prijať obidva typy!) [1]
    private Object timestamp;

    public Object getTimestamp() {
        return timestamp;
    }

    // Firestore automaticky priradí buď Long, alebo Timestamp [1]
    public void setTimestamp(Object timestamp) {
        this.timestamp = timestamp;
    }

    // 🌟 Pomocná metóda, ktorú použiješ v kóde na získanie času ako long [1]
    public long getTimestampAsLong() {
        if (timestamp instanceof Number) {
            return ((Number) timestamp).longValue();
        }
        if (timestamp instanceof com.google.firebase.Timestamp) {
            return ((com.google.firebase.Timestamp) timestamp).toDate().getTime();
        }
        if (timestamp instanceof java.util.Date) {
            return ((java.util.Date) timestamp).getTime();
        }
        return 0; // Záložná hodnota, ak čas v databáze chýba [1]
    }


    @SerializedName("chat_message")

    @Expose

    @com.google.firebase.firestore.PropertyName("chat_message")

    private String chatMessage;


    @com.google.firebase.firestore.PropertyName("chat_message")

    public String getChatMessage() {

        return chatMessage;

    }


    @com.google.firebase.firestore.PropertyName("chat_message")

    public void setChatMessage(String chatMessage) {

        this.chatMessage = chatMessage;

    }


    // Urob to isté pre ID premenné, aby ich Firestore vedel spárovať:

    // Pridaj @PropertyName("chat_id") atď. aj nad ich príslušné gettre a settre!

    @com.google.firebase.firestore.PropertyName("chat_id")
    public String getChatId() {
        return chatId;
    }

    @com.google.firebase.firestore.PropertyName("chat_id")
    public void setChatId(String chatId) {
        this.chatId = chatId;
    }

    @com.google.firebase.firestore.PropertyName("sender_id")
    public String getSenderId() {
        return senderId;
    }

    @com.google.firebase.firestore.PropertyName("sender_id")
    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    @com.google.firebase.firestore.PropertyName("receiver_id")
    public String getReceiverId() {
        return receiverId;
    }

    @com.google.firebase.firestore.PropertyName("receiver_id")
    public void setReceiverId(String receiverId) {
        this.receiverId = receiverId;
    }
    ////////////////////////////////////////////////////////

    @SerializedName("chat_id")

    @Expose

    @com.google.firebase.firestore.PropertyName("chat_id") // 🌟 Firestore prepojenie

    private String chatId;


    @SerializedName("sender_id")

    @Expose

    @com.google.firebase.firestore.PropertyName("sender_id") // 🌟 Firestore prepojenie

    private String senderId;


    @SerializedName("receiver_id")

    @Expose

    @com.google.firebase.firestore.PropertyName("receiver_id") // 🌟 Firestore prepojenie

    private String receiverId;

}