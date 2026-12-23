package xyz.doikki.videoplayer.exo;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.net.TrafficStats;
import android.util.Log;
import android.view.Surface;
import android.view.SurfaceHolder;
import androidx.annotation.NonNull;

import androidx.media3.common.PlaybackException;
import androidx.media3.common.PlaybackParameters;
import androidx.media3.common.Player;
import androidx.media3.common.Tracks;
import androidx.media3.common.VideoSize;
import androidx.media3.exoplayer.DefaultLoadControl;
import androidx.media3.exoplayer.RenderersFactory;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.LoadControl;
import androidx.media3.exoplayer.source.MediaSource;
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector;
import androidx.media3.exoplayer.trackselection.TrackSelectionArray;
import androidx.media3.exoplayer.DefaultRenderersFactory;
import androidx.media3.ui.PlayerView;
import androidx.media3.ui.SubtitleView;   //xuameng用于显示字幕
import androidx.media3.common.text.Cue;   //xuameng用于显示字幕
import androidx.media3.ui.CaptionStyleCompat;
import android.graphics.Color;
import com.github.tvbox.osc.util.HawkConfig;  //xuameng EXO解码
import com.orhanobut.hawk.Hawk; //xuameng EXO解码
import com.github.tvbox.osc.util.AudioTrackMemory;  //xuameng记忆选择音轨
import com.github.tvbox.osc.base.App;  //xuameng 提示消息
import io.github.anilbeesetti.nextlib.media3ext.ffdecoder.NextRenderersFactory; //xuameng  NextRenderers

import android.util.Log; //xuameng音乐播放动画

import java.util.List;   //xuameng用于显示字幕
import java.util.Map;
import java.util.ArrayList; //xuameng 用于PGS 等位图字幕缩放

import xyz.doikki.videoplayer.player.AbstractPlayer;
import xyz.doikki.videoplayer.util.PlayerUtils;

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
    private static AudioTrackMemory memory;    //xuameng记忆选择音轨
	private SubtitleView mExoSubtitleView; // 用于显示ExoPlayer内置字幕

    private int errorCode = -100;
    private String mLastUri;   //xuameng 上次播放地址
    private Map<String, String> mLastHeaders;  //xuameng 上次头部
    private int mRetryCount = 0; // xuameng当前重试次数
    private static final int MAX_RETRY_COUNT = 3; // xuameng最大重试次数

    public ExoMediaPlayer(Context context) {
        mAppContext = context.getApplicationContext();
        mMediaSourceHelper = ExoMediaSourceHelper.getInstance(context);
    }

    @Override
    public void initPlayer() {
        // xuameng释放旧实例
        if (mMediaPlayer != null) {
            mMediaPlayer.removeListener(this);
            mMediaPlayer.release();
        }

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
            mRenderersFactory = new NextRenderersFactory(mAppContext)
                    .setEnableDecoderFallback(true)
                    .setExtensionRendererMode(
                            NextRenderersFactory.EXTENSION_RENDERER_MODE_PREFER
                    );
        } else {
            // 硬解场景 DefaultRenderersFactory 加 ffmpeg扩展
            mRenderersFactory = new DefaultRenderersFactory(mAppContext)
                    .setEnableDecoderFallback(true)
                    .setExtensionRendererMode(
                            DefaultRenderersFactory.EXTENSION_RENDERER_MODE_PREFER
                    );
        }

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

        setOptions();
        mMediaPlayer.addListener(this);
    }

    public DefaultTrackSelector getTrackSelector() {
        return mTrackSelector;
    }

    @Override
    public void setDataSource(String path, Map<String, String> headers) {
        mLastUri = path;   //xuameng 记录上次播放地址
        mLastHeaders = headers;  //xuameng 记录上次头部
        mMediaSource = mMediaSourceHelper.getMediaSource(path, headers, false, errorCode);
    }

    @Override
    public void setDataSource(AssetFileDescriptor fd) {
        //no support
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
            mMediaPlayer.removeListener(this);
            mMediaPlayer.release();
            mMediaPlayer = null;
        }

        mIsPreparing = false;
        mSpeedPlaybackParameters = null;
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
    }

    @Override
    public void onPlaybackStateChanged(int playbackState) {
        if (mPlayerEventListener == null) return;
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

        if (errorCode == 5001 || errorCode == 5002 || errorCode == 4001 || errorCode == 4002 || errorCode == 4003){
            memory.getInstance(mAppContext).deleteExoTrack(progressKey);   //xuameng删除记忆音轨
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
            CaptionStyleCompat style = new CaptionStyleCompat(
            Color.WHITE,        // 文字颜色
            Color.TRANSPARENT,  // 背景颜色（透明）
            Color.TRANSPARENT,  // 窗口颜色（也设为透明）
            CaptionStyleCompat.EDGE_TYPE_OUTLINE, // 边缘类型为轮廓
            Color.BLACK,        // 边缘颜色（黑色边框）
            null                // 字体族
            );
            subtitleView.setApplyEmbeddedFontSizes(false);  //xuameng 可以调整非图形字幕的字体大小
            subtitleView.setStyle(style);
        }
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

}
