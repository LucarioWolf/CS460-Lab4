package com.example.lab4.activities;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.example.lab4.adapters.ChatAdapter;
import com.example.lab4.databinding.ActivityChatBinding;
import com.example.lab4.models.ChatMessage;
import com.example.lab4.models.User;
import com.example.lab4.utilities.Constants;
import com.example.lab4.utilities.PreferenceManager;
import com.google.firebase.firestore.DocumentChange;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

public class ChatActivity extends AppCompatActivity {

    private ActivityChatBinding binding;
    private User receiverUser;
    private List<ChatMessage> chatMessages;
    private ChatAdapter chatAdapter;
    private PreferenceManager preferenceManager;
    private FirebaseFirestore database;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //Set the binding onto the view
        binding = ActivityChatBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        loadReceiverDetails();
        setListeners();
        init();
        ListenMessage();
    }

    /**
     * This function initializes the char adapter to handle messages being sent ot the view and database.
     */
    private void init(){

        //Set the preference manager
        preferenceManager = new PreferenceManager(getApplicationContext());

        //Create a list to contain chat messages objects
        chatMessages = new ArrayList<>();

        //Connect the view onto a View Adapter for the recycler view to handle messages view
        chatAdapter = new ChatAdapter(
                chatMessages,
                getBitmapEncodedString(receiverUser.image),
                preferenceManager.getString(Constants.KEY_USER_ID)
        );
        binding.chatRecyclerView.setAdapter(chatAdapter);

        //Connect to the database in firebase
        database = FirebaseFirestore.getInstance();
    }

    /**
     * This functions implements on creating a message to be sent to the database
     */
    private void sendMessage(){
        //Create a hashmap to contain data for the database
        HashMap<String, Object> message = new HashMap<>();

        //Get which two users are sending and receving the current message
        message.put(Constants.KEY_SENDER_ID, preferenceManager.getString(Constants.KEY_USER_ID));
        message.put(Constants.KEY_RECEIVER_ID, receiverUser.id);

        //Get the message that was wrote by the sender and the time when the message was sent
        message.put(Constants.KEY_MESSAGE, binding.inputMessage.getText().toString());
        message.put(Constants.KEY_TIMESTAMP, new Date());

        //Add the message onto the database and clear the input textbox
        database.collection(Constants.KEY_COLLECTION_CHAT).add(message);
        binding.inputMessage.setText(null);

    }

    /**
     * This functions would get the collections of messages of the two users who are messaging eachother
     * this will determine if a message was from a sender or recevier to get the UI for that message
     */
    private void ListenMessage(){

        //Get messages from the sender user
        database.collection(Constants.KEY_COLLECTION_CHAT).
                whereEqualTo(Constants.KEY_SENDER_ID,
                preferenceManager.getString(Constants.KEY_USER_ID)).
                whereEqualTo(Constants.KEY_RECEIVER_ID, receiverUser.id)
                .addSnapshotListener(eventListener);

        //Get messages from the receiver user
        database.collection(Constants.KEY_COLLECTION_CHAT).
                whereEqualTo(Constants.KEY_SENDER_ID, receiverUser.id).
                whereEqualTo(Constants.KEY_RECEIVER_ID,
                        preferenceManager.getString(Constants.KEY_USER_ID))
                .addSnapshotListener(eventListener);


    }

    /**
     * This functions would get all the chat messages whenever the user enters a chat log from another user
     */
    private final EventListener<QuerySnapshot> eventListener = ((value, error) -> {
        //Error base case
        if(error != null){
            return;
        }
        //If there are no message, leave view blank
        if(value != null){
            //Get the amount of messages that are currently in the list
            int count = chatMessages.size();

            //For each image, add the data onto the view to be showed on the Chat Activity's recycler view.
            for(DocumentChange documentChange : value.getDocumentChanges()){
                if(documentChange.getType() == DocumentChange.Type.ADDED){
                    ChatMessage chatMessage = new ChatMessage();
                    chatMessage.senderId = documentChange.getDocument().getString(Constants.KEY_SENDER_ID);
                    chatMessage.receiverID = documentChange.getDocument().getString(Constants.KEY_RECEIVER_ID);
                    chatMessage.message = documentChange.getDocument().getString(Constants.KEY_MESSAGE);
                    chatMessage.dateTime = getReadableDateTime(
                            documentChange.getDocument().getDate(Constants.KEY_TIMESTAMP));

                    chatMessage.dateObject = documentChange.getDocument().getDate(Constants.KEY_TIMESTAMP);
                    chatMessages.add(chatMessage);
                }
            }
            //Sort the messages by most recent message sent
            Collections.sort(chatMessages, (obj1, obj2) -> obj1.dateObject.compareTo(obj2.dateObject));

            //When the page is first load, show all messages
            if(count == 0){
                chatAdapter.notifyDataSetChanged();
            }
            else {
                //Add the most recent message thats been sent
                chatAdapter.notifyItemRangeChanged(chatMessages.size(), chatMessages.size());
                binding.chatRecyclerView.smoothScrollToPosition(chatMessages.size()-1);
            }
            //Show the chat logs
            binding.chatRecyclerView.setVisibility(View.VISIBLE);
        }
        //Hide progress bar
        binding.progressBar.setVisibility(View.GONE);
    });

    /**
     * A helper function that converts a string image to create a real image
     * @param encodedImage A string that was encoded to make a image
     * @return A image of the encoded string
     */
    private Bitmap getBitmapEncodedString(String encodedImage){
        byte[] bytes = Base64.decode(encodedImage, Base64.DEFAULT);
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
    }

    /**
     * A helper functions to get the receiving user's data
     */
    private void loadReceiverDetails() {
        receiverUser = (User) getIntent().getSerializableExtra(Constants.KEY_USER);
        binding.textName.setText(receiverUser.name);
    }

    /**
     * A helper function to set listeners to UI elements.
     */
    private void setListeners(){
        binding.imageBack.setOnClickListener(v -> onBackPressed());
        binding.layoutSend.setOnClickListener(v -> sendMessage());


    }

    /**
     * A helper function to format a date to a string
     * @param date that contains the date when the message was sent
     * @return a string that is formats with the date data
     */
    private String getReadableDateTime(Date date){
        return new SimpleDateFormat("MMM dd, yyyy - hh:mm a", Locale.getDefault()).format(date);
    }

}