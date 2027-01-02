package xyz.doikki.videoplayer.exo;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.net.TrafficStats;
import android.net.Uri;   //xuameng EXO外挂字幕
import android.os.Handler;   //xuameng EXO外挂字幕主动选中重试
import android.os.Looper;   //xuameng EXO外挂字幕主动选中重试
import android.os.SystemClock;   //xuameng播放详情：实测帧率采样
import android.text.TextUtils;   //xuameng EXO外挂字幕
import android.util.Log;
import android.view.Surface;
import android.view.SurfaceHolder;
import androidx.annotation.NonNull;

import android.media.MediaFormat;   //xuameng播放详情：逐帧渲染回调
import android.media.AudioManager;  //xuameng播放详情：读取设备音频输出缓冲
import androidx.media3.common.Format;   //xuameng播放详情
import androidx.media3.exoplayer.DecoderReuseEvaluation;   //xuameng播放详情
import androidx.media3.exoplayer.DecoderCounters;   //xuameng播放详情：视频解码器计数(queued/rendered/skipped)
import androidx.media3.exoplayer.video.VideoFrameMetadataListener;   //xuameng播放详情：逐帧渲染回调
import androidx.media3.exoplayer.analytics.AnalyticsListener;   //xuameng播放详情
import androidx.media3.common.C;   //xuameng EXO外挂字幕
import androidx.media3.common.MimeTypes;   //xuameng EXO外挂字幕格式
import androidx.media3.common.PlaybackException;
import androidx.media3.common.PlaybackParameters;
import androidx.media3.common.Player;
import androidx.media3.common.TrackGroup;
import androidx.media3.common.TrackSelectionOverride;   //xuameng EXO外挂字幕主动选中
import androidx.media3.common.TrackSelectionParameters;   //xuameng EXO外挂字幕：禁用其余字幕轨组，避免外挂与内置同时显示
import androidx.media3.common.Tracks;
import androidx.media3.common.VideoSize;
import androidx.media3.exoplayer.DefaultLoadControl;
import androidx.media3.exoplayer.RenderersFactory;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.LoadControl;
import androidx.media3.exoplayer.source.MediaSource;
import androidx.media3.exoplayer.source.TrackGroupArray;
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector;
import androidx.media3.exoplayer.trackselection.MappingTrackSelector;
import androidx.media3.exoplayer.trackselection.TrackSelectionArray;
import androidx.media3.exoplayer.DefaultRenderersFactory;
import androidx.media3.ui.PlayerView;
import androidx.media3.ui.SubtitleView;   //xuameng用于显示字幕
import androidx.media3.common.text.Cue;   //xuameng用于显示字幕
import androidx.media3.ui.CaptionStyleCompat;
import android.graphics.Color;    //xuameng用于显示字幕
import android.graphics.Bitmap;   //xuameng位图(PGS)字幕染色
import android.graphics.Canvas;   //xuameng位图(PGS)字幕染色
import android.graphics.Paint;    //xuameng位图(PGS)字幕染色
import android.graphics.ColorMatrix;   //xuameng位图(PGS)字幕染色(按亮度调制,保留描边)
import android.graphics.ColorMatrixColorFilter;   //xuameng位图(PGS)字幕染色(按亮度调制,保留描边)
import com.github.tvbox.osc.util.HawkConfig;  //xuameng EXO解码
import com.orhanobut.hawk.Hawk; //xuameng EXO解码
import com.github.tvbox.osc.util.AudioTrackMemory;  //xuameng记忆选择音轨
import com.github.tvbox.osc.util.SubtitleHelper;  //xuameng字幕颜色
import com.github.tvbox.osc.base.App;  //xuameng 提示消息

import android.util.Log; //xuameng音乐播放动画

import java.io.File;   //xuameng EXO外挂字幕
import java.util.List;   //xuameng用于显示字幕
import java.util.Collections;   //xuameng EXO外挂字幕：禁用其余字幕轨组
import java.util.Locale;   //xuameng播放详情
import java.util.Map;
import java.util.ArrayList; //xuameng 用于PGS 等位图字幕缩放

import xyz.doikki.videoplayer.player.AbstractPlayer;
import xyz.doikki.videoplayer.util.PlayerUtils;

import io.github.anilbeesetti.nextlib.media3ext.ffdecoder.DecoderManager;  //xuameng 运行时动态切换软硬解
import io.github.anilbeesetti.nextlib.media3ext.ffdecoder.DecoderMode;  //xuameng 运行时动态切换软硬解

public class ExoMediaPlayer extends AbstractPlayer implements Player.Listener {

    protected Context mAppContext;
    protected ExoPlayer mMediaPlayer;
    protected MediaSource mMediaSource;
    protected ExoMediaSourceHelper mMediaSourceHelper;
    protected ExoTrackNameProvider trackNameProvider;
    protected TrackSelectionArray mTrackSelections;
    private PlaybackParameters mSpeedPlaybackParameters;
    private boolean mIsPreparing;

    private LoadControl mLoadControl;
    private RenderersFactory mRenderersFactory;
    private DefaultTrackSelector mTrackSelector;
    private DecoderManager mDecoderManager;   //xuameng 运行时动态切换软硬解（仅软解时非空）
    private static volatile DecoderManager sCurrentDecoderManager;   //xuameng 供控制器跨层获取当前软解管理器
    private static volatile ExoMediaPlayer sCurrentPlayer;   //xuameng 供控制器跨层在切换解码瞬间刷新播放详情
    private static AudioTrackMemory memory;    //xuameng记忆选择音轨
    private Uri mExternalSubtitleUri;   //xuameng EXO外挂字幕
    private String mExternalSubtitleMime;   //xuameng EXO外挂字幕格式
    private boolean mPendingExternalSubtitleSelect = false;   //xuameng 外挂字幕重建后待主动选中
    private int mExternalSubtitleSelectRetry = 0;   //xuameng 外挂字幕主动选中已重试次数（轨道是异步加载的）
    private int mExternalSubtitleTextGroupBaseline = -1;   //xuameng “不含外挂轨”的文本轨组数基线（重建后外挂侧载轨就绪会让该组数增加）
    private TrackGroup mExternalSubtitleTrackGroup;   //xuameng 外挂轨所在的轨道组，切回内置字幕时用它把外挂组禁掉
    private final Handler mExternalSubtitleHandler = new Handler(Looper.getMainLooper());   //xuameng 外挂字幕主动选中重试
    private final Runnable mExternalSubtitleSelectTask = new Runnable() {
        @Override
        public void run() {
            if (!mPendingExternalSubtitleSelect) return;
            if (selectExternalSubtitleTrack()) {
                mPendingExternalSubtitleSelect = false;
                mExternalSubtitleSelectRetry = 0;
                return;
            }
            if (mExternalSubtitleSelectRetry < MAX_EXTERNAL_SUBTITLE_SELECT_RETRY) {
                mExternalSubtitleSelectRetry++;
                mExternalSubtitleHandler.postDelayed(this, EXTERNAL_SUBTITLE_SELECT_RETRY_DELAY_MS);
            }
        }
    };
	private SubtitleView mExoSubtitleView; // 用于显示ExoPlayer内置字幕
	private boolean mSubtitleColorOverride = false; //xuameng EXO内置字幕是否按用户选色覆盖(SSA/ASS文本、PGS位图)
	private int mSubtitleColor = Color.WHITE;       //xuameng 覆盖使用的颜色

    private int errorCode = -100;
    private String mLastUri;   //xuameng 上次播放地址
    private Map<String, String> mLastHeaders;  //xuameng 上次头部
    private int mRetryCount = 0; // xuameng当前重试次数
    private static final int MAX_RETRY_COUNT = 3; // xuameng最大重试次数
    private static final int MAX_EXTERNAL_SUBTITLE_SELECT_RETRY = 8;   //xuameng EXO外挂字幕主动选中最多重试8次
    private static final long EXTERNAL_SUBTITLE_SELECT_RETRY_DELAY_MS = 500;   //xuameng EXO外挂字幕主动选中重试间隔

    public ExoMediaPlayer(Context context) {
        mAppContext = context.getApplicationContext();
        mMediaSourceHelper = ExoMediaSourceHelper.getInstance(context);
    }

    @Override
    public void initPlayer() {
        // xuameng释放旧实例
        if (mMediaPlayer != null) {
            releaseDecoderManager();   //xuameng 先解绑动态解码管理器
            mMediaPlayer.removeAnalyticsListener(mInfoCollector);   //xuameng播放详情
            mMediaPlayer.removeListener(this);
            mMediaPlayer.release();
        }
        mInfoAttached = false;      //xuameng播放详情：新实例要重新挂载采集器
        mInfoCollector.reset();     //xuameng播放详情

        // xuameng渲染器配置  自动exoDecode=true为软解  false为硬解  手动exoSelect 0为没记录 1为硬解 2为软解。exoSelect优先
        boolean exoDecode = Hawk.get(HawkConfig.EXO_PLAYER_DECODE, false);
        int exoSelect = Hawk.get(HawkConfig.EXO_PLAY_SELECTCODE, 0);

        // ExoPlayer 解码模式选择逻辑
        boolean useSoftDecode;

        if (exoSelect > 0) {
            // 手动选择模式
            useSoftDecode = (exoSelect == 2); // 1=硬解，2=软解
        } else {
            // 自动模式：由 exoDecode 决定
            useSoftDecode = exoDecode;
        }

        // 构建 RendererFactory
        if (useSoftDecode) {
            // 软解场景 TvRenderersFactory 是自定义的 NextRenderersFactory
            // xuameng 软解时挂载 DecoderManager，用于播放中动态切换音视频软硬解
            // xuameng 初始模式取持久化记录，避免重进播放器总是回到自动
            DecoderMode initVideoMode = loadDecoderMode(HawkConfig.EXO_VIDEO_DECODER_MODE);
            DecoderMode initAudioMode = loadDecoderMode(HawkConfig.EXO_AUDIO_DECODER_MODE);
            mDecoderManager = new DecoderManager(initVideoMode, initAudioMode);
            mRenderersFactory = new TvRenderersFactory(mAppContext)
                    .setDecoderManager(mDecoderManager);
        } else {
            // 硬解场景不使用 DecoderManager
            mDecoderManager = null;
            // 硬解场景 DefaultRenderersFactory 加 ffmpeg扩展
            // xuameng 扩展渲染器模式取持久化记录：prefer=扩展软解，off=纯硬解；未存时沿用原 PREFER
            mRenderersFactory = new DefaultRenderersFactory(mAppContext)
                    .setEnableDecoderFallback(true)
                    .setExtensionRendererMode(
                            isHardExtensionPrefer()
                                    ? DefaultRenderersFactory.EXTENSION_RENDERER_MODE_PREFER
                                    : DefaultRenderersFactory.EXTENSION_RENDERER_MODE_OFF
                    );
        }

        // xuameng 字幕链随解码方式走：软解交给 nextlib（libass/FFmpeg），硬解全部用 Media3 官方逻辑
        mMediaSourceHelper.setNextlibSubtitleEnabled(useSoftDecode);

        // xuameng轨道选择器配置
        mTrackSelector = new DefaultTrackSelector(mAppContext);

        //xuameng加载策略控制  
        mLoadControl = new DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                    DefaultLoadControl.DEFAULT_MIN_BUFFER_MS,
                    DefaultLoadControl.DEFAULT_MAX_BUFFER_MS,
                    DefaultLoadControl.DEFAULT_BUFFER_FOR_PLAYBACK_MS,
                    DefaultLoadControl.DEFAULT_BUFFER_FOR_PLAYBACK_AFTER_REBUFFER_MS)
            .setBackBuffer(0, false)
            .build();

        mTrackSelector.setParameters(mTrackSelector.getParameters().buildUpon()
            .setPreferredTextLanguages("zh", "chi", "zh-CN", "zh-TW", "en")      // 设置首选字幕语言为中文
            .setPreferredAudioLanguages("zh", "chi", "zh-CN", "zh-TW", "en")     // 设置首选音频语言为中文
            .setTunnelingEnabled(false));   //xuameng解决TCL等电视无图像

        mMediaPlayer = new ExoPlayer.Builder(mAppContext)
                .setLoadControl(mLoadControl)
                .setRenderersFactory(mRenderersFactory)
                .setTrackSelector(mTrackSelector).build();

        // xuameng 软解时绑定动态解码管理器，并对外发布供控制器调用
        if (mDecoderManager != null) {
            mDecoderManager.attach(mMediaPlayer);
            sCurrentDecoderManager = mDecoderManager;
        } else {
            sCurrentDecoderManager = null;
        }
        sCurrentPlayer = this;   //xuameng 供控制器在切换解码瞬间清空播放详情

        setOptions();
        mMediaPlayer.addListener(this);
        attachInfoCollector();      //xuameng播放详情
    }

    public DefaultTrackSelector getTrackSelector() {
        return mTrackSelector;
    }

    /** xuameng 返回当前软解 ExoPlayer 的 DecoderManager，非软解或未初始化时返回 null */
    public static DecoderManager getCurrentDecoderManager() {
        return sCurrentDecoderManager;
    }

    /** xuameng 读取持久化的解码模式，未存或已失效时回退 AUTO */
    public static DecoderMode loadDecoderMode(String key) {
        try {
            Object value = Hawk.get(key, DecoderMode.AUTO.name());
            return DecoderMode.valueOf(String.valueOf(value));
        } catch (Exception e) {
            return DecoderMode.AUTO;
        }
    }

    /** xuameng 持久化当前选定的解码模式 */
    public static void saveDecoderMode(String key, DecoderMode mode) {
        Hawk.put(key, (mode == null ? DecoderMode.AUTO : mode).name());
    }

    /** xuameng 硬解场景扩展渲染器模式：纯硬解（不加载 FFmpeg 扩展渲染器） */
    public static final String EXT_MODE_OFF = "off";
    /** xuameng 硬解场景扩展渲染器模式：扩展软解（FFmpeg 扩展渲染器优先） */
    public static final String EXT_MODE_PREFER = "prefer";

    /** xuameng 硬解场景当前是否使用扩展软解（PREFER），未存时沿用原默认 PREFER */
    public static boolean isHardExtensionPrefer() {
        try {
            Object value = Hawk.get(HawkConfig.EXO_HARD_RENDERER_MODE, EXT_MODE_PREFER);
            return EXT_MODE_PREFER.equals(String.valueOf(value));
        } catch (Exception e) {
            return true;
        }
    }

    /** xuameng 持久化硬解场景的扩展渲染器模式（true=软解 PREFER，false=硬解 OFF） */
    public static void saveHardExtensionPrefer(boolean prefer) {
        Hawk.put(HawkConfig.EXO_HARD_RENDERER_MODE, prefer ? EXT_MODE_PREFER : EXT_MODE_OFF);
    }

    @Override
    public void setDataSource(String path, Map<String, String> headers) {
        if (mLastUri != null && !mLastUri.equals(path)) {
            // xuameng 换集/换源：上一集选的外挂字幕跟着走没有意义，这里清掉（同地址重试则保留）
            mExternalSubtitleUri = null;
            mExternalSubtitleMime = null;
            mExternalSubtitleTextGroupBaseline = -1;
            cancelExternalSubtitleSelect();
            mMediaSourceHelper.clearExternalSubtitle();
        }
        mLastUri = path;   //xuameng 记录上次播放地址
        mLastHeaders = headers;  //xuameng 记录上次头部
        mMediaSource = mMediaSourceHelper.getMediaSource(path, headers, false, errorCode);
    }

    @Override
    public void setDataSource(AssetFileDescriptor fd) {
        //no support
    }

    // ===== xuameng EXO外挂字幕：挂在播放条目上，软解ASS/SSA由libass渲染，其余走各自原生链 =====

    /** xuameng 外挂字幕格式推断，返回 null 表示两套字幕链都不支持的格式（如裸PGS/VobSub图形字幕） */
    public static String guessExternalSubtitleMime(String path) {
        if (TextUtils.isEmpty(path)) return null;
        String lower = path.toLowerCase();
        int hash = lower.indexOf('#');   // xuameng 无扩展名的字幕接口地址是以 #文件名.ass 这种形式补上扩展名的
        if (hash >= 0 && hash + 1 < lower.length()) {
            int paramsInHash = lower.indexOf('?', hash);
            String hashName = paramsInHash >= 0 ? lower.substring(hash + 1, paramsInHash) : lower.substring(hash + 1);
            String byHash = mimeByExtension(hashName);
            if (byHash != null) return byHash;   //xuameng # 后面这段才是真正的字幕文件名
        }
        int query = lower.indexOf('?');   // xuameng 去掉URL参数再按扩展名判断
        if (query >= 0) lower = lower.substring(0, query);
        return mimeByExtension(lower);
    }

    /** xuameng 按扩展名判字幕格式，返回 null 表示两套字幕链都不支持（如裸PGS/VobSub图形字幕） */
    private static String mimeByExtension(String lower) {
        if (lower.endsWith(".ass") || lower.endsWith(".ssa")) return MimeTypes.TEXT_SSA;
        if (lower.endsWith(".srt")) return MimeTypes.APPLICATION_SUBRIP;
        if (lower.endsWith(".vtt") || lower.endsWith(".webvtt")) return MimeTypes.TEXT_VTT;
        if (lower.endsWith(".ttml") || lower.endsWith(".dfxp")) return MimeTypes.APPLICATION_TTML;
        return null;
    }

    /** xuameng 播放中切换外挂字幕：外挂字幕绑在播放条目上，需按当前进度重建媒体源 */
    public void setExternalSubtitle(String path) {
        if (mMediaPlayer == null || TextUtils.isEmpty(mLastUri)) return;
        String mime = guessExternalSubtitleMime(path);
        if (mime == null) {
            Log.w("EXOPLAYER", "external subtitle format not supported: " + path);
            return;
        }
        Uri uri = path.startsWith("http://") || path.startsWith("https://")
                ? Uri.parse(path)
                : Uri.fromFile(new File(path));
        mExternalSubtitleUri = uri;
        mExternalSubtitleMime = mime;
        mMediaSourceHelper.setExternalSubtitle(uri, mime);
        mPendingExternalSubtitleSelect = true;   //xuameng 重建完成后把这条新轨主动选中
        recordExternalSubtitleTextGroupBaseline();   //xuameng 记录重建前的文本轨组数，外挂侧载轨就绪后组数会增加
        rebuildMediaSource("setExternalSubtitle");
        scheduleExternalSubtitleSelect();   //xuameng 轨道异步加载，重建后要延时补选，否则“挂上了却不出字”
    }

    /** xuameng 清除外挂字幕（换集/彻底不用时调用），没有外挂字幕时不做无谓重建 */
    public void clearExternalSubtitle() {
        if (mExternalSubtitleUri == null && mExternalSubtitleMime == null) return;
        mExternalSubtitleUri = null;
        mExternalSubtitleMime = null;
        mExternalSubtitleTrackGroup = null;
        mExternalSubtitleTextGroupBaseline = -1;
        cancelExternalSubtitleSelect();
        mMediaSourceHelper.clearExternalSubtitle();
        rebuildMediaSource("clearExternalSubtitle");
    }

    /** xuameng 切回内置字幕：外挂字幕配置继续留在播放条目上，这条外挂轨就一直留在内置字幕列表里方便随时切回；
     *  这里只取消它的自动选中，否则刚切到内置又会被重新选回外挂 */
    public void keepExternalSubtitleButDeselect() {
        cancelExternalSubtitleSelect();
        if (mMediaPlayer != null) {
            // xuameng 先清掉外挂字幕写进去的整份覆盖，再把外挂轨所在的那一组单独禁掉：
            // 只清不禁止的话，外挂轨带着中文标记会被默认策略重新选回来，就又和内置字幕同时显示了
            TrackSelectionParameters.Builder builder = mMediaPlayer.getTrackSelectionParameters().buildUpon()
                    .clearOverrides();
            if (mExternalSubtitleTrackGroup != null) {
                try {
                    // xuameng 空列表表示该轨组不选任何一条轨；
                    // TrackSelectionParameters.Builder 只有 addOverride，没有 setOverride，故用 TrackSelectionOverride 包一层
                    builder.addOverride(new TrackSelectionOverride(mExternalSubtitleTrackGroup, Collections.<Integer>emptyList()));
                } catch (Throwable ignored) {
                }
            }
            mMediaPlayer.setTrackSelectionParameters(builder.build());
        }
    }

    /** xuameng 记录当前播放里“不含外挂轨”的文本轨组数：重建后外挂侧载轨加载完成会让文本轨组数增加，
     *  凭这个能区分“外挂轨已就绪”和“当前只有内嵌轨”，避免外挂还没到就把内嵌轨当成它选掉 */
    private void recordExternalSubtitleTextGroupBaseline() {
        MappingTrackSelector.MappedTrackInfo mappedInfo =
                mTrackSelector == null ? null : mTrackSelector.getCurrentMappedTrackInfo();
        if (mappedInfo == null) {
            mExternalSubtitleTextGroupBaseline = -1;
            return;
        }
        int count = 0;
        for (int r = 0; r < mappedInfo.getRendererCount(); r++) {
            if (mappedInfo.getRendererType(r) != C.TRACK_TYPE_TEXT) continue;
            TrackGroupArray groups = mappedInfo.getTrackGroups(r);
            if (groups == null) continue;
            for (int g = 0; g < groups.length; g++) {
                TrackGroup group = groups.get(g);
                if (group == null || group.length <= 0) continue;
                boolean external = false;
                for (int t = 0; t < group.length; t++) {
                    Format format = group.getFormat(t);
                    if (format != null && ExoMediaSourceHelper.EXTERNAL_SUBTITLE_ID.equals(format.id)) {
                        external = true;
                        break;
                    }
                }
                if (!external) count++;
            }
        }
        mExternalSubtitleTextGroupBaseline = count;
    }

    /** xuameng 按当前进度重建媒体源，外挂字幕变更后调用 */
    private void rebuildMediaSource(String reason) {
        if (mMediaPlayer == null || TextUtils.isEmpty(mLastUri)) return;
        long position = mMediaPlayer.getCurrentPosition();
        boolean playWhenReady = mMediaPlayer.getPlayWhenReady();
        mMediaSource = mMediaSourceHelper.getMediaSource(mLastUri, mLastHeaders, false, errorCode);
        mMediaPlayer.setMediaSource(mMediaSource, position > 0 ? position : 0);
        mMediaPlayer.setPlayWhenReady(playWhenReady);
        mMediaPlayer.prepare();
        Log.i("EXOPLAYER", "media source rebuilt: " + reason);
    }

    /** xuameng 外挂字幕重建后主动选中新轨：默认选择策略不自动选未定语言的文本轨，不选就会“挂上了却不出字” */
    private boolean selectExternalSubtitleTrack() {
        if (mTrackSelector == null || mMediaPlayer == null || mExternalSubtitleMime == null) return false;
        MappingTrackSelector.MappedTrackInfo mappedInfo = mTrackSelector.getCurrentMappedTrackInfo();
        if (mappedInfo == null) return false;
        int targetRenderer = C.INDEX_UNSET;
        int targetGroup = C.INDEX_UNSET;
        int targetTrack = 0;
        int lastRenderer = C.INDEX_UNSET;
        int lastGroup = C.INDEX_UNSET;
        int textGroupCount = 0;
        for (int r = 0; r < mappedInfo.getRendererCount(); r++) {
            if (mappedInfo.getRendererType(r) != C.TRACK_TYPE_TEXT) continue;
            TrackGroupArray groups = mappedInfo.getTrackGroups(r);
            if (groups == null) continue;
            for (int g = 0; g < groups.length; g++) {
                TrackGroup group = groups.get(g);
                if (group == null || group.length <= 0) continue;
                textGroupCount++;
                // xuameng 合并播放源时外挂侧载轨追加在末尾，先记住最后一个文本组留着兜底
                lastRenderer = r;
                lastGroup = g;
                for (int t = 0; t < group.length; t++) {
                    Format format = group.getFormat(t);
                    if (format == null) continue;
                    // xuameng 只认外挂轨标识：它一定挂在播放条目的字幕配置上（nextlib 与 Media3 都会把它写进 Format.id）。
                    // 绝不再比对 mime——内嵌 ASS 与外挂 ASS 的 mime 完全一样，从前往后扫会先把内嵌轨抢走，外挂就永远不显示
                    if (ExoMediaSourceHelper.EXTERNAL_SUBTITLE_ID.equals(format.id)) {
                        targetRenderer = r;
                        targetGroup = g;
                        targetTrack = t;
                    }
                }
            }
        }
        if (targetRenderer == C.INDEX_UNSET) {
            // xuameng 找不到外挂标识时，得先确认外挂轨到底加载出来没有：重建后内嵌字幕轨先到，外挂侧载轨要下载解析完才到。
            // 若此时就按末尾兜底，会把内嵌轨先选上并清掉待选标记，外挂轨加载出来后再没人选它——
            // 正是“挂上了却不出字、非要再手动点一次”的原因。文本轨组数没有超过重建前的基线，就继续等
            if (mExternalSubtitleTextGroupBaseline < 0 || textGroupCount <= mExternalSubtitleTextGroupBaseline) {
                return false;
            }
            if (lastRenderer == C.INDEX_UNSET) return false;
            targetRenderer = lastRenderer;
            targetGroup = lastGroup;
            targetTrack = 0;
        }
        TrackGroup target = mappedInfo.getTrackGroups(targetRenderer).get(targetGroup);
        mExternalSubtitleTrackGroup = target;   //xuameng 记下来，切回内置字幕时用它禁用外挂组
        // xuameng 写进播放器自己那份参数：它会被保存下来，媒体源重建或内部刷新后都不会丢；
        // 只写 TrackSelector 那份则只在当前这一轮生效，重建后就失效，这正是之前“挂上了却不出字”的原因
        TrackSelectionParameters.Builder builder = mMediaPlayer.getTrackSelectionParameters().buildUpon()
                .clearOverrides()
                .addOverride(new TrackSelectionOverride(target, targetTrack));
        // xuameng 软解下文本渲染器有两个（FfmpegTextRenderer 管 ASS/PGS 等原生格式、NextTextRenderer 管其余文本），
        // 同一个渲染器一次只选一条轨，但两个渲染器会各选一条，于是外挂轨与内嵌轨会同时显示。
        // 这里把外挂轨之外的文本轨组整组禁掉，保证画面上同一时刻只有一条字幕；切回内置字幕时这批禁用会被清掉
        for (int r = 0; r < mappedInfo.getRendererCount(); r++) {
            if (mappedInfo.getRendererType(r) != C.TRACK_TYPE_TEXT) continue;
            TrackGroupArray groups = mappedInfo.getTrackGroups(r);
            if (groups == null) continue;
            for (int g = 0; g < groups.length; g++) {
                TrackGroup group = groups.get(g);
                if (group == null || group == target) continue;
                try {
                    // xuameng 空列表表示该轨组不选任何一条轨；
                    // TrackSelectionParameters.Builder 只有 addOverride，没有 setOverride，故用 TrackSelectionOverride 包一层
                    builder.addOverride(new TrackSelectionOverride(group, Collections.<Integer>emptyList()));
                } catch (Throwable ignored) {
                    // xuameng 若该 Media3 版本不接受空列表，就退回老行为（可能两份字幕并存），但不崩
                }
            }
        }
        mMediaPlayer.setTrackSelectionParameters(builder.build());
        Log.i("EXOPLAYER", "external subtitle track selected, renderer=" + targetRenderer + " group=" + targetGroup + " track=" + targetTrack);
        return true;
    }

    /** xuameng 重建后安排主动选中：轨道异步加载，立即尝试通常还看不到，延时补选直到选中或超出次数 */
    private void scheduleExternalSubtitleSelect() {
        mExternalSubtitleSelectRetry = 0;
        mExternalSubtitleHandler.removeCallbacks(mExternalSubtitleSelectTask);
        mExternalSubtitleHandler.postDelayed(mExternalSubtitleSelectTask, EXTERNAL_SUBTITLE_SELECT_RETRY_DELAY_MS);
    }

    /** xuameng 取消主动选中（清除外挂字幕、换集换源时调用） */
    private void cancelExternalSubtitleSelect() {
        mPendingExternalSubtitleSelect = false;
        mExternalSubtitleSelectRetry = 0;
        mExternalSubtitleHandler.removeCallbacks(mExternalSubtitleSelectTask);
    }

    @Override
    public void start() {
        if (mMediaPlayer == null)
            return;
        mMediaPlayer.setPlayWhenReady(true);
    }

    @Override
    public void pause() {
        if (mMediaPlayer == null)
            return;
        mMediaPlayer.setPlayWhenReady(false);
    }

    @Override
    public void stop() {
        if (mMediaPlayer == null)
            return;
        mMediaPlayer.stop();
    }

    @Override
    public void prepareAsync() {
        if (mMediaPlayer == null)
            return;
        if (mMediaSource == null) return;
        if (mSpeedPlaybackParameters != null) {
            mMediaPlayer.setPlaybackParameters(mSpeedPlaybackParameters);
        }
        mIsPreparing = true;
        mMediaPlayer.setMediaSource(mMediaSource, getStartPosition());
        markStartPositionApplied();
        mMediaPlayer.prepare();
    }

    @Override
    public void reset() {
        if (mMediaPlayer != null) {
            mMediaPlayer.stop();
            mMediaPlayer.clearMediaItems();
            mMediaPlayer.setVideoSurface(null);
            mIsPreparing = false;
        }
    }

    @Override
    public boolean isPlaying() {
        if (mMediaPlayer == null)
            return false;
        int state = mMediaPlayer.getPlaybackState();
        switch (state) {
            case Player.STATE_BUFFERING:
            case Player.STATE_READY:
                return mMediaPlayer.getPlayWhenReady();
            case Player.STATE_IDLE:
            case Player.STATE_ENDED:
            default:
                return false;
        }
    }

    @Override
    public void seekTo(long time) {
        if (mMediaPlayer == null)
            return;
        mMediaPlayer.seekTo(PlayerUtils.safeTimeMs(time));
    }

    @Override
    public void release() {
        if (mMediaPlayer != null) {
            releaseDecoderManager();   //xuameng 解绑动态解码管理器
            mMediaPlayer.removeAnalyticsListener(mInfoCollector);   //xuameng播放详情
            mMediaPlayer.removeListener(this);
            mMediaPlayer.release();
            mMediaPlayer = null;
        }
        mInfoAttached = false;

        mIsPreparing = false;
        mSpeedPlaybackParameters = null;
    }

    // xuameng 解绑并清空动态解码管理器（仅软解时非空），detach 异常不影响播放器释放
    private void releaseDecoderManager() {
        if (mDecoderManager != null) {
            try {
                mDecoderManager.detach();
            } catch (Exception ignored) {
            }
            mDecoderManager = null;
        }
        sCurrentDecoderManager = null;
        sCurrentPlayer = null;
    }

    /** xuameng 是否为解码失败类错误（解码器初始化失败/解码器查询失败/解码失败） */
    private static boolean isDecoderErrorCode(int code) {
        return code == 4001 || code == 4002 || code == 4003 || code == 5001 || code == 5002;
    }

    /** xuameng 把手动指定的解码模式回退到 AUTO，并同步更新持久化记录 */
    private void rollbackDecoderToAuto() {
        if (mDecoderManager == null) {
            return;
        }
        try {
            if (mDecoderManager.getVideoMode() != DecoderMode.AUTO) {
                mDecoderManager.selectVideoDecoder(DecoderMode.AUTO);
                saveDecoderMode(HawkConfig.EXO_VIDEO_DECODER_MODE, DecoderMode.AUTO);
            }
            if (mDecoderManager.getAudioMode() != DecoderMode.AUTO) {
                mDecoderManager.selectAudioDecoder(DecoderMode.AUTO);
                saveDecoderMode(HawkConfig.EXO_AUDIO_DECODER_MODE, DecoderMode.AUTO);
            }
            Log.e("EXOPLAYER", "decoder error, rollback to AUTO");   //xuameng解码失败回退自动
        } catch (Exception e) {
            Log.e("EXOPLAYER", "rollback decoder to AUTO failed: " + e);
        }
    }

    @Override
    public long getCurrentPosition() {
        if (mMediaPlayer == null)
            return 0;
        return mMediaPlayer.getCurrentPosition();
    }

    @Override
    public long getDuration() {
        if (mMediaPlayer == null)
            return 0;
        return mMediaPlayer.getDuration();
    }

    @Override
    public int getAudioSessionId() {       //XUAMENG 获取音频ID
        return mMediaPlayer.getAudioSessionId();
    }

    @Override
    public int getBufferedPercentage() {
        return mMediaPlayer == null ? 0 : mMediaPlayer.getBufferedPercentage();
    }

    @Override
    public void setSurface(Surface surface) {
        if (mMediaPlayer != null) {
            mMediaPlayer.setVideoSurface(surface);
        }
    }

    @Override
    public void setDisplay(SurfaceHolder holder) {
        if (holder == null)
            setSurface(null);
        else
            setSurface(holder.getSurface());
    }

    @Override
    public void setVolume(float leftVolume, float rightVolume) {
        if (mMediaPlayer != null)
            mMediaPlayer.setVolume((leftVolume + rightVolume) / 2);
    }

    @Override
    public void setLooping(boolean isLooping) {
        if (mMediaPlayer != null)
            mMediaPlayer.setRepeatMode(isLooping ? Player.REPEAT_MODE_ALL : Player.REPEAT_MODE_OFF);
    }

    @Override
    public void setOptions() {
        //准备好就开始播放
        mMediaPlayer.setPlayWhenReady(true);
    }

    @Override
    public void setSpeed(float speed) {
        PlaybackParameters playbackParameters = new PlaybackParameters(speed);
        mSpeedPlaybackParameters = playbackParameters;
        if (mMediaPlayer != null) {
            mMediaPlayer.setPlaybackParameters(playbackParameters);
        }
    }

    @Override
    public float getSpeed() {
        if (mSpeedPlaybackParameters != null) {
            return mSpeedPlaybackParameters.speed;
        }
        return 1f;
    }

    @Override
    public long getTcpSpeed() {
        return PlayerUtils.getNetSpeed(mAppContext);
    }

    @Override
    public void onTracksChanged(Tracks tracks) {
        if (trackNameProvider == null)
            trackNameProvider = new ExoTrackNameProvider(mAppContext.getResources());
        // xuameng 外挂字幕重建后主动选中新轨，避免“挂上了却不出字、要再手动选一次”
        if (mPendingExternalSubtitleSelect && selectExternalSubtitleTrack()) {
            mPendingExternalSubtitleSelect = false;
            mExternalSubtitleSelectRetry = 0;
            mExternalSubtitleHandler.removeCallbacks(mExternalSubtitleSelectTask);
        }
    }

    @Override
    public void onPlaybackStateChanged(int playbackState) {
        if (mPlayerEventListener == null) return;
        // xuameng 外挂字幕轨可能晚于就绪状态才加载完，就绪时再补一次主动选中
        if (mPendingExternalSubtitleSelect && playbackState == Player.STATE_READY && selectExternalSubtitleTrack()) {
            mPendingExternalSubtitleSelect = false;
            mExternalSubtitleSelectRetry = 0;
            mExternalSubtitleHandler.removeCallbacks(mExternalSubtitleSelectTask);
        }
        if (mIsPreparing) {
            if (playbackState == Player.STATE_READY) {
                mPlayerEventListener.onPrepared();
                mPlayerEventListener.onInfo(MEDIA_INFO_RENDERING_START, 0);
                mIsPreparing = false;
            }
            return;
        }
        switch (playbackState) {
            case Player.STATE_BUFFERING:
                mPlayerEventListener.onInfo(MEDIA_INFO_BUFFERING_START, getBufferedPercentage());
                break;
            case Player.STATE_READY:
                mPlayerEventListener.onInfo(MEDIA_INFO_BUFFERING_END, getBufferedPercentage());
                break;
            case Player.STATE_ENDED:
                mPlayerEventListener.onCompletion();
                break;
            case Player.STATE_IDLE:
                break;
        }
    }

    @Override
    public void onPlayerError(@NonNull PlaybackException error) {
        String progressKey = Hawk.get(HawkConfig.EXO_PROGRESS_KEY, "");
        errorCode = error.errorCode;
        Log.e("EXOPLAYER", "" + error.errorCode);      //xuameng音频出错后尝试重播

        // xuameng 动态切换解码失败（解码器初始化/查询/解码失败）时，先回退 AUTO 再重试一次，
        // 避免因为手动指定了不可用的解码模式而导致整个片源播放失败
        if (isDecoderErrorCode(errorCode) && mDecoderManager != null
                && (mDecoderManager.getVideoMode() != DecoderMode.AUTO
                || mDecoderManager.getAudioMode() != DecoderMode.AUTO)) {
            rollbackDecoderToAuto();
            if (mLastUri != null && mMediaPlayer != null) {
                mRetryCount = 0;
                mMediaPlayer.stop();
                mMediaPlayer.clearMediaItems();
                mIsPreparing = false;
                setDataSource(mLastUri, mLastHeaders);
                prepareAsync();
                start();
                return;   // 回退后自行重试，不再走外层错误流程
            }
        }

        if (errorCode == 5001 || errorCode == 5002 || errorCode == 4001 || errorCode == 4002 || errorCode == 4003){
            memory.getInstance(mAppContext).deleteExoTrack(progressKey);   //xuameng删除记忆音轨
            memory.getInstance(mAppContext).deleteExoSubtitle(progressKey);   //xuameng删除记忆字幕
        }

        // ====== xuameng 新增：处理 BehindLiveWindowException 错误======
        if (errorCode == 1002) {
            // 将播放器定位到直播窗口的默认（实时）位置
            if (mMediaPlayer != null) {
                mMediaPlayer.seekToDefaultPosition();
                // 可选：重新准备并开始播放
                mMediaPlayer.prepare();
                mMediaPlayer.setPlayWhenReady(true);
            }
            // 重置通用重试计数器，避免与下面的重试逻辑冲突
            mRetryCount = 0;
            return; // 直接返回，不触发外层的 onError 回调
        }
        // ====== 新增结束 ======

        if (errorCode == 3001 || errorCode == 3002 || errorCode == 3003 || errorCode == 3004 || errorCode == 2000) {   //出现错误直播用M3U8方式解码
            if (mRetryCount < MAX_RETRY_COUNT) {                // xuameng检查是否超过最大重试次数
                mRetryCount++;                                  // xuameng未超过，执行重试 增加重试计数
                if (mMediaPlayer != null) {                     // xuameng重置播放器状态
                    mMediaPlayer.stop();
                    mMediaPlayer.clearMediaItems();
                    mIsPreparing = false;                       // xuameng可选：重置一些状态变量
                }
                // xuameng重新尝试播放
                if (mLastUri != null) {
                    setDataSource(mLastUri, mLastHeaders);
                    prepareAsync();
                    start();
                    return; // 避免触发外层 onError 回调
                }
            } else {
                mRetryCount = 0;    // 重置重试次数，避免影响下一次播放
            }
        }

        if (mPlayerEventListener != null) {
            mPlayerEventListener.onError();
        }
    }

    @Override
    public void onVideoSizeChanged(@NonNull VideoSize videoSize) {
        if (mPlayerEventListener != null) {
            mPlayerEventListener.onVideoSizeChanged(videoSize.width, videoSize.height);
            if (videoSize.unappliedRotationDegrees > 0) {
                mPlayerEventListener.onInfo(MEDIA_INFO_VIDEO_ROTATION_CHANGED, videoSize.unappliedRotationDegrees);
            }
        }
    }

    public void setSubtitleView(SubtitleView subtitleView) {       // 用于显示ExoPlayer内置字幕
        this.mExoSubtitleView = subtitleView;
        // 设置字幕样式，添加黑色边框效果
        if (subtitleView != null) {
            syncSubtitleColorFromConfig();  //xuameng 注册时按持久化配置决定是否覆盖颜色
            applySubtitleStyleCompat();     //xuameng 构建样式(含颜色)
            subtitleView.setApplyEmbeddedFontSizes(false);  //xuameng 可以调整非图形字幕的字体大小
        }
    }

    // xuameng 读取持久化字幕颜色配置：未主动选色时不覆盖，保持原始外观
    private void syncSubtitleColorFromConfig() {
        mSubtitleColorOverride = SubtitleHelper.isTextStyleOverridden();
        mSubtitleColor = SubtitleHelper.getTextStyleColor();
    }

    // xuameng 重建字幕样式：覆盖时用选中颜色并忽略ASS/SSA自带样式(特效因此丢失)，否则维持原字幕颜色
    private void applySubtitleStyleCompat() {
        if (mExoSubtitleView == null) return;
        CaptionStyleCompat style = new CaptionStyleCompat(
            mSubtitleColorOverride ? mSubtitleColor : Color.WHITE, // 文字颜色
            Color.TRANSPARENT,  // 背景颜色（透明）
            Color.TRANSPARENT,  // 窗口颜色（也设为透明）
            CaptionStyleCompat.EDGE_TYPE_OUTLINE, // 边缘类型为轮廓
            Color.BLACK,        // 边缘颜色（黑色边框）
            null                // 字体族
        );
        mExoSubtitleView.setApplyEmbeddedStyles(!mSubtitleColorOverride);  //xuameng 覆盖时忽略嵌入样式
        mExoSubtitleView.setStyle(style);
    }

    // xuameng 字幕颜色变化时由播放页调用：重建样式并让位图(PGS)字幕按新颜色重绘
    public void refreshSubtitleColor() {
        syncSubtitleColorFromConfig();
        applySubtitleStyleCompat();
        repostBitmapCues();
    }

    // ===================== xuameng PGS 等位图字幕缩放 非图形字幕由 playfragment中exo的 setFixedTextSize控制=====================
    private float mBitmapCueScale = 1f;  //位图字幕当前缩放倍数
    private List<Cue> mLastCues; //缓存最近一次接收到的原始字幕 Cue 列表
    private boolean mForceCenterBitmap = true; //是否强制将位图字幕水平居中显示
    private boolean mHasBitmapCue = false; //xuameng 当前是否显示位图(PGS)字幕，供上下移选择位移基准
    private Runnable mOnBitmapCueStateChanged; //xuameng 位图/文本判定变化回调，供PlayFragment立即重算字幕位移

    /** xuameng 当前显示的是否为位图(PGS)字幕：true=图形字幕(用播放区高度作位移基准)，false=文本字幕(用字号) */
    public boolean hasBitmapCues() {
        return mHasBitmapCue;
    }

    /** xuameng 注册位图/文本判定变化监听：PGS 第一个 cue 到达、hasBitmapCues 由 false 变 true 时立刻回调 */
    public void setOnBitmapCueStateChangedListener(Runnable listener) {
        mOnBitmapCueStateChanged = listener;
    }

    private List<Cue> scaleBitmapCues(List<Cue> cues) {
        if (cues == null || cues.isEmpty()) return cues;

        float s = mBitmapCueScale;
        if (s <= 0f) s = 1f;
        if (s < 0.3f) s = 0.3f;
        if (s > 3.0f) s = 3.0f;

        List<Cue> out = new ArrayList<>(cues.size());

        for (Cue cue : cues) {
            if (cue.bitmap == null) {
                out.add(cue);
                continue;
            }

            // ===== 1. 原始“高度占字幕区比例”H0 =====
            // 优先用解码器给的 bitmapHeight；VobSub 等取不到时，用位图宽高比 + 画面宽高比换算
            float h0 = (cue.bitmapHeight != Cue.DIMEN_UNSET && cue.bitmapHeight > 0f)
                    ? cue.bitmapHeight
                    : naturalHeightFraction(cue);
            if (h0 <= 0f) h0 = 0.1f;

            // ===== 2. 水平方向：宽、高必须共用同一个倍数 =====
            // 曾经这里按 h0 分支把宽度封顶（h0<0.8 卡 0.95），PGS 是“满宽矮条”（size=1.0、h0≈0.06），
            // 于是宽度被钉在 0.95、高度却继续乘 s，结果只长高不长宽、字幕被纵向拉扁；
            // VobSub 因 h0≈1 走了 3.0 分支才没暴露。现在宽度不再单独封顶，和高度同用 sEff，天然等比。
            float w = cue.size;
            if (w == Cue.DIMEN_UNSET || w <= 0f) w = 0.75f;

            float sEff = s;
            if (w * sEff < 0.08f) sEff = 0.08f / w;   // 仅保留一个宽度下限，避免缩小到看不见
            float newW = w * sEff;

            float pos = 0.5f;
            if (!mForceCenterBitmap && newW < 1f) {
                float c = cue.position;
                if (c == Cue.DIMEN_UNSET) c = 0.5f;
                if (c < newW / 2f) c = newW / 2f;
                if (c > 1f - newW / 2f) c = 1f - newW / 2f;
                pos = c;
            }

            Cue.Builder b = cue.buildUpon()
                    .setSize(newW)
                    .setPosition(pos)
                    .setPositionAnchor(Cue.ANCHOR_TYPE_MIDDLE);

            // xuameng 位图(PGS等)字幕按所选颜色整体染色(未选色时保持原样)
            if (mSubtitleColorOverride) {
                Bitmap tinted = tintBitmap(cue.bitmap, mSubtitleColor);
                if (tinted != null) {
                    b.setBitmap(tinted);
                }
            }

            // ===== 3. 垂直方向：底边钉死、向上放大（高度同样用 sEff，与宽度锁死同一比例） =====
            int originalLineType = cue.lineType;
            if (originalLineType == Cue.TYPE_UNSET) {
                originalLineType = Cue.LINE_TYPE_FRACTION;
            }

            if (originalLineType == Cue.LINE_TYPE_FRACTION) {
                // 位图字幕的 line 恒按“占视图高度的比例”使用，谁贴线由 lineAnchor 决定；
                // 先统一折算成“底边位置”，再改用 END 锚点，底边就固定不动、只向上生长
                float line = (cue.line == Cue.DIMEN_UNSET) ? 0f : cue.line;
                float bottom0;
                switch (cue.lineAnchor) {
                    case Cue.ANCHOR_TYPE_END:      // line 就是底边
                        bottom0 = line;
                        break;
                    case Cue.ANCHOR_TYPE_MIDDLE:   // line 是垂直中心
                        bottom0 = line + h0 / 2f;
                        break;
                    default:                        // START / TYPE_UNSET：line 是顶边
                        bottom0 = line + h0;
                        break;
                }
                if (bottom0 < 0f) bottom0 = 0f;
                if (bottom0 > 1f) bottom0 = 1f;

                b.setLine(bottom0, Cue.LINE_TYPE_FRACTION);
                b.setLineAnchor(Cue.ANCHOR_TYPE_END);
                b.setBitmapHeight(h0 * sEff);
            } else if (cue.bitmapHeight != Cue.DIMEN_UNSET) {
                b.setBitmapHeight(h0 * sEff);
            }

            out.add(b.build());
        }
        return out;
    }

    // xuameng 把位图(PGS等)字幕的“文字主体”染成所选颜色，同时保留原始描边与抗锯齿结构：
    // 旧实现用 SRC_IN 整体替换 RGB，不透明的黑色描边会被一并染成目标色，描边与字心同色叠加，
    // 视觉上笔画变宽发粗；这里改为按“原像素亮度”调制目标色：
    //   字心(接近白,亮度≈1)  -> 目标色
    //   描边(接近黑,亮度≈0)  -> 保持黑，边框宽度与原始一致
    //   抗锯齿边缘(灰阶)      -> 目标色与黑之间的过渡，不会出现硬边
    // 输出 alpha 通道完全沿用原像素，因此半透明描边/抗锯齿的透明度也原样保留。
    private Bitmap tintBitmap(Bitmap src, int color) {
        if (src == null) return null;
        try {
            int w = src.getWidth();
            int h = src.getHeight();
            if (w <= 0 || h <= 0) return src;

            float tr = Color.red(color) / 255f;
            float tg = Color.green(color) / 255f;
            float tb = Color.blue(color) / 255f;

            // 输出 RGB = 目标色 * 原始亮度(Rec.601: 0.299R+0.587G+0.114B)，alpha 行保持 1:1 不变
            ColorMatrix cm = new ColorMatrix(new float[]{
                    0.299f * tr, 0.587f * tr, 0.114f * tr, 0f, 0f,
                    0.299f * tg, 0.587f * tg, 0.114f * tg, 0f, 0f,
                    0.299f * tb, 0.587f * tb, 0.114f * tb, 0f, 0f,
                    0f,          0f,          0f,          1f, 0f
            });

            Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(out);
            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            paint.setColorFilter(new ColorMatrixColorFilter(cm));
            canvas.drawBitmap(src, 0f, 0f, paint);
            return out;
        } catch (Throwable t) {
            return src;
        }
    }

    /** 解码器没给 bitmapHeight 时，用位图宽高比 + 画面宽高比，从宽度比例换算高度比例 */
    private float naturalHeightFraction(Cue cue) {
        float w = (cue.size == Cue.DIMEN_UNSET || cue.size <= 0f) ? 0.75f : cue.size;
        int bw = cue.bitmap.getWidth();
        int bh = cue.bitmap.getHeight();
        if (bw <= 0 || bh <= 0) return 0.1f;
        float viewRatio = 16f / 9f;
        if (mExoSubtitleView != null
                && mExoSubtitleView.getWidth() > 0
                && mExoSubtitleView.getHeight() > 0) {
            viewRatio = (float) mExoSubtitleView.getWidth() / mExoSubtitleView.getHeight();
        }
        return w * ((float) bh / bw) * viewRatio;
    }

    /** xuameng 设置位图字幕(PGS)缩放倍数  在playfragment.java中调用 防止大字幕时下部被裁切 */
    public void setBitmapSubtitleScale(float scale) {
        if (scale <= 0f) scale = 1f;
        if (scale < 0.3f) scale = 0.3f;                 //跟上面保持一致
        if (scale > 3.0f) scale = 3.0f;

        boolean changed = Math.abs(scale - mBitmapCueScale) >= 0.001f;
        mBitmapCueScale = scale;

        // 只要参数变了，就立即重设 cue 刷新字幕，不重设画面不会更新
        if (changed) {
            repostBitmapCues();
        }
    }

    /** xuameng 用缓存原始 cue 按当前倍数重绘，治"回全屏又偏右" */
    public void repostBitmapCues() {
        if (mExoSubtitleView != null && mLastCues != null) {
            mExoSubtitleView.setCues(scaleBitmapCues(mLastCues));
        }
    }

    /** xuameng 最后绘制字幕 */
    @Override
    public void onCues(@NonNull List<Cue> cues) {
        mLastCues = cues;                     // 存"原始"cue，永远从原始再算，避免多次缩放叠加

        // xuameng 记录当前是否位图(PGS)字幕，供 PlayFragment 的上下移选择位移基准
        boolean has = false;
        if (cues != null) {
            for (Cue c : cues) {
                if (c.bitmap != null) { has = true; break; }
            }
        }
        boolean prevHasBitmap = mHasBitmapCue;
        if (has) {
            mHasBitmapCue = true;
        } else if (cues != null && !cues.isEmpty()) {
            // 只有"非空且非位图"的字幕才判定为文本；空列表是字幕间隙，维持上一次判断，避免 PGS 在间隙被误判成文本
            mHasBitmapCue = false;
        }

        // xuameng 判定由文本变为位图(PGS 第一个 cue 到达)时立刻回调，让播放页按正确基准重算字幕位移
        if (mHasBitmapCue != prevHasBitmap && mOnBitmapCueStateChanged != null) {
            mOnBitmapCueStateChanged.run();
        }

        if (mExoSubtitleView != null) {
            mExoSubtitleView.setCues(scaleBitmapCues(cues));
        }
    }
    // ===================== xuameng PGS 等位图字幕缩放 非图形字幕由 playfragment中exo的 setFixedTextSize控制 END=====================

    // ======================== xuameng 播放详情采集（供播放页“详情”显示）============================================================
    // 解码器名 / 丢帧 / 渲染偏移 来自 AnalyticsListener 事件；
    // 轨道格式优先用事件里的 Format，事件没到则从当前选中轨道现取。
    // ===============================================================================================================================

    private static final int XU_TRACK_TYPE_VIDEO = 1;      // 等同 androidx.media3.common.C.TRACK_TYPE_VIDEO
    private static final int XU_TRACK_TYPE_AUDIO = 2;      // 等同 androidx.media3.common.C.TRACK_TYPE_AUDIO

    // 源色彩取值：与 androidx.media3.common.C 的 COLOR_SPACE_* / COLOR_RANGE_* / COLOR_TRANSFER_* 数值一致
    // （C 里这些常量直接引用 android.media.MediaFormat 的同名常量，所以数值与平台一致；
    //   这里写字面量而不是引用 C 的常量名，避免不同版本常量改名导致编译不过）
    private static final int XU_COLOR_SPACE_BT709 = 1;        // C.COLOR_SPACE_BT709
    private static final int XU_COLOR_SPACE_BT601_NTSC = 4;   // MediaFormat.COLOR_STANDARD_BT601_NTSC
    private static final int XU_COLOR_SPACE_BT601_PAL = 5;    // C.COLOR_SPACE_BT601（= COLOR_STANDARD_BT601_PAL）
    private static final int XU_COLOR_SPACE_BT2020 = 6;       // C.COLOR_SPACE_BT2020
    private static final int XU_COLOR_RANGE_FULL = 1;         // C.COLOR_RANGE_FULL
    private static final int XU_COLOR_RANGE_LIMITED = 2;      // C.COLOR_RANGE_LIMITED
    private static final int XU_COLOR_TRANSFER_LINEAR = 1;    // C.COLOR_TRANSFER_LINEAR
    private static final int XU_COLOR_TRANSFER_SRGB = 2;      // C.COLOR_TRANSFER_SRGB
    private static final int XU_COLOR_TRANSFER_SDR = 3;       // C.COLOR_TRANSFER_SDR（SMPTE 170M）
    private static final int XU_COLOR_TRANSFER_ST2084 = 6;    // C.COLOR_TRANSFER_ST2084（PQ）
    private static final int XU_COLOR_TRANSFER_HLG = 7;       // C.COLOR_TRANSFER_HLG
    private static final int XU_COLOR_TRANSFER_GAMMA22 = 10;  // C.COLOR_TRANSFER_GAMMA_2_2
    private static final int XU_VALUE_UNSET = -1;             // Format.NO_VALUE

    private final PlaybackInfoCollector mInfoCollector = new PlaybackInfoCollector();
    private boolean mInfoAttached = false;

    /** xuameng 挂载播放详情采集器，可重复调用 */
    public void attachInfoCollector() {
        if (mMediaPlayer != null && !mInfoAttached) {
            mMediaPlayer.addAnalyticsListener(mInfoCollector);
            // xuameng播放详情：逐帧渲染回调，实测帧率靠它统计；该回调不上报时自动回退到处理偏移帧数
            mMediaPlayer.setVideoFrameMetadataListener(new VideoFrameMetadataListener() {
                @Override
                public void onVideoFrameAboutToBeRendered(long presentationTimeUs, long releaseTimeNs,
                                                          @NonNull Format format, MediaFormat mediaFormat) {
                    mInfoCollector.onFrameRendered();
                }
            });
            mInfoAttached = true;
        }
    }

    /** xuameng 播放详情文本；即使当前不是 ExoPlayer 也会返回一行提示，保证浮层有内容 */
    public String getMediaDebugInfo() {
        if (mMediaPlayer == null) {
            return "当前未使用 ExoPlayer 播放\n";
        }
        attachInfoCollector();
        return mInfoCollector.buildReport(mMediaPlayer, mAppContext);
    }

    /** xuameng：切换视频/音频解码时由控制器调用，重置该轨计数、清空解码器名并清除失败标记。
     *  静态入口：控制器只持有静态的 DecoderManager，改为静态后可在切换解码的点击处直接调用。
     *  必须紧挨在 selectVideoDecoder / selectAudioDecoder 之前调用：先把上一次的解码器名清掉，
     *  使详情立刻脱离旧解码信息，再由新解码器的上报事件（初始化 / 复用评估 / 解码报错）填充。
     *  只在切换“之前”清空一次是安全的：渲染器停用事件已不再清空详情，不会被时序抹掉。
     *  源格式 videoFormat / audioFormat 刻意保留：源编码与用哪个解码器无关，保留可避免切换瞬间详情整块变未知。 */
    public static void resetDecoderInfo(boolean video, boolean audio) {
        ExoMediaPlayer player = sCurrentPlayer;
        if (player == null) {
            return;
        }
        if (video) {
            player.mInfoCollector.resetVideoInfo();
        }
        if (audio) {
            player.mInfoCollector.resetAudioInfo();
        }
    }

    /** xuameng 某解码模式实际是否使用 FFmpeg 渲染器。
     *  nextlib 的 DecoderMode.enables 规则：HARDWARE / SYSTEM / SOFTWARE 一律禁用 FFmpeg 渲染器，
     *  只有 AUTO / FFMPEG 放行；其中 AUTO 下音频侧 FFmpeg 渲染器优先、视频侧 MediaCodec 渲染器优先，
     *  所以 AUTO 对音频算 FFmpeg 类、对视频算 MediaCodec 类。 */
    private static boolean usesFfmpegRenderer(boolean isVideo, DecoderMode mode) {
        if (mode == DecoderMode.FFMPEG) {
            return true;
        }
        if (mode != DecoderMode.AUTO) {
            return false;   // HARDWARE / SYSTEM / SOFTWARE：FFmpeg 渲染器被禁用
        }
        return !isVideo;    // AUTO：音频走 FFmpeg 渲染器，视频走 MediaCodec 渲染器
    }

    /** xuameng 判断切换某轨道解码时，该轨道“实际使用的渲染器类别”是否会改变。
     *  返回 false 表示不会变：nextlib 既不会重建解码器、也不会再次上报解码器事件。
     *  典型就是音频的 AUTO 与 FFMPEG 互切——两者都使用 FFmpeg 渲染器，requiresMediaCodecRestart 为 false，
     *  apply 只改 MediaCodec 渲染器的禁用标志，FFmpeg 渲染器启用状态不变，因此没有任何上报事件。
     *  这种情况下若先清空详情，就会因为再也等不到事件而永久停在“未知”。 */
    public static boolean willDecoderRendererChange(boolean isVideo, DecoderMode targetMode) {
        DecoderManager dm = sCurrentDecoderManager;
        if (dm == null) {
            return false;   // 无动态解码管理器（硬解分支）不走本逻辑
        }
        DecoderMode current = isVideo ? dm.getVideoMode() : dm.getAudioMode();
        if (current == targetMode) {
            return false;   // 模式未变：nextlib 的 select 直接 return，不产生任何事件
        }
        // 该轨道当前实际在用的解码器模式：运行时状态优先，取不到（尚未上报）时退回当前请求模式推导
        DecoderMode active = isVideo ? dm.getActiveVideoMode() : dm.getActiveAudioMode();
        if (active == null) {
            active = current;
        }
        return usesFfmpegRenderer(isVideo, active) != usesFfmpegRenderer(isVideo, targetMode);
    }

    /** xuameng 切换某轨道解码前调用：仅当本次切换会真正更换该轨道解码器时才清空该轨详情。
     *  只清“会换”的那一轨：视频切 FFMPEG 会换（清视频详情），音频同时切 AUTO↔FFMPEG 不会换（音频详情保留）。 */
    public static void resetDecoderInfoBeforeSwitch(boolean isVideo, DecoderMode targetMode) {
        if (!willDecoderRendererChange(isVideo, targetMode)) {
            return;
        }
        ExoMediaPlayer player = sCurrentPlayer;
        if (player == null) {
            return;
        }
        if (isVideo) {
            player.mInfoCollector.resetVideoInfo();
        } else {
            player.mInfoCollector.resetAudioInfo();
        }
    }

    /** xuameng 播放详情采集器 */
    private static class PlaybackInfoCollector implements AnalyticsListener {

        private volatile Format videoFormat;
        private volatile Format audioFormat;
        private volatile String videoDecoderName;
        private volatile String audioDecoderName;
        private volatile long droppedFrames;
        private volatile long frameOffsetUs;
        private volatile long frameOffsetFrames;
        private volatile long renderedFrames;          //xuameng播放详情：逐帧渲染回调累计帧数(可靠)
        private volatile long audioUnderruns;         //xuameng播放详情：音频欠载(underrun)次数，最接近“音频丢帧/卡顿”的指标
        private volatile long audioBufferMs = -1L;    //xuameng播放详情：最近一次欠载时的音频缓冲时长
        private volatile int audioBufferBytes;        //xuameng播放详情：最近一次欠载时的音频缓冲大小
        private volatile long fpsSampleMs;            //xuameng播放详情：实测帧率上次采样时刻(ms)
        private volatile long fpsSampleFrames;        //xuameng播放详情：实测帧率上次采样时的累计渲染帧数
        private volatile float measuredFps = -1f;     //xuameng播放详情：实测渲染帧率，-1 表示尚未测出
        private volatile boolean videoCodecFailed;    //xuameng播放详情：视频解码器报错标记，用于区分“未知”与“解码失败”
        private volatile boolean audioCodecFailed;    //xuameng播放详情：音频解码器报错标记

        void reset() {
            videoFormat = null;
            audioFormat = null;
            videoDecoderName = null;
            audioDecoderName = null;
            droppedFrames = 0;
            frameOffsetUs = 0;
            frameOffsetFrames = 0;
            audioUnderruns = 0;
            audioBufferMs = -1L;
            audioBufferBytes = 0;
            fpsSampleMs = 0;
            fpsSampleFrames = 0;
            renderedFrames = 0;
            measuredFps = -1f;
            videoCodecFailed = false;
            audioCodecFailed = false;
        }

        /** xuameng播放详情：切换视频解码时重置视频轨计数并清空解码器名。
         *  videoDecoderName 必须清掉：切换到的解码器解不了该视频时，Media3 不一定会派发
         *  onVideoDecoderInitialized / onVideoCodecError，若保留旧名，详情就会一直停在上一次的解码器。
         *  清空后：能解 → 由初始化 / 复用上报写入新名；解不了 → 停在“未知”，解码报错则变“解码失败”。
         *  videoFormat 保留：源编码与解码器无关，保留可避免切换瞬间详情整块变未知。 */
        void resetVideoInfo() {
            droppedFrames = 0;
            frameOffsetUs = 0;
            frameOffsetFrames = 0;
            renderedFrames = 0;
            measuredFps = -1f;
            fpsSampleMs = 0;
            fpsSampleFrames = 0;
            videoDecoderName = null;
            videoCodecFailed = false;
        }

        /** xuameng播放详情：切换音频解码时重置音频轨计数并清空解码器名（原因同视频轨）。
         *  audioFormat 保留：源编码 / 声道 / 采样率与解码器无关，保留可避免详情整块变未知。 */
        void resetAudioInfo() {
            audioUnderruns = 0;
            audioBufferMs = -1L;
            audioBufferBytes = 0;
            audioDecoderName = null;
            audioCodecFailed = false;
        }

        @Override
        public void onVideoInputFormatChanged(EventTime eventTime, Format format, DecoderReuseEvaluation reuseEvaluation) {
            videoFormat = format;
            // xuameng播放详情：切换解码命中“解码器复用”时，Media3 不会再回调 onVideoDecoderInitialized，
            // 解码器名只在这里由 reuseEvaluation 给出；不取就会一直停在上一次的解码器上。
            if (reuseEvaluation != null && reuseEvaluation.result != DecoderReuseEvaluation.REUSE_RESULT_NO) {
                videoDecoderName = reuseEvaluation.decoderName;
                videoCodecFailed = false;
            }
        }

        @Override
        public void onVideoDecoderInitialized(EventTime eventTime, String decoderName, long initializedTimestampMs, long initializationDurationMs) {
            videoDecoderName = decoderName;
            videoCodecFailed = false;
        }

        // xuameng播放详情：这里不再覆写 onVideoDisabled。
        // 原因：ExoPlayer 切换解码时按渲染器顺序处理——索引小的新渲染器先 enable 并上报格式/解码器名，
        // 索引大的旧渲染器后 disable；若在停用回调里清空，会把新渲染器刚写入的信息一并抹掉。
        // 而当旧渲染器（如 FFmpeg）是被持续启用的那条时，不会再有格式事件来填充，详情就会永久变空白。
        // 源格式与解码器名因此改为“只由真实事件驱动”：格式随输入格式变化更新，解码器名随初始化/复用更新、
        // 随解码报错（onVideoCodecError / onAudioCodecError）清空并标记失败。

        /** xuameng播放详情：视频解码器报错（当前选中的解码解不了该视频）时清掉解码器名并标记失败 */
        @Override
        public void onVideoCodecError(EventTime eventTime, Exception videoCodecError) {
            videoCodecFailed = true;
            videoDecoderName = null;
        }

        @Override
        public void onDroppedVideoFrames(EventTime eventTime, int count, long elapsedMs) {
            droppedFrames += count;
        }

        @Override
        public void onVideoFrameProcessingOffset(EventTime eventTime, long totalProcessingOffsetUs, int frameCount) {
            frameOffsetUs += totalProcessingOffsetUs;
            frameOffsetFrames += frameCount;
        }

        /** xuameng播放详情：每渲染一帧回调一次，用于可靠地统计实测帧率 */
        void onFrameRendered() {
            renderedFrames++;
        }

        @Override
        public void onAudioInputFormatChanged(EventTime eventTime, Format format, DecoderReuseEvaluation reuseEvaluation) {
            audioFormat = format;
            // xuameng播放详情：同上，音频命中解码器复用时也要靠这里更新解码器名
            if (reuseEvaluation != null && reuseEvaluation.result != DecoderReuseEvaluation.REUSE_RESULT_NO) {
                audioDecoderName = reuseEvaluation.decoderName;
                audioCodecFailed = false;
            }
        }

        @Override
        public void onAudioDecoderInitialized(EventTime eventTime, String decoderName, long initializedTimestampMs, long initializationDurationMs) {
            audioDecoderName = decoderName;
            audioCodecFailed = false;
        }

        /** xuameng播放详情：音频解码器报错（当前选中的解码解不了该音频）时清掉解码器名并标记失败 */
        @Override
        public void onAudioCodecError(EventTime eventTime, Exception audioCodecError) {
            audioCodecFailed = true;
            audioDecoderName = null;
        }

        // xuameng播放详情：音频欠载(underrun)。ExoPlayer 不对音频统计“丢帧”，
        // 欠载次数就是最接近“音频丢帧/卡顿”的指标；bufferSizeMs 为该时刻音频缓冲区时长。
        @Override
        public void onAudioUnderrun(EventTime eventTime, int bufferSize, long bufferSizeMs, long elapsedSinceLastFeedMs) {
            audioUnderruns++;
            audioBufferBytes = bufferSize;
            audioBufferMs = bufferSizeMs;
        }

        String buildReport(ExoPlayer player, Context context) {
            updateMeasuredFps(player);   //xuameng播放详情：先刷新实测帧率
            Format vf = videoFormat != null ? videoFormat : findSelectedFormat(player, XU_TRACK_TYPE_VIDEO);
            Format af = audioFormat != null ? audioFormat : findSelectedFormat(player, XU_TRACK_TYPE_AUDIO);
            StringBuilder sb = new StringBuilder();

            // ---------- 视频 ----------
            sb.append("视频:\n");
            sb.append("  编码: ").append(str(vf == null ? null : vf.sampleMimeType));
            if (vf != null && !empty(vf.codecs)) {
                sb.append(" (").append(vf.codecs).append(')');
            }
            sb.append('\n');

            if (vf != null) {
                sb.append("  动态范围: ").append(dynamicRange(vf)).append('\n');
                if (vf.width > 0 && vf.height > 0) {
                    sb.append("  分辨率: ").append(vf.width).append(" x ").append(vf.height)
                            .append("   比特率: ").append(bitrateDesc(vf.bitrate)).append('\n');
                }
                sb.append("  帧率: ").append(frameRateDesc(vf)).append('\n');
                sb.append("  位深: ").append(bitDepth(vf)).append('\n');
                sb.append("  源色彩: ").append(colorDesc(vf)).append('\n');
            }

            sb.append("  解码器: ").append(decoderNameDesc(videoDecoderName, videoCodecFailed));
            String vType = decoderType(videoDecoderName);
            if (!empty(vType)) {
                sb.append(" (").append(vType).append(')');
            }
            sb.append('\n');

            int dvProfile = dolbyVisionProfile(vf);
            if (dvProfile > 0) {
                sb.append("  杜比视界: Profile ").append(dvProfile).append(" · ")
                        .append(dvMapping(dvProfile, videoDecoderName)).append('\n');
            }

            sb.append("  丢帧: ").append(droppedFrames);
            if (frameOffsetFrames > 0) {
                sb.append(String.format(Locale.US, "   渲染偏移: %.2f ms 平均 (%d 帧)",
                        frameOffsetUs / 1000f / frameOffsetFrames, frameOffsetFrames));
            } else {
                sb.append("   渲染偏移: 0.0 ms 平均 (0 帧)");
            }
            sb.append('\n');

            // xuameng播放详情：视频解码器计数(真实累计值)，对应音频段的"计数"行。
            // 取自 ExoPlayer 的 DecoderCounters：queued=送入解码器的输入缓冲数、
            // rendered=已渲染输出缓冲数、skipped=被丢弃的缓冲数、初始化=解码器重建次数。
            // 与音频段用播放位置折算的"近似值"不同，这里是解码器上报的真实计数，故不标近似。
            // DecoderCounters 由播放线程写入、任意线程可读，读前调用 ensureUpdated 保证可见性。
            DecoderCounters vCounters = player == null ? null : player.getVideoDecoderCounters();
            sb.append("  视频缓冲: ");
            if (vCounters != null) {
                vCounters.ensureUpdated();
                sb.append("已入队 ").append(vCounters.queuedInputBufferCount)
                        .append(" / 已输出 ").append(vCounters.renderedOutputBufferCount)
                        .append(" / 被跳过 ").append(vCounters.droppedBufferCount)
                        .append(" (解码器初始化 ").append(vCounters.decoderInitCount).append(" 次)");
            } else {
                sb.append("暂无信息 (视频渲染器未启用)");
            }
            sb.append('\n');

            // ---------- 音频 ----------
            sb.append("音频:\n");
            sb.append("  编码: ").append(str(af == null ? null : af.sampleMimeType));
            if (af != null && !empty(af.codecs)) {
                sb.append(" (").append(af.codecs).append(')');
            }
            sb.append('\n');

            sb.append("  声道: ");
            if (af != null && af.channelCount > 0) {
                sb.append(af.channelCount).append(" 声道");
            } else {
                sb.append("未知");
            }
            if (af != null && af.sampleRate > 0) {
                sb.append("   采样率: ").append(af.sampleRate).append(" Hz")
                        .append("   比特率: ").append(bitrateDesc(af.bitrate));
            }
            sb.append('\n');

            sb.append("  解码器: ").append(decoderNameDesc(audioDecoderName, audioCodecFailed));
            String aType = decoderType(audioDecoderName);
            if (!empty(aType)) {
                sb.append(" (").append(aType).append(')');
            }
            sb.append('\n');

            // xuameng播放详情：欠载(underrun)。Media3 只在"欠载发生的那一刻"上报一次，
            // 正常播放期间从不回调，所以两个字段会一直保持初值；以前这里回填 0，
            // 看上去像"缓冲恒为 0"，其实只是没触发过。未触发时改为明确文案。
            sb.append("  欠载(underrun): ").append(audioUnderruns).append(" 次");
            if (audioBufferMs >= 0) {
                sb.append("   最近内部缓冲: ").append(audioBufferMs).append(" ms");
                if (audioBufferBytes > 0) {
                    sb.append(" (").append(audioBufferBytes).append(" 字节)");
                }
            } else {
                sb.append("   最近内部缓冲: 未发生欠载");
            }
            sb.append('\n');

            // xuameng播放详情：音频计数（近似 Kodi 的 queued/rendered/skipped）。
            // ExoPlayer 不公开音频渲染器内部环缓冲的 queued/rendered/skipped，这里用
            // "播放位置"和"已缓冲位置"按采样率折算成样本数（实时可得、每秒在变），
            // skipped 用欠载次数。口径与 Kodi 内部队列不同，故标注为近似。
            int audioSr = (af != null && af.sampleRate > 0) ? af.sampleRate : 0;
            if (audioSr > 0 && player != null) {
                long renderedSamples = (long) ((double) player.getCurrentPosition() * audioSr / 1000.0);
                long queuedSamples = (long) ((double) player.getBufferedPosition() * audioSr / 1000.0);
                sb.append("  音频缓冲(近似): 已入队 ").append(queuedSamples)
                        .append(" / 已输出 ").append(renderedSamples)
                        .append(" / 被跳过 ").append(audioUnderruns)
                        .append(" (样本数, 按播放位置折算)");
            } else {
                sb.append("  音频计数(近似): 0");
            }
            sb.append('\n');

            // xuameng播放详情：设备音频输出缓冲。AudioManager 的硬件层参数，实时可读，与是否欠载无关。
            sb.append("  输出缓冲: ").append(hwAudioBufferDesc(context, audioSr)).append('\n');
            return sb.toString();
        }

        /** xuameng播放详情：实测渲染帧率。用累计渲染帧数在采样区间内的差值计算，暂停时保留上次结果 */
        private void updateMeasuredFps(ExoPlayer player) {
            long now = SystemClock.elapsedRealtime();
            // xuameng播放详情：优先用逐帧回调计数，未生效时回退到处理偏移帧数
            long frames = renderedFrames > 0 ? renderedFrames : frameOffsetFrames;
            if (player == null || !player.isPlaying()) {
                fpsSampleMs = 0;   // 暂停时重置基准，恢复播放后重新采样
                fpsSampleFrames = frames;
                return;
            }
            if (fpsSampleMs == 0) {
                fpsSampleMs = now;
                fpsSampleFrames = frames;
                return;
            }
            long dMs = now - fpsSampleMs;
            if (dMs < 500) {
                return;   // 采样区间太短，数值抖动大，暂不更新
            }
            long dFrames = frames - fpsSampleFrames;
            if (dFrames > 0) {
                measuredFps = dFrames * 1000f / dMs;
            }
            fpsSampleMs = now;
            fpsSampleFrames = frames;
        }

        /** xuameng播放详情：帧率。容器声明的帧率 + 实测渲染帧率，据此可区分 30/60 帧片源 */
        private String frameRateDesc(Format vf) {
            StringBuilder sb = new StringBuilder();
            if (vf != null && vf.frameRate > 0) {
                sb.append(String.format(Locale.US, "%.3f fps (声明)", vf.frameRate));
            } else {
                sb.append("未声明 (容器未提供)");
            }
            if (measuredFps > 0) {
                sb.append(String.format(Locale.US, " / %.2f fps (实测)", measuredFps));
            }
            return sb.toString();
        }

        /** xuameng播放详情：码率(bit/s)格式化为 Mbps；取不到有效值时显示未知 */
        private static String bitrateDesc(int bitrate) {
            if (bitrate <= 0) {
                return "未知";
            }
            return String.format(Locale.US, "%.2f Mbps", bitrate / 1000000f);
        }

        private static Format findSelectedFormat(Player player, int trackType) {
            if (player == null) {
                return null;
            }
            Tracks tracks = player.getCurrentTracks();
            if (tracks == null) {
                return null;
            }
            // 优先取该类型里已被选中的分组；切换解码的瞬间渲染器可能正被启用/停用、
            // 分组暂未标记选中，此时退回该类型里第一个有格式的分组，避免详情因一时没选中而整块变未知。
            Format fallback = null;
            for (Tracks.Group group : tracks.getGroups()) {
                if (group.getType() != trackType || group.length <= 0) {
                    continue;
                }
                if (group.isSelected()) {
                    return group.getTrackFormat(0);
                }
                if (fallback == null) {
                    fallback = group.getTrackFormat(0);
                }
            }
            return fallback;
        }

        private static boolean empty(String s) {
            return s == null || s.length() == 0 || "unknown".equalsIgnoreCase(s);
        }

        private static String str(String s) {
            return empty(s) ? "未知" : s;
        }

        /** xuameng播放详情：解码器名。名称为空时按是否报错区分“未知/解码失败”，切换解码后立即反映 */
        private static String decoderNameDesc(String name, boolean failed) {
            if (!empty(name)) {
                return name;
            }
            return failed ? "解码失败" : "未知";
        }

        /** 从 codec 字符串解析杜比视界 profile，非 DV 返回 -1。形如 dvhe.05.06 / dvh1.08.07 */
        static int dolbyVisionProfile(Format format) {
            if (format == null) {
                return -1;
            }
            String codecs = format.codecs;
            if (codecs == null) {
                return -1;
            }
            int slash = codecs.indexOf('/');   // HLS 的 SUPPLEMENTAL-CODECS：dvh1.08.07/db4h
            if (slash >= 0) {
                codecs = codecs.substring(0, slash);
            }
            codecs = codecs.trim().toLowerCase(Locale.US);
            for (String seg : codecs.split(",")) {
                String s = seg.trim();
                if (!(s.startsWith("dvhe") || s.startsWith("dvh1") || s.startsWith("dvav")
                        || s.startsWith("dva1") || s.startsWith("dav1"))) {
                    continue;
                }
                String[] parts = s.split("\\.");   // 注意：必须转义，写 "." 是按任意字符切分
                if (parts.length < 2) {
                    continue;
                }
                try {
                    return Integer.parseInt(parts[1]);
                } catch (NumberFormatException ignored) {
                }
            }
            return -1;
        }

        /**
         * 位深：优先用 Media3 已解析出的 luma/chroma 位深（Format.colorInfo.lumaBitdepth，
         * 取不到时再从 codec 串推断）。注意 Format 本身没有 profile 字段，所以不能用 f.profile 判断。
         */
        private static String bitDepth(Format f) {
            if (f.colorInfo != null && f.colorInfo.lumaBitdepth > 0) {
                int luma = f.colorInfo.lumaBitdepth;
                int chroma = f.colorInfo.chromaBitdepth;
                return chroma > 0 ? (luma + "/" + chroma + " bit (luma/chroma)") : (luma + " bit");
            }
            String mime = f.sampleMimeType == null ? "" : f.sampleMimeType.toLowerCase(Locale.US);
            String codecs = f.codecs == null ? "" : f.codecs.trim().toLowerCase(Locale.US);
            if (mime.contains("dolby-vision")) {
                // 杜比视界除 Profile 9（AVC 8bit）外均为 10bit
                return dolbyVisionProfile(f) == 9 ? "8 bit (Dolby Vision)" : "10 bit (Dolby Vision)";
            }
            if (mime.contains("hevc") || mime.contains("h265")) {
                // 形如 hvc1.2.4.L153.B0：第二段是 profile_idc，1=Main(8bit)、2=Main10(10bit)
                String[] parts = codecs.split("\\.");
                if (parts.length >= 2) {
                    if ("2".equals(parts[1])) {
                        return "10 bit (HEVC Main10)";
                    }
                    if ("1".equals(parts[1])) {
                        return "8 bit (HEVC Main)";
                    }
                }
                return "8/10 bit (未声明)";
            }
            if (mime.contains("av01")) {
                // 形如 av01.0.08M.08[.0.110.09.16.09.0]：第四段是位深
                String[] parts = codecs.split("\\.");
                if (parts.length >= 4) {
                    try {
                        return Integer.parseInt(parts[3]) + " bit (AV1)";
                    } catch (NumberFormatException ignored) {
                    }
                }
                return "8/10 bit (未声明)";
            }
            if (mime.contains("vp9")) {
                // 形如 vp09.02.10.10：第三段是位深
                String[] parts = codecs.split("\\.");
                if (parts.length >= 3) {
                    try {
                        return Integer.parseInt(parts[2]) + " bit (VP9)";
                    } catch (NumberFormatException ignored) {
                    }
                }
                return "8/10 bit (未声明)";
            }
            return "未知";
        }

        /**
         * 动态范围：杜比视界 / HDR10 / HLG / SDR。
         * 依据是源色彩里的传输特性（PQ=ST2084、HLG）配合 BT.2020 色域；杜比视界优先判断，因为它也用 PQ。
         */
        private static String dynamicRange(Format f) {
            if (f == null) {
                return "未知";
            }
            int dvProfile = dolbyVisionProfile(f);
            if (dvProfile > 0) {
                return "杜比视界 Profile " + dvProfile;
            }
            if (f.colorInfo == null) {
                return "未知";
            }
            int transfer = f.colorInfo.colorTransfer;
            int space = f.colorInfo.colorSpace;
            if (transfer == XU_COLOR_TRANSFER_ST2084) {
                return space == XU_COLOR_SPACE_BT2020 ? "HDR10 (PQ/BT.2020)" : "HDR (PQ)";
            }
            if (transfer == XU_COLOR_TRANSFER_HLG) {
                return space == XU_COLOR_SPACE_BT2020 ? "HLG (BT.2020)" : "HLG";
            }
            if (transfer == XU_VALUE_UNSET || transfer <= 0) {
                return "未声明";
            }
            return "SDR";
        }

        /** 源色彩：色彩空间 / 范围 / 传输特性，取值域见类顶部 XU_COLOR_* 常量 */
        private static String colorDesc(Format f) {
            if (f.colorInfo == null) {
                return "未知";
            }
            return colorSpaceName(f.colorInfo.colorSpace) + " / "
                    + colorRangeName(f.colorInfo.colorRange) + " / "
                    + colorTransferName(f.colorInfo.colorTransfer);
        }

        private static String colorSpaceName(int v) {
            switch (v) {
                case XU_COLOR_SPACE_BT709:
                    return "BT.709";
                case XU_COLOR_SPACE_BT601_NTSC:
                    return "BT.601(NTSC)";
                case XU_COLOR_SPACE_BT601_PAL:
                    return "BT.601";
                case XU_COLOR_SPACE_BT2020:
                    return "BT.2020";
                default:
                    return v == XU_VALUE_UNSET ? "未声明" : ("未知(" + v + ")");
            }
        }

        private static String colorRangeName(int v) {
            switch (v) {
                case XU_COLOR_RANGE_FULL:
                    return "Full";
                case XU_COLOR_RANGE_LIMITED:
                    return "Limited";
                default:
                    return v == XU_VALUE_UNSET ? "未声明" : ("未知(" + v + ")");
            }
        }

        private static String colorTransferName(int v) {
            switch (v) {
                case XU_COLOR_TRANSFER_LINEAR:
                    return "Linear";
                case XU_COLOR_TRANSFER_SRGB:
                    return "sRGB";
                case XU_COLOR_TRANSFER_SDR:
                    return "SDR(SMPTE 170M)";
                case XU_COLOR_TRANSFER_ST2084:
                    return "ST2084(PQ)";
                case XU_COLOR_TRANSFER_HLG:
                    return "HLG";
                case XU_COLOR_TRANSFER_GAMMA22:
                    return "Gamma 2.2";
                default:
                    return v == XU_VALUE_UNSET ? "未声明" : ("未知(" + v + ")");
            }
        }

        /** xuameng播放详情：设备音频输出缓冲（AudioManager 硬件层参数，实时可读） */
        private static String hwAudioBufferDesc(Context context, int sampleRate) {
            if (context == null) {
                return "未知";
            }
            try {
                AudioManager am = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
                if (am == null) {
                    return "未知";
                }
                int frames = 0;
                int rate = 0;
                String framesStr = am.getProperty(AudioManager.PROPERTY_OUTPUT_FRAMES_PER_BUFFER);
                String rateStr = am.getProperty(AudioManager.PROPERTY_OUTPUT_SAMPLE_RATE);
                if (framesStr != null) {
                    try {
                        frames = Integer.parseInt(framesStr.trim());
                    } catch (NumberFormatException ignored) {
                    }
                }
                if (rateStr != null) {
                    try {
                        rate = Integer.parseInt(rateStr.trim());
                    } catch (NumberFormatException ignored) {
                    }
                }
                if (frames <= 0) {
                    return "未知";
                }
                if (rate <= 0) {
                    rate = sampleRate > 0 ? sampleRate : 48000;
                }
                return frames + " 帧 / " + String.format(Locale.US, "%.2f", frames * 1000f / rate) + " ms";
            } catch (Throwable t) {
                return "未知";
            }
        }

        private static String decoderType(String name) {
            if (empty(name)) {
                return "";
            }
            String n = name.toLowerCase(Locale.US);
            if (n.contains("ffmpeg") || n.contains("avcodec") || n.startsWith("c2.android")
                    || n.startsWith("omx.google") || n.contains(".sw.")) {
                return "软解";
            }
            if (n.startsWith("c2.") || n.startsWith("omx.")) {
                return "硬解";
            }
            return "";
        }

        private static String dvMapping(int profile, String decoderName) {
            boolean nativeDv = false;
            if (decoderName != null) {
                String n = decoderName.toLowerCase(Locale.US);
                nativeDv = n.contains("dolby") || n.contains(".dv.");
            }
            if (nativeDv) {
                return "原生 DV 解码";
            }
            if (profile == 5) {
                return "无 DV 解码器，按 HEVC 解码（IPT-PQ 未转换会偏色）";
            }
            return "未走 DV 解码器，已按兼容基础层解码";
        }

        // 协议(protocol) 已移到播放页的“PlayFragment.java”分组显示，这里不再输出
    }
    // ======================== xuameng 播放详情采集（供播放页“详情”显示）END============================================================

}
