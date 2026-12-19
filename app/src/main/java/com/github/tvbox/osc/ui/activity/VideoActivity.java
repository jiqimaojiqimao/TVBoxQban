package com.github.tvbox.osc.ui.activity;

import android.annotation.SuppressLint;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Build;
import android.text.Html;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.content.ClipboardManager;
import android.content.ClipData;

import android.view.animation.BounceInterpolator;   //xuameng动画
import android.graphics.PointF;
import android.util.DisplayMetrics;
import androidx.recyclerview.widget.LinearSmoothScroller;

import androidx.fragment.app.FragmentContainerView;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.github.tvbox.osc.R;
import com.github.tvbox.osc.api.ApiConfig;
import com.github.tvbox.osc.base.App;
import com.github.tvbox.osc.base.BaseActivity;
import com.github.tvbox.osc.bean.AbsXml;
import com.github.tvbox.osc.bean.Movie;
import com.github.tvbox.osc.bean.SourceBean;
import com.github.tvbox.osc.bean.VodInfo;
import com.github.tvbox.osc.cache.RoomDataManger;
import com.github.tvbox.osc.event.RefreshEvent;
import com.github.tvbox.osc.picasso.RoundTransformation;
import com.github.tvbox.osc.ui.adapter.SeriesAdapter;
import com.github.tvbox.osc.ui.adapter.SeriesFlagAdapter;
import com.github.tvbox.osc.ui.dialog.QuickSearchDialog;
import com.github.tvbox.osc.ui.fragment.PlayFragment;
import com.github.tvbox.osc.util.DefaultConfig;
import com.github.tvbox.osc.util.FastClickCheckUtil;
import com.github.tvbox.osc.util.HawkConfig;
import com.github.tvbox.osc.util.LOG;
import com.github.tvbox.osc.util.MD5;
import com.github.tvbox.osc.util.SearchHelper;
import com.github.tvbox.osc.util.SubtitleHelper;
import com.github.tvbox.osc.ui.dialog.DescDialog;     //xuameng 内容简介
import com.github.tvbox.osc.ui.dialog.PushDialog;    //xuameng远程推送
import com.github.tvbox.osc.viewmodel.SourceViewModel;

import com.github.tvbox.osc.cache.VodRecordSummary;
import com.github.tvbox.osc.data.AppDataManager;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.lzy.okgo.OkGo;
import com.lzy.okgo.callback.AbsCallback;
import com.lzy.okgo.model.Response;
import com.orhanobut.hawk.Hawk;
import com.owen.tvrecyclerview.widget.TvRecyclerView;
import com.owen.tvrecyclerview.widget.V7GridLayoutManager;
import com.owen.tvrecyclerview.widget.V7LinearLayoutManager;
import com.squareup.picasso.Picasso;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.json.JSONObject;

import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import me.jessyan.autosize.utils.AutoSizeUtils;

import android.graphics.Paint;
import android.text.TextPaint;
import androidx.annotation.NonNull;
import android.graphics.Typeface;
import androidx.recyclerview.widget.RecyclerView;
import com.github.tvbox.osc.util.ImgUtilDetail;   //xuameng base64图片
/**
 * @author xuameng
 * @date :2025/06/01 配置中心判断  推送判断
 * @description:
 */

public class VideoActivity extends BaseActivity {
    private static final String STATE_FULL_WINDOWS = "detail_full_windows";
    private LinearLayout llLayout;
    private FragmentContainerView llPlayerFragmentContainer;
    private View llPlayerFragmentContainerBlock;
    private View llPlayerPlace;
    private PlayFragment playFragment = null;
    private ImageView ivThumb;
    private TextView tvName;
    private TextView tvYear;
    private TextView tvSite;
    private TextView tvArea;
    private TextView tvLang;
    private TextView tvType;
    private TextView tvActor;
    private TextView tvDirector;
    private TextView tvPlayUrl;
    private TextView tvDes;
    private TextView tvDesc;  //xuameng 内容简介
    private TextView tvPush;   //xuameng 远程推送
    private TextView tvPlay;
    private TextView tvSort;
    private TextView tvQuickSearch;
    private TextView tvCollect;
    private TvRecyclerView mGridViewFlag;    //选源
    private TvRecyclerView mGridView;            //选集
    private TvRecyclerView mSeriesGroupView;      //xuameng多集组
    private LinearLayout mEmptyPlayList;
    private SourceViewModel sourceViewModel;
    private Movie.Video mVideo;
    private VodInfo vodInfo;
    private SeriesFlagAdapter seriesFlagAdapter;
    private BaseQuickAdapter<String, BaseViewHolder> seriesGroupAdapter;
    private SeriesAdapter seriesAdapter;  //选集列表
    private LinearSmoothScroller smoothScroller;   //xuameng 滚动
    public String vodId;
    public String sourceKey;
    public String firstsourceKey;
    boolean seriesSelect = false;
    boolean isPushUrl = false;   //xuameng 判断推送内容
    boolean isShowConfig = false;  //xuameng 配置中心判断
    private View seriesFlagFocus = null;
    private String preFlag="";
    private String realUrl="";
    private V7GridLayoutManager mGridViewLayoutMgr = null;

    // xuameng 各处 postDelayed 递归重试的次数上限计数
    private static final int MAX_POST_RETRY = 50;  //重试的次数上限计数
    private int mPostRetryCount = 0;        // postDelayedWithRetry
    private int mScrollRetryCount = 0;      // customSeriesScrollPos
    private int mRefreshListRetryCount = 0; // safeRefreshList
    private int mSelectRetryCount = 0;      // safeSelectMGridView
    private int mSelectFlagRetryCount = 0;  // safeSelectMGridViewFlag

    private HashMap<String, String> mCheckSources = null;
    private final ArrayList<String> seriesGroupOptions = new ArrayList<>();
    private View currentSeriesGroupView;
    private int selectedSeriesGroupPosition;  //当前选中剧集所在分组
    private int GroupCount;
    private android.view.ViewTreeObserver.OnGlobalFocusChangeListener mGlobalFocusChangeListener;  //xuameng 焦点锁定期兜底
    private Handler mHandler = new Handler();  //xuameng 新增推送
    private volatile boolean isActivityDestroyed = false;  //xuameng判断页面是否已关闭
    boolean showPreview = Hawk.get(HawkConfig.SHOW_PREVIEW, true);  //xuameng true是显示小窗口,false是不显示小窗口

    @Override
    protected int getLayoutResID() {
        return R.layout.activity_detail;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        if (savedInstanceState != null) {
            fullWindows = savedInstanceState.getBoolean(STATE_FULL_WINDOWS, false);
        }
        super.onCreate(savedInstanceState);
    }

    @Override
    protected void init() {
        EventBus.getDefault().register(this);
        HawkConfig.saveHistory = false;  //xuameng判断存储历史记录
        initView();
        initViewModel();
        initData();
    }

    private void initView() {
        llLayout = findViewById(R.id.llLayout);
        llPlayerPlace = findViewById(R.id.previewPlayerPlace);
        llPlayerFragmentContainer = findViewById(R.id.previewPlayer);
        llPlayerFragmentContainerBlock = findViewById(R.id.previewPlayerBlock);
        ivThumb = findViewById(R.id.ivThumb);
        llPlayerPlace.setVisibility(showPreview ? View.VISIBLE : View.GONE);
        ivThumb.setVisibility(!showPreview ? View.VISIBLE : View.GONE);
        tvName = findViewById(R.id.tvName);
        tvYear = findViewById(R.id.tvYear);
        tvSite = findViewById(R.id.tvSite);
        tvArea = findViewById(R.id.tvArea);
        tvLang = findViewById(R.id.tvLang);
        tvType = findViewById(R.id.tvType);
        tvActor = findViewById(R.id.tvActor);
        tvDirector = findViewById(R.id.tvDirector);
        tvPlayUrl = findViewById(R.id.tvPlayUrl);
        tvDes = findViewById(R.id.tvDes);
        tvDesc = findViewById(R.id.tvDesc);  //xuameng 内容简介
        tvPush = findViewById(R.id.tvPush);   //xuameng 远程推送
        tvPlay = findViewById(R.id.tvPlay);
        tvSort = findViewById(R.id.tvSort);
        tvCollect = findViewById(R.id.tvCollect);
        tvQuickSearch = findViewById(R.id.tvQuickSearch);
        mEmptyPlayList = findViewById(R.id.mEmptyPlaylist);
        mGridView = findViewById(R.id.mGridView);
    //    mGridView.setHasFixedSize(true);  //xuameng固定大小用
        mGridView.setHasFixedSize(false);
        this.mGridViewLayoutMgr = new V7GridLayoutManager(this.mContext, 6);
        mGridView.setLayoutManager(this.mGridViewLayoutMgr);
//        mGridView.setLayoutManager(new V7LinearLayoutManager(this.mContext, 0, false));

        smoothScroller = new LinearSmoothScroller(mContext) {
             @Override
             protected float calculateSpeedPerPixel(DisplayMetrics displayMetrics) {
                 return 100f / displayMetrics.densityDpi;
             }
             @Override
             public PointF computeScrollVectorForPosition(int targetPosition) {
                 return mGridViewLayoutMgr.computeScrollVectorForPosition(targetPosition);
             }
         };

        seriesAdapter = new SeriesAdapter(this.mGridViewLayoutMgr);
        mGridView.setAdapter(seriesAdapter);
        mGridViewFlag = findViewById(R.id.mGridViewFlag);
        mGridViewFlag.setHasFixedSize(true);
        mGridViewFlag.setLayoutManager(new V7LinearLayoutManager(this.mContext, 0, false));
        seriesFlagAdapter = new SeriesFlagAdapter();
        mGridViewFlag.setAdapter(seriesFlagAdapter);
        preFlag = "";
        if (showPreview) {
            ensurePlayFragment();
            tvPlay.setText("全屏");
        }

        mSeriesGroupView = findViewById(R.id.mSeriesGroupView);
        mSeriesGroupView.setHasFixedSize(true);
        mSeriesGroupView.setLayoutManager(new V7LinearLayoutManager(this.mContext, 0, false));
        seriesGroupAdapter = new BaseQuickAdapter<String, BaseViewHolder>(R.layout.item_series_flag, seriesGroupOptions) {
            @Override
            protected void convert(BaseViewHolder helper, String item) {
                TextView tvSeries = helper.getView(R.id.tvSeriesFlag);
                tvSeries.setText(item);
                helper.getView(R.id.tvSeriesFlagSelect).setVisibility(helper.getLayoutPosition() == selectedSeriesGroupPosition ? View.VISIBLE : View.GONE);
        //        if (helper.getLayoutPosition() == getData().size() - 1) {   //xuameng 选集分组
        //            helper.itemView.setNextFocusRightId(R.id.tvPlay);
        //        }
                if (helper.getLayoutPosition() == getData().size() - 1) {
                    helper.itemView.setId(View.generateViewId());
                    helper.itemView.setNextFocusRightId(helper.itemView.getId()); 
                }else {
                    helper.itemView.setNextFocusRightId(View.NO_ID);   //xuameng不超出item
                }
                if(mGridViewFlag != null && mGridViewFlag.getVisibility() == View.VISIBLE) {
                    helper.itemView.setNextFocusUpId(R.id.mGridViewFlag);
                }else{
                    helper.itemView.setNextFocusUpId(R.id.tvPlay);
                }
                if(mGridView != null && mGridView.getVisibility() == View.VISIBLE) {
                    helper.itemView.setNextFocusDownId(R.id.mGridView);
                }else{
                    helper.itemView.setNextFocusDownId(R.id.tvPlay);
                }

            }
        };
        mSeriesGroupView.setAdapter(seriesGroupAdapter);

        //xuameng 记录节目源、节目组供焦点锁定期间临时屏蔽子项、解锁后还原
        mFlagDescendantFocusability = mGridViewFlag.getDescendantFocusability();
        mGroupDescendantFocusability = mSeriesGroupView.getDescendantFocusability();

        //禁用播放地址焦点
        tvPlayUrl.setFocusable(false);

        llPlayerFragmentContainerBlock.setOnClickListener(v -> {
            enterFullPreview();
        });

        tvSort.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("NotifyDataSetChanged")
            @Override
            public void onClick(View v) {
                FastClickCheckUtil.check(v);
                if (vodInfo != null && vodInfo.seriesMap.size() > 0) {
                    // xuameng检查当前选中的源是否是正在播放的源
                    if (vodInfo.currentPlayFlag != null && !vodInfo.playFlag.equals(vodInfo.currentPlayFlag)) {
                        // xuameng当前选中的源不是正在播放的源，禁止倒序操作
                        App.showToastShort(VideoActivity.this, "倒叙操作只可在当前正在播放的节目所在的列表中操作");
                        return;
                    }

                    vodInfo.reverseSort = !vodInfo.reverseSort;
                    if (vodInfo.reverseSort){    //XUAMENG读取记录后显示BUG
                        tvSort.setText("正序");
                    }else{
                        tvSort.setText("倒序");
                    }

                    vodInfo.reverse();
                    List<VodInfo.VodSeries> sortList = vodInfo.seriesMap.get(vodInfo.playFlag);
                    if (sortList != null) {
                        vodInfo.playIndex = (sortList.size() - 1) - vodInfo.playIndex;
                        if (vodInfo.playIndex < 0) vodInfo.playIndex = 0;
                        if (vodInfo.playIndex >= sortList.size()) vodInfo.playIndex = sortList.size() - 1;
                    }
			   
                    setSeriesGroupOptions();
                    seriesAdapter.notifyDataSetChanged();
                    isReverseXu();
                }
            }
        });

        bindBottomButtonFocus(tvSort);  //xuameng 图标放大动画

        ivThumb.setOnClickListener(new View.OnClickListener() {         //xuameng播放窗口点击图片播放视频
            @Override
            public void onClick(View v) {
                FastClickCheckUtil.check(v);
                jumpToPlay();
            }
        });
		
        tvPush.setOnClickListener(new View.OnClickListener() {  //xuameng播放窗口中的远程推送
            @Override
            public void onClick(View v) {
                FastClickCheckUtil.check(v);
                PushDialog pushDialog = new PushDialog(mContext);
                pushDialog.show();
            }
        });

        bindBottomButtonFocus(tvPush); //xuameng 图标放大动画

        tvPlay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FastClickCheckUtil.check(v);
                if (showPreview) {
                    enterFullPreview();
                } else {
                    jumpToPlay();
                }
            }
        });

        //xuameng : 长按播放滚动
        tvPlay.setOnLongClickListener(new View.OnLongClickListener() {       //xuameng长按播放滚动
            @Override
            public boolean onLongClick(View v) {
                FastClickCheckUtil.check(v);
                // 调用提取的方法
                holdFocusOnGrid();  //xuameng焦点锁定控制
                switchToPlayingSourceAndScroll();   //xuameng长按播放滚动
                App.showToastShort(VideoActivity.this, "已滚动到当前播放剧集！");
                return true;
            }
        });

        //xuameng长按推送复制播放地址
        tvPush.setOnLongClickListener(new View.OnLongClickListener() {  
            @Override
            public boolean onLongClick(View v) {
                FastClickCheckUtil.check(v);
                //获取剪切板管理器
                ClipboardManager cm = (ClipboardManager)getSystemService(mContext.CLIPBOARD_SERVICE);
                //设置内容到剪切板
                cm.setPrimaryClip(ClipData.newPlainText(null, tvPlayUrl.getText().toString().replace("播放地址：","")));
                App.showToastShort(VideoActivity.this, "播放地址已复制！");
                return true;
            }
        });

        bindBottomButtonFocus(tvPlay);  //xuameng 图标放大动画

        tvQuickSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FastClickCheckUtil.check(v);
                startQuickSearch();
                QuickSearchDialog quickSearchDialog = new QuickSearchDialog(VideoActivity.this);
                EventBus.getDefault().post(new RefreshEvent(RefreshEvent.TYPE_QUICK_SEARCH, quickSearchData));
                EventBus.getDefault().post(new RefreshEvent(RefreshEvent.TYPE_QUICK_SEARCH_WORD, quickSearchWord));
                quickSearchDialog.show();
                if (pauseRunnable != null && pauseRunnable.size() > 0) {
                    searchExecutorService = Executors.newFixedThreadPool(5);
                    for (Runnable runnable : pauseRunnable) {
                        searchExecutorService.execute(runnable);
                    }
                    pauseRunnable.clear();
                    pauseRunnable = null;
                }
                quickSearchDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
                    @Override
                    public void onDismiss(DialogInterface dialog) {
                        try {
                            if (searchExecutorService != null) {
                                pauseRunnable = searchExecutorService.shutdownNow();
                                searchExecutorService = null;
                            }
                        } catch (Throwable th) {
                            th.printStackTrace();
                        }
                    }
                });
            }
        });

        bindBottomButtonFocus(tvQuickSearch); //xuameng 图标放大动画

        tvCollect.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FastClickCheckUtil.check(v);
                String text = tvCollect.getText().toString();
                if ("☆收藏".equals(text)) {
                    RoomDataManger.insertVodCollect(sourceKey, vodInfo);
                    App.showToastShort(VideoActivity.this, "已加入收藏夹");
                    tvCollect.setText("★收藏");
                } else {
                    RoomDataManger.deleteVodCollect(sourceKey, vodInfo);
                    App.showToastShort(VideoActivity.this, "已移除收藏夹");
                    tvCollect.setText("☆收藏");
                }
            }
        });

        bindBottomButtonFocus(tvCollect);  //xuameng 图标放大动画

        tvPlayUrl.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FastClickCheckUtil.check(v);
                //获取剪切板管理器
                ClipboardManager cm = (ClipboardManager)getSystemService(mContext.CLIPBOARD_SERVICE);
                //设置内容到剪切板
                cm.setPrimaryClip(ClipData.newPlainText(null, tvPlayUrl.getText().toString().replace("播放地址：","")));
                App.showToastShort(VideoActivity.this, "播放地址已复制！");
            }
        });

        tvDesc.setOnClickListener(new View.OnClickListener() {      //xuameng内容简介
            @Override
            public void onClick(View v) {
                FastClickCheckUtil.check(v);
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (mVideo == null) return;
                        DescDialog dialog = new DescDialog(mContext);
                        //  dialog.setTip("内容简介");
                        dialog.setDescribe(removeHtmlTag(mVideo.des));
                        dialog.show();
                    }
                });
            }
        });

        bindBottomButtonFocus(tvDesc); //xuameng 图标放大动画

        tvDesc.setOnLongClickListener(new View.OnLongClickListener() {  //xuameng内容简介长按复制
            @Override
            public boolean onLongClick(View v) {
                FastClickCheckUtil.check(v);
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        FastClickCheckUtil.check(v);
                        if (mVideo == null) return;
                        ClipboardManager clipprofile = (ClipboardManager)getSystemService(mContext.CLIPBOARD_SERVICE);
                        String cpContent = removeHtmlTag(mVideo.des);
                        ClipData clipData = ClipData.newPlainText(null, cpContent);
                        clipprofile.setPrimaryClip(clipData);
                        App.showToastShort(VideoActivity.this, "简介内容已复制：" + cpContent);
                    }
                });
                return true;
            }
        });

        mGridView.setOnItemListener(new TvRecyclerView.OnItemListener() {
            @Override
            public void onItemPreSelected(TvRecyclerView parent, View itemView, int position) {
                seriesSelect = false;
            }

            @Override
            public void onItemSelected(TvRecyclerView parent, View itemView, int position) {
                seriesSelect = true;
            }

            @Override
            public void onItemClick(TvRecyclerView parent, View itemView, int position) {
            }
        });

        mGridViewFlag.setOnItemListener(new TvRecyclerView.OnItemListener() {
            private void refresh(View itemView, int position) {
                if (vodInfo == null || vodInfo.seriesMap == null || vodInfo.playFlag == null) {  //XUAMENG 防空
                    return;
                }
                //xuameng 焦点锁定期间不能刷新防止死循环
                if (mGridFocusHolding) {
                    return;
                }
                String newFlag = seriesFlagAdapter.getData().get(position).name;
                // 保存旧的显示源
                String oldFlag = vodInfo.playFlag;
        
                // 重要：只更新显示源，绝对不更新 currentPlayFlag
                // currentPlayFlag 应该只在用户点击播放时更新（在 jumpToPlay() 中）
                vodInfo.playFlag = newFlag;
        
                // 清除旧显示源的高亮状态
                if (vodInfo.seriesMap.containsKey(oldFlag) && vodInfo.playIndex < vodInfo.seriesMap.get(oldFlag).size()) {
                    vodInfo.seriesMap.get(oldFlag).get(vodInfo.playIndex).selected = false;
                }
        
                // xuameng 源列表高亮唯一化：除 newFlag 外全部置为未选中，避免旧高亮残留出现两个高亮
                seriesFlagAdapter.setSelectedFlag(newFlag);
        
                // 重要：不再检查是否切换播放源，因为用户只是查看，不是播放
                // 播放源的切换应该在 jumpToPlay() 中处理
                // 刷新列表，这会根据当前显示源和播放源的关系设置正确的高亮
                safeRefreshList(); 

                seriesFlagFocus = itemView;
            }

            @Override
            public void onItemPreSelected(TvRecyclerView parent, View itemView, int position) {
//                seriesSelect = false;
            }

            @Override
            public void onItemSelected(TvRecyclerView parent, View itemView, int position) {
                refresh(itemView, position);
            }

            @Override
            public void onItemClick(TvRecyclerView parent, View itemView, int position) {
                refresh(itemView, position);
            }
        });
        seriesAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                FastClickCheckUtil.check(view);
                if (vodInfo != null && vodInfo.seriesMap != null && vodInfo.playFlag != null && vodInfo.seriesMap.get(vodInfo.playFlag) != null && vodInfo.seriesMap.get(vodInfo.playFlag).size() > 0) {
                    boolean reload = false;
                    int dataCount = seriesAdapter.getData().size();
                    int loopCount = Math.min(vodInfo.seriesMap.get(vodInfo.playFlag).size(), dataCount); //xuameng 取adapter与seriesMap较小长度防越界
                    for (int j = 0; j < loopCount; j++) {
                        seriesAdapter.getData().get(j).selected = false;
                        seriesAdapter.notifyItemChanged(j);
                    }
                    //解决倒叙不刷新
                    if (vodInfo.playIndex != position) {
                        if (position >= 0 && position < dataCount) { //xuameng 切源瞬间adapter可能短于seriesMap，防越界
                            seriesAdapter.getData().get(position).selected = true;
                            seriesAdapter.notifyItemChanged(position);
                        }
                        vodInfo.playIndex = position;

                        reload = true;
                    }
                    //解决当前集不刷新的BUG
                    if (!TextUtils.isEmpty(preFlag) && !vodInfo.playFlag.equals(preFlag)) {
                        reload = true;
                    }

                    if (vodInfo.playIndex >= 0 && vodInfo.playIndex < dataCount) { //xuameng 防止越界
                        seriesAdapter.getData().get(vodInfo.playIndex).selected = true;
                        seriesAdapter.notifyItemChanged(vodInfo.playIndex);
                    }
                    //选集全屏 想选集不全屏的注释下面一行
                    if (showPreview && !fullWindows){
                        enterFullPreview();
                    }
                    if (!showPreview || reload) {
                        jumpToPlay();
                    }
                }
            }
        });

        mSeriesGroupView.setOnItemListener(new TvRecyclerView.OnItemListener() {
            @Override
            public void onItemPreSelected(TvRecyclerView parent, View itemView, int position) {
                TextView txtView = itemView.findViewById(R.id.tvSeriesFlag);
                txtView.setTextColor(Color.WHITE);
//                currentSeriesGroupView = null;
            }

            @Override
            public void onItemSelected(TvRecyclerView parent, View itemView, int position) {
                if (mGridFocusHolding) return;   //xuameng 锁定期间避免触发刷新
                selectSeriesGroup(itemView, position);
                if (vodInfo != null && vodInfo.seriesMap != null && vodInfo.playFlag != null && vodInfo.seriesMap.get(vodInfo.playFlag) != null && vodInfo.seriesMap.get(vodInfo.playFlag).size() > 0) {
                    int targetPos = position * GroupCount+1;
                    customSeriesScrollPos(targetPos);
                }
                currentSeriesGroupView = itemView;
                currentSeriesGroupView.isSelected();
            }

            @Override
            public void onItemClick(TvRecyclerView parent, View itemView, int position) { }
        });

        seriesGroupAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                FastClickCheckUtil.check(view);
                selectSeriesGroup(view, position);
                if (vodInfo != null && vodInfo.seriesMap != null && vodInfo.playFlag != null && vodInfo.seriesMap.get(vodInfo.playFlag) != null && vodInfo.seriesMap.get(vodInfo.playFlag).size() > 0) {
                    int targetPos =  position * GroupCount+1;
//                    mGridView.scrollToPosition(targetPos);
                    customSeriesScrollPos(targetPos);
                }
                if(currentSeriesGroupView != null) {
                    TextView txtView = currentSeriesGroupView.findViewById(R.id.tvSeriesFlag);
                    txtView.setTextColor(Color.WHITE);
                }
                currentSeriesGroupView = view;
                currentSeriesGroupView.isSelected();
            }
        });
        mGridView.setOnFocusChangeListener((view, b) -> onGridViewFocusChange(view, b));

        //xuameng 焦点锁定期兜底
        mGlobalFocusChangeListener = (oldFocus, newFocus) -> {
            if (!mGridFocusHolding) return;
            if (newFocus == null || isInGridView(newFocus)) return;
            mFocusHandler.removeCallbacks(mPullFocusBackRunnable);
            mFocusHandler.post(mPullFocusBackRunnable);
        };
        mGridView.getViewTreeObserver().addOnGlobalFocusChangeListener(mGlobalFocusChangeListener);

        setLoadSir(llLayout);
        if (fullWindows) {
            setFullPreview(true);
        }
    }

    private void selectSeriesGroup(View selectedView, int position) {
        if (selectedSeriesGroupPosition == position) return;
        View previousView = mSeriesGroupView.getLayoutManager().findViewByPosition(selectedSeriesGroupPosition);
        if (previousView != null) previousView.findViewById(R.id.tvSeriesFlagSelect).setVisibility(View.GONE);
        selectedSeriesGroupPosition = position;
        selectedView.findViewById(R.id.tvSeriesFlagSelect).setVisibility(View.VISIBLE);
    }

    //解决类似海贼王的超长动漫 焦点滚动失败的问题
    void customSeriesScrollPos(int targetPos) {   //xuameng 确保一定滚动
        if (targetPos < 0) return;
        // 如果 LayoutManager 为空，延迟重试
        if (mGridView == null) return;
        if (mGridViewLayoutMgr == null) {
            if (mScrollRetryCount++ >= MAX_POST_RETRY) { mScrollRetryCount = 0; return; } //xuameng 限制重试次数，避免无限递归
            mGridView.postDelayed(new Runnable() {
                @Override
                public void run() {
                    customSeriesScrollPos(targetPos);
                }
            }, 20); // 延迟20ms重试
            return;
        }
        mScrollRetryCount = 0;
    
        // 正常执行滚动逻辑
        mGridViewLayoutMgr.scrollToPositionWithOffset(targetPos>10?targetPos - 10:0, 0);
        mGridView.postDelayed(() -> {
            if (mGridViewLayoutMgr != null && smoothScroller != null) {
                smoothScroller.setTargetPosition(targetPos);
                mGridViewLayoutMgr.startSmoothScroll(smoothScroller);
                mGridView.smoothScrollToPosition(targetPos);
            }
        }, 20);
    }

    private void onGridViewFocusChange(View view, boolean hasFocus) {
        if (llPlayerFragmentContainerBlock.getVisibility() != View.VISIBLE) return;
        //xuameng 锁定期间避免获取焦点
        if (mGridFocusHolding) {
            llPlayerFragmentContainerBlock.setFocusable(false);
            return;
        }
        llPlayerFragmentContainerBlock.setFocusable(!hasFocus);
    }

    // ==================== xuameng 焦点防闪跳处理 ====================
    private final Handler mFocusHandler = new Handler(Looper.getMainLooper());

    private boolean mGridFocusHolding = false;   // 是否正处于焦点锁定状态中

    private int mPullFocusBackCount = 0;         //xuameng 兜底拉回次数上限
    private int mGridFocusHoldRetry = 0;
    private int mGridFocusHoldStable = 0;

    //详情页节目源、节目组焦点
    private int mFlagDescendantFocusability = ViewGroup.FOCUS_AFTER_DESCENDANTS;  
    private int mGroupDescendantFocusability = ViewGroup.FOCUS_AFTER_DESCENDANTS;

    private static final int FOCUS_HOLD_MAX_RETRY = 200;    // 最长约 4 秒
    private static final long FOCUS_HOLD_INTERVAL = 20L;    // 重试间隔
    private static final int FOCUS_HOLD_STABLE_NEED = 4;    // 连续 4 帧（约 80ms）稳定才开闸

    //详情页按键统一开关焦点
    private void setDetailButtonsFocusable(boolean focusable) {
        if (tvPlay != null) tvPlay.setFocusable(focusable);
        if (tvSort != null) tvSort.setFocusable(focusable);
        if (tvCollect != null) tvCollect.setFocusable(focusable);
        if (tvQuickSearch != null) tvQuickSearch.setFocusable(focusable);
        if (tvDesc != null) tvDesc.setFocusable(focusable);
        if (tvPush != null) tvPush.setFocusable(focusable);
        if (llPlayerFragmentContainerBlock != null) {
            //与 onGridViewFocusChange 的规则保持一致：网格不持焦且播放区可见时才可聚焦
            llPlayerFragmentContainerBlock.setFocusable(focusable
                    && llPlayerFragmentContainerBlock.getVisibility() == View.VISIBLE
                    && (mGridView == null || !mGridView.hasFocus()));
        }
    }

    //xuameng 图标放大动画
    private void bindBottomButtonFocus(final View v) {
        v.setOnFocusChangeListener((view, hasFocus) -> {
            if (hasFocus) {
                view.animate().scaleX(1.10f).scaleY(1.10f).setDuration(300)
                        .setInterpolator(new BounceInterpolator()).start();
            } else {
                view.animate().scaleX(1.0f).scaleY(1.0f).setDuration(300)
                        .setInterpolator(new BounceInterpolator()).start();
            }
        });
    }

    //节目源、节目组焦点开关
    private void setSideListsFocusable(boolean focusable) {
        if (mGridViewFlag != null) {
            mGridViewFlag.setFocusable(focusable);
            mGridViewFlag.setDescendantFocusability(focusable
                    ? mFlagDescendantFocusability
                    : ViewGroup.FOCUS_BLOCK_DESCENDANTS);
        }
        if (mSeriesGroupView != null) {
            mSeriesGroupView.setFocusable(focusable);
            mSeriesGroupView.setDescendantFocusability(focusable
                    ? mGroupDescendantFocusability
                    : ViewGroup.FOCUS_BLOCK_DESCENDANTS);
        }
    }

    //xuameng焦点锁定控制
    private void holdFocusOnGrid() {
        if (fullWindows) return;
        mGridFocusHolding = true;
        mGridFocusHoldRetry = 0;
        mGridFocusHoldStable = 0;
        mPullFocusBackCount = 0;
        if (mGridView != null) {
            mGridView.setFocusable(true);
            if (mGridView.getVisibility() == View.VISIBLE && !mGridView.hasFocus()) {
                mGridView.requestFocus();
            }
        }
        setDetailButtonsFocusable(false);
        setSideListsFocusable(false);
        mFocusHandler.removeCallbacks(mGridFocusHoldRunnable);
        mFocusHandler.removeCallbacks(mPullFocusBackRunnable);
        mFocusHandler.post(mGridFocusHoldRunnable);
    }

    private final Runnable mGridFocusHoldRunnable = new Runnable() {
        @Override
        public void run() {
            if (mGridView == null || mGridView.getVisibility() != View.VISIBLE) {
                //网格不可见解除锁定
                mUnlockAllFocus();  //解锁全部焦点
                return;
            }
            if (isActivityDestroyed || isFinishing()) {
                mGridFocusHolding = false;
                mGridFocusHoldStable = 0;
                return;
            }
            if (!mGridView.hasFocus()) {
                mGridView.requestFocus();
            }
            boolean stableNow = mGridView.hasFocus()
                    && !mGridView.isComputingLayout()
                    && !mGridView.isScrolling()
                    && mGridView.getChildCount() > 0;
            if (stableNow) {
                mGridFocusHoldStable++;
                if (mGridFocusHoldStable >= FOCUS_HOLD_STABLE_NEED) {
                    mGridFocusHolding = false;
                    mGridFocusHoldStable = 0;
                    if (!mGridView.hasFocus()) mGridView.requestFocus();
                    setDetailButtonsFocusable(true);
                    setSideListsFocusable(true);
                    return;
                }
            } else {
                mGridFocusHoldStable = 0;
            }
            if (mGridFocusHoldRetry++ < FOCUS_HOLD_MAX_RETRY) {
                mFocusHandler.removeCallbacks(this);
                mFocusHandler.postDelayed(this, FOCUS_HOLD_INTERVAL);
            } else {
                mGridFocusHolding = false;
                mGridFocusHoldStable = 0;
                if (getCurrentFocus() == null) {
                    mGridView.requestFocus();
                }
                setDetailButtonsFocusable(true);
                setSideListsFocusable(true);
            }
        }
    };

    //锁定期把焦点拉回选集网格的兜底任务
    private final Runnable mPullFocusBackRunnable = new Runnable() {
        @Override
        public void run() {
            if (fullWindows) return;
            if (mGridView == null || mGridView.getVisibility() != View.VISIBLE){
                //网格不可见解除锁定
                mUnlockAllFocus();  //解锁全部焦点
                return;
            }
            if (!mGridFocusHolding) return;
            if (mGridView.hasFocus()) return;
            if (mPullFocusBackCount++ > 60) return;   //最多拉回 60 次，异常情况下也不会无限拉
            mGridView.requestFocus();
        }
    };

    //是否是方向键 / 返回键
    private boolean isDpadKey(int keyCode) {
        return keyCode == KeyEvent.KEYCODE_DPAD_UP
                || keyCode == KeyEvent.KEYCODE_DPAD_DOWN
                || keyCode == KeyEvent.KEYCODE_DPAD_LEFT
                || keyCode == KeyEvent.KEYCODE_DPAD_RIGHT
                || keyCode == KeyEvent.KEYCODE_BACK;
    }

    //判断子 View 是否位于选集网格这棵子树里
    private boolean isInGridView(View v) {
        View cur = v;
        while (cur != null) {
            if (cur == mGridView) return true;
            android.view.ViewParent p = cur.getParent();
            cur = (p instanceof View) ? (View) p : null;
        }
        return false;
    }

    //解锁全部焦点
    private void mUnlockAllFocus() {
        if (!fullWindows) {
            mGridFocusHolding = false;
            mFocusHandler.removeCallbacks(mGridFocusHoldRunnable);
            mFocusHandler.removeCallbacks(mPullFocusBackRunnable);
            setDetailButtonsFocusable(true);
            setSideListsFocusable(true);
            mPullFocusBackCount = 0;        
            mGridFocusHoldRetry = 0;
            mGridFocusHoldStable = 0;
        }
    }
    // ==================== xuameng 焦点防闪跳处理 END ====================

    private void initCheckedSourcesForSearch() {
        mCheckSources = SearchHelper.getSourcesForSearch();
    }

    private List<Runnable> pauseRunnable = null;

    //xuameng按当前选中的源 + 当前集数，把那一集的安全取出来,避免越界闪退
    private VodInfo.VodSeries currentSeries() {
        if (vodInfo == null || vodInfo.seriesMap == null || vodInfo.playFlag == null) return null;
        List<VodInfo.VodSeries> sl = vodInfo.seriesMap.get(vodInfo.playFlag);
        if (sl == null || sl.isEmpty()) return null;
        int i = vodInfo.playIndex;
        if (i < 0 || i >= sl.size()) { i = vodInfo.playIndex = 0; }
        return sl.get(i);
    }
    //xuameng按当前选中的源 + 当前集数，把那一集的安全取出来,避免越界闪退
    private VodInfo.VodSeries currentSeries(String flag, int index) {
        if (vodInfo == null || vodInfo.seriesMap == null || flag == null) return null;
        List<VodInfo.VodSeries> sl = vodInfo.seriesMap.get(flag);
        if (sl == null || sl.isEmpty()) return null;
        int i = index;
        if (i < 0 || i >= sl.size()) i = 0;
        return sl.get(i);
    }

    private void jumpToPlay() {
        if (vodInfo != null && vodInfo.seriesMap != null && vodInfo.playFlag != null) {
            VodInfo.VodSeries seriesItem = currentSeries();
            if (seriesItem != null) {
                preFlag = vodInfo.playFlag;
                //更新播放地址
                setTextShow(tvPlayUrl, "播放地址：", seriesItem.url);
                // 新增：记录当前播放的源和剧集索引
                vodInfo.currentPlayFlag = vodInfo.playFlag;
                vodInfo.currentPlayIndex = vodInfo.playIndex;
                Bundle bundle = new Bundle();
                if (!TextUtils.isEmpty(realUrl) && !realUrl.startsWith("push://")) {
                    HISTORY_EXECUTOR.execute(() -> insertVod(firstsourceKey, vodInfo)); //xuameng 历史保存用线程池 解决卡顿
                }
                bundle.putString("sourceKey", sourceKey);
                bundle.putString("videoPic", mVideo.pic);   //xuameng 新增给vod显示旋转图片用
                //bundle.putSerializable("VodInfo", vodInfo);
                App.getInstance().setVodInfo(vodInfo);
                if (showPreview) {
                    ensurePlayFragment();
                    updatePreviewVodInfo();
                    App.getInstance().setVodInfo(previewVodInfo);
                    if (playFragment != null) playFragment.setData(bundle);
                } else {
                    ensurePlayFragment();
                    if (playFragment != null) playFragment.setData(bundle);
                    enterFullPreview();
                }
            }
        }
    }

    private void updatePreviewVodInfo() {
        if (previewVodInfo == null) {
            previewVodInfo = new VodInfo();
        }
        previewVodInfo.id = vodInfo.id;
        previewVodInfo.name = vodInfo.name;
        previewVodInfo.pic = vodInfo.pic;
        previewVodInfo.sourceKey = vodInfo.sourceKey;
        previewVodInfo.playNote = vodInfo.playNote;
        previewVodInfo.seriesFlags = vodInfo.seriesFlags;
        previewVodInfo.seriesMap = vodInfo.seriesMap;
        previewVodInfo.playerCfg = vodInfo.playerCfg;
        previewVodInfo.playFlag = vodInfo.playFlag;
        previewVodInfo.playIndex = vodInfo.playIndex;
    }

    private void isReverseXu() {       //xuameng 解决倒叙剧集播放错误问题
        if (vodInfo != null && vodInfo.seriesMap != null && vodInfo.playFlag != null) {
            VodInfo.VodSeries seriesItem = currentSeries();
            if (seriesItem != null) {
                preFlag = vodInfo.playFlag;
                // 新增：记录当前播放的源和剧集索引
                vodInfo.currentPlayFlag = vodInfo.playFlag;
                vodInfo.currentPlayIndex = vodInfo.playIndex;
                Bundle bundle = new Bundle();
                if (!TextUtils.isEmpty(realUrl) && !realUrl.startsWith("push://")) {
                    HISTORY_EXECUTOR.execute(() -> insertVod(firstsourceKey, vodInfo)); //xuameng 历史保存用线程池 解决卡顿
                }
                bundle.putString("sourceKey", sourceKey);
                App.getInstance().setVodInfo(vodInfo);
                if (showPreview) {
                    updatePreviewVodInfo();
                    App.getInstance().setVodInfo(previewVodInfo); 
                }
                // xuameng刷新列表，这会根据当前显示源和播放源的关系设置正确的高亮
                safeRefreshList(); 
            }
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    void refreshList() {     //xuameng 不同源选集不准确及 自动播放源不对等问题 切换回正在播放的源可以恢复到正确状态等BUG
        if (vodInfo == null || vodInfo.seriesMap == null || vodInfo.playFlag == null) {  //XUAMENG 防空
            return;
        }

        if (!TextUtils.isEmpty(realUrl) && realUrl.startsWith("push://") && ApiConfig.get().getSource("push_agent") != null) {
            vodInfo.playIndex = 0;
        }	

        List<VodInfo.VodSeries> refreshList = vodInfo.seriesMap.get(vodInfo.playFlag);
        if (refreshList == null) return;
        if (refreshList.size() <= vodInfo.playIndex) {
            vodInfo.playIndex = 0;
        }

        if (vodInfo.seriesMap.get(vodInfo.playFlag) != null) {
            // 清除当前显示源的所有高亮状态
            for (int j = 0; j < vodInfo.seriesMap.get(vodInfo.playFlag).size(); j++) {
                vodInfo.seriesMap.get(vodInfo.playFlag).get(j).selected = false;
            }
    
            // 判断当前显示源是否是正在播放的源
            if (vodInfo.playFlag.equals(vodInfo.currentPlayFlag)) {
                // 如果是正在播放的源，高亮当前播放索引
                if (vodInfo.currentPlayIndex < vodInfo.seriesMap.get(vodInfo.playFlag).size()) {
                    vodInfo.playIndex = vodInfo.currentPlayIndex;
                    vodInfo.seriesMap.get(vodInfo.playFlag).get(vodInfo.playIndex).selected = true;
                }
            } else {
                // 如果不是正在播放的源，检查是否有对应的剧集索引
                // 简单实现：如果当前显示源有足够多的剧集，使用相同的索引
                if (vodInfo.currentPlayIndex < vodInfo.seriesMap.get(vodInfo.playFlag).size()) {
                    vodInfo.playIndex = vodInfo.currentPlayIndex;
                    vodInfo.seriesMap.get(vodInfo.playFlag).get(vodInfo.playIndex).selected = true;
                } else {
                    // 如果没有对应的索引，不清除高亮（保持现状）
                    vodInfo.playIndex = 0;
                    // 修复：确保至少有一个剧集被高亮 第一集被高亮
                    if (vodInfo.seriesMap.get(vodInfo.playFlag).size() > 0) {
                        vodInfo.seriesMap.get(vodInfo.playFlag).get(0).selected = true;
                    }
                }
            }
        }

        Paint pFont = new Paint();
//        pFont.setTypeface(Typeface.DEFAULT );
        Rect rect = new Rect();

        List<VodInfo.VodSeries> list = vodInfo.seriesMap.get(vodInfo.playFlag);
        int listSize = list.size();
        int w = 1;
        for(int i =0; i < listSize; ++i){
            String name = list.get(i).name;
            pFont.getTextBounds(name, 0, name.length(), rect);
            if(w < rect.width()){
                w = rect.width();
            }
        }
        w += 32;
        int screenWidth = getWindowManager().getDefaultDisplay().getWidth()/3;
        int offset = screenWidth/w;
        if(offset <=2) offset =2;
        if(offset > 6) offset =6;
        mGridViewLayoutMgr.setSpanCount(offset);
        // xuameng给没有名字的剧集补一个默认名称
        seriesAdapter.setNewData(fillSeriesName(vodInfo.seriesMap.get(vodInfo.playFlag)));

        setSeriesGroupOptions();

        customSeriesScrollPos(vodInfo.playIndex);  //xuameng 直接滚动
    }

    // xuameng给没有名字的剧集补一个默认名称
    private List<VodInfo.VodSeries> fillSeriesName(List<VodInfo.VodSeries> list) {
        if (list == null) return null;
        int total = list.size();
        for (int i = 0; i < total; i++) {
            VodInfo.VodSeries s = list.get(i);
            if (s != null && TextUtils.isEmpty(s.name)) {
                int ep = vodInfo.reverseSort ? (total - i) : (i + 1);
                s.name = "第" + ep + "集";
            }
        }
        return list;
    }

    // xuameng 换集只刷新变化项：由调用方传入旧位置，只刷新变化的两项，避免整表重绑导致焦点跳动
    private void bindSeriesDataIfNeeded(List<VodInfo.VodSeries> list, int oldIndex) {
        if (list == null || seriesAdapter == null) return;
        int newIndex = (vodInfo == null) ? -1 : vodInfo.playIndex;
        if (oldIndex != newIndex) {
            // 同一份列表，仅高亮位置变化，只刷新变化的两项
            if (oldIndex >= 0 && oldIndex < list.size()) {
                seriesAdapter.notifyItemChanged(oldIndex);
            }
            if (newIndex >= 0 && newIndex < list.size()) {
                seriesAdapter.notifyItemChanged(newIndex);
            }
        }
    }

    private void safeRefreshList() {     //xuameng 修复我的收藏滚动闪退   频道高亮
        // 检查 RecyclerView 是否处于安全状态
        if (mGridView.isComputingLayout() || mGridView.isScrolling()) {
            if (mRefreshListRetryCount++ >= MAX_POST_RETRY) { mRefreshListRetryCount = 0; return; } //xuameng 限制重试次数，避免无限递归
            // 延迟执行，避免在布局计算或滚动过程中操作
            mFocusHandler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (isActivityDestroyed) { mRefreshListRetryCount = 0; return; } //xuameng 页面已销毁则终止重试
                    safeRefreshList(); 
                }
            }, 20);
            return;
        }
        mRefreshListRetryCount = 0;
        refreshList(); 
    }

    private void safeSelectMGridView(int i) {     //xuameng 修复我的收藏滚动闪退   频道高亮
        // 检查 RecyclerView 是否处于安全状态
        if (mGridView.isComputingLayout() || mGridView.isScrolling()) {
            if (mSelectRetryCount++ >= MAX_POST_RETRY) { mSelectRetryCount = 0; return; } //xuameng 限制重试次数，避免无限递归
            // 延迟执行，避免在布局计算或滚动过程中操作
            mFocusHandler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (isActivityDestroyed) { mSelectRetryCount = 0; return; } //xuameng 页面已销毁则终止重试
                    safeSelectMGridView(i); 
                }
            }, 20);
            return;
        }
        mSelectRetryCount = 0;
        mGridView.setSelection(i);
    }

    private void safeSelectMGridViewFlag(int i) {     //xuameng 修复我的收藏滚动闪退   频道高亮
        // 检查 RecyclerView 是否处于安全状态
        if (mGridViewFlag.isComputingLayout() || mGridViewFlag.isScrolling()) {
            if (mSelectFlagRetryCount++ >= MAX_POST_RETRY) { mSelectFlagRetryCount = 0; return; } //xuameng 限制重试次数，避免无限递归
            // 延迟执行，避免在布局计算或滚动过程中操作
            mFocusHandler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (isActivityDestroyed) { mSelectFlagRetryCount = 0; return; } //xuameng 页面已销毁则终止重试
                    safeSelectMGridViewFlag(i); 
                }
            }, 20);
            return;
        }
        mSelectFlagRetryCount = 0;
        mGridViewFlag.setSelection(i);
    }

    @SuppressLint("NotifyDataSetChanged")
    private void setSeriesGroupOptions(){
        if (vodInfo == null || vodInfo.seriesMap == null || vodInfo.playFlag == null) return;
        List<VodInfo.VodSeries> list = vodInfo.seriesMap.get(vodInfo.playFlag);
        if (list == null) return;
        int listSize = list.size();
        int offset = mGridViewLayoutMgr.getSpanCount();
        seriesGroupOptions.clear();
        GroupCount=(offset==3 || offset==6)?30:20;
        if(listSize>100 && listSize<=400)GroupCount=60;
        if(listSize>400)GroupCount=120;
        if(listSize > GroupCount) {
            mSeriesGroupView.setVisibility(View.VISIBLE);
            int remainedOptionSize = listSize % GroupCount;
            int optionSize = listSize / GroupCount;

            for(int i = 0; i < optionSize; i++) {
                if(vodInfo.reverseSort)
//                    seriesGroupOptions.add(String.format("%d - %d", i * GroupCount + GroupCount, i * GroupCount + 1));
                    seriesGroupOptions.add(String.format("%d - %d", listSize - (i * GroupCount + 1)+1, listSize - (i * GroupCount + GroupCount)+1));
                else
                    seriesGroupOptions.add(String.format("%d - %d", i * GroupCount + 1, i * GroupCount + GroupCount));
            }
            if(remainedOptionSize > 0) {
                if(vodInfo.reverseSort)
//                    seriesGroupOptions.add(String.format("%d - %d", optionSize * GroupCount + remainedOptionSize, optionSize * GroupCount + 1));
                    seriesGroupOptions.add(String.format("%d - %d", listSize - (optionSize * GroupCount + 1)+1, listSize - (optionSize * GroupCount + remainedOptionSize)+1));
                else
                    seriesGroupOptions.add(String.format("%d - %d", optionSize * GroupCount + 1, optionSize * GroupCount + remainedOptionSize));
            }
//            if(vodInfo.reverseSort) Collections.reverse(seriesGroupOptions);

            selectedSeriesGroupPosition = Math.max(0, Math.min(vodInfo.playIndex / GroupCount, seriesGroupOptions.size() - 1));
            seriesGroupAdapter.notifyDataSetChanged();
        }else {
            mSeriesGroupView.setVisibility(View.GONE);
        }
    }

    private void setTextShow(TextView view, String tag, String info) {
        if (TextUtils.isEmpty(info)) {
            view.setVisibility(View.GONE);
            return;
        }
        view.setVisibility(View.VISIBLE);
        view.setText(Html.fromHtml(getHtml(tag, info)));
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

    private void initViewModel() {
        sourceViewModel = new ViewModelProvider(this).get(SourceViewModel.class);
        sourceViewModel.detailResult.observe(this, new Observer<AbsXml>() {
            @Override
            public void onChanged(AbsXml absXml) {
                if (absXml != null && absXml.movie != null && absXml.movie.videoList != null && absXml.movie.videoList.size() > 0) {
                    showSuccess();
                    if(!TextUtils.isEmpty(absXml.msg) && !absXml.msg.equals("数据列表")){
                        App.showToastShort(VideoActivity.this, absXml.msg);
                        showEmpty();
                        return;
                    }
                    mVideo = absXml.movie.videoList.get(0);
                    mVideo.id = vodId;
                    //xuameng 配置中心判断如是就返回
                    if (mVideo.sourceKey != null && (mVideo.sourceKey.contains("配置中心") || mVideo.sourceKey.toLowerCase().contains("config"))) { 
                        showConfig();
                        return;
                    }
                    if (TextUtils.isEmpty(mVideo.name))mVideo.name = vod_name;  //xuameng 视频名称
                    if (TextUtils.isEmpty(mVideo.name))mVideo.name = "🥇聚汇影视";
                    vodInfo = new VodInfo();
                    if(TextUtils.isEmpty(mVideo.pic) && !vod_picture.isEmpty()){    //xuameng某些网站图片部显示
                        mVideo.pic=vod_picture;  //xuameng 视频图片
                    }
                    vodInfo.setVideo(mVideo);
                    vodInfo.sourceKey = mVideo.sourceKey;
                    sourceKey = mVideo.sourceKey;

                    //tvName.setText(mVideo.name);
                    tvName.setText(removeHtmlTag(mVideo.name));
                    SourceBean siteSource = ApiConfig.get().getSource(firstsourceKey);
                    setTextShow(tvSite, "来源：", siteSource != null ? siteSource.getName() : "🥇聚汇影视");
                    setTextShow(tvYear, "年份：", mVideo.year == 0 ? "" : String.valueOf(mVideo.year));
                    setTextShow(tvArea, "地区：", mVideo.area);
                    setTextShow(tvLang, "语言：", mVideo.lang);
                    if (!firstsourceKey.equals(sourceKey)) {
                        SourceBean typeBean = ApiConfig.get().getSource(sourceKey);
                        String typeName = typeBean != null ? typeBean.getName() : "🥇聚汇影视";  //xuameng 防空指针
                        setTextShow(tvType, "类型：", "[" + typeName + "] 解析");
                    } else {
                        setTextShow(tvType, "类型：", mVideo.type);
                    }
                    setTextShow(tvActor, "演员：", removeHtmlTag(mVideo.actor));
                    setTextShow(tvDirector, "导演：", removeHtmlTag(mVideo.director));
                    setTextShow(tvDes, "内容简介：", removeHtmlTag(mVideo.des));

                    int radius = AutoSizeUtils.mm2px(mContext, 5);  //xuameng Base64 图片 圆角设置

                    if (!TextUtils.isEmpty(mVideo.pic)) {
                        if(ImgUtilDetail.isBase64Image(mVideo.pic)){
                            // xuameng 如果是 Base64 图片，解码并设置
                            ivThumb.setImageBitmap(
                                ImgUtilDetail.decodeBase64ToRoundBitmap(mVideo.pic, radius)   //xuameng 用这个方法进行圆角设置
                            );
                        }else {
                            Picasso.get()
                                    .load(DefaultConfig.checkReplaceProxy(mVideo.pic))
                                    .transform(new RoundTransformation(MD5.string2MD5(mVideo.pic))
                                            .centerCorp(true)
                                            .override(AutoSizeUtils.mm2px(mContext, ImgUtilDetail.defaultWidth), AutoSizeUtils.mm2px(mContext, ImgUtilDetail.defaultHeight))
                                            .roundRadius(AutoSizeUtils.mm2px(mContext, 10), RoundTransformation.RoundType.ALL))
                                    .placeholder(R.drawable.img_loading_placeholder)
                                    .noFade()
                                //  .error(R.drawable.img_loading_placeholder)
                                    .error(ImgUtilDetail.createTextDrawable(mVideo.name))
                                    .into(ivThumb);
                        }
                    } else {
                      //  ivThumb.setImageResource(R.drawable.img_loading_placeholder);
                          ivThumb.setImageDrawable(ImgUtilDetail.createTextDrawable(mVideo.name));
                    }

                    if (vodInfo.seriesMap != null && vodInfo.seriesMap.size() > 0) {
                        mGridViewFlag.setVisibility(View.VISIBLE);
                        mGridView.setVisibility(View.VISIBLE);
                        tvPlay.setVisibility(View.VISIBLE);
                        tvSort.setVisibility(View.VISIBLE);  //xuameng修复无播放数据倒序空指针
                        mEmptyPlayList.setVisibility(View.GONE);

                        VodInfo vodInfoRecord = RoomDataManger.getVodInfo(sourceKey, vodId);
                        // xuameng读取历史记录：从摘要表读播放状态（不读大字段）
                        VodRecordSummary recordSummary = AppDataManager.get().getVodRecordDao().getVodRecordSummary(sourceKey, vodId);
                        if (recordSummary != null) {
                            if (recordSummary.currentPlayFlag != null && recordSummary.currentPlayIndex >= 0) {
                                vodInfo.playIndex = recordSummary.currentPlayIndex;
                                vodInfo.playFlag = recordSummary.currentPlayFlag;
                                vodInfo.currentPlayFlag = recordSummary.currentPlayFlag;
                                vodInfo.currentPlayIndex = recordSummary.currentPlayIndex;
                            } else {
                                vodInfo.playIndex = 0;
                                vodInfo.playFlag = null;
                                vodInfo.currentPlayFlag = null;
                                vodInfo.currentPlayIndex = 0;
                            }
                            vodInfo.playerCfg = recordSummary.playerCfg != null ? recordSummary.playerCfg : "";
                            vodInfo.reverseSort = recordSummary.reverseSort == 1;
                        } else {
                            vodInfo.playIndex = 0;
                            vodInfo.playFlag = null;
                            vodInfo.currentPlayFlag = null;
                            vodInfo.currentPlayIndex = 0;
                            vodInfo.playerCfg = "";
                            vodInfo.reverseSort = false;
                        }

                        if (vodInfo.reverseSort) {      //XUAMENG读取记录后显示BUG
                            vodInfo.reverse();
                            tvSort.setText("正序");
                        }else{
                            tvSort.setText("倒序");
                        }

                        if (vodInfo.playFlag == null || !vodInfo.seriesMap.containsKey(vodInfo.playFlag))
                            vodInfo.playFlag = (String) vodInfo.seriesMap.keySet().toArray()[0];

                        int flagScrollTo = 0;
                        for (int j = 0; j < vodInfo.seriesFlags.size(); j++) {
                            VodInfo.VodSeriesFlag flag = vodInfo.seriesFlags.get(j);
                            if (flag.name.equals(vodInfo.playFlag)) {
                                flagScrollTo = j;
                            }
                        }
                        //设置播放地址
                        if (vodInfo.seriesMap.get(vodInfo.playFlag) != null && !vodInfo.seriesMap.get(vodInfo.playFlag).isEmpty()) { //xuameng 防止首集列表为空越界
                            setTextShow(tvPlayUrl, "播放地址：", vodInfo.seriesMap.get(vodInfo.playFlag).get(0).url);
                            realUrl = vodInfo.seriesMap.get(vodInfo.playFlag).get(0).url;
                        }

                        //xuameng焦点锁定控制
                        holdFocusOnGrid();
                        seriesFlagAdapter.setNewData(vodInfo.seriesFlags);
                        seriesFlagAdapter.setSelectedFlag(vodInfo.playFlag); // xuameng 源列表高亮唯一化
                        mGridViewFlag.scrollToPosition(flagScrollTo);
                        safeRefreshListAndsafeSelectMGridView(); //xuameng 自动滚动与选择播放剧集

                        tvPlay.setNextFocusUpId(R.id.mGridView);   //xuameng上面焦点是选剧集
                        tvQuickSearch.setNextFocusUpId(R.id.mGridView); 
                        tvSort.setNextFocusUpId(R.id.mGridView); 
                        tvCollect.setNextFocusUpId(R.id.mGridView); 
                        tvDesc.setNextFocusUpId(R.id.mGridView); 
                        tvPush.setNextFocusUpId(R.id.mGridView); 
                        //llPlayerFragmentContainerBlock.setNextFocusUpId(R.id.mGridView); 

                        if (showPreview) {
                            jumpToPlay();
                            llPlayerFragmentContainer.setVisibility(View.VISIBLE);
                            llPlayerFragmentContainerBlock.setVisibility(View.VISIBLE);
                            toggleSubtitleTextSize();
                            setMusicImageSize(false);  //xuameng 音柱、音乐图标全屏与小窗口时大小变化
                        }else{
                            if (isPushUrl && fullWindows) {  //xuameng 判断推送内容 如是 不执行保存 播放成功后会自动保存
                                jumpToPlay();
                            }
                        }
                        // startQuickSearch();
                    } else {
                        if (isPushUrl) {  //xuameng 判断推送恢复初始
                            isPushUrl = false;
                            App.showToastShort(VideoActivity.this, "接收到推送数据错误！");
                            EventBus.getDefault().post(new RefreshEvent(RefreshEvent.TYPE_PLAY_PUSH_ERROR, null));   //xuameng远程推送解析数据为空判断
                        }
                        mGridViewFlag.setVisibility(View.GONE);
                        mGridView.setVisibility(View.GONE);
                        mSeriesGroupView.setVisibility(View.GONE);
                        tvPlay.setVisibility(View.GONE);
                        tvSort.setVisibility(View.GONE);  //xuameng修复无播放数据倒序空指针
                        ivThumb.setEnabled(false);
                        ivThumb.setFocusable(false);
                        tvPush.setEnabled(false);
                        tvPush.setFocusable(false);
                        tvPlayUrl.setEnabled(false);
                        tvPlayUrl.setFocusable(false);
                        mEmptyPlayList.setVisibility(View.VISIBLE);
                        if (fullWindows) {
                            exitFullPreview();
                        }
                    }
                } else {
                    if (isPushUrl) {  //xuameng 判断推送恢复初始
                        isPushUrl = false;
                        App.showToastShort(VideoActivity.this, "接收到推送数据为空！");
                        EventBus.getDefault().post(new RefreshEvent(RefreshEvent.TYPE_PLAY_PUSH_ERROR, null));   //xuameng远程推送解析数据为空判断
                    }
                    if (isShowConfig){ //xuameng 配置中心判断
                        showConfig();
                        isShowConfig = false;
                    } else {
                        showEmpty();
                    }
                    mGridViewFlag.setFocusable(false);
                    mGridView.setFocusable(false);
                    mSeriesGroupView.setFocusable(false);
                    tvPlay.setFocusable(false);
                    tvSort.setFocusable(false);
                    tvCollect.setFocusable(false);
                    tvQuickSearch.setFocusable(false);
                    tvDesc.setFocusable(false); 
                    tvPush.setFocusable(false);
                    llPlayerFragmentContainerBlock.setFocusable(false);
                    ivThumb.setFocusable(false);
                    mGridViewFlag.setVisibility(View.GONE);
                    mGridView.setVisibility(View.GONE);
                    mSeriesGroupView.setVisibility(View.GONE);
                    tvPlay.setVisibility(View.GONE);
                    tvSort.setVisibility(View.GONE);  //xuameng修复无播放数据倒序空指针
                    tvCollect.setVisibility(View.GONE);
                    tvQuickSearch.setVisibility(View.GONE);
                    tvDesc.setVisibility(View.GONE);   
                    tvPush.setVisibility(View.GONE);
                    llPlayerFragmentContainer.setVisibility(View.GONE);
                    llPlayerFragmentContainerBlock.setVisibility(View.GONE);
                    ivThumb.setVisibility(View.GONE); 
                    if (fullWindows) {
                        exitFullPreview();
                    }
                }
            }
        });
    }

    private String getHtml(String label, String content) {
        if (content == null) {
            content = "";
        }
        return label + "<font color=\"#FFFFFF\">" + content + "</font>";
    }

    private String  vod_picture="";    //xuameng 视频图片
    private String  vod_name="";  //xuameng 视频名称
    private void initData() {
        Intent intent = getIntent();
        if (intent != null && intent.getExtras() != null) {
            Bundle bundle = intent.getExtras();
            vod_picture=bundle.getString("pic", ""); //xuameng 视频图片
            vod_name=bundle.getString("name", "");  //xuameng 视频名称
            loadDetail(bundle.getString("id", null), bundle.getString("key", ""));
        }
    }

    private void loadDetail(String vid, String key) {
        if (vid != null) {
            vodId = vid;
            sourceKey = key;
            firstsourceKey = key;
            if (sourceKey.contains("配置中心") 
                || sourceKey.toLowerCase().contains("config")) {  //xuameng 配置中心判断
                isShowConfig = true;   
            }
            showLoading();
            sourceViewModel.getDetail(sourceKey, vodId);
            boolean isVodCollect = RoomDataManger.isVodCollect(sourceKey, vodId);
            if (isVodCollect) {
                tvCollect.setText("★收藏");
            } else {
                tvCollect.setText("☆收藏");
            }
        }
    }

    private void loadDetailXu(String vid, String key) {   //xuameng 这个方法目的主要是为了好看showLoading的话屏幕上的内容就被覆盖了
        if (vid != null) {
            vodId = vid;
            sourceKey = key;
            firstsourceKey = key;
            sourceViewModel.getDetail(sourceKey, vodId);
            boolean isVodCollect = RoomDataManger.isVodCollect(sourceKey, vodId);
            if (isVodCollect) {
                tvCollect.setText("★收藏");
            } else {
                tvCollect.setText("☆收藏");
            }
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
        public void refresh(RefreshEvent event) {
            if (event.type == RefreshEvent.TYPE_REFRESH) {
                if (event.obj != null) {
                    if (event.obj instanceof Integer) {
                        int newIndex = (int) event.obj;
                        if (vodInfo != null) {
                            // 1. 保存当前显示源、上次播放剧集用于后续UI更新
                            String originalDisplayFlag = vodInfo.playFlag;
                            int oldDisplayPlayIndex = vodInfo.playIndex; 
                    
                            // 2. 重要：绝对不改变 currentPlayFlag，保持原来的播放源
                            if (vodInfo.currentPlayFlag == null) { 
                                vodInfo.currentPlayFlag = vodInfo.playFlag; 
                                if (vodInfo.currentPlayFlag == null) return; 
                            }   
							
                            // 3. 更新当前播放源的索引
                            vodInfo.currentPlayIndex = newIndex;
                    
                            // 4. 清除播放源中所有剧集的高亮状态
                            if (vodInfo.seriesMap.containsKey(vodInfo.currentPlayFlag)) {
                                List<VodInfo.VodSeries> currentSeriesList = vodInfo.seriesMap.get(vodInfo.currentPlayFlag);
                                if (currentSeriesList != null) {
                                    for (VodInfo.VodSeries series : currentSeriesList) {
                                        series.selected = false;
                                    }
                                }
                            }
                    
                            // 5. 为播放源设置新的高亮
                            if (vodInfo.seriesMap.containsKey(vodInfo.currentPlayFlag)) {
                                List<VodInfo.VodSeries> currentSeriesList = vodInfo.seriesMap.get(vodInfo.currentPlayFlag);
                                int safeIndex = newIndex;
                                if (safeIndex >= currentSeriesList.size()) {
                                    safeIndex = currentSeriesList.size() - 1;
                                }
                                if (safeIndex >= 0 && safeIndex < currentSeriesList.size()) {
                                    currentSeriesList.get(safeIndex).selected = true;
                                }
                            }
                    
                            // 6. 处理显示源的高亮 - 修复关键问题
                            // 如果显示源和播放源相同，更新playIndex
                            if (vodInfo.currentPlayFlag.equals(vodInfo.playFlag)) {
                                vodInfo.playIndex = newIndex;
                            } else {
                                // 显示源和播放源不同，需要为显示源设置合理的高亮
                                if (vodInfo.seriesMap.containsKey(vodInfo.playFlag)) {
                                    List<VodInfo.VodSeries> displaySeriesList = vodInfo.seriesMap.get(vodInfo.playFlag);
                                    if (displaySeriesList != null) {
                                        // 清除显示源的高亮
                                        for (VodInfo.VodSeries series : displaySeriesList) {
                                            series.selected = false;
                                        }
                                
                                        // 设置显示源的高亮（映射到相同索引或第一集）
                                        int displaySafeIndex = newIndex;
                                        if (displaySafeIndex >= displaySeriesList.size() || displaySafeIndex < 0) {
                                            displaySafeIndex = 0;
                                        }
                                        if (!displaySeriesList.isEmpty()) {
                                            displaySeriesList.get(displaySafeIndex).selected = true;
                                            vodInfo.playIndex = displaySafeIndex;
                                        }
                                    }
                                }
                            }
							
                            // 7. 关键修复：确保UI刷新 - 无论显示源和播放源是否相同，都要刷新UI
                            updateSeriesAdapterData(oldDisplayPlayIndex);

                            // 8. 关键修复：保存历史记录时使用临时变量确保正确性
                            // 创建临时VodInfo副本，确保保存时使用正确的播放源信息
                            VodInfo saveVodInfo = new VodInfo();
                            try {
                                // 深拷贝vodInfo的基本属性
                                saveVodInfo.setVideo(vodInfo.getVideo());
                                saveVodInfo.sourceKey = vodInfo.sourceKey;
                                saveVodInfo.seriesMap = vodInfo.seriesMap;
                                saveVodInfo.seriesFlags = vodInfo.seriesFlags;
                                saveVodInfo.playerCfg = vodInfo.playerCfg;
                                saveVodInfo.reverseSort = vodInfo.reverseSort;
                        
                                // 关键：保存时使用播放源的信息，而不是显示源
                                saveVodInfo.playFlag = vodInfo.currentPlayFlag;  // 使用播放源
                                saveVodInfo.playIndex = vodInfo.currentPlayIndex; // 使用播放索引
                                saveVodInfo.currentPlayFlag = vodInfo.currentPlayFlag;
                                saveVodInfo.currentPlayIndex = vodInfo.currentPlayIndex;
                        
                                // 恢复显示源状态，不影响UI
                                vodInfo.playFlag = originalDisplayFlag;
                        
                            } catch (Exception e) {
                                e.printStackTrace();
                                saveVodInfo = vodInfo;
                            }
                    
                            if (isPushUrl) {  //xuameng 判断推送内容 如是 不执行保存 播放成功后会自动保存
                                mHandler.post(mPushUrlRunnable); //xuameng 推送地址解析成功
                            }
                            if (!TextUtils.isEmpty(realUrl) && !realUrl.startsWith("push://")) {
                                final String saveSourceKey = firstsourceKey;
                                final VodInfo finalVodInfo = saveVodInfo;
                                HISTORY_EXECUTOR.execute(() -> insertVod(saveSourceKey, finalVodInfo)); //xuameng 历史保存用线程池 解决卡顿
                            }
                        }
                    } else if (event.obj instanceof JSONObject) {    //xuameng保存播放器配置
                        if (vodInfo == null) return;
                        vodInfo.playerCfg = ((JSONObject) event.obj).toString();
                        //保存历史
                        if (!TextUtils.isEmpty(realUrl) && !realUrl.startsWith("push://")) {
                            HISTORY_EXECUTOR.execute(() -> insertVod(firstsourceKey, vodInfo)); //xuameng 历史保存用线程池 解决卡顿
                        }
                    } else if (event.obj instanceof String) {
                        String url = event.obj.toString();
                        //设置更新播放地址
                        setTvPlayUrl(url);
                        realUrl = url;
                        if (url.startsWith("push://") && ApiConfig.get().getSource("push_agent") != null) {  //xuameng 如果是推送链接 通过sourceViewModel 改成"push_agent"源重新解析
                            App.showToastShort(VideoActivity.this, "正在解析推送地址！");
                            deleteOldSourceHistoryIfNeeded(firstsourceKey, "push_agent", vodInfo);  //xuameng 删除firstsourceKey存储历史因为源变成 push_agent了
                            loadDetailXu(url, "push_agent");  //通过sourceViewModel.getDetail方法去push头并更改源为push_agent 因为type 4源不支持解析
                            isPushUrl = true;
                        }
                    }
                }
            } else if (event.type == RefreshEvent.TYPE_QUICK_SEARCH_SELECT) {
                if (event.obj != null) {
                    Movie.Video video = (Movie.Video) event.obj;
                    vod_name = video.name; //xuameng 视频名称
                    vod_picture = video.pic; //xuameng 视频图片
                    loadDetailXu(video.id, video.sourceKey);
                }
            } else if (event.type == RefreshEvent.TYPE_QUICK_SEARCH_WORD_CHANGE) {
                if (event.obj != null) {
                    String word = (String) event.obj;
                    switchSearchWord(word);
                }
            } else if (event.type == RefreshEvent.TYPE_QUICK_SEARCH_RESULT) {
                try {
                    searchData(event.obj == null ? null : (AbsXml) event.obj);
                } catch (Exception e) {
                    searchData(null);
            }
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)              //xuameng远程推送
    public void pushVod(RefreshEvent event) {
        if (event.type == RefreshEvent.TYPE_PUSH_VOD) {
            if (event.obj != null) {
                List<String> data = (List<String>) event.obj;
                if (data == null || data.size() < 2) return;
                OkGo.getInstance().cancelTag("pushVod");
                OkGo.<String>post("http://" + data.get(0) + ":" + data.get(1) + "/action")
                        .tag("pushVod")
                        .params("id", vodId)
                        .params("sourceKey", sourceKey)
                        .params("do", "mirror")
                        .execute(new AbsCallback<String>() {
                            @Override
                            public String convertResponse(okhttp3.Response response) throws Throwable {
                                if (response.body() != null) {
                                    return response.body().string();
                                } else {
                                    App.showToastShort(VideoActivity.this, "推送失败，地址可能填写错误！");
                                    throw new IllegalStateException("网络请求错误");
                                }
                            }

                            @Override
                            public void onSuccess(Response<String> response) {
                                String r = response.body();
                                if ("mirrored".equals(r))
                                    App.showToastShort(VideoActivity.this, "推送成功！");
                                else
                                    App.showToastShort(VideoActivity.this, "推送失败，远端聚汇影视版本不支持！");
                            }

                            @Override
                            public void onError(Response<String> response) {
                                super.onError(response);
                                App.showToastShort(VideoActivity.this, "推送失败，地址可能填写错误！");
                            }
                        });
            }
        }
    }                //xuameng远程推送END

    private String searchTitle = "";
    private boolean hadQuickStart = false;
    private String quickSearchVodKey = "";
    private final List<Movie.Video> quickSearchData = new ArrayList<>();
    private final List<String> quickSearchWord = new ArrayList<>();
    private ExecutorService searchExecutorService = null;

    private void switchSearchWord(String word) {
        OkGo.getInstance().cancelTag("quick_search");
        quickSearchData.clear();
        searchTitle = word;
        searchResult();
    }

    private void startQuickSearch() {
        initCheckedSourcesForSearch();
        String currentVodKey = sourceKey + ":" + vodId;
        if (hadQuickStart && TextUtils.equals(quickSearchVodKey, currentVodKey))
            return;
        hadQuickStart = true;
        quickSearchVodKey = currentVodKey;
        pauseRunnable = null;
        OkGo.getInstance().cancelTag("quick_search");
        quickSearchWord.clear();
        searchTitle = mVideo.name;
        quickSearchData.clear();
        quickSearchWord.addAll(SearchHelper.splitWords(searchTitle));
        searchResult();
    }

    private void searchResult() {
        try {
            if (searchExecutorService != null) {
                searchExecutorService.shutdownNow();
                searchExecutorService = null;
            }
        } catch (Throwable th) {
            th.printStackTrace();
        }
        searchExecutorService = Executors.newFixedThreadPool(5);
        List<SourceBean> searchRequestList = new ArrayList<>();
        searchRequestList.addAll(ApiConfig.get().getSourceBeanList());
        SourceBean home = ApiConfig.get().getHomeSourceBean();
        searchRequestList.remove(home);
        searchRequestList.add(0, home);

        ArrayList<String> siteKey = new ArrayList<>();
        for (SourceBean bean : searchRequestList) {
            if (!bean.isSearchable() || !bean.isQuickSearch()) {
                continue;
            }
            if (mCheckSources != null && !mCheckSources.containsKey(bean.getKey())) {
                continue;
            }
            siteKey.add(bean.getKey());
        }
        for (String key : siteKey) {
            searchExecutorService.execute(new Runnable() {
                @Override
                public void run() {
                    sourceViewModel.getQuickSearch(key, searchTitle);
                }
            });
        }
    }

    private void searchData(AbsXml absXml) {
        if (absXml != null && absXml.movie != null && absXml.movie.videoList != null && absXml.movie.videoList.size() > 0) {
            List<Movie.Video> data = new ArrayList<>();
            for (Movie.Video video : absXml.movie.videoList) {
                // 去除当前相同的影片
                if (video.sourceKey.equals(sourceKey) && video.id.equals(vodId))
                    continue;
                data.add(video);
            }
            quickSearchData.addAll(data);
            EventBus.getDefault().post(new RefreshEvent(RefreshEvent.TYPE_QUICK_SEARCH, data));
        }
    }


    private void insertVod(String sourceKey, VodInfo vodInfo) {   //xuameng 更新保存逻辑修复 历史记录不正确
        try {
            // 优先使用当前播放源的信息来获取剧集名称
            String playFlagForNote;
            int playIndexForNote;
        
            if (vodInfo.currentPlayFlag != null && vodInfo.currentPlayIndex >= 0) {
                // 使用当前播放源的信息
                playFlagForNote = vodInfo.currentPlayFlag;
                playIndexForNote = vodInfo.currentPlayIndex;
            } else {
                // 兼容旧版：使用显示源的信息
                playFlagForNote = vodInfo.playFlag;
                playIndexForNote = vodInfo.playIndex;
            }
        
            VodInfo.VodSeries noteSeries = currentSeries(playFlagForNote, playIndexForNote);
            if (noteSeries != null) {
                vodInfo.playNote = noteSeries.name;
            } else {
                vodInfo.playNote = "";
            }
        } catch (Throwable th) {
            vodInfo.playNote = "";
        }
        RoomDataManger.insertVodRecord(sourceKey, vodInfo);
        HawkConfig.saveHistory = true;   //xuameng判断存储历史记录
        EventBus.getDefault().post(new RefreshEvent(RefreshEvent.TYPE_HISTORY_REFRESH));
    }


    @Override
    protected void onDestroy() {
        isActivityDestroyed = true;
        HawkConfig.saveHistory = false;  //xuameng判断存储历史记录
        try {
            if (searchExecutorService != null) {
                searchExecutorService.shutdownNow();
                searchExecutorService = null;
            }
        } catch (Throwable th) {
            th.printStackTrace();
        }
        if (mHandler != null) {
            mHandler.removeCallbacksAndMessages(null);
        }
        if (mFocusHandler != null) {
            mFocusHandler.removeCallbacksAndMessages(null);
        }
        if (mGlobalFocusChangeListener != null && mGridView != null && mGridView.getViewTreeObserver() != null && mGridView.getViewTreeObserver().isAlive()) {
            mGridView.getViewTreeObserver().removeOnGlobalFocusChangeListener(mGlobalFocusChangeListener);
            mGlobalFocusChangeListener = null;
        }
        OkGo.getInstance().cancelTag("fenci");
        OkGo.getInstance().cancelTag("detail");
        OkGo.getInstance().cancelTag("quick_search");
        OkGo.getInstance().cancelTag("pushVod");      //XUAMENG远程推送
        OkGo.getInstance().cancelTag("lrc_load");  //xuameng 歌词加载
        releasePlayFragment();
        EventBus.getDefault().unregister(this);
        super.onDestroy();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putBoolean(STATE_FULL_WINDOWS, fullWindows);
        super.onSaveInstanceState(outState);
    }

    @Override
    public void onBackPressed() {
        if (fullWindows) {
            if (playFragment != null && playFragment.onBackPressed()) return;//xuameng上一级交给VODController控制
            exitFullPreview();
            switchToPlayingSourceAndScroll();   //xuameng滚动到当前剧集
            return;
        }
        else if (seriesSelect) {
            //xuameng 退出全屏后焦点在选集上时再按返回键解锁全部焦点
            mUnlockAllFocus();  //解锁全部焦点
            if (seriesFlagFocus != null && !seriesFlagFocus.isFocused()) {
               // seriesFlagFocus.requestFocus();
                switchTomGridViewFlag();  //xuameng 自动滚动到当前播放源
                return;
            }else {
                tvPlay.requestFocus();        //xuameng修复播放退出到小窗口后再按返回键直接退出的问题，跳转到播放
                return;
            }
        }
        else if (showPreview && playFragment != null) {    //xuameng如果显示小窗口播放就释放视频，修复退出还显示暂停图标等图标的BUG
            try {
                playFragment.setPlayTitle(false);
                playFragment.setExitingPreview(true);
                playFragment.pauseForHidden();
            } catch (Throwable th) {
                th.printStackTrace();
            }
        }
        App.HideToast();
        if (mHandler != null) {
            mHandler.removeCallbacksAndMessages(null);
        }
        super.onBackPressed();
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        if (event != null && playFragment != null && fullWindows) {
            if (playFragment.dispatchKeyEvent(event)) {
                return true;
            }
        }
        return super.dispatchKeyEvent(event);
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (event != null && playFragment != null && fullWindows) {
            if (playFragment.onKeyDown(keyCode,event)) {
                return true;
            }
        }
        //xuameng 拿不到焦点时的兜底：只在锁定卡住、且列表已静止时才开闸
        if (!fullWindows
                && isDpadKey(keyCode)
                && getCurrentFocus() != null
                && mGridFocusHolding                    // 只在锁定未结束时兜底
                && mGridView != null
                && mGridView.getVisibility() == View.VISIBLE
                && !mGridView.isComputingLayout()
                && !mGridView.isScrolling()             // 静止时才开，避免在重排空档开闸
                && mGridView.hasFocus()) {              // 焦点已在网格上才开，杜绝无焦点开闸
            mUnlockAllFocus();  //解锁全部焦点
        } else if (!fullWindows && isDpadKey(keyCode) && tvCollect != null //xuameng 兜底 B：网格不可见（空列表/被隐藏）时，方向键本来没有落点，给底部按键一条出路
                && tvCollect.getVisibility() == View.VISIBLE
                && (mGridView == null || mGridView.getVisibility() != View.VISIBLE)) {
            mUnlockAllFocus();  //解锁全部焦点
        }
        if (vodInfo == null || vodInfo.seriesMap == null || vodInfo.playFlag == null) {
            return super.onKeyDown(keyCode, event);
        }
        if (!fullWindows 
                && keyCode == KeyEvent.KEYCODE_MENU
                && mGridView != null 
                && mGridView.getVisibility() == View.VISIBLE 
                && !mGridView.isComputingLayout()
                && !mGridView.isScrolling()
                && vodInfo.seriesMap != null 
                && vodInfo.seriesMap.size() > 0){
            holdFocusOnGrid();  //xuameng焦点锁定控制
            switchToPlayingSourceAndScroll();   //xuameng长按播放滚动
            App.showToastShort(VideoActivity.this, "已滚动到当前播放剧集！");
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    public boolean onKeyUp(int keyCode, KeyEvent event) {
        if (event != null && playFragment != null && fullWindows) {
            if (playFragment.onKeyUp(keyCode,event)) {
                return true;
            }
        }
        return super.onKeyUp(keyCode, event);
    }

    // preview
    VodInfo previewVodInfo = null;
    boolean fullWindows = false;
    ViewGroup.LayoutParams windowsPreview = null;
    ViewGroup.LayoutParams windowsFull = null;

    void enterFullPreview() {
        setFullPreview(true);
        setMusicImageSize(true); //xuameng 音柱、音乐图标全屏与小窗口时大小变化
    }

    void exitFullPreview() {
        setFullPreview(false);
        setMusicImageSize(false); //xuameng 音柱、音乐图标全屏与小窗口时大小变化
    }

    void setFullPreview(boolean full) {
        if (windowsPreview == null) {
            windowsPreview = llPlayerFragmentContainer.getLayoutParams();
        }
        if (windowsFull == null) {
            windowsFull = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        }
        fullWindows = full;
        llPlayerFragmentContainer.setVisibility(fullWindows || showPreview ? View.VISIBLE : View.GONE);
        llPlayerFragmentContainer.setLayoutParams(fullWindows ? windowsFull : windowsPreview);
        llPlayerFragmentContainerBlock.setVisibility(!fullWindows && showPreview ? View.VISIBLE : View.GONE);
        mGridView.setVisibility(fullWindows ? View.GONE : View.VISIBLE);
        mGridViewFlag.setVisibility(fullWindows ? View.GONE : View.VISIBLE);
        mSeriesGroupView.setVisibility(fullWindows ? View.GONE : View.VISIBLE);

        if (fullWindows){
            if (playFragment != null) playFragment.isFullPreview(true);   //xuameng 非小窗口模式返回后播放BUG
            //xuameng全屏下禁用详情页所有焦点
            setDetailButtonsFocusable(false);
            setSideListsFocusable(false);
        } else {
            if (playFragment != null) playFragment.isFullPreview(false);   //xuameng 非小窗口模式返回后播放BUG
            //xuameng焦点锁定控制
            holdFocusOnGrid();
        }

        if (!showPreview && !fullWindows && playFragment != null) {    //xuameng如果不显示小窗口就释放视频，修复退出还显示暂停图标等图标的BUG
            try {
                playFragment.pauseForHidden();
                isPushUrl = false;
            } catch (Throwable th) {
                th.printStackTrace();
            }
            return;
        }
        toggleSubtitleTextSize();
    }

    void ensurePlayFragment() {
        if (playFragment != null) return;
        playFragment = new PlayFragment();
        getSupportFragmentManager().beginTransaction().add(R.id.previewPlayer, playFragment).commitNowAllowingStateLoss();
    }

    void releasePlayFragment() {
        if (playFragment == null) return;
        getSupportFragmentManager().beginTransaction().remove(playFragment).commitNowAllowingStateLoss();
        playFragment = null;
    }

    void toggleSubtitleTextSize() {
        int subtitleTextSize  = SubtitleHelper.getTextSize(this);
        if (!fullWindows) {
            subtitleTextSize *= 0.5;
        }else{
            EventBus.getDefault().post(new RefreshEvent(RefreshEvent.TYPE_PAUSE_VOD, ""));   //xuameng 全屏时如果是暂停状态就显示暂停图标
        }
        EventBus.getDefault().post(new RefreshEvent(RefreshEvent.TYPE_SUBTITLE_SIZE_CHANGE, subtitleTextSize));
    }

    //xuameng 音柱、音乐图标全屏与小窗口时大小变化
    void setMusicImageSize(boolean full) {
        llPlayerFragmentContainer.post(() -> {
            if (playFragment != null) {
                playFragment.updateVisualizerSize(full);   //xuameng 音柱全屏与小窗口时大小变化
                playFragment.updateMusicLogoSize(full);   //xuameng 音柱全屏与小窗口时大小变化
            }
        });
    }

    public PlayFragment getPlayFragment() {  //xuameng /media方法
        return playFragment;
    }

    private void setTvPlayUrl(String url){
      if (TextUtils.isEmpty(url)) {
          url = "聚汇影视提示您：播放地址为空！";
      }	
      setTextShow(tvPlayUrl, "播放地址：", url);
    }

    //xuameng 优化后的UI刷新方法
    public void updateSeriesAdapterData(int oldPlayIndex) {
        if (vodInfo == null || vodInfo.seriesMap == null || vodInfo.playFlag == null) {  //XUAMENG 防空
            return;
        }
        if (seriesAdapter != null && vodInfo.seriesMap.containsKey(vodInfo.playFlag)) {
            // 使用递归重试机制确保安全执行
            postDelayedWithRetry(oldPlayIndex);
        }
    }

    private void postDelayedWithRetry(final int oldPlayIndex) {
        if (mGridView == null) return;
        if (mGridViewLayoutMgr == null) {
            if (mPostRetryCount++ >= MAX_POST_RETRY) { mPostRetryCount = 0; return; }
            // 如果LayoutManager或GridView为空，延迟重试
            mGridView.postDelayed(new Runnable() {
                @Override
                public void run() {
                    postDelayedWithRetry(oldPlayIndex); // 递归调用重试
                }
            }, 20); // 延迟20ms重试
            return;
        }
        mPostRetryCount = 0;
		
        // 确保在主线程中执行
        if (vodInfo != null && vodInfo.playFlag != null) {
            // 执行数据更新
            if (seriesAdapter != null && vodInfo.seriesMap.containsKey(vodInfo.playFlag)) {
                //holdFocusOnGrid(); //xuameng焦点锁定控制 如果要滚动并选中当前剧集取消注释
                // xuameng给没有名字的剧集补一个默认名称（换集只刷新变化项，避免整表重绑导致焦点跳动）
                bindSeriesDataIfNeeded(fillSeriesName(vodInfo.seriesMap.get(vodInfo.playFlag)), oldPlayIndex);
                //switchToPlayingSourceAndScroll(); //xuameng 支持跨源滚动到当前剧集 如果要滚动并选中当前剧集取消注释
            }
        }
    }

    private void switchToPlayingSourceAndScroll() {   //xuameng 支持跨源滚动到当前剧集
        if (vodInfo == null || vodInfo.seriesMap == null || vodInfo.playFlag == null) {  //XUAMENG 防空
            return;
        }
        // 1. 检查当前显示源是否是正在播放的源
        if (vodInfo != null && vodInfo.currentPlayFlag != null && !vodInfo.playFlag.equals(vodInfo.currentPlayFlag)) {
            // 当前显示源不是播放源，需要切换回播放源
        
            // 1.1 保存旧的显示源
            String oldFlag = vodInfo.playFlag;
        
            // 1.2 清除旧显示源的高亮状态
            if (vodInfo.seriesMap.containsKey(oldFlag) && vodInfo.playIndex < vodInfo.seriesMap.get(oldFlag).size()) {
                vodInfo.seriesMap.get(oldFlag).get(vodInfo.playIndex).selected = false;
            }
        
            // 1.3 切换到播放源
            vodInfo.playFlag = vodInfo.currentPlayFlag;

            // 1.4 源列表高亮唯一化：除播放源外全部取消选中，避免残留旧高亮出现两个高亮
            seriesFlagAdapter.setSelectedFlag(vodInfo.playFlag);

            // 1.5 设置播放源在源列表中的选中状态
            for (int i = 0; i < vodInfo.seriesFlags.size(); i++) {
                VodInfo.VodSeriesFlag flag = vodInfo.seriesFlags.get(i);
                if (flag.name.equals(vodInfo.playFlag)) {
                    // 滚动源列表到播放源位置
                    mGridViewFlag.scrollToPosition(i);
                    break;
                }
            }
        }
    
        // 2. xuameng焦点锁定控制
        holdFocusOnGrid();
    
        // 3. 自动滚动与选择播放剧集
        safeRefreshListAndsafeSelectMGridView(); 
    }

    private void safeRefreshListAndsafeSelectMGridView() {      //xuameng 自动滚动与选择播放剧集
        if (fullWindows) return;
        safeRefreshList();   //xuameng返回键、长按播放刷新滚动到剧集
        mGridView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                if (newState == mGridView.SCROLL_STATE_IDLE) {  
                    // mGridView.requestFocus();
                    safeSelectMGridView(vodInfo.playIndex);
                    mGridView.removeOnScrollListener(this);    //xuameng删除滚动监听
                }
            }
        });
        safeSelectMGridView(vodInfo.playIndex); //xuameng立即检查是否需要直接执行选择（避免滚动不触发）
    }

    private void switchTomGridViewFlag() {  //xuameng 自动滚动到当前播放源
        // 1. 检查当前显示源是否是正在播放的源
        if (vodInfo != null && vodInfo.currentPlayFlag != null && !vodInfo.playFlag.equals(vodInfo.currentPlayFlag)) {
            // 当前显示源不是播放源，需要切换回播放源
    
            // 1.1 保存旧的显示源
            String oldFlag = vodInfo.playFlag;
    
            // 1.2 清除旧显示源的高亮状态
            if (vodInfo.seriesMap.containsKey(oldFlag) && vodInfo.playIndex < vodInfo.seriesMap.get(oldFlag).size()) {
                vodInfo.seriesMap.get(oldFlag).get(vodInfo.playIndex).selected = false;
            }
    
            // 1.3 切换到播放源
            vodInfo.playFlag = vodInfo.currentPlayFlag;
    
            // 1.4 源列表高亮唯一化：除播放源外全部取消选中，避免残留旧高亮出现两个高亮
            seriesFlagAdapter.setSelectedFlag(vodInfo.playFlag);
    
            // 1.5 设置播放源在源列表中的选中状态
            for (int i = 0; i < vodInfo.seriesFlags.size(); i++) {
                VodInfo.VodSeriesFlag flag = vodInfo.seriesFlags.get(i);
                if (flag.name.equals(vodInfo.playFlag)) {
                    // 滚动源列表到播放源位置
                    mGridViewFlag.scrollToPosition(i);
                    // 选中源列表到播放源位置
                    final int finalScrollPosition = i; // 创建一个 final 局部变量副本
                    mGridViewFlag.addOnScrollListener(new RecyclerView.OnScrollListener() {
                        @Override
                        public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                            super.onScrollStateChanged(recyclerView, newState);
                            if (newState == mGridViewFlag.SCROLL_STATE_IDLE) {
                                safeSelectMGridViewFlag(finalScrollPosition);
                                mGridViewFlag.removeOnScrollListener(this);
                            }
                        }
                    });
                    // 如果当前没有滚动且没有计算布局，则直接执行选择
                    safeSelectMGridViewFlag(finalScrollPosition);
                    break;
                }
            }
        
        } else if (vodInfo != null && vodInfo.currentPlayFlag != null) {
            // 如果已经在播放源，只需要确保选中状态正确
            for (int i = 0; i < vodInfo.seriesFlags.size(); i++) {
                VodInfo.VodSeriesFlag flag = vodInfo.seriesFlags.get(i);
                if (flag.name.equals(vodInfo.currentPlayFlag)) {
                    mGridViewFlag.scrollToPosition(i);
                    // 选中源列表到播放源位置
                    final int finalScrollPosition = i; // 创建一个 final 局部变量副本
                    mGridViewFlag.addOnScrollListener(new RecyclerView.OnScrollListener() {
                        @Override
                        public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                            super.onScrollStateChanged(recyclerView, newState);
                            if (newState == mGridViewFlag.SCROLL_STATE_IDLE) {
                                safeSelectMGridViewFlag(finalScrollPosition);
                                mGridViewFlag.removeOnScrollListener(this);
                            }
                        }
                    });
    
                    // 如果当前没有滚动且没有计算布局，则直接执行选择
                    safeSelectMGridViewFlag(finalScrollPosition);
                    break;
                }
            }
        }
    }

    /**
     * xuameng删除指定源的历史记录（当源发生变更时使用）
     * 例如：从原始源切换到 push_agent 源时，清理原始源的历史记录
     *
     * @param oldSourceKey 原始源键（要删除记录的源）
     * @param vodInfo      当前的视频信息对象
     */
    private void deleteOldSourceHistoryIfNeeded(String oldSourceKey, String newSourceKey, VodInfo vodInfo) {
        // 检查源是否发生变化
        if (vodInfo != null && oldSourceKey != null && newSourceKey != null 
                && !oldSourceKey.equals(newSourceKey)) {
            try {
                // 删除旧源的历史记录
                RoomDataManger.deleteVodRecord(oldSourceKey, vodInfo);
            
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private Runnable mPushUrlRunnable = new Runnable() {  //xuameng 推送地址
        @Override
        public void run() {
            if (isActivityDestroyed) return;
            showSuccess();
            App.showToastShort(VideoActivity.this, "推送地址换源解析成功！");
            isPushUrl = false;
        }
    };

    private static final ExecutorService HISTORY_EXECUTOR = //xuameng 历史保存用线程池 解决卡顿
            Executors.newSingleThreadExecutor(r -> {
                Thread t = new Thread(r, "history-writer");
                t.setPriority(Thread.NORM_PRIORITY - 1);
                return t;
            });

}
