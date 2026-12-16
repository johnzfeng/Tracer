package com.wingcare.rknn3test;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.io.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    private static final int PICK_MODEL = 10, PICK_WEIGHT = 11;
    private Uri modelUri, weightUri;
    private TextView status, log;
    private Button run;
    private final ExecutorService worker = Executors.newSingleThreadExecutor();

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this); root.setOrientation(1); root.setPadding(24,24,24,24);
        TextView title = new TextView(this); title.setText("RK3572 / RK3572S · RKNN3 1.1.0"); title.setTextSize(22); root.addView(title);
        status = new TextView(this); status.setText("选择 RK3572 对应的 .rknn 模型和 .weight 文件"); status.setTextSize(16); root.addView(status);
        Button m = new Button(this); m.setText("1. 选择 .rknn 模型"); m.setOnClickListener(v -> pick(PICK_MODEL)); root.addView(m);
        Button w = new Button(this); w.setText("2. 选择 .weight 权重"); w.setOnClickListener(v -> pick(PICK_WEIGHT)); root.addView(w);
        run = new Button(this); run.setText("开始测试（100 次推理）"); run.setEnabled(false); run.setOnClickListener(v -> startTest()); root.addView(run);
        ScrollView scroll = new ScrollView(this); log = new TextView(this); log.setTextSize(12); log.setTextIsSelectable(true); scroll.addView(log);
        root.addView(scroll, new LinearLayout.LayoutParams(-1,0,1)); setContentView(root);
    }
    private void pick(int code) {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT); i.setType("*/*"); i.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(i, code);
    }
    @Override protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req,res,data); if(res != RESULT_OK || data == null) return;
        if(req == PICK_MODEL) modelUri = data.getData(); if(req == PICK_WEIGHT) weightUri = data.getData();
        run.setEnabled(modelUri != null && weightUri != null);
        status.setText("模型：" + (modelUri != null ? "已选择" : "未选择") + "；权重：" + (weightUri != null ? "已选择" : "未选择"));
    }
    private File copy(Uri uri, String name) throws Exception {
        File f = new File(getFilesDir(), name);
        try(InputStream in = getContentResolver().openInputStream(uri); OutputStream out = new FileOutputStream(f)) {
            byte[] buf = new byte[65536]; int n; while((n=in.read(buf))>0) out.write(buf,0,n);
        }
        return f;
    }
    private void startTest() {
        run.setEnabled(false); log.setText(""); status.setText("正在初始化 RKNN3 Runtime 1.1.0…");
        worker.execute(() -> {
            try {
                File model = copy(modelUri,"test.rknn"), weight = copy(weightUri,"test.weight");
                File bundled = new File(getApplicationInfo().nativeLibraryDir,"libwc_rknn3_test.so");
                File exe = new File(getFilesDir(),"rknn3_model_test");
                try (InputStream bin = new FileInputStream(bundled); OutputStream bout = new FileOutputStream(exe)) {
                    byte[] b = new byte[65536]; int n; while ((n = bin.read(b)) > 0) bout.write(b,0,n);
                }
                if (!exe.setExecutable(true, true)) throw new IOException("Cannot mark test executable");
                ProcessBuilder pb = new ProcessBuilder(exe.getAbsolutePath(), model.getAbsolutePath(), weight.getAbsolutePath(), "0x1", "", "", "", "100");
                pb.redirectErrorStream(true);
                pb.environment().put("LD_LIBRARY_PATH",getApplicationInfo().nativeLibraryDir);
                Process p = pb.start();
                StringBuilder all = new StringBuilder();
                try(BufferedReader br = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
                    String line; while((line=br.readLine())!=null) { all.append(line).append("\n"); final String s=all.toString(); runOnUiThread(() -> log.setText(s)); }
                }
                int code = p.waitFor();
                final String result = all.toString();
                runOnUiThread(() -> {
                    status.setText(code == 0 ? "测试程序正常结束。请检查日志中的模型运行耗时和 NPU 信息。" : "测试失败，退出码：" + code);
                    log.setText(result); run.setEnabled(true);
                });
            } catch(Exception e) {
                runOnUiThread(() -> { status.setText("启动失败：" + e); run.setEnabled(true); });
            }
        });
    }
    @Override protected void onDestroy() { worker.shutdownNow(); super.onDestroy(); }
}
