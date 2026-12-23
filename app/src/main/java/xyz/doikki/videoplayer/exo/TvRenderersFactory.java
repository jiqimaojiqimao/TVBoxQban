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
 * xuameng TV 专用 RenderersFactory：
 *
 * <p>- 音频：FFmpeg 永远优先
 * <p>- 视频：MediaCodec 优先（使用能识别 Dolby Vision Profile 5 的渲染器），硬解都不行时才使用
 *    FFmpeg 软解兜底
 *
 * <p>与旧版的差别：不再用自定义 MediaCodecSelector 把 video/dolby-vision 一律改写成 video/hevc。
 * Media3 1.12.0 起，杜比视界轨道的解码器会按“是否真的支持该格式的 profile”二次过滤，改写 MIME
 * 这种做法已经失效（Profile 5 会被过滤为空，表现为没画面），同时还会绕过设备本来就有的杜比视界
 * 解码器、连累 Profile 7/8。现在把这件事交给 {@link DvProfile5VideoRenderer} 只对 Profile 5 处理。
 */
@UnstableApi
public class TvRenderersFactory extends NextRenderersFactory {

    /** 与 Media3 默认值保持一致 */
    private static final int DEFAULT_MAX_DROPPED_FRAMES = 50;

    /** Media3 默认视频渲染器的类名，用于在渲染器列表里定位并替换它 */
    private static final String BASE_MEDIA_CODEC_VIDEO_RENDERER =
            "androidx.media3.exoplayer.video.MediaCodecVideoRenderer";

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
        // 先按默认逻辑建好渲染器。Media3 1.12.0 里创建它的方法是 private，没法重写，
        // 所以这里建完再把它换成能识别 Profile 5 的实现。
        super.buildVideoRenderers(
                context,
                EXTENSION_RENDERER_MODE_OFF,
                mediaCodecSelector,
                enableDecoderFallback,
                eventHandler,
                eventListener,
                allowedVideoJoiningTimeMs,
                out
        );

        DvProfile5VideoRenderer dvRenderer = new DvProfile5VideoRenderer(
                context,
                getCodecAdapterFactory(),
                mediaCodecSelector,
                allowedVideoJoiningTimeMs,
                enableDecoderFallback,
                eventHandler,
                eventListener,
                DEFAULT_MAX_DROPPED_FRAMES
        );

        int index = indexOfBaseVideoRenderer(out);
        if (index >= 0) {
            out.set(index, dvRenderer);
        } else {
            // 父类没有放入标准 MediaCodec 视频渲染器时，自己放在最前面
            out.add(0, dvRenderer);
        }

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

    /**
     * 找到父类放入的标准 MediaCodec 视频渲染器。用类名精确匹配，避免误替换 FFmpeg 软解渲染器
     * 或其它子类。
     */
    private static int indexOfBaseVideoRenderer(ArrayList<Renderer> renderers) {
        for (int i = 0; i < renderers.size(); i++) {
            Renderer renderer = renderers.get(i);
            if (BASE_MEDIA_CODEC_VIDEO_RENDERER.equals(renderer.getClass().getName())) {
                return i;
            }
        }
        return -1;
    }
}
