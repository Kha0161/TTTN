package com.demo.glitchnameart;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;
import androidx.viewpager.widget.ViewPager;

import com.demo.glitchnameart.adpater.PagerAdapter;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.io.File;
import java.io.FileOutputStream;


public class MyworkShow extends Activity {
    ImageView back;
    ImageView bd;
    int current_item;
    ImageView delete;
    Typeface font;
    int h;
    PagerAdapter myCustomPagerAdapter;
    ImageView share;
    TextView title;
    ViewPager viewPager;
    int w;
    
    ProgressDialog progressDialog;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.myworkshow);

        getWindow().addFlags(1024);
        this.w = getResources().getDisplayMetrics().widthPixels;
        this.h = getResources().getDisplayMetrics().heightPixels;

        this.delete = (ImageView) findViewById(R.id.delete);
        this.share = (ImageView) findViewById(R.id.share);
        this.back = (ImageView) findViewById(R.id.back);
        this.bd = (ImageView) findViewById(R.id.bd);
        this.viewPager = (ViewPager) findViewById(R.id.viewPager);
        this.myCustomPagerAdapter = new PagerAdapter(this, MyWork.photo);
        this.viewPager.setAdapter(this.myCustomPagerAdapter);
        this.viewPager.setCurrentItem(MyWork.pos);
        this.title = (TextView) findViewById(R.id.title);
        this.font = Typeface.createFromAsset(getAssets(), "A_HELR45W.ttf");
        this.title.setTypeface(this.font);
        
        this.back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                MyworkShow.this.onBackPressed();
            }
        });
        
        this.delete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View arg0) {
                AlertDialog.Builder alert = new AlertDialog.Builder(MyworkShow.this);
                alert.setTitle("Xác nhận xóa!");
                alert.setMessage("Bạn có chắc chắn muốn xóa tác phẩm này?");
                alert.setPositiveButton("CÓ", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        deleteFromFirebase();
                    }
                });
                alert.setNegativeButton("KHÔNG", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                    }
                });
                alert.show();
            }
        });
        
        this.share.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View arg0) {
                shareImage();
            }
        });
        
        setLayout();
    }

    private void shareImage() {
        try {
            int pos = viewPager.getCurrentItem();
            String base64Data = MyWork.photo.get(pos);
            
            if (base64Data.contains(",")) {
                base64Data = base64Data.split(",")[1];
            }
            
            byte[] decodedString = Base64.decode(base64Data, Base64.DEFAULT);
            Bitmap bitmap = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);

            // Lưu vào file tạm trong cache của ứng dụng
            File cachePath = new File(getCacheDir(), "images");
            cachePath.mkdirs();
            File file = new File(cachePath, "shared_image.png");
            FileOutputStream stream = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
            stream.close();

            // Lấy URI thông qua FileProvider
            Uri contentUri = FileProvider.getUriForFile(this, getPackageName() + ".provider", file);

            if (contentUri != null) {
                // Sử dụng Intent chia sẻ mặc định của hệ thống Android
                Intent shareIntent = new Intent();
                shareIntent.setAction(Intent.ACTION_SEND);
                shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION); // Cấp quyền đọc file cho ứng dụng nhận
                shareIntent.setDataAndType(contentUri, getContentResolver().getType(contentUri));
                shareIntent.putExtra(Intent.EXTRA_STREAM, contentUri);
                shareIntent.setType("image/png");
                
                // Mở bảng chọn ứng dụng (Share Sheet) của hệ thống
                startActivity(Intent.createChooser(shareIntent, "Chia sẻ tác phẩm của bạn"));
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Không thể chia sẻ ảnh: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteFromFirebase() {
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Đang xóa khỏi tài khoản...");
        progressDialog.show();

        final int pos = viewPager.getCurrentItem();
        final String currentImageUrl = MyWork.photo.get(pos);
        
        FirebaseAuth auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() == null) {
            progressDialog.dismiss();
            return;
        }
        
        String userId = auth.getCurrentUser().getUid();
        DatabaseReference dbRef = FirebaseDatabase.getInstance().getReference("works").child(userId);
        
        dbRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                boolean found = false;
                for (DataSnapshot ds : snapshot.getChildren()) {
                    WorkModel wm = ds.getValue(WorkModel.class);
                    if (wm != null && currentImageUrl.equals(wm.imageUrl)) {
                        ds.getRef().removeValue().addOnCompleteListener(new OnCompleteListener<Void>() {
                            @Override
                            public void onComplete(@NonNull Task<Void> task) {
                                progressDialog.dismiss();
                                if (task.isSuccessful()) {
                                    Toast.makeText(MyworkShow.this, "Đã xóa thành công", Toast.LENGTH_SHORT).show();
                                    MyWork.photo.remove(pos);
                                    setViewPager(pos);
                                } else {
                                    Toast.makeText(MyworkShow.this, "Lỗi khi xóa", Toast.LENGTH_SHORT).show();
                                }
                            }
                        });
                        found = true;
                        break;
                    }
                }
                if (!found) {
                    progressDialog.dismiss();
                    Toast.makeText(MyworkShow.this, "Không tìm thấy dữ liệu để xóa", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                progressDialog.dismiss();
                Toast.makeText(MyworkShow.this, "Lỗi: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    void setViewPager(int current_item) {
        this.myCustomPagerAdapter = new PagerAdapter(this, MyWork.photo);
        this.viewPager.setAdapter(this.myCustomPagerAdapter);
        if (MyWork.photo.size() == 0) {
            onBackPressed();
        } else if (current_item > MyWork.photo.size() - 1) {
            this.viewPager.setCurrentItem(current_item - 1);
        } else if (current_item == 0) {
            this.viewPager.setCurrentItem(0);
        } else {
            this.viewPager.setCurrentItem(current_item);
        }
    }

    void setLayout() {
        RelativeLayout.LayoutParams params1 = new RelativeLayout.LayoutParams((this.w * 102) / 1080, (this.h * 102) / 1920);
        params1.addRule(15);
        params1.setMargins((this.w * 30) / 1080, 0, 0, 0);
        this.back.setLayoutParams(params1);
        RelativeLayout.LayoutParams params2 = new RelativeLayout.LayoutParams((this.w * 272) / 1080, (this.h * 70) / 1920);
        params2.addRule(13);
        this.share.setLayoutParams(params2);
        this.delete.setLayoutParams(params2);
        LinearLayout.LayoutParams params3 = new LinearLayout.LayoutParams((this.w * 15) / 1080, (this.h * 95) / 1920);
        params3.gravity = 16;
        this.bd.setLayoutParams(params3);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }
}
