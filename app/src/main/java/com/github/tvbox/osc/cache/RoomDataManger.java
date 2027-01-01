package com.github.tvbox.osc.cache;

import com.github.tvbox.osc.api.ApiConfig;
import com.github.tvbox.osc.bean.SourceBean;
import com.github.tvbox.osc.bean.VodInfo;
import com.github.tvbox.osc.data.AppDataManager;
import com.github.tvbox.osc.util.HawkConfig;
import com.github.tvbox.osc.util.HistoryHelper;
import com.github.tvbox.osc.base.App;

import com.orhanobut.hawk.Hawk;
import java.util.ArrayList;
import java.util.List;

import java.io.File;

/**
 * @author xuameng
 * @since 2027/01/01
 * 历史列表专用：只查轻量字段 解决大列表数据库崩溃
 * （已移除 dataJson 文件存储，历史记录全部落在数据库列里）
 */

public class RoomDataManger {

    //xuameng改：写入时只存数据库字段，不再生成 dataJson 文件
    public static void insertVodRecord(String sourceKey, VodInfo vodInfo) {
        VodRecordDao dao = AppDataManager.get().getVodRecordDao();
        Integer existingId = dao.getVodRecordId(sourceKey, vodInfo.id);

        VodRecord record = new VodRecord();
        if (existingId != null) {
            record.setId(existingId);
        }

        record.sourceKey = sourceKey;
        record.vodId = vodInfo.id;
        record.updateTime = System.currentTimeMillis();
        record.vodName = vodInfo.name;
        record.vodPic = vodInfo.pic;
        record.playNote = vodInfo.playNote;

        // ===== 写播放状态 =====
        record.currentPlayFlag = vodInfo.currentPlayFlag;
        record.currentPlayIndex = vodInfo.currentPlayIndex;
        record.playerCfg = vodInfo.playerCfg != null ? vodInfo.playerCfg : "";
        record.reverseSort = vodInfo.reverseSort ? 1 : 0;
        // ===== 结束 =====

        // 不再写 dataJson 文件
        record.dataJsonPath = null;

        dao.insert(record);
    }

    //xuameng改：历史记录统一从数据库摘要读取，不再读 dataJson 文件，避免文件缺失时取到空对象
    public static VodInfo getVodInfo(String sourceKey, String vodId) {
        VodRecordSummary summary = AppDataManager.get().getVodRecordDao().getVodRecordSummary(sourceKey, vodId);
        if (summary == null) {
            return null;
        }

        VodInfo vodInfo = new VodInfo();
        vodInfo.id = summary.vodId;
        vodInfo.name = summary.vodName;
        vodInfo.pic = summary.vodPic;
        vodInfo.sourceKey = summary.sourceKey;
        vodInfo.playNote = summary.playNote;
        vodInfo.playFlag = summary.currentPlayFlag;
        vodInfo.playIndex = summary.currentPlayIndex;
        vodInfo.currentPlayFlag = summary.currentPlayFlag;
        vodInfo.currentPlayIndex = summary.currentPlayIndex;
        vodInfo.playerCfg = summary.playerCfg != null ? summary.playerCfg : "";
        vodInfo.reverseSort = summary.reverseSort == 1;
        return vodInfo;
    }

    public static void deleteVodRecord(String sourceKey, VodInfo vodInfo) {
        //xuameng 兜底：数据对象为空时不做删除，避免空指针崩溃
        if (vodInfo == null) {
            return;
        }
        AppDataManager.get().getVodRecordDao().deleteBySourceAndVodId(sourceKey, vodInfo.id);
    }

    //xuameng 改：历史列表用摘要查询，不反序列化 dataJson
    public static List<VodInfo> getAllVodRecord(int limit) {
        int count = AppDataManager.get().getVodRecordDao().getCount();
        Integer index = Hawk.get(HawkConfig.HISTORY_NUM, 0);
        int hisNum = HistoryHelper.getHisNum(index);
        if (count > hisNum) {
            AppDataManager.get().getVodRecordDao().reserver(hisNum);
        }    

        List<VodRecordListSummary> summaryList =
                AppDataManager.get().getVodRecordDao().getHistorySummary(limit);

        List<VodInfo> vodInfoList = new ArrayList<>();
        for (VodRecordListSummary s : summaryList) {
            VodInfo info = new VodInfo();
            info.id = s.vodId;
            info.name = s.vodName;
            info.pic = s.vodPic;
            info.sourceKey = s.sourceKey;
            info.playNote = s.playNote;

            SourceBean sourceBean = ApiConfig.get().getSource(info.sourceKey);
            if (sourceBean != null && info.name != null) {
                vodInfoList.add(info);
            }
        }
        return vodInfoList;
    }

    public static void insertVodCollect(String sourceKey, VodInfo vodInfo) {
        VodCollect record = AppDataManager.get().getVodCollectDao().getVodCollect(sourceKey, vodInfo.id);
        if (record != null) {
            return;
        }
        record = new VodCollect();
        record.sourceKey = sourceKey;
        record.vodId = vodInfo.id;
        record.updateTime = System.currentTimeMillis();
        record.name = vodInfo.name;
        record.pic = vodInfo.pic;
        AppDataManager.get().getVodCollectDao().insert(record);
    }

    public static void deleteVodCollect(int id) {
        AppDataManager.get().getVodCollectDao().delete(id);
    }

    public static void deleteVodCollect(String sourceKey, VodInfo vodInfo) {
        VodCollect record = AppDataManager.get().getVodCollectDao().getVodCollect(sourceKey, vodInfo.id);
        if (record != null) {
            AppDataManager.get().getVodCollectDao().delete(record);
        }
    }
    
    public static void deleteVodCollectAll() {
        AppDataManager.get().getVodCollectDao().deleteAll();
    }

    public static void deleteVodRecordAll() {
        AppDataManager.get().getVodRecordDao().deleteAll();
        //xuameng改：清空历史时一并删除遗留的 dataJson 文件目录
        deleteLegacyJsonDir();
    }

    //xuameng 删除历史遗留的 dataJson 目录（新版本已不再生成该文件）
    private static void deleteLegacyJsonDir() {
        try {
            File dir = new File(App.getInstance().getFilesDir(), "vod_record");
            if (!dir.exists()) {
                return;
            }
            File[] files = dir.listFiles();
            if (files != null) {
                for (File file : files) {
                    file.delete();
                }
            }
            dir.delete();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static boolean isVodCollect(String sourceKey, String vodId) {
        VodCollect record = AppDataManager.get().getVodCollectDao().getVodCollect(sourceKey, vodId);
        return record != null;
    }

    public static List<VodCollect> getAllVodCollect() {
        return AppDataManager.get().getVodCollectDao().getAll();
    }
}
