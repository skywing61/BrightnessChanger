package tw.com.innolux.brightnesschanger;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.view.WindowManager;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // 保持螢幕常亮
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        // 檢查WRITE_SETTINGS權限
        checkWriteSettingsPermission();
    }

    private final String TAG = "MainActivity";
    private static final int REQUEST_CODE_WRITE_SETTINGS = 1001;

    private void checkWriteSettingsPermission() {
        if (!Settings.System.canWrite(this)) {
            // 引導用戶至設置頁面
            Intent intent = new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS);
            intent.setData(Uri.parse("package:" + getPackageName()));
            startActivityForResult(intent, REQUEST_CODE_WRITE_SETTINGS);
            return;
        }
        // 有权限时继续执行
        Log.d(TAG, "Write settings permission granted");

        init();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_CODE_WRITE_SETTINGS) {
            if (Settings.System.canWrite(this)) {
                Log.d(TAG, "Write settings permission granted");
                // 取得系統寫入權限後，繼續走初始化
                init();
            } else {
                Log.e(TAG, "User denied write settings permission");
                Toast.makeText(this, "需要修改系統設定權限才能正常運行", Toast.LENGTH_LONG).show();
            }
        }
    }

    private void init() {
        // 初始化其他组件
        TextView text_brightness = findViewById(R.id.text_brightness);
        TextView text_sys_brightness = findViewById(R.id.text_sys_brightness);
        SeekBar seekbar_brightness = findViewById(R.id.seekbar_brightness);

        // 初始化seekbar
        try {
            int sys_brightness = Settings.System.getInt(getContentResolver(), Settings.System.SCREEN_BRIGHTNESS);
            text_sys_brightness.setText("Sys Brightness: " + sys_brightness);

            int progress = sys_brightness;
            seekbar_brightness.setProgress(progress);
            text_brightness.setText("Brightness: " + progress);
        } catch (Settings.SettingNotFoundException e) {
            throw new RuntimeException(e);
        }

        seekbar_brightness.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    Settings.System.putInt(getContentResolver(), Settings.System.SCREEN_BRIGHTNESS, progress);

                    text_brightness.setText("Brightness: " + progress);

                    try {
                        int sys_brightness = Settings.System.getInt(getContentResolver(), Settings.System.SCREEN_BRIGHTNESS);
                        text_sys_brightness.setText("Sys Brightness: " + sys_brightness);
                    } catch (Settings.SettingNotFoundException e) {
                        throw new RuntimeException(e);
                    }
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
    }
}