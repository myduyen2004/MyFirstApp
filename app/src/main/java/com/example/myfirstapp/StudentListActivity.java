package com.example.myfirstapp;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import android.widget.SearchView;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myfirstapp.adapter.StudentAdapter;
import com.example.myfirstapp.database.DatabaseHelper;
import com.example.myfirstapp.model.Student;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class StudentListActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private StudentAdapter adapter;
    private List<Student> studentList;
    private Button btnAddStudent;
    private TextView tvCurrentUser, tvTotalStudents;
    private String currentUsername;
    private DatabaseHelper databaseHelper; // Thêm database helper

    private SearchView searchView;
    private List<Student> originalList; // Lưu danh sách gốc

    // Biến cho Camera & Gallery
    private String currentPhotoPath = null;
    private static final int PICK_IMAGE_REQUEST = 1;
    private ImageView ivPhotoPreview;
    private ActivityResultLauncher<Intent> cameraLauncher;
    private ActivityResultLauncher<Intent> galleryLauncher;
    private static final int PERMISSION_REQUEST_CODE = 100;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_list);

        // Khởi tạo database helper
        databaseHelper = new DatabaseHelper(this);

        //Ánh xạ views
        recyclerView = findViewById(R.id.recyclerView);
        btnAddStudent = findViewById(R.id.btnAddStudent);
        tvCurrentUser = findViewById(R.id.tvCurrentUser);
        tvTotalStudents = findViewById(R.id.tvTotalStudents);
        searchView = findViewById(R.id.searchView);
        setupSearchView();
        // Nhận username từ HomeActivity
        Intent intent = getIntent();
        currentUsername = intent.getStringExtra("USERNAME");
        tvCurrentUser.setText("Người dùng: " + currentUsername);

        // Load dữ liệu từ database
        loadStudentsFromDatabase();

//        // Khởi tạo danh sách sinh viên mẫu
//        initStudentList();

        // Setup RecyclerView
        adapter = new StudentAdapter(studentList, this); // Truyền thêm context
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // Cập nhật số lượng sinh viên
        updateTotalStudents();

        // Xử lý nút thêm sinh viên
        btnAddStudent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAddStudentDialog();
            }
        });
        // Khởi tạo launchers
        setupActivityResultLaunchers();

    }

    // Load dữ liệu từ database
    private void loadStudentsFromDatabase() {
        studentList = databaseHelper.getAllStudents();

        // Nếu database rỗng, thêm dữ liệu mẫu
        if (studentList.isEmpty()) {
            addSampleData();
            studentList = databaseHelper.getAllStudents();
        }
    }

    // Thêm dữ liệu mẫu lần đầu
    private void addSampleData() {
        databaseHelper.addStudent(new Student("Nguyễn Văn An", "SV001", 20, "CNTT1"));
        databaseHelper.addStudent(new Student("Trần Thị Bình", "SV002", 21, "CNTT1"));
        databaseHelper.addStudent(new Student("Lê Văn Cường", "SV003", 19, "CNTT2"));
        databaseHelper.addStudent(new Student("Phạm Thị Dung", "SV004", 22, "CNTT2"));
        databaseHelper.addStudent(new Student("Hoàng Văn Em", "SV005", 20, "CNTT3"));
    }
    // Cập nhật tổng số sinh viên
    private void updateTotalStudents() {
        int count = databaseHelper.getStudentCount();
        tvTotalStudents.setText("Tổng số sinh viên: " + count);
    }
    // Hiển thị dialog thêm sinh viên
    private void showAddStudentDialog() {
        View dialogView = LayoutInflater.from(this)
                .inflate(R.layout.dialog_add_student, null);

        EditText etName = dialogView.findViewById(R.id.etDialogName);
        EditText etId = dialogView.findViewById(R.id.etDialogId);
        EditText etAge = dialogView.findViewById(R.id.etDialogAge);
        EditText etClass = dialogView.findViewById(R.id.etDialogClass);
        ivPhotoPreview = dialogView.findViewById(R.id.ivPhotoPreview);
        Button btnCamera = dialogView.findViewById(R.id.btnCamera);
        Button btnGallery = dialogView.findViewById(R.id.btnGallery);

        // Reset photo path
        currentPhotoPath = null;

        // THÊM LOG ĐỂ DEBUG
        android.util.Log.d("AddStudent", "ivPhotoPreview = " + ivPhotoPreview);

        // Xử lý nút Camera
        btnCamera.setOnClickListener(v -> {
            if (checkPermissions()) {
                openCamera();
            } else {
                requestPermissions();
            }
        });

        // Xử lý nút Gallery
        btnGallery.setOnClickListener(v -> {
            if (checkPermissions()) {
                openGallery();
            } else {
                requestPermissions();
            }
        });

        new AlertDialog.Builder(this)
                .setTitle("➕ Thêm sinh viên mới")
                .setView(dialogView)
                .setPositiveButton("Thêm", (dialog, which) -> {
                    String name = etName.getText().toString().trim();
                    String id = etId.getText().toString().trim();
                    String ageStr = etAge.getText().toString().trim();
                    String className = etClass.getText().toString().trim();

                    // Validation
                    if (name.isEmpty() || id.isEmpty() || ageStr.isEmpty() || className.isEmpty()) {
                        Toast.makeText(this,
                                "⚠️ Vui lòng điền đầy đủ thông tin!",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Kiểm tra trùng MSSV
                    if (databaseHelper.isStudentExists(id)) {
                        Toast.makeText(this,
                                "⚠️ Mã sinh viên đã tồn tại!",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int age = Integer.parseInt(ageStr);
                    Student newStudent = new Student(name, id, age, className, currentPhotoPath);

                    // Thêm vào database
                    long result = databaseHelper.addStudent(newStudent);

                    if (result != -1) {
                        adapter.addItem(newStudent);
                        recyclerView.smoothScrollToPosition(studentList.size() - 1);
                        updateTotalStudents();
                        Toast.makeText(this,
                                "✅ Đã thêm " + name,
                                Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this,
                                "❌ Lỗi khi thêm sinh viên!",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    // Method để xóa sinh viên (sẽ được gọi từ Adapter)
    public void deleteStudent(String studentId, int position){
        new AlertDialog.Builder(this)
                .setTitle("⚠️ Xác nhận xóa")
                .setMessage("Bạn có chắc muốn xóa sinh viên này?")
                .setPositiveButton("Xóa", (dialog, which)-> {
                    int result = databaseHelper.deleteStudent(studentId);
                    if (result > 0) {
                        adapter.removeItem(position);
                        updateTotalStudents();
                        Toast.makeText(this,
                                "✅ Đã xóa sinh viên",
                                Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this,
                                "❌ Lỗi khi xóa!",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    // Method sửa sinh viên
    public void editStudent(Student student, int position) {
        View dialogView = LayoutInflater.from(this)
                .inflate(R.layout.dialog_edit_student, null);

        EditText etName = dialogView.findViewById(R.id.etEditName);
        EditText etId = dialogView.findViewById(R.id.etEditId);
        EditText etAge = dialogView.findViewById(R.id.etEditAge);
        EditText etClass = dialogView.findViewById(R.id.etEditClass);
        ImageView ivEditPhoto = dialogView.findViewById(R.id.ivEditPhotoPreview);
        Button btnEditCamera = dialogView.findViewById(R.id.btnEditCamera);
        Button btnEditGallery = dialogView.findViewById(R.id.btnEditGallery);

        // Điền dữ liệu hiện tại
        etName.setText(student.getName());
        etId.setText(student.getStudentId());
        etAge.setText(String.valueOf(student.getAge()));
        etClass.setText(student.getClassName());

        // Hiển thị ảnh hiện tại
        currentPhotoPath = student.getPhotoPath();
        if (currentPhotoPath != null && !currentPhotoPath.isEmpty()) {
            File imgFile = new File(currentPhotoPath);
            if (imgFile.exists()) {
                Bitmap bitmap = BitmapFactory.decodeFile(imgFile.getAbsolutePath());
                ivEditPhoto.setImageBitmap(bitmap);
            }
        }

        ivPhotoPreview = ivEditPhoto; // Set reference cho preview

        // Xử lý Camera
        btnEditCamera.setOnClickListener(v -> {
            if (checkPermissions()) {
                openCamera();
            } else {
                requestPermissions();
            }
        });

        // Xử lý Gallery
        btnEditGallery.setOnClickListener(v -> {
            if (checkPermissions()) {
                openGallery();
            } else {
                requestPermissions();
            }
        });

        new AlertDialog.Builder(this)
                .setTitle("✏️ Sửa thông tin sinh viên")
                .setView(dialogView)
                .setPositiveButton("Lưu", (dialog, which) -> {
                    String name = etName.getText().toString().trim();
                    String ageStr = etAge.getText().toString().trim();
                    String className = etClass.getText().toString().trim();

                    if (name.isEmpty() || ageStr.isEmpty() || className.isEmpty()) {
                        Toast.makeText(this,
                                "⚠️ Vui lòng điền đầy đủ thông tin!",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int age = Integer.parseInt(ageStr);

                    // Cập nhật object
                    student.setName(name);
                    student.setAge(age);
                    student.setClassName(className);
                    student.setPhotoPath(currentPhotoPath);

                    // Cập nhật database
                    int result = databaseHelper.updateStudent(student);

                    if (result > 0) {
                        adapter.notifyItemChanged(position);
                        Toast.makeText(this,
                                "✅ Đã cập nhật thông tin",
                                Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this,
                                "❌ Lỗi khi cập nhật!",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
    // Thêm method setupSearchView()
    private void setupSearchView() {
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterStudents(newText);
                return true;
            }
        });
    }
    // Method lọc sinh viên
    private void filterStudents(String query) {
        if (originalList == null) {
            originalList = new ArrayList<>(studentList);
        }

        if (query.isEmpty()) {
            // Hiển thị tất cả
            studentList.clear();
            studentList.addAll(originalList);
        } else {
            // Lọc theo tên hoặc MSSV
            List<Student> filteredList = new ArrayList<>();
            for (Student student : originalList) {
                if (student.getName().toLowerCase().contains(query.toLowerCase()) ||
                        student.getStudentId().toLowerCase().contains(query.toLowerCase())) {
                    filteredList.add(student);
                }
            }
            studentList.clear();
            studentList.addAll(filteredList);
        }

        adapter.notifyDataSetChanged();

        // Cập nhật số lượng hiển thị
        if (query.isEmpty()) {
            tvTotalStudents.setText("Tổng số sinh viên: " + databaseHelper.getStudentCount());
        } else {
            tvTotalStudents.setText("Tìm thấy: " + studentList.size() + " sinh viên");
        }
    }
    // Override method onCreateOptionsMenu
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_student_list, menu);
        return true;
    }
    // Override method onOptionsItemSelected
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_delete_all) {
            showDeleteAllDialog();
            return true;
        } else if (id == R.id.action_refresh) {
            refreshStudentList();
            return true;
        } else if (id == R.id.action_stats) {
            showStatistics();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
    // Dialog xóa tất cả
    private void showDeleteAllDialog() {
        new AlertDialog.Builder(this)
                .setTitle("⚠️ CẢNH BÁO")
                .setMessage("Bạn có chắc muốn xóa TẤT CẢ sinh viên?\n\nHành động này không thể hoàn tác!")
                .setPositiveButton("Xóa tất cả", (dialog, which) -> {
                    databaseHelper.deleteAllStudents();
                    studentList.clear();
                    if (originalList != null) {
                        originalList.clear();
                    }
                    adapter.notifyDataSetChanged();
                    updateTotalStudents();
                    Toast.makeText(this,
                            "✅ Đã xóa tất cả sinh viên",
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    // Làm mới danh sách
    private void refreshStudentList() {
        loadStudentsFromDatabase();
        adapter = new StudentAdapter(studentList, this);
        recyclerView.setAdapter(adapter);
        updateTotalStudents();
        searchView.setQuery("", false);
        searchView.clearFocus();
        Toast.makeText(this,
                "🔄 Đã làm mới danh sách",
                Toast.LENGTH_SHORT).show();
    }

    // Hiển thị thống kê
    private void showStatistics() {
        int total = databaseHelper.getStudentCount();

        // Tính tuổi trung bình
        int totalAge = 0;
        for (Student student : studentList) {
            totalAge += student.getAge();
        }
        double avgAge = total > 0 ? (double) totalAge / total : 0;

        // Đếm số lượng theo lớp
        String classStats = getClassStatistics();

        String stats = "📊 THỐNG KÊ SINH VIÊN\n\n" +
                "👥 Tổng số sinh viên: " + total + "\n" +
                "📈 Tuổi trung bình: " + String.format("%.1f", avgAge) + "\n\n" +
                "🏫 Thống kê theo lớp:\n" + classStats;

        new AlertDialog.Builder(this)
                .setTitle("Thống kê")
                .setMessage(stats)
                .setPositiveButton("Đóng", null)
                .show();
    }
    // Thống kê theo lớp
    private String getClassStatistics() {
        List<Student> allStudents = databaseHelper.getAllStudents();

        // Đếm số sinh viên mỗi lớp
        java.util.Map<String, Integer> classCount = new java.util.HashMap<>();
        for (Student student : allStudents) {
            String className = student.getClassName();
            classCount.put(className, classCount.getOrDefault(className, 0) + 1);
        }

        // Tạo chuỗi kết quả
        StringBuilder result = new StringBuilder();
        for (java.util.Map.Entry<String, Integer> entry : classCount.entrySet()) {
            result.append("   • ")
                    .append(entry.getKey())
                    .append(": ")
                    .append(entry.getValue())
                    .append(" sinh viên\n");
        }

        return result.toString();
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Không cần close database ở đây vì mỗi method đã close
    }
    // Setup Activity Result Launchers
    private void setupActivityResultLaunchers() {
        // Camera Launcher
        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        // Hiển thị ảnh đã chụp
                        if (currentPhotoPath != null && ivPhotoPreview != null) {
                            Bitmap bitmap = BitmapFactory.decodeFile(currentPhotoPath);
                            ivPhotoPreview.setImageBitmap(bitmap);
                            Toast.makeText(this, "✅ Đã chụp ảnh", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );

        // Gallery Launcher
        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri selectedImage = result.getData().getData();
                        try {
                            // Lưu ảnh vào storage
                            currentPhotoPath = saveImageFromUri(selectedImage);
                            if (currentPhotoPath != null && ivPhotoPreview != null) {
                                Bitmap bitmap = BitmapFactory.decodeFile(currentPhotoPath);
                                ivPhotoPreview.setImageBitmap(bitmap);
                                Toast.makeText(this, "✅ Đã chọn ảnh", Toast.LENGTH_SHORT).show();
                            }
                        } catch (Exception e) {
                            Toast.makeText(this, "❌ Lỗi khi tải ảnh", Toast.LENGTH_SHORT).show();
                            e.printStackTrace();
                        }
                    }
                }
        );
    }
    // Kiểm tra quyền - CẬP NHẬT
    private boolean checkPermissions() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            // Android 13+ (API 33+)
            int cameraPermission = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA);
            int mediaPermission = ContextCompat.checkSelfPermission(this,
                    Manifest.permission.READ_MEDIA_IMAGES);

            return cameraPermission == PackageManager.PERMISSION_GRANTED &&
                    mediaPermission == PackageManager.PERMISSION_GRANTED;
        } else {
            // Android 12 trở xuống
            int cameraPermission = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA);
            int storagePermission = ContextCompat.checkSelfPermission(this,
                    Manifest.permission.READ_EXTERNAL_STORAGE);

            return cameraPermission == PackageManager.PERMISSION_GRANTED &&
                    storagePermission == PackageManager.PERMISSION_GRANTED;
        }
    }

    // Yêu cầu quyền - CẬP NHẬT
    private void requestPermissions() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            // Android 13+
            ActivityCompat.requestPermissions(this,
                    new String[]{
                            Manifest.permission.CAMERA,
                            Manifest.permission.READ_MEDIA_IMAGES
                    },
                    PERMISSION_REQUEST_CODE);
        } else {
            // Android 12 trở xuống
            ActivityCompat.requestPermissions(this,
                    new String[]{
                            Manifest.permission.CAMERA,
                            Manifest.permission.READ_EXTERNAL_STORAGE,
                            Manifest.permission.WRITE_EXTERNAL_STORAGE
                    },
                    PERMISSION_REQUEST_CODE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "✅ Đã cấp quyền", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "❌ Cần cấp quyền để sử dụng chức năng này",
                        Toast.LENGTH_LONG).show();
            }
        }
    }

    // Mở Camera
    private void openCamera() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            File photoFile = null;
            try {
                photoFile = createImageFile();
            } catch (IOException ex) {
                Toast.makeText(this, "❌ Lỗi khi tạo file ảnh", Toast.LENGTH_SHORT).show();
                ex.printStackTrace();
            }

            if (photoFile != null) {
                Uri photoURI = FileProvider.getUriForFile(this,
                        getPackageName() + ".fileprovider",
                        photoFile);
                takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);
                cameraLauncher.launch(takePictureIntent);
            }
        } else {
            Toast.makeText(this, "❌ Không tìm thấy ứng dụng camera", Toast.LENGTH_SHORT).show();
        }
    }

    // Mở Gallery - BẢN CUỐI CÙNG
    private void openGallery() {
        // Thử 3 cách khác nhau

        // Cách 1: ACTION_PICK
        Intent pickIntent = new Intent(Intent.ACTION_PICK);
        pickIntent.setType("image/*");
        pickIntent.setData(MediaStore.Images.Media.EXTERNAL_CONTENT_URI);

        // Cách 2: ACTION_GET_CONTENT
        Intent getIntent = new Intent(Intent.ACTION_GET_CONTENT);
        getIntent.setType("image/*");

        // Tạo chooser với cả 2 options
        Intent chooserIntent = Intent.createChooser(getIntent, "Chọn ảnh");
        chooserIntent.putExtra(Intent.EXTRA_INITIAL_INTENTS, new Intent[] { pickIntent });

        try {
            startActivityForResult(chooserIntent, PICK_IMAGE_REQUEST);
        } catch (android.content.ActivityNotFoundException ex) {
            // Nếu vẫn không có app nào
            showInstallGalleryDialog();
        }
    }
    // Dialog hướng dẫn cài app
    private void showInstallGalleryDialog() {
        new AlertDialog.Builder(this)
                .setTitle("❌ Không tìm thấy ứng dụng")
                .setMessage("Không tìm thấy ứng dụng quản lý ảnh.\n\n" +
                        "Vui lòng cài đặt:\n" +
                        "• Google Photos\n" +
                        "• Files (Google)\n" +
                        "• Hoặc bất kỳ ứng dụng Gallery nào")
                .setPositiveButton("Mở Play Store", (dialog, which) -> {
                    try {
                        Intent intent = new Intent(Intent.ACTION_VIEW);
                        intent.setData(Uri.parse("market://details?id=com.google.android.apps.photos"));
                        startActivity(intent);
                    } catch (Exception e) {
                        Toast.makeText(this,
                                "Không thể mở Play Store",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Đóng", null)
                .show();
    }
    // Tạo file ảnh
    private File createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "STUDENT_" + timeStamp + "_";
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File image = File.createTempFile(imageFileName, ".jpg", storageDir);
        currentPhotoPath = image.getAbsolutePath();
        return image;
    }

    // Lưu ảnh từ Uri - PHIÊN BẢN CẢI TIẾN
    private String saveImageFromUri(Uri uri) {
        try {
            // Tạo file mới
            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss",
                    Locale.getDefault()).format(new Date());
            File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
            File imageFile = new File(storageDir, "STUDENT_" + timeStamp + ".jpg");

            // Copy ảnh từ URI sang file
            java.io.InputStream inputStream = getContentResolver().openInputStream(uri);
            java.io.FileOutputStream outputStream = new java.io.FileOutputStream(imageFile);

            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }

            outputStream.flush();
            outputStream.close();
            inputStream.close();

            String path = imageFile.getAbsolutePath();
            android.util.Log.d("SaveImage", "Image saved to: " + path);

            return path;

        } catch (Exception e) {
            android.util.Log.e("SaveImage", "Error: " + e.getMessage());
            e.printStackTrace();
            Toast.makeText(this, "❌ Lỗi lưu ảnh: " + e.getMessage(), Toast.LENGTH_LONG).show();
            return null;
        }
    }



}