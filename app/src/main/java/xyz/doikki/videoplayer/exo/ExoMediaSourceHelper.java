package xyz.doikki.videoplayer.exo;

import android.content.Context;
import android.net.Uri;
import android.text.TextUtils;
import android.util.Log;   //xuameng EXO外挂字幕编码归一

import androidx.media3.common.C;
import androidx.media3.common.Format;   //xuameng EXO外挂字幕编码归一
import androidx.media3.common.MediaItem;
import androidx.media3.common.MimeTypes;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.util.Util;
import androidx.media3.database.StandaloneDatabaseProvider;
import androidx.media3.datasource.DataSource;
import androidx.media3.datasource.DefaultDataSource;
import androidx.media3.datasource.cache.Cache;
import androidx.media3.datasource.cache.CacheDataSource;
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor;
import androidx.media3.datasource.cache.SimpleCache;
import androidx.media3.datasource.rtmp.RtmpDataSource;
import androidx.media3.exoplayer.dash.DashMediaSource;
import androidx.media3.exoplayer.hls.HlsMediaSource;
import androidx.media3.exoplayer.rtsp.RtspMediaSource;
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory;
import androidx.media3.exoplayer.source.MediaSource;
import androidx.media3.exoplayer.source.ProgressiveMediaSource;
import java.util.function.Consumer;   //xuameng EXO外挂字幕编码归一
import androidx.media3.extractor.DefaultExtractorsFactory;
import androidx.media3.extractor.ExtractorsFactory;
import androidx.media3.extractor.text.CuesWithTiming;   //xuameng EXO外挂字幕编码归一
import androidx.media3.extractor.text.DefaultSubtitleParserFactory;   //xuameng EXO外挂字幕编码归一
import androidx.media3.extractor.text.SubtitleParser;   //xuameng EXO外挂字幕编码归一
import androidx.media3.extractor.ts.DefaultTsPayloadReaderFactory;
import androidx.media3.extractor.ts.TsExtractor;
import kotlin.jvm.functions.Function1;   //xuameng EXO外挂字幕编码归一(ASS脚本转换钩子)

import com.github.tvbox.osc.util.FileUtils;

import java.io.File;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;   //xuameng EXO外挂字幕编码归一
import java.nio.charset.CharacterCodingException;   //xuameng EXO外挂字幕编码归一
import java.nio.charset.Charset;   //xuameng EXO外挂字幕编码归一
import java.nio.charset.CodingErrorAction;   //xuameng EXO外挂字幕编码归一
import java.nio.charset.StandardCharsets;   //xuameng EXO外挂字幕编码归一
import java.util.Arrays;   //xuameng EXO外挂字幕编码归一
import java.util.Collections;
import java.util.Map;

import io.github.anilbeesetti.nextlib.media3ext.ffdecoder.FfmpegSubtitleExtractorsFactory;
import io.github.anilbeesetti.nextlib.media3ext.ffdecoder.FfmpegSubtitleSourceKt;

import com.google.androidx.media3.exoplayer.ext.okhttp.OkHttpDataSource;
import okhttp3.OkHttpClient;

public final class ExoMediaSourceHelper {

    private static volatile ExoMediaSourceHelper sInstance;

    private final String mUserAgent;
    private final Context mAppContext;
    private OkHttpDataSource.Factory mHttpDataSourceFactory;
    private OkHttpClient mOkClient = null;
    private Cache mCache;

    // xuameng 软解时启用 nextlib 字幕链：内嵌 ASS/SSA 交给 libass，内嵌 PGS/VobSub/DVB 交给 FFmpeg 位图解码
    private boolean mNextlibSubtitleEnabled = false;
    // xuameng 当前外挂字幕：只能挂在播放条目上，两套字幕链各按自己的方式接管
    private Uri mExternalSubtitleUri;
    private String mExternalSubtitleMime;

    // xuameng 外挂字幕轨标识：挂在 SubtitleConfiguration 上，重建后靠它把新轨选中
    public static final String EXTERNAL_SUBTITLE_ID = "xuameng_external_sub";

    private ExoMediaSourceHelper(Context context) {
        mAppContext = context.getApplicationContext();
        mUserAgent = Util.getUserAgent(mAppContext, mAppContext.getApplicationInfo().name);
    }

    public static ExoMediaSourceHelper getInstance(Context context) {
        if (sInstance == null) {
            synchronized (ExoMediaSourceHelper.class) {
                if (sInstance == null) {
                    sInstance = new ExoMediaSourceHelper(context);
                }
            }
        }
        return sInstance;
    }

    public void setOkClient(OkHttpClient client) {
        mOkClient = client;
    }

    /** xuameng 由播放器按当前解码方式设置：软解 true（nextlib 字幕链），硬解 false（Media3 官方字幕链） */
    public void setNextlibSubtitleEnabled(boolean enabled) {
        mNextlibSubtitleEnabled = enabled;
    }

    /** xuameng 设置外挂字幕：软解下 ASS/SSA 由 libass 渲染，SRT/VTT/TTML 交 Media3 解析 */
    public void setExternalSubtitle(Uri uri, String mimeType) {
        mExternalSubtitleUri = uri;
        mExternalSubtitleMime = mimeType;
    }

    /** xuameng 清除外挂字幕（切回内置字幕时用） */
    public void clearExternalSubtitle() {
        mExternalSubtitleUri = null;
        mExternalSubtitleMime = null;
    }

    public MediaSource getMediaSource(String uri) {
        return getMediaSource(uri, null, false);
    }

    public MediaSource getMediaSource(String uri, Map<String, String> headers) {
        return getMediaSource(uri, headers, false);
    }

    public MediaSource getMediaSource(String uri, boolean isCache) {
        return getMediaSource(uri, null, isCache);
    }

    public MediaSource getMediaSource(String uri, Map<String, String> headers, boolean isCache) {
        return getMediaSource(uri, headers, isCache, -1);
    }

    public MediaSource getMediaSource(String uri, Map<String, String> headers, boolean isCache, int errorCode) {
        Uri contentUri = Uri.parse(uri);
        if ("rtmp".equals(contentUri.getScheme())) {
            return new ProgressiveMediaSource.Factory(new RtmpDataSource.Factory())
                    .createMediaSource(MediaItem.fromUri(contentUri));
        } else if ("rtsp".equals(contentUri.getScheme())) {
            return new RtspMediaSource.Factory().createMediaSource(MediaItem.fromUri(contentUri));
        }
        int contentType = inferContentType(uri);
        DataSource.Factory factory;
        if (isCache) {
            factory = getCacheDataSourceFactory();
        } else {
            factory = getDataSourceFactory();
        }
        if (mHttpDataSourceFactory != null) {
            setHeaders(headers);
        }

        if (mNextlibSubtitleEnabled) {
            // xuameng 软解：统一走 Media3 媒体源工厂，字幕按格式各走各自的原生链
            // 内嵌 ASS/SSA → libass；内嵌 PGS/VobSub/DVB → FFmpeg 位图；外挂 ASS → libass；其余文本字幕 → Media3 解析
            ExtractorsFactory nextlibExtractors = new FfmpegSubtitleExtractorsFactory(
                    new DefaultExtractorsFactory()
                            .setTsExtractorFlags(DefaultTsPayloadReaderFactory.FLAG_ENABLE_HDMV_DTS_AUDIO_STREAMS)
                            .setTsExtractorTimestampSearchBytes(TsExtractor.DEFAULT_TIMESTAMP_SEARCH_BYTES * 3),
                    0);
            // xuameng DefaultMediaSourceFactory 是 final 类，且没有 setHlsFactory/setDashFactory，
            // 自定义 HLS/DASH 子工厂无法注入；HLS 切片快速重试策略仍可由 setLoadErrorHandlingPolicy 传下去。
            DefaultMediaSourceFactory nextlibFactory = new DefaultMediaSourceFactory(factory, nextlibExtractors)
                    .setLoadErrorHandlingPolicy(new HlsErrorHandlingPolicy());
            // xuameng 外挂文本字幕编码归一：GBK/GB18030 等非 UTF-8 的 SRT/VTT 在交给 Media3 解析器之前先转成 UTF-8；
            // 外挂 ASS/SSA 由 libass 直接读原始脚本，用脚本转换钩子在读之前转码；位图(PGS/VobSub)不做文本转换。
            SubtitleParser.Factory charsetParserFactory = new CharsetAwareSubtitleParserFactory(new DefaultSubtitleParserFactory());
            Function1<byte[], byte[]> assTransform = new Function1<byte[], byte[]>() {
                @Override
                public byte[] invoke(byte[] bytes) {
                    return toUtf8(bytes, 0, bytes.length);
                }
            };
            // xuameng 外挂字幕共享视频的请求头与缓存，必须传同一个数据源工厂
            MediaSource.Factory wrappedFactory = FfmpegSubtitleSourceKt.withFfmpegSubtitles(nextlibFactory, factory, charsetParserFactory, assTransform);
            boolean forceHls = errorCode == 3001 || errorCode == 3002 || errorCode == 3003 || errorCode == 3004 || errorCode == 2000
                    || errorCode == PlaybackException.ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED;
            // xuameng 显式带上容器类型：官方工厂只按 URI 后缀推断容器，?type=mpd 这类没扩展名的地址要它才建得出 DASH 源
            return wrappedFactory.createMediaSource(buildMediaItem(contentUri, forceHls, contentType));
        }

        if (mExternalSubtitleUri != null && !TextUtils.isEmpty(mExternalSubtitleMime)) {
            // xuameng 硬解下挂了外挂字幕：只有 Media3 官方工厂会读条目上的字幕配置并做 sidecar 合并，
            // 手写的 HLS/DASH/Progressive 工厂只认 uri，会把外挂字幕整条丢掉（表现为外挂没反应、内置列表也不新增）。
            // DefaultMediaSourceFactory 是 final 类且没有 setHlsFactory/setDashFactory，这段播放期间自定义的
            // TS 重同步提取器无法注入，走 Media3 官方 HLS 链；HLS 切片快速重试策略仍由 setLoadErrorHandlingPolicy 传下去。
            boolean forceHls = errorCode == 3001 || errorCode == 3002 || errorCode == 3003 || errorCode == 3004 || errorCode == 2000
                    || errorCode == PlaybackException.ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED;
            return new DefaultMediaSourceFactory(factory, getExtractorsFactory())
                    .setLoadErrorHandlingPolicy(new HlsErrorHandlingPolicy())
                    // xuameng 硬解外挂文本字幕编码归一：与软解同一套探测，GBK/GB18030 的 SRT/VTT/ASS 先转 UTF-8 再交 Media3 解析器，
                    // 否则 Media3 默认按 UTF-8 读取，中文必然乱码
                    .setSubtitleParserFactory(new CharsetAwareSubtitleParserFactory(new DefaultSubtitleParserFactory()))
                    // xuameng 同样显式带上容器类型，避免无扩展名的 DASH/HLS 地址被官方工厂当成普通文件源
                    .createMediaSource(buildMediaItem(contentUri, forceHls, contentType));
        }

        if (errorCode == 3001 || errorCode == 3002 || errorCode == 3003 || errorCode == 3004 || errorCode == 2000) {      // xuameng当错误码为3003时，强制使用 HLS 源进行播放
            return new HlsMediaSource.Factory(factory)
                    .setLoadErrorHandlingPolicy(new HlsErrorHandlingPolicy())  // xuameng HLS切片快速重试，兼容TS同步异常，并保留默认的错误暴露阈值和备用轨道回退。
                    .setAllowChunklessPreparation(true)
                    .setExtractorFactory(  //xuameng 在当前连接内继续读取TS不同步数据，避免每次同步异常都重新请求切片并兼顾MyHlsExtractorFactory。
                        new ResyncHlsExtractorFactory(
                            new MyHlsExtractorFactory()
                        )
                    )
                    .createMediaSource(buildMediaItem(contentUri, false));
        }

        if (errorCode == PlaybackException.ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED) {
            MediaItem.Builder builder = new MediaItem.Builder().setUri(uri);
            builder.setMimeType(MimeTypes.APPLICATION_M3U8);
            return new DefaultMediaSourceFactory(getDataSourceFactory(), getExtractorsFactory()).createMediaSource(buildMediaItem(contentUri, true));
        }
        switch (contentType) {
            case C.TYPE_DASH:
                return new DashMediaSource.Factory(factory).createMediaSource(buildMediaItem(contentUri, false));
            case C.TYPE_HLS:
                return new HlsMediaSource.Factory(factory)
                        .setLoadErrorHandlingPolicy(new HlsErrorHandlingPolicy())  // xuameng HLS切片快速重试，兼容TS同步异常，并保留默认的错误暴露阈值和备用轨道回退。
                        .setAllowChunklessPreparation(true)
                        .setExtractorFactory(  //xuameng 在当前连接内继续读取TS不同步数据，避免每次同步异常都重新请求切片并兼顾MyHlsExtractorFactory。
                            new ResyncHlsExtractorFactory(
                                new MyHlsExtractorFactory()
                            )
                        )
                        .createMediaSource(buildMediaItem(contentUri, false));
            default:
            case C.TYPE_OTHER:
                return new ProgressiveMediaSource.Factory(factory).createMediaSource(buildMediaItem(contentUri, false));
        }
    }

    private static MediaItem getMediaItem(String uri, int errorCode) {
        MediaItem.Builder builder = new MediaItem.Builder().setUri(Uri.parse(uri.trim().replace("\\", "")));
        if (errorCode == PlaybackException.ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED)
            builder.setMimeType(MimeTypes.APPLICATION_M3U8);
        return builder.build();
    }

    /** xuameng 构建播放条目：外挂字幕只能挂在这里，两套字幕链各按自己的方式接管 */
    private MediaItem buildMediaItem(Uri contentUri, boolean forceHls) {
        return buildMediaItem(contentUri, forceHls, C.TYPE_OTHER);
    }

    /** xuameng 构建播放条目（带容器类型）：官方 DefaultMediaSourceFactory 只按 URI 后缀推断容器，
     *  xxx?type=mpd / ?format=dash 这类没有扩展名的地址会被它当成普通文件源，mpd 直接就播不了。
     *  这里按自定义 inferContentType 的结论显式给出 mime，官方工厂才建得出 DASH/HLS 源 */
    private MediaItem buildMediaItem(Uri contentUri, boolean forceHls, int contentType) {
        MediaItem.Builder builder = new MediaItem.Builder().setUri(contentUri);
        if (forceHls || contentType == C.TYPE_HLS) {
            builder.setMimeType(MimeTypes.APPLICATION_M3U8);
        } else if (contentType == C.TYPE_DASH) {
            builder.setMimeType(MimeTypes.APPLICATION_MPD);
        }
        if (mExternalSubtitleUri != null && !TextUtils.isEmpty(mExternalSubtitleMime)) {
            builder.setSubtitleConfigurations(Collections.singletonList(
                    new MediaItem.SubtitleConfiguration.Builder(mExternalSubtitleUri)
                            .setMimeType(mExternalSubtitleMime)
                            .setId(EXTERNAL_SUBTITLE_ID)
                            .setLanguage("zh")   //xuameng 标注中文，让默认选择策略优先挑中这条外挂轨
                            .setSelectionFlags(C.SELECTION_FLAG_DEFAULT)
                            .build()));
        }
        return builder.build();
    }

    private static synchronized ExtractorsFactory getExtractorsFactory() {
        return new DefaultExtractorsFactory().setTsExtractorFlags(DefaultTsPayloadReaderFactory.FLAG_ENABLE_HDMV_DTS_AUDIO_STREAMS).setTsExtractorTimestampSearchBytes(TsExtractor.DEFAULT_TIMESTAMP_SEARCH_BYTES * 3);

    }

    private int inferContentType(String fileName) {
        fileName = fileName.toLowerCase();
        if (fileName.contains(".mpd") || fileName.contains("type=mpd") || fileName.contains("type=dash") || fileName.contains("format=mpd") || fileName.contains("format=dash")) { //xuameng   type=mpd有这样写的
            return C.TYPE_DASH;
        } else if (fileName.contains("m3u8") || fileName.contains("type=hls") || fileName.contains("format=hls")) {
            return C.TYPE_HLS;
        } else {
            return C.TYPE_OTHER;
        }
    }

    private DataSource.Factory getCacheDataSourceFactory() {
        if (mCache == null) {
            mCache = newCache();
        }
        return new CacheDataSource.Factory()
                .setCache(mCache)
                .setUpstreamDataSourceFactory(getDataSourceFactory())
                .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR);
    }

    private Cache newCache() {           //xuameng exo播放错误
        return new SimpleCache(
                new File(FileUtils.getCachePath() + "exo-video-cache"),//缓存目录
                new LeastRecentlyUsedCacheEvictor(512 * 1024 * 1024),//缓存大小，默认512M，使用LRU算法实现
                new StandaloneDatabaseProvider(mAppContext));
    }
    /**
     * Returns a new DataSource factory.
     *
     * @return A new DataSource factory.
     */
    private DataSource.Factory getDataSourceFactory() {
        return new DefaultDataSource.Factory(mAppContext, getHttpDataSourceFactory());
    }

    /**
     * Returns a new HttpDataSource factory.
     *
     * @return A new HttpDataSource factory.
     */
    private DataSource.Factory getHttpDataSourceFactory() {
        if (mHttpDataSourceFactory == null) {
            mHttpDataSourceFactory = new OkHttpDataSource.Factory(mOkClient)
                    .setUserAgent(mUserAgent)/*
                    .setAllowCrossProtocolRedirects(true)*/;
        }
        return mHttpDataSourceFactory;
    }

    private void setHeaders(Map<String, String> headers) {
        if (headers != null && headers.size() > 0) {
            //如果发现用户通过header传递了UA，则强行将HttpDataSourceFactory里面的userAgent字段替换成用户的
            if (headers.containsKey("User-Agent")) {
                String value = headers.remove("User-Agent");
                if (!TextUtils.isEmpty(value)) {
                    try {
                        Field userAgentField = mHttpDataSourceFactory.getClass().getDeclaredField("userAgent");
                        userAgentField.setAccessible(true);
                        userAgentField.set(mHttpDataSourceFactory, value.trim());
                    } catch (Exception e) {
                        //ignore
                    }
                }
            }
            for (String k : headers.keySet()) {
                String v = headers.get(k);
                if (v != null)
                    headers.put(k, v.trim());
            }
            mHttpDataSourceFactory.setDefaultRequestProperties(headers);
        }
    }

    public void setCache(Cache cache) {
        this.mCache = cache;
    }

    // ===== xuameng 外挂字幕编码归一：EXO 原生字幕链只按 UTF-8 解码，GBK/GB18030 字幕后必然乱码 =====

    /** xuameng 打包默认解析器：文本类外挂字幕在解析前统一转成 UTF-8，图形字幕(PGS/VobSub/DVB)原样交给各自的解析器 */
    private static final class CharsetAwareSubtitleParserFactory implements SubtitleParser.Factory {
        private final SubtitleParser.Factory delegate;

        CharsetAwareSubtitleParserFactory(SubtitleParser.Factory delegate) {
            this.delegate = delegate;
        }

        @Override
        public boolean supportsFormat(Format format) {
            return delegate.supportsFormat(format);
        }

        @Override
        public int getCueReplacementBehavior(Format format) {
            return delegate.getCueReplacementBehavior(format);
        }

        @Override
        public SubtitleParser create(Format format) {
            SubtitleParser parser = delegate.create(format);
            if (isTextSubtitleFormat(format)) {
                return new CharsetAwareSubtitleParser(parser);
            }
            return parser;   //xuameng 图形字幕是位图数据，做文本转码会把内容破坏掉
        }
    }

    /** xuameng 单个文本字幕解析器包装：先按编码探测转成 UTF-8，再交回原来那个解析器 */
    private static final class CharsetAwareSubtitleParser implements SubtitleParser {
        private final SubtitleParser delegate;

        CharsetAwareSubtitleParser(SubtitleParser delegate) {
            this.delegate = delegate;
        }

        @Override
        public void parse(byte[] data, int offset, int length, SubtitleParser.OutputOptions outputOptions, Consumer<CuesWithTiming> output) {
            byte[] converted = toUtf8(data, offset, length);
            delegate.parse(converted, 0, converted.length, outputOptions, output);
        }

        @Override
        public int getCueReplacementBehavior() {
            return delegate.getCueReplacementBehavior();
        }

        @Override
        public void reset() {
            delegate.reset();
        }
    }

    /** xuameng 只对文本字幕做编码转换：外挂文本字幕是整份读入后一次性解析的，图形字幕不能碰 */
    private static boolean isTextSubtitleFormat(Format format) {
        if (format == null) return false;
        String mime = format.sampleMimeType;
        if (TextUtils.isEmpty(mime)) return false;
        return MimeTypes.APPLICATION_SUBRIP.equals(mime)
                || MimeTypes.TEXT_VTT.equals(mime)
                || MimeTypes.APPLICATION_TTML.equals(mime)
                || MimeTypes.TEXT_SSA.equals(mime);
    }

    /** xuameng 编码探测：BOM 优先，其次严格校验 UTF-8，最后按 GB18030 回退，统一输出 UTF-8 字节 */
    static byte[] toUtf8(byte[] data, int offset, int length) {
        if (data == null || data.length == 0 || length <= 0) return data;
        byte[] raw = (offset == 0 && length == data.length) ? data : Arrays.copyOfRange(data, offset, offset + length);
        try {
            if (raw.length >= 2 && ((raw[0] == (byte) 0xFF && raw[1] == (byte) 0xFE) || (raw[0] == (byte) 0xFE && raw[1] == (byte) 0xFF))) {
                //xuameng UTF-16 带 BOM
                return new String(raw, raw[0] == (byte) 0xFF ? StandardCharsets.UTF_16LE : StandardCharsets.UTF_16BE)
                        .getBytes(StandardCharsets.UTF_8);
            }
            if (isUtf8(raw)) return raw;   //xuameng 已经是 UTF-8（含纯 ASCII）就不用动
            return new String(raw, Charset.forName("GB18030")).getBytes(StandardCharsets.UTF_8);
        } catch (Throwable t) {
            Log.w("EXOPLAYER", "subtitle charset convert failed: " + t);
            return raw;
        }
    }

    /** xuameng 严格校验是否合法 UTF-8：GBK/GB18030 的中文双字节绝大多数过不了这一关，能据此区分两种编码 */
    private static boolean isUtf8(byte[] data) {
        try {
            Charset.forName("UTF-8").newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(data));
            return true;
        } catch (CharacterCodingException e) {
            return false;
        }
    }

}
