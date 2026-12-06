package com.example.tasky;

import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class AddTaskActivity extends AppCompatActivity {

    private static final String[] STATUS_KEYS = {"Pending", "In Progress", "Completed"};
    private int selectedStatus = 0; // Pending افتراضياً

    private TaskRepository repository;
    private TextInputLayout tilTitle, tilLocation;
    private TextInputEditText etTitle, etLocation;
    private MaterialButton btnSave;
    private Uri selectedImageUri;
    private ImageView imagePreview;
    private TextView tvPhotoHint;

    // فتح معرض الصور، وشو بنعمل بالصورة اللي اختارها
    private final ActivityResultLauncher<PickVisualMediaRequest> pickImage =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) {
                    selectedImageUri = uri;
                    imagePreview.setScaleType(ImageView.ScaleType.CENTER_CROP);
                    imagePreview.setImageURI(uri);
                    tvPhotoHint.setText(R.string.change_photo);
                }
            });


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_task);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        repository = new TaskRepository(this);

        tilTitle = findViewById(R.id.tilTitle);
        tilLocation = findViewById(R.id.tilLocation);
        etTitle = findViewById(R.id.etTitle);
        etLocation = findViewById(R.id.etLocation);
        btnSave = findViewById(R.id.btnSave);

        setupStatusDropdown();
        btnSave.setOnClickListener(v -> saveTask());

        imagePreview = findViewById(R.id.imagePreview);
        tvPhotoHint = findViewById(R.id.tvPhotoHint);
        imagePreview.setOnClickListener(v -> pickImage.launch(
                new PickVisualMediaRequest.Builder()
                        .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                        .build()));

    }



    // 1) تعبئة قائمة الحالة بنصوص مترجمة
    private void setupStatusDropdown() {
        String[] labels = new String[STATUS_KEYS.length];
        for (int i = 0; i < STATUS_KEYS.length; i++) {
            labels[i] = StatusUtils.toDisplay(this, STATUS_KEYS[i]);
        }
        MaterialAutoCompleteTextView actStatus = findViewById(R.id.actStatus);
        actStatus.setSimpleItems(labels);
        actStatus.setText(labels[0], false);                 // بيبيّن "Pending" بالبداية
        actStatus.setOnItemClickListener((parent, view, position, id) -> selectedStatus = position);
    }

    // 2) التحقق، وبعدين الحفظ
    private void saveTask() {
        String title = etTitle.getText() == null ? "" : etTitle.getText().toString().trim();
        String location = etLocation.getText() == null ? "" : etLocation.getText().toString().trim();

        tilTitle.setError(null);
        tilLocation.setError(null);

        boolean valid = true;
        if (title.isEmpty()) {
            tilTitle.setError(getString(R.string.error_title_required));
            valid = false;
        }
        if (location.isEmpty()) {
            tilLocation.setError(getString(R.string.error_location_required));
            valid = false;
        }
        if (!valid) return;   // وقف هان، ما تحفظ

        btnSave.setEnabled(false);  // عشان ما ينضغط مرتين وتنحفظ المهمة مرتين

        TaskEntity task = new TaskEntity(title, location, STATUS_KEYS[selectedStatus]);
        repository.insertWithImage(task, selectedImageUri, () -> {
            Toast.makeText(this, R.string.task_saved, Toast.LENGTH_SHORT).show();
            finish();   // رجوع للليستة، وonResume بيحدّثها
        });
    }
}