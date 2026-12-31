package com.github.tvbox.osc.ui.dialog;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Environment;
import android.view.View;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.github.tvbox.osc.R;
import com.github.tvbox.osc.base.App;
import com.github.tvbox.osc.data.AppDataManager;
import com.github.tvbox.osc.ui.adapter.BackupAdapter;
import com.github.tvbox.osc.util.FileUtils;
import com.hjq.permissions.OnPermissionCallback;
import com.hjq.permissions.Permission;
import com.hjq.permissions.XXPermissions;
import com.owen.tvrecyclerview.widget.TvRecyclerView;

import org.jetbrains.annotations.NotNull;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import com.github.tvbox.osc.util.HawkConfig;     //xuameng恢复判断
/**
 * @author xuameng
 * @date :2026/12/31
 * @description:  新增备份恢复 shared_prefs目录，以便保存音轨、字幕用户选中记录
 */

public class BackupDialog extends BaseDialog {

    public BackupDialog(@NonNull @NotNull Context context) {
        super(context);
        setContentView(R.layout.dialog_backup);
        TvRecyclerView tvRecyclerView = ((TvRecyclerView) findViewById(R.id.list));
        BackupAdapter adapter = new BackupAdapter();
        tvRecyclerView.setAdapter(adapter);
        adapter.setNewData(allBackup());
        adapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                if (view.getId() == R.id.tvName) {
                    restore((String) adapter.getItem(position));
                }else if (view.getId() == R.id.tvDel) {
                    delete((String) adapter.getItem(position));
                    adapter.setNewData(allBackup());
                }
            }
        });
        findViewById(R.id.backupNow).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                backup();
                adapter.setNewData(allBackup());
            }
        });
        findViewById(R.id.storagePermission).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (XXPermissions.isGranted(getContext(), Permission.Group.STORAGE)) {
                    App.showToastShort(getContext(), "已获得存储权限！");
                } else {
                    XXPermissions.with(getContext())
                            .permission(Permission.Group.STORAGE)
                            .request(new OnPermissionCallback() {
                                @Override
                                public void onGranted(List<String> permissions, boolean all) {
                                    if (all) {
                                        adapter.setNewData(allBackup());
                                        App.showToastShort(getContext(), "已获得存储权限！");
                                    }
                                }

                                @Override
                                public void onDenied(List<String> permissions, boolean never) {
                                    if (never) {
                                        App.showToastShort(getContext(), "获取存储权限失败,请在系统设置中开启！");
                                        XXPermissions.startPermissionActivity(getContext(), permissions);     //xuameng  (Activity) BUG
                                    } else {
                                        App.showToastShort(getContext(), "获取存储权限失败！");
                                    }
                                }
                            });
                }
            }
        });
    }

    List<String> allBackup() {
        ArrayList<String> result = new ArrayList<>();
        try {
            String root = Environment.getExternalStorageDirectory().getAbsolutePath();
            File file = new File(root + "/jvhuiys_backup/");
            File[] list = file.listFiles();
            Arrays.sort(list, new Comparator<File>() {
                @Override
                public int compare(File o1, File o2) {
                    if (o1.isDirectory() && o2.isFile()) return -1;
                    return o1.isFile() && o2.isDirectory() ? 1 : o2.getName().compareTo(o1.getName());
                }
            });
            if (file.exists()) {
                for (File f : list) {
                    if (result.size() > 10) {
                        FileUtils.recursiveDelete(f);
                        continue;
                    }
                    if (f.isDirectory()) {
                        result.add(f.getName());
                    }
                }
            }
        } catch (Throwable e) {
            e.printStackTrace();
        }
        return result;
    }

    void restore(String dir) {
        try {
            String root = Environment.getExternalStorageDirectory().getAbsolutePath();
            File backup = new File(root + "/jvhuiys_backup/" + dir);
            if (backup.exists()) {
                File db = new File(backup, "sqlite");
                if (AppDataManager.restore(db)) {
                    byte[] data = FileUtils.readSimple(new File(backup, "hawk"));
                    if (data != null) {
                        String hawkJson = new String(data, "UTF-8");
                        JSONObject jsonObject = new JSONObject(hawkJson);
                        Iterator<String> it = jsonObject.keys();
                        SharedPreferences sharedPreferences = App.getInstance().getSharedPreferences("Hawk2", Context.MODE_PRIVATE);
                        while (it.hasNext()) {
                            String key = it.next();
                            String value = jsonObject.getString(key);
                            if (key.equals("cipher_key")) {
                                App.getInstance().getSharedPreferences("crypto.KEY_256", Context.MODE_PRIVATE).edit().putString(key, value).commit();
                            } else {
                                sharedPreferences.edit().putString(key, value).commit();
                            }
                        }
                        App.showToastShort(getContext(), "数据恢复成功！退出设置页面将重启应用！");
						HawkConfig.ISrestore = true;  //xuameng恢复成功,请重启应用
						// xuameng 恢复 SharedPreferences 的 XML 文件（Hawk2、audio_track_prefs 等）
						if (restoreSharedPreferencesXml(backup)) {
						    HawkConfig.ISrestore = true;  //xuameng恢复成功,请重启应用
						}
                    } else {
                        App.showToastShort(getContext(), "Hawk恢复失败!");
                    }
                } else {
                    App.showToastShort(getContext(), "DB文件恢复失败!");
                }
            }
        } catch (Throwable e) {
            e.printStackTrace();
        }
    }

    void backup() {
        try {
            String root = Environment.getExternalStorageDirectory().getAbsolutePath();
            File file = new File(root + "/jvhuiys_backup/");
            if (!file.exists())
                file.mkdirs();
            Date now = new Date();
            SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd-HHmmss");
            File backup = new File(file, f.format(now));
            backup.mkdirs();
            File db = new File(backup, "sqlite");
            if (AppDataManager.backup(db)) {
                SharedPreferences sharedPreferences = App.getInstance().getSharedPreferences("Hawk2", Context.MODE_PRIVATE);
                JSONObject jsonObject = new JSONObject();
                for (String key : sharedPreferences.getAll().keySet()) {
                    jsonObject.put(key, sharedPreferences.getString(key, ""));
                }
                sharedPreferences = App.getInstance().getSharedPreferences("crypto.KEY_256", Context.MODE_PRIVATE);
                for (String key : sharedPreferences.getAll().keySet()) {
                    jsonObject.put(key, sharedPreferences.getString(key, ""));
                }
                if (!FileUtils.writeSimple(jsonObject.toString().getBytes("UTF-8"), new File(backup, "hawk"))) {
                    backup.delete();
                    App.showToastShort(getContext(), "备份Hawk失败!");
                } else {
                    // xuameng 备份 SharedPreferences 的 XML 文件（Hawk2、audio_track_prefs 等）
                    if (!backupSharedPreferencesXml(backup)) {
                        App.showToastShort(getContext(), "备份shared_prefs目录失败!");
                    }
                    App.showToastShort(getContext(), "备份成功!");
                }
            } else {
                App.showToastShort(getContext(), "DB文件不存在!");
                backup.delete();
            }
        } catch (Throwable e) {
            e.printStackTrace();
            App.showToastShort(getContext(), "备份失败!");
        }
    }

    void delete(String dir) {
        try {
            String root = Environment.getExternalStorageDirectory().getAbsolutePath();
            File backup = new File(root + "/jvhuiys_backup/" + dir);
            FileUtils.recursiveDelete(backup);
            App.showToastShort(getContext(), "此备份已删除！");
        } catch (Throwable e) {
            e.printStackTrace();
        }
    }

    // xuameng SharedPreferences 的 XML 文件所在目录
    private File getSharedPrefsDir() {
        return new File(App.getInstance().getApplicationInfo().dataDir, "shared_prefs");
    }

    // xuameng 备份 SharedPreferences 的 XML 文件（Hawk2、audio_track_prefs 等）
    private boolean backupSharedPreferencesXml(File backup) {
        try {
            File srcDir = getSharedPrefsDir();
            if (srcDir == null || !srcDir.exists()) return false;
            File dstDir = new File(backup, "shared_prefs");
            if (!dstDir.exists() && !dstDir.mkdirs()) return false;
            File[] files = srcDir.listFiles();
            if (files == null) return false;
            int count = 0;
            for (File f : files) {
                if (f.isFile() && f.getName().endsWith(".xml")) {
                    if (copyXmlFile(f, new File(dstDir, f.getName()))) count++;
                }
            }
            return count > 0;
        } catch (Throwable e) {
            e.printStackTrace();
            return false;
        }
    }

    // xuameng 恢复 SharedPreferences 的 XML 文件
    private boolean restoreSharedPreferencesXml(File backup) {
        try {
            File srcDir = new File(backup, "shared_prefs");
            if (!srcDir.exists()) return false;
            File dstDir = getSharedPrefsDir();
            if (dstDir == null) return false;
            if (!dstDir.exists() && !dstDir.mkdirs()) return false;
            File[] files = srcDir.listFiles();
            if (files == null) return false;
            int count = 0;
            for (File f : files) {
                if (f.isFile() && f.getName().endsWith(".xml")) {
                    if (copyXmlFile(f, new File(dstDir, f.getName()))) count++;
                }
            }
            return count > 0;
        } catch (Throwable e) {
            e.printStackTrace();
            return false;
        }
    }

    // xuameng 复制文件内容（覆盖写入），用于 SharedPreferences 的 XML 备份与恢复
    private boolean copyXmlFile(File src, File dst) {
        FileInputStream in = null;
        FileOutputStream out = null;
        try {
            File parent = dst.getParentFile();
            if (parent != null && !parent.exists() && !parent.mkdirs()) return false;
            in = new FileInputStream(src);
            out = new FileOutputStream(dst);
            byte[] buffer = new byte[4096];
            int len;
            while ((len = in.read(buffer)) != -1) {
                out.write(buffer, 0, len);
            }
            out.flush();
            return true;
        } catch (Throwable e) {
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (in != null) in.close();
            } catch (Throwable ignored) {
            }
            try {
                if (out != null) out.close();
            } catch (Throwable ignored) {
            }
        }
    }
}
