package com.example.lab8;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Locale;

public class ActorAdapter extends RecyclerView.Adapter<ActorAdapter.ActorViewHolder>{

    public ActorAdapter(ArrayList<Actor> actors, OnActorListener listener) {
        this.actors = actors;
        this.listener = listener;
    }

    public interface OnActorListener {
        void onActorClick(int position);
        void onFamousChanged(int position, boolean famous);
    }

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.US);

    private final ArrayList<Actor> actors;
    private final OnActorListener listener;

    @NonNull
    @Override
    public ActorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_actor, parent, false);
        return new ActorViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ActorViewHolder holder, int position) {
        Actor actor = actors.get(position);
        holder.tvName.setText(actor.getName());
        holder.tvCitizenship.setText(actor.getCitizenship());
        holder.tvBirth.setText(holder.itemView.getContext().getString(R.string.actor_born, actor.getDateOfBirth().format(FMT)));

        holder.cbFamous.setOnCheckedChangeListener(null);
        holder.cbFamous.setChecked(actor.isHollywoodFamous());
        holder.cbFamous.setOnCheckedChangeListener((button, isChecked) ->{
            int pos = holder.getBindingAdapterPosition();
            if(pos != RecyclerView.NO_POSITION) {
                listener.onFamousChanged(pos, isChecked);
            }
        });

        Glide.with(holder.itemView.getContext())
                .load(actor.getImageUrl())
                .placeholder(android.R.drawable.ic_menu_report_image)
                .centerCrop()
                .into(holder.ivPhoto);

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int pos = holder.getBindingAdapterPosition();
                if(pos != RecyclerView.NO_POSITION) {
                    listener.onActorClick(position);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return actors.size();
    }

    static class ActorViewHolder extends RecyclerView.ViewHolder {

        final ImageView ivPhoto;
        final TextView tvName, tvCitizenship, tvBirth;
        final CheckBox cbFamous;
        public ActorViewHolder(@NonNull View itemView) {
            super(itemView);

            ivPhoto = itemView.findViewById(R.id.ivPhoto);
            tvName = itemView.findViewById(R.id.tvActorName);
            tvCitizenship = itemView.findViewById(R.id.tvCitizenship);
            tvBirth = itemView.findViewById(R.id.tvBirth);
            cbFamous = itemView.findViewById(R.id.cbFamous);
        }
    }
}
