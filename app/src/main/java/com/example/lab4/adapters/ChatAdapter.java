package com.example.lab4.adapters;

import android.graphics.Bitmap;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab4.databinding.ItemContainerReceivedMessageBinding;
import com.example.lab4.databinding.ItemContainerSentMessageBinding;
import com.example.lab4.models.ChatMessage;

import java.util.List;

public class ChatAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder>{

    private Bitmap receiverProfileImage;

    private final List<ChatMessage> chatMessages;

    private final String sendId;

    public static final int VIEW_TYPE_SENT = 1;
    public static final int VIEW_TYPE_RECEIVED = 2;

    /**
     * Constructor
     * @param chatMessages A list of chat messages that's been sent between users
     * @param receiverProfileImage The profile of the receiver user
     * @param sendId The ID of the sender user
     */
    public ChatAdapter(List<ChatMessage> chatMessages,Bitmap receiverProfileImage, String sendId) {
        this.chatMessages = chatMessages;
        this.receiverProfileImage = receiverProfileImage;
        this.sendId = sendId;
    }

    /**
     * Determine if the message is a sent or receive message and implement the corresponding UI
     * @param parent   The ViewGroup into which the new View will be added after it is bound to
     *                 an adapter position.
     * @param viewType The view type of the new View.
     * @return
     */
    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        //If the message is a sent message, implement sent UI
        if(viewType == VIEW_TYPE_SENT){
            return new SentMessageViewHolder(ItemContainerSentMessageBinding
                    .inflate(LayoutInflater.from(parent.getContext()), parent, false));
        }
        else {
            //If not, implement receive UI
            return new ReceiverMessageViewHolder(ItemContainerReceivedMessageBinding
                    .inflate(LayoutInflater.from(parent.getContext()), parent, false));
        }
    }

    /**
     * Place the text message onto the view holder
     * @param holder   The ViewHolder which should be updated to represent the contents of the
     *                 item at the given position in the data set.
     * @param position The position of the item within the adapter's data set.
     */
    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (getItemViewType(position) == VIEW_TYPE_SENT){
            //Add message onto the sent holder
            ((SentMessageViewHolder)holder).setData(chatMessages.get(position));
        }
        else {
            //Add message onto the receive holder
            ((ReceiverMessageViewHolder)holder).setData(chatMessages.get(position), receiverProfileImage);
        }
    }

    /**
     * A helper function to see how many messages been sent
     * @return number of messages
     */
    @Override
    public int getItemCount() {
        return chatMessages.size();
    }

    /**
     * A helper function to determine if the message is a sent or receive type
     * @param position position to query
     * @return int that shows the message type
     */
    @Override
    public int getItemViewType(int position){
        if(chatMessages.get(position).senderId.equals(sendId)){
            return VIEW_TYPE_SENT;
        }
        else{
            return VIEW_TYPE_RECEIVED;
        }
    }

    /**
     * A View holder that displays sent messages
     */
    static class SentMessageViewHolder extends RecyclerView.ViewHolder{

        //Binding of the Sent Message UI
        private final ItemContainerSentMessageBinding binding;

        //Constructor
        public SentMessageViewHolder(ItemContainerSentMessageBinding itemContainerSentMessageBinding) {
            super(itemContainerSentMessageBinding.getRoot());
            binding = itemContainerSentMessageBinding;
        }

        //Set the text and date of the message onto the view
        void setData(ChatMessage chatMessage){
            binding.textMessage.setText(chatMessage.message);
            binding.textDateTime.setText(chatMessage.dateTime);

        }
    }

    /**
     * A view holder that displays receive message
     */
    static class ReceiverMessageViewHolder extends RecyclerView.ViewHolder{

        //Binding of the receive message UI
        private final ItemContainerReceivedMessageBinding binding;

        //Constructor
        public ReceiverMessageViewHolder(ItemContainerReceivedMessageBinding itemContainerReceivedMessageBinding) {
            super(itemContainerReceivedMessageBinding.getRoot());
            binding = itemContainerReceivedMessageBinding;
        }

        //Set the message, date and Receiver profile onto the view
        void setData(ChatMessage chatMessage, Bitmap receiverProfileImage){
            binding.textMessage.setText(chatMessage.message);
            binding.textDateTime.setText(chatMessage.dateTime);
            binding.imageProfile.setImageBitmap(receiverProfileImage);

        }
    }

}
