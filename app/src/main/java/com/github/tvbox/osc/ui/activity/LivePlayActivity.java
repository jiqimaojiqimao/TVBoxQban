package com.github.tvbox.osc.ui.activity;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.IntEvaluator;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.net.Uri;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.util.Base64;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.LinearSmoothScroller;   //xuameng 精确滚动
import android.graphics.PointF;  //xuameng 精确滚动
import android.util.DisplayMetrics;  //xuameng 精确滚动
import android.graphics.Color; //xuameng获取颜色值
import android.util.TypedValue; //xuameng TypedValue依赖
import android.view.LayoutInflater; //xuameng LayoutInflater依赖
import android.text.InputFilter; //xuameng导入依赖的package包/类
import android.content.Intent; //xuameng记忆播放频道组用
import com.github.tvbox.osc.util.HawkUtils; //xuameng记忆播放频道组用
import com.github.tvbox.osc.util.JavaUtil; //xuameng记忆播放频道组用
import android.os.Bundle; //xuameng记忆播放频道组用
import kotlin.Pair; //xuameng记忆播放频道组用
import android.widget.ProgressBar; //xuameng 播放音频时的缓冲动画
import com.squareup.picasso.Picasso; //xuameng播放音频切换图片
import com.squareup.picasso.MemoryPolicy; //xuameng播放音频切换图片
import com.squareup.picasso.NetworkPolicy; //xuameng播放音频切换图片
import android.graphics.Bitmap; //xuameng播放音频切换图片
import com.github.tvbox.osc.api.ApiConfig; //xuameng播放音频切换图片
import android.annotation.SuppressLint; //xuamengEPG显示错误
import java.util.HashMap; //XUAMENG自定义UA
import com.github.tvbox.osc.ui.tv.widget.MusicVisualizerView;  //xuameng音乐播放动画
import android.media.audiofx.Visualizer;  //xuameng音乐播放动画
import android.util.Log; //xuameng音乐播放动画
import android.media.AudioManager;  //xuameng音乐播放动画
import java.util.Objects;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.github.tvbox.osc.R;
import com.github.tvbox.osc.api.ApiConfig;
import com.github.tvbox.osc.base.App;
import com.github.tvbox.osc.base.BaseActivity;
import com.github.tvbox.osc.bean.Epginfo;
import com.github.tvbox.osc.bean.LiveChannelGroup;
import com.github.tvbox.osc.bean.LiveChannelItem;
import com.github.tvbox.osc.bean.LiveDayListGroup;
import com.github.tvbox.osc.bean.LiveEpgDate;
import com.github.tvbox.osc.bean.LivePlayerManager;
import com.github.tvbox.osc.bean.LiveSettingGroup;
import com.github.tvbox.osc.bean.LiveSettingItem;
import com.github.tvbox.osc.player.controller.LiveController;
import com.github.tvbox.osc.ui.adapter.LiveChannelGroupAdapter;
import com.github.tvbox.osc.ui.adapter.LiveChannelItemAdapter;
import com.github.tvbox.osc.ui.adapter.LiveEpgAdapter;
import com.github.tvbox.osc.ui.adapter.LiveEpgDateAdapter;
import com.github.tvbox.osc.ui.adapter.LiveSettingGroupAdapter;
import com.github.tvbox.osc.ui.adapter.LiveSettingItemAdapter;
import com.github.tvbox.osc.ui.adapter.MyEpgAdapter;
import com.github.tvbox.osc.ui.dialog.LivePasswordDialog;
import com.github.tvbox.osc.player.EXOmPlayer; //xuameng EXO软硬解动态切换
import io.github.anilbeesetti.nextlib.media3ext.ffdecoder.DecoderManager; //xuameng EXO软硬解动态切换
import io.github.anilbeesetti.nextlib.media3ext.ffdecoder.DecoderMode; //xuameng EXO软硬解动态切换
import com.github.tvbox.osc.ui.tv.widget.ViewObj;
import com.github.tvbox.osc.util.EpgUtil;
import com.github.tvbox.osc.util.FastClickCheckUtil;
import com.github.tvbox.osc.util.HawkConfig;
import com.github.tvbox.osc.util.LOG;
import com.github.tvbox.osc.util.PlayerHelper;
import com.github.tvbox.osc.util.live.TxtSubscribe;
import com.github.tvbox.osc.util.urlhttp.CallBackUtil;
import com.github.tvbox.osc.util.urlhttp.UrlHttpUtil;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject; //xuameng新增
import com.google.gson.JsonElement; //xuameng新增
import org.apache.commons.lang3.StringUtils;
import com.lzy.okgo.OkGo;
import com.lzy.okgo.callback.AbsCallback;
import com.lzy.okgo.model.Response;
import com.orhanobut.hawk.Hawk;
import com.owen.tvrecyclerview.widget.TvRecyclerView;
import com.owen.tvrecyclerview.widget.V7LinearLayoutManager;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.net.URLEncoder;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.Hashtable;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import xyz.doikki.videoplayer.player.VideoView;
import com.github.tvbox.osc.player.MyVideoView; //xuameng 播放详情：与点播端同一控件，公开 getMediaPlayer()
import static xyz.doikki.videoplayer.util.PlayerUtils.safeTimeMs;
import java.util.HashSet;  //新增频道收藏
import java.util.Set;  //新增频道收藏
import com.github.tvbox.osc.picasso.RoundTransformation; //xuameng 新增给音乐显示旋转图片用
import me.jessyan.autosize.utils.AutoSizeUtils; //xuameng 新增给音乐显示旋转图片用
import com.github.tvbox.osc.util.MD5; //xuameng 新增给音乐显示旋转图片用

import javax.xml.parsers.DocumentBuilder;   //xuameng 支持XML EPG用
import javax.xml.parsers.DocumentBuilderFactory; //xuameng 支持XML EPG用
import org.w3c.dom.Document; //xuameng 支持XML EPG用
import org.w3c.dom.Element; //xuameng 支持XML EPG用
import org.w3c.dom.Node; //xuameng 支持XML EPG用
import org.w3c.dom.NodeList; //xuameng 支持XML EPG用
import org.xml.sax.InputSource; //xuameng 支持XML EPG用
import java.io.StringReader; //xuameng 支持XML EPG用
import java.util.regex.Matcher; //xuameng 支持XML EPG用
import java.util.regex.Pattern; //xuameng 支持XML EPG用
import java.util.concurrent.TimeUnit; //xuameng 支持XML EPG用

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import com.github.catvod.crawler.Spider;
import android.Manifest;

import android.app.ActivityManager;   //xuameng播放详情：系统内存信息
import android.os.Process;             //xuameng播放详情：进程 CPU 时间
import android.os.SystemClock;         //xuameng播放详情：系统运行时间
import android.graphics.Paint;                 //xuameng播放详情：量取字段前缀像素宽度，做悬挂缩进
import android.text.SpannableStringBuilder;    //xuameng播放详情：悬挂缩进
import android.text.Spanned;                   //xuameng播放详情：悬挂缩进
import android.text.style.LeadingMarginSpan;   //xuameng播放详情：悬挂缩进
import android.text.TextUtils;                 //xuameng播放详情：播放协议与空值判断
import java.io.BufferedReader;                 //xuameng播放详情：读 /proc 与 /sys
import java.io.File;                           //xuameng播放详情：读 /proc 与 /sys
import java.io.FileInputStream;                //xuameng播放详情：读 /proc 与 /sys
import java.io.InputStreamReader;              //xuameng播放详情：读 /proc 与 /sys
import xyz.doikki.videoplayer.player.AbstractPlayer;  //xuameng播放详情：取当前播放器实例

public class LivePlayActivity extends BaseActivity {
    public static Context context;
    private MyVideoView mVideoView; //xuameng 播放详情：换成 MyVideoView 才能在直播侧取到当前播放器实例
    private TextView tvChannelInfo;
    private TextView tvTime;
    private TextView tvTime_xu; //xuameng的系统时间
    private TextView tvNetSpeed;
    private LinearLayout tvLeftChannelListLayout;
    private TvRecyclerView mChannelGroupView;
    private TvRecyclerView mLiveChannelView;
    private LiveChannelGroupAdapter liveChannelGroupAdapter;
    private LiveChannelItemAdapter liveChannelItemAdapter;
    private long mExitTime = 0; //xuameng返回键退出时间
	private long mExitTimeBack = 0; //xuameng回看返回键退出时间
    private long mExitTimeUp = 0; //xuameng上键间隔时间
    private long mExitTimeDown = 0; //xuameng下键间隔时间
    private long mSpeedTimeUp = 0; //xuameng上键间隔时间
    private static Toast xToast;   //xuameng  Toast
    private String logoUrl = null; 
    private LinearLayout tvRightSettingLayout;
    private TvRecyclerView mSettingGroupView;
    private TvRecyclerView mSettingItemView;
    private LiveSettingGroupAdapter liveSettingGroupAdapter;
    private LiveSettingItemAdapter liveSettingItemAdapter;
    private List < LiveSettingGroup > liveSettingGroupList = new ArrayList < > ();
    public static int currentChannelGroupIndex = 0;
    public static int currentChannelGroupIndexXu = 0;   //xuameng item显示EPG用
    private Handler mHandler = new Handler();
    private TextView tvMediaInfo;  //xuameng 播放详情
    private boolean mediaInfoShowing = Hawk.get(HawkConfig.LIVE_MEDIA_INFO_SHOW, false);  //xuameng 是否显示播放详情
    /** xuameng 播放详情：每秒刷新一次文本，内容与点播端 PlayFragment 完全一致。 */
    private final Runnable mMediaInfoRun = new Runnable() {
        @Override
        public void run() {
            if (!mediaInfoShowing || tvMediaInfo == null) {
                return;
            }
            tvMediaInfo.setText(alignMediaInfo(buildLivePlaybackInfoText()));
            mHandler.postDelayed(this, 1000);
        }
    };
    private List < LiveChannelGroup > liveChannelGroupList = new ArrayList < > ();
    private int currentLiveChannelIndex = -1;
    private int currentLiveChannelIndexXu = -1;  //xuameng item显示EPG用
    private int currentLiveChangeSourceTimes = 0;
    private LiveChannelItem currentLiveChannelItem = null;
    private LiveChannelItem currentLiveChannelItemXu = null;  //xuameng item显示EPG用
    private LivePlayerManager livePlayerManager = new LivePlayerManager();   //xuameng切换播放器渲染等
    private ArrayList < Integer > channelGroupPasswordConfirmed = new ArrayList < > ();
    private static LiveChannelItem channel_Name = null;
    private static LiveChannelItem channel_NameXu = null;   //xuameng item显示EPG用
    private static Hashtable<String, ArrayList<Epginfo>> hsEpg = new Hashtable<>();   //xuameng EPG缓存
    private CountDownTimer countDownTimer;
    private View ll_right_top_loading; //xuameng左上图标
    private View view_line_XU;  //xuameng 动画横线
    private View divLoadEpg;
    private View divLoadEpgleft;
    private LinearLayout divEpg;
    RelativeLayout ll_epg;
    TextView tv_channelnum;
    TextView tip_chname;
    TextView tip_epg1;
    TextView tip_epg2;
    TextView tv_srcinfo;
    TextView tv_curepg_left;
    TextView tv_nextepg_left;
    LinearLayout Mtv_left_top_xu; //xuameng回看中左上图标
    LinearLayout iv_Play_Xu; //xuameng回看暂停图标
    private TextView tv_size; //xuameng分辨率
    private MyEpgAdapter myAdapter;
    private TextView tv_right_top_tipnetspeed;
    private TextView tv_right_top_channel_name;
    private TextView tv_right_top_epg_name;
    private TextView tv_right_top_type;
    private TextView iv_play_pause;
    private ImageView iv_circle_bg;
    private TextView tv_shownum;
    private TextView txtNoEpg;
    private ImageView iv_back_bg;
    // private ObjectAnimator objectAnimator;
    public String epgStringAddress = "";
    private TvRecyclerView mEpgDateGridView;
    private TvRecyclerView mRightEpgList;
    private LiveEpgDateAdapter liveEpgDateAdapter;
    private LiveEpgAdapter epgListAdapter;
    private List < LiveDayListGroup > liveDayList = new ArrayList < > ();
    //laodao 7day replay
    public static SimpleDateFormat formatDate = new SimpleDateFormat("yyyy-MM-dd");
    public static SimpleDateFormat formatDate1 = new SimpleDateFormat("MM-dd");
    public static String day = formatDate.format(new Date());
    public static Date nowday = new Date();
    private boolean isBack = false;
    private boolean isTouch = false; //xuameng手机选择频道判断
    private boolean isVOD = false; //xuameng点播
    private boolean isKUAIJIN = false; //xuameng快进
    private boolean isSEEKBAR = false; //xuameng进入SEEKBAR
    private boolean isTVNUM = false; //xuameng获取频道编号
    private boolean isBuffer = false; //xuameng缓冲
    private boolean isShowlist = false; //xuameng判断菜单显示
    private boolean isVideoplaying = false; //xuameng判断视频开始播放
    private boolean XuSource = false; //xuameng退出回看
    private boolean TimeoutChangeSource = false; //xuameng是否自动换源
    private int selectedChannelNumber = 0; // xuameng遥控器数字键输入的要切换的频道号码
    private TextView tvSelectedChannel; //xuameng频道编号
    private ImageView iv_circle_bg_xu; //xuameng音乐播放时图标
    private ImageView MxuamengMusic; //xuameng播放音乐背景
    private static String shiyi_time; //时移时间
    private static int shiyi_time_c; //时移时间差值
    public static String playUrl;
    private ImageView imgLiveIcon;
    private ImageView imgLiveIconXu;   //XUAMENG 显示密码频道时用
    private FrameLayout liveIconNullBg;
    private TextView liveIconNullText;
    SimpleDateFormat timeFormat = new SimpleDateFormat("yyyy-MM-dd");
    private View backcontroller;
    private CountDownTimer countDownTimer6;  //xuameng显示设置菜单用
    private CountDownTimer countDownTimer5;   //xuameng显示频道菜单用
    private CountDownTimer countDownTimer7;  //xuameng显示频道菜单用
    private CountDownTimer countDownTimer8;  //xuameng设置频道菜单用
    private CountDownTimer countDownTimer10;  //xuameng显示频道菜单用
    private CountDownTimer countDownTimer20; //xuameng显示频道菜单用
    private CountDownTimer countDownTimer21;  //xuameng显示设置菜单用
    private CountDownTimer countDownTimer22;  //xuameng显示设置菜单用
    private Visualizer mVisualizer;  //xuameng音乐播放动画
    private MusicVisualizerView customVisualizer; //xuameng播放音乐柱状图
    private boolean musicAnimation = false;       //xuameng 音柱动画 加载设置
    private int audioSessionId = -1; // 使用-1表示未初始化状态 //xuameng音乐播放动画
	private static final String TAG = "LivePlayActivity";  //xuameng音乐播放动画
    private final int videoWidth = 1920;
    private final int videoHeight = 1080;
    private TextView tv_currentpos;
    private TextView tv_duration;
    private SeekBar sBar;
    private TextView iv_playpause;
    private View iv_play;
    private boolean show = false;
    private V7LinearLayoutManager mRightEpgListLayoutMgr;   //xuameng 精确滚动
    private LinearSmoothScroller smoothScrollerEpg;   //xuameng 精确滚动
    @Override
    protected int getLayoutResID() {
        return R.layout.activity_live_play;
    }
    @Override
    protected void init() {
        context = this;
        epgStringAddress = Hawk.get(HawkConfig.EPG_URL, "");
     //   if(epgStringAddress == null || epgStringAddress.length() < 5) epgStringAddress = "http://epg.51zmt.top:8000/api/diyp/";
        if(epgStringAddress == null || epgStringAddress.length() < 5) epgStringAddress = "http://baidu.com";
        setLoadSir(findViewById(R.id.live_root));
        mVideoView = findViewById(R.id.mVideoView);
        tvLeftChannelListLayout = findViewById(R.id.tvLeftChannnelListLayout); //xuameng左边频道菜单
        mChannelGroupView = findViewById(R.id.mGroupGridView);
        mLiveChannelView = findViewById(R.id.mChannelGridView);
        tvRightSettingLayout = findViewById(R.id.tvRightSettingLayout);
        mSettingGroupView = findViewById(R.id.mSettingGroupView);
        mSettingItemView = findViewById(R.id.mSettingItemView);
        tvChannelInfo = findViewById(R.id.tvChannel);
        tvTime = findViewById(R.id.tvTime);
        tvTime_xu = findViewById(R.id.tvtime_xu); //xuameng的系统时间
        tvSelectedChannel = findViewById(R.id.tv_selected_channel); //xuameng选中频道编号
        tvNetSpeed = findViewById(R.id.tvNetSpeed);
        Mtv_left_top_xu = findViewById(R.id.tv_left_top_xu); //xuameng回看左上图标
        iv_Play_Xu = findViewById(R.id.iv_play_xu); //xuameng回看暂停图标
        tv_size = findViewById(R.id.tv_size); //XUAMENG分辨率
        tip_chname = (TextView) findViewById(R.id.tv_channel_bar_name); //底部名称
        tv_channelnum = (TextView) findViewById(R.id.tv_channel_bottom_number); //底部数字
        tip_epg1 = (TextView) findViewById(R.id.tv_current_program_time); //底部EPG当前节目信息
        tip_epg2 = (TextView) findViewById(R.id.tv_next_program_time); //底部EPG当下个节目信息
        tv_srcinfo = (TextView) findViewById(R.id.tv_source); //线路状态
        tv_curepg_left = (TextView) findViewById(R.id.tv_current_program); //当前节目
        tv_nextepg_left = (TextView) findViewById(R.id.tv_current_program); //下一节目
        ll_epg = (RelativeLayout) findViewById(R.id.ll_epg);
        tv_right_top_tipnetspeed = (TextView) findViewById(R.id.tv_right_top_tipnetspeed);
        tv_right_top_channel_name = (TextView) findViewById(R.id.tv_right_top_channel_name);
        tv_right_top_epg_name = (TextView) findViewById(R.id.tv_right_top_epg_name);
        tv_right_top_type = (TextView) findViewById(R.id.tv_right_top_type);
        iv_play_pause = (TextView) findViewById(R.id.iv_play_pause);
        iv_circle_bg = (ImageView) findViewById(R.id.iv_circle_bg);
        iv_back_bg = (ImageView) findViewById(R.id.iv_back_bg);
        tv_shownum = (TextView) findViewById(R.id.tv_shownum);
        txtNoEpg = (TextView) findViewById(R.id.txtNoEpg);
        ll_right_top_loading = findViewById(R.id.ll_right_top_loading);
        divLoadEpg = (View) findViewById(R.id.divLoadEpg);
        divLoadEpgleft = (View) findViewById(R.id.divLoadEpgleft);
        view_line_XU = (View) findViewById(R.id.view_line); //xuameng横线
        iv_circle_bg_xu = (ImageView) findViewById(R.id.iv_circle_bg_xu); //xuameng音乐播放时图标
        MxuamengMusic = (ImageView) findViewById(R.id.xuamengMusic); //xuameng播放音乐背景
        customVisualizer = findViewById(R.id.visualizer_view);  //xuameng播放音乐柱状图
        tvMediaInfo = (TextView) findViewById(R.id.tv_media_info);  //xuameng播放详情
        applyMediaInfoVisibility();  //xuameng 播放详情：按持久化开关还原显示状态并启动每秒刷新
        divEpg = (LinearLayout) findViewById(R.id.divEPG);
        //右上角图片旋转
        ObjectAnimator animator1 = ObjectAnimator.ofFloat(iv_circle_bg, "rotation", 360.0f);
        animator1.setDuration(10000);
        animator1.setRepeatCount(-1);
        animator1.start();
        ObjectAnimator animator2 = ObjectAnimator.ofFloat(iv_circle_bg_xu, "rotation", 360.0f);   //xuameng听歌时显示用
        animator2.setDuration(10000);
        animator2.setRepeatCount(-1);
        animator2.start();
        //laodao 7day replay
        mEpgDateGridView = findViewById(R.id.mEpgDateGridView);
        Hawk.put(HawkConfig.NOW_DATE, formatDate.format(new Date()));
        day = formatDate.format(new Date());
        nowday = new Date();
        mRightEpgList = (TvRecyclerView) findViewById(R.id.lv_epg);
        //EPG频道名称
        imgLiveIcon = findViewById(R.id.img_live_icon);
        imgLiveIconXu = findViewById(R.id.img_live_icon_xu);  //XUAMENG 显示密码频道时用
        liveIconNullBg = findViewById(R.id.live_icon_null_bg);
        liveIconNullText = findViewById(R.id.live_icon_null_text);
        imgLiveIcon.setVisibility(View.GONE);
        imgLiveIconXu.setVisibility(View.VISIBLE); //XUAMENG无频道信息显示
        liveIconNullText.setVisibility(View.VISIBLE);
        liveIconNullBg.setVisibility(View.INVISIBLE);
        sBar = (SeekBar) findViewById(R.id.pb_progressbar);
        tv_currentpos = (TextView) findViewById(R.id.tv_currentpos);
        backcontroller = (View) findViewById(R.id.backcontroller);
        tv_duration = (TextView) findViewById(R.id.tv_duration);
        iv_playpause = (TextView) findViewById(R.id.iv_playpause);
        iv_play = findViewById(R.id.iv_play);
        if(show) {
            ll_right_top_loading.setVisibility(View.GONE); //xuameng右上菜单隐藏
            view_line_XU.setVisibility(View.INVISIBLE); //xuamengEPG中的横线
            mHideChannelListRun(); //xuameng显示EPG就隐藏左右菜单
            mHideSettingLayoutRun(); //xuameng显示EPG就隐藏左右菜单
            iv_playpause.requestFocus(); //xuameng回看菜单默认焦点为播放	
            backcontroller.setVisibility(View.VISIBLE);   //xuameng底部进度条
            showTimeXu(); //xuameng系统显示时间
            showNetSpeedXu(); //XUAMENG显示右下网速
            Mtv_left_top_xu.setVisibility(View.VISIBLE); //xuameng显示左上回看图标
            ll_epg.setVisibility(View.VISIBLE); //xuameng下面EPG菜单显示	
        } else {
            backcontroller.setVisibility(View.GONE);  //xuameng底部进度条
            Mtv_left_top_xu.setVisibility(View.GONE); //xuameng隐藏左上回看图标
            iv_Play_Xu.setVisibility(View.GONE); //回看暂停图标
            tvLeftChannelListLayout.setVisibility(View.INVISIBLE); //xuameng显示EPG就隐藏左右菜单
            tvRightSettingLayout.setVisibility(View.INVISIBLE); //xuameng显示EPG就隐藏左右菜单
            ll_epg.setVisibility(View.VISIBLE); //xuameng下面EPG菜单显示
            ll_right_top_loading.setVisibility(View.VISIBLE); //xuameng右上菜单显示
            showTimeXu(); //xuameng显示系统时间
            showNetSpeedXu(); //XUAMENG显示右下网速
            view_line_XU.setVisibility(View.VISIBLE); //xuamengEPG中的横线
        }

        iv_playpause.setOnClickListener(new View.OnClickListener() { //xuameng回看暂停键
            @Override
            public void onClick(View arg0) {
                if(mVideoView == null) return;
                HideBottomEpgTimer();  //隐藏底部菜单到计时
                if(mVideoView.isPlaying()) {
                    mVideoView.pause();
                    iv_Play_Xu.setVisibility(View.VISIBLE); //回看暂停图标
                    iv_playpause.setText("播放"); 
                } else {
                    HideBottomEpg();  //隐藏底部菜单
                    mVideoView.start();
                    iv_Play_Xu.setVisibility(View.GONE); //回看暂停图标
                    iv_playpause.setText("暂停"); 
                }
            }
        });
        sBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { //xuameng升级手机进程条
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                if(mVideoView == null) return;
                long duration = safeTimeMs(mVideoView.getDuration());
                if(duration <= 0) return;
                long newPosition = (duration * seekBar.getProgress()) / sBar.getMax(); //xuameng停止触碰获取进度条进度
                mVideoView.seekTo(newPosition); //xuameng当前进度播放
                isKUAIJIN = false;  //xuameng快进判断
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                if(mVideoView == null) return;
                int duration = safeTimeMs(mVideoView.getDuration());
                if(duration <= 0) return;
                isKUAIJIN = true;   //xuameng快进判断
            }
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromuser) {
                if(mVideoView == null) return;
                if(!fromuser) {
                    return;
                }
                if(fromuser) {
                    long duration = safeTimeMs(mVideoView.getDuration());
                    if(duration <= 0) return;
                    long newPosition = (duration * progress) / sBar.getMax(); //xuameng触碰进度变化获取
                    if(tv_currentpos != null) {
                        tv_currentpos.setText(durationToString(safeTimeMs(newPosition))); //xuameng文字显示进度
                    }
                    HideBottomEpgTimer();  //隐藏底部菜单到计时
                }
            }
        });
        sBar.setOnKeyListener(new View.OnKeyListener() { //xuameng回看进度条监听
            @Override
            public boolean onKey(View arg0, int keycode, KeyEvent event) {
                if(event.getAction() == KeyEvent.ACTION_DOWN) {
                    int keyCode = event.getKeyCode();
                    int action = event.getAction();
                    if(keycode == KeyEvent.KEYCODE_DPAD_CENTER || keycode == KeyEvent.KEYCODE_ENTER) {
                        if(mVideoView == null) return true;
                        HideBottomEpgTimer();  //隐藏底部菜单到计时
                        if(mVideoView.isPlaying()) {
                            mVideoView.pause();
                            iv_Play_Xu.setVisibility(View.VISIBLE); //回看暂停图标
                            iv_playpause.setText("播放"); 
                        } else {
                            HideBottomEpg();  //隐藏底部菜单
                            mVideoView.start();
                            iv_Play_Xu.setVisibility(View.GONE); //回看暂停图标
                            iv_playpause.setText("暂停"); 
                        }
                    }
                    if(keyCode == KeyEvent.KEYCODE_DPAD_RIGHT || keyCode == KeyEvent.KEYCODE_DPAD_LEFT) {
                        if(mVideoView == null) return true;
                        HideBottomEpgTimer();  //隐藏底部菜单到计时
                        tvSlideStart(keyCode == KeyEvent.KEYCODE_DPAD_RIGHT ? 1 : -1);
                        return true;
                    }
                }
                if(event.getAction() == KeyEvent.ACTION_UP) {
                    int keyCode = event.getKeyCode();
                    int action = event.getAction();
                    if(keyCode == KeyEvent.KEYCODE_DPAD_RIGHT || keyCode == KeyEvent.KEYCODE_DPAD_LEFT) {
                        tvSlideStop(); //xuameng修复SEEKBAR快进重新播放问题
                        return true;
                    }
                }
                return false;
            }
        });
        initEpgDateView();
        initEpgListView();
        initDayList();
        initVideoView();
        initChannelGroupView();
        initLiveChannelView();
        initSettingGroupView();
        initSettingItemView();
        initLiveChannelList();
        initLiveSettingGroupList();
        Hawk.put(HawkConfig.PLAYER_IS_LIVE, true); //xuameng新增 
        mHandler.post(mUpdateVodProgressXu); //xuamengVOD BACK播放进度检测
        mHandler.post(myRunnableMusic); //xuamengVOD BACK播放进度检测
        mHandler.post(mUpdateVodImageXu); //xuamengVOD BACK播放进度检测
        iv_playpause.setNextFocusLeftId(R.id.pb_progressbar);  //xuameng左右焦点
    }

    private boolean isXmlEpgResponse(String response) {   //xuameng XML EPG
        if (response == null) {
            return false;
        }
        String trimResponse = response.trim();
        return trimResponse.startsWith("<?xml") || trimResponse.startsWith("<tv") || trimResponse.contains("<programme");
    }

    private ArrayList<Epginfo> parseXmlEpg(String xml, String channelName, Date date) {  //xuameng XML EPG
        ArrayList<Epginfo> epgList = new ArrayList<>();
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setIgnoringComments(true);
            factory.setCoalescing(true);
            try {
                factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
                factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
                factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
            } catch (Exception ignored) {
            }
            DocumentBuilder builder = factory.newDocumentBuilder();
            builder.setEntityResolver((publicId, systemId) -> new InputSource(new StringReader("")));
            Document document = builder.parse(new InputSource(new StringReader(xml)));
            document.getDocumentElement().normalize();

            String targetName = normalizeEpgChannelName(channelName);
            ArrayList<String> channelIds = new ArrayList<>();
            NodeList channelNodes = document.getElementsByTagName("channel");
            for (int i = 0; i < channelNodes.getLength(); i++) {
                Node channelNode = channelNodes.item(i);
                if (channelNode.getNodeType() != Node.ELEMENT_NODE) {
                    continue;
                }
                Element channelElement = (Element) channelNode;
                String channelId = channelElement.getAttribute("id");
                if (targetName.equals(normalizeEpgChannelName(channelId))) {
                    channelIds.add(channelId);
                    continue;
                }
                NodeList displayNameNodes = channelElement.getElementsByTagName("display-name");
                for (int j = 0; j < displayNameNodes.getLength(); j++) {
                    String displayName = displayNameNodes.item(j).getTextContent();
                    if (targetName.equals(normalizeEpgChannelName(displayName))) {
                        channelIds.add(channelId);
                        break;
                    }
                }
            }

            Date dayStart = getDayStart(date);
            Date dayEnd = new Date(dayStart.getTime() + TimeUnit.DAYS.toMillis(1));
            NodeList programmeNodes = document.getElementsByTagName("programme");
            for (int i = 0; i < programmeNodes.getLength(); i++) {
                Node programmeNode = programmeNodes.item(i);
                if (programmeNode.getNodeType() != Node.ELEMENT_NODE) {
                    continue;
                }
                Element programmeElement = (Element) programmeNode;
                String programmeChannel = programmeElement.getAttribute("channel");
                if (!channelIds.contains(programmeChannel) && !targetName.equals(normalizeEpgChannelName(programmeChannel))) {
                    continue;
                }

                Date startDate = parseXmlTvDate(programmeElement.getAttribute("start"));
                Date endDate = parseXmlTvDate(programmeElement.getAttribute("stop"));
                if (startDate == null || endDate == null || !endDate.after(startDate)) {
                    continue;
                }
                if (!startDate.before(dayEnd) || !endDate.after(dayStart)) {
                    continue;
                }

                String title = "";
                NodeList titleNodes = programmeElement.getElementsByTagName("title");
                if (titleNodes.getLength() > 0) {
                    title = titleNodes.item(0).getTextContent();
                }
                epgList.add(createXmlEpgInfo(date, title, startDate, endDate, epgList.size()));
            }
        } catch (Exception exception) {
            exception.printStackTrace();
        }
        return epgList;
    }

    private String normalizeEpgChannelName(String channelName) {  //xuameng XML EPG
        if (channelName == null) {
            return "";
        }
        String trimName = channelName.trim();
        String compactName = trimName.replace("-", "").replace(" ", "");
        Matcher cctvMatcher = Pattern.compile("(?i)^(CCTV\\d+(?:\\+|K)?)(?:[\\u4e00-\\u9fa5].*|$)").matcher(compactName);
        if (cctvMatcher.matches()) {
            return cctvMatcher.group(1).toUpperCase(Locale.ROOT);
        }
        if (compactName.toUpperCase(Locale.ROOT).startsWith("CCTV")) {
            return compactName.toUpperCase(Locale.ROOT);
        }
        return trimName;
    }

    private Date getDayStart(Date date) throws ParseException {  //xuameng XML EPG
        SimpleDateFormat dayFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        dayFormat.setTimeZone(TimeZone.getTimeZone("GMT+8:00"));
        return dayFormat.parse(dayFormat.format(date));
    }

    private Date parseXmlTvDate(String dateText) {  //xuameng XML EPG
        if (dateText == null || dateText.trim().isEmpty()) {
            return null;
        }
        String trimDate = dateText.trim();
        try {
            return new SimpleDateFormat("yyyyMMddHHmmss Z", Locale.getDefault()).parse(trimDate);
        } catch (ParseException ignored) {
        }
        try {
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMddHHmmss", Locale.getDefault());
            dateFormat.setTimeZone(TimeZone.getTimeZone("GMT+8:00"));
            return dateFormat.parse(trimDate);
        } catch (ParseException ignored) {
        }
        return null;
    }

    private Epginfo createXmlEpgInfo(Date epgDate, String title, Date startDate, Date endDate, int index) { //xuameng XML EPG
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
        Epginfo epgInfo = new Epginfo(epgDate, title, epgDate, timeFormat.format(startDate), timeFormat.format(endDate), index);
        epgInfo.startdateTime = startDate;
        epgInfo.enddateTime = endDate;
        epgInfo.start = timeFormat.format(startDate);
        epgInfo.end = timeFormat.format(endDate);
        epgInfo.originStart = epgInfo.start;
        epgInfo.originEnd = epgInfo.end;
        epgInfo.datestart = Integer.parseInt(epgInfo.start.replace(":", ""));
        epgInfo.dateend = Integer.parseInt(epgInfo.end.replace(":", ""));
        return epgInfo;
    }

    /**
     * xuameng
     * 生成“暂无节目信息”的兜底 EPG（全天 24 小时，每 2 小时一段）
     */
    private ArrayList<Epginfo> createDefaultEpgList(Date date) {
        ArrayList<Epginfo> list = new ArrayList<>();

        int[][] times = {
            {0,  1}, {2,  3}, {4,  5}, {6,  7},
            {8,  9}, {10, 11}, {12, 13}, {14, 15},
            {16, 17}, {18, 19}, {20, 21}, {22, 23}
        };

        for (int i = 0; i < times.length; i++) {
            String start = String.format(Locale.getDefault(), "%02d:00", times[i][0]);
            String end   = String.format(Locale.getDefault(), "%02d:59", times[i][1]);
            list.add(new Epginfo(
                    date,
                    "聚汇直播提示您：暂无节目信息！",
                    date,
                    start,
                    end,
                    i
            ));
        }
        return list;
    }

    private boolean isXmlEpgAddress(String address) {  //xuameng XML EPG
        if (address == null) {
            return false;
        }
        String lowerAddress = address.toLowerCase(Locale.ROOT);
        int queryIndex = lowerAddress.indexOf("?");
        if (queryIndex >= 0) {
            lowerAddress = lowerAddress.substring(0, queryIndex);
        }
        return lowerAddress.endsWith(".xml");
    }

    //获取EPG并存储 // 百川epg  DIYP epg   51zmt epg ------- 自建EPG格式输出格式请参考 51zmt
    private List < Epginfo > epgdata = new ArrayList < > ();
    private void showEpg(Date date, ArrayList < Epginfo > arrayList) {
        if(arrayList != null && arrayList.size() > 0){
            epgdata = arrayList;
            epgListAdapter.CanBack(currentLiveChannelItem.getinclude_back());
            epgListAdapter.setNewData(epgdata);
            int i = -1;
            int size = epgdata.size() - 1;
            while(size >= 0) {
                if(new Date().compareTo(((Epginfo) epgdata.get(size)).startdateTime) >= 0) {
                    break;
                }
                size--;
            }
            i = size;
            if(i >= 0 && new Date().compareTo(epgdata.get(i).enddateTime) <= 0) {
                epgListAdapter.notifyDataSetChanged();
                final int targetPos = i; // 使用final保证线程安全
                //这些方法有滚动效果会产生焦点乱跳         mRightEpgList.setSelectedPosition(targetPos);  
                epgListAdapter.setSelectedEpgIndex(targetPos);
                if(targetPos >= 0 && targetPos < epgListAdapter.getItemCount()) {
                    // xuameng使用优化后的滚动方法
                    customEpgScrollPos(targetPos);;
                }
            }
        } 
    }
    private void showEpgxu(Date date, ArrayList < Epginfo > arrayList) {
        if(arrayList != null && arrayList.size() > 0){
            epgdata = arrayList;
            epgListAdapter.CanBack(currentLiveChannelItemXu.getinclude_back());
            epgListAdapter.setNewData(epgdata);
            int i = -1;
            int size = epgdata.size() - 1;
            while(size >= 0) {
                if(new Date().compareTo(((Epginfo) epgdata.get(size)).startdateTime) >= 0) {
                    break;
                }
                size--;
            }
            i = size;
            if(i >= 0 && new Date().compareTo(epgdata.get(i).enddateTime) <= 0) {
                epgListAdapter.notifyDataSetChanged();
                final int targetPos = i; // 使用final保证线程安全
                 //些方法有滚动效果会产生焦点乱跳   mRightEpgList.setSelectedPosition(targetPos);
                epgListAdapter.setSelectedEpgIndex(targetPos);
                if(targetPos >= 0 && targetPos < epgListAdapter.getItemCount()) {
                    // xuameng使用优化后的滚动方法
                    customEpgScrollPos(targetPos);
                }
            }
        } 
    }

    private volatile boolean parsingEpg = false;   //xuameng XML EPG不允许并行，容易卡死

    public void getEpg(Date date) {
        if(!isCurrentLiveChannelValidXu()) return;    //xuameng 空指针修复
        String channelName = channel_Name.getChannelName();
        SimpleDateFormat timeFormat = new SimpleDateFormat("yyyy-MM-dd");
        timeFormat.setTimeZone(TimeZone.getTimeZone("GMT+8:00"));
        String[] epgInfo = EpgUtil.getEpgInfo(channelName); //解析频道名
        final String finalEpgTagName = (epgInfo != null && !epgInfo[1].isEmpty()) ? epgInfo[1] : channelName; //xuameng JSON中的频道名
        if (!channel_Name.getChannelLogo().isEmpty()) {
            logoUrl = channel_Name.getChannelLogo();
            updateChannelIcon(channelName, logoUrl);
        } else {
            initLiveObj(); //xuameng 直播配置里有没有logo配置
        }
        if(logoUrl == null || logoUrl.isEmpty() || logoUrl.equals("false")) {
            updateChannelIcon(channelName, epgInfo == null ? null : epgInfo[0]); //xuameng自带logo
        } else {
            String logo = logoUrl.replace("{name}", finalEpgTagName); //xuameng支持logourl
            updateChannelIcon(channelName, logo);
        }
        epgListAdapter.CanBack(currentLiveChannelItem.getinclude_back());
        //epgListAdapter.updateData(date, new ArrayList<>());
		String savedEpgKey = channelName + "_" + Objects.requireNonNull(liveEpgDateAdapter.getItem(liveEpgDateAdapter.getSelectedIndex())).getDatePresented();
        if(hsEpg.containsKey(savedEpgKey)) {   //xuameng如果有缓存EPG
   //        ArrayList<Epginfo> arrayListJudge = (ArrayList<Epginfo>) hsEpg.get(savedEpgKey);
   //        String title = arrayListJudge.get(0).title;      //0中EPG第一行的名称
   //        if (!title.contains("聚汇直播")) {   //xuameng再次判断如果缓存EPG中有聚汇直播字样说明是在线获取EPG失败则继续重试
              showEpg(date, hsEpg.get(savedEpgKey));   //xuameng如果成功就直接显示缓存EPG   
              showBottomEpgXU(); //xuameng测试EPG刷新 
              return;
   //        }
        }
        if (parsingEpg) return; //xuameng XML EPG不允许并行，容易卡死
        if(isXmlEpgAddress(epgStringAddress)){
            parsingEpg = true;
        }
        String url;
        if(epgStringAddress.contains("{name}") && epgStringAddress.contains("{date}")) {
            url = epgStringAddress.replace("{name}", URLEncoder.encode(finalEpgTagName)).replace("{date}", timeFormat.format(date));
        } else {
            url = epgStringAddress + "?ch=" + URLEncoder.encode(finalEpgTagName) + "&date=" + timeFormat.format(date);
        }
        UrlHttpUtil.get(url, new CallBackUtil.CallBackString() {
            public void onFailure(int i, String str) {    //xuameng如果EPG获取失败启动默认列表
                ArrayList<Epginfo> arrayList = createDefaultEpgList(date);
                hsEpg.put(savedEpgKey, arrayList);   //xuameng默认列表存入缓存
                showEpg(date, arrayList);
                showBottomEpgXU(); //xuameng测试EPG刷新   
                parsingEpg = false;
            }
            public void onResponse(String paramString) {
                ArrayList<Epginfo> arrayList = new ArrayList<>();
                if (paramString == null || paramString.trim().isEmpty()) {
                    arrayList = createDefaultEpgList(date);
                    hsEpg.put(savedEpgKey, arrayList);   //xuameng默认列表存入缓存
                    showEpg(date, arrayList);
                    showBottomEpgXU(); //xuameng测试EPG刷新  
                    parsingEpg = false;
                    return;
                }
                // xuameng XML EPG
                else if (isXmlEpgResponse(paramString)) {
                    new Thread(() -> {

                        synchronized (this) {
                            parsingEpg = true;
                        }

                        try {
                            ArrayList<Epginfo> xmlList =
                                    parseXmlEpg(paramString, finalEpgTagName, date);

                            runOnUiThread(() -> {
                                if (xmlList != null && xmlList.size() > 0) {
                                    hsEpg.put(savedEpgKey, xmlList);
                                    showEpg(date, xmlList);
                                    showBottomEpgXU();
                                } else {
                                    ArrayList<Epginfo> defaultList = createDefaultEpgList(date);
                                    hsEpg.put(savedEpgKey, defaultList);
                                    showEpg(date, defaultList);
                                    showBottomEpgXU();
                                }
                            });

                        } catch (Exception e) {
                            e.printStackTrace();
                            ArrayList<Epginfo> defaultList = createDefaultEpgList(date);
                            hsEpg.put(savedEpgKey, defaultList);
                            showEpg(date, defaultList);
                            showBottomEpgXU();
                            parsingEpg = false;
                        } finally {
                            parsingEpg = false;
                        }
                    }).start();
                    return;
                }
	            // xuameng JSON EPG
                else if (paramString.contains("epg_data")) {
                    //xuameng 空指针   Log.d("返回的EPG信息", paramString != null ? paramString : "暂无当前节目单，聚汇直播欢迎您的观看！");
                    try {
                        final JSONArray jSONArray = new JSONObject(paramString).optJSONArray("epg_data");
                        if(jSONArray != null){
                            for (int b = 0; b < jSONArray.length(); b++) {
                                JSONObject jSONObject = jSONArray.getJSONObject(b);
                                String start = jSONObject.optString("start", "");
                                String end = jSONObject.optString("end", "");
                                if (start.length() >= 5 && start.compareTo("23:59") > 0) {
                                    break;   // xuameng 关键点：超过时间是直接停
                                }
                                Epginfo epgbcinfo = new Epginfo(date, jSONObject.optString("title"), date, start, end, b);
                                arrayList.add(epgbcinfo);
                            }
                        }
                    } catch (JSONException jSONException) {
                        jSONException.printStackTrace();
                    }
	            }
                if(arrayList != null && arrayList.size() > 0){
                   hsEpg.put(savedEpgKey, arrayList);  //xuameng默认列表存入缓存
                   showEpg(date, arrayList);
                   showBottomEpgXU(); //xuameng测试EPG刷新
                }else{
                   arrayList = createDefaultEpgList(date);
                   hsEpg.put(savedEpgKey, arrayList);   //xuameng默认列表存入缓存
                   showEpg(date, arrayList);
                   showBottomEpgXU(); //xuameng测试EPG刷新
                }
            }
        });
    }
    public void getEpgxu(Date date) {
        if(!isCurrentLiveChannelValidXu()) return;    //xuameng 空指针修复
        String channelName = channel_NameXu.getChannelName();    //xuameng频道名称在移动item中选中
        SimpleDateFormat timeFormat = new SimpleDateFormat("yyyy-MM-dd");
        timeFormat.setTimeZone(TimeZone.getTimeZone("GMT+8:00"));
        String[] epgInfo = EpgUtil.getEpgInfo(channelName);    //xuameng自定义EPG对应表
        final String finalEpgTagName = (epgInfo != null && !epgInfo[1].isEmpty()) ? epgInfo[1] : channelName;
        epgListAdapter.CanBack(currentLiveChannelItemXu.getinclude_back()); //xuameng重要EPG滚动菜单检测可不可以回看
        //epgListAdapter.updateData(date, new ArrayList<>());
		String savedEpgKey = channelName + "_" + Objects.requireNonNull(liveEpgDateAdapter.getItem(liveEpgDateAdapter.getSelectedIndex())).getDatePresented();
        if(hsEpg.containsKey(savedEpgKey)) {   //xuameng如果有缓存EPG
      //     ArrayList<Epginfo> arrayListJudge = (ArrayList<Epginfo>) hsEpg.get(savedEpgKey);
      //     String title = arrayListJudge.get(0).title;   //0中EPG第一行的名称
      //     if (!title.contains("聚汇直播")) {   //xuameng再次判断如果缓存EPG中有聚汇直播字样说明是在线获取EPG失败则继续重试
              showEpgxu(date, hsEpg.get(savedEpgKey));     //xuameng如果成功就直接显示缓存EPG   
              return;
      //     }
        }
        if (parsingEpg) return; //xuameng XML EPG不允许并行，容易卡死
        if(isXmlEpgAddress(epgStringAddress)){
            parsingEpg = true;
        }
        String url;
        if(epgStringAddress.contains("{name}") && epgStringAddress.contains("{date}")) {
            url = epgStringAddress.replace("{name}", URLEncoder.encode(finalEpgTagName)).replace("{date}", timeFormat.format(date));
        } else {
            url = epgStringAddress + "?ch=" + URLEncoder.encode(finalEpgTagName) + "&date=" + timeFormat.format(date);
        }
        UrlHttpUtil.get(url, new CallBackUtil.CallBackString() {
            public void onFailure(int i, String str) {
                ArrayList<Epginfo> arrayList = createDefaultEpgList(date);
                hsEpg.put(savedEpgKey, arrayList);  //xuameng默认列表存入缓存
                showEpgxu(date, arrayList);   //xuameng先保存EPG再显示EPG
				parsingEpg = false;
            }
            public void onResponse(String paramString) {
                ArrayList<Epginfo> arrayList = new ArrayList<>();
                if (paramString == null || paramString.trim().isEmpty()) {
                    arrayList = createDefaultEpgList(date);
                    hsEpg.put(savedEpgKey, arrayList);   //xuameng默认列表存入缓存
                    showEpgxu(date, arrayList);
                    parsingEpg = false;
                    return;
                }
                // xuameng XML EPG
                else if (isXmlEpgResponse(paramString)) {
                    new Thread(() -> {

                        synchronized (this) {
                            parsingEpg = true;
                        }

                        try {
                            ArrayList<Epginfo> xmlList =
                                    parseXmlEpg(paramString, finalEpgTagName, date);

                            runOnUiThread(() -> {
                                if (xmlList != null && xmlList.size() > 0) {
                                    hsEpg.put(savedEpgKey, xmlList);
                                    showEpgxu(date, xmlList);
                                } else {
                                    ArrayList<Epginfo> defaultList = createDefaultEpgList(date);
                                    hsEpg.put(savedEpgKey, defaultList);
                                    showEpgxu(date, defaultList);
                                }
                            });

                        } catch (Exception e) {
                            e.printStackTrace();
                            ArrayList<Epginfo> defaultList = createDefaultEpgList(date);
                            hsEpg.put(savedEpgKey, defaultList);
                            showEpgxu(date, defaultList);
                            parsingEpg = false;
                        } finally {
                            parsingEpg = false;
                        }
                    }).start();
                    return;
                }
	            // xuameng JSON EPG
                else if (paramString.contains("epg_data")) {
                    //xuameng 空指针   Log.d("返回的EPG信息", paramString != null ? paramString : "暂无当前节目单，聚汇直播欢迎您的观看！");
                    try {
                        final JSONArray jSONArray = new JSONObject(paramString).optJSONArray("epg_data");
                        if(jSONArray != null){
                            for (int b = 0; b < jSONArray.length(); b++) {
                                JSONObject jSONObject = jSONArray.getJSONObject(b);
                                String start = jSONObject.optString("start", "");
                                String end = jSONObject.optString("end", "");
                                if (start.length() >= 5 && start.compareTo("23:59") > 0) {
                                    break;   // xuameng 关键点：超过时间是直接停
                                }
                                Epginfo epgbcinfo = new Epginfo(date, jSONObject.optString("title"), date, start, end, b);
                                arrayList.add(epgbcinfo);
                            }
                        }
                    } catch (JSONException jSONException) {
                        jSONException.printStackTrace();
                    }
	            }
                if(arrayList != null && arrayList.size() > 0){
                   hsEpg.put(savedEpgKey, arrayList);  //xuameng默认列表存入缓存
                   showEpgxu(date, arrayList);
                }else{
                   arrayList = createDefaultEpgList(date);
                   hsEpg.put(savedEpgKey, arrayList);   //xuameng默认列表存入缓存
                   showEpgxu(date, arrayList);
                }
            }
        });
    }
    //显示底部EPG
    @SuppressLint("SetTextI18n") //xuameng乱码
    private void showBottomEpg() {
        if(!isCurrentLiveChannelValid()) { //xuameng 未选择频道空指针问题
            return;
        }
        if(isBack) return;
        liveEpgDateAdapter.setSelectedIndex(1); //xuameng频道EPG日期自动选今天
        if(channel_Name.getChannelName() != null) {
            ((TextView) findViewById(R.id.tv_channel_bar_name)).setText(channel_Name.getChannelName());
            ((TextView) findViewById(R.id.tv_channel_bottom_number)).setText("" + channel_Name.getChannelNum());
            ((TextView) findViewById(R.id.tv_current_program_time)).setText("暂无当前时段节目单，聚汇直播欢迎您的观看！");
            ((TextView) findViewById(R.id.tv_current_program_name)).setText("");
            ((TextView) findViewById(R.id.tv_next_program_time)).setText("许大师开发制作，请勿商用以及播放违法内容！");
            ((TextView) findViewById(R.id.tv_next_program_name)).setText("");
            String savedEpgKey = channel_Name.getChannelName() + "_" + Objects.requireNonNull(liveEpgDateAdapter.getItem(liveEpgDateAdapter.getSelectedIndex())).getDatePresented();
            String[] epgInfo = EpgUtil.getEpgInfo(channel_Name.getChannelName());
            final String finalEpgTagName = (epgInfo != null && !epgInfo[1].isEmpty()) ? epgInfo[1] : channel_Name.getChannelName(); //xuameng JSON中的频道名
            if (!channel_Name.getChannelLogo().isEmpty()) {
                logoUrl = channel_Name.getChannelLogo();
                updateChannelIcon(channel_Name.getChannelName(), logoUrl);
            } else {
                initLiveObj(); //xuameng 直播配置里有没有logo配置
            }
            if(logoUrl == null || logoUrl.isEmpty() || logoUrl.equals("false")) {
                updateChannelIcon(channel_Name.getChannelName(), epgInfo == null ? null : epgInfo[0]); //xuameng自带logo
            } else {
                String logo = logoUrl.replace("{name}", finalEpgTagName); //xuameng支持logourl
                updateChannelIcon(channel_Name.getChannelName(), logo);
            }
            if(hsEpg.containsKey(savedEpgKey)) {
                ArrayList arrayList = (ArrayList) hsEpg.get(savedEpgKey);
                if(arrayList != null && arrayList.size() > 0) {
                    Date date = new Date();
                    int size = arrayList.size() - 1;
                    while(size >= 0) {
                        if (date.after(((Epginfo) arrayList.get(size)).startdateTime) & date.before(((Epginfo) arrayList.get(size)).enddateTime)) {
                            //tip_epg1.setText(((Epginfo) arrayList.get(size)).start + "--" + ((Epginfo) arrayList.get(size)).end);
                            ((TextView) findViewById(R.id.tv_current_program_time)).setText(((Epginfo) arrayList.get(size)).start + "--" + ((Epginfo) arrayList.get(size)).end);   //xuameng修复EPG 重复显示
                            ((TextView) findViewById(R.id.tv_current_program_name)).setText(((Epginfo) arrayList.get(size)).title);
                            if(size != arrayList.size() - 1) {
                                //tip_epg2.setText(((Epginfo) arrayList.get(size + 1)).start + "--" + ((Epginfo) arrayList.get(size + 1)).end); //xuameng修复EPG低菜单下一个节目结束的时间
                                ((TextView) findViewById(R.id.tv_next_program_time)).setText(((Epginfo) arrayList.get(size + 1)).start + "--" + ((Epginfo) arrayList.get(size + 1)).end);   //xuameng修复EPG 重复显示
                                ((TextView) findViewById(R.id.tv_next_program_name)).setText(((Epginfo) arrayList.get(size + 1)).title);
                            }
                            break;
                        } else {
                            size--;
                        }
                    }
                }
                epgListAdapter.CanBack(currentLiveChannelItem.getinclude_back());
                epgListAdapter.setNewData(arrayList);
            }           
            HideBottomEpgTimer();  //隐藏底部菜单到计时
            backcontroller.setVisibility(View.GONE);    //xuameng 隐藏进度条
            Mtv_left_top_xu.setVisibility(View.GONE); //xuameng直播时隐藏回看左上图标
            mHideChannelListRun(); //xuameng显示EPG就隐藏左右菜单
            mHideSettingLayoutRun(); //xuameng显示EPG就隐藏左右菜单
            ll_epg.setVisibility(View.VISIBLE); //xuameng下面EPG菜单显示
            ll_right_top_loading.setVisibility(View.VISIBLE); //xuameng右上菜单显示
            view_line_XU.setVisibility(View.VISIBLE); //xuamengEPG中的横线
            showTimeXu(); //xuameng显示系统时间
            showNetSpeedXu(); //XUAMENG显示左上网速 
            if(channel_Name == null || channel_Name.getSourceNum() <= 1) {
                ((TextView) findViewById(R.id.tv_source)).setText("[线路源1/1]");
            } else {
                ((TextView) findViewById(R.id.tv_source)).setText("[线路源" + (channel_Name.getSourceIndex() + 1) + "/" + channel_Name.getSourceNum() + "]");
            }
            tv_right_top_channel_name.setText(channel_Name.getChannelName());
            tv_right_top_epg_name.setText(channel_Name.getChannelName());
        }
    }
    @SuppressLint("SetTextI18n") //xuameng乱码
    private void showBottomEpgXU() { //XUAMENG刷新EPG，要不不能自动刷新
        if(!isCurrentLiveChannelValidXu()) { //xuameng 未选择频道空指针问题
            return;
        }
        if(channel_Name.getChannelName() != null) {
            ((TextView) findViewById(R.id.tv_channel_bar_name)).setText(channel_Name.getChannelName());
            ((TextView) findViewById(R.id.tv_channel_bottom_number)).setText("" + channel_Name.getChannelNum());
            ((TextView) findViewById(R.id.tv_current_program_time)).setText("暂无当前时段节目单，聚汇直播欢迎您的观看！");
            ((TextView) findViewById(R.id.tv_current_program_name)).setText("");
            ((TextView) findViewById(R.id.tv_next_program_time)).setText("许大师开发制作，请勿商用以及播放违法内容！");
            ((TextView) findViewById(R.id.tv_next_program_name)).setText("");
            String savedEpgKey = channel_Name.getChannelName() + "_" + Objects.requireNonNull(liveEpgDateAdapter.getItem(liveEpgDateAdapter.getSelectedIndex())).getDatePresented();
            if(hsEpg.containsKey(savedEpgKey)) {
                ArrayList arrayList = (ArrayList) hsEpg.get(savedEpgKey);
                if(arrayList != null && arrayList.size() > 0) {
                    Date date = new Date();
                    int size = arrayList.size() - 1;
                    while(size >= 0) {
                        if (date.after(((Epginfo) arrayList.get(size)).startdateTime) & date.before(((Epginfo) arrayList.get(size)).enddateTime)) {
                            //tip_epg1.setText(((Epginfo) arrayList.get(size)).start + "--" + ((Epginfo) arrayList.get(size)).end);    用这个方式EPG会重复显示
                            ((TextView) findViewById(R.id.tv_current_program_time)).setText(((Epginfo) arrayList.get(size)).start + "--" + ((Epginfo) arrayList.get(size)).end);   //xuameng修复EPG 重复显示
                            ((TextView) findViewById(R.id.tv_current_program_name)).setText(((Epginfo) arrayList.get(size)).title);
                            if(size != arrayList.size() - 1) {
                                //tip_epg2.setText(((Epginfo) arrayList.get(size + 1)).start + "--" + ((Epginfo) arrayList.get(size + 1)).end); //xuameng修复EPG低菜单下一个节目结束的时间
                                ((TextView) findViewById(R.id.tv_next_program_time)).setText(((Epginfo) arrayList.get(size + 1)).start + "--" + ((Epginfo) arrayList.get(size + 1)).end);   //xuameng修复EPG 重复显示
                                ((TextView) findViewById(R.id.tv_next_program_name)).setText(((Epginfo) arrayList.get(size + 1)).title);
                            }
                            break;
                        } else {
                            size--;
                        }
                    }
                }
                epgListAdapter.CanBack(currentLiveChannelItem.getinclude_back());
                epgListAdapter.setNewData(arrayList);
            }
            if(channel_Name == null || channel_Name.getSourceNum() <= 1) {
                ((TextView) findViewById(R.id.tv_source)).setText("[线路源1/1]");
            } else {
                ((TextView) findViewById(R.id.tv_source)).setText("[线路源" + (channel_Name.getSourceIndex() + 1) + "/" + channel_Name.getSourceNum() + "]");
            }
            tv_right_top_channel_name.setText(channel_Name.getChannelName());
            tv_right_top_epg_name.setText(channel_Name.getChannelName());
        }
    }
    private void updateChannelIcon(String channelName, String logoUrl) {
        Picasso.get()  //xuameng 音乐旋转图标 台标
            .load(logoUrl)
            .resize(120,120)
            .transform(new RoundTransformation(MD5.string2MD5(logoUrl))
            .centerCorp(true)
            .roundRadius(AutoSizeUtils.mm2px(mContext, 50), RoundTransformation.RoundType.ALL))
            .placeholder(R.drawable.app_logo)
            .error(R.drawable.app_logo)
            .into(iv_circle_bg_xu);
            imgLiveIconXu.setVisibility(View.GONE);
            imgLiveIcon.setVisibility(View.VISIBLE);
            Picasso.get().load(logoUrl).placeholder(R.drawable.banner_xu).into(imgLiveIcon); // xuameng内不空显示banner
            liveIconNullBg.setVisibility(View.VISIBLE);
            liveIconNullText.setVisibility(View.VISIBLE);
            liveIconNullText.setVisibility(View.VISIBLE);
            liveIconNullText.setText("[频道编号" + channel_Name.getChannelNum() + "]"); // xuameng显示频道编号
    }
    //频道列表
    @SuppressLint("NotifyDataSetChanged")
    public void divLoadEpgRight(View view) {
        if(tvLeftChannelListLayout.getVisibility() == View.VISIBLE) {
            mHideChannelListRunXu(); //xuameng隐藏频道菜单
        }
        if(!isCurrentLiveChannelValid()) return; //xuameng 未选择频道空指针问题
        if(isTouch) {   //xuameng手机选择频道判断  显示正在播放频道所在组
            showChannelListTouch();   //xuameng 显示正在播放频道所在组
        }
        mChannelGroupView.setVisibility(View.GONE);
        divLoadEpg.setVisibility(View.GONE);
        divEpg.setVisibility(View.VISIBLE);
        divLoadEpgleft.setVisibility(View.VISIBLE);
        int SelectedIndexEpg = epgListAdapter.getSelectedIndex(); //xuameng当前选中的EPG
        if (SelectedIndexEpg >= 0  && SelectedIndexEpg < epgListAdapter.getItemCount()){  //xuameng不等于-1代表已有选中的EPG，防空指针
            // xuameng使用优化后的滚动方法
            customEpgScrollPos(SelectedIndexEpg);
        }
    }
    //频道列表
    public void divLoadEpgLeft(View view) {
        divEpg.setVisibility(View.GONE);
        divLoadEpgleft.setVisibility(View.GONE);
        mChannelGroupView.setVisibility(View.VISIBLE);
        divLoadEpg.setVisibility(View.VISIBLE);
        if(tvLeftChannelListLayout.getVisibility() == View.VISIBLE) {
            mHideChannelListRunXu(); //xuameng隐藏频道菜单
        }
    }
    private void xuexit() { //xuameng双击退出
        if(System.currentTimeMillis() - mExitTime < 2000) {
            mHandler.removeCallbacks(mConnectTimeoutChangeSourceRun);
            mHandler.removeCallbacks(mConnectTimeoutChangeSourceRunBack);
            mHandler.removeCallbacks(mConnectTimeoutChangeSourceRunBuffer);
            mHandler.removeCallbacks(mUpdateNetSpeedRun);
            mHandler.removeCallbacks(mUpdateNetSpeedRunXu);
            mHandler.removeCallbacks(mUpdateVodProgressXu);
            mHandler.removeCallbacks(myRunnableMusic);
            mHandler.removeCallbacks(mUpdateVodImageXu);
            mHandler.removeCallbacks(mUpdateTimeRun);
            mHandler.removeCallbacks(mUpdateTimeRunXu);
            if(mHandler != null) {
                mHandler.removeCallbacksAndMessages(null);
            }
            iv_circle_bg_xu.setVisibility(View.GONE); //xuameng音乐播放时图标
            MxuamengMusic.setVisibility(View.GONE); //xuameng播放音乐背景
            customVisualizer.setVisibility(View.GONE);  //xuameng播放音乐柱状图
            releaseVisualizer();  //xuameng音乐播放动画
            App.HideToast();  //xuameng HideToast
            cancelxToast();
            OkGo.getInstance().cancelTag("xuameng");
            cleanupAllTimers();
            if(mVideoView != null) {
                mVideoView.release();
                mVideoView = null;
            }
            super.onBackPressed();
        } else {
            mExitTime = System.currentTimeMillis();
            showLiveXu();
        }
    }
    private void xubackexit() { //xuameng双击退出回看
        if(System.currentTimeMillis() - mExitTimeBack < 2000) {
            isBack = false;
            Mtv_left_top_xu.setVisibility(View.GONE); //xuameng返回键隐藏左上回看菜单
            iv_Play_Xu.setVisibility(View.GONE); //回看暂停图标
            hideTimeXu(); //xuameng隐藏系统时间
            hideNetSpeedXu(); //XUAMENG隐藏左上网速
            liveEpgDateAdapter.setSelectedIndex(1); //xuameng频道EPG日期自动选今天
            mHandler.removeCallbacks(mConnectTimeoutChangeSourceRunBuffer);
            mHandler.removeCallbacks(mConnectTimeoutChangeSourceRunBack);
            mHandler.removeCallbacks(mConnectTimeoutChangeSourceRun);
            cancelxToast();
            App.HideToast();  //xuameng HideToast
            playXuSource();
        } else {
            mExitTimeBack = System.currentTimeMillis();
            showToastBack();   //xuameng 退出回看
        }
    }
    @Override
    public void onBackPressed() { //xuameng返回键
        if(tvLeftChannelListLayout.getVisibility() == View.VISIBLE) {
            mHideChannelListRun();
        } else if(tvRightSettingLayout.getVisibility() == View.VISIBLE) {
            mHideSettingLayoutRun();
        } else if(backcontroller.getVisibility() == View.VISIBLE) {
            HideBottomEpg();  //隐藏底部菜单
        } else if(isLl_epgVisible()) {
            HideBottomEpg(); //隐藏底部菜单
        } else if(isBack) {
            xubackexit(); //xuameng回放双击退出
        } else {
            xuexit(); //xuameng双击退出
        }
    }
    private void ExitLiveOnSetting() { //xuameng设置中推出直播
        mHandler.removeCallbacks(mConnectTimeoutChangeSourceRun);
        mHandler.removeCallbacks(mConnectTimeoutChangeSourceRunBack);
        mHandler.removeCallbacks(mConnectTimeoutChangeSourceRunBuffer);
        mHandler.removeCallbacks(mUpdateNetSpeedRun);
        mHandler.removeCallbacks(mUpdateNetSpeedRunXu);
        mHandler.removeCallbacks(mUpdateVodProgressXu);
        mHandler.removeCallbacks(myRunnableMusic);
        mHandler.removeCallbacks(mUpdateVodImageXu);
        mHandler.removeCallbacks(mUpdateTimeRun);
        mHandler.removeCallbacks(mUpdateTimeRunXu);
        if(mHandler != null) {
            mHandler.removeCallbacksAndMessages(null);
        }
        iv_circle_bg_xu.setVisibility(View.GONE); //xuameng音乐播放时图标
        MxuamengMusic.setVisibility(View.GONE); //xuameng播放音乐背景
        customVisualizer.setVisibility(View.GONE);  //xuameng播放音乐柱状图
        releaseVisualizer();  //xuameng音乐播放动画
        App.HideToast();  //xuameng HideToast
        cancelxToast();
        OkGo.getInstance().cancelTag("xuameng");
        cleanupAllTimers();
        if(mVideoView != null) {
            mVideoView.release();
            mVideoView = null;
        }
        super.onBackPressed();
    }
    private final Runnable mPlaySelectedChannel = new Runnable() {
        @Override
        public void run() {
            tvSelectedChannel.setVisibility(View.GONE);
            tvSelectedChannel.setText("");
            int grpIndx = 1;  // 从第2组开始（跳过"我的收藏"组）
            int chaIndx = 1;
            int getMin = 1;
            int getMax;
            for(int j = 1; j < liveChannelGroupList.size(); j++) { //xuameng循环频道组
                getMax = getMin + getLiveChannelsXu(j).size() - 1;     //xuameng数字选台时用跳过密码频道验证获取全部频道编号
                if(selectedChannelNumber >= getMin && selectedChannelNumber <= getMax) {
                    grpIndx = j;
                    chaIndx = selectedChannelNumber - getMin + 1;
                    isTVNUM = true; //xuameng以获取到频道编号
                    break;
                } else {
                    getMin = getMax + 1;
                }
            }
            if(selectedChannelNumber > 0) {
                if(!isTVNUM) { //xuameng没获取到频道编号
                    selectedChannelNumber = 0;
                    App.showToastShort(mContext, "聚汇直播提示您：无此频道编号！");
                    return;
                }
                if(isNeedInputPassword(grpIndx)) {
                    selectedChannelNumber = 0;
                    App.showToastShort(mContext, "聚汇直播提示您：此为加密频道！");
                    return;
                }
                playChannel(grpIndx, chaIndx - 1, false); //xuameng获取到编号播放
            } else {
                App.showToastShort(mContext, "聚汇直播提示您：无此频道编号！");    //xuameng编号为0
            }
            selectedChannelNumber = 0;
        }
    };
    private void numericKeyDown(int digit) {
        selectedChannelNumber = selectedChannelNumber * 10 + digit;
        if(selectedChannelNumber > 99999) {
            selectedChannelNumber = 0;
        }
        if(backcontroller.getVisibility() == View.VISIBLE) {
            HideBottomEpg();  //隐藏底部菜单
        }
        if(isLl_epgVisible()) {
            HideBottomEpg();  //隐藏底部菜单
        }
        mHandler.removeCallbacks(mConnectTimeoutChangeSourceRun);
        mHandler.removeCallbacks(mConnectTimeoutChangeSourceRunBack);
        mHandler.removeCallbacks(mConnectTimeoutChangeSourceRunBuffer);
        InputFilter[] filters = new InputFilter[1];
        filters[0] = new InputFilter.LengthFilter(5); // XUAMENG限制输入长度为5位
        tvSelectedChannel.setFilters(filters);
        tvSelectedChannel.setText(Integer.toString(selectedChannelNumber));
        tvSelectedChannel.setVisibility(View.VISIBLE);
        isTVNUM = false;
        mHandler.removeCallbacks(mPlaySelectedChannel);
        mHandler.postDelayed(mPlaySelectedChannel, 2500);
    }
    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        if(event.getAction() == KeyEvent.ACTION_DOWN) {
            int keyCode = event.getKeyCode();
            if(keyCode == KeyEvent.KEYCODE_MENU) { //xuameng回看时控制
                if(isBack) {
                    if(backcontroller.getVisibility() == View.VISIBLE) {
                        HideBottomEpg(); //隐藏底部菜单
                    } else {
                        showProgressBars(true);
                    }
                    return true;
                } else {
                    showSettingGroup();
                    return false;
                }
            } else if(!isListOrSettingLayoutVisible()) {
                switch(keyCode) {
                    case KeyEvent.KEYCODE_DPAD_UP:
                        if(isBack) { //xuameng回看时控制
                            if(backcontroller.getVisibility() == View.VISIBLE) {
                                HideBottomEpg(); //隐藏底部菜单
                            } else if(backcontroller.getVisibility() == View.GONE) {
                                showProgressBars(true);
                            }
                        } else if(System.currentTimeMillis() - mExitTimeUp < 1200) { //xuameng小于1.2秒换台
                            if(Hawk.get(HawkConfig.LIVE_CHANNEL_REVERSE, false)) {
                                playNext();
                            } else {
                                playPrevious();
                            }
                        } else if(isVOD) {
                            if(backcontroller.getVisibility() == View.VISIBLE) {
                                mExitTimeUp = System.currentTimeMillis();
                                HideBottomEpg(); //隐藏底部菜单
                            } else if(backcontroller.getVisibility() == View.GONE) {
                                mExitTimeUp = System.currentTimeMillis();
                                showProgressBars(true);
                            }
                        } else if(isLl_epgVisible()) {
                            mExitTimeUp = System.currentTimeMillis();
                            HideBottomEpg(); //隐藏底部菜单
                        } else if(!isLl_epgVisible()) {
                            mExitTimeUp = System.currentTimeMillis();
                            showBottomEpg(); //xuameng显示EPG和上面菜单
                        }
                        break;
                    case KeyEvent.KEYCODE_DPAD_DOWN: //xuameng回看时控制
                        if(isBack) {
                            if(backcontroller.getVisibility() == View.VISIBLE) {
                                HideBottomEpg(); //隐藏底部菜单
                            } else if(backcontroller.getVisibility() == View.GONE) {
                                showProgressBars(true);
                            }
                        } else if(System.currentTimeMillis() - mExitTimeDown < 1200) {
                            if(Hawk.get(HawkConfig.LIVE_CHANNEL_REVERSE, false)) {
                                playPrevious();
                            } else {
                                playNext();
                            }
                        } else if(isVOD) {
                            if(backcontroller.getVisibility() == View.VISIBLE) {
                                mExitTimeDown = System.currentTimeMillis();
                                HideBottomEpg(); //隐藏底部菜单
                            } else if(backcontroller.getVisibility() == View.GONE) {
                                mExitTimeDown = System.currentTimeMillis();
                                showProgressBars(true);
                            }
                        } else if(isLl_epgVisible()) {
                            mExitTimeDown = System.currentTimeMillis();
                            HideBottomEpg(); //隐藏底部菜单
                        } else if(!isLl_epgVisible()) {
                            mExitTimeDown = System.currentTimeMillis();
                            showBottomEpg(); //xuameng显示EPG和上面菜单
                        }
                        break;
                    case KeyEvent.KEYCODE_DPAD_LEFT:
                        if(isBack || isVOD) {
                            if(backcontroller.getVisibility() == View.VISIBLE) {   //xuameng左右键与seekbar调节进度冲突
                            }else{
                               showProgressBars(true);
						    }
                        } else {
                            playPreSource(); //xuameng 直播时按左键把弹出菜单改为换源
                        }
                        break;
                    case KeyEvent.KEYCODE_DPAD_RIGHT:
                        if(isBack || isVOD) {
                            if(backcontroller.getVisibility() == View.VISIBLE) {    //xuameng左右键与seekbar调节进度冲突
                            }else{
                               showProgressBars(true);
						    }
                        } else {
                            playNextSource(); //xuameng 直播时按右键把弹出菜单改为换源
                        }
                        break;
                    case KeyEvent.KEYCODE_DPAD_CENTER: //xuameng 修复回看时不能暂停，弹出菜单问题
                        if(mVideoView == null) return true;
                        if(isBack) {
                            if(backcontroller.getVisibility() == View.VISIBLE) {   //xuameng确认键与暂停键冲突
                            }else if(mVideoView.isPlaying()) {
                                showProgressBars(true);
                            }else{
                                mVideoView.start();
                                iv_playpause.setText("暂停"); 
                                iv_Play_Xu.setVisibility(View.GONE); //回看暂停图标
                            }
                        } else if(isVOD) {
                            if(backcontroller.getVisibility() == View.VISIBLE) {
                            }else {
                                showChannelList();
                            }
                        } else {
                            showChannelList();
                        }
                        break;
                    case KeyEvent.KEYCODE_ENTER: //xuameng 修复回看时不能暂停，弹出菜单问题
                        if(mVideoView == null) return true;
                        if(isBack) {
                            if(backcontroller.getVisibility() == View.VISIBLE) {   //xuameng确认键与暂停键冲突
                            }else if(mVideoView.isPlaying()) {
                                showProgressBars(true);
                            }else{
                                mVideoView.start();
                                iv_playpause.setText("暂停"); 
                                iv_Play_Xu.setVisibility(View.GONE); //回看暂停图标
                            }
                        } else if(isVOD) {
                            if(backcontroller.getVisibility() == View.VISIBLE) {
                            }else {
                                showChannelList();
                            }
                        } else {
                            showChannelList();
                        }
                        break;
                    case KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE: //xuameng 修复回看时不能暂停，弹出菜单问题
                        if(mVideoView == null) return true;
                        if(isBack) {
                            if(backcontroller.getVisibility() == View.VISIBLE) {   //xuameng确认键与暂停键冲突
                            }else if(mVideoView.isPlaying()) {
                                showProgressBars(true);
                            }else{
                                mVideoView.start();
                                iv_playpause.setText("暂停"); 
                                iv_Play_Xu.setVisibility(View.GONE); //回看暂停图标
                            }
                        } else if(isVOD) {
                            if(backcontroller.getVisibility() == View.VISIBLE) {
                            }else {
                                showChannelList();
                            }
                        } else {
                            showChannelList();
                        }
                        break;
                    default:
                        if(keyCode >= KeyEvent.KEYCODE_0 && keyCode <= KeyEvent.KEYCODE_9) { //xuameng遥控数字键切换频道
                            keyCode -= KeyEvent.KEYCODE_0;
                        } else if(keyCode >= KeyEvent.KEYCODE_NUMPAD_0 && keyCode <= KeyEvent.KEYCODE_NUMPAD_9) {
                            keyCode -= KeyEvent.KEYCODE_NUMPAD_0;
                        } else {
                            break;
                        }
                        numericKeyDown(keyCode);
                }
            }
        } else if(event.getAction() == KeyEvent.ACTION_UP) {}
        return super.dispatchKeyEvent(event);
    }
    @Override
    protected void onResume() {
        super.onResume();
        if(mVideoView != null) {
            mVideoView.resume();
        }
    }
    @Override
    protected void onPause() {
        super.onPause();
        if(mVideoView != null) {
            mVideoView.pause();
        }
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
        mHandler.removeCallbacks(mConnectTimeoutChangeSourceRun);
        mHandler.removeCallbacks(mConnectTimeoutChangeSourceRunBack);
        mHandler.removeCallbacks(mConnectTimeoutChangeSourceRunBuffer);
        mHandler.removeCallbacks(mUpdateNetSpeedRun);
        mHandler.removeCallbacks(mUpdateNetSpeedRunXu);
        mHandler.removeCallbacks(mUpdateVodProgressXu);
        mHandler.removeCallbacks(myRunnableMusic);
        mHandler.removeCallbacks(mUpdateVodImageXu);
        mHandler.removeCallbacks(mUpdateTimeRun);
        mHandler.removeCallbacks(mUpdateTimeRunXu);
        if(mHandler != null) {
            mHandler.removeCallbacksAndMessages(null);
        }
        iv_circle_bg_xu.setVisibility(View.GONE); //xuameng音乐播放时图标
        MxuamengMusic.setVisibility(View.GONE); //xuameng播放音乐背景
        customVisualizer.setVisibility(View.GONE);  //xuameng播放音乐柱状图
        releaseVisualizer();  //xuameng音乐播放动画
        App.HideToast();  //xuameng HideToast
        cancelxToast();
        OkGo.getInstance().cancelTag("xuameng");
        cleanupAllTimers();
        if(mVideoView != null) {
            mVideoView.release();
            mVideoView = null;
        }
    }
    private void showChannelList() {
        if(liveChannelGroupList.isEmpty()) return; //xuameng新增
        if(tvRightSettingLayout.getVisibility() == View.VISIBLE) {
            mHideSettingLayoutRun();
            return;
        }
        if(isVOD) {
            Mtv_left_top_xu.setVisibility(View.GONE);
        }
        if(tvLeftChannelListLayout.getVisibility() == View.INVISIBLE) {
            //重新载入上一次状态
            liveChannelItemAdapter.setNewData(getLiveChannels(currentChannelGroupIndex));
            if(currentLiveChannelIndex > -1) mLiveChannelView.scrollToPosition(currentLiveChannelIndex); //xuameng先滚动再选择防止空指针
            mChannelGroupView.scrollToPosition(currentChannelGroupIndex); //xuameng先滚动再选择防止空指针
            //      mChannelGroupView.setSelection(currentChannelGroupIndex); //xuameng先滚动再选择防止空指针
            //       mLiveChannelView.setSelection(currentLiveChannelIndex); //xuameng先滚动再选择防止空指针
            if(countDownTimer10 != null) {
                countDownTimer10.cancel();
            }
            countDownTimer10 = new CountDownTimer(20, 10) { //底部epg隐藏时间设定
                public void onTick(long j) {}
                public void onFinish() {
                    mFocusCurrentChannelAndShowChannelList();
                }
            };
            countDownTimer10.start();
        } else {
            mHideChannelListRun();
        }
    }
    private void showChannelListTouch() {
        //重新载入上一次状态
        liveChannelItemAdapter.setNewData(getLiveChannels(currentChannelGroupIndex));
        if(currentLiveChannelIndex > -1) mLiveChannelView.scrollToPosition(currentLiveChannelIndex); //xuameng先滚动再选择防止空指针
        mChannelGroupView.scrollToPosition(currentChannelGroupIndex); //xuameng先滚动再选择防止空指针
        //        mChannelGroupView.setSelection(currentChannelGroupIndex); //xuameng先滚动再选择防止空指针
        //        mLiveChannelView.setSelection(currentLiveChannelIndex); //xuameng先滚动再选择防止空指针
        if(countDownTimer10 != null) {
            countDownTimer10.cancel();
        }
        countDownTimer10 = new CountDownTimer(20, 10) { //底部epg隐藏时间设定
            public void onTick(long j) {}
            public void onFinish() {
                mFocusCurrentChannelAndShowChannelList();
            }
        };
        countDownTimer10.start();
    }
    private void mFocusCurrentChannelAndShowChannelList() { //xuameng左侧菜单显示
        if(mChannelGroupView.isScrolling() || mLiveChannelView.isScrolling() || mChannelGroupView.isComputingLayout() || mLiveChannelView.isComputingLayout()) {
            if(countDownTimer20 != null) {
                countDownTimer20.cancel();
            }
            countDownTimer20 = new CountDownTimer(20, 10) { //底部epg隐藏时间设定
                public void onTick(long j) {}
                public void onFinish() {
                    mFocusCurrentChannelAndShowChannelList();
                }
            };
            countDownTimer20.start();
        } else {
            mFocusCurrentChannelAndShowChannelListXu();
        }
    }
    private void mFocusCurrentChannelAndShowChannelListXu() { //xuameng左侧菜单显示
        epgListAdapter.getSelectedIndex(); //xuamengEPG打开菜单自动变颜色 
        liveChannelGroupAdapter.setSelectedGroupIndex(currentChannelGroupIndex);
        liveChannelItemAdapter.setSelectedChannelIndex(currentLiveChannelIndex);
        mChannelGroupView.setSelection(currentChannelGroupIndex); //xuameng先滚动再选择防止空指针
        mLiveChannelView.setSelection(currentLiveChannelIndex); //xuameng先滚动再选择防止空指针
        RecyclerView.ViewHolder holder = mLiveChannelView.findViewHolderForAdapterPosition(currentLiveChannelIndex);
        if(holder != null) holder.itemView.requestFocus();
        tvLeftChannelListLayout.setVisibility(View.VISIBLE);
        tvLeftChannelListLayout.requestLayout(); //xuameng surface按键不好使
        HideBottomEpg(); //隐藏底部菜单
        isShowlist = true;
        ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) tvLeftChannelListLayout.getLayoutParams();
        if(countDownTimer5 != null) {
            countDownTimer5.cancel();
        }
        if(countDownTimer7 != null) {
            countDownTimer7.cancel();
        }
        countDownTimer5 = new CountDownTimer(5000, 1000) { //底部epg隐藏时间设定
            public void onTick(long j) {}
            public void onFinish() {
                mHideChannelListRun();
            }
        };
        countDownTimer5.start();
    }
    private void mHideChannelListRun() { //xuameng左侧菜单隐藏
        ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) tvLeftChannelListLayout.getLayoutParams();
        isShowlist = false;
        if(tvLeftChannelListLayout.getVisibility() == View.VISIBLE) {
            tvLeftChannelListLayout.setVisibility(View.INVISIBLE);
        }
        if(isVOD) {
            Mtv_left_top_xu.setVisibility(View.VISIBLE);
        }
        if(countDownTimer7 != null) {
            countDownTimer7.cancel();
        }
        liveEpgDateAdapter.setSelectedIndex(1);   //xuameng频道EPG日期自动选今天
        getEpg(new Date());
    }
    private void mHideChannelListRunXu() { //xuameng左侧菜单延时5秒隐藏
        if(countDownTimer7 != null) {
            countDownTimer7.cancel();
        }
        if(countDownTimer5 != null) {
            countDownTimer5.cancel();
        }
        countDownTimer7 = new CountDownTimer(5000, 1000) { //xuameng左侧菜单延时5秒时间设定
            public void onTick(long j) {}
            public void onFinish() {
                mHideChannelListRun();
            }
        };
        countDownTimer7.start();
    }
    private HashMap < String, String > liveWebHeader() { //xuameng自定义UA
        return Hawk.get(HawkConfig.LIVE_WEB_HEADER);
    }
    private HashMap<String, String> liveChannelHeader() {  //xuameng自定义UA  如M3U里有用M3U的
        if (currentLiveChannelItem == null) return liveWebHeader();
        HashMap<String, String> header = new HashMap<>();
        HashMap<String, String> liveHeader = liveWebHeader();
        if (liveHeader != null) header.putAll(liveHeader);
        if (currentLiveChannelItem.getHeaders() != null) {
            header.putAll(currentLiveChannelItem.getHeaders());
        }
        if (header.isEmpty()) return null;
        return header;
    }
    private boolean playChannel(int channelGroupIndex, int liveChannelIndex, boolean changeSource) { //xuameng播放
        if(mVideoView == null) return true; //XUAMENG可能会引起空指针问题的修复
        // xuameng 1. 获取目标频道组名称，判断是否为“我的收藏”
        // xuameng 2. 如果是“我的收藏”组，跳过相同频道检查；否则，执行原有检查
        String targetGroupName = liveChannelGroupList.get(channelGroupIndex).getGroupName();
        boolean isFavoriteGroup = "我的收藏".equals(targetGroupName);
        if(!isFavoriteGroup && (channelGroupIndex == currentChannelGroupIndex && liveChannelIndex == currentLiveChannelIndex && !changeSource) || (changeSource && currentLiveChannelItem.getSourceNum() == 1) && !XuSource) {
            // xuamengEPG日期自动选今天
            liveEpgDateAdapter.setSelectedIndex(1); //xuameng频道EPG日期自动选今天
            if(tvLeftChannelListLayout.getVisibility() == View.VISIBLE  && TimeoutChangeSource || tvRightSettingLayout.getVisibility() == View.VISIBLE && TimeoutChangeSource) {
                App.showToastShort(mContext, "聚汇直播提示您：播放失败！自动切换中！");
                TimeoutChangeSource = false;  //xuameng是否自动换源
            }else{
                getEpg(new Date());
                if(isVOD) {
                    if(backcontroller.getVisibility() == View.GONE) {
                       showProgressBars(true);
                       TimeoutChangeSource = false;  //xuameng是否自动换源
                    }
                }else{
                    showBottomEpg();
                    TimeoutChangeSource = false;  //xuameng是否自动换源
                }
		    }
            return true;
        }
        if(mVideoView == null) return true; //XUAMENG可能会引起空指针问题的修复
        mVideoView.release(); //XUAMENG可能会引起空指针问题的修复
        if(!changeSource) {
            currentChannelGroupIndex = channelGroupIndex;
            currentLiveChannelIndex = liveChannelIndex;
            currentLiveChannelItem = getLiveChannels(currentChannelGroupIndex).get(currentLiveChannelIndex);
            // ========== xuameng新增：关键修复 - 检查获取到的频道是否为占位项 ==========
            if (currentLiveChannelItem != null && currentLiveChannelItem.getChannelIndex() == -1) {
                // xuameng如果当前频道是占位项（"暂无收藏"），则主动寻找下一个有效频道
                Integer[] nextValidChannel = getNextChannel(Hawk.get(HawkConfig.LIVE_CHANNEL_REVERSE, false) ? -1 : 1);
                // xuameng递归调用 playChannel，播放找到的有效频道
                return playChannel(nextValidChannel[0], nextValidChannel[1], false);
            }
            // ========== xuameng 新增结束 ==========
            Hawk.put(HawkConfig.LIVE_CHANNEL, currentLiveChannelItem.getChannelName());
            HawkUtils.setLastLiveChannelGroup(liveChannelGroupList.get(currentChannelGroupIndex).getGroupName()); //xuameng记忆频道组
            livePlayerManager.getLiveChannelPlayer(mVideoView, currentLiveChannelItem.getChannelName());
        }
        channel_Name = currentLiveChannelItem;
        isBack = false;
        XuSource = false;
        isVOD = false;
        HideBottomEpg(); //隐藏底部菜单
        if(currentLiveChannelItem.getUrl().contains("PLTV/") || currentLiveChannelItem.getUrl().contains("TVOD/")) { //xuameng判断直播源URL中有没有PLTV字符，有才可以时移
            currentLiveChannelItem.setinclude_back(true);
        } else {
            currentLiveChannelItem.setinclude_back(false);
        }

        if(tvLeftChannelListLayout.getVisibility() == View.VISIBLE  && TimeoutChangeSource || tvRightSettingLayout.getVisibility() == View.VISIBLE && TimeoutChangeSource) {
            App.showToastShort(mContext, "聚汇直播提示您：播放失败！自动切换中！");
            TimeoutChangeSource = false;  //xuameng是否自动换源
        }else{
		    getEpg(new Date());
            showBottomEpg(); //XUAMENG重要点击频道播放，上面的不重新播放。只显示EPG
            TimeoutChangeSource = false;  //xuameng是否自动换源
        }

        liveEpgDateAdapter.setSelectedIndex(1); //xuameng频道EPG日期自动选今天
        simSeekPosition = 0; //XUAMENG重要,换视频时重新记录进度
        simSlideOffset = 0; //XUAMENG重要,换视频时重新记录进度
        if(liveChannelHeader()!=null)LOG.i("echo-"+liveChannelHeader().toString());
        mVideoView.setUrl(currentLiveChannelItem.getUrl(),liveChannelHeader());
        playUrl = currentLiveChannelItem.getUrl();
        mVideoView.start();
        if(iv_Play_Xu.getVisibility() == View.VISIBLE) {
            iv_Play_Xu.setVisibility(View.GONE); //回看暂停图标
        }
        return true;
    }
    private boolean getChannelEpg(int channelGroupIndex, int liveChannelIndex) { //xuameng 频道列表切换EPG
        currentChannelGroupIndexXu = channelGroupIndex; //xuameng重要频道组
        currentLiveChannelIndexXu = liveChannelIndex; //xuameng重要频道名称
        // xuameng添加空列表检查
        ArrayList<LiveChannelItem> channels = getLiveChannels(currentChannelGroupIndexXu);
        if(channels == null || channels.isEmpty()) {
            return false;
        }
        
        // xuameng添加索引范围检查
        if(currentLiveChannelIndexXu < 0 || currentLiveChannelIndexXu >= channels.size()) {
            return false;
        }

        currentLiveChannelItemXu = channels.get(currentLiveChannelIndexXu);
        // ========== xuameng新增：检查是否为占位项 ==========
        if (currentLiveChannelItemXu != null && currentLiveChannelItemXu.getChannelIndex() == -1) {
            // 如果是占位项，直接返回false，不更新EPG
            return false;
        }
        // ========== xuameng 新增结束 ==========
        liveEpgDateAdapter.setSelectedIndex(1); //xuameng频道EPG日期自动选今天

        channel_NameXu = currentLiveChannelItemXu; //xuameng重要EPG名称
        if(currentLiveChannelItemXu.getUrl().contains("PLTV/") || currentLiveChannelItemXu.getUrl().contains("TVOD/")) { //xuameng判断直播源URL中有没有PLTV字符，有才可以时移
            currentLiveChannelItemXu.setinclude_back(true);
        } else {
            currentLiveChannelItemXu.setinclude_back(false);
        }
        getEpgxu(new Date()); //xuameng重要EPG名称
        return true;
    }
    private void playNext() { //xuameng 下一个频道
        if(mVideoView == null) {
            return;
        }
        if(!isCurrentLiveChannelValid()) { //xuameng 未选择频道空指针问题
            return;
        }
        int channelGroupIndexXu = currentChannelGroupIndex; //xuameng当前选定的频道组
        ArrayList<LiveChannelItem> channels = getLiveChannels(channelGroupIndexXu);
        if(!Hawk.get(HawkConfig.LIVE_CROSS_GROUP, false) && !channels.isEmpty() &&    //xuameng 占位符判断
            channels.get(0).getChannelIndex() == -1) {
            App.showToastShort(mContext, "聚汇直播提示您：未选择跨选分类且本组频道为空！");
            return;
        }
        else if(liveChannelGroupList.size() - 1 < 1 && getLiveChannels(channelGroupIndexXu).size() - 1 < 1) { //如果只有一个频道组就播放当前频道，不胯下胯下跨选频道组
            App.showToastShort(mContext, "聚汇直播提示您：只有一个频道！");
            return;
        }
        else if(!Hawk.get(HawkConfig.LIVE_CROSS_GROUP, false) && getLiveChannels(channelGroupIndexXu).size() - 1 < 1) {
            App.showToastShort(mContext, "聚汇直播提示您：未选择跨选分类且本组只有一个频道");
            return;
        }
        Integer[] groupChannelIndex = getNextChannel(1);
        playChannel(groupChannelIndex[0], groupChannelIndex[1], false);
    }
    private void playPrevious() {
        if(mVideoView == null) {
            return;
        }
        if(!isCurrentLiveChannelValid()) { //xuameng 未选择频道空指针问题
            return;
        }
        int channelGroupIndexXu = currentChannelGroupIndex; //xuameng当前选定的频道组
        ArrayList<LiveChannelItem> channels = getLiveChannels(channelGroupIndexXu);
        if(!Hawk.get(HawkConfig.LIVE_CROSS_GROUP, false) && !channels.isEmpty() &&   //xuameng 占位符判断
            channels.get(0).getChannelIndex() == -1) {
            App.showToastShort(mContext, "聚汇直播提示您：未选择跨选分类且本组频道为空！");
            return;
        }
        else if(liveChannelGroupList.size() - 1 < 1 && getLiveChannels(channelGroupIndexXu).size() - 1 < 1) { //如果只有一个频道组就播放当前频道，不胯下胯下跨选频道组
            App.showToastShort(mContext, "聚汇直播提示您：只有一个频道！");
            return;
        }
        else if(!Hawk.get(HawkConfig.LIVE_CROSS_GROUP, false) && getLiveChannels(channelGroupIndexXu).size() - 1 < 1) {
            App.showToastShort(mContext, "聚汇直播提示您：未选择跨选分类且本组只有一个频道");
            return;
        }
        Integer[] groupChannelIndex = getNextChannel(-1);
        playChannel(groupChannelIndex[0], groupChannelIndex[1], false);
    }
    public void playPreSource() {
        if(mVideoView == null) {
            return;
        }
        if(!isCurrentLiveChannelValid()) { //xuameng 未选择频道空指针问题
            return;
        }
        currentLiveChannelItem.preSource();
        playChannel(currentChannelGroupIndex, currentLiveChannelIndex, true);
    }
    public void playNextSource() {
        if(mVideoView == null) {
            return;
        }
        if(!isCurrentLiveChannelValid()) { //xuameng 未选择频道空指针问题
            return;
        }
        currentLiveChannelItem.nextSource();
        playChannel(currentChannelGroupIndex, currentLiveChannelIndex, true);
    }
    public void playXuSource() {
        if(mVideoView == null) {
            return;
        }
        if(!isCurrentLiveChannelValid()) { //xuameng 未选择频道空指针问题
            return;
        }
        XuSource = true;
        currentLiveChannelItem.getUrl();
        playChannel(currentChannelGroupIndex, currentLiveChannelIndex, true);
    }
    //显示设置列表
    private void showSettingGroup() {
        if(tvLeftChannelListLayout.getVisibility() == View.VISIBLE) {
            mHideChannelListRun();
        }
        if(tvRightSettingLayout.getVisibility() == View.INVISIBLE) {
            if(!isCurrentLiveChannelValid()) return;
            //重新载入默认状态
            if(iv_Play_Xu.getVisibility() == View.VISIBLE) {
                iv_Play_Xu.setVisibility(View.GONE); //回看暂停图标
            }
            loadCurrentSourceList();
            liveSettingGroupAdapter.setNewData(liveSettingGroupList);
            selectSettingGroup(0, false);
            mSettingGroupView.scrollToPosition(0);
            mSettingItemView.scrollToPosition(currentLiveChannelItem.getSourceIndex());
            if(countDownTimer22 != null) {
                countDownTimer22.cancel();
            }
            countDownTimer22 = new CountDownTimer(20, 10) { //XUAMENG显示右侧菜单时间设定
                public void onTick(long j) {}
                public void onFinish() {
                    mFocusAndShowSettingGroup();
                }
            };
            countDownTimer22.start();
        } else {
            mHideSettingLayoutRun();
        }
    }
    private void mFocusAndShowSettingGroup() { //XUAMENG显示右侧菜单
        if(mSettingGroupView.isScrolling() || mSettingItemView.isScrolling() || mSettingGroupView.isComputingLayout() || mSettingItemView.isComputingLayout()) {
            if(countDownTimer21 != null) {
                countDownTimer21.cancel();
            }
            countDownTimer21 = new CountDownTimer(20, 10) { //显示设置菜单时间设定
                public void onTick(long j) {}
                public void onFinish() {
                    mFocusAndShowSettingGroup();
                }
            };
            countDownTimer21.start();
        } else {
            mFocusAndShowSettingGroupXu();
        }
    }
    private void mFocusAndShowSettingGroupXu() { //XUAMENG显示右侧菜单
        RecyclerView.ViewHolder holder = mSettingGroupView.findViewHolderForAdapterPosition(0);
        if(holder != null) holder.itemView.requestFocus();
        tvRightSettingLayout.setVisibility(View.VISIBLE);
        tvRightSettingLayout.requestLayout(); //xuameng surface按键不好使
        HideBottomEpg(); //隐藏底部菜单
        hideNetSpeed(); //xuameng隐藏右下网速
        hideTime(); //xuameng隐藏右下系统时间
        ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) tvRightSettingLayout.getLayoutParams();
        if(countDownTimer6 != null) {
            countDownTimer6.cancel();
        }
        if(countDownTimer8 != null) {
            countDownTimer8.cancel();
        }
        countDownTimer6 = new CountDownTimer(5000, 1000) { //XUAMENG时间设定
            public void onTick(long j) {}
            public void onFinish() {
                mHideSettingLayoutRun();
            }
        };
        countDownTimer6.start();
    }
    private void mHideSettingLayoutRun() { //XUAMENG隐藏右侧菜单
        ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) tvRightSettingLayout.getLayoutParams();
        if(tvRightSettingLayout.getVisibility() == View.VISIBLE) {
            tvRightSettingLayout.setVisibility(View.INVISIBLE);
            liveSettingGroupAdapter.setSelectedGroupIndex(-1);
            showTime(); //XUAMENG显示右下时间
            showNetSpeed(); //XUAMENG显示右下网速
            if(mVideoView == null) return;
            if(isVOD) {
                if(!mVideoView.isPlaying()) {
                    iv_Play_Xu.setVisibility(View.VISIBLE); //回看暂停图标
                }
            }
        }
    }
    private void mHideSettingLayoutRunXu() { //XUAMENG隐藏右侧延时5秒菜单
        if(countDownTimer8 != null) {
            countDownTimer8.cancel();
        }
        if(countDownTimer6 != null) {
            countDownTimer6.cancel();
        }
        countDownTimer8 = new CountDownTimer(5000, 1000) { //xuameng 设置菜单隐藏时间
            public void onTick(long j) {}
            public void onFinish() {
                mHideSettingLayoutRun();
            }
        };
        countDownTimer8.start();
    }
    //laodao 7天Epg数据绑定和展示
    private void initEpgListView() {
        mRightEpgList.setHasFixedSize(true);
        mRightEpgList.setItemAnimator(null);   //xuameng禁用TVRecyclerView动画
        mRightEpgList.setLayoutManager(new V7LinearLayoutManager(this.mContext, 1, false));
        // xuameng获取 LayoutManager 并初始化平滑滚动器  开始
        mRightEpgListLayoutMgr = (V7LinearLayoutManager) mRightEpgList.getLayoutManager();
        // xuameng初始化平滑滚动器
        smoothScrollerEpg = new LinearSmoothScroller(this) {
            @Override
            protected float calculateSpeedPerPixel(DisplayMetrics displayMetrics) {
                return 50f / displayMetrics.densityDpi; // 控制滚动速度   数越小越快
            }
        
            @Override
            public PointF computeScrollVectorForPosition(int targetPosition) {
                if (mRightEpgListLayoutMgr != null) {
                    return mRightEpgListLayoutMgr.computeScrollVectorForPosition(targetPosition);
                }
                return null;
            }
        };   // xuameng获取 LayoutManager 并初始化平滑滚动器  结束
        epgListAdapter = new LiveEpgAdapter();
        mRightEpgList.setAdapter(epgListAdapter);
        mRightEpgList.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                if(tvLeftChannelListLayout.getVisibility() == View.VISIBLE) {
                    mHideChannelListRunXu(); //xuameng隐藏频道菜单
                }
                // xuameng新增：根据滚动状态控制焦点  防止TV端EPG焦点乱跳
                switch (newState) {
                    case RecyclerView.SCROLL_STATE_DRAGGING: // 用户拖动开始
                    case RecyclerView.SCROLL_STATE_SETTLING: // 自动滚动开始
                        // 滚动中，禁用整个列表的焦点获取能力
                        mRightEpgList.setFocusable(false);
                        break;
                    case RecyclerView.SCROLL_STATE_IDLE: // 滚动停止
                        // 滚动结束，恢复整个列表的焦点获取能力
                        mRightEpgList.setFocusable(true);
                        break;
                }
            }
        });
        //电视
        mRightEpgList.setOnItemListener(new TvRecyclerView.OnItemListener() {
            @Override
            public void onItemPreSelected(TvRecyclerView parent, View itemView, int position) {
                if(!mRightEpgList.isScrolling() && !mRightEpgList.isComputingLayout()) { //xuameng如果EPG正在滚动返回，解决BUG
                    epgListAdapter.setFocusedEpgIndex(-1);
                }
            }
            @Override
            public void onItemSelected(TvRecyclerView parent, View itemView, int position) {
                if(tvLeftChannelListLayout.getVisibility() == View.VISIBLE) {
                    mHideChannelListRunXu(); //xuameng隐藏频道菜单
                }
                epgListAdapter.setFocusedEpgIndex(position);
            }
            @SuppressLint("NotifyDataSetChanged")
            @Override
            public void onItemClick(TvRecyclerView parent, View itemView, int position) {
                int SelectedChannelGroupIndex = liveChannelGroupAdapter.getSelectedGroupIndex();
                int SelectedLiveChannelIndex = liveChannelItemAdapter.getSelectedChannelIndex();
                // xuameng添加空列表检查
                ArrayList<LiveChannelItem> channels = getLiveChannels(SelectedChannelGroupIndex);
                if(channels == null || channels.isEmpty()) {
                    App.showToastShort(mContext, "聚汇直播提示您：请先选择频道！");
                    return;
                }
        
                // xuameng添加索引范围检查
                if(SelectedLiveChannelIndex < 0 || SelectedLiveChannelIndex >= channels.size()) {
                    App.showToastShort(mContext, "聚汇直播提示您：请先选择频道！");
                    return;
                }

                Date date = liveEpgDateAdapter.getSelectedIndex() < 0 ? new Date() : liveEpgDateAdapter.getData().get(liveEpgDateAdapter.getSelectedIndex()).getDateParamVal();
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");
                dateFormat.setTimeZone(TimeZone.getTimeZone("GMT+8:00"));
                Epginfo selectedData = epgListAdapter.getItem(position);
                String targetDate = dateFormat.format(date);
                String shiyiStartdate = targetDate + selectedData.originStart.replace(":", "") + "00";
                String shiyiEnddate = targetDate + selectedData.originEnd.replace(":", "") + "00";
                Date now = new Date();

                LiveChannelItem SelectedLiveChannelItem = getLiveChannels(SelectedChannelGroupIndex).get(SelectedLiveChannelIndex);  //xuameng epg BUG
                String shiyiUrl = SelectedLiveChannelItem.getUrl();  //xuameng 解决EPG BUG

                if(now.compareTo(selectedData.startdateTime) < 0) {
                    return;
                }
                //                epgListAdapter.setSelectedEpgIndex(position);   //xuameng取消电视手机点击无法回看的EPG节目源变色
                if(now.compareTo(selectedData.startdateTime) >= 0 && now.compareTo(selectedData.enddateTime) <= 0) {
                    if(mVideoView == null) return;

                    currentChannelGroupIndex = SelectedChannelGroupIndex;
                    currentLiveChannelIndex = SelectedLiveChannelIndex;
                    currentLiveChannelItem = SelectedLiveChannelItem;
                    Hawk.put(HawkConfig.LIVE_CHANNEL, currentLiveChannelItem.getChannelName());
                    HawkUtils.setLastLiveChannelGroup(liveChannelGroupList.get(currentChannelGroupIndex).getGroupName()); //xuameng记忆频道组
                    livePlayerManager.getLiveChannelPlayer(mVideoView, currentLiveChannelItem.getChannelName());
                    channel_Name = currentLiveChannelItem; //xuameng重要EPG名称

                    mVideoView.release();
                    mVideoView.setUrl(currentLiveChannelItem.getUrl(),liveChannelHeader());
                    mVideoView.start();
                    if(iv_Play_Xu.getVisibility() == View.VISIBLE) {
                        iv_Play_Xu.setVisibility(View.GONE); //回看暂停图标
                    }
                    showBottomEpg(); //xuameng显示EPG和上面菜单 
                    return;
                }else if(shiyiUrl.contains("PLTV/") || shiyiUrl.contains("TVOD/")) {
                    if(mVideoView == null) return;

                    currentChannelGroupIndex = SelectedChannelGroupIndex;
                    currentLiveChannelIndex = SelectedLiveChannelIndex;
                    currentLiveChannelItem = SelectedLiveChannelItem;
                    Hawk.put(HawkConfig.LIVE_CHANNEL, currentLiveChannelItem.getChannelName());
                    HawkUtils.setLastLiveChannelGroup(liveChannelGroupList.get(currentChannelGroupIndex).getGroupName()); //xuameng记忆频道组
                    livePlayerManager.getLiveChannelPlayer(mVideoView, currentLiveChannelItem.getChannelName());
                    channel_Name = currentLiveChannelItem; //xuameng重要EPG名称

                    isBack = true;
                    isVOD = false;
                    mVideoView.release();
                    shiyi_time = shiyiStartdate + "-" + shiyiEnddate;
                    if(shiyiUrl.indexOf("?") <= 0) {
                        shiyiUrl += "?playseek=" + shiyi_time;
                    } else if(shiyiUrl.indexOf("playseek") > 0) {
                        shiyiUrl = shiyiUrl.replaceAll("playseek=(.*)", "playseek=" + shiyi_time);
                    } else {
                        shiyiUrl += "&playseek=" + shiyi_time;
                    }
                    LOG.i("echo-回看地址playUrl :" + shiyiUrl);
                    playUrl = shiyiUrl;
                    if(liveChannelHeader()!=null)LOG.i("echo-liveWebHeader :"+ liveChannelHeader().toString());
                    mVideoView.setUrl(playUrl,liveChannelHeader());
                    mVideoView.start();
                    if(iv_Play_Xu.getVisibility() == View.VISIBLE) {
                        iv_Play_Xu.setVisibility(View.GONE); //回看暂停图标
                    }
                    liveEpgDateAdapter.setSelectedIndex(1); //xuameng频道EPG日期自动选今天
                    shiyi_time_c = (int) getTime(formatDate.format(nowday) + " " + selectedData.start + ":" + "00", formatDate.format(nowday) + " " + selectedData.end + ":" + "00");
                    ViewGroup.LayoutParams lp = iv_play.getLayoutParams();
                    lp.width = videoHeight / 7;
                    lp.height = videoHeight / 7;
                    showProgressBars(true);
                    tv_right_top_type.setText("回看中");
                    iv_play_pause.setText("回看暂停中！聚汇直播欢迎您的收看！");
                }
            }
        });
        //手机/模拟器
        epgListAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @SuppressLint("NotifyDataSetChanged")
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                int SelectedChannelGroupIndex = liveChannelGroupAdapter.getSelectedGroupIndex();
                int SelectedLiveChannelIndex = liveChannelItemAdapter.getSelectedChannelIndex();
                // xuameng添加空列表检查
                ArrayList<LiveChannelItem> channels = getLiveChannels(SelectedChannelGroupIndex);
                if(channels == null || channels.isEmpty()) {
                    App.showToastShort(mContext, "聚汇直播提示您：请先选择频道！");
                    return;
                }
        
                // xuameng添加索引范围检查
                if(SelectedLiveChannelIndex < 0 || SelectedLiveChannelIndex >= channels.size()) {
                    App.showToastShort(mContext, "聚汇直播提示您：请先选择频道！");
                    return;
                }

                Date date = liveEpgDateAdapter.getSelectedIndex() < 0 ? new Date() : liveEpgDateAdapter.getData().get(liveEpgDateAdapter.getSelectedIndex()).getDateParamVal();
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");
                dateFormat.setTimeZone(TimeZone.getTimeZone("GMT+8:00"));
                Epginfo selectedData = epgListAdapter.getItem(position);
                String targetDate = dateFormat.format(date);
                String shiyiStartdate = targetDate + selectedData.originStart.replace(":", "") + "00";
                String shiyiEnddate = targetDate + selectedData.originEnd.replace(":", "") + "00";
                Date now = new Date();

                LiveChannelItem SelectedLiveChannelItem = getLiveChannels(SelectedChannelGroupIndex).get(SelectedLiveChannelIndex);  //xuameng epg BUG
                String shiyiUrl = SelectedLiveChannelItem.getUrl();   //xuameng 解决EPG BUG

                if(now.compareTo(selectedData.startdateTime) < 0) {
                    return;
                }
                //                epgListAdapter.setSelectedEpgIndex(position);   //xuameng取消电视手机点击无法回看的EPG节目源变色
                if(now.compareTo(selectedData.startdateTime) >= 0 && now.compareTo(selectedData.enddateTime) <= 0) {
                    if(mVideoView == null) return;

                    currentChannelGroupIndex = SelectedChannelGroupIndex;
                    currentLiveChannelIndex = SelectedLiveChannelIndex;
                    currentLiveChannelItem = SelectedLiveChannelItem;
                    Hawk.put(HawkConfig.LIVE_CHANNEL, currentLiveChannelItem.getChannelName());
                    HawkUtils.setLastLiveChannelGroup(liveChannelGroupList.get(currentChannelGroupIndex).getGroupName()); //xuameng记忆频道组
                    livePlayerManager.getLiveChannelPlayer(mVideoView, currentLiveChannelItem.getChannelName());
                    channel_Name = currentLiveChannelItem; //xuameng重要EPG名称

                    mVideoView.release();
                    mVideoView.setUrl(currentLiveChannelItem.getUrl(),liveChannelHeader());
                    mVideoView.start();
                    if(iv_Play_Xu.getVisibility() == View.VISIBLE) {
                        iv_Play_Xu.setVisibility(View.GONE); //回看暂停图标
                    }
                    //   epgListAdapter.setShiyiSelection(-1, false, timeFormat.format(date));
                    showBottomEpg(); //xuameng显示EPG和上面菜单 				
                    return;
                }else if(shiyiUrl.contains("PLTV/") || shiyiUrl.contains("TVOD/")) {
                    if(mVideoView == null) return;

                    currentChannelGroupIndex = SelectedChannelGroupIndex;
                    currentLiveChannelIndex = SelectedLiveChannelIndex;
                    currentLiveChannelItem = SelectedLiveChannelItem;
                    Hawk.put(HawkConfig.LIVE_CHANNEL, currentLiveChannelItem.getChannelName());
                    HawkUtils.setLastLiveChannelGroup(liveChannelGroupList.get(currentChannelGroupIndex).getGroupName()); //xuameng记忆频道组
                    livePlayerManager.getLiveChannelPlayer(mVideoView, currentLiveChannelItem.getChannelName());
                    channel_Name = currentLiveChannelItem; //xuameng重要EPG名称

                    isBack = true;
                    isVOD = false;
                    mVideoView.release();
                    shiyi_time = shiyiStartdate + "-" + shiyiEnddate;
                    if(shiyiUrl.indexOf("?") <= 0) {
                        shiyiUrl += "?playseek=" + shiyi_time;
                    } else if(shiyiUrl.indexOf("playseek") > 0) {
                        shiyiUrl = shiyiUrl.replaceAll("playseek=(.*)", "playseek=" + shiyi_time);
                    } else {
                        shiyiUrl += "&playseek=" + shiyi_time;
                    }
                    LOG.i("echo-回看地址playUrl :" + shiyiUrl);
                    playUrl = shiyiUrl;
                    if(liveChannelHeader()!=null)LOG.i("echo-liveWebHeader :"+ liveChannelHeader().toString());
                    mVideoView.setUrl(playUrl,liveChannelHeader());
                    mVideoView.start();
                    if(iv_Play_Xu.getVisibility() == View.VISIBLE) {
                        iv_Play_Xu.setVisibility(View.GONE); //回看暂停图标
                    }
                    liveEpgDateAdapter.setSelectedIndex(1); //xuameng频道EPG日期自动选今天
                    shiyi_time_c = (int) getTime(formatDate.format(nowday) + " " + selectedData.start + ":" + "00", formatDate.format(nowday) + " " + selectedData.end + ":" + "00");
                    ViewGroup.LayoutParams lp = iv_play.getLayoutParams();
                    lp.width = videoHeight / 7;
                    lp.height = videoHeight / 7;
                    showProgressBars(true);
                    tv_right_top_type.setText("回看中");
                    iv_play_pause.setText("回看暂停中！聚汇直播欢迎您的收看！");
                }
            }
        });
    }
    //laoda 生成7天回放日期列表数据
    private void initDayList() {
        liveDayList.clear();
        Date firstday = new Date(nowday.getTime() - 6 * 24 * 60 * 60 * 1000);
        for(int i = 0; i < 8; i++) {
            LiveDayListGroup daylist = new LiveDayListGroup();
            Date newday = new Date(firstday.getTime() + i * 24 * 60 * 60 * 1000);
            String day = formatDate1.format(newday);
            daylist.setGroupIndex(i);
            daylist.setGroupName(day);
            liveDayList.add(daylist);
        }
    }
    //kens 7天回放数据绑定和展示
    private void initEpgDateView() {
        mEpgDateGridView.setHasFixedSize(true);
        mEpgDateGridView.setItemAnimator(null);   //xuameng禁用TVRecyclerView动画
        mEpgDateGridView.setLayoutManager(new V7LinearLayoutManager(this.mContext, 1, false));
        liveEpgDateAdapter = new LiveEpgDateAdapter();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date());
        SimpleDateFormat datePresentFormat = new SimpleDateFormat("MM月dd日"); //xuameng加中文
        calendar.add(Calendar.DAY_OF_MONTH, 1);
        for(int i = 0; i < 9; i++) { //XUAMENG8天回看
            Date dateIns = calendar.getTime();
            LiveEpgDate epgDate = new LiveEpgDate();
            epgDate.setIndex(i);
            epgDate.setDatePresented(datePresentFormat.format(dateIns));
            epgDate.setDateParamVal(dateIns);
            liveEpgDateAdapter.addData(epgDate);
            calendar.add(Calendar.DAY_OF_MONTH, -1);
        }
        mEpgDateGridView.setAdapter(liveEpgDateAdapter);
        mEpgDateGridView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                if(tvLeftChannelListLayout.getVisibility() == View.VISIBLE) {
                    mHideChannelListRunXu(); //xuameng隐藏频道菜单
                }
            }
        });
        //电视
        mEpgDateGridView.setOnItemListener(new TvRecyclerView.OnItemListener() {
            @Override
            public void onItemPreSelected(TvRecyclerView parent, View itemView, int position) {
                liveEpgDateAdapter.setFocusedIndex(-1);
            }
            @Override
            public void onItemSelected(TvRecyclerView parent, View itemView, int position) {
                if(tvLeftChannelListLayout.getVisibility() == View.VISIBLE) {
                    mHideChannelListRunXu(); //xuameng隐藏频道菜单
                }
                liveEpgDateAdapter.setFocusedIndex(position);
            }
            @Override
            public void onItemClick(TvRecyclerView parent, View itemView, int position) {
                if(tvLeftChannelListLayout.getVisibility() == View.VISIBLE) {
                    mHideChannelListRunXu(); //xuameng隐藏频道菜单
                }
                currentChannelGroupIndexXu = liveChannelGroupAdapter.getSelectedGroupIndex(); //XUAMENG 7天EPG
                currentLiveChannelIndexXu = liveChannelItemAdapter.getSelectedChannelIndex();

                // xuameng添加空列表检查
                ArrayList<LiveChannelItem> channels = getLiveChannels(currentChannelGroupIndexXu);
                if(channels == null || channels.isEmpty()) {
                    App.showToastShort(mContext, "聚汇直播提示您：请先选择频道！");
                    return;
                }
        
                // xuameng添加索引范围检查
                if(currentLiveChannelIndexXu < 0 || currentLiveChannelIndexXu >= channels.size()) {
                    App.showToastShort(mContext, "聚汇直播提示您：请先选择频道！");
                    return;
                }

                liveEpgDateAdapter.setSelectedIndex(position);
                currentLiveChannelItemXu = getLiveChannels(currentChannelGroupIndexXu).get(currentLiveChannelIndexXu);
                channel_NameXu = currentLiveChannelItemXu;
                getEpgxu(liveEpgDateAdapter.getData().get(position).getDateParamVal()); //XUAMENG 7天EPG
            }
        });
        //手机/模拟器
        liveEpgDateAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                FastClickCheckUtil.check(view);
                if(tvLeftChannelListLayout.getVisibility() == View.VISIBLE) {
                    mHideChannelListRunXu(); //xuameng隐藏频道菜单
                }
                currentChannelGroupIndexXu = liveChannelGroupAdapter.getSelectedGroupIndex(); //XUAMENG 7天EPG
                currentLiveChannelIndexXu = liveChannelItemAdapter.getSelectedChannelIndex();

                // xuameng添加空列表检查
                ArrayList<LiveChannelItem> channels = getLiveChannels(currentChannelGroupIndexXu);
                if(channels == null || channels.isEmpty()) {
                    App.showToastShort(mContext, "聚汇直播提示您：请先选择频道！");
                    return;
                }
        
                // xuameng添加索引范围检查
                if(currentLiveChannelIndexXu < 0 || currentLiveChannelIndexXu >= channels.size()) {
                    App.showToastShort(mContext, "聚汇直播提示您：请先选择频道！");
                    return;
                }
                liveEpgDateAdapter.setSelectedIndex(position);
                currentLiveChannelItemXu = getLiveChannels(currentChannelGroupIndexXu).get(currentLiveChannelIndexXu);
                channel_NameXu = currentLiveChannelItemXu;
                getEpgxu(liveEpgDateAdapter.getData().get(position).getDateParamVal()); //XUAMENG 7天EPG
            }
        });
        liveEpgDateAdapter.setSelectedIndex(1); //xuameng频道EPG日期自动选今天
    }
    private void initVideoView() {
        LiveController controller = new LiveController(this);
        controller.setListener(new LiveController.LiveControlListener() {
            @Override
            public boolean singleTap() { //xuameng点击屏幕显示频道菜单
                if(isBack) { //xuameng显示EPG和显示时移控制栏
                    if(backcontroller.getVisibility() == View.VISIBLE) {
                        HideBottomEpg(); //隐藏底部菜单
                    } else if(backcontroller.getVisibility() == View.GONE) {
                        showProgressBars(true);
                    }
                    return true;
                }
                if(isVOD) {
                    if(backcontroller.getVisibility() == View.VISIBLE) {
                        showChannelList();
                    } else {
                        showChannelList();
                    }
                    return true;
                } else {
                    showChannelList();
                }
                return false; //XUAMENG如果true 就会默认执行
            }
            @Override
            public void longPress() { //xuameng长按显示左边设置菜单
                if(isBack) {
                    if(backcontroller.getVisibility() == View.VISIBLE) {
                        HideBottomEpg(); //隐藏底部菜单
                    } else {
                        showProgressBars(true);
                    }
                } else {
                    showSettingGroup();
                }
            }
            @Override
            public boolean DoublePress() { //xuameng双击显示回看菜单并暂停
                if(mVideoView == null) return true;
                if(isBack) {
                    if(mVideoView.isPlaying()) {
                        showProgressBars(true);
                        mVideoView.pause();
                        iv_Play_Xu.setVisibility(View.VISIBLE); //回看暂停图标
                        iv_playpause.setText("播放"); 
                    } else {
                        HideBottomEpg(); //隐藏底部菜单
                        mVideoView.start();
                        iv_Play_Xu.setVisibility(View.GONE); //回看暂停图标
                        iv_playpause.setText("暂停"); 
                    }
                    return true;
                }
                if(isVOD) {
                    if(mVideoView.isPlaying()) {
                        showProgressBars(true);
                        mVideoView.pause();
                        iv_Play_Xu.setVisibility(View.VISIBLE); //回看暂停图标
                        iv_playpause.setText("播放"); 
                    } else {
                        HideBottomEpg(); //隐藏底部菜单
                        mHideChannelListRun(); //xuameng显示EPG就隐藏左右菜单
                        mHideSettingLayoutRun(); //xuameng显示EPG就隐藏左右菜单
                        mVideoView.start();
                        iv_Play_Xu.setVisibility(View.GONE); //回看暂停图标
                        iv_playpause.setText("暂停"); 
                    }
                    return true;
                } else if(isLl_epgVisible()) {
                    HideBottomEpg();   //隐藏底部菜单
                } else if(!isLl_epgVisible()) {
                    showBottomEpg(); //xuameng显示EPG和上面菜单
                }
                return false;
            }
            @Override
            public void playStateChanged(int playState) {
                switch(playState) {
                    case VideoView.STATE_IDLE:
                        isVideoplaying = false;
                        isVOD = false;
                        iv_Play_Xu.setVisibility(View.GONE); //回看暂停图标
                        tv_size.setText("[0 X 0]"); //XUAMENG分辨率
                        if(MxuamengMusic.getVisibility() == View.VISIBLE) { //xuameng播放音乐背景
                            MxuamengMusic.setVisibility(View.GONE);
                        }
                        if(iv_circle_bg_xu.getVisibility() == View.VISIBLE) { //xuameng音乐播放时图标
                            iv_circle_bg_xu.setVisibility(View.GONE);
                        }
                        if(customVisualizer.getVisibility() == View.VISIBLE) { //xuameng播放音乐柱状图
                           customVisualizer.setVisibility(View.GONE);
                        }
				        releaseVisualizer();  //xuameng播放音乐背景
                        sBar = (SeekBar) findViewById(R.id.pb_progressbar); //xuameng重置进度条
                        sBar.setMax(0);
                        sBar.setProgress(0);
                        tv_currentpos.setText("00:00");
                        tv_duration.setText("00:00");
                    case VideoView.STATE_PAUSED:
                        break;
                    case VideoView.STATE_PREPARED:
                        if(mVideoView == null) return;
                        String width = Integer.toString(mVideoView.getVideoSize()[0]);
                        String height = Integer.toString(mVideoView.getVideoSize()[1]);
                        tv_size.setText("[" + width + " X " + height + "]");
  
                        musicAnimation = livePlayerManager.getLivePlaymusic();
                        if (musicAnimation){
                            int newSessionId = mVideoView.getAudioSessionId();   //xuameng音乐播放动画
                            if(newSessionId != audioSessionId) { // 避免重复初始化
                               initVisualizer();  //xuameng音乐播放动画
                            }
                        }

                        int duration1 = safeTimeMs(mVideoView.getDuration());
                        if(isBack) {
                            sBar = (SeekBar) findViewById(R.id.pb_progressbar); //xuameng回看进度条
                            sBar.setMax(duration1);
                            sBar.setProgress(safeTimeMs(mVideoView.getCurrentPosition()));
                            tv_currentpos.setText(durationToString(safeTimeMs(mVideoView.getCurrentPosition())));
                            tv_duration.setText(durationToString(duration1));
                            return;
                        }
                        if(duration1 > 130000 && duration1 < 180000000) { //xuameng处理某些播放器时长获取不准确问题
                            isVOD = true;
                            if(isLl_epgVisible()) { //xuameng修复
                                showProgressBars(true);
                            }
                            sBar = (SeekBar) findViewById(R.id.pb_progressbar);
                            sBar.setMax(duration1);
                            sBar.setProgress(safeTimeMs(mVideoView.getCurrentPosition()));
                            tv_currentpos.setText(durationToString(safeTimeMs(mVideoView.getCurrentPosition())));
                            tv_duration.setText(durationToString(duration1));
                            tv_right_top_type.setText("点播中");
                            iv_play_pause.setText("点播暂停中！聚汇直播欢迎您的收看！");
                        } else {
                            isVOD = false;
                            Mtv_left_top_xu.setVisibility(View.GONE); //xuameng返回键隐藏左上回看菜单
                        }
                        break;
                    case VideoView.STATE_BUFFERED:
                    case VideoView.STATE_PLAYING:
                        currentLiveChangeSourceTimes = 0;
                        mHandler.removeCallbacks(mConnectTimeoutChangeSourceRun);
                        mHandler.removeCallbacks(mConnectTimeoutChangeSourceRunBack);
                        mHandler.removeCallbacks(mConnectTimeoutChangeSourceRunBuffer);
                        isVideoplaying = true;
                        isBuffer = false;
						if(mVideoView == null) return;
                        if(isBack) { //xuameng 回看不成功返回直播
                            int durationXu = safeTimeMs(mVideoView.getDuration());
                            if(durationXu < 60000) {
                                if(mVideoView != null) {
                                    mVideoView.release();
                                }
                                Mtv_left_top_xu.setVisibility(View.GONE); //xuameng返回键隐藏左上回看菜单
                                iv_Play_Xu.setVisibility(View.GONE); //回看暂停图标
                                hideTimeXu(); //xuameng隐藏系统时间
                                hideNetSpeedXu(); //XUAMENG隐藏左上网速
                                liveEpgDateAdapter.setSelectedIndex(1); //xuameng频道EPG日期自动选今天
                                playXuSource();
                                showToastXu();
                            }
                        }
                        break;
                    case VideoView.STATE_ERROR:
                        isVideoplaying = false;
                        iv_Play_Xu.setVisibility(View.GONE); //回看暂停图标
                    case VideoView.STATE_PLAYBACK_COMPLETED:
                        if(isBack) {
                            mHandler.removeCallbacks(mConnectTimeoutChangeSourceRun);     //xuameng清除回调修复BUG
                            mHandler.removeCallbacks(mConnectTimeoutChangeSourceRunBack);
                            mHandler.postDelayed(mConnectTimeoutChangeSourceRunBack, 5000); //xuameng回看完毕5秒退出
                            return;
                        }
                        mHandler.removeCallbacks(mConnectTimeoutChangeSourceRun);
                        mHandler.postDelayed(mConnectTimeoutChangeSourceRun, 10000); //xuameng播放超时10秒换源
                        break;
                    case VideoView.STATE_PREPARING:
                    case VideoView.STATE_BUFFERING:
                        if(iv_circle_bg_xu.getVisibility() == View.VISIBLE) { //xuameng音乐播放时图标
                            iv_circle_bg_xu.setVisibility(View.GONE);
                        }
                        isBuffer = true;
                        if(isBack) {
                            mHandler.removeCallbacks(mConnectTimeoutChangeSourceRun);   //xuameng清除回调修复BUG
                            mHandler.removeCallbacks(mConnectTimeoutChangeSourceRunBuffer);
                            mHandler.postDelayed(mConnectTimeoutChangeSourceRunBuffer, (Hawk.get(HawkConfig.LIVE_CONNECT_TIMEOUT, 1) + 1) * 5000); //xuameng回看超时
                            return;
                        }
                        mHandler.removeCallbacks(mConnectTimeoutChangeSourceRun);
                        mHandler.postDelayed(mConnectTimeoutChangeSourceRun, (Hawk.get(HawkConfig.LIVE_CONNECT_TIMEOUT, 1) + 1) * 5000);
                        break;
                }
            }
            @Override
            public void changeSource(int direction) {
                if(!isCurrentLiveChannelValid()) { //xuameng 未选择频道空指针问题
                    return;
                }
                if(direction > 0)
                    if(isBack) { //xuameng手机换源和显示时移控制栏
                        if(backcontroller.getVisibility() == View.VISIBLE) {
                            HideBottomEpg();  //隐藏底部菜单
                        } else if(backcontroller.getVisibility() == View.GONE) {
                            showProgressBars(true);
                        }
                    } else if(isVOD) {
                    if(backcontroller.getVisibility() == View.VISIBLE) {
                        HideBottomEpg();  //隐藏底部菜单
                    } else if(backcontroller.getVisibility() == View.GONE) {
                        showProgressBars(true);
                    }
                } else {
                    playNextSource();
                    liveSettingGroupAdapter.setSelectedGroupIndex(-1); //xuameng右菜单BUG修复
                } else if(direction < 0)
                    if(isBack) { //xuameng手机换源和隐藏时移控制栏
                        if(backcontroller.getVisibility() == View.VISIBLE) {
                            HideBottomEpg();  //隐藏底部菜单
                        } else if(backcontroller.getVisibility() == View.GONE) {
                            showProgressBars(true);
                        }
                    } else if(isVOD) {
                    if(backcontroller.getVisibility() == View.VISIBLE) {
                        HideBottomEpg();  //隐藏底部菜单
                    } else if(backcontroller.getVisibility() == View.GONE) {
                        showProgressBars(true);
                    }
                } else {
                    playPreSource();
                    liveSettingGroupAdapter.setSelectedGroupIndex(-1); //xuameng右菜单BUG修复
                }
            }
        });
        controller.setCanChangePosition(false);
        controller.setEnableInNormal(true);
        controller.setGestureEnabled(true);
        controller.setDoubleTapTogglePlayEnabled(false);
        mVideoView.setVideoController(controller);
        mVideoView.setProgressManager(null);
    }
    private Runnable mConnectTimeoutChangeSourceRun = new Runnable() {
        @Override
        public void run() {
            if(!isCurrentLiveChannelValid()) { //xuameng 未选择频道空指针问题
                return;
            }
            // 确保在主线程执行
            if (Looper.myLooper() != Looper.getMainLooper()) {
                mHandler.post(this);
                return;
            }
            TimeoutChangeSource = true;  //xuameng是否自动换源
            currentLiveChangeSourceTimes++;
            int channelGroupIndexXu = currentChannelGroupIndex; //xuameng当前选定的频道组;
            // xuameng添加索引不为-1的判断 如果是-1就是暂无收藏 选择跨选分类直接切换下一个频道
            ArrayList<LiveChannelItem> channels = getLiveChannels(channelGroupIndexXu);
            if(currentLiveChannelItem.getSourceNum() == currentLiveChangeSourceTimes) { //xuameng如果只有一个源就换频道
                currentLiveChangeSourceTimes = 0;
                // xuameng优化后的条件判断，避免在占位项情况下误判
                if(!Hawk.get(HawkConfig.LIVE_CROSS_GROUP, false) && !channels.isEmpty() && 
                    channels.get(0).getChannelIndex() == -1) { //xuameng如果是站位符就返回
                    TimeoutChangeSource = false;  //xuameng是否自动换源  未到播放playChannel所以false
                    App.showToastShort(mContext, "聚汇直播提示您：未选择跨选分类且本组频道为空！");
                    return;
                }
                else if(liveChannelGroupList.size() - 1 < 1 && getLiveChannels(channelGroupIndexXu).size() - 1 < 1) { //如果只有一个频道组就播放当前频道，不胯下跨选频道组
                    playXuSource();
                    App.showToastShort(mContext, "聚汇直播提示您：只有一个频道！正在重播！");
                    return;
                }
                else if(!Hawk.get(HawkConfig.LIVE_CROSS_GROUP, false) && getLiveChannels(channelGroupIndexXu).size() - 1 < 1) {
                    playXuSource();
                    App.showToastShort(mContext, "聚汇直播提示您：未选择跨选分类且本组只有一个频道！正在重播！");
                    return;
                }
                Integer[] groupChannelIndex = getNextChannel(Hawk.get(HawkConfig.LIVE_CHANNEL_REVERSE, false) ? -1 : 1); //xuameng换台反转与跨选分类
                playChannel(groupChannelIndex[0], groupChannelIndex[1], false);
            } else {
                // xuameng优化后的条件判断，避免在占位项情况下误判
                if(!Hawk.get(HawkConfig.LIVE_CROSS_GROUP, false) && !channels.isEmpty() && 
                    channels.get(0).getChannelIndex() == -1) { //如果只有一个频道组就播放当前频道，不胯下跨选频道组
                    TimeoutChangeSource = false;  //xuameng是否自动换源  未到播放playChannel所以false
                    App.showToastShort(mContext, "聚汇直播提示您：未选择跨选分类且本组频道为空！");
                    return;
                }
                playNextSource();     //xuameng否则换源
            }
        }
    };
    public void showToastXu() {   //xuameng回看完成
        App.HideToast();  //xuameng HideToast
        cancelxToast();
        LayoutInflater inflater = getLayoutInflater();
        View customToastView = inflater.inflate(R.layout.review_toast, null);
        ImageView imageView = customToastView.findViewById(R.id.toastImage);
        xToast = new Toast(getApplicationContext());
        xToast.setDuration(Toast.LENGTH_SHORT);
        xToast.setView(customToastView);
        xToast.setGravity(Gravity.CENTER, 0, 0); //xuameng 20为左右，0是上下
        xToast.show();
    }
    public void showToastError() {  //xuameng回看错误
        App.HideToast();   //xuameng HideToast
        cancelxToast();
        LayoutInflater inflater = getLayoutInflater();
        View customToastView = inflater.inflate(R.layout.review_toast_error, null);
        ImageView imageView = customToastView.findViewById(R.id.toastImage);
        xToast = new Toast(getApplicationContext());
        xToast.setDuration(Toast.LENGTH_LONG);
        xToast.setView(customToastView);
        xToast.setGravity(Gravity.CENTER, 0, 0); //xuameng 20为左右，0是上下
        xToast.show();
    }
    public void showLiveXu() {  //xuameng退出直播
        App.HideToast();   //xuameng HideToast
        cancelxToast();
        LayoutInflater inflater = getLayoutInflater();
        View customToastView = inflater.inflate(R.layout.live_toast, null);
        ImageView imageView = customToastView.findViewById(R.id.toastImage);
        xToast = new Toast(getApplicationContext());
        xToast.setDuration(Toast.LENGTH_SHORT);
        xToast.setView(customToastView);
        xToast.setGravity(Gravity.CENTER, 0, 0); //xuameng 20为左右，0是上下
        xToast.show();
    }
    public void showToastBack() {    //xuameng退出回看
        App.HideToast();  //xuameng HideToast
        cancelxToast();
        LayoutInflater inflater = getLayoutInflater();
        View customToastView = inflater.inflate(R.layout.review_toast_back, null);
        ImageView imageView = customToastView.findViewById(R.id.toastImage);
        xToast = new Toast(getApplicationContext());
        xToast.setDuration(Toast.LENGTH_SHORT);
        xToast.setView(customToastView);
        xToast.setGravity(Gravity.CENTER, 0, 0); //xuameng 20为左右，0是上下
        xToast.show();
    }
    private Runnable mConnectTimeoutChangeSourceRunBack = new Runnable() { //xuameng为回看失败准备
        @Override
        public void run() {
            if(!isCurrentLiveChannelValid()) { //xuameng 未选择频道空指针问题
                return;
            }
            // 确保在主线程执行
            if (Looper.myLooper() != Looper.getMainLooper()) {
                mHandler.post(this);
                return;
            }
            playXuSource();
            showToastXu();
        }
    };
    private Runnable mConnectTimeoutChangeSourceRunBuffer = new Runnable() { //xuameng为回看失败准备
        @Override
        public void run() {
            if(!isCurrentLiveChannelValid()) { //xuameng 未选择频道空指针问题
                return;
            }
            // 确保在主线程执行
            if (Looper.myLooper() != Looper.getMainLooper()) {
                mHandler.post(this);
                return;
            }
            playXuSource();
            showToastError();
        }
    };
    private void initChannelGroupView() {
        mChannelGroupView.setHasFixedSize(true);
        mChannelGroupView.setItemAnimator(null);   //xuameng禁用TVRecyclerView动画
        mChannelGroupView.setLayoutManager(new V7LinearLayoutManager(this.mContext, 1, false));
        liveChannelGroupAdapter = new LiveChannelGroupAdapter();
        mChannelGroupView.setAdapter(liveChannelGroupAdapter);
        mChannelGroupView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                if(tvLeftChannelListLayout.getVisibility() == View.VISIBLE) {
                    mHideChannelListRunXu(); //xuameng隐藏频道菜单
                }
            }
        });
        //电视
        mChannelGroupView.setOnItemListener(new TvRecyclerView.OnItemListener() {
            @Override
            public void onItemPreSelected(TvRecyclerView parent, View itemView, int position) {}
            @Override
            public void onItemSelected(TvRecyclerView parent, View itemView, int position) {
                if(position < 0) return;
                // xuameng边界判断逻辑
                if (position == liveChannelGroupList.size() - 1) { // xuameng判断是否是最后一个频道组
                    itemView.setId(View.generateViewId());
                    itemView.setNextFocusDownId(itemView.getId()); // 不超出item
                } else {
                    itemView.setNextFocusDownId(View.NO_ID);
                }
        
                if (position == 0) { // xuameng判断是否是第一个频道组
                    itemView.setId(View.generateViewId());
                    itemView.setNextFocusUpId(itemView.getId()); // 不超出item
                } else {
                    itemView.setNextFocusUpId(View.NO_ID);
                }

                selectChannelGroup(position, true, -1); //xuameng频道组
            }
            @Override
            public void onItemClick(TvRecyclerView parent, View itemView, int position) {
                if(isNeedInputPassword(position)) {
                    showPasswordDialog(position, -1);
                }
            }
        });
        //手机/模拟器
        liveChannelGroupAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                FastClickCheckUtil.check(view);
                selectChannelGroup(position, false, -1);
            }
        });
    }
    private void selectChannelGroup(int groupIndex, boolean focus, int liveChannelIndex) {
        if(tvLeftChannelListLayout.getVisibility() == View.VISIBLE) {
            mHideChannelListRunXu(); //xuameng隐藏频道菜单
        }
        if(focus) {
            liveChannelGroupAdapter.setFocusedGroupIndex(groupIndex);
            judgeFocusedChannelIndex();  //xuameng 滚动闪退
        }
        if((groupIndex > -1 && groupIndex != liveChannelGroupAdapter.getSelectedGroupIndex()) || isNeedInputPassword(groupIndex)) { 
            isTouch = true;  //xuameng手机选择频道判断  显示正在播放频道所在组
            liveChannelGroupAdapter.setSelectedGroupIndex(groupIndex);
            if(isNeedInputPassword(groupIndex)) {
                showPasswordDialog(groupIndex, liveChannelIndex);
                return;
            }
            loadChannelGroupDataAndPlay(groupIndex, liveChannelIndex);
        }
    }
    private void initLiveChannelView() {
        mLiveChannelView.setHasFixedSize(true);
        mLiveChannelView.setItemAnimator(null);   //xuameng禁用TVRecyclerView动画
        mLiveChannelView.setLayoutManager(new V7LinearLayoutManager(this.mContext, 1, false));
        liveChannelItemAdapter = new LiveChannelItemAdapter();
        mLiveChannelView.setAdapter(liveChannelItemAdapter);
        mLiveChannelView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                if(tvLeftChannelListLayout.getVisibility() == View.VISIBLE) {
                    mHideChannelListRunXu(); //xuameng隐藏频道菜单
                }
            }
        });
        //电视
        mLiveChannelView.setOnItemListener(new TvRecyclerView.OnItemListener() {
            @Override
            public void onItemPreSelected(TvRecyclerView parent, View itemView, int position) {
                if (mLiveChannelView.isComputingLayout() || mLiveChannelView.isScrolling()) {  //xuameng 滚动闪退
                }else{
	                liveChannelItemAdapter.setFocusedChannelIndex(-1);   //xuameng 正常情况   //xuameng修复频道名称移走焦点变色问题
                }
            }
            @Override
            public void onItemSelected(TvRecyclerView parent, View itemView, int position) {
                if(tvLeftChannelListLayout.getVisibility() == View.VISIBLE) {
                    mHideChannelListRunXu(); //xuameng隐藏频道菜单
                }
                int channelGroupIndexXu = liveChannelGroupAdapter.getSelectedGroupIndex(); //xuameng当前选定的频道组
                // xuameng边界判断逻辑
                if(position == getLiveChannels(channelGroupIndexXu).size() - 1) { //xuameng判断是否是最后一个频道
                    itemView.setId(View.generateViewId());
                    itemView.setNextFocusDownId(itemView.getId()); //xuameng不超出最后一个频道
                } else {
                    itemView.setNextFocusDownId(View.NO_ID);
                }
                if (position == 0){   //xuameng判断是否是第一个频道
                    itemView.setId(View.generateViewId());
                    itemView.setNextFocusUpId(itemView.getId()); //xuameng第一个频道
                } else {
                    itemView.setNextFocusUpId(View.NO_ID);
                }

                liveChannelGroupAdapter.setFocusedGroupIndex(-1);  //xuameng 频道组高亮
                // xuameng防止列表为空报空指针：
                ArrayList<LiveChannelItem> channels = getLiveChannels(channelGroupIndexXu);
                if (channels == null || position < 0 || position >= channels.size()) {
                    return; // 防止越界
                }
                // xuameng检查是否是"暂无收藏"占位项 - 已经在上面做了安全检查
                LiveChannelItem selectedChannel = channels.get(position);
                // xuameng检查是否是占位项（使用索引判断，-1表示占位项）
                if (selectedChannel.getChannelIndex() == -1) {
                    return; // xuameng如果是占位项则直接返回，不执行任何后续操作
                }

                isTouch = false;  //xuameng手机选择频道判断  显示正在播放频道所在组
                liveEpgDateAdapter.setSelectedIndex(1); //xuameng频道EPG日期自动选今天
                liveChannelItemAdapter.setFocusedChannelIndex(position);
                liveChannelItemAdapter.setSelectedChannelIndex(position);
                getChannelEpg(liveChannelGroupAdapter.getSelectedGroupIndex(), liveChannelItemAdapter.getSelectedChannelIndex()); //xuameng 频道列表切换EPG

            }
            @Override
            public void onItemClick(TvRecyclerView parent, View itemView, int position) { //选中播放就隐藏左侧频道菜单
                FastClickCheckUtil.check(itemView);
                if(tvLeftChannelListLayout.getVisibility() == View.VISIBLE) {
                    mHideChannelListRunXu(); //xuameng隐藏频道菜单
                }
                // xuameng添加安全检查
                if (position < 0 || liveChannelItemAdapter.getData() == null || position >= liveChannelItemAdapter.getData().size()) {
                    return;
                }
                // xuameng检查是否是"暂无收藏"占位项
                LiveChannelItem selectedChannel = getLiveChannels(liveChannelGroupAdapter.getSelectedGroupIndex()).get(position);
                // xuameng检查是否是占位项（使用索引判断，-1表示占位项）
                if (selectedChannel.getChannelIndex() == -1) {
                    App.showToastShort(mContext, "聚汇直播提示您：暂无收藏频道！");
                    return; // 如果是占位项则直接返回，不执行任何后续操作
                }
                clickLiveChannel(position);
                isTouch = false;
                mHideChannelListRun(); //xuameng隐藏左侧频道菜单
            }
        });
        //手机/模拟器
        liveChannelItemAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                FastClickCheckUtil.check(view);
                if(tvLeftChannelListLayout.getVisibility() == View.VISIBLE) {
                    mHideChannelListRunXu(); //xuameng隐藏频道菜单
                }
                // xuameng添加安全检查添加安全检查
                if (position < 0 || adapter.getData() == null || position >= adapter.getData().size()) {
                    return;
                }
                // xuameng检查是否是"暂无收藏"占位项
                LiveChannelItem selectedChannel = getLiveChannels(liveChannelGroupAdapter.getSelectedGroupIndex()).get(position);
                if (selectedChannel.getChannelIndex() == -1) {
                    App.showToastShort(mContext, "聚汇直播提示您：暂无收藏频道！");
                    return; // 如果是占位项则直接返回，不执行任何后续操作
                }
                clickLiveChannel(position);
                isTouch = false;
                mHideChannelListRun(); //xuameng隐藏左侧频道菜单
            }
        });

        // xuameng--- 新增：设置长按监听器  我的收藏---
        liveChannelItemAdapter.setOnItemLongClickListener(new BaseQuickAdapter.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(BaseQuickAdapter adapter, View view, int position) {
                if(tvLeftChannelListLayout.getVisibility() == View.VISIBLE) {
                    mHideChannelListRunXu(); //xuameng隐藏频道菜单
                }
                // 获取当前频道项
                LiveChannelItem channel = liveChannelItemAdapter.getItem(position);
                if (channel != null) {
                    if (channel.getChannelIndex() == -1) {
                        App.showToastShort(mContext, "聚汇直播提示您：暂无收藏频道！");
                        return false; // 如果是占位项则直接返回，不执行任何后续操作
                    }
                    // 调用适配器的切换收藏方法
                    toggleFavoriteChannel(channel, position);
                    // 返回 true 表示消费了长按事件
                    return true;
                }
                return false;
            }
        });
        // xuameng--- 新增结束 ---

    }
    private void clickLiveChannel(int position) {
        liveChannelItemAdapter.setSelectedChannelIndex(position);
        liveEpgDateAdapter.setSelectedIndex(1); //xuameng频道EPG日期自动选今天
        playChannel(liveChannelGroupAdapter.getSelectedGroupIndex(), position, false);
    }
    private void initSettingGroupView() {
        mSettingGroupView.setHasFixedSize(true);
        mSettingGroupView.setItemAnimator(null);   //xuameng禁用TVRecyclerView动画
        mSettingGroupView.setLayoutManager(new V7LinearLayoutManager(this.mContext, 1, false));
        liveSettingGroupAdapter = new LiveSettingGroupAdapter();
        mSettingGroupView.setAdapter(liveSettingGroupAdapter);
        mSettingGroupView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                mHideSettingLayoutRunXu();
            }
        });
        //电视
        mSettingGroupView.setOnItemListener(new TvRecyclerView.OnItemListener() {
            @Override
            public void onItemPreSelected(TvRecyclerView parent, View itemView, int position) {}
            @Override
            public void onItemSelected(TvRecyclerView parent, View itemView, int position) {
                selectSettingGroup(position, true);
            }
            @Override
            public void onItemClick(TvRecyclerView parent, View itemView, int position) {}
        });
        //手机/模拟器
        liveSettingGroupAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                FastClickCheckUtil.check(view);
                selectSettingGroup(position, false);
            }
        });
    }
    private void selectSettingGroup(int position, boolean focus) {
        if(!isCurrentLiveChannelValid()) return;
        if(focus) {
            liveSettingGroupAdapter.setFocusedGroupIndex(position);
            liveSettingItemAdapter.setFocusedItemIndex(-1);
        }
        if(position == liveSettingGroupAdapter.getSelectedGroupIndex() || position < -1) return;
        liveSettingGroupAdapter.setSelectedGroupIndex(position);
        liveSettingItemAdapter.setNewData(liveSettingGroupList.get(position).getLiveSettingItems());
        switch(position) {
            case 0:
                liveSettingItemAdapter.selectItem(currentLiveChannelItem.getSourceIndex(), true, false);
                break;
            case 1:
                liveSettingItemAdapter.selectItem(livePlayerManager.getLivePlayerScale(), true, true);
                break;
            case 2:
                liveSettingItemAdapter.selectItem(livePlayerManager.getLivePlayerType(), true, true);
                break;
            case 3:
                selectExoVideoDecoderItem(); //xuameng EXO视频解码回显
                break;
            case 4:
                selectExoAudioDecoderItem(); //xuameng EXO音频解码回显
                break;
            case 8:
                liveSettingItemAdapter.selectItem(livePlayerManager.getLivePlayrender(), true, true); //xuameng 获取渲染方式
                break;
            case 9:
                musicAnimation = livePlayerManager.getLivePlaymusic();
                if (musicAnimation){
                    liveSettingItemAdapter.selectItem(0, true, true);  //xuameng 音柱动画开
                }else{
                    liveSettingItemAdapter.selectItem(1, true, true);  //xuameng 音柱动画关
                }
                break;
            case 10:
                liveSettingItemAdapter.selectItem(mediaInfoShowing ? 0 : 1, true, true);  //xuameng 播放详情回显
                break;
        }
        int scrollToPosition = liveSettingItemAdapter.getSelectedItemIndex();
        if(scrollToPosition < 0) scrollToPosition = 0;
        mSettingItemView.scrollToPosition(scrollToPosition);
        mHideSettingLayoutRunXu();
    }
    private void initSettingItemView() {
        mSettingItemView.setHasFixedSize(true);
        mSettingItemView.setItemAnimator(null);   //xuameng禁用TVRecyclerView动画
        mSettingItemView.setLayoutManager(new V7LinearLayoutManager(this.mContext, 1, false));
        liveSettingItemAdapter = new LiveSettingItemAdapter();
        mSettingItemView.setAdapter(liveSettingItemAdapter);
        mSettingItemView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                mHideSettingLayoutRunXu();
            }
        });
        //电视
        mSettingItemView.setOnItemListener(new TvRecyclerView.OnItemListener() {
            @Override
            public void onItemPreSelected(TvRecyclerView parent, View itemView, int position) {}
            @Override
            public void onItemSelected(TvRecyclerView parent, View itemView, int position) {
                if(position < 0) return;
                liveSettingGroupAdapter.setFocusedGroupIndex(-1);
                liveSettingItemAdapter.setFocusedItemIndex(position);
                mHideSettingLayoutRunXu();
            }
            @Override
            public void onItemClick(TvRecyclerView parent, View itemView, int position) {
                clickSettingItem(position);
                //			    mHideSettingLayoutRun();          //xuameng选中源就隐藏右侧菜单
            }
        });
        //手机/模拟器
        liveSettingItemAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                FastClickCheckUtil.check(view);
                clickSettingItem(position);
                //				mHideSettingLayoutRun();         //xuameng选中源就隐藏右侧菜单
            }
        });
    }
    private void clickSettingItem(int position) {
        int settingGroupIndex = liveSettingGroupAdapter.getSelectedGroupIndex();
     //   if(settingGroupIndex < 4) {
     //       if(position == liveSettingItemAdapter.getSelectedItemIndex()) return;
     //       liveSettingItemAdapter.selectItem(position, true, true);
     //   }
        switch(settingGroupIndex) {
            case 0: //线路切换
                if(mVideoView == null) return;
                if(!isCurrentLiveChannelValid()) { //xuameng 未选择频道空指针问题
                    return;
                }
                if (position < 0 || position >= currentLiveChannelItem.getSourceNum()) return;
                if(position == liveSettingItemAdapter.getSelectedItemIndex()) return;
                liveSettingItemAdapter.selectItem(position, true, true);
                currentLiveChannelItem.setSourceIndex(position);
                playChannel(currentChannelGroupIndex, currentLiveChannelIndex, true);
                break;
            case 1: //画面比例
                if(mVideoView == null) return;
                if(!isCurrentLiveChannelValid()) { //xuameng 未选择频道空指针问题
                    return;
                }
                if(position == liveSettingItemAdapter.getSelectedItemIndex()) return;
                liveSettingItemAdapter.selectItem(position, true, true);
                livePlayerManager.changeLivePlayerScale(mVideoView, position, currentLiveChannelItem.getChannelName());
                break;
            case 2: //播放解码
                if(mVideoView == null) return;
                if(!isCurrentLiveChannelValid()) { //xuameng 未选择频道空指针问题
                    return;
                }
                if(position == liveSettingItemAdapter.getSelectedItemIndex()) return;
                liveSettingItemAdapter.selectItem(position, true, true);
                mVideoView.release();
                livePlayerManager.changeLivePlayerType(mVideoView, position, currentLiveChannelItem.getChannelName());
                mVideoView.setUrl(currentLiveChannelItem.getUrl(), liveChannelHeader());
                mVideoView.start();
                if(iv_Play_Xu.getVisibility() == View.VISIBLE) {
                    iv_Play_Xu.setVisibility(View.GONE); //回看暂停图标
                }
                break;
            case 3: //EXO视频解码   //xuameng EXO视频动态解码
                if(mVideoView == null) return;
                if(!isCurrentLiveChannelValid()) { //xuameng 未选择频道空指针问题
                    return;
                }
                {
                    int playerType = livePlayerManager.getLivePlayerType();   // 0系统 1IJK硬 2IJK软 3EXO硬 4EXO软
                    if (playerType != 3 && playerType != 4) {
                        App.showToastShort(mContext, "聚汇直播提示您：请先切换为EXO播放器！");
                        return;
                    }
                    if (playerType == 3) {   //xuameng 硬解下视频不可调
                        App.showToastShort(mContext, "聚汇直播提示您：EXO硬解时只能调整EXO音解！");
                        return;
                    }
                    if (position < 0 || position >= EXO_SOFT_DECODER_MODES.length) return;
                    if (position == liveSettingItemAdapter.getSelectedItemIndex()) return;
                    switchExoSoftDecoder(true, position);
                }
                break;
            case 4: //EXO音频解码   //xuameng EXO音频动态解码
                if(mVideoView == null) return;
                if(!isCurrentLiveChannelValid()) { //xuameng 未选择频道空指针问题
                    return;
                }
                {
                    int playerType = livePlayerManager.getLivePlayerType();   // 0系统 1IJK硬 2IJK软 3EXO硬 4EXO软
                    if (playerType != 3 && playerType != 4) {
                        App.showToastShort(mContext, "聚汇直播提示您：请先切换为EXO播放器！");
                        return;
                    }
                    if (position == liveSettingItemAdapter.getSelectedItemIndex()) return;
                    if (playerType == 3) {   //xuameng 硬解：扩展渲染器模式两档
                        if (position < 0 || position > 1) return;
                        switchExoHardAudio(position);
                    } else {   //xuameng 软解：五档
                        if (position < 0 || position >= EXO_SOFT_DECODER_MODES.length) return;
                        switchExoSoftDecoder(false, position);
                    }
                }
                break;
            case 5: //超时换源
                if(position == liveSettingItemAdapter.getSelectedItemIndex()) return;
                liveSettingItemAdapter.selectItem(position, true, true);
                Hawk.put(HawkConfig.LIVE_CONNECT_TIMEOUT, position);
                break;
            case 6: //偏好设置
                boolean select = false;
                switch(position) {
                    case 0:
                        select = !Hawk.get(HawkConfig.LIVE_SHOW_TIME, false);
                        Hawk.put(HawkConfig.LIVE_SHOW_TIME, select);
                        showTime();
                        break;
                    case 1:
                        select = !Hawk.get(HawkConfig.LIVE_SHOW_NET_SPEED, false);
                        Hawk.put(HawkConfig.LIVE_SHOW_NET_SPEED, select);
                        showNetSpeed();
                        break;
                    case 2:
                        select = !Hawk.get(HawkConfig.LIVE_CHANNEL_REVERSE, false);
                        Hawk.put(HawkConfig.LIVE_CHANNEL_REVERSE, select);
                        break;
                    case 3:
                     //   if(liveChannelGroupList.size() - 1 < 1) { //xuameng 只有一个频道组跨选分类BUG
                     //       App.showToastShort(mContext, "聚汇直播提示您：只有一个频道组！不能跨选分类！");
                     //       return;
                     //   }
                        select = !Hawk.get(HawkConfig.LIVE_CROSS_GROUP, false);
                        Hawk.put(HawkConfig.LIVE_CROSS_GROUP, select);
                        break;
                }
                liveSettingItemAdapter.selectItem(position, select, false);
                break;
            case 7: //多源切换   //xuameng新增
                // 1. 从Hawk获取直播组列表（关键：确保不为null）
                JsonArray live_groups = Hawk.get(HawkConfig.LIVE_GROUP_LIST, new JsonArray());
                if (live_groups == null) {
                    return;
                }
    
                // 2. 检查position是否在有效范围内（避免索引越界）
                if (position < 0 || position >= live_groups.size()) {
                    return;
                }
    
                // 3. 检查JsonElement是否为null或JsonNull（避免解析错误）
                JsonElement element = live_groups.get(position);
                if (element == null || element.isJsonNull()) {
                    return;
                }
    
                // 4. 解析为JsonObject（此时已确保安全）
                JsonObject livesOBJxU = element.getAsJsonObject();
                if (livesOBJxU == null || livesOBJxU.isJsonNull()) {
                    return;
                }
                if(position == liveSettingItemAdapter.getSelectedItemIndex()) return;
                //TODO
                if(position == Hawk.get(HawkConfig.LIVE_GROUP_INDEX, 0)) break;
                if(mVideoView != null) {
                    mVideoView.release();
                    mVideoView = null;
                }
                JsonObject livesOBJ = live_groups.get(position).getAsJsonObject();
                liveSettingItemAdapter.selectItem(position, true, true);
                Hawk.put(HawkConfig.LIVE_GROUP_INDEX, position);
                ApiConfig.get().loadLiveApi(livesOBJ);
                mHandler.removeCallbacks(mConnectTimeoutChangeSourceRun);  //xuameng BUG
                mHandler.removeCallbacks(mConnectTimeoutChangeSourceRunBack);  //xuameng BUG
                mHandler.removeCallbacks(mConnectTimeoutChangeSourceRunBuffer);  //xuameng BUG
                recreate();
                return;
            case 8: //xuameng渲染方式
                if(mVideoView == null) return;
                if(!isCurrentLiveChannelValid()) { //xuameng 未选择频道空指针问题
                    return;
                }
                if(position == liveSettingItemAdapter.getSelectedItemIndex()) return;
                mVideoView.release();
                livePlayerManager.changeLivePlayerRender(mVideoView, position, currentLiveChannelItem.getChannelName()); //xuameng 设置渲染方式
                mVideoView.setUrl(currentLiveChannelItem.getUrl(),liveChannelHeader());
                mVideoView.start();
                liveSettingItemAdapter.selectItem(position, true, true);
                if(iv_Play_Xu.getVisibility() == View.VISIBLE) {
                    iv_Play_Xu.setVisibility(View.GONE); //回看暂停图标
                }
                break;
            case 9: //xuameng音柱动画 点击
                if(mVideoView == null) return;
                if(!isCurrentLiveChannelValid()) { //xuameng 未选择频道空指针问题
                    return;
                }
                if(position == liveSettingItemAdapter.getSelectedItemIndex()) return;
                livePlayerManager.changeLivePlayerMusic(mVideoView, position, currentLiveChannelItem.getChannelName()); 
                if (position == 0){
                    initVisualizer();  //xuameng音乐播放动画
                }else{
                    releaseVisualizer();  //xuameng音乐播放动画
                }
                liveSettingItemAdapter.selectItem(position, true, true);
                break;
            case 10: //xuameng播放详情 点击
                if(position == liveSettingItemAdapter.getSelectedItemIndex()) return;
                toggleLiveMediaInfo(position);   //xuameng 详情开启(0) / 详情关闭(1)
                break;
            case 11: //xuameng退出直播
                mHideSettingLayoutRun();
                ExitLiveOnSetting();
                break;
        }
        mHideSettingLayoutRunXu();
    }

    // ==================== xuameng EXO 视频 / 音频动态解码 ====================

    /** xuameng EXO 软解可选解码档位，下标与「EXO视频解码 / EXO音频解码」菜单项一一对应。 */
    private static final String[] EXO_SOFT_MODE_NAMES = new String[]{"硬件解码", "系统解码", "系统软解", "扩展软解", "自动解码"};
    private static final DecoderMode[] EXO_SOFT_DECODER_MODES = new DecoderMode[]{DecoderMode.HARDWARE, DecoderMode.SYSTEM, DecoderMode.SOFTWARE, DecoderMode.FFMPEG, DecoderMode.AUTO};

    /** xuameng 创建直播设置项（与 ApiConfig 里的设置项结构一致）。 */
    private LiveSettingItem createExoDecoderItem(int index, String name) {
        LiveSettingItem item = new LiveSettingItem();
        item.setItemIndex(index);
        item.setItemName(name);
        item.setItemSelected(false);
        return item;
    }

    /** xuameng EXO 解码档位与菜单下标互转，未匹配时回显「自动解码」。 */
    private int exoSoftModeToIndex(DecoderMode mode) {
        for (int i = 0; i < EXO_SOFT_DECODER_MODES.length; i++) {
            if (EXO_SOFT_DECODER_MODES[i] == mode) return i;
        }
        return EXO_SOFT_DECODER_MODES.length - 1;
    }

    /** xuameng 进入「EXO视频解码」组时，按当前视频解码方式回显选中项。 */
    private void selectExoVideoDecoderItem() {
        int playerType = livePlayerManager.getLivePlayerType();   // 0系统 1IJK硬 2IJK软 3EXO硬 4EXO软
        if (playerType != 4) {
            liveSettingItemAdapter.selectItem(-1, false, true);   // 非 EXO 软解时视频解码不可调，不显示选中
            return;
        }
        DecoderManager decoderManager = EXOmPlayer.getCurrentDecoderManager();
        if (decoderManager == null) return;
        liveSettingItemAdapter.selectItem(exoSoftModeToIndex(decoderManager.getVideoMode()), true, false);
    }

    /** xuameng 进入「EXO音频解码」组时刷新列表并回显选中项：
     *  EXO 硬解只有「硬件解码 / 扩展软解」两档，EXO 软解为五档。 */
    private void selectExoAudioDecoderItem() {
        int playerType = livePlayerManager.getLivePlayerType();   // 0系统 1IJK硬 2IJK软 3EXO硬 4EXO软
        if (playerType == 3) {
            ArrayList<LiveSettingItem> hardItems = new ArrayList<>();
            hardItems.add(createExoDecoderItem(0, "硬件解码"));
            hardItems.add(createExoDecoderItem(1, "扩展软解"));
            liveSettingItemAdapter.setNewData(hardItems);
            liveSettingItemAdapter.selectItem(EXOmPlayer.isHardExtensionPrefer() ? 1 : 0, true, false);
            return;
        }
        if (playerType == 4) {
            ArrayList<LiveSettingItem> softItems = new ArrayList<>();
            for (int i = 0; i < EXO_SOFT_MODE_NAMES.length; i++) {
                softItems.add(createExoDecoderItem(i, EXO_SOFT_MODE_NAMES[i]));
            }
            liveSettingItemAdapter.setNewData(softItems);
            DecoderManager decoderManager = EXOmPlayer.getCurrentDecoderManager();
            if (decoderManager != null) {
                liveSettingItemAdapter.selectItem(exoSoftModeToIndex(decoderManager.getAudioMode()), true, false);
            }
            return;
        }
        liveSettingItemAdapter.selectItem(-1, false, true);   // 非 EXO 播放器时不显示选中
    }

    /** xuameng 按菜单档位切换 EXO 软解音视频解码方式，逻辑与点播端一致。 */
    private void switchExoSoftDecoder(boolean isVideo, int position) {
        DecoderManager decoderManager = EXOmPlayer.getCurrentDecoderManager();
        if (decoderManager == null) {
            App.showToastShort(mContext, "聚汇直播提示您：播放器未就绪，请稍后再试！");
            return;
        }
        DecoderMode mode = EXO_SOFT_DECODER_MODES[position];
        try {
            if (isVideo) {
                EXOmPlayer.resetDecoderInfoBeforeSwitch(true, mode);   //xuameng 仅当本次切换会真正更换视频解码器时才清空视频详情
                decoderManager.selectVideoDecoder(mode);
                EXOmPlayer.saveDecoderMode(HawkConfig.EXO_VIDEO_DECODER_MODE, mode);   //xuameng 持久化视频解码方式
            } else {
                EXOmPlayer.resetDecoderInfoBeforeSwitch(false, mode);   //xuameng 音频 AUTO 与 FFMPEG 都用 FFmpeg 渲染器，切了模式也不清空详情
                decoderManager.selectAudioDecoder(mode);
                EXOmPlayer.saveDecoderMode(HawkConfig.EXO_AUDIO_DECODER_MODE, mode);   //xuameng 持久化音频解码方式
            }
            liveSettingItemAdapter.selectItem(position, true, true);
        } catch (Exception e) {
            e.printStackTrace();
            try {   //xuameng 切换失败立即回退 AUTO，避免停留在不可用的解码模式
                if (isVideo) {
                    decoderManager.selectVideoDecoder(DecoderMode.AUTO);
                } else {
                    decoderManager.selectAudioDecoder(DecoderMode.AUTO);
                }
            } catch (Exception ignored) {
            }
            EXOmPlayer.saveDecoderMode(isVideo ? HawkConfig.EXO_VIDEO_DECODER_MODE : HawkConfig.EXO_AUDIO_DECODER_MODE, DecoderMode.AUTO);
            liveSettingItemAdapter.selectItem(exoSoftModeToIndex(DecoderMode.AUTO), true, true);
            App.showToastShort(mContext, "聚汇直播提示您：该解码方式不可用，已回退到自动解码！");
        }
    }

    /** xuameng 按菜单档位切换 EXO 硬解音频解码方式（扩展渲染器模式），切换后重播一次生效。 */
    private void switchExoHardAudio(int position) {
        EXOmPlayer.saveHardExtensionPrefer(position == 1);   //xuameng 持久化硬解场景解码方式
        liveSettingItemAdapter.selectItem(position, true, true);
        replayLiveChannel();   //xuameng 扩展渲染器模式在 build 时固定，必须重播才生效
    }

    /** xuameng 重播当前直播频道（用于硬解扩展渲染器模式切换后生效）。 */
    private void replayLiveChannel() {
        if (mVideoView == null) return;
        if (!isCurrentLiveChannelValid()) return;
        mVideoView.release();
        mVideoView.setUrl(currentLiveChannelItem.getUrl(), liveChannelHeader());
        mVideoView.start();
        if (iv_Play_Xu.getVisibility() == View.VISIBLE) {
            iv_Play_Xu.setVisibility(View.GONE); //回看暂停图标
        }
    }
    // ==================== xuameng EXO 视频 / 音频动态解码 END ====================

    // ==================== xuameng 播放详情（直播） ====================

    /** xuameng 播放详情：按持久化开关决定显隐，并启停每秒刷新。 */
    private void applyMediaInfoVisibility() {
        if (tvMediaInfo == null) return;
        tvMediaInfo.setVisibility(mediaInfoShowing ? View.VISIBLE : View.GONE);
        mHandler.removeCallbacks(mMediaInfoRun);
        if (mediaInfoShowing) {
            mHandler.post(mMediaInfoRun);   // 立即刷新一次并开始每秒刷新
        }
    }

    /** xuameng 播放详情：菜单里点「详情开启 / 详情关闭」，与点播端逻辑一致（写回 Hawk 持久化）。 */
    private void toggleLiveMediaInfo(int position) {
        boolean show = (position == 0);
        Hawk.put(HawkConfig.LIVE_MEDIA_INFO_SHOW, show);
        mediaInfoShowing = show;
        liveSettingItemAdapter.selectItem(position, true, true);
        applyMediaInfoVisibility();
    }

    // ===== xuameng 播放详情文本：直播每秒刷新一次，按「文件 / 系统 / 显示 / 视频 / 音频」分组 =====
    private String buildLivePlaybackInfoText() {
        StringBuilder sb = new StringBuilder();
        AbstractPlayer mp = (mVideoView == null) ? null : mVideoView.getMediaPlayer();

        // ---------- 文件 ----------
        sb.append("文件:\n");
        sb.append("  标题: ").append(getLiveInfoTitle()).append('\n');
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
        sb.append("  协议: ").append(protocolOf(playUrl)).append('\n');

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
                refresh = getWindowManager().getDefaultDisplay().getRefreshRate();
            } catch (Exception ignored) {
            }
            sb.append("显示:\n");
            sb.append("  分辨率: ").append(Math.min(w, h)).append(" x ").append(Math.max(w, h)).append('\n');
            sb.append("  刷新率: ").append(refresh).append(" Hz\n");
        } catch (Exception ignored) {
        }

        // ---------- 视频 / 音频（由播放器提供，与点播端 EXOmPlayer.getMediaDebugInfo() 同款） ----------
        if (mp instanceof EXOmPlayer) {
            sb.append(((EXOmPlayer) mp).getMediaDebugInfo());
        } else {
            sb.append("视频/音频:\n");
            sb.append("  当前播放器: ").append(mp == null ? "无" : mp.getClass().getSimpleName())
                    .append("（详情仅支持 ExoPlayer）\n");
        }
        return sb.toString();
    }

    /** xuameng 播放详情：直播标题取当前频道名，取不到时回显默认名。 */
    private String getLiveInfoTitle() {
        try {
            if (currentLiveChannelItem != null && !TextUtils.isEmpty(currentLiveChannelItem.getChannelName())) {
                return currentLiveChannelItem.getChannelName();
            }
        } catch (Exception ignored) {
        }
        return "聚汇直播";
    }

    /** xuameng 播放详情：字段行折行后，让续行缩进到“值”的起始列（像素级悬挂缩进）。 */
    private CharSequence alignMediaInfo(String text) {
        TextView view = tvMediaInfo;
        if (view == null || text == null || text.indexOf('\n') < 0) {
            return text;   // 单行文本没有续行，不必处理
        }
        Paint paint = view.getPaint();
        SpannableStringBuilder ssb = new SpannableStringBuilder(text);
        int length = text.length();
        int lineStart = 0;
        for (int i = 0; i <= length; i++) {
            boolean atLineEnd = (i == length) || text.charAt(i) == '\n';
            if (!atLineEnd) {
                continue;
            }
            int indentPx = fieldIndentPx(text, lineStart, i, paint);
            if (indentPx > 0) {
                ssb.setSpan(new LeadingMarginSpan.Standard(0, indentPx),
                        lineStart, i, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            lineStart = i + 1;
        }
        return ssb;
    }

    /** xuameng 播放详情：返回该行续行应缩进的像素宽度；不是字段行（或没有值）返回 0。 */
    private static int fieldIndentPx(String text, int lineStart, int lineEnd, Paint paint) {
        // 至少两个前导空格才算字段行，分组标题行（如“文件:”）是顶格的，不缩进
        if (lineStart + 2 > lineEnd
                || text.charAt(lineStart) != ' '
                || text.charAt(lineStart + 1) != ' ') {
            return 0;
        }
        // 标签与值之间用“: ”分隔，值起点即该分隔符之后
        int sep = text.indexOf(": ", lineStart);
        if (sep < 0 || sep + 2 > lineEnd) {
            return 0;
        }
        int valueStart = sep + 2;
        if (valueStart >= lineEnd) {
            return 0;   // 只有标签、没有值，无需缩进
        }
        float width = paint.measureText((CharSequence) text, lineStart, valueStart);
        return width <= 0f ? 0 : (int) Math.ceil(width);
    }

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
    // 节点读不到（SELinux 限制或机型无该节点）时一律回显“不可读”，不影响其它内容
    private static class SystemStats {

        private static long sLastCpuTotal = -1L;
        private static long sLastCpuIdle = -1L;
        private static long sLastAppCpuMs = -1L;
        private static long sLastWallMs = -1L;

        // /proc/stat 读不到时的估算状态（一级：cpuidle 空闲计数；二级：cpufreq time_in_state 时间占比）
        private static long[] sLastCpuidleUs = null;
        private static int sCpuidleCores = 0;
        private static long sLastCpuidleWallMs = -1L;
        private static long[] sLastTisTotal = null;
        private static int sTisCores = 0;
        private static long sLastTisWallMs = -1L;

        /** 形如 "34% / 应用 5%"；应用值为“占整机”百分比，已按 CPU 核心数折算，不会超过 100% */
        static String cpuText() {
            StringBuilder sb = new StringBuilder();
            long[] stat = readCpuStat();
            if (stat != null) {
                long total = stat[0];
                long idle = stat[1];
                if (sLastCpuTotal > 0 && total > sLastCpuTotal) {
                    long dTotal = total - sLastCpuTotal;
                    long dIdle = idle - sLastCpuIdle;
                    if (dIdle < 0) dIdle = 0;
                    if (dIdle > dTotal) dIdle = dTotal;
                    // 先算成 float：%.0f 只接受浮点，整数表达式会抛 IllegalFormatConversionException
                    float busyPct = (dTotal - dIdle) * 100f / (float) dTotal;
                    if (busyPct < 0f) {
                        busyPct = 0f;
                    }
                    if (busyPct > 100f) {
                        busyPct = 100f;
                    }
                    sb.append(String.format(Locale.US, "%.0f%% (当前)", busyPct));
                } else {
                    sb.append("0% (系统·当前空闲)");
                }
                sLastCpuTotal = total;
                sLastCpuIdle = idle;
            } else {
                String est = cpuTextEstimates();
                sb.append(est != null ? est : "平台受限 (需系统应用或 root)");
            }

            long wall = SystemClock.elapsedRealtime();
            long appCpu = safeAppCpuMs();
            if (appCpu >= 0 && sLastAppCpuMs >= 0 && wall > sLastWallMs) {
                long dApp = appCpu - sLastAppCpuMs;
                if (dApp < 0) dApp = 0;
                // Process.getElapsedCpuTime() 是多核累加值，除以核心数才是“占整机”百分比，上限 100%
                int cores = Math.max(1, Runtime.getRuntime().availableProcessors());
                float appPct = dApp * 100f / (wall - sLastWallMs) / cores;
                if (appPct > 100f) {
                    appPct = 100f;
                }
                sb.append(String.format(Locale.US, " / 应用 %.0f%% (当前)", appPct));
            }
            if (appCpu >= 0) {
                sLastAppCpuMs = appCpu;
                sLastWallMs = wall;
            }
            return sb.toString();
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
                return totalMb + " MB (总数) / " + availMb + " MB (可用) / 应用堆 " + appUsed + " / " + appMax + " MB";
            } catch (Throwable t) {
                return "不可读";
            }
        }

        /** 先读百分比节点，再退到高通 gpubusy，最后试 devfreq 的 load */
        static String gpuText() {
            String[] percentPaths = {
                    "/sys/class/kgsl/kgsl-3d0/gpu_busy_percentage",   // 高通
                    "/sys/kernel/gpu/gpu_busy_percentage",            // 部分平台
                    "/sys/kernel/ged/hal/gpu_utilization",            // 联发科
            };
            for (String path : percentPaths) {
                String s = readText(path);
                if (s == null) {
                    continue;
                }
                int pct = firstInt(s);
                if (pct >= 0) {
                    return clampPct(pct) + "% (当前)";
                }
            }

            // 高通 gpubusy：两个数字，前者为忙、后者为总，占比即使用率
            String busy = readText("/sys/class/kgsl/kgsl-3d0/gpubusy");
            if (busy != null) {
                String[] parts = busy.split("\\s+");
                if (parts.length >= 2) {
                    long b = parseLongSafe(parts[0]);
                    long t = parseLongSafe(parts[1]);
                    if (b >= 0 && t > 0) {
                        return clampPct((int) (b * 100L / t)) + "% (当前)";
                    }
                }
            }

            String devfreq = readDevfreqGpu();
            if (devfreq != null) {
                return devfreq;
            }
            return "不可读 (无该节点或无权限)";
        }

        /**
         * /proc/stat 读不到时的 CPU 占用估算（Android 8 起第三方应用读不到 /proc/stat）。
         * 一级：cpuidle 各状态的累计空闲时间——空闲占比越低占用越高，口径最接近真实占用率。
         * 二级：cpufreq time_in_state 的时间占比——只统计忙了多少时间，不再用“平均频率 / 最高频率”。
         * 三级：各核 scaling_cur_freq 与最高频率的瞬时比例。
         * 都不可读返回 null（上层显示“平台受限”）。
         */
        private static String cpuTextEstimates() {
            String byIdle = cpuTextByIdle();
            if (byIdle != null) {
                return byIdle;
            }
            String byShare = cpuTextByTimeShare();
            if (byShare != null) {
                return byShare;
            }
            return cpuTextByCurFreq();
        }

        /** 一级估算：cpuidle 空闲计数，形如 "28% (估算·空闲计数)" */
        private static String cpuTextByIdle() {
            int cores = Math.max(1, Runtime.getRuntime().availableProcessors());
            long wall = SystemClock.elapsedRealtime();
            if (sLastCpuidleUs == null || sCpuidleCores != cores) {
                sLastCpuidleUs = new long[cores];
                sCpuidleCores = cores;
                for (int i = 0; i < cores; i++) {
                    sLastCpuidleUs[i] = -1L;
                }
                sLastCpuidleWallMs = -1L;
            }
            long wallDelta = sLastCpuidleWallMs < 0 ? 0L : wall - sLastCpuidleWallMs;
            int readable = 0;
            long idleDeltaUs = 0L;
            for (int i = 0; i < cores; i++) {
                long now = readCpuidleUs(i);
                if (now < 0) {
                    continue;
                }
                long prev = sLastCpuidleUs[i];
                sLastCpuidleUs[i] = now;
                readable++;
                if (prev >= 0 && now >= prev) {
                    idleDeltaUs += now - prev;
                }
            }
            sLastCpuidleWallMs = wall;
            if (readable == 0) {
                return null;
            }
            if (wallDelta < 200) {
                return "1% (系统·空闲计数)";
            }
            long wallTotalMs = wallDelta * (long) readable;
            // 空闲毫秒：cpuidle 的 time 多数内核按微秒记，少数按毫秒；偏差过大时按毫秒口径重算
            float idleMs = (float) idleDeltaUs / 1000f;
            if (idleDeltaUs > 0 && idleMs > (float) wallTotalMs * 2f) {
                idleMs = (float) idleDeltaUs;
            }
            if (idleMs > (float) wallTotalMs) {
                idleMs = (float) wallTotalMs;
            }
            // 占用 = 1 - 空闲 / (墙钟 × 可读核数)
            float busyPct = 100f - idleMs * 100f / (float) wallTotalMs;
            if (busyPct < 0f) {
                busyPct = 0f;
            }
            if (busyPct > 100f) {
                busyPct = 100f;
            }
            return String.format(Locale.US, "%.0f%% (估算·空闲计数)", busyPct);
        }

        /** 读单核 cpuidle 各状态的累计空闲时间（微秒）；一个都读不到返回 -1 */
        private static long readCpuidleUs(int core) {
            String base = "/sys/devices/system/cpu/cpu" + core + "/cpuidle/";
            long sum = 0L;
            boolean any = false;
            // 状态编号固定探测 0~7，读不到就跳过；不枚举目录，避免触发 SELinux 拒绝
            for (int s = 0; s < 8; s++) {
                long us = firstLongToken(readText(base + "state" + s + "/time"));
                if (us < 0) {
                    continue;
                }
                sum += us;
                any = true;
            }
            return any ? sum : -1L;
        }

        /** 二级估算：time_in_state 时间占比，形如 "28% (估算·时间占比)" */
        private static String cpuTextByTimeShare() {
            int cores = Math.max(1, Runtime.getRuntime().availableProcessors());
            long wall = SystemClock.elapsedRealtime();
            if (sLastTisTotal == null || sTisCores != cores) {
                sLastTisTotal = new long[cores];
                sTisCores = cores;
                for (int i = 0; i < cores; i++) {
                    sLastTisTotal[i] = -1L;
                }
                sLastTisWallMs = -1L;
            }
            long wallDelta = sLastTisWallMs < 0 ? 0L : wall - sLastTisWallMs;
            int readable = 0;
            int deltaCores = 0;
            float shareSum = 0f;
            for (int i = 0; i < cores; i++) {
                long now = readTimeInStateTotal(i);
                if (now < 0) {
                    continue;
                }
                long prev = sLastTisTotal[i];
                sLastTisTotal[i] = now;
                readable++;
                if (prev >= 0 && now > prev) {
                    // time_in_state 单位是 10ms（内核文档），×10 折算成毫秒再与墙钟比
                    float share = (now - prev) * 10f / (float) wallDelta;
                    if (share > 1f) {
                        share = 1f;
                    }
                    shareSum += share;
                    deltaCores++;
                }
            }
            sLastTisWallMs = wall;
            if (readable == 0) {
                return null;
            }
            if (deltaCores == 0 || wallDelta < 200) {
                return "1% (系统·时间占比)";
            }
            float busyPct = shareSum * 100f / (float) deltaCores;
            if (busyPct < 0f) {
                busyPct = 0f;
            }
            if (busyPct > 100f) {
                busyPct = 100f;
            }
            return String.format(Locale.US, "%.0f%% (估算·时间占比)", busyPct);
        }

        /** 读单核 time_in_state 各频率档累计时间之和（10ms 单位）；读不到返回 -1 */
        private static long readTimeInStateTotal(int core) {
            String path = "/sys/devices/system/cpu/cpu" + core + "/cpufreq/stats/time_in_state";
            BufferedReader reader = null;
            try {
                reader = new BufferedReader(new InputStreamReader(new FileInputStream(path)), 256);
                long total = 0L;
                String line;
                int n = 0;
                while (n < 64 && (line = reader.readLine()) != null) {
                    n++;
                    String[] p = line.trim().split("\\s+");
                    if (p.length < 2) {
                        continue;
                    }
                    long freq = parseLongSafe(p[0]);
                    long t = parseLongSafe(p[1]);
                    if (freq <= 0 || t <= 0) {
                        continue;
                    }
                    total += t;
                }
                return total > 0 ? total : -1L;
            } catch (Throwable t) {
                return -1L;
            } finally {
                closeQuietly(reader);
            }
        }

        /** 三级兜底：各核当前频率与最高频率的瞬时比例，形如 "62% (估算·当前频率)" */
        private static String cpuTextByCurFreq() {
            int cores = Math.max(1, Runtime.getRuntime().availableProcessors());
            int readable = 0;
            float ratioSum = 0f;
            for (int i = 0; i < cores; i++) {
                String base = "/sys/devices/system/cpu/cpu" + i + "/cpufreq/";
                long curKhz = parseLongSafe(readText(base + "scaling_cur_freq"));
                if (curKhz <= 0) {
                    continue;
                }
                long maxKhz = parseLongSafe(readText(base + "cpuinfo_max_freq"));
                if (maxKhz <= 0) {
                    maxKhz = parseLongSafe(readText(base + "scaling_max_freq"));
                }
                if (maxKhz <= 0) {
                    continue;
                }
                readable++;
                float r = (float) curKhz / (float) maxKhz;
                if (r < 0f) {
                    r = 0f;
                }
                if (r > 1f) {
                    r = 1f;
                }
                ratioSum += r;
            }
            if (readable == 0) {
                return null;
            }
            float busyPct = ratioSum * 100f / (float) readable;
            if (busyPct < 0f) {
                busyPct = 0f;
            }
            if (busyPct > 100f) {
                busyPct = 100f;
            }
            return String.format(Locale.US, "%.0f%% (估算·当前频率)", busyPct);
        }

        /** 取字符串里第一段连续数字（long），如 "1908000" -> 1908000 */
        private static long firstLongToken(String s) {
            if (s == null) {
                return -1L;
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
                return -1L;
            }
            try {
                return Long.parseLong(num.toString());
            } catch (NumberFormatException e) {
                return -1L;
            }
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

        /** 遍历 /sys/class/devfreq 找 GPU 的 load 节点，形如 "34@800000000" */
        private static String readDevfreqGpu() {
            String[] names = new File("/sys/class/devfreq").list();
            if (names == null) {
                return null;
            }
            for (String name : names) {
                String lower = name.toLowerCase(Locale.US);
                if (!(lower.contains("gpu") || lower.contains("mali") || lower.contains("kgsl"))) {
                    continue;
                }
                String base = "/sys/class/devfreq/" + name;
                String load = readText(base + "/load");
                if (load == null) {
                    continue;
                }
                int at = load.indexOf('@');
                String pctPart = at >= 0 ? load.substring(0, at) : load;
                int pct = firstInt(pctPart);
                if (pct < 0) {
                    continue;
                }
                long hz;
                if (at >= 0) {
                    hz = parseLongSafe(load.substring(at + 1).trim());
                } else {
                    String cur = readText(base + "/cur_freq");
                    hz = cur == null ? -1L : parseLongSafe(cur.trim());
                }
                String freqText = hz > 0 ? (" @ " + (hz / 1000000L) + " MHz") : "";
                return clampPct(pct) + "%" + freqText;
            }
            return null;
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
    // ==================== xuameng 播放详情（直播） END ====================

    private void initLiveChannelList() {
        List<LiveChannelGroup> list = ApiConfig.get().getChannelGroupList();
        // xuameng排除"我的收藏"组，检查剩余组是否为空
        boolean hasValidGroups = false;
        for (LiveChannelGroup group : list) {
            if (group != null && !"我的收藏".equals(group.getGroupName())) {
                hasValidGroups = true;
                break;
            }
        }

        boolean liveListInvalid = list.isEmpty() || !hasValidGroups;

        // xuameng两个条件同时满足才重新加载
        if (ApiConfig.get().shouldReloadLiveConfig()
                && !loadingLiveSuccess
                && liveListInvalid) {
            loadLiveConfigOnEnter();
            return;
        }

        // xuameng如果原列表为空，或排除收藏组后没有其他组，则显示默认列表
        if (liveListInvalid) {
            JsonArray live_groups = Hawk.get(HawkConfig.LIVE_GROUP_LIST, new JsonArray());
            if(live_groups.size() > 1) {
                setDefaultLiveChannelList();
                App.showToastShort(mContext, "聚汇直播提示您：直播列表为空！请切换线路！");
            } else {
                setDefaultLiveChannelList();
                App.showToastShort(mContext, "聚汇直播提示您：频道列表为空！");
            }
            return;
        }
        if(list.size() == 1 && list.get(0).getGroupName().startsWith("http://127.0.0.1")) {
            loadProxyLives(list.get(0).getGroupName());
        } else {
            liveChannelGroupList.clear();
            liveChannelGroupList.addAll(list);
            showSuccess();
            initLiveState();
        }
    }

    private boolean loadingLiveConfigOnEnter = false;
    private boolean loadingLiveSuccess = false;

    private void loadLiveConfigOnEnter() { // xuameng 直播配置单独加载
        if (loadingLiveConfigOnEnter) return;
        loadingLiveConfigOnEnter = true;
        showLoading();

        // xuameng放进子线程
        new Thread(() -> ApiConfig.get().loadLiveConfig(true, new ApiConfig.LoadConfigCallback() {

            @Override
            public void success() {
                mHandler.post(() -> {
                    loadingLiveConfigOnEnter = false;
                    loadingLiveSuccess = true;
                    initLiveChannelList();
                    initLiveSettingGroupList();
                });
            }

            @Override
            public void error(String msg) {
                mHandler.post(() -> {
                    loadingLiveConfigOnEnter = false;
                    setDefaultLiveChannelList();
                    App.showToastShort(mContext, "聚汇直播提示您：直播列表获取错误！");
                });
            }

            @Override
            public void notice(String msg) {
                mHandler.post(() ->
                    App.showToastShort(mContext, msg)
                );
            }
        })).start();
    }

    public void loadProxyLives(String url) {
        try {
            Uri parsedUrl = Uri.parse(url);
            url = new String(Base64.decode(parsedUrl.getQueryParameter("ext"), Base64.DEFAULT | Base64.URL_SAFE | Base64.NO_WRAP), "UTF-8");
        } catch (Throwable th) {
            if(!url.startsWith("http://127.0.0.1")) {
                JsonArray live_groups = Hawk.get(HawkConfig.LIVE_GROUP_LIST, new JsonArray());
                if(live_groups.size() > 1) {
                    setDefaultLiveChannelList();
                    App.showToastShort(mContext, "聚汇直播提示您：直播文件错误！请切换线路！");
                } else {
                    setDefaultLiveChannelList();
                    App.showToastShort(mContext, "聚汇直播提示您：直播文件错误！");
                }
                return;
            }
        }
        showLoading();
        LOG.i("echo-live-url:" + url);
        if(url.contains(".js")){
            if ((!hasPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE))) {
                // 权限不足时，直接设置默认播放列表
                setDefaultLiveChannelList();
                App.showToastShort(mContext, "该源需要存储权限！");
                return;
            }
            String finalUrl = url;
            Runnable waitResponse = new Runnable() {
                @Override
                public void run() {
                    ExecutorService executor = Executors.newSingleThreadExecutor();
                    Future<String> future = executor.submit(new Callable<String>() {
                        @Override
                        public String call() {
                            Spider sp = ApiConfig.get().getLiveCSP(finalUrl);
                            String json=sp.liveContent(finalUrl);
//                            LOG.i("echo--loadProxyLives-json--"+json);
                            return json;
                        }
                    });
                    String sortJson = null;
                    try {
                        sortJson = future.get(ApiConfig.get().getLiveConnectTimeoutSeconds(), TimeUnit.SECONDS);
                    } catch (TimeoutException e) {
                        e.printStackTrace();
                        future.cancel(true);
                    } catch (InterruptedException | ExecutionException e) {
                        e.printStackTrace();
                    } finally {
                        if (sortJson==null || sortJson.isEmpty()) {
                            // 频道列表为空时，使用默认播放列表
                            mHandler.post(new Runnable() {
                                @Override
                                public void run() {
                                    setDefaultLiveChannelList();
                                    App.showToastShort(mContext, "聚汇直播提示您：频道列表为空！");
                                }
                            });
                            return;
                        }
                        JsonArray livesArray = TxtSubscribe.parseToJsonArray(sortJson);

                        ApiConfig.get().loadLives(livesArray);
                        List<LiveChannelGroup> list = ApiConfig.get().getChannelGroupList();
                        if (list.isEmpty()) {
                            mHandler.post(new Runnable() {
                                @Override
                                public void run() {
                                    setDefaultLiveChannelList();
                                    App.showToastShort(mContext, "聚汇直播提示您：频道列表为空！");
                                }
                            });
                            return;
                        }
                        liveChannelGroupList.clear();
                        liveChannelGroupList.addAll(list);

                        mHandler.post(new Runnable() {
                            @Override
                            public void run() {
                                LivePlayActivity.this.showSuccess();
                                initLiveState();
                            }
                        });
                        try {
                            executor.shutdown();
                        } catch (Throwable th) {
                            th.printStackTrace();
                        }
                    }
                }
            };
            Executors.newSingleThreadExecutor().execute(waitResponse);
        } else {
            OkGo. < String > get(url).tag("xuameng").execute(new AbsCallback < String > () {
                @Override
                public String convertResponse(okhttp3.Response response) throws Throwable {
                    assert response.body() != null;
                    return response.body().string();
                }
                @Override
                public void onSuccess(Response < String > response) {
                    new Thread(() -> {
                        try {
                            JsonArray livesArray = TxtSubscribe.parseToJsonArray(response.body());
                            runOnUiThread(() -> {
                                JsonArray live_groups = Hawk.get(HawkConfig.LIVE_GROUP_LIST, new JsonArray());
                                ApiConfig.get().loadLives(livesArray);
                                List < LiveChannelGroup > list = ApiConfig.get().getChannelGroupList();

                                // xuameng排除"我的收藏"组，检查剩余组是否为空
                                boolean hasValidGroups = false;
                                for (LiveChannelGroup group : list) {
                                    if (group != null && !"我的收藏".equals(group.getGroupName())) {
                                        hasValidGroups = true;
                                        break;
                                    }
                                }

                                // xuameng如果原列表为空，或排除收藏组后没有其他组，则显示默认列表
                                if (list.isEmpty() || !hasValidGroups) {
                                    if(live_groups.size() > 1) {
                                        setDefaultLiveChannelList();
                                        App.showToastShort(mContext, "聚汇直播提示您：直播列表为空！请切换线路！");
                                    } else {
                                        setDefaultLiveChannelList();
                                        App.showToastShort(mContext, "聚汇直播提示您：频道列表为空！");
                                    }
                                    return;
                                }
                                liveChannelGroupList.clear();
                                liveChannelGroupList.addAll(list);
				                LivePlayActivity.this.showSuccess();
                                initLiveState();
                            });

                        } catch (Exception e) {
                            e.printStackTrace();
                            setDefaultLiveChannelList();
                            App.showToastShort(mContext, "聚汇直播提示您：频道列表为空！");
                        }
                    }).start();
                }
                @Override
                public void onError(Response < String > response) {
                    JsonArray live_groups = Hawk.get(HawkConfig.LIVE_GROUP_LIST, new JsonArray());
                    mHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            if(live_groups.size() > 1) {
                                setDefaultLiveChannelList();
                                App.showToastShort(mContext, "聚汇直播提示您：直播列表获取错误！请切换线路！");
                            } else {
                                setDefaultLiveChannelList();
                                App.showToastShort(mContext, "聚汇直播提示您：直播列表获取错误！");
                            }
                        }
                    });
                }
            });
		}
    }

    private void initLiveState() {
        int lastChannelGroupIndex = -1; //xuameng记忆上次播放频道组开始
        int lastLiveChannelIndex = -1;
        Intent intent = getIntent();
        if(intent != null && intent.getExtras() != null) {
            Bundle bundle = intent.getExtras();
            lastChannelGroupIndex = bundle.getInt("groupIndex", 0);
            lastLiveChannelIndex = bundle.getInt("channelIndex", 0);
        } else {
            Pair < Integer, Integer > lastChannel = JavaUtil.findLiveLastChannel(liveChannelGroupList);
            lastChannelGroupIndex = lastChannel.getFirst();
            lastLiveChannelIndex = lastChannel.getSecond();
        } //xuameng记忆上次播放频道组结束
        livePlayerManager.init(mVideoView);
        showTime();
        showNetSpeed();
        tvLeftChannelListLayout.setVisibility(View.INVISIBLE); //xuameng显示EPG就隐藏左右菜单
        tvRightSettingLayout.setVisibility(View.INVISIBLE); //xuameng显示EPG就隐藏左右菜单
        liveChannelGroupAdapter.setNewData(liveChannelGroupList);

        // xuameng 修复：避免从"我的收藏"组中的占位项开始播放
        if (lastChannelGroupIndex == 0 && lastLiveChannelIndex >= 0) {  // 如果是"我的收藏"组(索引为0)且指定了具体频道
            ArrayList<LiveChannelItem> channels = getLiveChannels(0);  // 获取我的收藏组的频道列表
            if (channels != null && lastLiveChannelIndex < channels.size()) {
                LiveChannelItem currentChannel = channels.get(lastLiveChannelIndex);  // 获取当前要播放的频道
                if (currentChannel != null && currentChannel.getChannelIndex() == -1) {  // 如果当前频道是占位项(索引为-1表示"暂无收藏")
                    // 寻找第一个非"我的收藏"组的有效频道组
                    for (int groupIndex = 1; groupIndex < liveChannelGroupList.size(); groupIndex++) {
                        ArrayList<LiveChannelItem> otherGroupChannels = getLiveChannels(groupIndex);
                        if (otherGroupChannels != null && !otherGroupChannels.isEmpty()) {
                            // 找到第一个有频道的组，播放其第一个频道
                            selectChannelGroup(groupIndex, false, 0);
                            return;  // 结束方法
                        }
                    }
                    // 如果所有其他组都没有频道，选择"我的收藏"组但不播放
                    selectChannelGroup(0, false, -1);
                    return;  // 结束方法
                }
            }
        }
    
    // 如果不是我的收藏组占位项问题，则按正常流程选择频道
        selectChannelGroup(lastChannelGroupIndex, false, lastLiveChannelIndex);
    }


    private boolean isListOrSettingLayoutVisible() {
        return tvLeftChannelListLayout.getVisibility() == View.VISIBLE || tvRightSettingLayout.getVisibility() == View.VISIBLE;
    }
    private boolean isLl_epgVisible() { //XUAMENG判断底部EPG是否显示
        return ll_epg.getVisibility() == View.VISIBLE;
    }
    private boolean backcontrollerVisible() { //XUAMENG判断底部回看菜单是否显示
        return backcontroller.getVisibility() == View.VISIBLE;
    }
    boolean isiv_Play_XuVisible() { //xuameng判断暂停动画是否显示
        return iv_Play_Xu.getVisibility() == View.VISIBLE;
    }

    private void initLiveSettingGroupList() { //xuameng
        List<LiveChannelGroup> listxu = ApiConfig.get().getChannelGroupList();
        JsonArray live_groups = Hawk.get(HawkConfig.LIVE_GROUP_LIST, new JsonArray());
    
        // 关键：从接口获取数据，如果为空则用默认数据兜底
        List<LiveSettingGroup> apiSettingGroups = ApiConfig.get().getLiveSettingGroupList();
        liveSettingGroupList = (apiSettingGroups != null && !apiSettingGroups.isEmpty()) 
            ? apiSettingGroups 
            : ApiConfig.get().createDefaultLiveSettingGroupList(); // 接口失败，用默认数据
        if(!listxu.isEmpty()) {
            liveSettingGroupList.get(5).getLiveSettingItems().get(Hawk.get(HawkConfig.LIVE_CONNECT_TIMEOUT, 1)).setItemSelected(true);
            liveSettingGroupList.get(6).getLiveSettingItems().get(0).setItemSelected(Hawk.get(HawkConfig.LIVE_SHOW_TIME, false));
            liveSettingGroupList.get(6).getLiveSettingItems().get(1).setItemSelected(Hawk.get(HawkConfig.LIVE_SHOW_NET_SPEED, false));
            liveSettingGroupList.get(6).getLiveSettingItems().get(2).setItemSelected(Hawk.get(HawkConfig.LIVE_CHANNEL_REVERSE, false));
            liveSettingGroupList.get(6).getLiveSettingItems().get(3).setItemSelected(Hawk.get(HawkConfig.LIVE_CROSS_GROUP, false));

            // ===== xuameng：换源设置，防止旧索引大于新列表长度 =====
            List<LiveSettingItem> sourceItems = liveSettingGroupList.get(7).getLiveSettingItems();
            if (sourceItems != null && !sourceItems.isEmpty()) {
                int savedIndex = Hawk.get(HawkConfig.LIVE_GROUP_INDEX, 0);
                // 关键：旧索引超出新列表长度时自动纠正
                if (savedIndex >= sourceItems.size()) {
                    savedIndex = 0;
                    Hawk.put(HawkConfig.LIVE_GROUP_INDEX, 0); // 回写，防止下次再炸
                }
                sourceItems.get(savedIndex).setItemSelected(true);   //xuameng新增 换源
            }

            if(live_groups != null) {
                for(JsonElement element: live_groups) {
                    if(element.isJsonNull()) {
                        App.showToastShort(mContext, "聚汇直播提示您：直播列表读取有错误！请检查JSON中lives的配置！");
                        return;
                    }
                }
            }
        }
    }

    private void loadCurrentSourceList() {
        ArrayList < String > currentSourceNames = currentLiveChannelItem.getChannelSourceNames();
        ArrayList < LiveSettingItem > liveSettingItemList = new ArrayList < > ();
        for(int j = 0; j < currentSourceNames.size(); j++) {
            LiveSettingItem liveSettingItem = new LiveSettingItem();
            liveSettingItem.setItemIndex(j);
            liveSettingItem.setItemName(currentSourceNames.get(j));
            liveSettingItemList.add(liveSettingItem);
        }
        liveSettingGroupList.get(0).setLiveSettingItems(liveSettingItemList);
    }

    void showTime() {
        if(Hawk.get(HawkConfig.LIVE_SHOW_TIME, false)) {
            mHandler.removeCallbacks(mUpdateTimeRun);
            mHandler.post(mUpdateTimeRun);
            tvTime.setVisibility(View.VISIBLE);
        } else {
            mHandler.removeCallbacks(mUpdateTimeRun);
            tvTime.setVisibility(View.GONE);
        }
    }
    void hideTime() { //xuameng右下角系统时间
        if(tvTime.getVisibility() == View.VISIBLE) {
            mHandler.removeCallbacks(mUpdateTimeRun);
            tvTime.setVisibility(View.GONE);
        }
    }
    private Runnable mUpdateTimeRun = new Runnable() {
        @Override
        public void run() {
            Date day = new Date();
            SimpleDateFormat df = new SimpleDateFormat("HH:mm:ss");
            tvTime.setText(df.format(day));
            mHandler.postDelayed(this, 1000);
        }
    };
    private Runnable mUpdateTimeRunXu = new Runnable() { //xuameng的系统时间
        @Override
        public void run() {
            Date day = new Date();
            SimpleDateFormat df = new SimpleDateFormat("HH:mm:ss");
            tvTime_xu.setText(df.format(day));
            mHandler.postDelayed(this, 1000);
        }
    };
    void showTimeXu() { //xuameng的系统时间
        mHandler.removeCallbacks(mUpdateTimeRunXu);
        mHandler.post(mUpdateTimeRunXu);
        tvTime.setVisibility(View.GONE);
        tvTime_xu.setVisibility(View.VISIBLE);
    }
    void hideTimeXu() { //xuameng的系统时间
        if(tvTime_xu.getVisibility() == View.VISIBLE) {
           mHandler.removeCallbacks(mUpdateTimeRunXu);
           tvTime_xu.setVisibility(View.GONE);
        }
        if(Hawk.get(HawkConfig.LIVE_SHOW_TIME, false)) {
            mHandler.removeCallbacks(mUpdateTimeRun);
            mHandler.post(mUpdateTimeRun);
            tvTime.setVisibility(View.VISIBLE);
        } else {
            mHandler.removeCallbacks(mUpdateTimeRun);
            tvTime.setVisibility(View.GONE);
        }
    }
    private void showNetSpeed() {
        if(Hawk.get(HawkConfig.LIVE_SHOW_NET_SPEED, false)) {
            mHandler.removeCallbacks(mUpdateNetSpeedRun);
            mHandler.post(mUpdateNetSpeedRun);
            tvNetSpeed.setVisibility(View.VISIBLE);
        } else {
            mHandler.removeCallbacks(mUpdateNetSpeedRun);
            tvNetSpeed.setVisibility(View.GONE);
        }
    }
    private void hideNetSpeed() { //xuameng右下角网速
        if(tvNetSpeed.getVisibility() == View.VISIBLE) {
            mHandler.removeCallbacks(mUpdateNetSpeedRun);
            tvNetSpeed.setVisibility(View.GONE);
        }
    }
    private Runnable mUpdateNetSpeedRun = new Runnable() {
        @Override
        public void run() {
            if(mVideoView == null) return;
            String speed = PlayerHelper.getDisplaySpeed(mVideoView.getTcpSpeed());
            tvNetSpeed.setText(speed);
            mHandler.postDelayed(this, 1000);
        }
    };
    private void showNetSpeedXu() {
        mHandler.removeCallbacks(mUpdateNetSpeedRunXu);
        mHandler.post(mUpdateNetSpeedRunXu); //XUAMENG左上网速检测1秒钟一次
        tvNetSpeed.setVisibility(View.GONE);
        tv_right_top_tipnetspeed.setVisibility(View.VISIBLE); //xuameng右上网络速度
    }
    private void hideNetSpeedXu() {
        if(tv_right_top_tipnetspeed.getVisibility() == View.VISIBLE) {
           mHandler.removeCallbacks(mUpdateNetSpeedRunXu);
           tv_right_top_tipnetspeed.setVisibility(View.GONE); //xuameng右上网络速度
        }
        if(Hawk.get(HawkConfig.LIVE_SHOW_NET_SPEED, false)) {
            mHandler.removeCallbacks(mUpdateNetSpeedRun);
            mHandler.post(mUpdateNetSpeedRun);
            tvNetSpeed.setVisibility(View.VISIBLE);
        } else {
            mHandler.removeCallbacks(mUpdateNetSpeedRun);
            tvNetSpeed.setVisibility(View.GONE);
        }
    }
    private Runnable mUpdateNetSpeedRunXu = new Runnable() {
        @Override
        public void run() {
            if(mVideoView == null) return;
            String speed = PlayerHelper.getDisplaySpeed(mVideoView.getTcpSpeed());
            tv_right_top_tipnetspeed.setText("[" + speed + "]");
            mHandler.postDelayed(this, 1000);
        }
    };
    private Runnable mUpdateVodProgressXu = new Runnable() {
        @Override
        public void run() {
            if(mVideoView == null) return;
            int duration2 = safeTimeMs(mVideoView.getDuration());
            if(duration2 > 0) {
                if(mVideoView.isPlaying()) { //xuameng音乐播放时图标判断
                    if(iv_Play_Xu.getVisibility() == View.VISIBLE) {
                        iv_Play_Xu.setVisibility(View.GONE); //回看暂停图标
                    }
                    iv_playpause.setText("暂停"); 
                    if(!isKUAIJIN) {   //xuameng快进判断
                        sBar.setProgress(safeTimeMs(mVideoView.getCurrentPosition()));
                        int percent = mVideoView.getBufferedPercentage();
                        int totalBuffer = percent * duration2;
                        int SecondaryProgress = totalBuffer / 100;
                        tv_currentpos.setText(durationToString(safeTimeMs(mVideoView.getCurrentPosition())));
                        if(percent >= 98) {
                            sBar.setSecondaryProgress(duration2);
                        } else {
                            sBar.setSecondaryProgress(SecondaryProgress); //xuameng缓冲进度
                        }
                    }
                }
            }
            mHandler.postDelayed(this, 1000);
        }
    };
    private Runnable mUpdateVodImageXu = new Runnable() {
        @Override
        public void run() {
            if(backcontroller.getVisibility() == View.GONE) {
                isSEEKBAR = false;  //xuameng 焦点进入SEEKBAR判断
            }
            if(mVideoView == null) return;
            if(mVideoView.isPlaying()) { //xuameng音乐播放时图标判断
                String width = Integer.toString(mVideoView.getVideoSize()[0]);
                String height = Integer.toString(mVideoView.getVideoSize()[1]);
                //	tv_size.setText("[" + width + " X " + height +"]");
                musicAnimation = livePlayerManager.getLivePlaymusic();
                if (musicAnimation){
                    if(customVisualizer.getVisibility() == View.GONE) { //xuameng播放音乐柱状图
                        customVisualizer.setVisibility(View.VISIBLE);
                    }
                }else{
                    if(customVisualizer.getVisibility() == View.VISIBLE) { //xuameng播放音乐柱状图
                        customVisualizer.setVisibility(View.GONE);
                    }
                }
                if(width.length() > 1 && height.length() > 1) { //XUAMENG分辨率
                    if(iv_circle_bg_xu.getVisibility() == View.VISIBLE) { //xuameng音乐播放时图标
                        iv_circle_bg_xu.setVisibility(View.GONE);
                    }
                    if(MxuamengMusic.getVisibility() == View.VISIBLE) { //xuameng播放音乐背景
                        MxuamengMusic.setVisibility(View.GONE);
                    }
                } else {
                    if(MxuamengMusic.getVisibility() == View.GONE) { //xuameng播放音乐背景
                        MxuamengMusic.setVisibility(View.VISIBLE);
                    }
                    if(isBuffer || isShowlist) { //xuameng缓冲时，显示左菜单时，显示亮度音量时
                        if(iv_circle_bg_xu.getVisibility() == View.VISIBLE) { //xuameng音乐播放时图标
                            iv_circle_bg_xu.setVisibility(View.GONE);
                        }
                    } else {
                        if(isVideoplaying) {
                            iv_circle_bg_xu.setVisibility(View.VISIBLE);
                        }
                    }
                }
            } else {
                iv_circle_bg_xu.setVisibility(View.GONE);
            } //xuameng音乐播放时图标判断完  
            mHandler.postDelayed(this, 100);
        }
    };
    private Runnable myRunnableMusic = new Runnable() { //xuameng播放音频切换图片
        @Override
        public void run() {
            if(MxuamengMusic.getVisibility() == View.VISIBLE) {
                if(!ApiConfig.get().musicwallpaper.isEmpty()) {
                    String Url = ApiConfig.get().musicwallpaper;
                    Picasso.get().load(Url)
                        //.placeholder(R.drawable.xumusic)  //xuameng默认的站位图
                        .noPlaceholder() //不使用站位图，效果不好
                        .resize(1920, 1080)
                        //.centerCrop()
                        //.error(R.drawable.xumusic)
                        .config(Bitmap.Config.RGB_565)
                        .memoryPolicy(MemoryPolicy.NO_CACHE, MemoryPolicy.NO_STORE)
                        .networkPolicy(NetworkPolicy.NO_CACHE).
                        into(MxuamengMusic); // xuameng内容空显示banner
                    mHandler.postDelayed(this, 15000);
                    return;
                } else if(!ApiConfig.get().wallpaper.isEmpty()) {
                    String Url = ApiConfig.get().wallpaper;
                    Picasso.get().load(Url)
                        //.placeholder(R.drawable.xumusic)   //xuameng默认的站位图
                        .noPlaceholder() //不使用站位图，效果不好
                        .resize(1920, 1080)
                        //.centerCrop()
                        //.error(R.drawable.xumusic)
                        .config(Bitmap.Config.RGB_565)
                        .memoryPolicy(MemoryPolicy.NO_CACHE, MemoryPolicy.NO_STORE)
                        .networkPolicy(NetworkPolicy.NO_CACHE)
                        .into(MxuamengMusic); // xuameng内容空显示banner
                    mHandler.postDelayed(this, 15000);
                    return;
                }
                String Url = "https://api.miaomc.cn/image/get";
                Picasso.get().load(Url)
                    //.placeholder(R.drawable.xumusic)   //xuameng默认的站位图
                    .noPlaceholder() //不使用站位图，效果不好
                    .resize(1920, 1080)
                    //.centerCrop()
                    //.error(R.drawable.xumusic)
                    .config(Bitmap.Config.RGB_565)
                    .memoryPolicy(MemoryPolicy.NO_CACHE, MemoryPolicy.NO_STORE)
                    .networkPolicy(NetworkPolicy.NO_CACHE)
                    .into(MxuamengMusic); // xuameng内容空显示banner
            }
            mHandler.postDelayed(this, 15000);
        }
    };
    private void showPasswordDialog(int groupIndex, int liveChannelIndex) {
        if(tvLeftChannelListLayout.getVisibility() == View.VISIBLE) {
            mHideChannelListRunXu(); //xuameng隐藏频道菜单
        }
        int groupIndexXu = liveChannelGroupAdapter.getSelectedGroupIndex(); //xuameng频道有密码先清空频道列表防止点击空指针
        liveChannelItemAdapter.setNewData(getLiveChannels(groupIndexXu)); //xuameng频道有密码先清空频道列表防止点击空指针
        LivePasswordDialog dialog = new LivePasswordDialog(this);
        dialog.setOnListener(new LivePasswordDialog.OnListener() {
            @Override
            public void onChange(String password) {
                if(password.equals(liveChannelGroupList.get(groupIndex).getGroupPassword())) {
                    channelGroupPasswordConfirmed.add(groupIndex);
                    loadChannelGroupDataAndPlay(groupIndex, liveChannelIndex);
                    App.showToastShort(mContext, "密码验证通过！已显示密码频道列表！");
                } else {
                    showPasswordDialog(groupIndex, liveChannelIndex); //xuameng 密码错误重新弹出密码输入窗口
                    App.showToastShort(mContext, "密码错误！请重新输入！");
                }
            }
            @Override
            public void onCancel() {
                if(tvLeftChannelListLayout.getVisibility() == View.VISIBLE) {
                    int groupIndex = liveChannelGroupAdapter.getSelectedGroupIndex();
                    liveChannelItemAdapter.setNewData(getLiveChannels(groupIndex));
                }
            }
        });
        dialog.show();
    }
    private void loadChannelGroupDataAndPlay(int groupIndex, int liveChannelIndex) {
        liveChannelItemAdapter.setNewData(getLiveChannels(groupIndex));
        if(groupIndex == currentChannelGroupIndex) {
            if(currentLiveChannelIndex > -1) mLiveChannelView.scrollToPosition(currentLiveChannelIndex);
            liveChannelItemAdapter.setSelectedChannelIndex(currentLiveChannelIndex);
        } else {
            mLiveChannelView.scrollToPosition(0);
            liveChannelItemAdapter.setSelectedChannelIndex(-1);
        }
        if(liveChannelIndex > -1) {
            clickLiveChannel(liveChannelIndex);
            mChannelGroupView.scrollToPosition(groupIndex);
            mLiveChannelView.scrollToPosition(liveChannelIndex);
            playChannel(groupIndex, liveChannelIndex, false);
        }
    }

    private boolean isNeedInputPassword(int groupIndex) {
        // xuameng 添加边界检查，防止 ArrayIndexOutOfBoundsException
        if (groupIndex < 0 || groupIndex >= liveChannelGroupList.size()) {
            return false;
        }
        return !liveChannelGroupList.get(groupIndex).getGroupPassword().isEmpty() && !isPasswordConfirmed(groupIndex);
    }

    private boolean isPasswordConfirmed(int groupIndex) {
        for(Integer confirmedNum: channelGroupPasswordConfirmed) {
            if(confirmedNum == groupIndex) return true;
        }
        return false;
    }
    private ArrayList < LiveChannelItem > getLiveChannels(int groupIndex) {
        if(!isNeedInputPassword(groupIndex)) {
            return liveChannelGroupList.get(groupIndex).getLiveChannels();
        } else {
            return new ArrayList < > ();
        }
    }

    private ArrayList < LiveChannelItem > getLiveChannelsXu(int groupIndex) {   //xuameng数字选台时用跳过密码频道验证
        return liveChannelGroupList.get(groupIndex).getLiveChannels();
    }

    private Integer[] getNextChannel(int direction) {
        int channelGroupIndex = currentChannelGroupIndex;
        int liveChannelIndex = currentLiveChannelIndex;
        boolean hasValidChannel = false;
    
        // 添加循环计数器，防止无限循环
        int maxLoopCount = liveChannelGroupList.size() * 2; // 最多循环两轮
        int loopCount = 0;
    
        //跨选分组模式下跳过加密频道分组（遥控器上下键换台/超时换源）
        if(direction > 0) {
            liveChannelIndex++;
            if(liveChannelIndex >= getLiveChannels(channelGroupIndex).size()) {
                liveChannelIndex = 0;
                if(Hawk.get(HawkConfig.LIVE_CROSS_GROUP, false)) {
                    do {
                        channelGroupIndex++;
                        if(channelGroupIndex >= liveChannelGroupList.size()) channelGroupIndex = 0;
                        loopCount++;
                    
                        // 添加退出条件：避免无限循环
                        if (loopCount >= maxLoopCount) {
                            // 找不到有效频道，返回当前频道
                            return new Integer[]{currentChannelGroupIndex, currentLiveChannelIndex};
                        }
                    
                        // 检查找到的频道组是否有有效频道（非占位项）
                        ArrayList<LiveChannelItem> channels = getLiveChannels(channelGroupIndex);   //xuameng isNeedInputPassword(channelGroupIndex)  目的是跨选分类，如果密码频道组密码验证以通过了即使有密码也可以跨选了是的BUG
                        if (channels != null && !channels.isEmpty()) {
                            for (LiveChannelItem channel : channels) {
                                if (channel.getChannelIndex() != -1) {
                                    hasValidChannel = true;
                                    break;
                                }
                            }
                        }
                    
                    } while(channelGroupIndex == 0 || 
                           !liveChannelGroupList.get(channelGroupIndex).getGroupPassword().isEmpty() && 
                           isNeedInputPassword(channelGroupIndex) || 
                           channelGroupIndex == currentChannelGroupIndex ||
                           !hasValidChannel); // 修改：检查是否有有效频道
                }
            }
        } else {
            liveChannelIndex--;
            if(liveChannelIndex < 0) {
                if(Hawk.get(HawkConfig.LIVE_CROSS_GROUP, false)) {
                    do {
                        channelGroupIndex--;
                        if(channelGroupIndex < 0) channelGroupIndex = liveChannelGroupList.size() - 1;
                        loopCount++;
                    
                        // 添加退出条件：避免无限循环
                        if (loopCount >= maxLoopCount) {
                            // 找不到有效频道，返回当前频道
                            return new Integer[]{currentChannelGroupIndex, currentLiveChannelIndex};
                        }
                    
                        // 检查找到的频道组是否有有效频道（非占位项）
                        ArrayList<LiveChannelItem> channels = getLiveChannels(channelGroupIndex);    //xuameng isNeedInputPassword(channelGroupIndex)  目的是跨选分类，如果密码频道组密码验证以通过了即使有密码也可以跨选了是的BUG
                        if (channels != null && !channels.isEmpty()) {
                            for (LiveChannelItem channel : channels) {
                                if (channel.getChannelIndex() != -1) {
                                    hasValidChannel = true;
                                    break;
                                }
                            }
                        }
                    
                    } while(channelGroupIndex == 0 || 
                           !liveChannelGroupList.get(channelGroupIndex).getGroupPassword().isEmpty() && 
                           isNeedInputPassword(channelGroupIndex) || 
                           channelGroupIndex == currentChannelGroupIndex ||
                           !hasValidChannel); // 修改：检查是否有有效频道
                }
                liveChannelIndex = getLiveChannels(channelGroupIndex).size() - 1;
            }
        }
    
        // 最终检查：如果目标频道是占位项，返回当前频道
        ArrayList<LiveChannelItem> targetChannels = getLiveChannels(channelGroupIndex);
        if (targetChannels.isEmpty() || 
            (liveChannelIndex < targetChannels.size() && 
             targetChannels.get(liveChannelIndex).getChannelIndex() == -1)) {
            return new Integer[]{currentChannelGroupIndex, currentLiveChannelIndex};
        }
    
        Integer[] groupChannelIndex = new Integer[2];
        groupChannelIndex[0] = channelGroupIndex;
        groupChannelIndex[1] = liveChannelIndex;
        return groupChannelIndex;
    }

    private int getFirstNoPasswordChannelGroup() {
        for(LiveChannelGroup liveChannelGroup: liveChannelGroupList) {
            if(liveChannelGroup.getGroupPassword().isEmpty()) return liveChannelGroup.getGroupIndex();
        }
        return -1;
    }
    private boolean isCurrentLiveChannelValid() {  //xuameng   currentLiveChannelIndex = -1  就是没选频道
        if(currentLiveChannelItem == null || currentLiveChannelIndex == -1) {
           App.showToastShort(mContext, "聚汇直播提示您：请先选择频道！");
           return false;
        }
        return true;
    }
    private boolean isCurrentLiveChannelValidXu() {  //xuameng   currentLiveChannelIndex = -1  就是没选频道
        if(currentLiveChannelItem == null || currentLiveChannelIndex == -1) {
            return false;
        }
        return true;
    }
    //计算两个时间相差的秒数
    public static long getTime(String startTime, String endTime) {
        SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        long eTime = 0;
        try {
            eTime = df.parse(endTime).getTime();
        } catch (ParseException e) {
            e.printStackTrace();
        }
        long sTime = 0;
        try {
            sTime = df.parse(startTime).getTime();
        } catch (ParseException e) {
            e.printStackTrace();
        }
        long diff = (eTime - sTime) / 1000;
        return diff;
    }
    private String durationToString(int duration) {   //xuameng时间转换
        if (duration < 0) {
            duration = 0;
        }
        String result = "";
        int dur = duration / 1000;
        int hour = dur / 3600;
        int min = (dur / 60) % 60;
        int sec = dur % 60;
        if(hour > 0) {
            if(min > 9) {
                if(sec > 9) {
                    result = hour + ":" + min + ":" + sec;
                } else {
                    result = hour + ":" + min + ":0" + sec;
                }
            } else {
                if(sec > 9) {
                    result = hour + ":" + "0" + min + ":" + sec;
                } else {
                    result = hour + ":" + "0" + min + ":0" + sec;
                }
            }
        } else {
            if(min > 9) {
                if(sec > 9) {
                    result = min + ":" + sec;
                } else {
                    result = min + ":0" + sec;
                }
            } else {
                if(sec > 9) {
                    result = "0" + min + ":" + sec;
                } else {
                    result = "0" + min + ":0" + sec;
                }
            }
        }
        return result;
    }
    public void showProgressBars(boolean show) { //显示回看菜单
        //        sBar.requestFocus();                            //xuameng回看菜单默认焦点为播放
        if(show) {
            ll_right_top_loading.setVisibility(View.GONE); //xuameng右上菜单隐藏
            view_line_XU.setVisibility(View.INVISIBLE); //xuamengEPG中的横线
            mHideChannelListRun(); //xuameng显示EPG就隐藏左右菜单
            mHideSettingLayoutRun(); //xuameng显示EPG就隐藏左右菜单
            backcontroller.setVisibility(View.VISIBLE); //xuameng显示回看下方菜单
            showTimeXu(); //xuameng系统显示时间
            showNetSpeedXu(); //XUAMENG显示右下网速
        //    iv_playpause.requestFocus();     //xuameng默认焦点
            Mtv_left_top_xu.setVisibility(View.VISIBLE); //xuameng显示回看上图标
            ll_epg.setVisibility(View.VISIBLE); //xuameng下面EPG菜单显示
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                   if(!iv_playpause.hasFocus()){
                      iv_playpause.requestFocus();
                   }
                }
            }, 100);
        } else {
            backcontroller.setVisibility(View.GONE);   //xuameng显示回看下方菜单
            Mtv_left_top_xu.setVisibility(View.GONE);  //xuameng显示回看上图标
            iv_Play_Xu.setVisibility(View.GONE); //回看暂停图标
            mHideChannelListRun(); //xuameng显示EPG就隐藏左右菜单
            mHideSettingLayoutRun(); //xuameng显示EPG就隐藏左右菜单
            if(!tip_epg1.getText().equals("暂无当前节目单，聚汇直播欢迎您的观看！")) {
                ll_epg.setVisibility(View.VISIBLE); //xuameng下面EPG菜单显示
                ll_right_top_loading.setVisibility(View.VISIBLE); //xuameng右上菜单显示
                view_line_XU.setVisibility(View.VISIBLE); //xuamengEPG中的横线
                showTimeXu(); //xuameng系统显示时间
                showNetSpeedXu(); //XUAMENG显示右下网速
            }
        }
        iv_playpause.setOnClickListener(new View.OnClickListener() { //xuameng回看播放按钮监听
            @Override
            public void onClick(View arg0) {
                if(mVideoView == null) return;
                HideBottomEpgTimer();  //隐藏底部菜单到计时
                if(mVideoView.isPlaying()) {
                    mVideoView.pause();
                    iv_Play_Xu.setVisibility(View.VISIBLE); //回看暂停图标
                    iv_playpause.setText("播放"); 
                } else {
                    HideBottomEpg();  //隐藏底部菜单
                    mVideoView.start();
                    iv_Play_Xu.setVisibility(View.GONE); //回看暂停图标
                    iv_playpause.setText("暂停");
                }
            }
        });
        sBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { //xuameng升级手机进程条
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                if(mVideoView == null) return;
                long duration = safeTimeMs(mVideoView.getDuration());
                if(duration <= 0) return;
                long newPosition = (duration * seekBar.getProgress()) / sBar.getMax(); //xuameng停止触碰获取进度条进度
                mVideoView.seekTo(newPosition); //xuameng当前进度播放
                isKUAIJIN = false;  //xuameng快进判断
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                if(mVideoView == null) return;
                int duration = safeTimeMs(mVideoView.getDuration());
                if(duration <= 0) return;
                isKUAIJIN = true;  //xuameng快进判断
            }
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromuser) {
                if(mVideoView == null) return;
                if(!fromuser) {
                    return;
                }
                if(fromuser) {
                    long duration = safeTimeMs(mVideoView.getDuration());
                    if(duration <= 0) return;
                    long newPosition = (duration * progress) / sBar.getMax(); //xuameng触碰进度变化获取
                    if(tv_currentpos != null) {
                        tv_currentpos.setText(durationToString(safeTimeMs(newPosition))); //xuameng文字显示进度
                    }
                    HideBottomEpgTimer();  //隐藏底部菜单到计时
                }
            }
        });
        sBar.setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View arg0, int keycode, KeyEvent event) {
                if(event.getAction() == KeyEvent.ACTION_DOWN) {
                    int keyCode = event.getKeyCode();
                    int action = event.getAction();
                    if(keycode == KeyEvent.KEYCODE_DPAD_CENTER || keycode == KeyEvent.KEYCODE_ENTER) {
                        if(mVideoView == null) return true;
                        HideBottomEpgTimer();  //隐藏底部菜单到计时
                        if(mVideoView.isPlaying()) {
                            mVideoView.pause();
                            iv_Play_Xu.setVisibility(View.VISIBLE); //回看暂停图标
                            iv_playpause.setText("播放"); 
                        } else {
                            HideBottomEpg();  //隐藏底部菜单
                            mVideoView.start();
                            iv_Play_Xu.setVisibility(View.GONE); //回看暂停图标
                            iv_playpause.setText("暂停"); 
                        }
                    }
                    if(keyCode == KeyEvent.KEYCODE_DPAD_RIGHT || keyCode == KeyEvent.KEYCODE_DPAD_LEFT) {
                        if(mVideoView == null) return true;
                        HideBottomEpgTimer();  //隐藏底部菜单到计时
                        tvSlideStart(keyCode == KeyEvent.KEYCODE_DPAD_RIGHT ? 1 : -1);
                        return true;
                    }
                }
                if(event.getAction() == KeyEvent.ACTION_UP) {
                    int keyCode = event.getKeyCode();
                    int action = event.getAction();
                    if(keyCode == KeyEvent.KEYCODE_DPAD_RIGHT || keyCode == KeyEvent.KEYCODE_DPAD_LEFT) {
                        tvSlideStop(); //xuameng修复SEEKBAR快进重新播放问题
                        return true;
                    }
                }
                return false;
            }
        });
        HideBottomEpgTimer();  //隐藏底部菜单到计时
        if(mVideoView == null) return;
        if(mVideoView.isPlaying()) {
            iv_Play_Xu.setVisibility(View.GONE); //回看暂停图标
        }
    }
    private boolean simSlideStart = false;
    private int simSeekPosition = 0;   //XUAMENG调整播放进度
    private int simSlideOffset = 0;   //xuameng快进步长
    public void tvSlideStop() {
        if(!simSlideStart || mVideoView == null) return;
        if(isSEEKBAR) {  //xuameng 焦点进入SEEKBAR判断
            mVideoView.seekTo(simSeekPosition);
        }
        //        if(!mVideoView.isPlaying())
        //xuameng快进暂停就暂停测试    mVideoView.start();  如果想暂停时快进自动播放取消注销
        //        simSeekPosition = 0;    //XUAMENG重要重置进度
        isKUAIJIN = false;  //xuameng快进判断
        simSlideStart = false;
        simSlideOffset = 0; //快进步数
        mSpeedTimeUp = 0; //xuameng按住按键开始计时
    }

    public void tvSlideStart(int dir) {
        int duration = safeTimeMs(mVideoView.getDuration());
        if(duration <= 0) return;
        isSEEKBAR = true;   //xuameng 焦点进入SEEKBAR判断
        isKUAIJIN = true;
        if(!simSlideStart) {
            simSlideStart = true;
        }
        // 每次10秒
        if(mSpeedTimeUp == 0) {
            mSpeedTimeUp = System.currentTimeMillis();
        }
        if(System.currentTimeMillis() - mSpeedTimeUp < 3000) { //xuameng快进越来越快
            simSlideOffset += (10000 * dir);
        }
        if(System.currentTimeMillis() - mSpeedTimeUp > 3000 && System.currentTimeMillis() - mSpeedTimeUp < 6000) {
            simSlideOffset += (30000 * dir);
        }
        if(System.currentTimeMillis() - mSpeedTimeUp > 6000 && System.currentTimeMillis() - mSpeedTimeUp < 9000) {
            simSlideOffset += (60000 * dir);
        }
        if(System.currentTimeMillis() - mSpeedTimeUp > 9000) {
            simSlideOffset += (120000 * dir);
        }
        int currentPosition = safeTimeMs(mVideoView.getCurrentPosition());
        int position = simSlideOffset + currentPosition;
        if(position > duration) position = duration;
        if(position < 0) position = 0;
        simSeekPosition = position;
        sBar.setProgress(simSeekPosition);
        tv_currentpos.setText(durationToString(simSeekPosition));
    }

    private void setDefaultLiveChannelList() {      //xuameng 加载失败默认频道列表
        liveChannelGroupList.clear();
    
        // 1. xuameng先添加收藏组（即使为空）
        LiveChannelGroup favoriteGroup = LiveChannelItem.createFavoriteChannelGroup();
        favoriteGroup.setGroupIndex(0); // 收藏组索引为0
        liveChannelGroupList.add(favoriteGroup);
    
        // 2. xuameng创建默认直播分组（索引从1开始）
        LiveChannelGroup defaultGroup = new LiveChannelGroup();
        defaultGroup.setGroupIndex(1); // xuameng改为1，避免与收藏组冲突
        defaultGroup.setGroupName("聚汇直播");
        defaultGroup.setGroupPassword("");
    
        LiveChannelItem defaultChannel = new LiveChannelItem();
        defaultChannel.setChannelName("暂无频道");
        defaultChannel.setChannelIndex(0);
        defaultChannel.setChannelNum(1);
    
        ArrayList<String> defaultSourceNames = new ArrayList<>();
        ArrayList<String> defaultSourceUrls = new ArrayList<>();
        defaultSourceNames.add("默认源1");
        defaultSourceUrls.add("http://default.play.url/stream");
        defaultChannel.setChannelSourceNames(defaultSourceNames);
        defaultChannel.setChannelUrls(defaultSourceUrls);
    
        ArrayList<LiveChannelItem> channels = new ArrayList<>();
        channels.add(defaultChannel);
        defaultGroup.setLiveChannels(channels);
    
        // 3. xuameng添加默认分组到列表
        liveChannelGroupList.add(defaultGroup); 
        showSuccess();
        initLiveState();
    }

    private void initLiveObj(){   //xuameng 直播配置里有没有logo配置
        int position=Hawk.get(HawkConfig.LIVE_GROUP_INDEX, 0);
        JsonArray live_groups=Hawk.get(HawkConfig.LIVE_GROUP_LIST,new JsonArray());
        if (live_groups == null || live_groups.size() == 0 || position < 0 || position >= live_groups.size()) {
            return;
        }
        JsonObject livesOBJ = live_groups.get(position).getAsJsonObject();
        if(livesOBJ.has("logo")){
            logoUrl = livesOBJ.get("logo").getAsString();    //xuameng 直播配置里有没有logo配置
        }else{
            logoUrl = null; 
        }
    }

    public void HideBottomEpg() {  //隐藏底部菜单
       ll_epg.setVisibility(View.GONE); //xuameng下面EPG菜单隐藏
       ll_right_top_loading.setVisibility(View.GONE); //xuameng直播左上图标隐藏
       backcontroller.setVisibility(View.GONE);  //xuameng 隐藏进度条
       hideTimeXu(); //xuameng隐藏系统时间
       hideNetSpeedXu(); //XUAMENG隐藏右下网速
       view_line_XU.setVisibility(View.INVISIBLE); //xuamengEPG中的横线
       if(countDownTimer != null) {
          countDownTimer.cancel();
       }
    }

    public void HideBottomEpgTimer() {    //隐藏底部菜单到计时
        if(countDownTimer != null) {
           countDownTimer.cancel();
        }
        countDownTimer = new CountDownTimer(10000, 1000) { //底部epg隐藏时间设定
            public void onTick(long j) {}
            public void onFinish() {
                HideBottomEpg(); 
            }
        };
        countDownTimer.start();
    }

    private void cancelxToast() {   //xuameng清除toast
        if (xToast != null) {
            xToast.cancel();
            xToast = null;
        }
    }

    private void initVisualizer() {   //xuameng播放音乐柱状图
        releaseVisualizer();  // 确保先释放已有实例
        // 基础检查
        if (this == null || isFinishing() || isDestroyed()) {
            Log.w(TAG, "Activity context unavailable");
            return;
        }

        int sessionId = mVideoView != null ? mVideoView.getAudioSessionId() : 0;
        if (sessionId <= 0) {
            Log.w(TAG, "Invalid audio session ID");
            return;
        }
        try {
        // 统一创建Visualizer实例（仅一次）
            mVisualizer = new Visualizer(sessionId);
            // 智能采样率设置
            int targetRate = Visualizer.getMaxCaptureRate() / 2;
            // 设置数据捕获监听器
            mVisualizer.setDataCaptureListener(
                new Visualizer.OnDataCaptureListener() {
                    @Override
                    public void onWaveFormDataCapture(Visualizer viz, byte[] bytes, int rate) {
                    // 可选波形数据捕获
                    }
                    @Override
                    public void onFftDataCapture(Visualizer visualizer, byte[] fftData, int samplingRate) {
                        if (fftData == null || customVisualizer == null) return;
                         // 1. 计算当前音量级别（0-1范围）
                        float volumeLevel = calculateVolumeLevel(LivePlayActivity.this);
                        Runnable updateTask = () -> {
                            try {
                                if (customVisualizer != null) {
                                    //xuameng暂停时隐藏音柱
                                    if (!mVideoView.isPlaying()) {
                                        customVisualizer.reset();
                                        return;
                                    }
                                    customVisualizer.updateVisualizer(fftData, volumeLevel);
                                }
                            } catch (Exception e) {
                                Log.e(TAG, "Visualizer update error", e);
                            }
                        };
                        if (Looper.myLooper() == Looper.getMainLooper()) {
                            updateTask.run();
                        } else {
                            new Handler(Looper.getMainLooper()).post(updateTask);
                        }
                    }
                },
                targetRate,
                false,  // 不捕获波形数据
                true    // 捕获FFT数据
            );
            mVisualizer.setEnabled(true);
        } catch (IllegalStateException e) {
            Log.e(TAG, "Visualizer state error", e);
            releaseVisualizer();
        } catch (UnsupportedOperationException e) {
            Log.e(TAG, "Device doesn't support Visualizer", e);
            releaseVisualizer();
        } catch (Exception e) {
            Log.e(TAG, "Visualizer init failed", e);
            releaseVisualizer();
        }
    }

    private synchronized void releaseVisualizer() {   //xuameng播放音乐柱状图
        try {
            if (mVisualizer != null) {
                mVisualizer.setEnabled(false);
                mVisualizer.release();
                mVisualizer = null;
                Log.d(TAG, "Visualizer released successfully");
            }
            if (customVisualizer != null) {
                customVisualizer.release();
            }
            if(customVisualizer.getVisibility() == View.VISIBLE) { //xuameng播放音乐柱状图
                customVisualizer.setVisibility(View.GONE);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error releasing visualizer", e);
        }
    }

    public static float calculateVolumeLevel(Context context) {  //系统音量监控
        AudioManager audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        int currentVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
        int maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
        
        // 计算0-1范围的百分比
        float volumePercent = (float) currentVolume / maxVolume;
        
        // 保留两位小数
        return (float) Math.round(volumePercent * 100) / 100.0f;
    }

    /**
     * xuameng确保 EPG 列表一定滚动的核心方法
     * 参考 DetailActivity.java 中的 customSeriesScrollPos 实现
     */
    private Runnable delayedScrollTask;

    private void customEpgScrollPos(int targetPos) {    // xuameng使用优化后的滚动方法
        // 取消之前的延迟任务（如果存在）
        if (delayedScrollTask != null) {
            mRightEpgList.removeCallbacks(delayedScrollTask);
            delayedScrollTask = null;
        }
    
        if (mRightEpgList != null) {
            mRightEpgList.stopScroll();
        }
    
        // 新增：检查滚动状态，如果正在滚动则延迟执行
        if (mRightEpgList.isComputingLayout() || mRightEpgList.isScrolling()) {
            // 如果正在滚动，则延迟100ms后重试
            delayedScrollTask = new Runnable() {
                @Override
                public void run() {
                    customEpgScrollPos(targetPos);
                }
            };
            mRightEpgList.postDelayed(delayedScrollTask, 20);
            return;
        }
    
        // 如果 LayoutManager 为空，延迟重试
        if (mRightEpgListLayoutMgr == null || mRightEpgList == null) {
            delayedScrollTask = new Runnable() {
                @Override
                public void run() {
                    customEpgScrollPos(targetPos);
                }
            };
            mRightEpgList.postDelayed(delayedScrollTask, 20);
            return;
        }
    
        // 正常执行滚动逻辑
        // 先快速滚动到目标位置附近（留出5个item的缓冲）
        mRightEpgListLayoutMgr.scrollToPositionWithOffset(targetPos > 5 ? targetPos - 5 : 0, 0);    //xuameng 数越小越近
    
        // 延迟执行平滑滚动到精确位置
        delayedScrollTask = new Runnable() {
            @Override
            public void run() {
                if (mRightEpgListLayoutMgr != null && smoothScrollerEpg != null) {
                    smoothScrollerEpg.setTargetPosition(targetPos);
                    mRightEpgListLayoutMgr.startSmoothScroll(smoothScrollerEpg);
                    mRightEpgList.smoothScrollToPosition(targetPos);
                }
            }
        };
        mRightEpgList.postDelayed(delayedScrollTask, 50);
    }

    private void cleanupAllTimers() {   // xuameng清理所有 CountDownTimer 实例
        CountDownTimer[] timers = {
            countDownTimer, countDownTimer5, countDownTimer6, countDownTimer7,
            countDownTimer8, countDownTimer10, countDownTimer20, countDownTimer21,
            countDownTimer22
        };
    
        for (CountDownTimer timer : timers) {
            if (timer != null) {
                timer.cancel();
            }
        }
    
        // 置空所有引用
        countDownTimer = null;
        countDownTimer5 = null;
        countDownTimer6 = null;
        countDownTimer7 = null;
        countDownTimer8 = null;
        countDownTimer10 = null;
        countDownTimer20 = null;
        countDownTimer21 = null;
        countDownTimer22 = null;
    }

    /**xuameng
     * 刷新收藏频道组 - 修复当前播放频道状态管理
     */
    private void refreshFavoriteChannelGroup() {
        // 查找收藏组的索引
        int favoriteGroupIndex = -1;
        for (int i = 0; i < liveChannelGroupList.size(); i++) {
            if ("我的收藏".equals(liveChannelGroupList.get(i).getGroupName())) {
                favoriteGroupIndex = i;
                break;
            }
        }
    
        if (favoriteGroupIndex != -1) {
            // 重新创建收藏组
            LiveChannelGroup newFavoriteGroup = LiveChannelItem.createFavoriteChannelGroup();
            newFavoriteGroup.setGroupIndex(favoriteGroupIndex);
            liveChannelGroupList.set(favoriteGroupIndex, newFavoriteGroup);
        
            // 刷新适配器数据
            liveChannelGroupAdapter.setNewData(liveChannelGroupList);
        
            // 如果当前选中的是收藏组，需要处理焦点逻辑
            int selectedGroupIndex = liveChannelGroupAdapter.getSelectedGroupIndex();
            if (selectedGroupIndex == favoriteGroupIndex && liveChannelItemAdapter != null) {

                //xuameng判断收藏组如果只有占位符 暂无收藏 就清空右侧EPG列表
                if (isFavoriteGroupOnlyHasPlaceholder(favoriteGroupIndex)){
	                // 清空右侧EPG列表
                    if (epgListAdapter != null) {
                        epgListAdapter.setNewData(new ArrayList<Epginfo>());
                    }
                }
            
                // 保存当前播放频道信息（如果当前就在收藏组中播放）
                String currentChannelName = null;
                if (currentChannelGroupIndex == favoriteGroupIndex && currentLiveChannelItem != null) {
                    currentChannelName = currentLiveChannelItem.getChannelName();
                }
            
                // 获取收藏组的新频道列表
                ArrayList<LiveChannelItem> favoriteChannels = getLiveChannels(favoriteGroupIndex);
                // 更新频道列表
                liveChannelItemAdapter.setNewData(favoriteChannels);
            
                // ========== 修复：恢复当前播放频道的选中状态 ==========
                if (currentChannelName != null && currentChannelGroupIndex == favoriteGroupIndex) {
                    int targetChannelIndex = -1;
                
                    // 在新的频道列表中查找当前播放的频道
                    for (int i = 0; i < favoriteChannels.size(); i++) {
                        if (favoriteChannels.get(i).getChannelName().equals(currentChannelName)) {
                            targetChannelIndex = i;
                        break;
                        }
                    }
                
                    if (targetChannelIndex != -1) {
                        // 找到了当前播放的频道，先滚动到当前播放的频道
                        judgeScrollChannelIndex(targetChannelIndex);
                        // 找到了当前播放的频道，恢复其选中和高亮状态
                        judgeSelectedChannelIndex(targetChannelIndex);
                    
                        // 更新当前播放频道信息
                        currentLiveChannelIndex = targetChannelIndex;
                        currentLiveChannelItem = favoriteChannels.get(targetChannelIndex);
                        channel_Name = currentLiveChannelItem;                   
                    
                    } else {
                        // 没有找到当前播放的频道（可能被删除了），确保没有选中项
                        // 清除当前播放频道信息
                        // currentLiveChannelItem = null;
                        //channel_Name = null;
                        currentLiveChannelIndex = -1;
                        judgeSelectedChannelIndex(-1); 
                        if(mVideoView == null) return;
                        mVideoView.release();
                        if(divLoadEpgleft.getVisibility() == View.VISIBLE) {
                            divEpg.setVisibility(View.GONE);
                            divLoadEpgleft.setVisibility(View.GONE);
                            mChannelGroupView.setVisibility(View.VISIBLE);
                            divLoadEpg.setVisibility(View.VISIBLE);
                        }
                        App.showToastShort(mContext, "聚汇直播提示您：当前播放中的频道已被删除！请选择频道！");
                    }
                }else {
                    // 当前播放的频道不在收藏组中，不改变任何焦点状态
                    // 只需更新列表数据，不设置选中状态
                    judgeSelectedChannelIndex(-1); // 确保没有选中项
                    if(divLoadEpgleft.getVisibility() == View.VISIBLE) {
                        judgeFocusedChannelIndex();  //xuameng 滚动闪退
                    }
                }
                // ========== 修复结束 ==========
            }
        }
    }

    private boolean isFavoriteGroupOnlyHasPlaceholder(int favoriteGroupIndex) {     //xuameng判断收藏组是否只有 占位符 暂无收藏了
        ArrayList<LiveChannelItem> channels = getLiveChannels(favoriteGroupIndex);
        if (channels == null || channels.isEmpty()) {
            return true; // 视为无有效频道
        }
        for (LiveChannelItem channel : channels) {
            if (channel.getChannelIndex() != -1) {
                return false; // 发现有效频道
            }
        }
        return true; // 所有频道都是占位符 (channelIndex == -1)
    }


    /**xuameng
     * 切换频道的收藏状态
     */
    public void toggleFavoriteChannel(LiveChannelItem channel, int position) {
        JsonArray favoriteArray = Hawk.get(HawkConfig.LIVE_FAVORITE_CHANNELS, new JsonArray());
        JsonObject channelJson = LiveChannelItem.convertChannelToJson(channel);

        boolean found = false;
        int foundIndex = -1;
        for (int i = 0; i < favoriteArray.size(); i++) {
            JsonObject fav = favoriteArray.get(i).getAsJsonObject();
            if (LiveChannelItem.isSameChannel(fav, channelJson)) {
                found = true;
                foundIndex = i;
                break;
            }
        }

        if (found) {
            favoriteArray.remove(foundIndex);
            App.showToastShort(mContext, "已取消收藏：" + channel.getChannelName());
        } else {
            favoriteArray.add(channelJson);
            App.showToastShort(mContext, "已收藏：" + channel.getChannelName());
        }

        Hawk.put(HawkConfig.LIVE_FAVORITE_CHANNELS, favoriteArray);
    
        // 只需要更新当前项的UI
        if (liveChannelItemAdapter != null) {
            //调用updateFavoriteCache：更新缓存+局部刷新UI
            boolean isFavorited = !found; // 若未找到（添加收藏），则状态为true；否则为false
            liveChannelItemAdapter.updateFavoriteCache(channel, isFavorited, position);
        }
        // 通知 ApiConfig 重新构建收藏组
        ApiConfig.get().rebuildFavoriteGroup();
		// 刷新收藏频道组
        refreshFavoriteChannelGroup();
    }

    private void judgeSelectedChannelIndex(int targetChannelIndex) {     //xuameng 修复我的收藏滚动闪退   选择正在播放的频道
        // 检查 RecyclerView 是否处于安全状态
        if (mLiveChannelView.isComputingLayout() || mLiveChannelView.isScrolling()) {
            // 延迟执行，避免在布局计算或滚动过程中操作
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                @Override
                public void run() {
                    judgeSelectedChannelIndex(targetChannelIndex); 
                }
            }, 20);
            return;
        }
    
        if (liveChannelItemAdapter != null) {
            liveChannelItemAdapter.setSelectedChannelIndex(targetChannelIndex);
        }
    }

    private void judgeScrollChannelIndex(int targetChannelIndex) {     //xuameng 修复我的收藏滚动闪退   滚动到正在播放的频道
        // 检查 RecyclerView 是否处于安全状态
        if (mLiveChannelView.isComputingLayout() || mLiveChannelView.isScrolling()) {
            // 延迟执行，避免在布局计算或滚动过程中操作
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                @Override
                public void run() {
                    judgeScrollChannelIndex(targetChannelIndex); 
                }
            }, 20);
            return;
        }
    
        if (mLiveChannelView != null) {
            mLiveChannelView.scrollToPosition(targetChannelIndex);
        }
    }

    private void judgeFocusedChannelIndex() {     //xuameng 修复我的收藏滚动闪退   频道高亮
        // 检查 RecyclerView 是否处于安全状态
        if (mLiveChannelView.isComputingLayout() || mLiveChannelView.isScrolling()) {
            // 延迟执行，避免在布局计算或滚动过程中操作
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                @Override
                public void run() {
                    judgeFocusedChannelIndex(); 
                }
            }, 20);
            return;
        }
    
        // 只在安全状态下执行业务逻辑
        if (liveChannelItemAdapter != null) {
            liveChannelItemAdapter.setFocusedChannelIndex(-1);  //xuameng修复频道名称移走焦点变色问题
        }
    }
}
