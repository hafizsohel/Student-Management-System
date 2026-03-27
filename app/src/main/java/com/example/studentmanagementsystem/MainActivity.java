package com.example.studentmanagementsystem;

import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.studentmanagementsystem.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {
    DatabaseHelper dbHelper;
    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        dbHelper = new DatabaseHelper(MainActivity.this);

        binding.btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String name = binding.etName.getText().toString().trim();
                String email = binding.etEmail.getText().toString().trim();
                String phone = binding.etPhone.getText().toString().trim();

                if (!validateInput(name, email, phone)) return;
                dbHelper.insertData(name, email, phone);
                Toast.makeText(MainActivity.this, "Add Student Successfully!", Toast.LENGTH_SHORT).show();

                // Clear fields
                binding.etName.setText("");
                binding.etEmail.setText("");
                binding.etPhone.setText("");

                // Close keyboard
                InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
                view = getCurrentFocus();
                if (view != null) {
                    imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
                }
            }
        });

        binding.btnView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                binding.textView.setText("");
                Cursor cursor = dbHelper.getAllStudents();

                while (cursor.moveToNext()) {
                    int id = cursor.getInt(0);
                    String name = cursor.getString(1);
                    String email = cursor.getString(2);
                    String phone = cursor.getString(3);

                    binding.textView.append("\n\nID: " + id + "\nName: " + name + "\nEmail: " + email + "\nPhone: " + phone);
                }
            }
        });

        binding.searchBar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String searchText = binding.searchBar.getText().toString();

                Cursor cursor = dbHelper.searchStudent(searchText);
                binding.textView.setText("");

                while (cursor.moveToNext()) {
                    int id = cursor.getInt(0);
                    String name = cursor.getString(1);
                    String email = cursor.getString(2);
                    String phone = cursor.getString(3);
                    binding.textView.append("\n\nID: " + id + "\nName: " + name + "\nEmail: " + email + "\nPhone: " + phone);

                }
            }
        });

    }

    private boolean validateInput(String name, String email, String phone) {
        if (name.isEmpty()) {
            binding.etName.setError("Name is required");
            return false;
        }
        if (email.isEmpty()) {
            binding.etEmail.setError("Email is required");
            return false;
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.etEmail.setError("Enter valid email");
            return false;
        }
        if (phone.isEmpty()) {
            binding.etPhone.setError("Phone is required");
            return false;
        }
        if (!phone.matches("01[3-9]\\d{8}")) {
            binding.etPhone.setError("Valid BD number (013-019)");
            return false;
        }
        return true;
    }
}