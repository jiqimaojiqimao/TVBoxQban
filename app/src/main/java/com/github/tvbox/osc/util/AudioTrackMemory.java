package com.github.tvbox.osc.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Pair;

/**
 * xuameng 音轨\字幕记忆 20261231
 */
public class AudioTrackMemory {
    private static AudioTrackMemory instance;
    private final SharedPreferences prefs;
    private static final String PREFS_NAME = "audio_track_prefs";
    private static final String KEY_GROUP_SUFFIX = "_group";
    private static final String KEY_TRACK_SUFFIX = "_track";

    private AudioTrackMemory(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }
    public static synchronized AudioTrackMemory getInstance(Context context) {
        if (instance == null) {
            instance = new AudioTrackMemory(context);
        }
        return instance;
    }
    public void save(String playKey, int groupIndex, int trackIndex) {
        LOG.i("echo-AudioTrackMemory save playKey:"+playKey);
        playKey=playKey + "_exo";
        prefs.edit().putInt(playKey + KEY_GROUP_SUFFIX, groupIndex).putInt(playKey + KEY_TRACK_SUFFIX, trackIndex).apply();
    }
    public void save(String playKey, int trackIndex) {
        LOG.i("echo-AudioTrackMemory save playKey:"+playKey);
        prefs.edit().putInt(playKey +"_ijk" + KEY_TRACK_SUFFIX, trackIndex).apply();
    }
    public Pair<Integer,Integer> exoLoad(String playKey) {
        playKey=playKey + "_exo";
        Pair<Integer,Integer> p;
        int group = prefs.getInt(playKey + KEY_GROUP_SUFFIX, -1);
        int track = prefs.getInt(playKey + KEY_TRACK_SUFFIX, -1);
        if (group >= 0 && track >= 0) {
            p = Pair.create(group, track);
            return p;
        }
        return null;
    }
    public Integer ijkLoad(String playKey) {
        playKey=playKey + "_ijk";
        return prefs.getInt(playKey + KEY_TRACK_SUFFIX, -1);
    }

    // XUAMENG EXO新增删除方法
    public void deleteExoTrack(String playKey) {
        playKey = playKey + "_exo";
        prefs.edit()
            .remove(playKey + KEY_GROUP_SUFFIX)
            .remove(playKey + KEY_TRACK_SUFFIX)
            .apply();
    }
    // XUAMENG IJK新增删除方法
    public void deleteIjkTrack(String playKey) {
        playKey = playKey + "_ijk";
        prefs.edit().remove(playKey + KEY_TRACK_SUFFIX).apply();
    }

    // ==================== 字幕记忆（逻辑与音轨一致，键名各自独立、互不影响） ====================
    private static final String SUB_EXO_SUFFIX = "_sub_exo";
    private static final String SUB_IJK_SUFFIX = "_sub_ijk";
    private static final String KEY_SUB_GROUP_SUFFIX = "_sub_group";
    private static final String KEY_SUB_TRACK_SUFFIX = "_sub_track";
    private static final String KEY_SUB_RENDER_SUFFIX = "_sub_render";

    // XUAMENG EXO字幕保存（分组 + 轨道）
    public void saveSubtitle(String playKey, int groupIndex, int trackIndex) {
        saveSubtitle(playKey, -1, groupIndex, trackIndex);
    }

    // XUAMENG EXO字幕保存（渲染器 + 分组 + 轨道）
    // nextlib 的字幕渲染器不止一个，必须连同该项所属的渲染器下标一起记住，否则回读时可能取错渲染器
    public void saveSubtitle(String playKey, int renderId, int groupIndex, int trackIndex) {
        LOG.i("echo-AudioTrackMemory saveSubtitle playKey:"+playKey);
        String key = playKey + SUB_EXO_SUFFIX;
        prefs.edit()
            .putInt(key + KEY_SUB_RENDER_SUFFIX, renderId)
            .putInt(key + KEY_SUB_GROUP_SUFFIX, groupIndex)
            .putInt(key + KEY_SUB_TRACK_SUFFIX, trackIndex)
            .apply();
    }

    // XUAMENG IJK字幕保存
    public void saveSubtitle(String playKey, int trackIndex) {
        LOG.i("echo-AudioTrackMemory saveSubtitle playKey:"+playKey);
        prefs.edit().putInt(playKey + SUB_IJK_SUFFIX + KEY_SUB_TRACK_SUFFIX, trackIndex).apply();
    }

    // XUAMENG EXO字幕读取
    public Pair<Integer,Integer> exoLoadSubtitle(String playKey) {
        String key = playKey + SUB_EXO_SUFFIX;
        int group = prefs.getInt(key + KEY_SUB_GROUP_SUFFIX, -1);
        int track = prefs.getInt(key + KEY_SUB_TRACK_SUFFIX, -1);
        if (group >= 0 && track >= 0) {
            return Pair.create(group, track);
        }
        return null;
    }

    // XUAMENG EXO字幕读取（该项所属渲染器下标，未记录时返回 -1）
    public int exoLoadSubtitleRenderId(String playKey) {
        String key = playKey + SUB_EXO_SUFFIX;
        return prefs.getInt(key + KEY_SUB_RENDER_SUFFIX, -1);
    }

    // XUAMENG IJK字幕读取
    public Integer ijkLoadSubtitle(String playKey) {
        return prefs.getInt(playKey + SUB_IJK_SUFFIX + KEY_SUB_TRACK_SUFFIX, -1);
    }

    // XUAMENG EXO删除字幕记忆
    public void deleteExoSubtitle(String playKey) {
        String key = playKey + SUB_EXO_SUFFIX;
        prefs.edit()
            .remove(key + KEY_SUB_RENDER_SUFFIX)
            .remove(key + KEY_SUB_GROUP_SUFFIX)
            .remove(key + KEY_SUB_TRACK_SUFFIX)
            .apply();
    }

    // XUAMENG IJK删除字幕记忆
    public void deleteIjkSubtitle(String playKey) {
        prefs.edit().remove(playKey + SUB_IJK_SUFFIX + KEY_SUB_TRACK_SUFFIX).apply();
    }
    // ==================== 字幕记忆（逻辑与音轨一致，键名各自独立、互不影响） END ====================
}
