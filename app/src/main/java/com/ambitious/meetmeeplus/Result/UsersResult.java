package com.ambitious.meetmeeplus.Result;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

import com.google.firebase.Timestamp;

import java.text.SimpleDateFormat;

import java.util.Date;

import java.util.Locale;


public class UsersResult {
    @SerializedName("user_id")
    @Expose
    private String userId;
    @SerializedName("type")
    @Expose
    private String type;
    @SerializedName("username")
    @Expose
    private String username;
    @SerializedName("name")
    @Expose
    private String name;
    private Timestamp Timestamp; // alebo "date", podľa názvu poľa vo Firestore
    private String city;
    @Expose
    private String mobile;
    @SerializedName("email")
    @Expose
    private String email;
    @SerializedName("password")
    @Expose
    private String password;
    @SerializedName("dob")
    @Expose
    private String dob;
    @SerializedName("gender")
    @Expose
    private String gender;
    @SerializedName("address")
    @Expose
    private String address;
    @SerializedName("lat")
    @Expose
    private Object lat; // Zmenené na Object (podporuje Double z Firestore aj String z API)

    @SerializedName("lng")
    @Expose
    private Object lng; // Zmenené na Object (podporuje Double z Firestore aj String z API)

    @SerializedName("state")
    @Expose
    private String state;
    @SerializedName("user_image")
    @Expose
    private String userImage;
    @SerializedName("looking_gender")
    @Expose
    private String lookingGender;
    @SerializedName("looking_min_age")
    @Expose
    private String lookingMinAge;
    @SerializedName("looking_max_age")
    @Expose
    private String lookingMaxAge;
    @SerializedName("bio")
    @Expose
    private String bio;
    @SerializedName("facebook_link")
    @Expose
    private String facebookLink;
    @SerializedName("twitter_link")
    @Expose
    private String twitterLink;
    @SerializedName("insta_link")
    @Expose
    private String instaLink;
    @SerializedName("skype_link")
    @Expose
    private String skypeLink;
    @SerializedName("telegram_link")
    @Expose
    private String telegramLink;
    @SerializedName("questions")
    @Expose
    private String questions;
    @SerializedName("plan_id")
    @Expose
    private String planId;
    @SerializedName("expiry")
    @Expose
    private String expiry;
    @SerializedName("register_id")
    @Expose
    private String registerId;
    @SerializedName("deleted")
    @Expose
    private String deleted;
    @SerializedName("status")
    @Expose
    private String status;
    @SerializedName("entrydt")
    @Expose
    private String entrydt;
    @SerializedName("liked")
    @Expose
    private Object liked;
    @SerializedName("age")
    @Expose
    private Object age; // Zmenené na Object kvôli miešaniu typov (String/Integer) v databáze

    @SerializedName("likes")
    @Expose
    private Integer likes;
    @SerializedName("rating")
    @Expose
    private String rating;
    @SerializedName("distance")
    @Expose
    private String distance;

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getDob() {
        return dob;
    }

    public void setDob(String dob) {
        this.dob = dob;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    // Getter vráti String, takže zvyšok tvojho kódu netreba vôbec meniť!

    public String getLat() {

        return lat != null ? String.valueOf(lat) : null;

    }


    public void setLat(Object lat) {

        this.lat = lat;

    }


    public String getLng() {

        return lng != null ? String.valueOf(lng) : null;

    }


    public void setLng(Object lng) {

        this.lng = lng;

    }


    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getUserImage() {
        return userImage;
    }

    public void setUserImage(String userImage) {
        this.userImage = userImage;
    }

    public String getLookingGender() {
        return lookingGender;
    }

    public void setLookingGender(String lookingGender) {
        this.lookingGender = lookingGender;
    }

    public String getLookingMinAge() {
        return lookingMinAge;
    }

    public void setLookingMinAge(String lookingMinAge) {
        this.lookingMinAge = lookingMinAge;
    }

    public String getLookingMaxAge() {
        return lookingMaxAge;
    }

    public void setLookingMaxAge(String lookingMaxAge) {
        this.lookingMaxAge = lookingMaxAge;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getFacebookLink() {
        return facebookLink;
    }

    public void setFacebookLink(String facebookLink) {
        this.facebookLink = facebookLink;
    }

    public String getTwitterLink() {
        return twitterLink;
    }

    public void setTwitterLink(String twitterLink) {
        this.twitterLink = twitterLink;
    }

    public String getInstaLink() {
        return instaLink;
    }

    public void setInstaLink(String instaLink) {
        this.instaLink = instaLink;
    }

    public String getSkypeLink() {
        return skypeLink;
    }

    public void setSkypeLink(String skypeLink) {
        this.skypeLink = skypeLink;
    }

    public String getTelegramLink() {
        return telegramLink;
    }

    public void setTelegramLink(String telegramLink) {
        this.telegramLink = telegramLink;
    }

    public String getQuestions() {
        return questions;
    }

    public void setQuestions(String questions) {
        this.questions = questions;
    }

    public String getPlanId() {
        return planId;
    }

    public void setPlanId(String planId) {
        this.planId = planId;
    }

    public String getExpiry() {
        return expiry;
    }

    public void setExpiry(String expiry) {
        this.expiry = expiry;
    }

    public String getRegisterId() {
        return registerId;
    }

    public void setRegisterId(String registerId) {
        this.registerId = registerId;
    }

    public String getDeleted() {
        return deleted;
    }

    public void setDeleted(String deleted) {
        this.deleted = deleted;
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

    public Object getLiked() {
        return liked;
    }

    public void setLiked(Object liked) {
        this.liked = liked;
    }

    public Integer getAge() {

        if (age == null) return 0;

        if (age instanceof Number) {

            return ((Number) age).intValue();

        }

        try {

            return Integer.parseInt(String.valueOf(age).trim());

        } catch (Exception e) {

            return 0;

        }

    }



    public void setAge(Object age) {

        this.age = age;

    }


    public Integer getLikes() {
        return likes;
    }

    public void setLikes(Integer likes) {
        this.likes = likes;
    }

    public String getRating() {
        return rating;
    }

    public void setRating(String rating) {
        this.rating = rating;
    }

    public String getDistance() {
        return distance;
    }

    public void setDistance(String distance) {
        this.distance = distance;
    }

    private List<String> interests;
    public List<String> getInterests() { return interests; }
    public void setInterests(List<String> interests) { this.interests = interests; }

    public String getCity() {

        return city;

    }


    public void setCity(String city) {

        this.city = city;

    }
    @SerializedName("is_online")
    @Expose
    private boolean isOnline;

    @SerializedName("timestamp")
    @Expose
    private Object timestamp;

    public boolean isOnline() {
        return isOnline;
    }

    public void setOnline(boolean online) {
        this.isOnline = online;
    }

    @SerializedName("updated_at")

    @Expose

    private Timestamp updatedAt;


    public Timestamp getUpdatedAt() {

        return updatedAt;

    }


    public void setUpdatedAt(Timestamp updatedAt) {

        this.updatedAt = updatedAt;

    }


// Pomocná metóda pre bezpečné formátovanie dátumu

    public String getFormattedDate() {

        Date date = null;


        // 1. Skúsime updatedAt (z users kolekcie)

        if (updatedAt != null) {

            date = updatedAt.toDate();

        }

        // 2. Skúsime starší objekt Timestamp

        else if (Timestamp != null) {

            date = Timestamp.toDate();

        }

        // 3. Skúsime primitívny timestamp (long alebo Timestamp)

        else {
            long ts = getTimestamp();
            if (ts > 0) {
                if (ts < 100000000000L) { // Sekundy
                    date = new Date(ts * 1000);
                } else { // Milisekundy
                    date = new Date(ts);
                }
            }
        }


        if (date != null) {

            SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());

            return sdf.format(date);

        }


        return "Date: none"; // Fallback

    }

    @SerializedName("last_active")

    @Expose

    private Object lastActive;


    public long getLastActive() {
        if (lastActive instanceof Number) {
            return ((Number) lastActive).longValue();
        } else if (lastActive instanceof Timestamp) {
            return ((Timestamp) lastActive).toDate().getTime();
        } else if (lastActive instanceof Date) {
            return ((Date) lastActive).getTime();
        } else if (lastActive instanceof String) {
            try {
                return Long.parseLong((String) lastActive);
            } catch (NumberFormatException ignored) {}
        }
        return 0;
    }


    public void setLastActive(Object lastActive) {

        this.lastActive = lastActive;

    }

    public void setLastActive(long lastActive) {

        this.lastActive = lastActive;

    }

    public long getTimestamp() {
        if (timestamp instanceof Number) {
            return ((Number) timestamp).longValue();
        } else if (timestamp instanceof Timestamp) {
            return ((Timestamp) timestamp).toDate().getTime();
        } else if (timestamp instanceof Date) {
            return ((Date) timestamp).getTime();
        } else if (timestamp instanceof String) {
            try {
                return Long.parseLong((String) timestamp);
            } catch (NumberFormatException ignored) {}
        }
        return 0;
    }

    public void setTimestamp(Object timestamp) {
        this.timestamp = timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public void setTimestamp(Long aLong) {
        this.timestamp = aLong != null ? aLong : 0L;
    }


}
