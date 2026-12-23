package xyz.doikki.videoplayer.exo;

import android.content.Context;
import android.os.Handler;

import androidx.annotation.NonNull;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.exoplayer.Renderer;
import androidx.media3.exoplayer.audio.AudioRendererEventListener;
import androidx.media3.exoplayer.audio.AudioSink;
import androidx.media3.exoplayer.mediacodec.MediaCodecSelector;
import androidx.media3.exoplayer.video.VideoRendererEventListener;

import io.github.anilbeesetti.nextlib.media3ext.ffdecoder.FfmpegAudioRenderer;
import io.github.anilbeesetti.nextlib.media3ext.ffdecoder.FfmpegVideoRenderer;
import io.github.anilbeesetti.nextlib.media3ext.ffdecoder.NextRenderersFactory;

import java.util.ArrayList;

/**
 * TV 专用 RenderersFactory：
 * - 音频：FFmpeg 永远优先
 * - 视频：MediaCodec 优先，硬解失败才使用 FFmpeg 软解兜底
 * - Dolby Vision：杜比视界解码器优先，只有 Profile 5 且设备没有杜比视界解码器时
 *   才回退到 HEVC Main10，其它格式一律沿用 Media3 默认行为
 *
 * 与原版的关键区别：不再使用“把 video/dolby-vision 无脑改写成 video/hevc”的
 * MediaCodecSelector（那种写法既会漏判 Profile 5，又会把所有杜比视界片源都塞给 HEVC 解码器，
 * 影响本来能正常走杜比视界路径的设备），改为由 {@link DvProfile5VideoRenderer} 在能拿到
 * 完整 Format 的 getDecoderInfos 里精确判断。
 */
@UnstableApi
public class TvRenderersFactory extends NextRenderersFactory {

    /** 与旧版 ExoPlayer 默认值保持一致 */
    private static final int DEFAULT_MAX_DROPPED_FRAMES = 50;

    public TvRenderersFactory(Context context) {
        super(context);
        setExtensionRendererMode(EXTENSION_RENDERER_MODE_OFF);
        setEnableDecoderFallback(true);
    }

    @Override
    protected void buildAudioRenderers(
            @NonNull Context context,
            int extensionRendererMode,
            @NonNull MediaCodecSelector mediaCodecSelector,
            boolean enableDecoderFallback,
            @NonNull AudioSink audioSink,
            @NonNull Handler eventHandler,
            @NonNull AudioRendererEventListener eventListener,
            @NonNull ArrayList<Renderer> out
    ) {
        super.buildAudioRenderers(
                context,
                EXTENSION_RENDERER_MODE_OFF,
                mediaCodecSelector,
                enableDecoderFallback,
                audioSink,
                eventHandler,
                eventListener,
                out
        );

        // 音频 FFmpeg 永远优先
        try {
            out.add(
                    0,
                    new FfmpegAudioRenderer(
                            eventHandler,
                            eventListener,
                            audioSink
                    )
            );
        } catch (Exception ignored) {
            // FFmpeg so 未加载时忽略
        }
    }

    @Override
    protected void buildVideoRenderers(
            @NonNull Context context,
            int extensionRendererMode,
            @NonNull MediaCodecSelector mediaCodecSelector,
            boolean enableDecoderFallback,
            @NonNull Handler eventHandler,
            @NonNull VideoRendererEventListener eventListener,
            long allowedVideoJoiningTimeMs,
            @NonNull ArrayList<Renderer> out
    ) {
        // 这里不再调用 super.buildVideoRenderers()：DefaultRenderersFactory 内部创建的是
        // 标准 MediaCodecVideoRenderer，拿不到 Profile 号，无法区分 Profile 5。
        // 换成同样基于 MediaCodecVideoRenderer、但重写了 getDecoderInfos 的
        // DvProfile5VideoRenderer，其余行为（VideoSink、隧道解码、动态分辨率等）完全一致。
        out.add(new DvProfile5VideoRenderer(
                context,
                mediaCodecSelector,
                allowedVideoJoiningTimeMs,
                enableDecoderFallback,
                eventHandler,
                eventListener,
                DEFAULT_MAX_DROPPED_FRAMES
        ));

        // FFmpeg 视频软解兜底（排在最后）
        try {
            out.add(
                    new FfmpegVideoRenderer(
                            allowedVideoJoiningTimeMs,
                            eventHandler,
                            eventListener,
                            DEFAULT_MAX_DROPPED_FRAMES
                    )
            );
        } catch (Exception ignored) {
            // FFmpeg so 未加载时忽略
        }
    }
}
