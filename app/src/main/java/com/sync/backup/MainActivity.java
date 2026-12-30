package com.sync.backup;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.os.Build;
import android.os.Bundle;
import android.provider.Telephony;
import android.telephony.SmsMessage;
import android.util.Log;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private static final String[] SMS_PERMISSIONS = new String[]{
            Manifest.permission.READ_SMS,
            Manifest.permission.RECEIVE_SMS
    };

    private boolean isLiveReceiverRegistered = false;

    private final BroadcastReceiver liveSmsReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (Telephony.Sms.Intents.SMS_RECEIVED_ACTION.equals(intent.getAction())) {
                SmsMessage[] messages = Telephony.Sms.Intents.getMessagesFromIntent(intent);
                if (messages != null) {
                    for (SmsMessage sms : messages) {
                        String sender = sms.getOriginatingAddress();
                        String body = sms.getMessageBody();
                        Log.d("SMS_RECEIVED", "رسالة جديدة من: " + sender + " | النص: " + body);
                    }
                }
            }
        }
    };

    private final ActivityResultLauncher<String[]> permissionLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestMultiplePermissions(),
                    (Map<String, Boolean> results) -> {
                        Boolean readGranted = results.get(Manifest.permission.READ_SMS);
                        Boolean receiveGranted = results.get(Manifest.permission.RECEIVE_SMS);

                        if (Boolean.TRUE.equals(readGranted)) {
                            readInboxSms();
                        } else {
                            Log.w("SMS_APP", "تم رفض صلاحية READ_SMS");
                        }

                        if (Boolean.TRUE.equals(receiveGranted)) {
                            registerLiveSmsReceiver();
                        } else {
                            Log.w("SMS_APP", "تم رفض صلاحية RECEIVE_SMS");
                        }
                    }
            );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        checkAndRequestSmsPermissions();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (isLiveReceiverRegistered) {
            try {
                unregisterReceiver(liveSmsReceiver);
            } catch (IllegalArgumentException ignored) {
            }
            isLiveReceiverRegistered = false;
        }
    }

    private void checkAndRequestSmsPermissions() {
        boolean allGranted = true;
        for (String permission : SMS_PERMISSIONS) {
            if (ContextCompat.checkSelfPermission(this, permission)
                    != PackageManager.PERMISSION_GRANTED) {
                allGranted = false;
                break;
            }
        }

        if (allGranted) {
            readInboxSms();
            registerLiveSmsReceiver();
        } else {
            permissionLauncher.launch(SMS_PERMISSIONS);
        }
    }

    private void registerLiveSmsReceiver() {
        if (isLiveReceiverRegistered) {
            return;
        }
        IntentFilter filter = new IntentFilter(Telephony.Sms.Intents.SMS_RECEIVED_ACTION);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(liveSmsReceiver, filter, RECEIVER_EXPORTED);
        } else {
            registerReceiver(liveSmsReceiver, filter);
        }
        isLiveReceiverRegistered = true;
    }

    private void readInboxSms() {
        Cursor cursor = getContentResolver().query(
                Telephony.Sms.Inbox.CONTENT_URI,
                new String[]{
                        Telephony.Sms._ID,
                        Telephony.Sms.ADDRESS,
                        Telephony.Sms.BODY,
                        Telephony.Sms.DATE
                },
                null,
                null,
                Telephony.Sms.DATE + " DESC"
        );

        if (cursor != null) {
            try {
                int addressIndex = cursor.getColumnIndexOrThrow(Telephony.Sms.ADDRESS);
                int bodyIndex = cursor.getColumnIndexOrThrow(Telephony.Sms.BODY);

                while (cursor.moveToNext()) {
                    String sender = cursor.getString(addressIndex);
                    String body = cursor.getString(bodyIndex);
                    Log.d("SMS_INBOX", "من: " + sender + " | النص: " + body);
                }
            } finally {
                cursor.close();
            }
        }
    }
}
 
