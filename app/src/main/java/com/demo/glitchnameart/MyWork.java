package com.demo.glitchnameart;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;

import com.demo.glitchnameart.adpater.GalleryAdapter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;


public class MyWork extends Activity {
    public static ArrayList<String> photo = new ArrayList<>();
    public static int pos;
    GalleryAdapter adapter;
    ImageView back;
    Typeface font;
    GridView gridview;
    int h;
    TextView title;
    int w;
    
    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.mywork);

        getWindow().addFlags(1024);
        this.w = getResources().getDisplayMetrics().widthPixels;
        this.h = getResources().getDisplayMetrics().heightPixels;
        this.font = Typeface.createFromAsset(getAssets(), "A_HELR45W.ttf");
        
        this.gridview = (GridView) findViewById(R.id.gridview);
        this.back = (ImageView) findViewById(R.id.back);
        this.title = (TextView) findViewById(R.id.title);
        this.title.setTypeface(this.font);
        
        this.back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                MyWork.this.onBackPressed();
            }
        });
        
        photo.clear();
        this.adapter = new GalleryAdapter(this, photo);
        this.gridview.setAdapter(this.adapter);
        
        loadWorksFromFirebase();

        this.gridview.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                MyWork.pos = position;
                MyWork.this.startActivity(new Intent(MyWork.this.getApplicationContext(), MyworkShow.class));
            }
        });
        
        setLayout();
    }

    private void loadWorksFromFirebase() {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() == null) return;

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Đang tải sản phẩm...");
        progressDialog.show();

        DatabaseReference dbRef = FirebaseDatabase.getInstance().getReference("works").child(auth.getCurrentUser().getUid());
        dbRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                progressDialog.dismiss();
                photo.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    WorkModel work = data.getValue(WorkModel.class);
                    if (work != null) {
                        photo.add(0, work.imageUrl); // Add new works at the top
                    }
                }
                adapter.notifyDataSetChanged();
                if (photo.isEmpty()) {
                    Toast.makeText(MyWork.this, "Bạn chưa có sản phẩm nào", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                progressDialog.dismiss();
                Toast.makeText(MyWork.this, "Lỗi: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    void setLayout() {
        RelativeLayout.LayoutParams params1 = new RelativeLayout.LayoutParams((this.w * 102) / 1080, (this.h * 102) / 1920);
        params1.addRule(15);
        params1.setMargins((this.w * 30) / 1080, 0, 0, 0);
        this.back.setLayoutParams(params1);
    }
}
