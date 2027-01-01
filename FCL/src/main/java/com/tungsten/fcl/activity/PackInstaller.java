package com.tungsten.fcl.activity;

import android.app.Activity;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class PackInstaller {

    public interface InstallCallback {
        void onProgress(int percent);
        void onSuccess();
        void onError(String message);
    }

    public static void downloadAndExtract(Activity activity, String zipUrl, File targetVersionsDir, InstallCallback callback) {
        new Thread(() -> {
            File tempZip = new File(activity.getCacheDir(), "temp_pack.zip");
            try {
                URL url = new URL(zipUrl);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setInstanceFollowRedirects(true);
                connection.connect();

                int fileLength = connection.getContentLength();
                InputStream input = new BufferedInputStream(connection.getInputStream());
                FileOutputStream output = new FileOutputStream(tempZip);

                byte[] data = new byte[8192];
                long total = 0;
                int count;
                while ((count = input.read(data)) != -1) {
                    total += count;
                    output.write(data, 0, count);
                    if (fileLength > 0) {
                        int percent = (int) (total * 100 / fileLength);
                        activity.runOnUiThread(() -> callback.onProgress(percent));
                    }
                }
                output.flush();
                output.close();
                input.close();

                activity.runOnUiThread(() -> callback.onProgress(100));
                if (!targetVersionsDir.exists()) {
                    targetVersionsDir.mkdirs();
                }

                ZipInputStream zis = new ZipInputStream(new BufferedInputStream(new FileInputStream(tempZip)));
                ZipEntry ze;
                byte[] buffer = new byte[8192];
                while ((ze = zis.getNextEntry()) != null) {
                    File outFile = new File(targetVersionsDir, ze.getName());
                    if (!outFile.getCanonicalPath().startsWith(targetVersionsDir.getCanonicalPath())) {
                        continue;
                    }
                    if (ze.isDirectory()) {
                        outFile.mkdirs();
                    } else {
                        outFile.getParentFile().mkdirs();
                        FileOutputStream fos = new FileOutputStream(outFile);
                        int len;
                        while ((len = zis.read(buffer)) != -1) {
                            fos.write(buffer, 0, len);
                        }
                        fos.close();
                    }
                    zis.closeEntry();
                }
                zis.close();
                tempZip.delete();

                activity.runOnUiThread(callback::onSuccess);

            } catch (Exception e) {
                e.printStackTrace();
                if (tempZip.exists()) tempZip.delete();
                activity.runOnUiThread(() -> callback.onError(e.getMessage()));
            }
        }).start();
    }
}
