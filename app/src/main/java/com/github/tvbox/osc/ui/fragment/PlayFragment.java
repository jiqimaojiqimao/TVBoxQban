package com.github.tvbox.osc.ui.fragment;

import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.app.Activity;
import android.content.Context;
import android.content.pm.ActivityInfo;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.http.SslError;
import android.os.Build;
import android.text.Html;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.ConsoleMessage;
import android.webkit.CookieManager;
import android.webkit.JsPromptResult;
import android.webkit.JsResult;
import android.webkit.SslErrorHandler;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.FrameLayout;  //xuameng 音柱全屏与小窗口时大小变化
import android.widget.FrameLayout.LayoutParams; //xuameng 音柱全屏与小窗口时大小变化
import android.util.TypedValue;  //xuameng EXO调整字幕大小
import com.github.tvbox.osc.util.parser.SuperParse;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DiffUtil;

import com.github.catvod.crawler.Spider;
import com.google.gson.JsonObject;
import com.github.tvbox.osc.R;
import com.github.tvbox.osc.api.ApiConfig;
import com.github.tvbox.osc.base.App;
import com.github.tvbox.osc.base.BaseLazyFragment;
import com.github.tvbox.osc.bean.ParseBean;
import com.github.tvbox.osc.bean.SourceBean;
import com.github.tvbox.osc.bean.Subtitle;
import com.github.tvbox.osc.bean.VodInfo;
import com.github.tvbox.osc.cache.CacheManager;
import com.github.tvbox.osc.dlna.CastVideo;
import com.github.tvbox.osc.event.RefreshEvent;
import com.github.tvbox.osc.player.IjkMediaPlayer;
import com.github.tvbox.osc.player.EXOmPlayer;
import com.github.tvbox.osc.player.MyVideoView;
import com.github.tvbox.osc.player.MusicPlaybackService;  //xuameng音乐小窗口
import com.github.tvbox.osc.player.TrackInfo;
import com.github.tvbox.osc.player.TrackInfoBean;
import com.github.tvbox.osc.player.controller.VodController;
import com.github.tvbox.osc.server.ControlManager;
import com.github.tvbox.osc.ui.adapter.SelectDialogAdapter;
import com.github.tvbox.osc.ui.dialog.CastDeviceDialog;
import com.github.tvbox.osc.ui.dialog.SearchSubtitleDialog;
import com.github.tvbox.osc.ui.dialog.SelectDialog;
import com.github.tvbox.osc.ui.dialog.SubtitleDialog;
import com.github.tvbox.osc.util.AdBlocker;
import com.github.tvbox.osc.util.DefaultConfig;
import com.github.tvbox.osc.util.FileUtils;
import com.github.tvbox.osc.util.HawkConfig;
import com.github.tvbox.osc.util.LOG;
import com.github.tvbox.osc.util.MD5;
import com.github.tvbox.osc.util.PlayerHelper;
import com.github.tvbox.osc.util.VideoParseRuler;
import com.github.tvbox.osc.util.XWalkUtils;
import com.github.tvbox.osc.util.thunder.Jianpian;
import com.github.tvbox.osc.util.thunder.Thunder;
import com.github.tvbox.osc.viewmodel.SourceViewModel;
import com.lzy.okgo.OkGo;
import com.lzy.okgo.callback.AbsCallback;
import com.lzy.okgo.model.HttpHeaders;
import com.lzy.okgo.model.Response;
import com.obsez.android.lib.filechooser.ChooserDialog;
import com.orhanobut.hawk.Hawk;

import androidx.media3.common.Player;
import androidx.media3.common.text.Cue;
import com.github.tvbox.osc.bean.IJKCode;  //xuamengIJK切换用

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.jetbrains.annotations.NotNull;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONArray;  //xuameng 修复B站base64视频解析URL为 JSON的情况
import org.xwalk.core.XWalkJavascriptResult;
import org.xwalk.core.XWalkResourceClient;
import org.xwalk.core.XWalkSettings;
import org.xwalk.core.XWalkUIClient;
import org.xwalk.core.XWalkView;
import org.xwalk.core.XWalkWebResourceRequest;
import org.xwalk.core.XWalkWebResourceResponse;

import android.app.ActivityManager;   //xuameng播放详情：系统内存信息
import android.os.Process;             //xuameng播放详情：进程 CPU 时间
import android.os.SystemClock;         //xuameng播放详情：系统运行时间
import java.io.ByteArrayInputStream;
import java.io.BufferedReader;         //xuameng播放详情：读 /proc 与 /sys
import java.io.File;
import java.io.FileInputStream;        //xuameng播放详情：读 /proc 与 /sys
import java.io.FileOutputStream;
import java.io.InputStreamReader;      //xuameng播放详情：读 /proc 与 /sys
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;               //xuameng播放详情：格式化占用率与时长
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;  //xuameng 线程池防崩溃
import java.util.concurrent.atomic.AtomicInteger;
import java.net.URLEncoder;
import me.jessyan.autosize.utils.AutoSizeUtils;  //xuameng 音柱全屏与小窗口时大小变化
import me.jessyan.autosize.AutoSize;
import tv.danmaku.ijk.media.player.IMediaPlayer;
import tv.danmaku.ijk.media.player.IjkTimedText;
import xyz.doikki.videoplayer.player.AbstractPlayer;
import xyz.doikki.videoplayer.player.ProgressManager;
import xyz.doikki.videoplayer.player.VideoView;

import com.github.tvbox.osc.util.SubtitleHelper;  //xuameng 保存字幕颜色信息用

import com.github.tvbox.osc.ui.dialog.DanmuSettingDialog;  //xuameng 弹幕
import com.github.tvbox.osc.ui.dialog.EpisodeDialog;  //xuameng 剧集列表
import com.github.tvbox.osc.player.danmu.DanmuLoadController; //xuameng 弹幕
import com.github.tvbox.osc.api.DanmakuApi; //xuameng 弹幕
import com.github.tvbox.osc.ui.dialog.SearchDanmuDialog;  //xuameng 弹幕
import master.flame.danmaku.ui.widget.DanmakuView; //xuameng弹幕

public class PlayFragment extends BaseLazyFragment {
    public MyVideoView mVideoView;  //xuameng 改成public以便被调用
    private TextView mPlayLoadTip;
    private ImageView mPlayLoadErr;
    private ProgressBar mPlayLoading;
    private VodController mController;
    private SourceViewModel sourceViewModel;
    private Observer<JSONObject> playResultObserver;
    private Handler mHandler;
    private boolean isJianpian = false;  //xuameng判断视频是否为荐片
    private boolean selectExoTrack = false;  //xuameng判断exo选择音轨
    private int mRetryCountExo = 0;  //xuameng播放出错计数器
    private int mRetryCountIjk = 0;  //xuameng播放出错计数器
    private int mRetryCountJP = 0;  //xuameng播放出错计数器
    private static final int MAX_RETRIES = 2;  //xuameng播放出错切换2次
    private int currentSubtitleStyle = 0; // xuameng当前字幕颜色索引
    private boolean exitingPreview = false;  //xuameng是否彻底退出页面
    private boolean fullPreview  = false;  //xuameng 非小窗口模式返回后播放BUG
    boolean showPreview = Hawk.get(HawkConfig.SHOW_PREVIEW, true);  //xuameng true是显示小窗口,false是不显示小窗口
    private boolean subtitleOffsetLayoutBound = false;  //xuameng 字幕位移的布局监听只绑一次，避免多次播放重复叠加

    private boolean audioPlayback;  //xuameng音乐小窗口
    private boolean switchingPlayback;  //xuameng音乐小窗口
    private String playArtwork;  //xuameng音乐小窗口

    private DanmakuView mDanmuView; //xuameng 弹幕
    private DanmuLoadController danmuLoadController; //xuameng 弹幕
    private boolean reLoadDanmu  = false;  //xuameng 如果是解析嗅探地址重新下载弹幕

    @Override
    protected int getLayoutResID() {
        return R.layout.activity_play;
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void refresh(RefreshEvent event) {
        if (event.type == RefreshEvent.TYPE_SUBTITLE_SIZE_CHANGE) {
            int size = (int) event.obj;
            mController.mSubtitleView.setTextSize(size);
            mController.mExoSubtitleView.setFixedTextSize(TypedValue.COMPLEX_UNIT_SP, size); //xuameng EXO调整非图形字幕大小
            applyExoPgsSubtitleSize();  // xuameng 让 EXO 的 PGS等图形字幕在全屏与小窗口时正确显示大小
            applySubtitleOffset(SubtitleHelper.getTextOffset()); //xuameng 全屏/小窗切换后按新尺寸重算字幕上下偏移
            mController.mLrcView.setNormalTextSize(size);   //xuameng 设置LRC歌词 全屏非全屏状态同步
            mController.mLrcView.setHighlightTextSize(size);  //xuameng 设置LRC歌词 全屏非全屏状态同步
        } else if (event.type == RefreshEvent.TYPE_PAUSE_VOD) {
            mController.mPauseIngXu();   //xuameng 全屏时如果是暂停状态就显示暂停图标
        } else if (event.type == RefreshEvent.TYPE_SET_DANMU_SETTINGS) { //xuameng 弹幕
            setDanmuViewSettings(event.obj instanceof Boolean && (Boolean) event.obj);
        } else if (event.type == RefreshEvent.TYPE_DANMU_REFRESH) { //xuameng 弹幕
            checkDanmu(event.obj instanceof String ? (String) event.obj : "");
        }else if (event.type == RefreshEvent.TYPE_PLAY_PUSH_ERROR) {  //xuameng远程推送解析数据为空判断
            pauseForHidden();
            mController.imageHide();  //xuameng隐藏图片
            errorWithRetry("接收到推送数据错误", false);
        } 
    }

    @Override
    protected void init() {
        EventBus.getDefault().register(this);
        initView();
        initDanmuView(); //xuameng 弹幕
        initViewModel();
        initData();
        Hawk.put(HawkConfig.PLAYER_IS_LIVE,false);  //xuameng新增
        HawkConfig.exoSubtitle = false;  //xuameng 判断当前是否播放EXO内置字幕
    }

    private void initDanmuView() { //xuameng 弹幕
        mDanmuView = mController.getDanmuView();
        danmuLoadController = new DanmuLoadController(mVideoView, mController, mDanmuView);
    }

    private void setDanmuViewSettings(boolean reload) { //xuameng 弹幕
        if (danmuLoadController != null) danmuLoadController.applySettings(reload);
    }

    private void checkDanmu(String danmu) {  //xuameng 弹幕
        checkDanmu(danmu, null);
    }

    private void checkDanmu(String danmu, DanmuLoadController.LoadCallback callback) {  //xuameng 弹幕
        if (danmuLoadController != null) {
            VodInfo.VodSeries series = mVodInfo == null ? null : getCurrentSeries(mVodInfo.playFlag, mVodInfo.playIndex);
            danmuLoadController.check(danmu, mVodInfo == null ? "" : mVodInfo.name, series == null ? "" : series.name, callback);
        }
    }

    private void startDanmuIfReady() {  //xuameng 弹幕
        if (danmuLoadController != null) danmuLoadController.startIfReady();
    }

    private void resetDanmuState() {  //xuameng 弹幕
        if (danmuLoadController != null) danmuLoadController.reset();
    }

    public long getSavedProgress(String url) {
        int st = 0;
        try {
            st = mVodPlayerCfg.getInt("st");
        } catch (JSONException e) {
            e.printStackTrace();
        }
        long skip = st * 1000L;
        Object theCache=CacheManager.getCache(MD5.string2MD5(url));
        if (theCache == null) {
            return skip;
        }
        long rec = 0;
        if (theCache instanceof Long) {
            rec = (Long) theCache;
        } else if (theCache instanceof String) {
            try {
                rec = Long.parseLong((String) theCache);
            } catch (NumberFormatException e) {
                LOG.i("echo-String value is not a valid long.");
            }
        } else {
            LOG.i("echo-Value cannot be converted to long.");
        }
        return Math.max(rec, skip);
    }

    private void initView() {
        mHandler = new Handler(new Handler.Callback() {
            @Override
            public boolean handleMessage(@NonNull Message msg) {
                switch (msg.what) {
                    case 100:
                        stopParse();
                        errorWithRetry("嗅探此源错误", false);
                        break;
                }
                return false;
            }
        });
        mVideoView = findViewById(R.id.mVideoView);
        mPlayLoadTip = findViewById(R.id.play_load_tip);
        mPlayLoading = findViewById(R.id.play_loading);
        mPlayLoadErr = findViewById(R.id.play_load_error);
        mController = new VodController(requireContext());
        mController.setCanChangePosition(true);
        mController.setEnableInNormal(true);
        mController.setGestureEnabled(true);
        ProgressManager progressManager = new ProgressManager() {
            @Override
            public void saveProgress(String url, long progress) {
                if (progress == 0) return;    //xuameng 不save
                CacheManager.save(MD5.string2MD5(url), progress);
            }

            @Override
            public long getSavedProgress(String url) {
                return PlayFragment.this.getSavedProgress(url);
            }
        };
        mVideoView.setProgressManager(progressManager);
        mVideoView.addOnStateChangeListener(new VideoView.SimpleOnStateChangeListener() {
            @Override
            public void onPlayStateChanged(int playState) {
                startDanmuIfReady();
                if (reLoadDanmu){
                    setDanmuViewSettings(true);
				}

                if (switchingPlayback) {  //xuameng音乐小窗口
                    if (playState == VideoView.STATE_PLAYBACK_COMPLETED) {
                        LOG.i("echo-music keep session while resolving next episode");
                        return;
                    } else if (playState == VideoView.STATE_ERROR) {
                        switchingPlayback = false;
                        audioPlayback = false;
                    } else if (isStartedPlayState(playState)) {
                        Boolean audioOnly = getAudioOnlyPlayback();
                        if (audioOnly != null) {
                            switchingPlayback = false;
                            audioPlayback = audioOnly;
                        }
                    }
                }
                if (!switchingPlayback) updateMusicSession();
            }
        });
        mController.setListener(new VodController.VodControlListener() {
            @Override
            public void showDanmuSetting() {   //xuameng 弹幕设置
                DanmuSettingDialog dialog = new DanmuSettingDialog(requireContext(), mDanmuView);
                dialog.setDanmuSearchListener(new DanmuSettingDialog.DanmuSearchListener() {
                    @Override
                    public void openSearchDanmuDialog() {
                        SearchDanmuDialog searchDanmuDialog = new SearchDanmuDialog(requireContext());
                        searchDanmuDialog.setDanmuLoader(new SearchDanmuDialog.DanmuLoader() {
                            @Override
                            public void loadDanmu(String danmu) {
                                if (!isAdded()) return;
                                checkDanmu(danmu);
                            }
                        });
                        VodInfo.VodSeries series = mVodInfo == null ? null : getCurrentSeries(mVodInfo.playFlag, mVodInfo.playIndex);
                        searchDanmuDialog.setEpisode(series == null ? "" : series.name);
                        searchDanmuDialog.setSearchWord(mVodInfo == null ? "" : mVodInfo.name);
                        searchDanmuDialog.show();
                    }
                });
                dialog.show();
            }

            @Override
            public boolean toggleDanmu() {
                return danmuLoadController != null && danmuLoadController.toggle();
            }

            @Override
            public void searchDanmuUi(boolean longClick) {  //xuameng 弹幕搜索
                VodInfo.VodSeries series = mVodInfo == null ? null : getCurrentSeries(mVodInfo.playFlag, mVodInfo.playIndex);
                ApiConfig.get().searchDanmuUi(mVodInfo == null ? "" : mVodInfo.name, series == null ? "" : series.name, longClick);
            }

            @Override
            public void playNext(boolean rmProgress) {
                String preProgressKey = progressKey;
                PlayFragment.this.playNext(rmProgress);
                if (rmProgress && preProgressKey != null)
                    CacheManager.delete(MD5.string2MD5(preProgressKey), 0);
            }

            @Override
            public void playPre() {
                PlayFragment.this.playPrevious();
            }

            @Override
            public void showEpisodeDialog() {
                PlayFragment.this.showEpisodeDialog();
            }

            @Override
            public void changeParse(ParseBean pb) {
                autoRetryCount = 0;
                mRetryCountExo = 0;  //xuameng播放出错计数器重置
                mRetryCountIjk = 0;
                mRetryCountJP = 0;
                reLoadDanmu  = true;  //xuameng 如果是解析嗅探地址重新下载弹幕
                doParse(pb);
            }

            @Override
            public void updatePlayerCfg() {
                mVodInfo.playerCfg = mVodPlayerCfg.toString();
                EventBus.getDefault().post(new RefreshEvent(RefreshEvent.TYPE_REFRESH, mVodPlayerCfg));
            }

            @Override
            public void replay(boolean replay) {
                autoRetryCount = 0;
                mRetryCountExo = 0;  //xuameng播放出错计数器重置
                mRetryCountIjk = 0;
                mRetryCountJP = 0;
                if(replay){  //xuameng新增
                    play(true);
                }else {
                    play(false);
                }  //xuameng新增完
            }

            @Override
            public void errReplay() {
                errorWithRetry("播放此源错误", false);
            }

            public void hideTipXu() {        //xuameng隐藏错误信息
               if (mPlayLoadTip.getVisibility() == View.VISIBLE){
                   mPlayLoadTip.setVisibility(View.GONE);
               }
               if (mPlayLoading.getVisibility() == View.VISIBLE){
                   mPlayLoading.setVisibility(View.GONE);
               }
               if (mPlayLoadErr.getVisibility() == View.VISIBLE){
                   mPlayLoadErr.setVisibility(View.GONE);
               }
            }

            @Override
            public void selectSubtitle() {
                try {
                    selectMySubtitle();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void selectAudioTrack() {
                selectMyAudioTrack();
            }

            @Override
            public void selectVideoTrack() {
                selectMyVideoTrack();
            }

            @Override
            public void prepared() {
                initSubtitleView();
                initAudioView();
                if (mVideoView != null) mVideoView.prepared();
                startDanmuIfReady(); //xuameng 弹幕
                if (reLoadDanmu){
                    setDanmuViewSettings(true);
                }
            }

            @Override
            public void startPlayUrl(String url, HashMap<String, String> headers) {  //xuameng广告过滤
                if (!TextUtils.isEmpty(m3u8SourceUrl) && !isM3u8ProxyUrl(url)) clearM3u8ProxyUrl();
                goPlayUrl(url, headers);
            }

            @Override
            public void onM3u8ProxyUrl(String proxyUrl, String sourceUrl) {  //xuameng广告过滤
                m3u8ProxyUrl = proxyUrl;
                m3u8SourceUrl = sourceUrl;
            }

            @Override
            public void clickCast() {   //xuameng 投屏
                showCastDialog();
            }
        });
        mController.setOnMediaInfoProvider(new VodController.OnMediaInfoProvider() {   //xuameng 播放详情
            @Override
            public String getMediaInfoText() {
                return buildPlaybackInfoText();
            }
        });
        mVideoView.setVideoController(mController);
    }

    private void showCastDialog() {
        if (TextUtils.isEmpty(webPlayUrl)) {
            App.showToastShort(mContext, "播放地址为空！无法投屏！");
            return;
        }
        HashMap<String, String> headers = webHeaderMap == null ? null : new HashMap<>(webHeaderMap);
        CastVideo video = new CastVideo(getCastUrl(webPlayUrl), getCastTitle(), headers, getCastPosition());
        CastDeviceDialog dialog = new CastDeviceDialog(requireActivity(), video);
        dialog.setOnCastListener(new CastDeviceDialog.OnCastListener() {
            @Override
            public void onCastSuccess() {
                if (mVideoView != null) mVideoView.pause();
            }

            @Override
            public void onCastFailed() {
            }
        });
        dialog.show();
    }

    private String getCastTitle() {
        if (mVodInfo == null) return "聚汇影视";
        try {
            VodInfo.VodSeries series = mVodInfo.seriesMap.get(mVodInfo.playFlag).get(mVodInfo.playIndex);
            return mVodInfo.name + " " + series.name;
        } catch (Exception e) {
            return TextUtils.isEmpty(mVodInfo.name) ? "聚汇影视" : mVodInfo.name;
        }
    }

    private long getCastPosition() {
        try {
            return mVideoView == null ? 0 : mVideoView.getCurrentPosition();
        } catch (Exception e) {
            return 0;
        }
    }

    private String getCastUrl(String url) {
        if (TextUtils.isEmpty(url)) return url;
        if (isM3u8ProxyUrl(url) && !TextUtils.isEmpty(m3u8SourceUrl)) return m3u8SourceUrl;
        String local = ControlManager.get().getAddress(true);
        String server = ControlManager.get().getAddress(false);
        if (!TextUtils.isEmpty(local) && !TextUtils.isEmpty(server) && url.startsWith(local)) {
            return server + url.substring(local.length());
        }
        return url;
    }

    // ===== xuameng 播放详情文本：VodController.java“详情显示”每秒回调一次 =====
    // 按“文件 / 系统 / 显示 / 视频 / 音频”分组显示，子项用两格缩进（等宽字体下对齐）
    private String buildPlaybackInfoText() {
        StringBuilder sb = new StringBuilder();
        AbstractPlayer mp = (mVideoView == null) ? null : mVideoView.getMediaPlayer();

        // ---------- 文件 ----------
        sb.append("文件:\n");
        sb.append("  标题: ").append(getCastTitle()).append('\n');
        if (mp != null) {
            try {
                long duration = mp.getDuration();
                long position = mp.getCurrentPosition();
                sb.append("  时长: ").append(formatDuration(duration)).append('\n');
                sb.append("  进度: ").append(formatDuration(position)).append(" / ").append(formatDuration(duration));
                if (duration > 0) {
                    long percent = position * 100 / duration;
                    if (percent < 0) percent = 0;
                    if (percent > 100) percent = 100;
                    sb.append(" (已播放").append(percent).append("%)");
                }
                sb.append('\n');
                long buffered = duration * mp.getBufferedPercentage() / 100 - position;
                if (buffered < 0) buffered = 0;
                sb.append("  缓冲: ").append(buffered / 1000).append(" 秒\n");
            } catch (Exception e) {
                // 播放器已释放等异常忽略，继续拼后面的信息
            }
        }
        sb.append("  协议: ").append(protocolOf(webPlayUrl)).append('\n');

        // ---------- 系统 ----------
        sb.append("系统:\n");
        sb.append("  CPU: ").append(SystemStats.cpuText()).append('\n');
        sb.append("  内存: ").append(SystemStats.memoryText(mContext)).append('\n');
        sb.append("  GPU: ").append(SystemStats.gpuText()).append('\n');

        // ---------- 显示 ----------
        try {
            int w = getResources().getDisplayMetrics().widthPixels;
            int h = getResources().getDisplayMetrics().heightPixels;
            float refresh = 0f;
            try {
                refresh = requireActivity().getWindowManager().getDefaultDisplay().getRefreshRate();
            } catch (Exception ignored) {
            }
            sb.append("显示:\n");
            sb.append("  分辨率: ").append(Math.min(w, h)).append(" x ").append(Math.max(w, h)).append('\n');
            sb.append("  刷新率: ").append(refresh).append(" Hz\n");
        } catch (Exception ignored) {
        }

        // ---------- 视频 / 音频（由播放器提供） ----------
        if (mp instanceof EXOmPlayer) {
            sb.append(((EXOmPlayer) mp).getMediaDebugInfo());
        } else {
            sb.append("视频/音频:\n");
            sb.append("  当前播放器: ").append(mp == null ? "无" : mp.getClass().getSimpleName())
                    .append("（详情仅支持 ExoPlayer）\n");
        }
        return sb.toString();
    }

    /** xuameng 播放详情：毫秒转 mm:ss 或 hh:mm:ss */
    private static String formatDuration(long ms) {
        if (ms <= 0) {
            return "00:00";
        }
        long total = ms / 1000;
        long h = total / 3600;
        long m = (total % 3600) / 60;
        long s = total % 60;
        return h > 0
                ? String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
                : String.format(Locale.US, "%02d:%02d", m, s);
    }

    /** xuameng 播放详情：从播放地址推断协议 */
    private static String protocolOf(String uri) {
        if (TextUtils.isEmpty(uri)) {
            return "未知";
        }
        String u = uri.toLowerCase(Locale.US);
        int idx = u.indexOf("://");
        if (idx > 0) {
            String scheme = u.substring(0, idx);
            return scheme.startsWith("http") ? "http(s)" : scheme;
        }
        return u.startsWith("/") ? "本地文件" : "未知";
    }

    // ===== xuameng 播放详情：系统占用率（CPU / 内存 / GPU）=====
    // CPU：优先 /proc/stat（Android 8 起第三方应用通常被 SELinux 拦），读不到时按 cpufreq 频率估算：
    //      cpuN/cpufreq/stats/time_in_state 区间增量（该核平均频率 / 该核最高频率）→ 各核 scaling_cur_freq → 受限文案
    // GPU：按厂商节点定路径探测，晶晨（解码器 omx.amlogic）走 ARM Mali kbase，模块参数在 /sys/module/mali_kbase/parameters；
    //      目录枚举只做一次并缓存，读失败的路径累计 3 次后不再重试，避免每秒触发 SELinux 拒绝日志
    private static class SystemStats {

        // ---------- CPU：/proc/stat ----------
        private static long sLastCpuTotal = -1L;
        private static long sLastCpuIdle = -1L;
        private static long sLastAppCpuMs = -1L;
        private static long sLastWallMs = -1L;
        private static long sLastCpuTextAt = -1L;
        private static String sLastCpuText = null;

        /** 读失败的 sysfs 节点计数：静态节点累计失败 3 次后不再重试，重试只会重复触发 SELinux 拒绝 */
        private static final Map<String, Integer> sPathFails = new HashMap<>();

        /** 最近一次 CPU 节点读取失败原因：EACCES(被拒) / ENOENT(节点不存在) */
        private static String sCpuFailKind = null;

        /** time_in_state 上次快照：sTisLast[c][i] 为第 c 核第 i 个频点的累计驻留时间；sCoreMaxKhz[c] 为该核最高频 */
        private static long[][] sTisLast = null;
        private static long[] sCoreMaxKhz = null;

        /** 形如 "88% (系统·频率估算) / 应用 9%"；应用值为“占整机”百分比，已按核心数折算，不会超过 100% */
        static String cpuText() {
            long now = SystemClock.elapsedRealtime();
            if (sLastCpuText != null && now - sLastCpuTextAt < 900L) {
                return sLastCpuText;
            }
            StringBuilder sb = new StringBuilder();
            sb.append(cpuSystemText());

            long appCpu = safeAppCpuMs();
            if (appCpu >= 0 && sLastAppCpuMs >= 0 && now > sLastWallMs) {
                long dApp = appCpu - sLastAppCpuMs;
                if (dApp < 0) {
                    dApp = 0;
                }
                // Process.getElapsedCpuTime() 是多核累加值，除以核心数才是“占整机”百分比
                int cores = Math.max(1, Runtime.getRuntime().availableProcessors());
                float appPct = dApp * 100f / (now - sLastWallMs) / cores;
                if (appPct > 100f) {
                    appPct = 100f;
                }
                sb.append(String.format(Locale.US, " / 应用 %.0f%%", appPct));
            }
            if (appCpu >= 0) {
                sLastAppCpuMs = appCpu;
                sLastWallMs = now;
            }
            sLastCpuText = sb.toString();
            sLastCpuTextAt = now;
            return sLastCpuText;
        }

        /** 系统占用：/proc/stat 读得到就用它，否则退到 sysfs 频率估算 */
        private static String cpuSystemText() {
            long[] stat = readCpuStat();
            if (stat != null) {
                long total = stat[0];
                long idle = stat[1];
                String text;
                if (sLastCpuTotal > 0 && total > sLastCpuTotal) {
                    long dTotal = total - sLastCpuTotal;
                    long dIdle = idle - sLastCpuIdle;
                    if (dIdle < 0) {
                        dIdle = 0;
                    }
                    if (dIdle > dTotal) {
                        dIdle = dTotal;
                    }
                    text = String.format(Locale.US, "%.0f%% (系统·/proc/stat)", (dTotal - dIdle) * 100f / dTotal);
                } else {
                    text = "-- (系统·/proc/stat)";
                }
                sLastCpuTotal = total;
                sLastCpuIdle = idle;
                return text;
            }
            return cpuByFreq();
        }

        /** /proc/stat 读不到时的回退：一级 time_in_state 频率估算，二级各核当前频率，都不可用给受限文案 */
        private static String cpuByFreq() {
            String byState = cpuByTimeInState();
            if (byState != null) {
                return byState;
            }
            String byCur = cpuByCurFreq();
            if (byCur != null) {
                return byCur;
            }
            if (sCpuFailKind != null) {
                return "平台受限 (" + sCpuFailKind + "·需系统应用/root)";
            }
            return "平台受限 (需系统应用/root)";
        }

        /**
         * 逐核 time_in_state 区间增量：该核「平均频率 / 该核最高频率」，再对各核取平均。
         * 首次只记基线，返回“-- (系统·频率估算)”，下一秒才出值。
         */
        private static String cpuByTimeInState() {
            int cores = Math.max(1, Runtime.getRuntime().availableProcessors());
            if (sTisLast == null || sTisLast.length != cores) {
                sTisLast = new long[cores][];
                sCoreMaxKhz = new long[cores];
            }
            long[][] freqTab = new long[cores][];
            long[][] curTab = new long[cores][];
            boolean anyRead = false;
            for (int c = 0; c < cores; c++) {
                long[] pairs = readTimeInStatePairs(c);
                if (pairs == null) {
                    continue;
                }
                anyRead = true;
                int n = pairs.length / 2;
                freqTab[c] = new long[n];
                curTab[c] = new long[n];
                long coreMax = 0L;
                for (int i = 0; i < n; i++) {
                    freqTab[c][i] = pairs[i * 2];
                    curTab[c][i] = pairs[i * 2 + 1];
                    if (freqTab[c][i] > coreMax) {
                        coreMax = freqTab[c][i];
                    }
                }
                if (coreMax > 0L) {
                    sCoreMaxKhz[c] = coreMax;
                }
            }
            if (!anyRead) {
                return null;
            }
            double ratioSum = 0d;
            int ratioCount = 0;
            for (int c = 0; c < cores; c++) {
                long[] cur = curTab[c];
                if (cur == null) {
                    continue;
                }
                long[] prev = sTisLast[c];
                if (prev != null && prev.length == cur.length) {
                    long sumTime = 0L;
                    double sumFreqTime = 0d;
                    for (int i = 0; i < cur.length; i++) {
                        long d = cur[i] - prev[i];
                        if (d <= 0L) {
                            continue;
                        }
                        sumTime += d;
                        sumFreqTime += (double) freqTab[c][i] * (double) d;
                    }
                    if (sumTime > 0L && sCoreMaxKhz[c] > 0L) {
                        float ratio = (float) (sumFreqTime / (double) sumTime / (double) sCoreMaxKhz[c]);
                        if (ratio < 0f) {
                            ratio = 0f;
                        } else if (ratio > 1f) {
                            ratio = 1f;
                        }
                        ratioSum += ratio;
                        ratioCount++;
                    }
                }
                sTisLast[c] = cur;
            }
            if (ratioCount == 0) {
                return "-- (系统·频率估算)";
            }
            return String.format(Locale.US, "%.0f%% (系统·频率估算)",
                    clampPct((int) Math.round(ratioSum * 100d / ratioCount)));
        }

        /** 再退一级：各核当前频率之和占各核最高频之和的比例（瞬时近似，口径与上一级不同） */
        private static String cpuByCurFreq() {
            int cores = Math.max(1, Runtime.getRuntime().availableProcessors());
            long curSum = 0L;
            long maxSum = 0L;
            for (int c = 0; c < cores; c++) {
                long cur = readFreqKhz("/sys/devices/system/cpu/cpu" + c + "/cpufreq/scaling_cur_freq");
                if (cur <= 0L) {
                    continue;
                }
                long max = readFreqKhz("/sys/devices/system/cpu/cpu" + c + "/cpufreq/cpuinfo_max_freq");
                if (max <= 0L && sCoreMaxKhz != null && c < sCoreMaxKhz.length) {
                    max = sCoreMaxKhz[c];
                }
                if (max <= 0L) {
                    continue;
                }
                curSum += cur;
                maxSum += max;
            }
            if (maxSum <= 0L) {
                return null;
            }
            return String.format(Locale.US, "%.0f%% (系统·当前频率)",
                    clampPct((int) Math.round(curSum * 100d / maxSum)));
        }

        /** 读 cpuN/cpufreq/stats/time_in_state，返回 [频率kHz, 驻留时间, ...]；读不到返回 null */
        private static long[] readTimeInStatePairs(int core) {
            String path = "/sys/devices/system/cpu/cpu" + core + "/cpufreq/stats/time_in_state";
            if (isDeadPath(path)) {
                return null;
            }
            BufferedReader reader = null;
            try {
                reader = new BufferedReader(new InputStreamReader(new FileInputStream(path)), 512);
                java.util.ArrayList<Long> vals = new java.util.ArrayList<>();
                String line;
                while ((line = reader.readLine()) != null) {
                    String s = line.trim();
                    if (s.length() == 0 || s.charAt(0) == '#') {
                        continue;
                    }
                    String[] p = s.split("\\s+");
                    if (p.length < 2) {
                        continue;
                    }
                    long freq = parseLongSafe(p[0]);
                    long time = parseLongSafe(p[1]);
                    if (freq <= 0L || time < 0L) {
                        continue;
                    }
                    vals.add(Long.valueOf(freq));
                    vals.add(Long.valueOf(time));
                }
                if (vals.size() < 2) {
                    markPathFail(path);
                    return null;
                }
                long[] out = new long[vals.size()];
                for (int i = 0; i < out.length; i++) {
                    out[i] = vals.get(i).longValue();
                }
                markPathOk(path);
                return out;
            } catch (Throwable t) {
                noteCpuFail(t);
                markPathFail(path);
                return null;
            } finally {
                closeQuietly(reader);
            }
        }

        /** 读单一数字的 CPU 频率节点（kHz），失败时记录原因 */
        private static long readFreqKhz(String path) {
            if (isDeadPath(path)) {
                return -1L;
            }
            BufferedReader reader = null;
            try {
                reader = new BufferedReader(new InputStreamReader(new FileInputStream(path)), 128);
                String line = reader.readLine();
                long v = line == null ? -1L : parseLongSafe(line);
                if (v > 0L) {
                    markPathOk(path);
                } else {
                    markPathFail(path);
                }
                return v;
            } catch (Throwable t) {
                noteCpuFail(t);
                markPathFail(path);
                return -1L;
            } finally {
                closeQuietly(reader);
            }
        }

        /** 记录 CPU 节点的读取失败原因，供受限文案区分“被权限拒绝”与“节点不存在” */
        private static void noteCpuFail(Throwable t) {
            if (sCpuFailKind != null) {
                return;
            }
            String msg = (t == null || t.getMessage() == null) ? "" : t.getMessage();
            String lower = msg.toLowerCase(Locale.US);
            if (lower.contains("denied") || lower.contains("permission")) {
                sCpuFailKind = "EACCES";
            } else if (lower.contains("no such file") || lower.contains("not exist")) {
                sCpuFailKind = "ENOENT";
            }
        }

        /** 形如 "3900 MB 总 / 1800 MB 可用   应用堆 210 / 512 MB" */
        static String memoryText(Context context) {
            if (context == null) {
                return "不可读";
            }
            try {
                ActivityManager am = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
                if (am == null) {
                    return "不可读";
                }
                ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
                am.getMemoryInfo(mi);
                long totalMb = mi.totalMem / 1048576L;
                long availMb = mi.availMem / 1048576L;
                Runtime rt = Runtime.getRuntime();
                long appUsed = (rt.totalMemory() - rt.freeMemory()) / 1048576L;
                long appMax = rt.maxMemory() / 1048576L;
                return totalMb + " MB(总数) / " + availMb + " MB(可用) / 应用堆 " + appUsed + " / " + appMax + " MB";
            } catch (Throwable t) {
                return "不可读";
            }
        }

        // ---------- GPU ----------
        /**
         * 利用率探测顺序：
         *   1) 晶晨（omx.amlogic）走 ARM Mali kbase 驱动，模块参数 mali_gpu_utilization（0~255）
         *   2) Mali 固定节点 mali0 / gpusysfs
         *   3) 高通 kgsl
         *   4) 其它平台百分比节点（三星、联发科等）
         *   5) devfreq（目录只列举一次）
         *   6) 扫描 .mali / .gpu 目录（只扫一次）
         *   7) 只拿得到频率时的兜底
         */
        static String gpuText() {
            int pct = parseKbasePct(readTextOnce("/sys/module/mali_kbase/parameters/mali_gpu_utilization"));
            if (pct >= 0) {
                return clampPct(pct) + "% (mali_kbase)" + clockSuffix("/sys/module/mali_kbase/parameters/mali_gpu_clock");
            }

            pct = parseUtilization(readTextOnce("/sys/class/misc/mali0/device/utilization"));
            if (pct >= 0) {
                return clampPct(pct) + "% (mali0)" + clockSuffix("/sys/class/misc/mali0/device/clock");
            }
            pct = parseUtilization(readTextOnce("/sys/devices/platform/gpusysfs/gpu_busy"));
            if (pct >= 0) {
                return clampPct(pct) + "% (gpusysfs)" + clockSuffix("/sys/devices/platform/gpusysfs/gpu_clock");
            }

            pct = parseUtilization(readTextOnce("/sys/class/kgsl/kgsl-3d0/gpu_busy_percentage"));
            if (pct >= 0) {
                return clampPct(pct) + "% (kgsl)";
            }
            String busy = readTextOnce("/sys/class/kgsl/kgsl-3d0/gpubusy");
            if (busy != null) {
                String[] parts = busy.split("\\s+");
                if (parts.length >= 2) {
                    long b = parseLongSafe(parts[0]);
                    long total = parseLongSafe(parts[1]);
                    if (b >= 0L && total > 0L) {
                        return clampPct((int) (b * 100L / total)) + "% (kgsl)";
                    }
                }
            }

            String[] genericPaths = {
                    "/sys/kernel/gpu/gpu_busy_percentage",
                    "/sys/kernel/gpu/gpu_busy",
                    "/sys/kernel/ged/hal/gpu_utilization",
            };
            for (String path : genericPaths) {
                pct = parseUtilization(readTextOnce(path));
                if (pct >= 0) {
                    return clampPct(pct) + "%";
                }
            }

            String byDevfreq = readDevfreqGpu();
            if (byDevfreq != null) {
                return byDevfreq;
            }

            String byDir = readMaliDirGpu();
            if (byDir != null) {
                return byDir;
            }

            String onlyFreq = readGpuFreqOnly();
            if (onlyFreq != null) {
                return onlyFreq;
            }
            return "不可读 (无该节点或无权限)";
        }

        /** mali_kbase 的 mali_gpu_utilization 是 0~255，需折算成百分比；<=100 时按已是百分比处理 */
        private static int parseKbasePct(String raw) {
            if (raw == null) {
                return -1;
            }
            int v = firstInt(raw);
            if (v < 0) {
                return -1;
            }
            if (v <= 100) {
                return v;
            }
            return (int) Math.round(v * 100d / 255d);
        }

        /** 通用利用率解析：支持 "97"、"97 %"、"0.62"；大于 100 且不超过 255 按 0~255 折算 */
        private static int parseUtilization(String raw) {
            if (raw == null) {
                return -1;
            }
            String text = raw.trim();
            if (text.indexOf('.') >= 0) {
                String token = firstNumberToken(text);
                if (token.length() > 0) {
                    try {
                        float v = Float.parseFloat(token);
                        if (v >= 0f && v <= 1f) {
                            return (int) Math.round(v * 100f);
                        }
                        return (int) Math.round(v);
                    } catch (Throwable ignored) {
                        return -1;
                    }
                }
                return -1;
            }
            int v = firstInt(text);
            if (v < 0) {
                return -1;
            }
            if (v <= 100) {
                return v;
            }
            if (v <= 255) {
                return (int) Math.round(v * 100d / 255d);
            }
            return -1;
        }

        /** 读频率节点并拼成 " @ 800 MHz"；读不到返回空串 */
        private static String clockSuffix(String path) {
            String raw = readTextOnce(path);
            if (raw == null) {
                return "";
            }
            long v = parseLongSafe(firstNumberToken(raw));
            if (v <= 0L) {
                return "";
            }
            return " @ " + toMhz(v) + " MHz";
        }

        /** 频率节点单位不定：>=1e6 按 Hz，>=1e3 按 kHz，否则按 MHz */
        private static long toMhz(long v) {
            if (v >= 1000000L) {
                return v / 1000000L;
            }
            if (v >= 1000L) {
                return v / 1000L;
            }
            return v;
        }

        /** 兜底：利用率读不到时，至少把 GPU 频率显示出来（晶晨 kbase 的 mali_gpu_clock 同样优先） */
        private static String readGpuFreqOnly() {
            String[] clockPaths = {
                    "/sys/module/mali_kbase/parameters/mali_gpu_clock",
                    "/sys/class/misc/mali0/device/clock",
                    "/sys/devices/platform/gpusysfs/gpu_clock",
                    "/sys/class/kgsl/kgsl-3d0/gpuclk",
            };
            for (String path : clockPaths) {
                String raw = readTextOnce(path);
                if (raw == null) {
                    continue;
                }
                long v = parseLongSafe(firstNumberToken(raw));
                if (v > 0L) {
                    return "频率 @ " + toMhz(v) + " MHz（利用率不可读）";
                }
            }
            if (sMaliDirs != null) {
                for (String dir : sMaliDirs) {
                    String f = clockSuffix(dir + "/clock");
                    if (f.length() > 0) {
                        return "频率" + f + "（利用率不可读）";
                    }
                    f = clockSuffix(dir + "/cur_freq");
                    if (f.length() > 0) {
                        return "频率" + f + "（利用率不可读）";
                    }
                }
            }
            return null;
        }

        private static String[] sDevfreqNames = null;
        private static boolean sDevfreqResolved = false;

        /** /sys/class/devfreq 只列举一次并缓存：该目录在部分固件被 SELinux 禁止列举，不能每次刷新都重试 */
        private static String[] listDevfreqOnce() {
            if (!sDevfreqResolved) {
                sDevfreqResolved = true;
                try {
                    sDevfreqNames = new File("/sys/class/devfreq").list();
                } catch (Throwable t) {
                    sDevfreqNames = null;
                }
            }
            return sDevfreqNames;
        }

        /** 遍历 devfreq 找 GPU 节点，load 形如 "34@800000000"（百分比@频率Hz） */
        private static String readDevfreqGpu() {
            String[] names = listDevfreqOnce();
            if (names == null) {
                return null;
            }
            for (String name : names) {
                if (!isGpuDevfreqName(name.toLowerCase(Locale.US))) {
                    continue;
                }
                String base = "/sys/class/devfreq/" + name;
                String load = readTextOnce(base + "/load");
                if (load != null) {
                    int at = load.indexOf('@');
                    String pctPart = at >= 0 ? load.substring(0, at) : load;
                    int p = firstInt(pctPart);
                    if (p >= 0) {
                        if (at >= 0) {
                            long hz = parseLongSafe(load.substring(at + 1).trim());
                            if (hz > 0L) {
                                return clampPct(p) + "% @ " + toMhz(hz) + " MHz";
                            }
                        }
                        return clampPct(p) + "%";
                    }
                }
                int p = parseUtilization(readTextOnce(base + "/utilization"));
                if (p < 0) {
                    p = parseUtilization(readTextOnce(base + "/cur_load"));
                }
                if (p >= 0) {
                    long hz = parseLongSafe(firstNumberToken(readTextOnce(base + "/cur_freq")));
                    String suffix = hz > 0L ? (" @ " + toMhz(hz) + " MHz") : "";
                    return clampPct(p) + "%" + suffix;
                }
            }
            return null;
        }

        private static boolean isGpuDevfreqName(String lower) {
            return lower.contains("gpu") || lower.contains("mali") || lower.contains("kgsl")
                    || lower.contains("adreno") || lower.contains("v3d") || lower.contains("pvr");
        }

        private static String[] sMaliDirs = null;
        private static boolean sMaliResolved = false;

        /** 扫描 .mali / .gpu 节点目录（只扫一次并缓存），读 utilization / dvfs / clock */
        private static String readMaliDirGpu() {
            if (!sMaliResolved) {
                sMaliResolved = true;
                sMaliDirs = collectMaliDirs();
            }
            if (sMaliDirs == null || sMaliDirs.length == 0) {
                return null;
            }
            for (String dir : sMaliDirs) {
                int p = parseUtilization(readTextOnce(dir + "/utilization"));
                if (p >= 0) {
                    return clampPct(p) + "% (mali)" + clockSuffix(dir + "/clock");
                }
                // dvfs 是多行文本，利用率那一行不一定在首行，必须整文读取
                String dvfs = readAllTextOnce(dir + "/dvfs");
                if (dvfs != null) {
                    int dp = utilizationFromDvfs(dvfs);
                    if (dp >= 0) {
                        return clampPct(dp) + "% (mali dvfs)" + clockFromDvfs(dvfs);
                    }
                }
            }
            return null;
        }

        /** 汇总 Mali 可能出现的节点目录：已知固定路径 + 动态扫描 */
        private static String[] collectMaliDirs() {
            java.util.ArrayList<String> dirs = new java.util.ArrayList<>();
            addIfDir(dirs, "/sys/class/misc/mali0/device");
            addIfDir(dirs, "/sys/class/misc/mali0");
            addIfDir(dirs, "/sys/kernel/mali");

            String[] platform = new File("/sys/devices/platform").list();
            if (platform != null) {
                for (String name : platform) {
                    String lower = name.toLowerCase(Locale.US);
                    if (lower.contains("mali") || lower.contains(".gpu")) {
                        addIfDir(dirs, "/sys/devices/platform/" + name);
                    }
                }
            }
            String[] misc = new File("/sys/class/misc").list();
            if (misc != null) {
                for (String name : misc) {
                    if (name.toLowerCase(Locale.US).contains("mali")) {
                        addIfDir(dirs, "/sys/class/misc/" + name + "/device");
                    }
                }
            }
            return dirs.toArray(new String[0]);
        }

        private static void addIfDir(java.util.ArrayList<String> dirs, String path) {
            File f = new File(path);
            if (f.isDirectory() && !dirs.contains(path)) {
                dirs.add(path);
            }
        }

        /** 从 dvfs 多行文本里取利用率 */
        private static int utilizationFromDvfs(String text) {
            if (text == null) {
                return -1;
            }
            for (String line : text.split("\\r?\\n")) {
                String lower = line.toLowerCase(Locale.US);
                if (lower.contains("utilisation") || lower.contains("utilization")) {
                    int colon = line.indexOf(':');
                    int p = parseUtilization(colon >= 0 ? line.substring(colon + 1) : line);
                    if (p >= 0) {
                        return p;
                    }
                }
            }
            return -1;
        }

        /** 从 dvfs 多行文本里取当前频率，形如 "current_gpu_clk_freq : 480 MHz" */
        private static String clockFromDvfs(String text) {
            if (text == null) {
                return "";
            }
            for (String line : text.split("\\r?\\n")) {
                String lower = line.toLowerCase(Locale.US);
                if (lower.contains("clk") || lower.contains("clock")) {
                    long v = parseLongSafe(firstNumberToken(line));
                    if (v > 0L) {
                        if (lower.contains("mhz")) {
                            return " @ " + v + " MHz";
                        }
                        return " @ " + toMhz(v) + " MHz";
                    }
                }
            }
            return "";
        }

        /** 失败路径缓存：静态 sysfs 节点读失败 3 次后不再重试，避免每秒刷 SELinux 拒绝日志 */
        private static boolean isDeadPath(String path) {
            Integer fails = sPathFails.get(path);
            return fails != null && fails.intValue() >= 3;
        }

        private static void markPathFail(String path) {
            Integer fails = sPathFails.get(path);
            sPathFails.put(path, Integer.valueOf(fails == null ? 1 : fails.intValue() + 1));
        }

        private static void markPathOk(String path) {
            sPathFails.remove(path);
        }

        /** 带失败缓存的读文本（只读首行） */
        private static String readTextOnce(String path) {
            if (isDeadPath(path)) {
                return null;
            }
            String raw = readText(path);
            if (raw == null) {
                markPathFail(path);
            } else {
                markPathOk(path);
            }
            return raw;
        }

        /** 带失败缓存的整文读取（供 dvfs 这类多行节点使用） */
        private static String readAllTextOnce(String path) {
            if (isDeadPath(path)) {
                return null;
            }
            String raw = readAllText(path);
            if (raw == null) {
                markPathFail(path);
            } else {
                markPathOk(path);
            }
            return raw;
        }

        /** /proc/stat 首行 cpu 汇总：返回 {总时间, 空闲时间}，读不到返回 null */
        private static long[] readCpuStat() {
            BufferedReader reader = null;
            try {
                reader = new BufferedReader(new InputStreamReader(new FileInputStream("/proc/stat")), 256);
                String line = reader.readLine();
                if (line == null || !line.startsWith("cpu")) {
                    return null;
                }
                String[] p = line.trim().split("\\s+");
                long total = 0L;
                long idle = 0L;
                for (int i = 1; i < p.length; i++) {
                    long v = parseLongSafe(p[i]);
                    if (v < 0) {
                        continue;
                    }
                    total += v;
                    if (i == 4 || i == 5) {   // idle 与 iowait 计入空闲
                        idle += v;
                    }
                }
                return total > 0 ? new long[]{total, idle} : null;
            } catch (Throwable t) {
                return null;
            } finally {
                closeQuietly(reader);
            }
        }

        /** 读整个文本文件（供 dvfs 这类多行节点使用），最多 512 行 */
        private static String readAllText(String path) {
            BufferedReader reader = null;
            try {
                reader = new BufferedReader(new InputStreamReader(new FileInputStream(path)), 512);
                StringBuilder sb = new StringBuilder();
                String line;
                int n = 0;
                while (n < 512 && (line = reader.readLine()) != null) {
                    sb.append(line).append('\n');
                    n++;
                }
                return sb.length() == 0 ? null : sb.toString();
            } catch (Throwable t) {
                return null;
            } finally {
                closeQuietly(reader);
            }
        }

        private static String readText(String path) {
            BufferedReader reader = null;
            try {
                reader = new BufferedReader(new InputStreamReader(new FileInputStream(path)), 128);
                String line = reader.readLine();
                return line == null ? null : line.trim();
            } catch (Throwable t) {
                return null;
            } finally {
                closeQuietly(reader);
            }
        }

        /** 取字符串里第一段连续数字（含小数点），如 "0.62" -> "0.62" */
        private static String firstNumberToken(String s) {
            if (s == null) {
                return "";
            }
            StringBuilder num = new StringBuilder();
            boolean started = false;
            for (int i = 0; i < s.length(); i++) {
                char c = s.charAt(i);
                if ((c >= '0' && c <= '9') || (c == '.' && started)) {
                    num.append(c);
                    started = true;
                } else if (started) {
                    break;
                }
            }
            return num.toString();
        }

        private static long safeAppCpuMs() {
            try {
                return Process.getElapsedCpuTime();
            } catch (Throwable t) {
                return -1L;
            }
        }

        private static long parseLongSafe(String s) {
            if (s == null) {
                return -1L;
            }
            try {
                return Long.parseLong(s.trim());
            } catch (NumberFormatException e) {
                return -1L;
            }
        }

        /** 取字符串里第一段连续数字，如 "34 %" -> 34 */
        private static int firstInt(String s) {
            if (s == null) {
                return -1;
            }
            StringBuilder num = new StringBuilder();
            for (int i = 0; i < s.length(); i++) {
                char c = s.charAt(i);
                if (c >= '0' && c <= '9') {
                    num.append(c);
                } else if (num.length() > 0) {
                    break;
                }
            }
            if (num.length() == 0) {
                return -1;
            }
            try {
                return Integer.parseInt(num.toString());
            } catch (NumberFormatException e) {
                return -1;
            }
        }

        private static int clampPct(int v) {
            if (v < 0) {
                return 0;
            }
            return v > 100 ? 100 : v;
        }

        private static void closeQuietly(BufferedReader reader) {
            if (reader != null) {
                try {
                    reader.close();
                } catch (Throwable ignored) {
                }
            }
        }
    }
    // ===== xuameng 播放详情文本：VodController.java“详情显示”每秒回调一次END =====

    private boolean isM3u8ProxyUrl(String url) {
        return !TextUtils.isEmpty(m3u8ProxyUrl) && url.equals(m3u8ProxyUrl);
    }

    private void clearM3u8ProxyUrl() {
        m3u8ProxyUrl = null;
        m3u8SourceUrl = null;
    }

    //设置字幕
    void setSubtitle(String path) {
        if (path != null && path .length() > 0) {
            // 设置字幕
            mController.mSubtitleView.setVisibility(View.GONE);
            mController.mSubtitleView.setSubtitlePath(path);
            mController.mSubtitleView.setVisibility(View.VISIBLE);
        }
    }

    void selectMySubtitle() throws Exception {
        SubtitleDialog subtitleDialog = new SubtitleDialog(getActivity());
        int playerType = mVodPlayerCfg.getInt("pl");
        if (mController.mSubtitleView.hasInternal && playerType == 1 ||mController.mSubtitleView.hasInternal && playerType == 2) {
            subtitleDialog.selectInternal.setVisibility(View.VISIBLE);
        } else {
            subtitleDialog.selectInternal.setVisibility(View.GONE);
        }

        // xuameng 读取保存的字幕颜色信息
        currentSubtitleStyle = SubtitleHelper.getTextStyle();
        // xuameng初始化对话框时传递当前样式和颜色数组
        if (subtitleDialog != null) {
            subtitleDialog.updateStyleButtons(currentSubtitleStyle, subtitleColors);
        }

        subtitleDialog.setSubtitleViewListener(new SubtitleDialog.SubtitleViewListener() {
            @Override
            public void setTextSize(int size) {
                mController.mSubtitleView.setTextSize(size);
                mController.mExoSubtitleView.setFixedTextSize(TypedValue.COMPLEX_UNIT_SP, size); //xuameng EXO调整非图形字幕大小
                applyExoPgsScale(size);  // xuameng 让 EXO 的 PGS等图形字幕也能跟着字号变大小
                mController.mLrcView.setNormalTextSize(size);  //xuameng 设置LRC歌词字体大小
                mController.mLrcView.setHighlightTextSize(size);  //xuameng 设置LRC歌词字体大小
            }
            @Override
            public void setSubtitleDelay(int milliseconds) {
                mController.mSubtitleView.setSubtitleDelay(milliseconds);
            }
            @Override
            public void selectInternalSubtitle() {
                selectMyInternalSubtitle();
            }
            @Override
            public void setTextStyle(int style) {
                setSubtitleViewTextStyle(style);
                if (subtitleDialog != null) {
                    subtitleDialog.updateStyleButtons(style, subtitleColors);  // xuameng 更新字幕颜色信息
                }
            }

            @Override
            //xuameng 字幕位移
            public void setSubtitleOffset(int offset) {
                SubtitleHelper.setTextOffset(offset);
                applySubtitleOffset(offset);
            }


        });
        subtitleDialog.setSearchSubtitleListener(new SubtitleDialog.SearchSubtitleListener() {
            @Override
            public void openSearchSubtitleDialog() {
                SearchSubtitleDialog searchSubtitleDialog = new SearchSubtitleDialog(getActivity());
                searchSubtitleDialog.setSubtitleLoader(new SearchSubtitleDialog.SubtitleLoader() {
                    @Override
                    public void loadSubtitle(Subtitle subtitle) {
                        if (!isAdded()) return;
                        requireActivity().runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                String zimuUrl = subtitle.getUrl();
                                LOG.i("echo-Remote Subtitle Url: " + zimuUrl);
                                mController.mSubtitleView.destroy();
                                mController.mSubtitleView.clearSubtitleCache();
                                mController.mSubtitleView.isInternal = true;
                                setSubtitle(zimuUrl);//设置字幕
                                if (mController.mExoSubtitleView.getVisibility() == View.VISIBLE){  //xuameng 使用搜索字幕隐藏EXO PGS字幕
                                    mController.mExoSubtitleView.setVisibility(View.GONE);
                                }
                                HawkConfig.exoSubtitle = false;  //xuameng 判断当前是否播放EXO内置字幕 
                                if (searchSubtitleDialog != null) {
                                    searchSubtitleDialog.dismiss();
                                }
                            }
                        });
                    }
                });
                if(mVodInfo.playFlag.contains("Ali")||mVodInfo.playFlag.contains("parse")){
                    searchSubtitleDialog.setSearchWord(mVodInfo.playNote);
                }else {
                    searchSubtitleDialog.setSearchWord(mVodInfo.name);
                }
                searchSubtitleDialog.show();
            }
        });
        subtitleDialog.setLocalFileChooserListener(new SubtitleDialog.LocalFileChooserListener() {
            @Override
            public void openLocalFileChooserDialog() {
                new ChooserDialog(getActivity(),R.style.FileChooserXu)   //xuameng本地字幕风格
                        .withResources(R.string.title_choose_file, R.string.title_choose, R.string.dialog_cancel)  //xuameng本地字幕风格
                        .withFilter(false, false, "srt", "ass", "scc", "stl", "ttml")
                        .withStartFile("/storage/emulated/0/Download")
                        .withChosenListener(new ChooserDialog.Result() {
                            @Override
                            public void onChoosePath(String path, File pathFile) {
                                LOG.i("echo-Local Subtitle Path: " + path);
                                mController.mSubtitleView.destroy();
                                mController.mSubtitleView.clearSubtitleCache();
                                mController.mSubtitleView.isInternal = true;
                                setSubtitle(path);//设置字幕
                                if (mController.mExoSubtitleView.getVisibility() == View.VISIBLE){  //xuameng 使用搜索字幕隐藏EXO PGS字幕
                                    mController.mExoSubtitleView.setVisibility(View.GONE);
                                }
                                HawkConfig.exoSubtitle = false;  //xuameng 判断当前是否播放EXO内置字幕
                            }
                        })
                        .build()
                        .show();
            }
        });
        subtitleDialog.show();
    }

    @SuppressLint("UseCompatLoadingForColorStateLists")
    void setSubtitleViewTextStyle(int style) {   //xuameng 设置字幕颜色
        if (style >= 0 && style < subtitleColors.length) {
            // xuameng保存当前样式
            currentSubtitleStyle = style;
            SubtitleHelper.setTextStyle(style); // xuameng持久化存储
            // xuameng设置字幕颜色
            mController.mSubtitleView.setTextColor(subtitleColors[style]);
            mController.mLrcView.setHighlightColor(subtitleColors[style]);  //xuameng LRC歌词字幕 高亮颜色
            // xuameng更新按钮颜色        
        }
    }


    void selectMyAudioTrack() {
        if (mVideoView == null) return;
        AbstractPlayer mediaPlayer = mVideoView.getMediaPlayer();

        TrackInfo trackInfo = null;
        if (mediaPlayer instanceof IjkMediaPlayer) {
            trackInfo = ((IjkMediaPlayer) mediaPlayer).getTrackInfo();
        }
        if (mediaPlayer instanceof EXOmPlayer) {
            trackInfo = ((EXOmPlayer) mediaPlayer).getTrackInfo();
        }
        if (trackInfo == null) {
            App.showToastShort(mContext, "没有音轨！");
            return;
        }
        List<TrackInfoBean> bean = trackInfo.getAudio();
        if (bean.size() < 1){
            App.showToastShort(mContext, "没有内置音轨！");
            return;
        }

        final int selectedId = trackInfo.getAudioSelected(false);   //xuameng判断音轨选择
        SelectDialog<TrackInfoBean> dialog = new SelectDialog<>(getActivity());
        dialog.setTip("切换音轨");
        dialog.setAdapter(new SelectDialogAdapter.SelectDialogInterface<TrackInfoBean>() {
            @Override
            public void click(TrackInfoBean value, int pos) {
                try {
                    for (TrackInfoBean audio : bean) {
                        audio.selected = isSameTrack(audio, value);
                    }
                    long progress = mediaPlayer.getCurrentPosition() - 3000L;//XUAMENG保存当前进度，//XUAMENG保存当前进度，回退3秒
                    if (mediaPlayer instanceof IjkMediaPlayer) {
                        ((IjkMediaPlayer)mediaPlayer).setTrack(value.trackId,progressKey);
                    }
                    if (mediaPlayer instanceof EXOmPlayer) {
                        ((EXOmPlayer) mediaPlayer).selectExoTrackAudio(value,progressKey);
                        selectExoTrack = true;  //xuameng 选择音轨
                    }
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            mediaPlayer.seekTo(progress);
                            mController.initialVisualizer();  //xuameng切换音轨必须重载音柱，因为AudioSessionId会变
                        }
                    }, 200);
                    dialog.dismiss();
                } catch (Exception e) {
                    LOG.e("切换音轨出错");
                }
            }

            @Override
            public String getDisplay(TrackInfoBean val) {
                String name = val.name.replace("AUDIO,", "");
                name = name.replace("N/A,", "");
                name = name.replace(" ", "");
                return name;
            }
        }, new DiffUtil.ItemCallback<TrackInfoBean>() {
            @Override
            public boolean areItemsTheSame(@NonNull @NotNull TrackInfoBean oldItem, @NonNull @NotNull TrackInfoBean newItem) {
                return isSameTrack(oldItem, newItem);
            }

            @Override
            public boolean areContentsTheSame(@NonNull @NotNull TrackInfoBean oldItem, @NonNull @NotNull TrackInfoBean newItem) {
                return isSameTrack(oldItem, newItem);
            }
        }, bean, trackInfo.getAudioSelected(false));
        dialog.show();
    }

    private boolean isSameTrack(TrackInfoBean left, TrackInfoBean right) {
        return left.renderId == right.renderId
                && left.trackGroupId == right.trackGroupId
                && left.trackId == right.trackId;
    }

    void selectMyVideoTrack() {    //xuameng切换视轨
        if (mVideoView == null) return;
        AbstractPlayer mediaPlayer = mVideoView.getMediaPlayer();
        TrackInfo trackInfo = null;
        if (mediaPlayer instanceof IjkMediaPlayer) {
            trackInfo = ((IjkMediaPlayer) mediaPlayer).getTrackInfo();
        } else if (mediaPlayer instanceof EXOmPlayer) {
            trackInfo = ((EXOmPlayer) mediaPlayer).getTrackInfo();
        }
        if (trackInfo == null || trackInfo.getVideo().isEmpty()) {
            App.showToastShort(mContext, "没有视轨");
            return;
        }
        List<TrackInfoBean> tracks = trackInfo.getVideo();
        SelectDialog<TrackInfoBean> dialog = new SelectDialog<>(getActivity());
        dialog.setTip("切换视轨");
        dialog.setAdapter(new SelectDialogAdapter.SelectDialogInterface<TrackInfoBean>() {
            @Override
            public void click(TrackInfoBean value, int pos) {
                try {
                    for (TrackInfoBean track : tracks) {
                        track.selected = isSameTrack(track, value);
                    }
                    long progress = mediaPlayer.getCurrentPosition() - 3000L;//XUAMENG保存当前进度，//XUAMENG保存当前进度，回退3秒
                    if (mediaPlayer instanceof IjkMediaPlayer) {
                        ((IjkMediaPlayer) mediaPlayer).setTrack(value.trackId);
                    } else if (mediaPlayer instanceof EXOmPlayer) {
                        ((EXOmPlayer) mediaPlayer).selectExoTrackVideo(value);
                    }
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            mediaPlayer.seekTo(progress);
                        }
                    }, 200);
                    dialog.dismiss();
                } catch (Exception e) {
                    LOG.e("echo-switch-video-track-error:" + e.getMessage());
                }
            }

            @Override
            public String getDisplay(TrackInfoBean val) {
                String name = val.name.replace("VIDEO,", "");
                name = name.replace("N/A,", "");
                name = name.replace(" ", "");
                return name;
            }
        }, new DiffUtil.ItemCallback<TrackInfoBean>() {
            @Override
            public boolean areItemsTheSame(@NonNull @NotNull TrackInfoBean oldItem, @NonNull @NotNull TrackInfoBean newItem) {
                return isSameTrack(oldItem, newItem);
            }

            @Override
            public boolean areContentsTheSame(@NonNull @NotNull TrackInfoBean oldItem, @NonNull @NotNull TrackInfoBean newItem) {
                return isSameTrack(oldItem, newItem);
            }
        }, tracks, trackInfo.getVideoSelected(false));
        dialog.show();
    }

    void selectMyInternalSubtitle() {
        if (mVideoView == null) return;
        AbstractPlayer mediaPlayer = mVideoView.getMediaPlayer();

        TrackInfo trackInfo = null;
        if (mediaPlayer instanceof EXOmPlayer) {
            trackInfo = ((EXOmPlayer)mediaPlayer).getTrackInfo();
        }
        if (mediaPlayer instanceof IjkMediaPlayer) {
            trackInfo = ((IjkMediaPlayer)mediaPlayer).getTrackInfo();
        }
        if (trackInfo == null) {
            App.showToastShort(mContext, "没有内置字幕！");
            return;
        }
        List<TrackInfoBean> bean = trackInfo.getSubtitle();
        if (bean.size() < 1) {
            App.showToastShort(mContext, "没有内置字幕！");
            return;
        }
        SelectDialog<TrackInfoBean> dialog = new SelectDialog<>(mActivity);
        dialog.setTip("切换内置字幕");
        dialog.setAdapter(new SelectDialogAdapter.SelectDialogInterface<TrackInfoBean>() {
            @Override
            public void click(TrackInfoBean value, int pos) {
                mController.mSubtitleView.setVisibility(View.VISIBLE);
                try {
                    for (TrackInfoBean subtitle : bean) {
                        subtitle.selected = isSameTrack(subtitle, value);
                    }
                    long progress = mediaPlayer.getCurrentPosition() - 3000L;//XUAMENG保存当前进度，回退3秒
                    if (mediaPlayer instanceof IjkMediaPlayer) {
                        mController.mSubtitleView.destroy();
                        mController.mSubtitleView.clearSubtitleCache();
                        mController.mSubtitleView.isInternal = true;
                        ((IjkMediaPlayer)mediaPlayer).setTrack(value.trackId);
                        new Handler().postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                mediaPlayer.seekTo(progress);
                            }
                        }, 200);
                    }

                    // xuameng判断选中的字幕是否为 PGS 格式 或图形字幕
                    boolean isPgsSubtitle = value.name != null 
                        && (value.name.toLowerCase().contains("pgs")
                        || value.name.toLowerCase().contains("vobsub")
                        || value.name.toLowerCase().contains("ass")
                        || value.name.toLowerCase().contains("ssa")
                        || value.name.toLowerCase().contains("dvb"));
                    if (mediaPlayer instanceof EXOmPlayer) {
                        // xuameng先注册mExoSubtitleView，再切可见性
                        ((EXOmPlayer) mediaPlayer).setSubtitleView(mController.mExoSubtitleView);
                        if (isPgsSubtitle) {
                            // xuameng选中的是 PGS 字幕：使用 ExoPlayer 内置视图
                            mController.mExoSubtitleView.setVisibility(View.VISIBLE);
                            mController.mSubtitleView.setVisibility(View.GONE);
                            mController.mSubtitleView.destroy();
                            mController.mSubtitleView.clearSubtitleCache();
                            mController.mSubtitleView.onSubtitleChanged(null);
                            mController.mSubtitleView.isInternal = true; // 外部视图处理
                            HawkConfig.exoSubtitle = true;  //xuameng 判断当前是否播放EXO内置字幕
                        } else {
                            // xuameng选中的是其他字幕：使用外部视图
                            mController.mExoSubtitleView.setVisibility(View.GONE);
                            mController.mSubtitleView.setVisibility(View.VISIBLE);
                            mController.mSubtitleView.destroy();
                            mController.mSubtitleView.clearSubtitleCache();
                            mController.mSubtitleView.isInternal = true; // 外部视图处理
                            HawkConfig.exoSubtitle = false;  //xuameng 判断当前是否播放EXO内置字幕
                        }

                        ((EXOmPlayer)mediaPlayer).selectExoTrack(value);
                        new Handler().postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                mediaPlayer.seekTo(progress);
                            }
                        }, 200);
                    }
                    dialog.dismiss();
                } catch (Exception e) {
                    LOG.e("切换内置字幕出错");
                }
            }

            @Override
            public String getDisplay(TrackInfoBean val) {
                String name = val.name;
                name = name.replace("N/A,", "");
                name = name.replace(" ", "");
                return name;
            }
        }, new DiffUtil.ItemCallback<TrackInfoBean>() {
            @Override
            public boolean areItemsTheSame(@NonNull @NotNull TrackInfoBean oldItem, @NonNull @NotNull TrackInfoBean newItem) {
                return isSameTrack(oldItem, newItem);
            }

            @Override
            public boolean areContentsTheSame(@NonNull @NotNull TrackInfoBean oldItem, @NonNull @NotNull TrackInfoBean newItem) {
                return isSameTrack(oldItem, newItem);
            }
        }, bean, trackInfo.getSubtitleSelected(false));
        dialog.show();
    }

    void setTip(String msg, boolean loading, boolean err) {
        if (!isAdded()) return;
        requireActivity().runOnUiThread(new Runnable() { //影魔
            @Override
            public void run() {
                mPlayLoadTip.setText(msg);
                mPlayLoadTip.setVisibility(View.VISIBLE);
                mPlayLoading.setVisibility(loading ? View.VISIBLE : View.GONE);
                mPlayLoadErr.setVisibility(err ? View.VISIBLE : View.GONE);
            }
        });
    }

    void hideTip() {
        mPlayLoadTip.setVisibility(View.GONE);
        mPlayLoading.setVisibility(View.GONE);
        mPlayLoadErr.setVisibility(View.GONE);
    }

    void errorWithRetry(String err, boolean finish) {
        if (mVodPlayerCfg == null || mVodInfo == null) {
            LOG.i("errorWithRetry skipped: not initialized");
            return;
        }
        if (!autoRetry()) {
            stopMusicSessionForFailedPlayback();
            if (!isAdded()) return;
            requireActivity().runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    if (finish) {
                        setTip(err, false, true);
                        App.showToastShort(mContext, err);
                    } else {
                        setTip(err, false, true);
                    }
                }
            });
        }
    }

    private void stopMusicSessionForFailedPlayback() {
        switchingPlayback = false;
        audioPlayback = false;
        MusicPlaybackService.stop(getContext(), this);
    }

    void playUrl(String url, HashMap<String, String> headers) {
        url = attachProxySiteKey(url);
        if(!url.startsWith("data:application"))EventBus.getDefault().post(new RefreshEvent(RefreshEvent.TYPE_REFRESH, url));//更新播放地址
        if (!Hawk.get(HawkConfig.M3U8_PURIFY, false)) {       //xuameng广告过滤
            goPlayUrl(url,headers);
            return;
        }
        if (url.startsWith("http://127.0.0.1") || !url.contains(".m3u8")) {
            goPlayUrl(url,headers);
            return;
        }
        if(DefaultConfig.noAd(mVodInfo.playFlag)){
            goPlayUrl(url,headers);
            return;
        }
        LOG.i("echo-playM3u8:" + url);
        mController.playM3u8(url,headers);
    }

    public void goPlayUrl(String url, HashMap<String, String> headers) {
        LOG.i("echo-goPlayUrl:" + url);
        if (mActivity == null) return;
        if (!isAdded()) return;
        if (TextUtils.isEmpty(url)) {   //xuameng 地址为空
            pauseForHidden();
            mController.imageHide();  //xuameng隐藏图片
            handleResolvePlayUrlFailed("获取播放地址为空");
            return;
        }
        webPlayUrl=url;
        LOG.i("playUrl:" + url);
        final String finalUrl = url;
        requireActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                stopParse();
                if (mVideoView != null) {
                    mVideoView.release();
                    if (finalUrl != null) {
                        String url = finalUrl;
                        if (url.startsWith("push://") && ApiConfig.get().getSource("push_agent") != null) {  //xuameng 如是推送链接直接返回由detailactivity重新解析
                            return;
                        }
                        try {
                            int playerType = mVodPlayerCfg.getInt("pl");
                            if (playerType >= 10) {
                                VodInfo.VodSeries vs = mVodInfo.seriesMap.get(mVodInfo.playFlag).get(mVodInfo.playIndex);
                                String playTitle = mVodInfo.name + " " + vs.name;
                                setTip("调用外部播放器" + PlayerHelper.getPlayerName(playerType) + "进行播放", true, false);
                                boolean callResult = false;
                                long progress = getSavedProgress(progressKey);
                                callResult = PlayerHelper.runExternalPlayer(playerType, requireActivity(), url, playTitle, playSubtitle, headers, progress);
                                setTip("调用外部播放器" + PlayerHelper.getPlayerName(playerType) + (callResult ? "成功" : "失败"), callResult, !callResult);
                                return;
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                        hideTip();
                        //xuameng 修复B站base64视频解析URL为 JSON的情况
                        if (url.startsWith("[")){
                            try {
                                JSONArray array = new JSONArray(url);
                                for (int i = 0; i < array.length(); i++) {
                                    String s = array.optString(i);
                                    if (s.contains("application/dash+xml;base64,")) {     //xuameng 一种写法
                                        String base64 = s.substring(s.indexOf("base64,") + 7)
                                                .replaceAll("\\s+", "");
                                        App.getInstance().setDashData(base64);
                                        url = ControlManager.get().getAddress(true) + "dash/proxy.mpd";
                                        break;
                                    } else if (s.startsWith("proxy://")) {   //xuameng 另一种写法
                                        String base = ControlManager.get().getAddress(true);
                                        url = base + "proxy?" + s.substring("proxy://".length());
                                        break;
                                    }
                                }
                            } catch (Exception ignored) {}
                        }

                        //xuameng 修复B站base64视频解析URL为 JSON的情况完
                        if (url.startsWith("data:application/dash+xml;base64,")) {
                            PlayerHelper.updateCfg(mVideoView, mVodPlayerCfg, 2);
                            App.getInstance().setDashData(url.split("base64,")[1]);
                            url = ControlManager.get().getAddress(true) + "dash/proxy.mpd";
                        } else if (url.contains(".mpd") || url.contains("type=mpd")) {
                            PlayerHelper.updateCfg(mVideoView, mVodPlayerCfg, 2);
                        } else {
                            PlayerHelper.updateCfg(mVideoView, mVodPlayerCfg);
                        }
                        mVideoView.setProgressKey(progressKey);
                        if (headers != null) {
                            mVideoView.setUrl(url, headers);
                        } else {
                            mVideoView.setUrl(url);
                        }
                        if (!fullPreview && !showPreview){
                            return;  //xuameng 非小窗口模式返回后播放BUG
                        }
                        mVideoView.start();
                        mController.resetSpeed();
                    }
                }
            }
        });
    }

    private String attachProxySiteKey(String url) {
        if (TextUtils.isEmpty(url) || TextUtils.isEmpty(sourceKey)) return url;
        if (!url.startsWith(ControlManager.get().getAddress(true) + "proxy?")) return url;
        if (url.contains("siteKey=")) return url;
        try {
            return url + (url.contains("?") ? "&" : "?") + "siteKey=" + URLEncoder.encode(sourceKey, "UTF-8");
        } catch (Throwable th) {
            return url + (url.contains("?") ? "&" : "?") + "siteKey=" + sourceKey;
        }
    }

    private void initAudioView() {    //xuameng默认音轨
        if (mVideoView == null) return;
        AbstractPlayer mediaPlayer = mVideoView.getMediaPlayer();

        TrackInfo trackInfo = null;
        if (mediaPlayer instanceof IjkMediaPlayer) {
            trackInfo = ((IjkMediaPlayer) mediaPlayer).getTrackInfo();
        }
        if (mediaPlayer instanceof EXOmPlayer) {
            trackInfo = ((EXOmPlayer) mediaPlayer).getTrackInfo();
        }
        if (trackInfo == null) {
            return;
        }
        List<TrackInfoBean> bean = trackInfo.getAudio();
        if (bean.size() < 1){
            return;
        }

        if (mediaPlayer instanceof IjkMediaPlayer) {
            //xuameng 选择默认音轨、选中上次记忆音轨
            final int selectedIdIjk = trackInfo.getAudioSelected(false);  //xuameng判断选中的音轨
            Hawk.put(HawkConfig.IJK_PROGRESS_KEY, progressKey);  //xuameng存储进程KEY
            if (selectedIdIjk != 99999) { // xuameng99999表示未选中
               ((IjkMediaPlayer)mediaPlayer).loadDefaultTrack(trackInfo,progressKey);      //xuameng记忆选择音轨  如果未选中音轨就不选择记忆音轨
            }
        }

        if (mediaPlayer instanceof EXOmPlayer) {
            //xuameng 选中默认音轨、上次记忆音轨
            final int selectedIdExo = trackInfo.getAudioSelected(false);  //xuameng判断选中的音轨
            Hawk.put(HawkConfig.EXO_PROGRESS_KEY, progressKey);  //xuameng存储进程KEY
            if (selectedIdExo != 99999) { // xuameng99999表示未选中
               ((EXOmPlayer)mediaPlayer).loadDefaultTrack(progressKey);      //xuameng记忆选择音轨  如果未选中音轨就不选择记忆音轨
            }
        }
    }

    private void initSubtitleView() {  //xuameng默认字幕
        if (mVideoView == null) return;
        TrackInfo trackInfo = null;

        // xuameng应用保存的字幕颜色
        int savedStyle = SubtitleHelper.getTextStyle();
        if (savedStyle >= 0 && savedStyle < subtitleColors.length) {
            mController.mSubtitleView.setTextColor(subtitleColors[savedStyle]);
            mController.mLrcView.setHighlightColor(subtitleColors[savedStyle]);
            currentSubtitleStyle = savedStyle;
        }

        if (mVideoView.getMediaPlayer() instanceof IjkMediaPlayer) {
            trackInfo = ((IjkMediaPlayer)(mVideoView.getMediaPlayer())).getTrackInfo();
            if (trackInfo != null && trackInfo.getSubtitle().size() > 0) {
                mController.mSubtitleView.hasInternal = true;
            }else{
                mController.mSubtitleView.hasInternal = false;   //xuameng修复切换播放器内置字幕不刷新
            }

            //xuameng 显示字幕
            ((IjkMediaPlayer)(mVideoView.getMediaPlayer())).setOnTimedTextListener(new IMediaPlayer.OnTimedTextListener() {
                @Override
                public void onTimedText(IMediaPlayer mp, IjkTimedText text) {
                    if(text==null)return;   //xuameng
                    if (mController.mSubtitleView.isInternal) {
                        com.github.tvbox.osc.subtitle.model.Subtitle subtitle = new com.github.tvbox.osc.subtitle.model.Subtitle();
                        subtitle.content = text.getText();
                        mController.mSubtitleView.onSubtitleChanged(subtitle);
                    }
                }
            });
        }

        if (mVideoView.getMediaPlayer() instanceof EXOmPlayer) {
            // xuameng先注册mExoSubtitleView，再切可见性
            ((EXOmPlayer) mVideoView.getMediaPlayer()).setSubtitleView(mController.mExoSubtitleView);

            // xuameng PGS 第一个 cue 到达、hasBitmapCues 由 false 变 true 时，立刻按正确基准重算字幕位移
            ((EXOmPlayer) mVideoView.getMediaPlayer()).setOnBitmapCueStateChangedListener(new Runnable() {
                @Override
                public void run() {
                    applySubtitleOffset(SubtitleHelper.getTextOffset());
                }
            });

            trackInfo = ((EXOmPlayer) (mVideoView.getMediaPlayer())).getTrackInfo();

            //xuameng 选择字幕
            if (trackInfo != null && trackInfo.getSubtitle().size() > 0) {
                mController.mSubtitleView.hasInternal = true;

                // 获取当前选中的字幕轨道
                TrackInfoBean selectedSubtitleTrack = null;
                for (TrackInfoBean subtitleTrack : trackInfo.getSubtitle()) {
                    if (subtitleTrack.selected) {
                        selectedSubtitleTrack = subtitleTrack;
                        break;
                    }
                }

                // 判断当前选中的字幕是否为 PGS或图形字幕
                boolean isPgsSelected = false;
                if (selectedSubtitleTrack != null && selectedSubtitleTrack.name != null) {
                    try {
                        String name = selectedSubtitleTrack.name.toLowerCase();
                        isPgsSelected = name.contains("pgs") || name.contains("vobsub") || name.contains("dvb") || name.contains("ass") || name.contains("ssa");
                    } catch (Exception e) {
                    // 处理可能的异常情况
                        isPgsSelected = false;
                    }
                }

                if (isPgsSelected) {
                    // 当前选中的是 PGS 字幕，使用 ExoPlayer 内置视图
                    ((EXOmPlayer) mVideoView.getMediaPlayer()).setSubtitleView(mController.mExoSubtitleView);   //xuameng绑定Exo字幕视图
                    applyExoPgsSubtitleSize(); // xuameng 让 EXO 的 PGS等图形字幕在全屏与小窗口时正确显示大小
                    mController.mExoSubtitleView.setVisibility(View.VISIBLE);
                    mController.mSubtitleView.setVisibility(View.GONE);
                    HawkConfig.exoSubtitle = true;  //xuameng 判断当前是否播放EXO内置字幕
                } else {
                    // 当前选中的是其他格式字幕，使用外部视图
                    mController.mExoSubtitleView.setVisibility(View.GONE);
                    mController.mSubtitleView.setVisibility(View.VISIBLE);
                    HawkConfig.exoSubtitle = false;  //xuameng 判断当前是否播放EXO内置字幕
                }
            } else {
                mController.mSubtitleView.hasInternal = false;
            }

            ((EXOmPlayer) (mVideoView.getMediaPlayer())).setOnTimedTextListener(new Player.Listener() {
                @Override
                public void onCues(@NonNull List<Cue> cues) {
                    if (cues.size() > 0) {
                        CharSequence ss = cues.get(0).text;
                        if (ss != null && mController.mSubtitleView.isInternal) {
                            com.github.tvbox.osc.subtitle.model.Subtitle subtitle = new com.github.tvbox.osc.subtitle.model.Subtitle();
                            subtitle.content = ss.toString();
                            mController.mSubtitleView.onSubtitleChanged(subtitle);
                        }
                    }else{
                        com.github.tvbox.osc.subtitle.model.Subtitle subtitle = new com.github.tvbox.osc.subtitle.model.Subtitle();
                        subtitle.content = "";
                        mController.mSubtitleView.onSubtitleChanged(subtitle);
                    }
                }
            });
        }

        mController.mSubtitleView.bindToMediaPlayer(mVideoView.getMediaPlayer());
        mController.mSubtitleView.setPlaySubtitleCacheKey(subtitleCacheKey);
        String subtitlePathCache = (String)CacheManager.getCache(MD5.string2MD5(subtitleCacheKey));
        if (subtitlePathCache != null && !subtitlePathCache.isEmpty()) {
            mController.mSubtitleView.setSubtitlePath(subtitlePathCache);
        } else {
            if (playSubtitle != null && playSubtitle.length() > 0) {
                mController.mSubtitleView.setSubtitlePath(playSubtitle);
            } else {
                if (mController.mSubtitleView.hasInternal) {//有则使用内置字幕
                    mController.mSubtitleView.isInternal = true;
                    if (trackInfo != null && !trackInfo.getSubtitle().isEmpty()) {
                        List<TrackInfoBean> subtitleTrackList = trackInfo.getSubtitle();
                        int selectedIndex = trackInfo.getSubtitleSelected(true);
                        boolean hasCh =false;
                        for(TrackInfoBean subtitleTrackInfoBean : subtitleTrackList) {
                            if (isChineseSubtitle(subtitleTrackInfoBean)){    //xuameng修复EXO播放器也可以默认选择中文字幕
                                hasCh=true;                               
                                if (mVideoView.getMediaPlayer() instanceof IjkMediaPlayer){
                                    if (selectedIndex != subtitleTrackInfoBean.trackId) {
                                        ((IjkMediaPlayer)(mVideoView.getMediaPlayer())).setTrack(subtitleTrackInfoBean.trackId);
                                    }
                                }else if (mVideoView.getMediaPlayer() instanceof EXOmPlayer){
                                    if (selectedIndex != subtitleTrackInfoBean.trackId) {
                                        ((EXOmPlayer)(mVideoView.getMediaPlayer())).selectExoTrack(subtitleTrackInfoBean);
                                        // xuameng 补充：自动选中时同步处理EXO字幕视图切换
                                        boolean isPgsSelected = subtitleTrackInfoBean.name != null 
                                                && (subtitleTrackInfoBean.name.toLowerCase().contains("pgs")
                                                || subtitleTrackInfoBean.name.toLowerCase().contains("vobsub")
                                                || subtitleTrackInfoBean.name.toLowerCase().contains("ass")
                                                || subtitleTrackInfoBean.name.toLowerCase().contains("ssa")
                                                || subtitleTrackInfoBean.name.toLowerCase().contains("dvb"));
                                        if (isPgsSelected) {
                                            // 当前选中的是 PGS 字幕，使用 ExoPlayer 内置视图
                                            ((EXOmPlayer) mVideoView.getMediaPlayer()).setSubtitleView(mController.mExoSubtitleView);   //xuameng绑定Exo字幕视图
                                            applyExoPgsSubtitleSize();  // xuameng 让 EXO 的 PGS等图形字幕在全屏与小窗口时正确显示大小
                                            mController.mExoSubtitleView.setVisibility(View.VISIBLE);
                                            mController.mSubtitleView.setVisibility(View.GONE);
                                            HawkConfig.exoSubtitle = true;  //xuameng 判断当前是否播放EXO内置字幕
                                        } else {
                                           // 当前选中的是其他格式字幕，使用外部视图
                                            mController.mExoSubtitleView.setVisibility(View.GONE);
                                            mController.mSubtitleView.setVisibility(View.VISIBLE);
                                            HawkConfig.exoSubtitle = false;  //xuameng 判断当前是否播放EXO内置字幕
                                        }
                                    }
                                }
                                break;
                            }
                        }
                        if(!hasCh){
                            if (mVideoView.getMediaPlayer() instanceof IjkMediaPlayer){
                                if (selectedIndex != subtitleTrackList.get(0).trackId) {
                                    ((IjkMediaPlayer)(mVideoView.getMediaPlayer())).setTrack(subtitleTrackList.get(0).trackId);
                                }
                            }else if (mVideoView.getMediaPlayer() instanceof EXOmPlayer){
                                if (selectedIndex != subtitleTrackList.get(0).trackId) {
                                    ((EXOmPlayer)(mVideoView.getMediaPlayer())).selectExoTrack(subtitleTrackList.get(0));
                                    // xuameng 补充：自动选中时同步处理EXO字幕视图切换
                                    boolean isPgsSelected = subtitleTrackList.get(0) != null 
                                            && (subtitleTrackList.get(0).name.toLowerCase().contains("pgs")
                                            || subtitleTrackList.get(0).name.toLowerCase().contains("vobsub")
                                            || subtitleTrackList.get(0).name.toLowerCase().contains("ass")
                                            || subtitleTrackList.get(0).name.toLowerCase().contains("ssa")
                                            || subtitleTrackList.get(0).name.toLowerCase().contains("dvb"));
                                    if (isPgsSelected) {
                                        // 当前选中的是 PGS 字幕，使用 ExoPlayer 内置视图
                                        ((EXOmPlayer) mVideoView.getMediaPlayer()).setSubtitleView(mController.mExoSubtitleView);   //xuameng绑定Exo字幕视图
                                        applyExoPgsSubtitleSize();  // xuameng 让 EXO 的 PGS等图形字幕在全屏与小窗口时正确显示大小
                                        mController.mExoSubtitleView.setVisibility(View.VISIBLE);
                                        mController.mSubtitleView.setVisibility(View.GONE);
                                        HawkConfig.exoSubtitle = true;  //xuameng 判断当前是否播放EXO内置字幕
                                    } else {
                                        // 当前选中的是其他格式字幕，使用外部视图
                                        mController.mExoSubtitleView.setVisibility(View.GONE);
                                        mController.mSubtitleView.setVisibility(View.VISIBLE);
                                        HawkConfig.exoSubtitle = false;  //xuameng 判断当前是否播放EXO内置字幕
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        //xuameng 获取字幕位移的当前位置
        applySubtitleOffset(SubtitleHelper.getTextOffset());
        //xuameng 全屏/小窗切换导致播放区高度变化时，重算字幕位移，保证视觉位移一致（只绑一次）
        if (!subtitleOffsetLayoutBound && mController != null && mController.mSubtitleView != null
                && mController.mSubtitleView.getParent() instanceof View) {
            subtitleOffsetLayoutBound = true;
            final View subParent = (View) mController.mSubtitleView.getParent();
            subParent.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                @Override
                public void onLayoutChange(View v, int left, int top, int right, int bottom,
                                           int oldLeft, int oldTop, int oldRight, int oldBottom) {
                    if ((bottom - top) != (oldBottom - oldTop)) {
                        applySubtitleOffset(SubtitleHelper.getTextOffset());
                    }
                }
            });
        }
    }

    public boolean isChineseSubtitle(TrackInfoBean subtitleTrackInfoBean) {   //xuameng判断中文字幕
       if (subtitleTrackInfoBean == null || subtitleTrackInfoBean.name == null) {
            return false;
        }
    
        String lowerLang = subtitleTrackInfoBean.name.toLowerCase();
    
        // 检测顺序很重要，先检测更具体的标识
        if (lowerLang.contains("中英")) {
            return true;
        }
    
        // 其他中文标识检测
        if (lowerLang.contains("简体") || lowerLang.contains("中文") || 
            lowerLang.contains("国语") || lowerLang.contains("国配") ||
            lowerLang.contains("普通") || lowerLang.contains("粤语") || 
            lowerLang.contains("双语") || lowerLang.contains("繁体") ||
            lowerLang.contains("zh") || lowerLang.contains("ch")) {
            return true;
        }
    
        return false;
    }

    // xuameng 让 EXO 的 PGS等图形字幕也能跟着字号变大小
    private static final float EXO_PGS_BASE_SIZE  = 28f;    //28号字号为图形字幕的默认大小

    private void applyExoPgsScale(int textSize) {
        if (mVideoView == null) return;
        AbstractPlayer mp = mVideoView.getMediaPlayer();
        if (!(mp instanceof EXOmPlayer)) return;

        float scale = textSize / EXO_PGS_BASE_SIZE;
        if (scale < 0.3f) scale = 0.3f;
        if (scale > 3.0f) scale = 3.0f;

        ((EXOmPlayer) mp).setBitmapSubtitleScale(scale);
    }


    // xuameng 让 EXO 的 PGS等图形字幕在全屏与小窗口时正确显示大小
    private void applyExoPgsSubtitleSize() {
        if (mActivity != null){
            // xuameng 获取当前设置的字号大小
            int subtitleTextSize = SubtitleHelper.getTextSize(mActivity);
            if (fullPreview){
                applyExoPgsScale(subtitleTextSize);   
            }else{
                //xuameng小窗口时字号最大50
                if (subtitleTextSize >= 50) subtitleTextSize = 50;
                applyExoPgsScale(subtitleTextSize); 
            } 
        }
    }

    // xuameng 字幕位移 每档位移 = 播放区高度 × 比例；正=上移 负=下移
    private static final float SUBTITLE_OFFSET_STEP_RATIO = 0.02f;

    private void applySubtitleOffset(int offset) {
        if (mController == null) return;
        float dy = -offset * getSubtitleBaseHeight() * SUBTITLE_OFFSET_STEP_RATIO;
        if (mController.mSubtitleView != null)    mController.mSubtitleView.setTranslationY(dy);
        if (mController.mExoSubtitleView != null) mController.mExoSubtitleView.setTranslationY(dy);
    }

    // xuameng 字幕位移 取当前播放区高度作为位移基准，保证全屏/小窗每档位移的比例一致
    private int getSubtitleBaseHeight() {
        if (mController != null && mController.mSubtitleView != null) {
            View parent = (View) mController.mSubtitleView.getParent();
            if (parent != null && parent.getHeight() > 0) return parent.getHeight();
        }
        if (mVideoView != null && mVideoView.getHeight() > 0) return mVideoView.getHeight();
        return getResources().getDisplayMetrics().heightPixels;
    }

    private void initViewModel() {
        sourceViewModel = new ViewModelProvider(this).get(SourceViewModel.class);
        playResultObserver = new Observer<JSONObject>() {
            @Override
            public void onChanged(JSONObject info) {
                if (info != null) {
                    try {
                        if (isStalePlayResult(info)) {
                            LOG.i("echo-ignore stale play result");
                            return;
                        }
                        webPlayUrl = null;
                        progressKey = info.optString("proKey", null);
                        boolean parse = info.optString("parse", "1").equals("1");
                        boolean jx = info.optString("jx", "0").equals("1");

                        // xuameng优先检查 lrc 字段（歌词字符串）
                        if (info.has("lrc")) {
                            String lrcContent = info.optString("lrc", "");
                            if (!TextUtils.isEmpty(lrcContent) && lrcContent.length() > 10) {
                                // 新增：判断 lrcContent 是否为 URL
                                if (lrcContent.startsWith("http://") || lrcContent.startsWith("https://")) {
                                    // 异步加载网络歌词
                                    loadLrcFromUrl(lrcContent);
                                } else {
                                    // 直接使用歌词文本
                                    mController.setLrcContent(lrcContent);
                                    mController.mLrcView.setVisibility(View.VISIBLE);
                                }
                                playSubtitle = "";
                            } else {
                                playSubtitle = info.optString("subt", "");
                                mController.mLrcView.setVisibility(View.GONE);
                            }
                        } else {
                            playSubtitle = info.optString("subt", "");
                            mController.mLrcView.setVisibility(View.GONE);
                        }
                        // 如果 playSubtitle 仍为空，且存在 subs 字段，则按原有逻辑处理字幕数组
                        if(playSubtitle.isEmpty() && info.has("subs")) {
                            try {
                                JSONObject obj = info.getJSONArray("subs").optJSONObject(0);
                                String url = obj.optString("url", "");
                                if (url.contains("base64,")) {
                                    url = resolveDataUriSubtitle(url);  //xuameng base64字幕转换并缓存
                                    playSubtitle = url;
                                }
                                if (!TextUtils.isEmpty(url) && !FileUtils.hasExtension(url)) {
                                    String format = obj.optString("format", "");
                                    String name = obj.optString("name", "字幕");
                                    String ext = ".srt";
                                    switch (format) {
                                        case "text/x-ssa":
                                            ext = ".ass";
                                            break;
                                        case "text/vtt":
                                            ext = ".vtt";
                                            break;
                                        case "application/x-subrip":
                                            ext = ".srt";
                                            break;
                                        case "text/lrc":
                                            ext = ".lrc";
                                            break;
                                    }
                                    String filename = name + (name.toLowerCase().endsWith(ext) ? "" : ext);
                                    url += "#" + mController.encodeUrl(filename);
                                }
                                 playSubtitle = url;
                             } catch (Throwable th) {
                                 // 异常处理
                             }
                        }
                        subtitleCacheKey = info.optString("subtKey", null);
                        String playUrl = info.optString("playUrl", "");
                        String msg = info.optString("msg", "");
                        if(!msg.isEmpty()){
                            App.showToastShort(mContext, msg);
                        }
                        String flag = info.optString("flag");
                        String url = info.getString("url");
                        String danmaku = info.optString("danmaku", "").trim();  //xuameng弹幕
                        final String danmuProgressKey = progressKey;
                        if(url.startsWith("[")){
                            url=mController.firstUrlByArray(url);
                        }
                        String artwork = info.optString("artwork", "");
                        if (TextUtils.isEmpty(artwork) && mVodInfo != null) {
                            artwork = mVodInfo.pic;
                        }
                        playArtwork = artwork;
                        mController.setVideoPicUrl(playArtwork);  //xuameng 新增给vod显示旋转图片用   artwork 字段（歌手图片）
                        HashMap<String, String> headers = null;
                        webUserAgent = null;
                        webHeaderMap = null;
                        headers = getHeaders(info);
                        if (headers != null) {
                            webHeaderMap = headers;
                            webUserAgent = getHeaderValue(headers, "user-agent");
                            if (webUserAgent != null) webUserAgent = webUserAgent.trim();
                        }
                        if (parse || jx) {
                            boolean userJxList = (playUrl.isEmpty() && ApiConfig.get().getVipParseFlags().contains(flag)) || jx;
                            initParse(flag, userJxList, playUrl, url);
                        } else {
                            mController.showParse(false);
                            playUrl(playUrl + url, headers);
                        }
                        if (TextUtils.isEmpty(danmaku)) {  //xuameng 弹幕
                            checkDanmu("");
                            searchDanmu("");
                        } else {
                            checkDanmu(danmaku, () -> {
                                if (TextUtils.equals(danmuProgressKey, progressKey)) {
                                    searchDanmu("");
                                }
                            });
                        }
                    } catch (Throwable th) {
                        handleResolvePlayUrlFailed("获取播放信息错误");
                    }
                } else {
                    //   获取播放信息错误后只需再重试一次
                    handleResolvePlayUrlFailed("获取播放信息错误");
                }
            }
        };
        sourceViewModel.playResult.observeForever(playResultObserver);
    }

    void handleResolvePlayUrlFailed(String err) {
        LOG.i("echo-resolvePlayUrl failed, try next line: " + err);
        if (sourceViewModel != null) sourceViewModel.cancelPlayRequest();
        stopParse();
        stopMusicSessionForFailedPlayback();
        setTip(err, false, true);
    }

    private String resolveDataUriSubtitle(String dataUri) {   //xuameng base64字幕转换并缓存
        FileOutputStream fos = null;
        try {

            // 提取 base64
            String base64 = dataUri.substring(dataUri.indexOf(",") + 1);
            byte[] data = android.util.Base64.decode(base64, android.util.Base64.DEFAULT);

            // 缓存目录
            File cacheDir = new File(FileUtils.getCachePath(), "subtitle");
            if (!cacheDir.exists() && !cacheDir.mkdirs()) {
                return dataUri;
            }

            // 后缀判断
            String ext = ".srt";
            if (dataUri.contains("x-ssa") || dataUri.contains("x-ass")) {
                ext = ".ass";
            } else if (dataUri.contains("vtt")) {
                ext = ".vtt";
            } else if (dataUri.contains("lrc")) {
                ext = ".lrc";
            }

            // 生成缓存文件
            File subFile = new File(cacheDir, MD5.string2MD5(dataUri) + ext);

            // 写入文件（关键）
            fos = new FileOutputStream(subFile);
            fos.write(data);
            fos.flush();

            return subFile.getAbsolutePath();

        } catch (Throwable e) {
           e.printStackTrace();
            return dataUri;
        } finally {
            if (fos != null) {
                try {
                    fos.close();
                } catch (Exception ignored) {}
            }
        }
    }

    private void searchDanmu(String danmaku) { //xuameng 弹幕
        if (!TextUtils.isEmpty(danmaku) || !DanmakuApi.canSearch() || mVodInfo == null) return;
        VodInfo.VodSeries series = getCurrentSeries(mVodInfo.playFlag, mVodInfo.playIndex);
        String key = progressKey;
        DanmakuApi.search(mVodInfo.name, series == null ? "" : series.name, new DanmakuApi.SearchCallback() {
            @Override
            public void onFound(String url) {
                if (!TextUtils.equals(key, progressKey)) return;
                checkDanmu(url);
            }

            @Override
            public void onNotFound() {
                if (!TextUtils.equals(key, progressKey)) return;
                checkDanmu("");
            }
        });
    }

    boolean isStalePlayResult(JSONObject info) {
        if (mVodInfo == null || mVodInfo.seriesMap == null || TextUtils.isEmpty(progressKey)) return false;
        String resultKey = info.optString("proKey", "");
        if (!TextUtils.isEmpty(resultKey) && !progressKey.equals(resultKey)) return true;
        String resultFlag = info.optString("flag", "");
        if (!TextUtils.isEmpty(resultFlag) && !resultFlag.equals(mVodInfo.playFlag)) return true;
        String sourceUrl = info.optString("key", "");
        if (!TextUtils.isEmpty(sourceUrl)) {
            VodInfo.VodSeries vs = getCurrentSeries(mVodInfo.playFlag, mVodInfo.playIndex);
            return vs != null && !sourceUrl.equals(vs.url);
        }
        return false;
    }

    public void setData(Bundle bundle) {
//        mVodInfo = (VodInfo) bundle.getSerializable("VodInfo");
        mVodInfo = App.getInstance().getVodInfo();
        sourceKey = bundle.getString("sourceKey");
        sourceBean = ApiConfig.get().getSource(sourceKey);
        ApiConfig.get().setCurrentPlaySourceKey(sourceKey);
        initPlayerCfg();
        play(false);
    }

    private void initData() {
        /*Intent intent = getIntent();
        if (intent != null && intent.getExtras() != null) {

        }*/
    }

    void initPlayerCfg() {
        try {
            mVodPlayerCfg = new JSONObject(mVodInfo.playerCfg);
        } catch (Throwable th) {
            mVodPlayerCfg = new JSONObject();
        }
        try {
            if (!mVodPlayerCfg.has("pl")) {
                int pt = (sourceBean != null && sourceBean.getPlayerType() != -1)  //xuameng sourceBean判空防止内置push_agent源不存在默认播放器问题
                        ? sourceBean.getPlayerType()
                        : (int) Hawk.get(HawkConfig.PLAY_TYPE, 1);
                mVodPlayerCfg.put("pl", pt);
            }
            if (!mVodPlayerCfg.has("pr")) {
                mVodPlayerCfg.put("pr", Hawk.get(HawkConfig.PLAY_RENDER, 0));
            }
            if (!mVodPlayerCfg.has("music")) {    //xuameng音频柱状图
                mVodPlayerCfg.put("music", Hawk.get(HawkConfig.VOD_MUSIC_ANIMATION, false));
            }
            if (!mVodPlayerCfg.has("exocode")) {    //xuameng exo解码
                mVodPlayerCfg.put("exocode", 0);    //xuameng默认选择，大于0为选择
                Hawk.put(HawkConfig.EXO_PLAY_SELECTCODE, 0);  // 大于0为选择
            }
            if (!mVodPlayerCfg.has("ijk")) {
                mVodPlayerCfg.put("ijk", Hawk.get(HawkConfig.IJK_CODEC, ""));
            }
            if (!mVodPlayerCfg.has("sc")) {
                mVodPlayerCfg.put("sc", Hawk.get(HawkConfig.PLAY_SCALE, 0));
            }
            if (!mVodPlayerCfg.has("sp")) {
                mVodPlayerCfg.put("sp", 1.0f);
            }
            if (!mVodPlayerCfg.has("st")) {
                mVodPlayerCfg.put("st", 0);
            }
            if (!mVodPlayerCfg.has("et")) {
                mVodPlayerCfg.put("et", 0);
            }
        } catch (Throwable th) {

        }
        mController.setPlayerConfig(mVodPlayerCfg);
    }

    public boolean onBackPressed() {
        App.HideToast();
        int requestedOrientation = requireActivity().getRequestedOrientation();
        if (requestedOrientation == ActivityInfo.SCREEN_ORIENTATION_PORTRAIT || requestedOrientation == ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT || requestedOrientation == ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT) {
            requireActivity().setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);
            mController.mLandscapePortraitBtn.setText("竖屏");
        }
        if (mController.onBackPressed()) {
            return true;
        }
        return false;
    }

    public void isFullPreview(boolean fullPreview) {  //xuameng 非小窗口模式返回后播放BUG
        this.fullPreview = fullPreview;
        if (mController != null) {
            mController.setFullPreview(fullPreview);   //xuameng 判断当前是否全屏
        }
    }

    public void setExitingPreview(boolean exitingPreview) {  //xuameng是否彻底退出页面
        this.exitingPreview = exitingPreview;
    }

    boolean isStartedPlayState(int state) {  //xuameng音乐小窗口
        return state == VideoView.STATE_PREPARED || state == VideoView.STATE_BUFFERED || state == VideoView.STATE_PLAYING;
    }

    private boolean hasAudioOnlyPlayback() {  //xuameng音乐小窗口
        return Boolean.TRUE.equals(getAudioOnlyPlayback());
    }

    private Boolean getAudioOnlyPlayback() {  //xuameng音乐小窗口
        if (mVideoView == null) return null;
        try {
            AbstractPlayer mediaPlayer = mVideoView.getMediaPlayer();
            TrackInfo trackInfo = null;
            if (mediaPlayer instanceof IjkMediaPlayer) {
                trackInfo = ((IjkMediaPlayer) mediaPlayer).getTrackInfo();
            } else if (mediaPlayer instanceof EXOmPlayer) {
                trackInfo = ((EXOmPlayer) mediaPlayer).getTrackInfo();
            } else {
                return mController.noHaveVideo;  //xuameng 系统播放器判断视频大小
            }
            if (trackInfo == null) return null;
            return !trackInfo.getAudio().isEmpty() && trackInfo.getVideo().isEmpty();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private void updateMusicSession() {  //xuameng音乐小窗口
        if (!MusicPlaybackService.isSupported(getContext())) return;
        if (switchingPlayback) return;
        Boolean audioOnly = getAudioOnlyPlayback();
        audioPlayback = audioOnly;
        if (mVodInfo == null || mVideoView == null || !audioPlayback
                || mVideoView.getCurrentPlayState() == VideoView.STATE_ERROR
                || mVideoView.getCurrentPlayState() == VideoView.STATE_PLAYBACK_COMPLETED) {
            MusicPlaybackService.stop(getContext(), this);
            audioPlayback = false;
            return;
        }
        VodInfo.VodSeries currentSeries = getCurrentSeries(mVodInfo.playFlag, mVodInfo.playIndex);
        String episode = currentSeries == null || TextUtils.isEmpty(currentSeries.name) ? "" : currentSeries.name;
        MusicPlaybackService.update(getContext(), this,
                TextUtils.isEmpty(mVodInfo.name) ? "聚汇影视" : mVodInfo.name,
                episode, playArtwork, mVideoView.getCurrentPosition(),
                mVideoView.getDuration(), mVideoView.isPlaying());
    }

    public void resumeFromMediaSession() {  //xuameng音乐小窗口
        if (mVideoView != null) {
            mVideoView.start();
            updateMusicSession();
        }
    }

    public void pauseFromMediaSession() {  //xuameng音乐小窗口
        if (mVideoView != null) {
            mVideoView.pause();
            updateMusicSession();
        }
    }

    public void stopFromMediaSession() {  //xuameng音乐小窗口
        if (mVideoView != null) mVideoView.pause();
        MusicPlaybackService.stop(getContext(), this);
    }

    public void seekFromMediaSession(long position) {  //xuameng音乐小窗口
        if (mVideoView != null) {
            mVideoView.seekTo(position);
            updateMusicSession();
        }
    }
 
    public boolean hasNext() {  //xuameng音乐小窗口 是否是最后一集
        if (mVodInfo == null || mVodInfo.seriesMap.get(mVodInfo.playFlag) == null) {
            return false;
        } else {
            return mVodInfo.playIndex + 1 < mVodInfo.seriesMap.get(mVodInfo.playFlag).size();
        }
    }

    public boolean hasPre() {  //xuameng音乐小窗口 是否是第一集
        if (mVodInfo == null || mVodInfo.seriesMap.get(mVodInfo.playFlag) == null) {
            return false;
        } else {
            return mVodInfo.playIndex - 1 >= 0;
        }
    }

    public boolean dispatchKeyEvent(KeyEvent event) {
        if (event != null) {
            if (mController.onKeyEvent(event)) {
                return true;
            }
        }
        return false;
    }

    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (event !=null) {
            if (mController.onKeyDown(keyCode,event)) {
                return true;
            }
        }
        return false;
    }

    public boolean onKeyUp(int keyCode, KeyEvent event) {
        if (event !=null) {
            if (mController.onKeyUp(keyCode,event)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void onPause() {
        super.onPause();
        if (mVideoView != null && !exitingPreview && !hasAudioOnlyPlayback()) {
            mVideoView.pause();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        exitingPreview = false;
        mVideoView.resume();
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        if (hidden) {
            if (mVideoView != null) {
                mVideoView.pause();
            }
        } else {
            if (mVideoView != null) {
                mVideoView.resume();
            }
        }
        super.onHiddenChanged(hidden);
    }

    @Override
    public void onDestroyView() {
        audioPlayback = false;  //xuameng音乐小窗口
        switchingPlayback = false;  //xuameng音乐小窗口
        MusicPlaybackService.stop(getContext(), this);  //xuameng音乐小窗口
        if (sourceViewModel != null && playResultObserver != null) {
            sourceViewModel.playResult.removeObserver(playResultObserver);
            playResultObserver = null;
        }
        super.onDestroyView();
        ApiConfig.get().setCurrentPlaySourceKey("");
        EventBus.getDefault().unregister(this);
        if (danmuLoadController != null) { //xuameng 弹幕
            danmuLoadController.destroy();
            danmuLoadController = null;
        }
        if (mVideoView != null) {
            mVideoView.release();
            mVideoView = null;
        }
        ClearOtherCache();
        stopLoadWebView(true);
        stopParse();
        mController.stopOther();
    }

    private VodInfo mVodInfo;
    private JSONObject mVodPlayerCfg;
    private String sourceKey;
    private SourceBean sourceBean;

    public void playNext(boolean isProgress) {
        boolean hasNext;
        if (mVodInfo == null || mVodInfo.seriesMap.get(mVodInfo.playFlag) == null) {
            hasNext = false;
        } else {
            hasNext = mVodInfo.playIndex + 1 < mVodInfo.seriesMap.get(mVodInfo.playFlag).size();
        }
        if (!hasNext) {
            if(isProgress && mVodInfo!= null){
                mVodInfo.playIndex=0;
                App.showToastShort(mContext, "已经是最后一集了！即将跳到第一集继续播放！");
            }else {
                App.showToastShort(mContext, "已经是最后一集了！");
                return;
            }
        }else {
            mVodInfo.playIndex++;
        }
        play(false);
    }

    public void playPrevious() {
        boolean hasPre = true;
        if (mVodInfo == null || mVodInfo.seriesMap.get(mVodInfo.playFlag) == null) {
            hasPre = false;
        } else {
            hasPre = mVodInfo.playIndex - 1 >= 0;
        }
        if (!hasPre) {
            App.showToastShort(mContext, "已经是第一集了！");
            return;
        }
        mVodInfo.playIndex--;
        play(false);
    }

    private String removeHtmlTag(String info) {
        if (TextUtils.isEmpty(info))
            return "";
        String text = info.replaceAll("\\[a=cr:(?:\\{.*?\\}|\\[.*?\\])\\/](.*?)\\[\\/a]", "$1");
        text = Build.VERSION.SDK_INT >= Build.VERSION_CODES.N
                ? Html.fromHtml(text, Html.FROM_HTML_MODE_LEGACY).toString()
                : Html.fromHtml(text).toString();
        return text.replaceAll("\\s", "");
    }

    private void showEpisodeDialog() {
        if (!isAdded() || mVodInfo == null || mVodInfo.seriesMap == null || TextUtils.isEmpty(mVodInfo.playFlag)) return;
        List<VodInfo.VodSeries> episodes = mVodInfo.seriesMap.get(mVodInfo.playFlag);
        if (episodes == null || episodes.isEmpty()) return;
        String title = TextUtils.isEmpty(mVodInfo.name) ? "选集" : removeHtmlTag(mVodInfo.name) + " 选集";
        EpisodeDialog dialog = new EpisodeDialog(requireContext(), title, episodes, mVodInfo.playIndex, new EpisodeDialog.EpisodeSelectListener() {
            @Override
            public void selectEpisode(int position) {
                if (position < 0 || position >= episodes.size() || position == mVodInfo.playIndex) return;
                mVodInfo.playIndex = position;
                play(false);
            }
        });
        dialog.show();
    }

    private int autoRetryCount = 0;
    private long lastRetryTime = 0; // 记录上次调用时间（毫秒）  //xuameng新增

    boolean autoRetry() {
        if (mVodPlayerCfg == null || mVodInfo == null) {
            LOG.i("autoRetry skipped: mVodPlayerCfg or mVodInfo is null");
            return false;
        }
        boolean exoCode=Hawk.get(HawkConfig.EXO_PLAYER_DECODE, false); //xuameng EXO默认设置解码
        boolean switchCode=Hawk.get(HawkConfig.VOD_SWITCHDECODE, false); //xuameng 解码切换
        boolean switchPlayer=Hawk.get(HawkConfig.VOD_SWITCHPLAYER, true); //xuameng 播放器切换
        int exoSelect = Hawk.get(HawkConfig.EXO_PLAY_SELECTCODE, 0);  //xuameng exo解码动态选择
        long currentTime = System.currentTimeMillis();
        int playerType = 0;   //xuameng默认播放器类型
        if (selectExoTrack){    //xuameng如果是EXO在选择音轨就重置次数
            autoRetryCount = 0;
            mRetryCountExo = 0;  //xuameng播放出错计数器重置
            mRetryCountIjk = 0;
            selectExoTrack = false;
        }
        try {
            if (mVodPlayerCfg.has("pl")) {
                playerType = mVodPlayerCfg.getInt("pl");     //xuameng 获取播放器类型
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        // 如果距离上次重试超过 60 秒（60000 毫秒），重置重试次数
        if (currentTime - lastRetryTime > 60_000) {
            LOG.i("echo-reset-autoRetryCount");
            autoRetryCount = 0;
            mRetryCountExo = 0;  //xuameng播放出错计数器重置
            mRetryCountIjk = 0;
            mRetryCountJP = 0;
        }
        lastRetryTime = currentTime;  // 更新上次调用时间
        if (loadFoundVideoUrls != null && !loadFoundVideoUrls.isEmpty()) {
            autoRetryFromLoadFoundVideoUrls();
            return true;
        }
        if (autoRetryCount <= 1) {
            if (isJianpian && mRetryCountJP < MAX_RETRIES){
                String CachePath = FileUtils.getCachePath();     //xuameng 清空缓存
                File CachePathDir = new File(CachePath); 
                new Thread(() -> {
                    try {
                        if(CachePathDir.exists())FileUtils.cleanDirectory(CachePathDir);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }).start();
                App.showToastShort(mContext, "播放失败！立即清空缓存！重试！");
                new Handler().postDelayed(new Runnable() {
                @Override
                    public void run() {
                       play(false);
                       mRetryCountJP++;
                    }
                }, 400);
                return true;
            }
            if (isJianpian && mRetryCountJP >= MAX_RETRIES){
                App.showToastShort(mContext, "荐片播放地址获取失败！");
                mRetryCountJP = 0;
                return false;
            }
            if (playerType == 1 && mRetryCountIjk < MAX_RETRIES && switchCode) {     //xuameng播放出错计数器  是否开启解码切换
                try {
                    String ijk = mVodPlayerCfg.getString("ijk");
                    List < IJKCode > codecs = ApiConfig.get().getIjkCodes();
                    for(int i = 0; i < codecs.size(); i++) {
                        if(ijk.equals(codecs.get(i).getName())) {
                            if(i >= codecs.size() - 1) ijk = codecs.get(0).getName();
                            else {
                                ijk = codecs.get(i + 1).getName();
                            }
                            break;
                        }
                    }
                    mVodPlayerCfg.put("ijk", ijk);
                    App.showToastShort(mContext, String.valueOf("播放出错！自动切换IJK" + ijk));
                    mRetryCountIjk++;   //xuameng播放出错计数器
                    mController.setPlayerConfig(mVodPlayerCfg);   //xuameng更新变更
                    mController.updatePlayerCfg();  //xuameng更新变更
                    play(false);
                    return true;
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
            if (playerType == 2 && mRetryCountExo < MAX_RETRIES && switchCode) {     //xuameng播放出错计数器   是否开启解码切换
                try {
                    exoSelect = mVodPlayerCfg.getInt("exocode");  //xuameng exo解码动态选择
                } catch (JSONException e) {
                    e.printStackTrace();
                }
                if (exoSelect == 1 && mRetryCountExo < MAX_RETRIES) {
                    try {
                        mVodPlayerCfg.put("exocode", 2);  //xuameng默认选择，大于0为选择
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                    Hawk.put(HawkConfig.EXO_PLAY_SELECTCODE, 2);  // 硬解码标记存储
                    App.showToastShort(mContext, "播放出错！自动切换EXO软解码");
                    mRetryCountExo++;   //xuameng播放出错计数器
                } else if (exoSelect == 2 && mRetryCountExo < MAX_RETRIES){
                    try {
                        mVodPlayerCfg.put("exocode", 1);  //xuameng默认选择，大于0为选择
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                    Hawk.put(HawkConfig.EXO_PLAY_SELECTCODE, 1);  // 软解码标记存储
                    App.showToastShort(mContext, "播放出错！自动切换EXO硬解码");
                    mRetryCountExo++;   //xuameng播放出错计数器
                } else if (exoSelect == 0 && mRetryCountExo < MAX_RETRIES){
                    if (exoCode){
                        try {
                            mVodPlayerCfg.put("exocode", 1);  //xuameng默认选择，大于0为选择
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                        Hawk.put(HawkConfig.EXO_PLAY_SELECTCODE, 1);  // 软解码标记存储
                        App.showToastShort(mContext, "播放出错！自动切换EXO硬解码");
                        mRetryCountExo++;  //xuameng播放出错计数器
                    }else{
                        try {
                            mVodPlayerCfg.put("exocode", 2);  //xuameng默认选择，大于0为选择
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                        Hawk.put(HawkConfig.EXO_PLAY_SELECTCODE, 2);  // 软解码标记存储
                        App.showToastShort(mContext, "播放出错！自动切换EXO软解码");
                        mRetryCountExo++;  //xuameng播放出错计数器
                    }
                }
                mController.setPlayerConfig(mVodPlayerCfg);   //xuameng更新变更
                mController.updatePlayerCfg();  //xuameng更新变更
                play(false);
                return true;
           }        
           //切换播放器不占用重试次数
           if (switchPlayer){  //xuameng是否开启播放切换
               if(mController.switchPlayer()){
                   autoRetryCount++;
               }else {
                   autoRetryCount++;
               }
           }else {
               autoRetryCount++;
           }
           mRetryCountExo = 0;  //xuameng播放出错计数器重置
           mRetryCountIjk = 0;	
           play(false);
           return true;
        } else {
            mRetryCountExo = 0;  //xuameng播放出错计数器重置
            mRetryCountIjk = 0;
            autoRetryCount = 0;
            return false;
        }
    }

    private VodInfo.VodSeries getCurrentSeries(String flag, int index) {
        if (flag == null || mVodInfo == null || mVodInfo.seriesMap == null) {
            return null;
        }
        List<VodInfo.VodSeries> currentList = mVodInfo.seriesMap.get(flag);
        if (currentList == null || currentList.isEmpty()) {
            return null;
        }
        int safeIndex = Math.max(0, Math.min(index, currentList.size() - 1));
        return currentList.get(safeIndex);
    }

    void autoRetryFromLoadFoundVideoUrls() {
        String videoUrl = loadFoundVideoUrls.poll();
        HashMap<String,String> header = loadFoundVideoUrlsHeader.get(videoUrl);
        playUrl(videoUrl, header);
    }

    void initParseLoadFound() {
        loadFoundCount.set(0);
        loadFoundVideoUrls = new LinkedList<String>();
        loadFoundVideoUrlsHeader = new HashMap<String, HashMap<String, String>>();
    }

    public void setPlayTitle(boolean show){   //XUAMENG全屏TITLE问题
        if(show){
            String playTitleInfo= "";
            if(mVodInfo!=null){
                playTitleInfo = mVodInfo.name + " " + mVodInfo.seriesMap.get(mVodInfo.playFlag).get(mVodInfo.playIndex).name;
            }
            mController.setTitle(playTitleInfo);
        }else {
            mController.setTitle("聚汇影视祝您：观影愉快！");
        }
    }

    public void play(boolean reset) {
        if(mVodInfo==null)return;
        switchingPlayback = true;  //xuameng音乐小窗口
        audioPlayback = false;  //xuameng音乐小窗口
        playArtwork = "";  //xuameng音乐小窗口
        exitingPreview = false;
        isJianpian = false;
        reLoadDanmu  = false;  //xuameng 如果是解析嗅探地址重新下载弹幕
        VodInfo.VodSeries vs = mVodInfo.seriesMap.get(mVodInfo.playFlag).get(mVodInfo.playIndex);
        EventBus.getDefault().post(new RefreshEvent(RefreshEvent.TYPE_REFRESH, mVodInfo.playIndex));
        setTip("正在获取播放信息", true, false);
        String playTitleInfo = mVodInfo.name + " " + vs.name;
        int lengthplayTitleInfo = playTitleInfo.length();
        if (lengthplayTitleInfo <= 7 ){
            mController.setTitle("您正在观看影片：" + playTitleInfo);
        }else if (lengthplayTitleInfo > 7 && lengthplayTitleInfo <= 10 ){
             mController.setTitle("正在观看：" + playTitleInfo);
        }else if (lengthplayTitleInfo > 10 && lengthplayTitleInfo <= 12 ){
            mController.setTitle("影片：" + playTitleInfo);
        }else{
            mController.setTitle(playTitleInfo);
        }
        stopParse();
        webPlayUrl = null;
        webHeaderMap = null;
        initParseLoadFound();
        resetDanmuState(); //xuameng 弹幕
        mController.stopOther();
        if(mVideoView!= null) mVideoView.release();
        subtitleCacheKey = mVodInfo.sourceKey + "-" + mVodInfo.id + "-" + mVodInfo.playFlag + "-" + mVodInfo.playIndex+ "-" + vs.name + "-subt";
        progressKey = mVodInfo.sourceKey + mVodInfo.id + mVodInfo.playFlag + mVodInfo.playIndex + vs.name;
        //重新播放清除现有进度
        if (reset) {
            CacheManager.delete(MD5.string2MD5(progressKey), 0);
            CacheManager.delete(MD5.string2MD5(subtitleCacheKey), 0);
        }

        if(Jianpian.isJpUrl(vs.url)){//荐片地址特殊判断
            String jp_url= vs.url;
            mController.showParse(false);
            if(vs.url.startsWith("tvbox-xg:")){
                playUrl(Jianpian.JPUrlDec(jp_url.substring(9)), null);
                isJianpian = true;
            }else {
                playUrl(Jianpian.JPUrlDec(jp_url), null);
                isJianpian = true;
            }
            return;
        }

        if (Thunder.play(vs.url, new Thunder.ThunderCallback() {
            @Override
            public void status(int code, String info) {
                if (code < 0) {
                    setTip(info, false, true);
                } else {
                    setTip(info, true, false);
                }
            }

            @Override
            public void list(Map<Integer, String> urlMap) {
            }

            @Override
            public void play(String url) {
                playUrl(url, null);
            }
        })) {
            mController.showParse(false);
            return;
        }
        ClearOtherCache();
        sourceViewModel.getPlay(sourceKey, mVodInfo.playFlag, progressKey, vs.url, subtitleCacheKey);
    }

    private String playSubtitle;
    private String subtitleCacheKey;
    private String progressKey;
    private String parseFlag;
    private String webUrl;
    private String webUserAgent;
    private HashMap<String, String > webHeaderMap;
    private String webPlayUrl;
    private String m3u8ProxyUrl;
    private String m3u8SourceUrl;

    private void initParse(String flag, boolean useParse, String playUrl, final String url) {
        parseFlag = flag;
        webUrl = url;
        ParseBean parseBean = null;
        mController.showParse(useParse);
        if (useParse) {
            parseBean = ApiConfig.get().getDefaultParse();
            if (parseBean == null) {
                parseBean = new ParseBean();
                parseBean.setType(0);
                parseBean.setUrl(playUrl);
                mController.showParse(false);
                App.showToastShort(mContext, "解析站点未配置，直接嗅探播放！");
            }else{
                mController.showParse(useParse);
            }
        } else {
            if (playUrl.startsWith("json:")) {
                parseBean = new ParseBean();
                parseBean.setType(1);
                parseBean.setUrl(playUrl.substring(5));
            } else if (playUrl.startsWith("parse:")) {
                String parseRedirect = playUrl.substring(6);
                for (ParseBean pb : ApiConfig.get().getParseBeanList()) {
                    if (pb.getName().equals(parseRedirect)) {
                        parseBean = pb;
                        break;
                    }
                }
            }
            if (parseBean == null) {
                parseBean = new ParseBean();
                parseBean.setType(0);
                parseBean.setUrl(playUrl);
            }
        }
        doParse(parseBean);
    }

    JSONObject jsonParse(String input, String json) throws JSONException {
        JSONObject jsonPlayData = new JSONObject(json);
        JSONObject playData = jsonPlayData.optJSONObject("data");
        if (playData == null) {
            playData = jsonPlayData;
        }
        String url = playData.optString("url", jsonPlayData.optString("url", ""));
        if (url.startsWith("//")) {
            url = "http:" + url;
        }
        boolean parse = false;
        if (url.startsWith("video://")) {
            url = url.substring(8);
            parse = true;
        }
        url = DefaultConfig.checkReplaceProxy(url);
        if (!url.startsWith("http") && !url.startsWith("data:application")) {
            return null;
        }
        parse = parse || playData.optInt("parse", jsonPlayData.optInt("parse", 0)) == 1;
        JSONObject headers = new JSONObject();
        HashMap<String, String> headerMap = getHeaders(jsonPlayData);
        HashMap<String, String> dataHeaderMap = getHeaders(playData);
        if (headerMap != null) putHeaders(headers, headerMap);
        if (dataHeaderMap != null) putHeaders(headers, dataHeaderMap);
        String ua = playData.optString("user-agent", jsonPlayData.optString("user-agent", ""));
        if (ua.trim().length() > 0) {
            headers.put("User-Agent", " " + ua);
        }
        String referer = playData.optString("referer", jsonPlayData.optString("referer", ""));
        if (referer.trim().length() > 0) {
            headers.put("Referer", " " + referer);
        }
        JSONObject taskResult = new JSONObject();
        taskResult.put("header", headers);
        taskResult.put("url", url);
        taskResult.put("parse", parse ? 1 : 0);
        return taskResult;
    }

    private HashMap<String, String> getHeaders(JSONObject object) {
        if (object == null) return null;
        HashMap<String, String> headers = new HashMap<>();
        appendHeaders(headers, object.opt("header"));
        appendHeaders(headers, object.opt("headers"));
        return headers.isEmpty() ? null : headers;
    }

    private void appendHeaders(HashMap<String, String> headers, Object rawHeaders) {
        if (rawHeaders == null || rawHeaders == JSONObject.NULL) return;
        try {
            JSONObject json = null;
            if (rawHeaders instanceof JSONObject) {
                json = (JSONObject) rawHeaders;
            } else if (rawHeaders instanceof String) {
                String text = ((String) rawHeaders).trim();
                if (!TextUtils.isEmpty(text)) {
                    json = new JSONObject(text);
                }
            }
            if (json == null) return;
            Iterator<String> keys = json.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                if (!TextUtils.isEmpty(key)) {
                    headers.put(key, json.optString(key, ""));
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private void putHeaders(JSONObject target, HashMap<String, String> headers) throws JSONException {
        if (target == null || headers == null) return;
        for (String key : headers.keySet()) {
            target.put(key, headers.get(key));
        }
    }

    private String getHeaderValue(HashMap<String, String> headers, String name) {
        if (headers == null || name == null) return null;
        for (String key : headers.keySet()) {
            if (name.equalsIgnoreCase(key)) {
                return headers.get(key);
            }
        }
        return null;
    }

    public void pauseForHidden() {
        stopParse();
        if (mVideoView != null) {
            mVideoView.pause();
            mVideoView.release();
        }
        mController.stopOther();
        resetDanmuState();
        webPlayUrl = null;
        webHeaderMap = null;
        initParseLoadFound();
    }

    void stopParse() {
        mHandler.removeMessages(100);
        stopLoadWebView(false);
        OkGo.getInstance().cancelTag("play");
        OkGo.getInstance().cancelTag("json_jx");
        OkGo.getInstance().cancelTag("lrc_load");
        parseGeneration++;
        final ExecutorService old = parseThreadPool;
        parseThreadPool = null;   // xuameng先置空，避免其他线程再往里提交
        if (old != null) {
            try {
                old.shutdownNow();    // xuameng切源时残留任务会跑完
            } catch (Throwable th) {
                th.printStackTrace();
            }
        }
    }

    ExecutorService parseThreadPool;
    private volatile int parseGeneration = 0; //xuameng 线程池防崩溃

    private void doParse(ParseBean pb) {
        if(mVideoView!= null) mVideoView.release();  //XUAMENG修复嗅探换源闪退
        stopParse();
        initParseLoadFound();           
        if (pb.getType() == 4) {
            parseMix(pb,true);
        }
        else if (pb.getType() == 0) {
            setTip("正在嗅探播放地址", true, false);
            mHandler.removeMessages(100);
            mHandler.sendEmptyMessageDelayed(100, 20 * 1000);
            if(pb.getExt()!=null){
                // 解析ext
                try {
                    HashMap<String, String> reqHeaders = new HashMap<>();
                    JSONObject jsonObject = new JSONObject(pb.getExt());
                    HashMap<String, String> headerMap = getHeaders(jsonObject);
                    if (headerMap != null) {
                        for (String key : headerMap.keySet()) {
                            if (key.equalsIgnoreCase("user-agent")) {
                                webUserAgent = headerMap.get(key).trim();
                            } else {
                                reqHeaders.put(key, headerMap.get(key));
                            }
                        }
                        if(reqHeaders.size()>0)webHeaderMap = reqHeaders;
                    }
                } catch (Throwable e) {
                    e.printStackTrace();
                }
            }
            loadWebView(pb.getUrl() + webUrl);

        } else if (pb.getType() == 1) { // json 解析
            setTip("正在解析播放地址", true, false);
            // 解析ext
            HttpHeaders reqHeaders = new HttpHeaders();
            try {
                JSONObject jsonObject = new JSONObject(pb.getExt());
                HashMap<String, String> headerMap = getHeaders(jsonObject);
                if (headerMap != null) {
                    for (String key : headerMap.keySet()) {
                        reqHeaders.put(key, headerMap.get(key));
                    }
                }
            } catch (Throwable e) {
                e.printStackTrace();
            }
            OkGo.<String>get(pb.getUrl() + mController.encodeUrl(webUrl))   //xuameng新增
                    .tag("json_jx")
                    .headers(reqHeaders)
                    .execute(new AbsCallback<String>() {
                        @Override
                        public String convertResponse(okhttp3.Response response) throws Throwable {
                            if (response.body() != null) {
                                return response.body().string();
                            } else {
                                throw new IllegalStateException("网络请求错误");
                            }
                        }

                        @Override
                        public void onSuccess(Response<String> response) {
                            String json = response.body();
                            try {
                                JSONObject rs = jsonParse(webUrl, json);
                                HashMap<String, String> headers = getHeaders(rs);
                                if (rs.optInt("parse", 0) == 1) {
                                    webHeaderMap = headers;
                                    if (headers != null) {
                                        webUserAgent = getHeaderValue(headers, "user-agent");
                                        if (webUserAgent != null) webUserAgent = webUserAgent.trim();
                                    }
                                    loadWebView(DefaultConfig.checkReplaceProxy(rs.getString("url")));
                                } else {
                                    playUrl(rs.getString("url"), headers);
                                }
                            } catch (Throwable e) {
                                e.printStackTrace();
                                errorWithRetry("解析地址错误", false);
//                                setTip("解析错误", false, true);
                            }
                        }

                        @Override
                        public void onError(Response<String> response) {
                            super.onError(response);
                            errorWithRetry("解析地址错误", false);
//                            setTip("解析错误", false, true);
                        }
                    });
        } else if (pb.getType() == 2) { // json 扩展
            setTip("正在解析播放地址", true, false);
            final ExecutorService pool = Executors.newSingleThreadExecutor();
            parseThreadPool = pool;
            LinkedHashMap<String, String> jxs = new LinkedHashMap<>();
            for (ParseBean p : ApiConfig.get().getParseBeanList()) {
                if (p.getType() == 1) {
                    jxs.put(p.getName(), p.mixUrl());
                }
            }
            final int gen = parseGeneration;
            pool.execute(new Runnable() {
                @Override
                public void run() {
                    JSONObject rs = ApiConfig.get().jsonExt(pb.getUrl(), jxs, webUrl);
                    if (gen != parseGeneration) return;
                    if (rs == null || !rs.has("url") || rs.optString("url").isEmpty()) {
//                        errorWithRetry("解析错误", false);
                        setTip("解析地址错误", false, true);
                    } else {
                        HashMap<String, String> headers = getHeaders(rs);
                        if (rs.has("jxFrom")) {
                            if(!isAdded())return;
                            requireActivity().runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    App.showToastShort(mContext, "解析来自:" + rs.optString("jxFrom"));
                                }
                            });
                        }
                        boolean parseWV = rs.optInt("parse", 0) == 1;
                        if (parseWV) {
                            String wvUrl = DefaultConfig.checkReplaceProxy(rs.optString("url", ""));
                            loadUrl(wvUrl);
                        } else {
                            playUrl(rs.optString("url", ""), headers);
                        }
                    }
                }
            });
        } else if (pb.getType() == 3) { // json 聚合
             parseMix(pb,false);
        }
    }
 
    private void parseMix(ParseBean pb,boolean isSuper){
        setTip("正在解析播放地址", true, false);
        final ExecutorService pool = Executors.newSingleThreadExecutor();
        parseThreadPool = pool;
        LinkedHashMap<String, HashMap<String, String>> jxs = new LinkedHashMap<>();
        LinkedHashMap<String, String> json_jxs = new LinkedHashMap<>();
        String extendName = "";
        for (ParseBean p : ApiConfig.get().getParseBeanList()) {
            HashMap<String, String> data = new HashMap<String, String>();
            data.put("url", p.getUrl());
            if (p.getUrl().equals(pb.getUrl())) {
                extendName = p.getName();
            }
            data.put("type", p.getType() + "");
            data.put("ext", p.getExt());
            jxs.put(p.getName(), data);
            if (p.getType() == 1) {
                json_jxs.put(p.getName(), p.mixUrl());
            }
        }
        String finalExtendName = extendName;
        final int gen = parseGeneration;
        pool.execute(new Runnable() {
            @Override
            public void run() {
                if(isSuper){
                    //并发执行 嗅探和json
                    JSONObject rs = SuperParse.parse(jxs, parseFlag+"123", webUrl);
                    if (gen != parseGeneration) return;
                    if (!rs.has("url") || rs.optString("url").isEmpty()) {
                        setTip("解析地址错误", false, true);
                    } else {
                        if (rs.has("parse") && rs.optInt("parse", 0) == 1) {
                            if (rs.has("ua")) {
                                webUserAgent = rs.optString("ua").trim();
                            }
                            setTip("聚汇超级解析中", true, false);

                            if(!isAdded())return;
                            requireActivity().runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    String mixParseUrl = DefaultConfig.checkReplaceProxy(rs.optString("url", ""));
                                    stopParse();
                                    mHandler.removeMessages(100);
                                    mHandler.sendEmptyMessageDelayed(100, 20 * 1000);
                                    loadWebView(mixParseUrl);
                                }
                            });
                            if (!pool.isShutdown()) {
                                try {
                                    pool.execute(new Runnable() {
                                        @Override
                                        public void run() {
                                            JSONObject res = SuperParse.doJsonJx(webUrl);
                                            rsJsonJX(res, true);
                                        }
                                    });
                                } catch (RejectedExecutionException ignored) {
                                    // xuameng已经切源或退出，这个并发子任务直接放弃
                                }
                            }
                        } else {
                            rsJsonJX(rs,false);
                        }
                    }
                }else {
                    JSONObject rs = ApiConfig.get().jsonExtMix(parseFlag + "111", pb.getUrl(), finalExtendName, jxs, webUrl);
                    if (gen != parseGeneration) return;
                    if (rs == null || !rs.has("url") || rs.optString("url").isEmpty()) {
//                        errorWithRetry("解析错误", false);
                        setTip("嗅探地址错误", false, true);
                    } else {
                        if (rs.has("parse") && rs.optInt("parse", 0) == 1) {
                            if (rs.has("ua")) {
                                webUserAgent = rs.optString("ua").trim();
                            }
                            if(!isAdded())return;
                            requireActivity().runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    String mixParseUrl = DefaultConfig.checkReplaceProxy(rs.optString("url", ""));
                                    stopParse();
                                    setTip("正在嗅探播放地址", true, false);
                                    mHandler.removeMessages(100);
                                    mHandler.sendEmptyMessageDelayed(100, 20 * 1000);
                                    loadWebView(mixParseUrl);
                                }
                            });
                        } else {
                            rsJsonJX(rs,false);
                        }
                    }
                }
            }
        });
    }

    private void rsJsonJX(JSONObject rs,boolean isSuper){
        if(isSuper){
            if(rs==null || !rs.has("url"))return;
            stopLoadWebView(false);
        }
        HashMap<String, String> headers = getHeaders(rs);
        if (rs.has("jxFrom")) {
            if(!isAdded())return;
            requireActivity().runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    App.showToastShort(mContext, "解析来自:" + rs.optString("jxFrom"));
                }
            });
        }
        playUrl(rs.optString("url", ""), headers);
    }

    public MyVideoView getPlayer() {
        return mVideoView;
    }

    public JsonObject getMediaInfo() {  //xuameng /media方法
        JsonObject info = new JsonObject();
        if (mVideoView == null) return info;
        try {
            int playState = mVideoView.getCurrentPlayState();
            int state;
            if (mVideoView.isPlaying()) state = 3;
            else if (playState == VideoView.STATE_BUFFERING) state = 1;
            else if (playState == VideoView.STATE_PAUSED || playState == VideoView.STATE_PREPARED
                    || playState == VideoView.STATE_BUFFERED) state = 2;
            else state = -1;
            info.addProperty("state", state);
            info.addProperty("speed", mVideoView.getSpeed());
            info.addProperty("duration", mVideoView.getDuration());
            info.addProperty("position", mVideoView.getCurrentPosition());
            info.addProperty("url", webPlayUrl == null ? "" : webPlayUrl);
            String title = "";
            String artist = "";
            String artwork = "";
            if (mVodInfo != null) {
                title = TextUtils.isEmpty(mVodInfo.name) ? "" : mVodInfo.name;
                VodInfo.VodSeries series = getCurrentSeries(mVodInfo.playFlag, mVodInfo.playIndex);
                if (series != null && !TextUtils.isEmpty(series.name)) artist = series.name;
                artwork = TextUtils.isEmpty(mVodInfo.pic) ? "" : mVodInfo.pic;
            }
            if (!TextUtils.isEmpty(playArtwork)) artwork = playArtwork;
            info.addProperty("title", title);
            info.addProperty("artist", artist);
            info.addProperty("artwork", artwork);
        } catch (Throwable th) {
            LOG.e("echo-media getMediaInfo error: " + th.getMessage());
        }
        return info;
    }

    // webview
    private XWalkView mXwalkWebView;
    private WebView mSysWebView;
    private final Map<String, Boolean> loadedUrls = new HashMap<>();
    private LinkedList<String> loadFoundVideoUrls = new LinkedList<>();
    private HashMap<String, HashMap<String, String>> loadFoundVideoUrlsHeader = new HashMap<>();
    private final AtomicInteger loadFoundCount = new AtomicInteger(0);

    void loadWebView(String url) {
        if (mSysWebView == null && mXwalkWebView == null) {
            boolean useSystemWebView = Hawk.get(HawkConfig.PARSE_WEBVIEW, true);
            if (!useSystemWebView) {
               XWalkUtils.tryUseXWalk(mContext, new XWalkUtils.XWalkState() {
                  @Override
                   public void success() {
                       initWebView(false);
                       loadUrl(url);
                   }

                   @Override
                   public void fail() {
                       App.showToastShort(mContext, "XWalkView不兼容，已替换为系统自带WebView");
                       initWebView(true);
                       loadUrl(url);
                   }

                    @Override
                    public void ignore() {
                       App.showToastShort(mContext, "XWalkView运行组件未下载，已替换为系统自带WebView");
                       initWebView(true);
                       loadUrl(url);
                }
              });
            } else {
                initWebView(true);
                loadUrl(url);
            }
        } else {
            loadUrl(url);
        }
    }

    void initWebView(boolean useSystemWebView) {
        if (useSystemWebView) {
            mSysWebView = new MyWebView(mContext);
            configWebViewSys(mSysWebView);
        } else {
            mXwalkWebView = new MyXWalkView(mContext);
            configWebViewX5(mXwalkWebView);
        }
    }

    void loadUrl(String url) {
        if(!isAdded())return;
        requireActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (mXwalkWebView != null) {
                    mXwalkWebView.stopLoading();
                    if(webUserAgent != null) {
                        mXwalkWebView.getSettings().setUserAgentString(webUserAgent);
                    }
  //                  mXwalkWebView.clearCache(true);
                    if(webHeaderMap != null){
                        mXwalkWebView.loadUrl(url,webHeaderMap);
                    }else {
                        mXwalkWebView.loadUrl(url);
                    }
                }
                if (mSysWebView != null) {
                    mSysWebView.stopLoading();
                    if(webUserAgent != null) {
                        mSysWebView.getSettings().setUserAgentString(webUserAgent);
                    }
     //               mSysWebView.clearCache(true);
                    if(webHeaderMap != null){
                        mSysWebView.loadUrl(url,webHeaderMap);
                    }else {
                        mSysWebView.loadUrl(url);
                    }
                }
            }
        });
    }

    void stopLoadWebView(boolean destroy) {
        if (mActivity == null) return;
        if(!isAdded())return;
        requireActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {

                if (mXwalkWebView != null) {
                    mXwalkWebView.stopLoading();
                    mXwalkWebView.loadUrl("about:blank");
                    if (destroy) {
                        mXwalkWebView.clearCache(true);
                        mXwalkWebView.removeAllViews();
                        mXwalkWebView.onDestroy();
                        mXwalkWebView = null;
                    }
                }
                if (mSysWebView != null) {
                    mSysWebView.stopLoading();
                    mSysWebView.loadUrl("about:blank");
                    if (destroy) {
                        mSysWebView.clearCache(true);
                        mSysWebView.removeAllViews();
                        mSysWebView.destroy();
                        mSysWebView = null;
                    }
                }
            }
        });
    }

    boolean checkVideoFormat(String url) {
        try{
            if (url.contains("url=http") || url.contains(".html")) {
                return false;
            }
            if (sourceBean.getType() == 3) {
                Spider sp = ApiConfig.get().getCSP(sourceBean);
                if (sp != null && sp.manualVideoCheck()){
                    return sp.isVideoFormat(url);
                }
            }
            return VideoParseRuler.checkIsVideoForParse(webUrl, url);
        }catch (Exception e){
            return false;
        }
    }

    class MyWebView extends WebView {
        public MyWebView(@NonNull Context context) {
            super(context);
        }

        @Override
        public void setOverScrollMode(int mode) {
            super.setOverScrollMode(mode);
            if (mContext instanceof Activity)
                AutoSize.autoConvertDensityOfCustomAdapt((Activity) mContext, PlayFragment.this);
        }

        @Override
        public boolean dispatchKeyEvent(KeyEvent event) {
            return false;
        }
    }

    class MyXWalkView extends XWalkView {
        public MyXWalkView(Context context) {
            super(context);
        }

        @Override
        public void setOverScrollMode(int mode) {
            super.setOverScrollMode(mode);
            if (mContext instanceof Activity)
                AutoSize.autoConvertDensityOfCustomAdapt((Activity) mContext, PlayFragment.this);
        }

        @Override
        public boolean dispatchKeyEvent(KeyEvent event) {
            return false;
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void configWebViewSys(WebView webView) {
        if (webView == null) {
            return;
        }
        ViewGroup.LayoutParams layoutParams = Hawk.get(HawkConfig.DEBUG_OPEN, false)
                ? new ViewGroup.LayoutParams(800, 400) :
                new ViewGroup.LayoutParams(1, 1);
        webView.setFocusable(false);
        webView.setFocusableInTouchMode(false);
        webView.clearFocus();
        webView.setOverScrollMode(View.OVER_SCROLL_ALWAYS);
        if(!isAdded())return;
        requireActivity().addContentView(webView, layoutParams);
        /* 添加webView配置 */
        final WebSettings settings = webView.getSettings();
        settings.setNeedInitialFocus(false);
        settings.setAllowContentAccess(true);
        settings.setAllowFileAccess(true);
        settings.setAllowUniversalAccessFromFileURLs(true);
        settings.setAllowFileAccessFromFileURLs(true);
        settings.setDatabaseEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setJavaScriptEnabled(true);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            settings.setMediaPlaybackRequiresUserGesture(false);
        }
        if (Hawk.get(HawkConfig.DEBUG_OPEN, false)) {
            settings.setBlockNetworkImage(false);
        } else {
            settings.setBlockNetworkImage(true);
        }
        settings.setUseWideViewPort(true);
        settings.setDomStorageEnabled(true);
        settings.setJavaScriptCanOpenWindowsAutomatically(true);
        settings.setSupportMultipleWindows(false);
        settings.setLoadWithOverviewMode(true);
        settings.setBuiltInZoomControls(true);
        settings.setSupportZoom(false);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            settings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        }
//        settings.setCacheMode(WebSettings.LOAD_NO_CACHE);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        /* 添加webView配置 */
        //设置编码
        settings.setDefaultTextEncodingName("utf-8");
        settings.setUserAgentString(webView.getSettings().getUserAgentString());
//         settings.setUserAgentString(ANDROID_UA);

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onConsoleMessage(ConsoleMessage consoleMessage) {
                return false;
            }

            @Override
            public boolean onJsAlert(WebView view, String url, String message, JsResult result) {
                return true;
            }

            @Override
            public boolean onJsConfirm(WebView view, String url, String message, JsResult result) {
                return true;
            }

            @Override
            public boolean onJsPrompt(WebView view, String url, String message, String defaultValue, JsPromptResult result) {
                return true;
            }
        });
        SysWebClient mSysWebClient = new SysWebClient();
        webView.setWebViewClient(mSysWebClient);
        webView.setBackgroundColor(Color.BLACK);
    }

    private class SysWebClient extends WebViewClient {

        @SuppressLint("WebViewClientOnReceivedSslError")
        @Override
        public void onReceivedSslError(WebView webView, SslErrorHandler sslErrorHandler, SslError sslError) {
            sslErrorHandler.proceed();
        }

        @Override
        public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
            return false;
        }

        @Override
        public boolean shouldOverrideUrlLoading(WebView view, String url) {
            return false;
        }

        @Override
        public void onPageStarted(WebView view, String url, Bitmap favicon) {
            super.onPageStarted( view,  url, favicon);
        }

        @Override
        public void onPageFinished(WebView view, String url) {
            super.onPageFinished(view, url);
            LOG.i("echo-onPageFinished url:" + url);
            if(!url.equals("about:blank")){
                mController.evaluateScript(sourceBean,url,view,null);
            }
        }

        WebResourceResponse checkIsVideo(String url, HashMap<String, String> headers) {
            if (url.endsWith("/favicon.ico")) {
                if (url.startsWith("http://127.0.0.1")) {
                    return new WebResourceResponse("image/x-icon", "UTF-8", null);
                }
                return null;
            }

            boolean isFilter = VideoParseRuler.isFilter(webUrl, url);
            if (isFilter) {
                LOG.i( "shouldInterceptLoadRequest filter:" + url);
                return null;
            }

            boolean ad;
            if (!loadedUrls.containsKey(url)) {
                ad = AdBlocker.isAd(url);
                loadedUrls.put(url, ad);
            } else {
                ad = Boolean.TRUE.equals(loadedUrls.get(url));
            }

            if (!ad) {
                if (checkVideoFormat(url)) {
                    loadFoundVideoUrls.add(url);
                    loadFoundVideoUrlsHeader.put(url, headers);
                    LOG.i("echo-loadFoundVideoUrl:" + url );
                    if (loadFoundCount.incrementAndGet() == 1) {
                        stopLoadWebView(false);
                        SuperParse.stopJsonJx();
                        url = loadFoundVideoUrls.poll();
                        mHandler.removeMessages(100);
                        String cookie = CookieManager.getInstance().getCookie(url);
                        if(!TextUtils.isEmpty(cookie))headers.put("Cookie", " " + cookie);//携带cookie
                        playUrl(url, headers);
                    }
                }
            }

            return ad || loadFoundCount.get() > 0 ?
                    AdBlocker.createEmptyResource() :
                    null;
        }

        @Nullable
        @Override
        public WebResourceResponse shouldInterceptRequest(WebView view, String url) {
//            WebResourceResponse response = checkIsVideo(url, new HashMap<>());
            return null;
        }

        @Nullable
        @Override
        @TargetApi(Build.VERSION_CODES.LOLLIPOP)
        public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
            String url = request.getUrl().toString();
            LOG.i("echo-shouldInterceptRequest url:" + url);
            HashMap<String, String> webHeaders = new HashMap<>();
            Map<String, String> hds = request.getRequestHeaders();
            if (hds != null && hds.keySet().size() > 0) {
                for (String k : hds.keySet()) {
                    if (k.equalsIgnoreCase("user-agent")
                            || k.equalsIgnoreCase("referer")
                            || k.equalsIgnoreCase("origin")) {
                        webHeaders.put(k," " + hds.get(k));
                    }
                }
            }
            return checkIsVideo(url, webHeaders);
        }

        @Override
        public void onLoadResource(WebView webView, String url) {
            super.onLoadResource(webView, url);
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void configWebViewX5(XWalkView webView) {
        if (webView == null) {
            return;
        }
        ViewGroup.LayoutParams layoutParams = Hawk.get(HawkConfig.DEBUG_OPEN, false)
                ? new ViewGroup.LayoutParams(800, 400) :
                new ViewGroup.LayoutParams(1, 1);
        webView.setFocusable(false);
        webView.setFocusableInTouchMode(false);
        webView.clearFocus();
        webView.setOverScrollMode(View.OVER_SCROLL_ALWAYS);
        if(!isAdded())return;
        requireActivity().addContentView(webView, layoutParams);
        /* 添加webView配置 */
        final XWalkSettings settings = webView.getSettings();
        settings.setAllowContentAccess(true);
        settings.setAllowFileAccess(true);
        settings.setAllowUniversalAccessFromFileURLs(true);
        settings.setAllowFileAccessFromFileURLs(true);
        settings.setDatabaseEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setJavaScriptEnabled(true);

        if (Hawk.get(HawkConfig.DEBUG_OPEN, false)) {
            settings.setBlockNetworkImage(false);
        } else {
            settings.setBlockNetworkImage(true);
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            settings.setMediaPlaybackRequiresUserGesture(false);
        }
        settings.setUseWideViewPort(true);
        settings.setDomStorageEnabled(true);
        settings.setJavaScriptCanOpenWindowsAutomatically(true);
        settings.setSupportMultipleWindows(false);
        settings.setLoadWithOverviewMode(true);
        settings.setBuiltInZoomControls(true);
        settings.setSupportZoom(false);
//        settings.setCacheMode(WebSettings.LOAD_NO_CACHE);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        // settings.setUserAgentString(ANDROID_UA);

        webView.setBackgroundColor(Color.BLACK);
        webView.setUIClient(new XWalkUIClient(webView) {
            @Override
            public boolean onConsoleMessage(XWalkView view, String message, int lineNumber, String sourceId, ConsoleMessageType messageType) {
                return false;
            }

            @Override
            public boolean onJsAlert(XWalkView view, String url, String message, XWalkJavascriptResult result) {
                return true;
            }

            @Override
            public boolean onJsConfirm(XWalkView view, String url, String message, XWalkJavascriptResult result) {
                return true;
            }

            @Override
            public boolean onJsPrompt(XWalkView view, String url, String message, String defaultValue, XWalkJavascriptResult result) {
                return true;
            }
        });
        XWalkWebClient mX5WebClient = new XWalkWebClient(webView);
        webView.setResourceClient(mX5WebClient);
    }

    private class XWalkWebClient extends XWalkResourceClient {
        public XWalkWebClient(XWalkView view) {
            super(view);
        }

        @Override
        public void onDocumentLoadedInFrame(XWalkView view, long frameId) {
            super.onDocumentLoadedInFrame(view, frameId);
        }

        @Override
        public void onLoadStarted(XWalkView view, String url) {
            super.onLoadStarted(view, url);
        }

        @Override
        public void onLoadFinished(XWalkView view, String url) {
            super.onLoadFinished(view, url);
            LOG.i("echo-onLoadFinished url:" + url);
            if(!url.equals("about:blank")){
                mController.evaluateScript(sourceBean,url,null,view);
            }
        }

        @Override
        public void onProgressChanged(XWalkView view, int progressInPercent) {
            super.onProgressChanged(view, progressInPercent);
        }

        @Override
        public XWalkWebResourceResponse shouldInterceptLoadRequest(XWalkView view, XWalkWebResourceRequest request) {
            String url = request.getUrl().toString();
            LOG.i("echo-shouldInterceptLoadRequest url:" + url);
            // suppress favicon requests as we don't display them anywhere
            if (url.endsWith("/favicon.ico")) {
                if (url.startsWith("http://127.0.0.1")) {
                    return createXWalkWebResourceResponse("image/x-icon", "UTF-8", null);
                }
                return null;
            }

            boolean isFilter = VideoParseRuler.isFilter(webUrl, url);
            if (isFilter) {
                LOG.i( "shouldInterceptLoadRequest filter:" + url);
                return null;
            }

            boolean ad;
            if (!loadedUrls.containsKey(url)) {
                ad = AdBlocker.isAd(url);
                loadedUrls.put(url, ad);
            } else {
                ad = Boolean.TRUE.equals(loadedUrls.get(url));
            }
            if (!ad ) {

                if (checkVideoFormat(url)) {
                    HashMap<String, String> webHeaders = new HashMap<>();
                    Map<String, String> hds = request.getRequestHeaders();
                    if (hds != null && hds.keySet().size() > 0) {
                        for (String k : hds.keySet()) {
                            if (k.equalsIgnoreCase("user-agent")
                                    || k.equalsIgnoreCase("referer")
                                    || k.equalsIgnoreCase("origin")) {
                                webHeaders.put(k," " + hds.get(k));
                            }
                        }
                    }
                    loadFoundVideoUrls.add(url);
                    loadFoundVideoUrlsHeader.put(url, webHeaders);
                    LOG.i("echo-loadFoundVideoUrl:" + url );
                    if (loadFoundCount.incrementAndGet() == 1) {
                        stopLoadWebView(false);
                        SuperParse.stopJsonJx();
                        mHandler.removeMessages(100);
                        url = loadFoundVideoUrls.poll();
                        String cookie = CookieManager.getInstance().getCookie(url);
                        if(!TextUtils.isEmpty(cookie))webHeaders.put("Cookie", " " + cookie);//携带cookie
                        playUrl(url, webHeaders);
                    }
                }
            }
            return ad || loadFoundCount.get() > 0 ?
                    createXWalkWebResourceResponse("text/plain", "utf-8", new ByteArrayInputStream("".getBytes())) :
                    null;
        }

        @Override
        public boolean shouldOverrideUrlLoading(XWalkView view, String s) {
            return false;
        }

        @Override
        public void onReceivedSslError(XWalkView view, ValueCallback<Boolean> callback, SslError error) {
            callback.onReceiveValue(true);
        }
    }

    public void ClearOtherCache() {    //xuameng清空荐片迅雷缓存
        mController.stopOther();
        String CachePath = FileUtils.getCachePath();     //xuameng 清空缓存
        File CachePathDir = new File(CachePath); 
        new Thread(() -> {
        try {
            if(CachePathDir.exists())FileUtils.cleanDirectory(CachePathDir);
        } catch (Exception e) {
              e.printStackTrace();
        }
        }).start();
    }

    // xuameng 字幕颜色类中添加颜色数组
    private int[] subtitleColors = {
        0xFFFFFFFF, // 白色
        0xFF02F8E1, // 青色
        0xFFFFD700, // 黄色
        0xFFFF69B4, // 亮粉色（调亮点）
        0xFF00FF7F, // 亮绿色
        0xFF4169E1, // 亮蓝色
        0xFFFF4500, // 橙红色（调亮的橙红色）
        0xFFDA70D6, // 亮紫色
        0xFF00CED1, // 亮青色
        0xFFEE82EE  // 亮紫色
    };

    public void updateVisualizerSize(boolean isFullScreen) {  //xuameng 音柱全屏与小窗口时大小变化
        if (mController.customVisualizer == null) return;
            FrameLayout.LayoutParams params =
                (FrameLayout.LayoutParams) mController.customVisualizer.getLayoutParams();

            if (isFullScreen) {
            // 全屏：正常尺寸
                params.width = AutoSizeUtils.mm2px(mContext, 800);
                params.height = AutoSizeUtils.mm2px(mContext, 150);
            } else {
                // 小窗口：缩小一倍
                params.width = AutoSizeUtils.mm2px(mContext, 400);
                params.height = AutoSizeUtils.mm2px(mContext, 75);
            } 

        mController.customVisualizer.setLayoutParams(params);
    }

    public void updateMusicLogoSize(boolean isFullScreen) {  //xuameng 音乐图标全屏与小窗口时大小变化
        if (mController.iv_circle_bg == null) return;
            FrameLayout.LayoutParams params =
                (FrameLayout.LayoutParams) mController.iv_circle_bg.getLayoutParams();

            if (isFullScreen) {
            // 全屏：正常尺寸
                params.width = AutoSizeUtils.mm2px(mContext, 100);
                params.height = AutoSizeUtils.mm2px(mContext, 100);
            } else {
                // 小窗口：缩小一倍
                params.width = AutoSizeUtils.mm2px(mContext, 50);
                params.height = AutoSizeUtils.mm2px(mContext, 50);
            } 

        mController.iv_circle_bg.setLayoutParams(params);
    }

    private void loadLrcFromUrl(String lrcUrl) {        //xuameng LRC歌词从URL加载
        // xuameng将端口替换为9978
        lrcUrl = lrcUrl.replaceFirst("(?i)^(https?://[^/?#]*):[0-9]+(?=[/?#]|$)", "$1:9978");

        OkGo.<String>get(lrcUrl)
            .tag("lrc_load")
            .execute(new AbsCallback<String>() {
                @Override
                public void onSuccess(Response<String> response) {
                    String lrcText = response.body();
                    if (!TextUtils.isEmpty(lrcText) && lrcText.length() > 10) {
                        // 切换到主线程更新 UI
                        requireActivity().runOnUiThread(() -> {
                            mController.setLrcContent(lrcText);
                            mController.mLrcView.setVisibility(View.VISIBLE);
                        });
                    } else {
                        // 歌词内容为空，隐藏歌词视图
                            requireActivity().runOnUiThread(() -> {
                            mController.mLrcView.setVisibility(View.GONE);
                        });
                    }
                }

                @Override
                public void onError(Response<String> response) {
                    super.onError(response);
                    // 加载失败，隐藏歌词视图
                    requireActivity().runOnUiThread(() -> {
                        mController.mLrcView.setVisibility(View.GONE);
                    });
                }

                @Override
                public String convertResponse(okhttp3.Response response) throws Throwable {
                    return response.body().string();
                }
            });
    }

}
