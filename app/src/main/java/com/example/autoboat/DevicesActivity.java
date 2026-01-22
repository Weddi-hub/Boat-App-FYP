package com.example.autoboat;

import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.RequiresPermission;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Set;

public class DevicesActivity extends AppCompatActivity {

    private BluetoothAdapter bluetoothAdapter;
    private ArrayAdapter<String> devicesAdapter;
    private ArrayList<String> devicesList = new ArrayList<>();
    private ArrayList<String> deviceAddresses = new ArrayList<>();

    @RequiresPermission(allOf = {Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.BLUETOOTH_SCAN})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_devices);

        ListView devicesListView = findViewById(R.id.devicesList);
        Button btnPairedDevices = findViewById(R.id.btnPairedDevices);
        //    Button btnScan = findViewById(R.id.btnScan);

        // Initialize Bluetooth adapter
        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();

        // Set up list adapter
        devicesAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, devicesList);
        devicesListView.setAdapter(devicesAdapter);

        // Register for broadcasts when a device is discovered
        IntentFilter filter = new IntentFilter(BluetoothDevice.ACTION_FOUND);
        registerReceiver(receiver, filter);

        // Button click listeners
        btnPairedDevices.setOnClickListener(v -> showPairedDevices());
       // btnScan.setOnClickListener(v -> scanForDevices());

        // List item click listener
        devicesListView.setOnItemClickListener((parent, view, position, id) -> {
            String deviceAddress = deviceAddresses.get(position);
            Intent resultIntent = new Intent();
            resultIntent.putExtra("deviceAddress", deviceAddress);
            setResult(RESULT_OK, resultIntent);
            finish();
        });
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    private void showPairedDevices() {
        devicesList.clear();
        deviceAddresses.clear();

        Set<BluetoothDevice> pairedDevices = bluetoothAdapter.getBondedDevices();
        if (pairedDevices.size() > 0) {
            for (BluetoothDevice device : pairedDevices) {
                devicesList.add(device.getName() + "\n" + device.getAddress());
                deviceAddresses.add(device.getAddress());
            }
        } else {
            devicesList.add("No paired devices");
        }
        devicesAdapter.notifyDataSetChanged();
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_SCAN)
    private void scanForDevices() {
        devicesList.clear();
        deviceAddresses.clear();
        devicesList.add("Scanning...");
        devicesAdapter.notifyDataSetChanged();

        if (bluetoothAdapter.isDiscovering()) {
            bluetoothAdapter.cancelDiscovery();
        }
        bluetoothAdapter.startDiscovery();
    }

    private final BroadcastReceiver receiver = new BroadcastReceiver() {
        @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (BluetoothDevice.ACTION_FOUND.equals(action)) {
                BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
                if (device.getName() != null && !deviceAddresses.contains(device.getAddress())) {
                    devicesList.add(device.getName() + "\n" + device.getAddress());
                    deviceAddresses.add(device.getAddress());
                    devicesAdapter.notifyDataSetChanged();
                }
            }
        }
    };

    @RequiresPermission(Manifest.permission.BLUETOOTH_SCAN)
    @Override
    protected void onDestroy() {
        super.onDestroy();
        unregisterReceiver(receiver);
        if (bluetoothAdapter != null) {
            bluetoothAdapter.cancelDiscovery();
        }
    }
}