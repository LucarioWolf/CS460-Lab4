package com.example.lab4.adapters;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab4.databinding.ItemContainerUserBinding;
import com.example.lab4.listeners.UserListener;
import com.example.lab4.models.User;

import java.util.List;

public class UsersAdapter extends RecyclerView.Adapter<UsersAdapter.UserViewHolder>{


    private final List<User> users;

    private final UserListener userListener;

    /**
     * Constructor
     * @param users List of users thats is in the database
     * @param userListener A listener to the view of the user
     */
    public UsersAdapter(List<User> users, UserListener userListener) {
        this.users = users;
        this.userListener = userListener;
    }

    /**
     * Adds the binding of the User Viewholder
     * @param parent   The ViewGroup into which the new View will be added after it is bound to
     *                 an adapter position.
     * @param viewType The view type of the new View.
     * @return A user view holder that holds the data of the user
     */
    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemContainerUserBinding itemContainerUserBinding = ItemContainerUserBinding.
                inflate(LayoutInflater.from(parent.getContext()), parent,false);

        return  new UserViewHolder(itemContainerUserBinding);
    }

    /**
     * Creates a view holder for each user in the user list
     * @param holder   The ViewHolder which should be updated to represent the contents of the
     *                 item at the given position in the data set.
     * @param position The position of the item within the adapter's data set.
     */
    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        holder.setUserData(users.get(position));
    }

    /**
     * A helper function that counts how many users in list
     * @return Number of users in list
     */
    @Override
    public int getItemCount() {
        return users.size();
    }

    /**
     * A view holder that contains the data of the users
     */
    class UserViewHolder extends RecyclerView.ViewHolder{
        //View binding of the view holder
        ItemContainerUserBinding binding;

        //Constructor
        public UserViewHolder(ItemContainerUserBinding itemContainerUserBinding) {
            super(itemContainerUserBinding.getRoot());
            binding = itemContainerUserBinding;
        }

        //Set the user's data onto the view
        void setUserData(User user){
            binding.textName.setText(user.name);
            binding.textEmail.setText(user.email);
            binding.imageProfile.setImageBitmap(getUserImage(user.image));

            binding.getRoot().setOnClickListener(v -> userListener.onUserClicked(user));
        }
    }

    //Creates an image from an encoded String
    private Bitmap getUserImage(String encodedImage){
        byte[] bytes = Base64.decode(encodedImage, Base64.DEFAULT);
        return BitmapFactory.decodeByteArray(bytes,0,bytes.length);
    }
}
