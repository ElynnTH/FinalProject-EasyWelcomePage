package com.example.foodshare.main;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.foodshare.R;

import java.util.List;

public class NoticeAdapter extends RecyclerView.Adapter<NoticeAdapter.ViewHolder> {

    List<NoticeItem> noticeList;
    int personID;

    public NoticeAdapter(List<NoticeItem> noticeList, int personID) {
        this.noticeList = noticeList;
        this.personID = personID;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtNoticeMessage, txtNoticeTime, txtNoticeRead;

        public ViewHolder(View itemView) {
            super(itemView);
            txtNoticeMessage = itemView.findViewById(R.id.txtNoticeMessage);
            txtNoticeTime = itemView.findViewById(R.id.txtNoticeTime);
            txtNoticeRead = itemView.findViewById(R.id.txtNoticeRead);
        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_notice, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        NoticeItem item = noticeList.get(position);

        holder.txtNoticeMessage.setText(item.message);
        holder.txtNoticeTime.setText("Time: " + item.createTime);

        if (item.isRead == 0) {
            holder.txtNoticeRead.setText("Unread");
            holder.txtNoticeRead.setVisibility(View.VISIBLE);
        } else {
            holder.txtNoticeRead.setText("Read");
            holder.txtNoticeRead.setVisibility(View.VISIBLE);
        }

        holder.itemView.setOnClickListener(v -> {

            android.content.Intent intent =
                    new android.content.Intent(v.getContext(), RequestDecisionActivity.class);

            intent.putExtra("PERSON_ID", personID);
            intent.putExtra("DONATION_ID", item.donationID);

            v.getContext().startActivity(intent);

        });
    }

    @Override
    public int getItemCount() {
        return noticeList.size();
    }
}