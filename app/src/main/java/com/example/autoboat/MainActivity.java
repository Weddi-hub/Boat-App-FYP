package com.example.autoboat;

import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresPermission;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.appcompat.widget.Toolbar;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.UUID;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    // Firebase variables
    private FirebaseAuth mAuth;
    private FirebaseUser currentUser;
    private DatabaseReference userRef;
    private StorageReference storageRef;

    // Bluetooth variables
    public static final UUID MY_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");
    private BluetoothAdapter bluetoothAdapter;
    private BluetoothSocket bluetoothSocket;
    private OutputStream outputStream;
    private InputStream inputStream;
    private ConnectedThread connectedThread;
    private boolean isConnected = false;

    // UI Components
    private Button btnDevices, btnConnect;
    private Button btnForward, btnBackward, btnLeft, btnRight, btnStop;
    private SwitchCompat switchMode;

    // Status TextViews
    private TextView tvSpeed, tvDirection, tvWaterTemp, tvBattery, tvConnectionStatus, tvCurrentMode;
    private TextView tvGpsStatus, tvWaterQuality, tvObstacle, tvBoatState;

    // Navigation drawer variables
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ActionBarDrawerToggle drawerToggle;
    private ImageView profileImage;
    private static final int PICK_IMAGE_REQUEST = 1;

    // Data update handler
    private Handler dataUpdateHandler = new Handler(Looper.getMainLooper());
    private Runnable dataUpdateRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        userRef = FirebaseDatabase.getInstance().getReference("users").child(currentUser.getUid());
        storageRef = FirebaseStorage.getInstance().getReference("profile_images");

        // Initialize all views and setup the activity
        initializeViews();
        setupNavigationDrawer();
        setupButtonListeners();
        setupDataUpdates();
        loadUserData();
    }

    private void initializeViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        btnDevices = findViewById(R.id.btnDevices);
        btnConnect = findViewById(R.id.btnConnect);
        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();

        btnForward = findViewById(R.id.btnForward);
        btnBackward = findViewById(R.id.btnBackward);
        btnLeft = findViewById(R.id.btnLeft);
        btnRight = findViewById(R.id.btnRight);
        btnStop = findViewById(R.id.btnStop);
        switchMode = findViewById(R.id.switchMode);

        tvSpeed = findViewById(R.id.tvSpeed);
        tvConnectionStatus = findViewById(R.id.tvConnectionStatus);
        tvCurrentMode = findViewById(R.id.tvCurrentMode);
        tvGpsStatus = findViewById(R.id.tvGpsStatus);
        tvWaterQuality = findViewById(R.id.tvWaterQuality);
        tvObstacle = findViewById(R.id.tvObstacle);
        tvBoatState = findViewById(R.id.tvBoatState);

        if (bluetoothAdapter == null) {
            showMessage("Bluetooth not supported on this device");
            btnDevices.setEnabled(false);
            btnConnect.setEnabled(false);
        }
    }

    private void setupNavigationDrawer() {
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);

        drawerToggle = new ActionBarDrawerToggle(
                this,
                drawerLayout,
                findViewById(R.id.toolbar),
                R.string.navigation_drawer_open,
                R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(drawerToggle);
        drawerToggle.syncState();

        navigationView.setNavigationItemSelectedListener(this);

        // Setup header view
        View headerView = navigationView.getHeaderView(0);
        TextView usernameText = headerView.findViewById(R.id.username);
        TextView userEmailText = headerView.findViewById(R.id.user_email);
        profileImage = headerView.findViewById(R.id.profile_image);

        // Set current user info
        if (currentUser != null) {
            usernameText.setText(currentUser.getDisplayName());
            userEmailText.setText(currentUser.getEmail());

            // Load profile image
            if (currentUser.getPhotoUrl() != null) {
                Glide.with(this)
                        .load(currentUser.getPhotoUrl())
                        .circleCrop()
                        .into(profileImage);
            }

            // Set click listener for profile image
            profileImage.setOnClickListener(v -> {
                Intent intent = new Intent();
                intent.setType("image/*");
                intent.setAction(Intent.ACTION_GET_CONTENT);
                startActivityForResult(Intent.createChooser(intent, "Select Picture"), PICK_IMAGE_REQUEST);
            });
        }
    }

    private void loadUserData() {
        userRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    // Load any additional user data here
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                showMessage("Failed to load user data");
            }
        });
    }

    private void setupButtonListeners() {
        btnDevices.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, DevicesActivity.class);
            startActivityForResult(intent, 1);
        });

        btnConnect.setOnClickListener(v -> {
            if (isConnected) {
                disconnect();
            } else {
                showMessage("Please select a device first");
            }
        });

        btnForward.setOnClickListener(v -> sendCommand("f"));
        btnBackward.setOnClickListener(v -> sendCommand("b"));
        btnLeft.setOnClickListener(v -> sendCommand("l"));
        btnRight.setOnClickListener(v -> sendCommand("r"));
        btnStop.setOnClickListener(v -> sendCommand("s"));

        switchMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                tvCurrentMode.setText("Mode: Autonomous");
                sendCommand("a");
            } else {
                tvCurrentMode.setText("Mode: Manual");
                sendCommand("m");
            }
        });
    }

    private void setupDataUpdates() {
        dataUpdateRunnable = new Runnable() {
            @Override
            public void run() {
                if (isConnected) {
                    // Request data from hardware
                    sendCommand("g"); // Request GPS data
                    sendCommand("q"); // Request water quality data
                    sendCommand("w"); // Request battery data
                }
                dataUpdateHandler.postDelayed(this, 2000);
            }
        };
        dataUpdateHandler.post(dataUpdateRunnable);
    }

    private class ConnectedThread extends Thread {
        private boolean running = true;
        private StringBuilder messageBuffer = new StringBuilder();

        public void run() {
            byte[] buffer = new byte[1024];
            int bytes;

            while (running) {
                try {
                    bytes = inputStream.read(buffer);
                    String receivedData = new String(buffer, 0, bytes);
                    messageBuffer.append(receivedData);

                    // Process complete lines
                    int newLineIndex;
                    while ((newLineIndex = messageBuffer.indexOf("\n")) >= 0) {
                        String line = messageBuffer.substring(0, newLineIndex).trim();
                        messageBuffer.delete(0, newLineIndex + 1);
                        if (!line.isEmpty()) {
                            parseAndUpdateStatus(line);
                        }
                    }
                } catch (IOException e) {
                    running = false;
                    runOnUiThread(() -> {
                        showMessage("Connection lost");
                        disconnect();
                    });
                }
            }
        }

        public void cancel() {
            running = false;
        }
    }

    private void parseAndUpdateStatus(String line) {
        runOnUiThread(() -> {
            if (line.startsWith("Speed:")) {
                tvSpeed.setText(line);
            }
            else if (line.startsWith("Direction:")) {
                tvDirection.setText(line);
            }
            else if (line.startsWith("WaterTemp:")) {
                tvWaterTemp.setText(line.replace("WaterTemp:", "Water Temp:"));
            }
            else if (line.startsWith("Battery:")) {
                tvBattery.setText(line);
            }
            else if (line.startsWith("STATUS:")) {
                String status = line.substring(7).trim();
                if (status.contains("forward")) {
                    tvBoatState.setText("Boat State: Moving Forward");
                } else if (status.contains("backward")) {
                    tvBoatState.setText("Boat State: Moving Backward");
                } else if (status.contains("left")) {
                    tvBoatState.setText("Boat State: Turning Left");
                } else if (status.contains("right")) {
                    tvBoatState.setText("Boat State: Turning Right");
                } else if (status.contains("Stopped")) {
                    tvBoatState.setText("Boat State: Stopped");
                } else if (status.contains("Power save")) {
                    tvBoatState.setText("Boat State: Power Save");
                } else if (status.contains("Woken")) {
                    tvBoatState.setText("Boat State: Active");
                }
            }
            else if (line.startsWith("OBSTACLE:")) {
                tvObstacle.setText(line);
            }
            else if (line.startsWith("MODE:")) {
                String mode = line.substring(5).trim();
                tvCurrentMode.setText("Mode: " + mode);
                switchMode.setChecked(mode.equals("Autonomous"));
            }
            else if (line.startsWith("TDS:")) {
                tvWaterQuality.setText("Water Quality: " + line.substring(4).trim());
            }
            else if (line.startsWith("QUALITY:")) {
                String current = tvWaterQuality.getText().toString();
                if (current.startsWith("Water Quality:")) {
                    tvWaterQuality.setText(current + " (" + line.substring(8).trim() + ")");
                }
            }
            else if (line.startsWith("GPS:")) {
                tvGpsStatus.setText(line);
            }
            else if (line.contains("km/h") && line.length() < 20) {
                tvSpeed.setText("Speed: " + line.trim());
            }
        });
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 1 && resultCode == RESULT_OK) {
            String deviceAddress = data.getStringExtra("deviceAddress");
            connectToDevice(deviceAddress);
        }
        else if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK
                && data != null && data.getData() != null) {
            Uri imageUri = data.getData();
            uploadProfileImage(imageUri);
        }
    }

    private void uploadProfileImage(Uri imageUri) {
        StorageReference fileReference = storageRef.child(currentUser.getUid() + ".jpg");

        fileReference.putFile(imageUri)
                .addOnSuccessListener(taskSnapshot -> {
                    fileReference.getDownloadUrl().addOnSuccessListener(uri -> {
                        // Update user profile with new photo URL
                        UserProfileChangeRequest profileUpdates = new UserProfileChangeRequest.Builder()
                                .setPhotoUri(uri)
                                .build();

                        currentUser.updateProfile(profileUpdates)
                                .addOnCompleteListener(task -> {
                                    if (task.isSuccessful()) {
                                        // Update image view
                                        Glide.with(MainActivity.this)
                                                .load(uri)
                                                .circleCrop()
                                                .into(profileImage);
                                        showMessage("Profile picture updated");
                                    }
                                });
                    });
                })
                .addOnFailureListener(e -> {
                    showMessage("Failed to upload image: " + e.getMessage());
                });
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    private void connectToDevice(String deviceAddress) {
        try {
            BluetoothDevice device = bluetoothAdapter.getRemoteDevice(deviceAddress);
            bluetoothSocket = device.createRfcommSocketToServiceRecord(MY_UUID);
            bluetoothSocket.connect();

            outputStream = bluetoothSocket.getOutputStream();
            inputStream = bluetoothSocket.getInputStream();

            isConnected = true;
            btnConnect.setText("Disconnect");
            tvConnectionStatus.setText("Status: Connected to " + device.getName());

            connectedThread = new ConnectedThread();
            connectedThread.start();

            showMessage("Connected to " + device.getName());

        } catch (IOException e) {
            showMessage("Connection failed: " + e.getMessage());
            isConnected = false;
            btnConnect.setText("Connect");
            tvConnectionStatus.setText("Status: Disconnected");
        }
    }

    private void disconnect() {
        try {
            if (connectedThread != null) {
                connectedThread.cancel();
                connectedThread = null;
            }
            if (bluetoothSocket != null) {
                bluetoothSocket.close();
                bluetoothSocket = null;
            }
            isConnected = false;
            btnConnect.setText("Connect");
            tvConnectionStatus.setText("Status: Disconnected");
            showMessage("Disconnected");
        } catch (IOException e) {
            showMessage("Error disconnecting: " + e.getMessage());
        }
    }

    private void sendCommand(String command) {
        if (isConnected && outputStream != null) {
            try {
                outputStream.write(command.getBytes());
                switch (command) {
                    case "f":
                        tvBoatState.setText("Boat State: Moving Forward");
                        break;
                    case "b":
                        tvBoatState.setText("Boat State: Moving Backward");
                        break;
                    case "l":
                        tvBoatState.setText("Boat State: Turning Left");
                        break;
                    case "r":
                        tvBoatState.setText("Boat State: Turning Right");
                        break;
                    case "s":
                        tvBoatState.setText("Boat State: Stopped");
                        break;
                }
            } catch (IOException e) {
                showMessage("Error sending command: " + e.getMessage());
                disconnect();
            }
        } else {
            showMessage("Not connected to any device");
        }
    }

    private void showMessage(String message) {
        runOnUiThread(() -> Toast.makeText(MainActivity.this, message, Toast.LENGTH_SHORT).show());
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (drawerToggle.onOptionsItemSelected(item)) {
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_profile) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else if (id == R.id.nav_edit_details) {
            showEditDetailsPopup();
        } else if (id == R.id.nav_change_password) {
            showChangePasswordPopup();
        } else if (id == R.id.nav_change_theme) {
            toggleTheme();
        } else if (id == R.id.nav_customer_service) {
            showCustomerServicePopup();
        } else if (id == R.id.nav_version) {
            showVersionInfoPopup();
        } else if (id == R.id.nav_logout) {
            logout();
        }

        return true;
    }

    private void showEditDetailsPopup() {
        View popupView = getLayoutInflater().inflate(R.layout.edit_details, null);
        EditText etUsername = popupView.findViewById(R.id.etUsername);
        EditText etEmail = popupView.findViewById(R.id.etEmail);
        Button btnSave = popupView.findViewById(R.id.btnSaveDetails);

        // Load current values
        etUsername.setText(currentUser.getDisplayName());
        etEmail.setText(currentUser.getEmail());

        PopupWindow popupWindow = new PopupWindow(
                popupView,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                true);

        popupWindow.setOutsideTouchable(true);
        popupWindow.setFocusable(true);
        popupWindow.setElevation(20);

        btnSave.setOnClickListener(v -> {
            String newUsername = etUsername.getText().toString().trim();
            String newEmail = etEmail.getText().toString().trim();

            if (newUsername.isEmpty()) {
                showMessage("Username cannot be empty");
                return;
            }

            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(newEmail).matches()) {
                showMessage("Please enter a valid email");
                return;
            }

            // Update profile in Firebase
            UserProfileChangeRequest profileUpdates = new UserProfileChangeRequest.Builder()
                    .setDisplayName(newUsername)
                    .build();

            currentUser.updateProfile(profileUpdates)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            // Update email
                            currentUser.updateEmail(newEmail)
                                    .addOnCompleteListener(emailTask -> {
                                        if (emailTask.isSuccessful()) {
                                            // Update navigation header
                                            View headerView = navigationView.getHeaderView(0);
                                            TextView usernameText = headerView.findViewById(R.id.username);
                                            TextView emailText = headerView.findViewById(R.id.user_email);
                                            usernameText.setText(newUsername);
                                            emailText.setText(newEmail);

                                            // Save to database
                                            userRef.child("name").setValue(newUsername);
                                            userRef.child("email").setValue(newEmail);

                                            showMessage("Details updated successfully");
                                            popupWindow.dismiss();
                                        } else {
                                            showMessage("Failed to update email: " + emailTask.getException().getMessage());
                                        }
                                    });
                        } else {
                            showMessage("Failed to update profile: " + task.getException().getMessage());
                        }
                    });
        });

        popupWindow.showAtLocation(drawerLayout, Gravity.CENTER, 0, 0);
        dimBehind(popupWindow);
    }

    private void showChangePasswordPopup() {
        View popupView = getLayoutInflater().inflate(R.layout.change_password, null);
        EditText etCurrent = popupView.findViewById(R.id.etCurrentPassword);
        EditText etNew = popupView.findViewById(R.id.etNewPassword);
        EditText etConfirm = popupView.findViewById(R.id.etConfirmPassword);
        Button btnChange = popupView.findViewById(R.id.btnChangePassword);

        PopupWindow popupWindow = new PopupWindow(
                popupView,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                true);

        popupWindow.setOutsideTouchable(true);
        popupWindow.setFocusable(true);
        popupWindow.setElevation(20);

        btnChange.setOnClickListener(v -> {
            String current = etCurrent.getText().toString();
            String newPass = etNew.getText().toString();
            String confirm = etConfirm.getText().toString();

            if (current.isEmpty() || newPass.isEmpty() || confirm.isEmpty()) {
                showMessage("Please fill all fields");
                return;
            }

            if (!newPass.equals(confirm)) {
                showMessage("New passwords don't match");
                return;
            }

            if (newPass.length() < 6) {
                showMessage("Password must be at least 6 characters");
                return;
            }

            // Reauthenticate user first
            AuthCredential credential = EmailAuthProvider
                    .getCredential(currentUser.getEmail(), current);

            currentUser.reauthenticate(credential)
                    .addOnCompleteListener(authTask -> {
                        if (authTask.isSuccessful()) {
                            // Update password
                            currentUser.updatePassword(newPass)
                                    .addOnCompleteListener(task -> {
                                        if (task.isSuccessful()) {
                                            showMessage("Password changed successfully");
                                            popupWindow.dismiss();
                                        } else {
                                            showMessage("Failed to change password: " + task.getException().getMessage());
                                        }
                                    });
                        } else {
                            showMessage("Authentication failed: " + authTask.getException().getMessage());
                        }
                    });
        });

        popupWindow.showAtLocation(drawerLayout, Gravity.CENTER, 0, 0);
        dimBehind(popupWindow);
    }

    private void toggleTheme() {
        SharedPreferences prefs = getSharedPreferences("ThemePrefs", MODE_PRIVATE);
        boolean isDarkMode = prefs.getBoolean("isDarkMode", false);
        
        if (isDarkMode) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            prefs.edit().putBoolean("isDarkMode", false).apply();
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            prefs.edit().putBoolean("isDarkMode", true).apply();
        }
        recreate();
    }

    private void showVersionInfoPopup() {
        View popupView = getLayoutInflater().inflate(R.layout.version_info, null);
        Button btnOk = popupView.findViewById(R.id.btnOkVersion);

        PopupWindow popupWindow = new PopupWindow(
                popupView,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                true);

        popupWindow.setOutsideTouchable(true);
        popupWindow.setFocusable(true);
        popupWindow.setElevation(20);
        btnOk.setOnClickListener(v -> popupWindow.dismiss());
        popupWindow.showAtLocation(drawerLayout, Gravity.CENTER, 0, 0);
        dimBehind(popupWindow);
    }

    private void showCustomerServicePopup() {
        View popupView = getLayoutInflater().inflate(R.layout.popup_commands, null);
        Button btnOk = popupView.findViewById(R.id.btnOk);
        PopupWindow popupWindow = new PopupWindow(
                popupView,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                true);

        popupWindow.setOutsideTouchable(true);
        popupWindow.setFocusable(true);
        popupWindow.setElevation(20);
        btnOk.setOnClickListener(v -> popupWindow.dismiss());
        popupWindow.showAtLocation(drawerLayout, Gravity.CENTER, 0, 0);
        dimBehind(popupWindow);
    }

    private void dimBehind(PopupWindow popupWindow) {
        View container = popupWindow.getContentView().getRootView();
        WindowManager wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        WindowManager.LayoutParams p = (WindowManager.LayoutParams) container.getLayoutParams();
        p.flags |= WindowManager.LayoutParams.FLAG_DIM_BEHIND;
        p.dimAmount = 0.5f;
        wm.updateViewLayout(container, p);
    }

    private void logout() {
        mAuth.signOut();
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        dataUpdateHandler.removeCallbacks(dataUpdateRunnable);
        disconnect();
    }
}