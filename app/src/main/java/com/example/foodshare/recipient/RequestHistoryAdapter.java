package com.example.foodshare.recipient;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.foodshare.R;

import java.util.List;

public class RequestHistoryAdapter extends RecyclerView.Adapter<RequestHistoryAdapter.ViewHolder> {

    List<RequestItem> requestList;

    public RequestHistoryAdapter(List<RequestItem> requestList){
        this.requestList = requestList;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder{
        CardView cardRequest;
        TextView txtFoodName, txtCategory, txtStatus, txtRequestType, txtDate, txtDonor, txtPrice;

        public ViewHolder(View itemView){
            super(itemView);
            cardRequest = itemView.findViewById(R.id.cardRequest);
            txtFoodName = itemView.findViewById(R.id.txtFoodName);
            txtCategory = itemView.findViewById(R.id.txtCategory);
            txtStatus = itemView.findViewById(R.id.txtStatus);
            txtRequestType = itemView.findViewById(R.id.txtRequestType);
            txtDate = itemView.findViewById(R.id.txtDate);
            txtDonor = itemView.findViewById(R.id.txtDonor);
            txtPrice = itemView.findViewById(R.id.txtPrice);
        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType){
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_request_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position){
        RequestItem item = requestList.get(position);

        holder.txtFoodName.setText(item.foodName);
        holder.txtCategory.setText("Category: " + item.categoryName);
        holder.txtRequestType.setText("Method: " + item.requestType);
        holder.txtDate.setText("Requested on: " + item.requestDate);
        holder.txtDonor.setText("Donor: " + item.donorName);

        if("FREE".equalsIgnoreCase(item.priceType)){
            holder.txtPrice.setText("FREE");
        } else {
            holder.txtPrice.setText("Discount: $" + item.price);
        }

        holder.txtStatus.setText("Status: " + item.requestStatus);
    }

    @Override
    public int getItemCount(){
        return requestList.size();
    }
}