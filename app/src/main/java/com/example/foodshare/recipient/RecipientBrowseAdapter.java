package com.example.foodshare.recipient;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.graphics.Color;

import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.foodshare.R;

import java.util.List;

public class RecipientBrowseAdapter extends RecyclerView.Adapter<RecipientBrowseAdapter.ViewHolder> {

    List<BrowseDonation> donationList;
    int personID;

    public RecipientBrowseAdapter(List<BrowseDonation> donationList, int personID){
        this.donationList = donationList;
        this.personID = personID;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder{
        TextView txtFoodName, txtCategory, txtQuantity, txtExpiry, txtPrice, txtDonor, txtStatus;
        CardView cardDonation;

        public ViewHolder(View itemView){
            super(itemView);
            cardDonation = itemView.findViewById(R.id.cardDonation);
            txtFoodName = itemView.findViewById(R.id.txtFoodName);
            txtCategory = itemView.findViewById(R.id.txtCategory);
            txtQuantity = itemView.findViewById(R.id.txtQuantity);
            txtExpiry = itemView.findViewById(R.id.txtExpiry);
            txtPrice = itemView.findViewById(R.id.txtPrice);
            txtDonor = itemView.findViewById(R.id.txtDonor);
            txtStatus = itemView.findViewById(R.id.txtStatus);
        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType){
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_recipient_donation, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position){
        BrowseDonation donation = donationList.get(position);

        holder.txtFoodName.setText(donation.foodName);
        holder.txtCategory.setText("Category: " + donation.categoryName);
        holder.txtQuantity.setText("Quantity: " + donation.quantity);
        holder.txtExpiry.setText("Expiry: " + donation.expiryDate);
        holder.txtDonor.setText("Donor: " + donation.donorName);
        holder.txtStatus.setText("Status: " + donation.status);

        if(donation.status.equalsIgnoreCase("Available")){
            holder.txtStatus.setTextColor(Color.parseColor("#2E7D32")); // green
        }
        else if(donation.status.equalsIgnoreCase("Pending")){
            holder.txtStatus.setTextColor(Color.parseColor("#F57C00")); // orange
        }
        else{
            holder.txtStatus.setTextColor(Color.parseColor("#D32F2F")); // red
        }

        if("FREE".equalsIgnoreCase(donation.priceType)){
            holder.txtPrice.setText("FREE");
        } else {
            holder.txtPrice.setText("Discount: $" + donation.price);
        }

        holder.cardDonation.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), RequestFoodActivity.class);
            intent.putExtra("PERSON_ID", personID);
            intent.putExtra("DONATION_ID", donation.donationID);
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount(){
        return donationList.size();
    }
}