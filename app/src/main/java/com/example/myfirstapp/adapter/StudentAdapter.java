package com.example.myfirstapp.adapter;

import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myfirstapp.R;
import com.example.myfirstapp.StudentListActivity;
import com.example.myfirstapp.model.Student;

import java.io.File;
import java.util.List;

public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.StudentViewHolder> {
    private List<Student> studentList;
    private StudentListActivity activity; // Thêm reference đến Activity

    public StudentAdapter(List<Student> studentList, StudentListActivity activity) {
        this.studentList = studentList;
        this.activity = activity;
    }

    @NonNull
    @Override
    public StudentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        //Tạo view từ layout student_item
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.student_item, parent, false);
        return new StudentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StudentViewHolder holder, int position) {
        //Lấy sinh viên tại vị trí position
        Student student = studentList.get(position);

        //Gán dữ liệu vào các view
        holder.tvName.setText(student.getName());
        holder.tvId.setText("MSSV: " + student.getStudentId());
        holder.tvAge.setText("Tuổi: " + student.getAge());
        holder.tvClass.setText("Lớp: " + student.getClassName());

        // Hiển thị ảnh
        if (student.getPhotoPath() != null && !student.getPhotoPath().isEmpty()) {
            File imgFile = new File(student.getPhotoPath());
            if (imgFile.exists()) {
                android.graphics.Bitmap bitmap = BitmapFactory.decodeFile(imgFile.getAbsolutePath());
                holder.ivPhoto.setImageBitmap(bitmap);
            } else {
                holder.ivPhoto.setImageResource(android.R.drawable.ic_menu_gallery);
            }
        } else {
            holder.ivPhoto.setImageResource(android.R.drawable.ic_menu_gallery);
        }

        // Thêm animation
        setAnimation(holder.itemView, position);

        // Xử lý click vào item
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showStudentDetails(student);
            }
        });
        // Xử lý nút xóa
        holder.btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int currentPosition = holder.getAdapterPosition();
                if (currentPosition != RecyclerView.NO_POSITION) {
                    activity.deleteStudent(student.getStudentId(), currentPosition);
                }
            }
        });
    }
    // Thêm method animation
    private int lastPosition = -1;

    private void setAnimation(View viewToAnimate, int position) {
        if (position > lastPosition) {
            android.view.animation.Animation animation = android.view.animation.AnimationUtils
                    .loadAnimation(activity, R.anim.item_animation);
            viewToAnimate.startAnimation(animation);
            lastPosition = position;
        }
    }
    @Override
    public int getItemCount() {
        return studentList.size();
    }

    // Hiển thị chi tiết sinh viên
    private void showStudentDetails(Student student) {
        String details = "📋 THÔNG TIN CHI TIẾT\n\n" +
                "👤 Họ tên: " + student.getName() + "\n" +
                "🆔 MSSV: " + student.getStudentId() + "\n" +
                "🎂 Tuổi: " + student.getAge() + "\n" +
                "🏫 Lớp: " + student.getClassName();

        new androidx.appcompat.app.AlertDialog.Builder(activity)
                .setTitle("Thông tin sinh viên")
                .setMessage(details)
                .setPositiveButton("Đóng", null)
                .setNeutralButton("Sửa", (dialog, which) -> {
                    int position = studentList.indexOf(student);
                    activity.editStudent(student, position);
                })
                .show();
    }
    // Phương thức xóa item
    public void removeItem(int position) {
        studentList.remove(position);
        notifyItemRemoved(position);
        notifyItemRangeChanged(position, studentList.size());
    }
    // Phương thức thêm item
    public void addItem(Student student) {
        studentList.add(student);
        notifyItemInserted(studentList.size() - 1);
    }

    // ViewHolder class - Giữ reference của các view
    public static class StudentViewHolder extends RecyclerView.ViewHolder{
        TextView tvName, tvId, tvAge, tvClass;
        Button btnDelete;
        ImageView ivPhoto;

        public StudentViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvStudentName);
            tvId = itemView.findViewById(R.id.tvStudentId);
            tvAge = itemView.findViewById(R.id.tvStudentAge);
            tvClass = itemView.findViewById(R.id.tvStudentClass);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            ivPhoto = itemView.findViewById(R.id.ivStudentPhoto); // Thêm
        }
    }
}
