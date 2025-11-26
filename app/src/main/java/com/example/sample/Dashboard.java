package com.example.sample;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.FirebaseApp;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.HashMap;
import java.util.Map;

public class Dashboard extends AppCompatActivity {

    private FirebaseFirestore firestore;

    private EditText etFirst, etLast, etDesc, etSearch;
    private Button btnCreate, btnSearch, btnUpdate, btnDelete;
    private TextView tvUsers;

    private String currentDocID = "";

    // BUY buttons
    private Button buy1, buy2, buy3, buy4;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_landing);

        FirebaseApp.initializeApp(this);
        firestore = FirebaseFirestore.getInstance();

        // Connect XML for CRUD
        etFirst = findViewById(R.id.etFirst);
        etLast = findViewById(R.id.etLast);
        etDesc = findViewById(R.id.etDesc);
        etSearch = findViewById(R.id.etSearch);

        btnCreate = findViewById(R.id.btnCreate);
        btnSearch = findViewById(R.id.btnSearch);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);

        tvUsers = findViewById(R.id.tvUsers);

        // Connect BUY buttons
        buy1 = findViewById(R.id.buy_button_1);
        buy2 = findViewById(R.id.buy_button_2);
        buy3 = findViewById(R.id.buy_button_3);
        buy4 = findViewById(R.id.buy_button_4);

        // -------------------- BUY POPUP --------------------
        buy1.setOnClickListener(v -> showBuyPopup("LeBron 21", "₱12,349"));
        buy2.setOnClickListener(v -> showBuyPopup("Precision VII", "₱9,589"));
        buy3.setOnClickListener(v -> showBuyPopup("GT CUT III", "₱7,899"));
        buy4.setOnClickListener(v -> showBuyPopup("NIKE JA 3", "₱13,999"));

        // -------------------- LOGOUT --------------------
        Button logoutButton = findViewById(R.id.logout_button);
        logoutButton.setOnClickListener(v -> finish()); // Close activity

        // -------------------- FETCH ALL USERS --------------------
        fetchAllUsers();

        // -------------------- CREATE --------------------
        btnCreate.setOnClickListener(v -> {
            String first = etFirst.getText().toString().trim();
            String last = etLast.getText().toString().trim();
            String desc = etDesc.getText().toString().trim();

            if (first.isEmpty() || last.isEmpty() || desc.isEmpty()) {
                Toast.makeText(this, "Fill in all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            Map<String, Object> data = new HashMap<>();
            data.put("firstName", first);
            data.put("lastName", last);
            data.put("description", desc);

            firestore.collection("users")
                    .add(data)
                    .addOnSuccessListener(doc -> {
                        Toast.makeText(this, "User Created! ID: " + doc.getId(), Toast.LENGTH_SHORT).show();
                        clearInputs();
                        fetchAllUsers();
                    })
                    .addOnFailureListener(e -> Toast.makeText(this, "Create Failed", Toast.LENGTH_SHORT).show());
        });

        // -------------------- SEARCH --------------------
        btnSearch.setOnClickListener(v -> {
            String searchID = etSearch.getText().toString().trim();
            if (searchID.isEmpty()) {
                Toast.makeText(this, "Enter a Document ID!", Toast.LENGTH_SHORT).show();
                return;
            }

            firestore.collection("users").document(searchID)
                    .get()
                    .addOnSuccessListener(doc -> {
                        if (doc.exists()) {
                            currentDocID = searchID;
                            etFirst.setText(doc.getString("firstName"));
                            etLast.setText(doc.getString("lastName"));
                            etDesc.setText(doc.getString("description"));
                            Toast.makeText(this, "User Found!", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(this, "No user found", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .addOnFailureListener(e -> Toast.makeText(this, "Search Failed", Toast.LENGTH_SHORT).show());
        });

        // -------------------- UPDATE --------------------
        btnUpdate.setOnClickListener(v -> {
            if (currentDocID.isEmpty()) {
                Toast.makeText(this, "Search a user first!", Toast.LENGTH_SHORT).show();
                return;
            }

            Map<String, Object> updateData = new HashMap<>();
            updateData.put("firstName", etFirst.getText().toString().trim());
            updateData.put("lastName", etLast.getText().toString().trim());
            updateData.put("description", etDesc.getText().toString().trim());

            firestore.collection("users").document(currentDocID)
                    .update(updateData)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "User Updated!", Toast.LENGTH_SHORT).show();
                        clearInputs();
                        fetchAllUsers();
                        currentDocID = "";
                    })
                    .addOnFailureListener(e -> Toast.makeText(this, "Update Failed", Toast.LENGTH_SHORT).show());
        });

        // -------------------- DELETE --------------------
        btnDelete.setOnClickListener(v -> {
            if (currentDocID.isEmpty()) {
                Toast.makeText(this, "Search a user first!", Toast.LENGTH_SHORT).show();
                return;
            }

            firestore.collection("users").document(currentDocID)
                    .delete()
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "User Deleted!", Toast.LENGTH_SHORT).show();
                        clearInputs();
                        fetchAllUsers();
                        currentDocID = "";
                    })
                    .addOnFailureListener(e -> Toast.makeText(this, "Delete Failed", Toast.LENGTH_SHORT).show());
        });
    }

    // -------------------- BUY POPUP METHOD --------------------
    private void showBuyPopup(String productName, String productPrice) {
        new AlertDialog.Builder(this)
                .setTitle("Purchase Confirmation")
                .setMessage("Do you want to buy " + productName + " for " + productPrice + "?")
                .setPositiveButton("Yes", (dialog, which) ->
                        Toast.makeText(this, "You purchased " + productName + "!", Toast.LENGTH_SHORT).show()
                )
                .setNegativeButton("No", null)
                .show();
    }

    // -------------------- FETCH ALL USERS --------------------
    private void fetchAllUsers() {
        firestore.collection("users")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    StringBuilder builder = new StringBuilder();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        builder.append("ID: ").append(doc.getId())
                                .append("\nFirst: ").append(doc.getString("firstName"))
                                .append("\nLast: ").append(doc.getString("lastName"))
                                .append("\nDesc: ").append(doc.getString("description"))
                                .append("\n-----------------\n");
                    }
                    tvUsers.setText(builder.toString());
                });
    }

    private void clearInputs() {
        etFirst.setText("");
        etLast.setText("");
        etDesc.setText("");
        etSearch.setText("");
    }
}
