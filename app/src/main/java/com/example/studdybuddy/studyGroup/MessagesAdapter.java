package com.example.studdybuddy.studyGroup;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studdybuddy.R;
import com.example.studdybuddy.Models.Message;
import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;

public class MessagesAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private final int ITEM_SENT = 1;
    private final int ITEM_RECEIVED = 2;

    private Context context;
    private ArrayList<Message> messageList; // should be restricted to a few messages

    public MessagesAdapter(Context context, ArrayList<Message> messageList) {
        this.context = context;
        this.messageList = messageList;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        if( viewType == ITEM_SENT ) {
            // infalte sent
            View view = LayoutInflater.from(context)
                    .inflate(R.layout.message_sent, parent, false);

            return new SentMessageViewholder(view);
        }

        // inflate received
        View view = LayoutInflater.from(context)
                .inflate(R.layout.message_received, parent, false);

        return new ReceivedMessgeViewholder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {

        Message currentMessage = messageList.get(position);

        if(holder instanceof SentMessageViewholder) {
            // do stuff for sent view holder
            SentMessageViewholder viewHolder = (SentMessageViewholder) holder;
            viewHolder.messageText.setText(currentMessage.getMessage());

            return;
        }

        // do stuff for received vh
        ReceivedMessgeViewholder viewHolder = (ReceivedMessgeViewholder) holder;
        viewHolder.messageText.setText(currentMessage.getMessage());
        // TODO: change id to name of the recipient
        viewHolder.senderName.setText(currentMessage.getSenderName());
    }

    @Override
    public int getItemCount() {
        return messageList.size();
    }

    @Override
    public int getItemViewType(int position) {

        Message currentMessage = messageList.get(position);

        // TODO: uncomment when authentication is done
        if(FirebaseAuth.getInstance().getCurrentUser().getUid().equals(currentMessage.getSenderId())) {
            return ITEM_SENT;
        }

//        if(currentMessage.getSenderId().equals("1234")) {
//            return ITEM_SENT;
//        }

        return ITEM_RECEIVED;

    }

    class SentMessageViewholder extends RecyclerView.ViewHolder {

        private TextView messageText;

        public SentMessageViewholder(@NonNull View itemView) {
            super(itemView);
            messageText = itemView.findViewById(R.id.messageSentTV);
        }
    }

    class ReceivedMessgeViewholder extends RecyclerView.ViewHolder {

        private TextView messageText;
        private TextView senderName;

        public ReceivedMessgeViewholder(@NonNull View itemView) {
            super(itemView);
            senderName = itemView.findViewById(R.id.messageSenderNameTV);
            messageText = itemView.findViewById(R.id.messageReceivedTV);
        }
    }
}
