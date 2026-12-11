package com.ambitious.meetmeeplus.Adapter;

import static com.ambitious.meetmeeplus.App.MySharedPref.getData;

import android.app.Activity;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.ambitious.meetmeeplus.R;
import com.ambitious.meetmeeplus.Result.ChatResult;

import org.apache.commons.lang3.StringEscapeUtils;

import java.security.SecureRandom;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class ChatLVAdapter extends BaseAdapter {

    private static LayoutInflater inflater = null;
    List<ChatResult> results;
    private Activity activity;
    private String id = "", user_id = "";
    static SecureRandom rnd = new SecureRandom();

    public ChatLVAdapter(Activity activity, List<ChatResult> results) {
        this.activity = activity;
        this.results = results;
        user_id = getData(activity, "user_id", "");
        inflater = (LayoutInflater) activity.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
    }

    public int getCount() {
        return results.size();
    }

    public Object getItem(int position) {
        return position;
    }

    public long getItemId(int position) {
        return position;
    }

    public View getView(final int position, View convertView, ViewGroup parent) {
        View itemView = convertView;
        if (convertView == null)
            itemView = inflater.inflate(R.layout.item_chat, null);
        LinearLayout receiverLayout = itemView.findViewById(R.id.receiver_chat_box);
        TextView receiverText = itemView.findViewById(R.id.receiver_chat_message);
        TextView receiveTimeText = itemView.findViewById(R.id.receive_time);

        LinearLayout senderLayout = itemView.findViewById(R.id.sender_chat_box);
        TextView senderText = itemView.findViewById(R.id.sender_chat_message);
        TextView sendTimeText = itemView.findViewById(R.id.send_time);

        ChatResult chatResponse = this.results.get(position);
        try {
            if (chatResponse.getSenderId().equals(user_id)) {
                senderLayout.setVisibility(View.VISIBLE);
                receiverLayout.setVisibility(View.GONE);
                senderText.setVisibility(View.VISIBLE);
                senderText.setText(StringEscapeUtils.unescapeJava(chatResponse.getChatMessage()));
                sendTimeText.setText(parseDateToddMMyyyy(chatResponse.getDatetime()));
//                sendTimeText.setText(chatResponse.getTimeAgo());
            } else {
                receiverLayout.setVisibility(View.VISIBLE);
                senderLayout.setVisibility(View.GONE);
                receiverText.setVisibility(View.VISIBLE);
                receiverText.setText(StringEscapeUtils.unescapeJava(chatResponse.getChatMessage()));
                receiveTimeText.setText(parseDateToddMMyyyy(chatResponse.getDatetime()));
//                receiveTimeText.setText(chatResponse.getTimeAgo());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return itemView;
    }

    public String parseDateToddMMyyyy(String time) {
        String inputPattern = "yyyy-MM-dd HH:mm:ss";
        String outputPattern = "dd-MMM-yyyy h:mm a";
        SimpleDateFormat inputFormat = new SimpleDateFormat(inputPattern);
        SimpleDateFormat outputFormat = new SimpleDateFormat(outputPattern);

        Date date = null;
        String str = null;

        try {
            date = inputFormat.parse(time);
            str = outputFormat.format(date);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return str;
    }

}

