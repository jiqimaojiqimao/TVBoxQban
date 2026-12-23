package xyz.doikki.videoplayer.exo;

import android.content.Context;
import android.os.Handler;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.media3.common.Format;
import androidx.media3.common.MimeTypes;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.exoplayer.mediacodec.MediaCodecInfo;
import androidx.media3.exoplayer.mediacodec.MediaCodecSelector;
import androidx.media3.exoplayer.mediacodec.MediaCodecUtil;
import androidx.media3.exoplayer.video.MediaCodecVideoRenderer;
import androidx.media3.exoplayer.video.VideoRendererEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 认识 Dolby Vision Profile 5 的视频渲染器。
 *
 * 与原来的做法（在 MediaCodecSelector 里把 video/dolby-vision 无脑改写成 video/hevc）相比，
 * 本类把“降级”这件事挪到了能拿到完整 {@link Format} 的位置 ——
 * {@link MediaCodecVideoRenderer#getDecoderInfos(MediaCodecSelector, Format, boolean)}，
 * 因此可以精确区分 Dolby Vision 的各个 profile：
 *
 * 1. 先完全交给 Media3 自己的逻辑。设备存在杜比视界解码器时会直接选中它；
 *    其它编码格式（H.264 / HEVC / AV1 等，以及 Profile 7 / 8 这类带兼容基础层的杜比视界）
 *    也全部沿用 Media3 原有行为，不受本类任何影响。
 * 2. 只有在“Media3 一个解码器都选不出来 + 轨道确实是 Profile 5（dvhe.05 / dvh1.05）”
 *    时，才回退到支持 HEVC Main10 的硬件解码器。
 *
 * 注意：这一步只解决“能播出来、不再影响其它格式”。Profile 5 的像素是 IPT-PQ-c2 色彩，
 * 直接当 YCbCr 解码出来一定偏紫偏绿；要做到不偏色，还需要在渲染层补一条 GPU 色彩管线
 * （解码输出先落到 SurfaceTexture、取原始 YUV 码值、按 RPU 重建后色调映射到 SDR）。
 */
@UnstableApi
public class DvProfile5VideoRenderer extends MediaCodecVideoRenderer {

    private static final String TAG = "DvProfile5Renderer";

    /**
     * HEVC 的 MIME 类型。
     *
     * 这里刻意用字符串字面量而不是 {@link MimeTypes} 里的常量：androidx.media3.common.MimeTypes
     * 在不同版本里这个常量的名字并不一致（多数版本叫 VIDEO_H265，只有部分版本才额外提供
     * VIDEO_HEVC），依赖其中一个名字会在某些版本上出现 “cannot find symbol” 编译错误。
     * 直接用 MIME 字符串可以跨版本编译通过。
     */
    private static final String MIME_VIDEO_HEVC = "video/hevc";

    /** Dolby Vision 的 MIME 类型，同样用字面量以避免版本差异。 */
    private static final String MIME_VIDEO_DOLBY_VISION = "video/dolby-vision";

    @SuppressWarnings("deprecation") // MediaCodecVideoRenderer 的旧构造函数仍在维护，Media3 保留用于自定义渲染器
    public DvProfile5VideoRenderer(
            Context context,
            MediaCodecSelector mediaCodecSelector,
            long allowedJoiningTimeMs,
            boolean enableDecoderFallback,
            @Nullable Handler eventHandler,
            @Nullable VideoRendererEventListener eventListener,
            int maxDroppedFramesToNotify) {
        super(
                context,
                mediaCodecSelector,
                allowedJoiningTimeMs,
                enableDecoderFallback,
                eventHandler,
                eventListener,
                maxDroppedFramesToNotify
        );
    }

    /**
     * 解码器选择。mediaCodecSelector 只拿得到 sampleMimeType，而这里的 format 是完整的，
     * Profile 号就在 format.codecs 里，所以判断放在这一层才对。
     */
    @Override
    protected List<MediaCodecInfo> getDecoderInfos(
            @NonNull MediaCodecSelector mediaCodecSelector,
            @NonNull Format format,
            boolean requiresSecureDecoder) throws MediaCodecUtil.DecoderQueryException {

        // 1) 先走 Media3 自己的选择：有杜比视界解码器就直接用；其它格式也完全按原样处理。
        List<MediaCodecInfo> decoderInfos =
                super.getDecoderInfos(mediaCodecSelector, format, requiresSecureDecoder);
        if (decoderInfos != null && !decoderInfos.isEmpty()) {
            return decoderInfos;
        }
        List<MediaCodecInfo> empty = new ArrayList<>();

        if (!MIME_VIDEO_DOLBY_VISION.equals(format.sampleMimeType)) {
            return decoderInfos == null ? empty : decoderInfos;
        }

        // 2) 只剩杜比视界、且 Media3 选不出解码器。只有 Profile 5 需要特殊照顾：
        //    Profile 7 / 8 带 HDR10 兼容基础层，Media3 自己会走替代解码器；
        //    这里再兜一层，且绝不采用“任何杜比视界都塞给 HEVC”的做法。
        if (!isDolbyVisionProfile5(format)) {
            Log.d(TAG, "杜比视界但非 Profile 5，交回 Media3 默认逻辑: codecs=" + format.codecs);
            return decoderInfos == null ? empty : decoderInfos;
        }

        // 3) Profile 5：本体就是单层 HEVC Main10 码流，设备缺的是色彩还原能力而不是解码能力，
        //    所以挑支持 Main10 的 HEVC 硬件解码器。
        List<MediaCodecInfo> hevcInfos = mediaCodecSelector.getDecoderInfos(
                MIME_VIDEO_HEVC,
                requiresSecureDecoder,
                /* requiresTunnelingDecoder= */ false
        );
        if (hevcInfos == null || hevcInfos.isEmpty()) {
            Log.w(TAG, "Profile 5 未找到 HEVC 解码器，交给 FFmpeg 软解兜底");
            return empty;
        }

        List<MediaCodecInfo> main10Infos = new ArrayList<>();
        for (MediaCodecInfo info : hevcInfos) {
            if (supportsHevcMain10(info)) {
                main10Infos.add(info);
            }
        }
        if (main10Infos.isEmpty()) {
            Log.w(TAG, "Profile 5 未找到支持 HEVC Main10 的解码器，交给 FFmpeg 软解兜底");
            return empty;
        }

        Log.d(TAG, "Profile 5 回退到 HEVC Main10 解码器: " + main10Infos.get(0).name);
        return main10Infos;
    }

    /**
     * 判断轨道是否为 Dolby Vision Profile 5。
     * codecs 形如 [编解码].[profile].[level]：编解码为 dvhe / dvh1（HEVC）、dvav / dva1（AVC），
     * 第二段是两位十进制 profile 号，05 即 Profile 5。
     */
    public static boolean isDolbyVisionProfile5(Format format) {
        if (format == null) {
            return false;
        }
        String codecs = format.codecs;
        if (codecs == null) {
            return false;
        }

        // HLS 的 SUPPLEMENTAL-CODECS 可能形如 "dvh1.08.07/db4h"，先切掉 "/" 后面的部分
        int slash = codecs.indexOf('/');
        if (slash >= 0) {
            codecs = codecs.substring(0, slash);
        }
        codecs = codecs.trim().toLowerCase(Locale.US);

        if (!(codecs.startsWith("dvhe") || codecs.startsWith("dvh1")
                || codecs.startsWith("dvav") || codecs.startsWith("dva1"))) {
            return false;
        }

        String[] parts = codecs.split("\\.");   // 必须写成 "\\."，split(".") 是按任意字符切分
        if (parts.length < 2) {
            return false;
        }
        try {
            return Integer.parseInt(parts[1]) == 5;   // "05" -> 5
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * 解码器能力里是否声明了 HEVC Main10（含 HDR10 / HDR10+ 两种变体）。
     * 没有声明任何 profile 的解码器不排斥，与 Media3 的软匹配策略保持一致。
     * 若你的 compileSdk 低于 29，可去掉 HEVCProfileMain10HDR10Plus 一项。
     */
    private static boolean supportsHevcMain10(MediaCodecInfo info) {
        android.media.MediaCodecInfo.CodecCapabilities capabilities = info.capabilities;
        if (capabilities == null
                || capabilities.profileLevels == null
                || capabilities.profileLevels.length == 0) {
            return true;
        }
        for (android.media.MediaCodecInfo.CodecProfileLevel level : capabilities.profileLevels) {
            if (level.profile == android.media.MediaCodecInfo.CodecProfileLevel.HEVCProfileMain10
                    || level.profile == android.media.MediaCodecInfo.CodecProfileLevel.HEVCProfileMain10HDR10
                    || level.profile == android.media.MediaCodecInfo.CodecProfileLevel.HEVCProfileMain10HDR10Plus) {
                return true;
            }
        }
        return false;
    }
}
