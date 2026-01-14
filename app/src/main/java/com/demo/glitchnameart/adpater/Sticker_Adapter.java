package com.demo.glitchnameart.adpater;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;

import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.demo.glitchnameart.R;

import com.demo.glitchnameart.MainActivity;
import com.demo.glitchnameart.imageview.RoundedImageView;


public class Sticker_Adapter extends RecyclerView.Adapter<Sticker_Adapter.MyViewHolder> {
    Context mContext;
    int pos = -1;
    String[] sc;

    public Sticker_Adapter(Context context, String[] sc) {
        this.mContext = context;
        this.sc = sc;
    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.effect_adapter, parent, false);
        MyViewHolder holder = new MyViewHolder(v);
        return holder;
    }

    @Override
    public void onBindViewHolder(MyViewHolder holder, final int position) {
        int w = this.mContext.getResources().getDisplayMetrics().widthPixels;
        RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams((w * 175) / 1080, (w * 175) / 1080);
        holder.top_img.setLayoutParams(params);
        holder.bg_img.setLayoutParams(params);
        RelativeLayout.LayoutParams params1 = new RelativeLayout.LayoutParams((w * 150) / 1080, (w * 150) / 1080);
        params1.addRule(13);
        holder.img.setLayoutParams(params1);
        Glide.with(this.mContext).load(Uri.parse("file:///android_asset/sticker/" + this.sc[position])).into(holder.img);
        holder.bg_img.setVisibility(View.VISIBLE);
        if (this.pos == position) {
            holder.top_img.setVisibility(View.VISIBLE);
        } else {
            holder.top_img.setVisibility(View.GONE);
        }
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View arg0) {
                Sticker_Adapter.this.pos = position;
                ((MainActivity) Sticker_Adapter.this.mContext).setStricker(position);
                Sticker_Adapter.this.notifyDataSetChanged();
            }
        });
    }

    @Override
    public int getItemCount() {
        return this.sc.length;
    }

    public static class MyViewHolder extends RecyclerView.ViewHolder {
        public ImageView bg_img;
        public RoundedImageView img;
        public ImageView top_img;
        RelativeLayout main_lay;

        public MyViewHolder(View itemView) {
            super(itemView);
            this.main_lay = (RelativeLayout) itemView.findViewById(R.id.main_lay);
            this.img = (RoundedImageView) itemView.findViewById(R.id.img);
            this.top_img = (ImageView) itemView.findViewById(R.id.top_img);
            this.bg_img = (ImageView) itemView.findViewById(R.id.bg_img);
        }
    }
}
