package com.diovar.logidesignai;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ChatViewHolder> {

    private final List<ChatMessage> messageList;

    public ChatAdapter(List<ChatMessage> messageList) {
        this.messageList = messageList;
    }

    @NonNull
    @Override
    public ChatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_chat_message, parent, false);
        return new ChatViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChatViewHolder holder, int position) {
        ChatMessage message = messageList.get(position);

        if (message.getType() == ChatMessage.TYPE_USER) {
            holder.layoutUserMessage.setVisibility(View.VISIBLE);
            holder.layoutAiMessage.setVisibility(View.GONE);
            holder.tvUserMessage.setText(message.getText());
        } else {
            holder.layoutUserMessage.setVisibility(View.GONE);
            holder.layoutAiMessage.setVisibility(View.VISIBLE);
            String cleanText = message.getText() != null ? message.getText().replace("**", "") : "";
            holder.tvAiMessage.setText(cleanText);

            if (message.isWebsiteReady()) {
                holder.layoutBtnOpenWebsite.setVisibility(View.VISIBLE);
                holder.layoutBtnOpenWebsite.setOnClickListener(v -> {
                    android.content.Context ctx = v.getContext();
                    android.content.Intent intent = new android.content.Intent(ctx, PreviewActivity.class);
                    intent.putExtra(PreviewActivity.EXTRA_NICHE, message.getNiche());
                    intent.putExtra(PreviewActivity.EXTRA_NOMBRE, message.getBusinessName());
                    intent.putExtra(PreviewActivity.EXTRA_TELEFONO, message.getPhone());
                    intent.putExtra(PreviewActivity.EXTRA_DIRECCION, message.getAddress());
                    intent.putExtra(PreviewActivity.EXTRA_SERVICIOS, message.getServices());
                    ctx.startActivity(intent);
                });
            } else {
                holder.layoutBtnOpenWebsite.setVisibility(View.GONE);
            }
        }
    }

    @Override
    public int getItemCount() {
        return messageList.size();
    }

    static class ChatViewHolder extends RecyclerView.ViewHolder {
        LinearLayout layoutUserMessage;
        TextView tvUserMessage;
        LinearLayout layoutAiMessage;
        TextView tvAiMessage;
        LinearLayout layoutBtnOpenWebsite;

        public ChatViewHolder(@NonNull View itemView) {
            super(itemView);
            layoutUserMessage = itemView.findViewById(R.id.layoutUserMessage);
            tvUserMessage = itemView.findViewById(R.id.tvUserMessage);
            layoutAiMessage = itemView.findViewById(R.id.layoutAiMessage);
            tvAiMessage = itemView.findViewById(R.id.tvAiMessage);
            layoutBtnOpenWebsite = itemView.findViewById(R.id.layoutBtnOpenWebsite);
        }
    }
}
