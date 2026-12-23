package xyz.doikki.videoplayer.exo;

import android.content.Context;
import android.media.MediaCodecInfo.CodecProfileLevel;
import android.media.MediaFormat;
import android.os.Handler;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.media3.common.C;
import androidx.media3.common.Format;
import androidx.media3.common.MimeTypes;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.exoplayer.RendererCapabilities;
import androidx.media3.exoplayer.mediacodec.MediaCodecAdapter;
import androidx.media3.exoplayer.mediacodec.MediaCodecInfo;
import androidx.media3.exoplayer.mediacodec.MediaCodecSelector;
import androidx.media3.exoplayer.mediacodec.MediaCodecUtil;
import androidx.media3.exoplayer.video.MediaCodecVideoRenderer;
import androidx.media3.exoplayer.video.VideoRendererEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * TV 专用视频渲染器，配合 Media3 1.12.0 及以上版本使用。
 *
 * <p>Media3 从 1.12.0 起，杜比视界（Dolby Vision）轨道的解码器选择会二次核对“解码器是否真的支持该
 * 格式的 profile”。Profile 5 不在可映射到 HEVC/AVC 替代 MIME 的范围内，所以在不支持杜比视界的设备
 * 上候选解码器会被全部过滤为空：轨道被判定为不受支持，表现为有声音、没画面。
 *
 * <p>本类只做一件事：当轨道确实是 Profile 5、且常规路径拿不到解码器时，按 video/hevc 自己取
 * HEVC 解码器，并把该轨道报告为可支持。Profile 7、Profile 8 以及所有非杜比视界格式，完全沿用
 * Media3 的默认行为，不做任何改写。
 *
 * <p>注意：Profile 5 的像素是 IPT-PQ-c2，用普通 HEVC 解码器解出来颜色会偏紫偏绿。本类解决的是
 * “没有画面”，不解决偏色；要还原颜色需要在渲染层另做 GPU 色彩转换。
 */
@UnstableApi
public class DvProfile5VideoRenderer extends MediaCodecVideoRenderer {

    /**
     * Media3 1.12.0 已为 MediaCodecVideoRenderer 提供 Builder，下面这个公开构造函数被标记为废弃，
     * 但仍可正常使用。升级到 1.13 之前可按官方 Builder 迁移，本类当前保留构造函数以保证兼容。
     */
    @SuppressWarnings("deprecation")
    public DvProfile5VideoRenderer(
            @NonNull Context context,
            @NonNull MediaCodecAdapter.Factory codecAdapterFactory,
            @NonNull MediaCodecSelector mediaCodecSelector,
            long allowedVideoJoiningTimeMs,
            boolean enableDecoderFallback,
            @Nullable Handler eventHandler,
            @Nullable VideoRendererEventListener eventListener,
            int maxDroppedFramesToNotify) {
        super(
                context,
                codecAdapterFactory,
                mediaCodecSelector,
                allowedVideoJoiningTimeMs,
                enableDecoderFallback,
                eventHandler,
                eventListener,
                maxDroppedFramesToNotify);
    }

    /**
     * 常规路径（含原生杜比视界解码器、Media3 的替代 MIME 回退）判定为“不支持该子类型”时，
     * 对 Profile 5 改报“可用 HEVC 解码器兜底”，否则轨道会在选轨阶段被直接丢掉。
     * 硬件加速能力按兜底所用首选解码器是否硬件解码来上报，软解设备不会被误报为硬解。
     * 其它格式一律原样返回。
     */
    @Override
    protected int supportsFormat(
            @NonNull MediaCodecSelector mediaCodecSelector, @NonNull Format format)
            throws MediaCodecUtil.DecoderQueryException {
        int capabilities = super.supportsFormat(mediaCodecSelector, format);
        if (!isDolbyVisionProfile5(format)) {
            return capabilities;
        }
        if (RendererCapabilities.getFormatSupport(capabilities) != C.FORMAT_UNSUPPORTED_SUBTYPE) {
            // 已能选出解码器（例如设备本身有杜比视界解码器），保持原样
            return capabilities;
        }
        List<MediaCodecInfo> hevcDecoderInfos = getHevcDecoderInfos(mediaCodecSelector, false);
        if (hevcDecoderInfos.isEmpty()) {
            // 连 HEVC 解码器都没有的设备，不要谎报支持
            return capabilities;
        }
        // 列表已按“硬件优先、其次 10 bit”排好序，取首选判断硬件加速能力
        MediaCodecInfo preferred = hevcDecoderInfos.get(0);
        int hardwareAcceleration =
                (preferred.hardwareAccelerated && !preferred.softwareOnly)
                        ? RendererCapabilities.HARDWARE_ACCELERATION_SUPPORTED
                        : RendererCapabilities.HARDWARE_ACCELERATION_NOT_SUPPORTED;
        return RendererCapabilities.create(
                C.FORMAT_HANDLED,
                RendererCapabilities.ADAPTIVE_NOT_SEAMLESS,
                RendererCapabilities.TUNNELING_NOT_SUPPORTED,
                hardwareAcceleration,
                RendererCapabilities.DECODER_SUPPORT_FALLBACK_MIMETYPE);
    }

    /**
     * 1.12.0 起杜比视界轨道会按“解码器是否支持该格式”二次过滤，Profile 5 过滤后必然为空。
     * 这里在默认结果为空且确实是 Profile 5 时，自己按 video/hevc 取解码器；其余情况不动。
     */
    @Override
    protected List<MediaCodecInfo> getDecoderInfos(
            @NonNull MediaCodecSelector mediaCodecSelector,
            @NonNull Format format,
            boolean requiresSecureDecoder)
            throws MediaCodecUtil.DecoderQueryException {
        List<MediaCodecInfo> decoderInfos =
                super.getDecoderInfos(mediaCodecSelector, format, requiresSecureDecoder);
        if (!decoderInfos.isEmpty() || !isDolbyVisionProfile5(format)) {
            return decoderInfos;
        }
        return getHevcDecoderInfos(mediaCodecSelector, requiresSecureDecoder);
    }

    /**
     * 交给普通 HEVC 解码器时，Media3 会按 format 里的杜比视界信息写入 MediaFormat.KEY_PROFILE，
     * 部分机型 configure 会因此失败。这里同时清掉 sampleMimeType 与 codecs，确保无论 Media3 从哪个
     * 字段解析 profile，都不会再写入杜比视界的 profile。
     */
    @Override
    protected MediaFormat getMediaFormat(
            @NonNull Format format,
            @NonNull String codecMimeType,
            @NonNull CodecMaxValues codecMaxValues,
            float codecOperatingRate,
            boolean deviceNeedsNoPostProcessWorkaround,
            int tunnelingAudioSessionId) {
        if (isDolbyVisionProfile5(format) && MimeTypes.VIDEO_H265.equals(codecMimeType)) {
            Format hevcFormat = format.buildUpon()
                    .setSampleMimeType(MimeTypes.VIDEO_H265)
                    .setCodecs(null)
                    .build();
            return super.getMediaFormat(
                    hevcFormat,
                    codecMimeType,
                    codecMaxValues,
                    codecOperatingRate,
                    deviceNeedsNoPostProcessWorkaround,
                    tunnelingAudioSessionId);
        }
        return super.getMediaFormat(
                format,
                codecMimeType,
                codecMaxValues,
                codecOperatingRate,
                deviceNeedsNoPostProcessWorkaround,
                tunnelingAudioSessionId);
    }

    /** 是否是 Dolby Vision Profile 5 */
    static boolean isDolbyVisionProfile5(@Nullable Format format) {
        return getDolbyVisionProfile(format) == 5;
    }

    /**
     * 从 codecs 字符串取杜比视界 profile 号，取不到返回 -1。
     * 形如 dvhe.05.06 / dvh1.05.07 / dvav.05.XX / dav1.10.XX，profile 恒为第二位。
     * codecs 可能是逗号分隔的多段（如 "hvc1.2.4.L120.xx,dvhe.05.06"），逐段查找杜比视界段。
     */
    static int getDolbyVisionProfile(@Nullable Format format) {
        if (format == null || !MimeTypes.VIDEO_DOLBY_VISION.equals(format.sampleMimeType)) {
            return -1;
        }
        String codecs = format.codecs;
        if (codecs == null) {
            return -1;
        }
        for (String segment : codecs.split(",")) {
            int profile = parseDolbyVisionProfileSegment(segment);
            if (profile >= 0) {
                return profile;
            }
        }
        return -1;
    }

    /** 解析单个 codecs 段，不是杜比视界段时返回 -1 */
    private static int parseDolbyVisionProfileSegment(@Nullable String codecs) {
        if (codecs == null) {
            return -1;
        }
        // 剥掉 HLS 的 SUPPLEMENTAL-CODECS 附加串，例如 "dvh1.08.07/db4h"
        int slashIndex = codecs.indexOf('/');
        if (slashIndex >= 0) {
            codecs = codecs.substring(0, slashIndex);
        }
        codecs = codecs.trim().toLowerCase(Locale.US);
        // dav1 为 AV1 编码的杜比视界（Profile 10），同样纳入识别
        if (!codecs.startsWith("dvhe") && !codecs.startsWith("dvh1")
                && !codecs.startsWith("dvav") && !codecs.startsWith("dva1")
                && !codecs.startsWith("dav1")) {
            return -1;
        }
        // 注意必须写 "\\."，split(".") 是按任意字符切分
        String[] parts = codecs.split("\\.");
        if (parts.length < 2) {
            return -1;
        }
        try {
            return Integer.parseInt(parts[1]);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /**
     * 直接按 video/hevc 查询解码器，绕开 Media3 针对 video/dolby-vision 的格式支持过滤。
     * 排序上优先硬件解码器、其次支持 Main10 的（Profile 5 基础层是 10 bit），
     * 但不做过严过滤，避免把可用设备筛空。
     */
    private static List<MediaCodecInfo> getHevcDecoderInfos(
            MediaCodecSelector mediaCodecSelector, boolean requiresSecureDecoder)
            throws MediaCodecUtil.DecoderQueryException {
        List<MediaCodecInfo> decoderInfos = new ArrayList<>(
                mediaCodecSelector.getDecoderInfos(
                        MimeTypes.VIDEO_H265,
                        requiresSecureDecoder,
                        /* requiresTunnelingDecoder= */ false));
        Collections.sort(
                decoderInfos,
                new Comparator<MediaCodecInfo>() {
                    @Override
                    public int compare(MediaCodecInfo left, MediaCodecInfo right) {
                        return score(right) - score(left);
                    }
                });
        return decoderInfos;
    }

    private static int score(MediaCodecInfo info) {
        int score = (info.hardwareAccelerated && !info.softwareOnly) ? 2 : 0;
        if (supportsMain10(info)) {
            score += 1;
        }
        return score;
    }

    private static boolean supportsMain10(MediaCodecInfo info) {
        if (info.capabilities == null || info.capabilities.profileLevels == null) {
            return false;
        }
        for (CodecProfileLevel profileLevel : info.capabilities.profileLevels) {
            int profile = profileLevel.profile;
            if (profile == CodecProfileLevel.HEVCProfileMain10
                    || profile == CodecProfileLevel.HEVCProfileMain10HDR10
                    || profile == CodecProfileLevel.HEVCProfileMain10HDR10Plus) {
                return true;
            }
        }
        return false;
    }
}
