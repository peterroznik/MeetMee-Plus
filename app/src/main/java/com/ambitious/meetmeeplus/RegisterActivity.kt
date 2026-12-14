import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

private fun saveUserProfile(
    userId: String, username: String, name: String, email: String, mobile: String, password: String,
    address: String, bio: String, dob: String, gender: String, state: String, lat: String, lng: String,
    lookingGender: String, lookingMinAge: String, lookingMaxAge: String, registerId: String,
    fb: String, insta: String, skype: String, telegram: String, twitter: String, userImage: String
) {
    val db = Firebase.firestore
    
    val userProfile = hashMapOf(
        "user_id" to userId,
        "username" to username,
        "name" to name,
        "email" to email,
        "mobile" to mobile,
        "password" to password,
        "address" to address,
        "bio" to bio,
        "dob" to dob,
        "gender" to gender,
        "state" to state,
        "lat" to lat,
        "lng" to lng,
        "looking_gender" to lookingGender,
        "looking_min_age" to lookingMinAge,
        "looking_max_age" to lookingMaxAge,
        "register_id" to registerId,
        "facebook_link" to fb,
        "insta_link" to insta,
        "skype_link" to skype,
        "telegram_link" to telegram,
        "twitter_link" to twitter,
        "user_image" to userImage,
        "isBlocked" to false,
        "entrydt" to System.currentTimeMillis().toString()
    )

    db.collection("users").document(userId).set(userProfile)
        .addOnSuccessListener { Log.d("RegisterActivity", "Všetky polia úspešne uložené!") }
}

