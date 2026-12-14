package com.ambitious.meetmeeplus.Interface;

import okhttp3.MultipartBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Query;

public interface LoadInterface {

    @POST("login")
    Call<ResponseBody> login(@Query("username") String username,
                             @Query("password") String password,
                             @Query("register_id") String register_id,
                             @Query("lng") String lng);

    @POST("forgot_password")
    Call<ResponseBody> forgot_password(@Query("email") String email);

    @Multipart
    @POST("signup")
    Call<ResponseBody> signup(@Query("name") String name,
                              @Query("username") String username,
                              @Query("mobile") String mobile,
                              @Query("email") String email,
                              @Query("password") String password,
                              @Query("dob") String dob,
                              @Query("gender") String gender,
                              @Query("address") String address,
                              @Query("lat") String lat,
                              @Query("lng") String lon,
                              @Query("state") String state,
                              @Query("looking_gender") String looking_gender,
                              @Query("looking_min_age") String looking_min_age,
                              @Query("looking_max_age") String looking_max_age,
                              @Query("facebook_link") String facebook_link,
                              @Query("twitter_link") String twitter_link,
                              @Query("insta_link") String insta_link,
                              @Query("skype_link") String skype_link,
                              @Query("telegram_link") String telegram_link,
                              @Query("bio") String bio,
                              @Query("register_id") String register_id,
                              @Part MultipartBody.Part body);

    @POST("signup")
    Call<ResponseBody> signup(@Query("name") String name,
                              @Query("username") String username,
                              @Query("mobile") String mobile,
                              @Query("email") String email,
                              @Query("password") String password,
                              @Query("dob") String dob,
                              @Query("gender") String gender,
                              @Query("address") String address,
                              @Query("lat") String lat,
                              @Query("lng") String lon,
                              @Query("state") String state,
                              @Query("looking_gender") String looking_gender,
                              @Query("looking_min_age") String looking_min_age,
                              @Query("looking_max_age") String looking_max_age,
                              @Query("facebook_link") String facebook_link,
                              @Query("twitter_link") String twitter_link,
                              @Query("insta_link") String insta_link,
                              @Query("skype_link") String skype_link,
                              @Query("telegram_link") String telegram_link,
                              @Query("bio") String bio,
                              @Query("register_id") String register_id);

    @Multipart
    @POST("update_profile")
    Call<ResponseBody> update_profile(@Query("user_id") String user_id,
                                      @Query("name") String name,
                                      @Query("username") String username,
                                      @Query("mobile") String mobile,
                                      @Query("email") String email,
                                      @Query("password") String password,
                                      @Query("dob") String dob,
                                      @Query("gender") String gender,
                                      @Query("address") String address,
                                      @Query("lat") String lat,
                                      @Query("lng") String lon,
                                      @Query("state") String state,
                                      @Query("looking_gender") String looking_gender,
                                      @Query("looking_min_age") String looking_min_age,
                                      @Query("looking_max_age") String looking_max_age,
                                      @Query("facebook_link") String facebook_link,
                                      @Query("twitter_link") String twitter_link,
                                      @Query("insta_link") String insta_link,
                                      @Query("skype_link") String skype_link,
                                      @Query("telegram_link") String telegram_link,
                                      @Query("bio") String bio,
                                      @Part MultipartBody.Part body);

    @POST("update_profile")
    Call<ResponseBody> update_profile(@Query("user_id") String user_id,
                                      @Query("name") String name,
                                      @Query("username") String username,
                                      @Query("mobile") String mobile,
                                      @Query("email") String email,
                                      @Query("password") String password,
                                      @Query("dob") String dob,
                                      @Query("gender") String gender,
                                      @Query("address") String address,
                                      @Query("lat") String lat,
                                      @Query("lng") String lon,
                                      @Query("state") String state,
                                      @Query("looking_gender") String looking_gender,
                                      @Query("looking_min_age") String looking_min_age,
                                      @Query("looking_max_age") String looking_max_age,
                                      @Query("facebook_link") String facebook_link,
                                      @Query("twitter_link") String twitter_link,
                                      @Query("insta_link") String insta_link,
                                      @Query("skype_link") String skype_link,
                                      @Query("telegram_link") String telegram_link,
                                      @Query("bio") String bio);

    @POST("update_profile")
    Call<ResponseBody> update_profile(@Query("user_id") String user_id,
                                      @Query("lat") String lat,
                                      @Query("lng") String lon);

    @POST("get_category")
    Call<ResponseBody> get_category();

    @POST("get_sub_category")
    Call<ResponseBody> get_sub_category(@Query("category_id") String category_id);

    @POST("get_questions")
    Call<ResponseBody> get_questions(@Query("user_id") String user_id,
                                     @Query("category_id") String category_id,
                                     @Query("sub_category_id") String sub_category_id);

    @POST("update_user_question")
    Call<ResponseBody> update_user_question(@Query("user_id") String user_id,
                                            @Query("question_id") String question_id);


    @POST("update_profile")
    Call<ResponseBody> update_profile(@Query("user_id") String user_id,
                                      @Query("questions") String questions);

    @POST("change_password")
    Call<ResponseBody> change_password(@Query("user_id") String user_id,
                                       @Query("old_password") String old_password,
                                       @Query("new_password") String new_password);


    @POST("contact_us")
    Call<ResponseBody> contact_us(@Query("user_id") String user_id,
                                  @Query("tittle") String tittle,
                                  @Query("message") String message);

    @POST("delete_user")
    Call<ResponseBody> delete_user(@Query("user_id") String user_id);

    @POST("get_profile")
    Call<ResponseBody> get_profile(@Query("user_id") String user_id,
                                   @Query("lat") String lat,
                                   @Query("lng") String lon);

    @POST("get_matched_user")
    Call<ResponseBody> get_matched_user(@Query("user_id") String user_id,
                                        @Query("lat") String lat,
                                        @Query("lng") String lon,
                                        @Query("distance") String distance);

    @POST("get_check")
    Call<ResponseBody> get_check(@Query("username") String username);

    @POST("get_users")
    Call<ResponseBody> get_users(@Query("user_id") String user_id,
                                 @Query("lat") String lat,
                                 @Query("lng") String lng,
                                 @Query("distance") String distance);

    @POST("get_recent_matchs")
    Call<ResponseBody> get_recent_matchs(@Query("user_id") String user_id,
                                 @Query("lat") String lat,
                                 @Query("lng") String lng,
                                 @Query("distance") String distance);

    @POST("get_plans")
    Call<ResponseBody> get_plans(@Query("user_id") String user_id,
                                 @Query("plan_id") String plan_id);

    @POST("update_membership")
    Call<ResponseBody> update_membership(@Query("user_id") String user_id,
                                         @Query("plan_id") String plan_id,
                                         @Query("token") String token);


    @POST("get_users")
    Call<ResponseBody> get_users(@Query("mobile") String mobile,
                                 @Query("id") String id);

    @POST("get_profile")
    Call<ResponseBody> get_profile(@Query("user_id") String user_id);

    @POST("get_match_percent")
    Call<ResponseBody> get_match_percent(@Query("user_id") String user_id,
                                         @Query("parent_id") String parent_id);

    @Multipart
    @POST("complete_profile")
    Call<ResponseBody> update_profile2(@Query("user_id") String user_id,
                                       @Query("name") String name,
                                       @Query("email") String emaail,
                                       @Query("mobile") String mobile,
                                       @Query("password") String password,
                                       @Part MultipartBody.Part body);

    @POST("get_conversation")
    Call<ResponseBody> get_conversation(@Query("user_id") String user_id);

    @POST("get_chat")
    Call<ResponseBody> getChat(@Query("sender_id") String sender_id,
                               @Query("receiver_id") String receiver_id);

    @POST("insert_chat")
    Call<ResponseBody> insertChat(@Query("sender_id") String sender_id,
                                  @Query("receiver_id") String receiver_id,
                                  @Query("chat_message") String chat_message,
                                  @Query("type") String type);


}