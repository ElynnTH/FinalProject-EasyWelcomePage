package com.example.foodshare.donor;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.foodshare.R;
import com.example.foodshare.database.DatabaseHelper;

import java.util.List;

public class DonationAdapter extends RecyclerView.Adapter<DonationAdapter.ViewHolder> {
    List<Donation> donationList;
    boolean isOwner;
    public DonationAdapter(List<Donation> donationList,boolean isOwner){

        this.donationList = donationList;
        this.isOwner = isOwner;
    }
    public static class ViewHolder extends RecyclerView.ViewHolder{
        TextView foodName, category, quantity, expiry, price;
        Button deleteBtn, editBtn;
        public ViewHolder(View itemView){
            super(itemView);

            foodName = itemView.findViewById(R.id.txtFoodName);
            category=itemView.findViewById(R.id.txtCategory);
            quantity=itemView.findViewById(R.id.txtQuantity);
            expiry= itemView.findViewById(R.id.txtExpiry);
            price = itemView.findViewById(R.id.txtPrice);

            deleteBtn = itemView.findViewById(R.id.btnDelete);
            editBtn = itemView.findViewById(R.id.btnEdit);
        }
    }
    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType){

        View view= LayoutInflater.from(parent.getContext())
                .inflate(R.layout.donation_item,parent,false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder,int position){

        Donation donation=donationList.get(position);

        holder.foodName.setText(donation.foodName);
        holder.category.setText("Category: " +donation.category);
        holder.quantity.setText("Quantity: " +donation.quantity);
        holder.expiry.setText("Expiry: " +donation.expiryDate);

        //PRICE BADGE
        if(donation.priceType.equals("FREE")){
            holder.price.setText("FREE");
            holder.price.setTextColor(android.graphics.Color.GREEN);
        }else{
            holder.price.setText("Discount: $" + donation.price);
            holder.price.setTextColor(android.graphics.Color.RED);
        }

        // OWNER ROLE CONTROL
        if(!isOwner){
            holder.editBtn.setVisibility(View.GONE);
            holder.deleteBtn.setVisibility(View.GONE);
        } else {
            holder.editBtn.setVisibility(View.VISIBLE);
            holder.deleteBtn.setVisibility(View.VISIBLE);
        }



        //edit donation
        holder.editBtn.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) {
                Intent intent = new Intent(v.getContext(), EditDonationActivity.class);
                intent.putExtra("DONATION_ID", donationList.get(pos).id);
                v.getContext().startActivity(intent);
            }
        });

        //Delete Donation
        holder.deleteBtn.setOnClickListener(v -> {

            DatabaseHelper db = new DatabaseHelper(v.getContext());
            int pos = holder.getBindingAdapterPosition();

            if(pos != RecyclerView.NO_POSITION){
                db.deleteDonation(donationList.get(pos).id);
                donationList.remove(pos);
                notifyItemRemoved(pos);
            }
        });
    }

    @Override
    public int getItemCount(){
        return donationList.size();
    }
}
