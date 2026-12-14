package com.github.tvbox.osc.ui.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.BounceInterpolator;
import android.view.MotionEvent;
import android.view.ViewConfiguration;
import android.widget.LinearLayout;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;   //xuameng 手机滑动刷新页面
import com.github.tvbox.osc.base.App; //xuameng toast
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.github.tvbox.osc.R;
import com.github.tvbox.osc.api.ApiConfig;
import com.github.tvbox.osc.base.BaseLazyFragment;
import com.github.tvbox.osc.bean.Movie;
import com.github.tvbox.osc.bean.VodInfo;
import com.github.tvbox.osc.cache.RoomDataManger;
import com.github.tvbox.osc.event.ServerEvent;
import com.github.tvbox.osc.ui.activity.CollectActivity;
import com.github.tvbox.osc.ui.activity.DetailActivity;
import com.github.tvbox.osc.ui.activity.FastSearchActivity;
import com.github.tvbox.osc.ui.activity.HistoryActivity;
import com.github.tvbox.osc.ui.activity.LivePlayActivity;
import com.github.tvbox.osc.ui.activity.PushActivity;
import com.github.tvbox.osc.ui.activity.SearchActivity;
import com.github.tvbox.osc.ui.activity.SettingActivity;
import com.github.tvbox.osc.ui.adapter.HomeHotVodAdapter;
import com.github.tvbox.osc.ui.adapter.HomeHotVodAdapterXu; //xuameng首页单行
import com.github.tvbox.osc.ui.dialog.xuamengAboutDialog;
import com.github.tvbox.osc.util.FastClickCheckUtil;
import com.github.tvbox.osc.util.DefaultConfig; //xuameng长按许大师制作重启APP
import com.github.tvbox.osc.ui.activity.HomeActivity; //xuameng长按历史键重新载入主页数据
import com.github.tvbox.osc.util.ImgUtilHot;

import com.github.tvbox.osc.util.HawkConfig;
import com.github.tvbox.osc.util.UA;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.lzy.okgo.OkGo;
import com.lzy.okgo.callback.AbsCallback;
import com.lzy.okgo.model.Response;
import com.orhanobut.hawk.Hawk;
import com.owen.tvrecyclerview.widget.TvRecyclerView;
import com.owen.tvrecyclerview.widget.V7GridLayoutManager;
import com.owen.tvrecyclerview.widget.V7LinearLayoutManager;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import com.github.tvbox.osc.util.FileUtils; //xuameng 清缓存
import java.io.File; //xuameng 清缓存

import android.text.TextUtils;  //xuameng 接口action方法判断
import com.github.tvbox.osc.viewmodel.SourceViewModel;  //xuameng 接口action方法判断
import androidx.lifecycle.Observer; //xuameng 接口action方法判断
import androidx.lifecycle.ViewModelProvider; //xuameng 接口action方法判断
import org.json.JSONObject; //xuameng 接口action方法判断

/**
 * @author xuameng
 * @date :2026/05/28
 * @description:   接口action方式支持
 * @2026/12/14 加热播、推荐默认列表解决列表为空难看
 */
public class UserFragment extends BaseLazyFragment implements View.OnClickListener {
    private LinearLayout tvLive;
    private LinearLayout tvSearch;
    private LinearLayout tvSetting;
    private LinearLayout tvHistory;
    private LinearLayout tvCollect;
    private LinearLayout tvPush;
    public static HomeHotVodAdapter homeHotVodAdapter;
    public static HomeHotVodAdapterXu homeHotVodAdapterxu; //xuameng首页单行
    private SourceViewModel sourceViewModel;  //xuameng 接口action方法判断
    private List<Movie.Video> homeSourceRec;
    public static TvRecyclerView tvHotList1;
    public static TvRecyclerView tvHotList2; //xuameng首页单行
    private ImgUtilHot.Style style; //xuameng 图片样式

    private float pullRefreshStartX;   //xuameng 手机滑动刷新页面
    private float pullRefreshStartY;  //xuameng 手机滑动刷新页面
    private boolean pullRefreshStartAtTop = false;  //xuameng 手机滑动刷新页面
    private boolean pullRefreshReady = false;  //xuameng 手机滑动刷新页面
    private int pullRefreshThreshold = 0;  //xuameng 手机滑动刷新页面

    public static UserFragment newInstance() {
        return new UserFragment();
    }

    public static UserFragment newInstance(List<Movie.Video> recVod) {
        return new UserFragment().setArguments(recVod);
    }

    public UserFragment setArguments(List<Movie.Video> recVod) {
        this.homeSourceRec = recVod;
        return this;
    }

    @Override
    protected void onFragmentResume() {
        if (Hawk.get(HawkConfig.HOME_REC_STYLE, false)) {
            tvHotList1.setVisibility(View.VISIBLE);
            tvHotList2.setVisibility(View.GONE);
            tvHotList1.setHasFixedSize(true);
            int spanCount = 5;
            if(isFolederMode()){  //xuameng 增加判断如果style 为 list 就显示文件夹样式
                tvHotList1.setLayoutManager(new V7LinearLayoutManager(this.mContext, 1, false));
            }else{
                if (style != null && Hawk.get(HawkConfig.HOME_REC, HawkConfig.DEFAULT_HOME_REC) == 1) {
                    spanCount = ImgUtilHot.spanCountByStyle(style, spanCount);
                }
                tvHotList1.setLayoutManager(new V7GridLayoutManager(this.mContext, spanCount));
            }
        } else {
            tvHotList1.setVisibility(View.GONE);
            tvHotList2.setVisibility(View.VISIBLE);
            if(isFolederMode()){  //xuameng 增加判断如果style 为 list 就显示文件夹样式
                tvHotList2.setLayoutManager(new V7LinearLayoutManager(this.mContext, 1, false));
            }
            //	tvHotList2.setHasFixedSize(true);      //xuameng不想显示单行
            //    tvHotList2.setLayoutManager(new V7GridLayoutManager(this.mContext, 5));
        }
        super.onFragmentResume();
        if (Hawk.get(HawkConfig.HOME_REC, HawkConfig.DEFAULT_HOME_REC) == 2) {
            List<VodInfo> allVodRecord = RoomDataManger.getAllVodRecord(Integer.MAX_VALUE); //xuameng首页历史条数   //xuameng 历史记录返回条数
            List<Movie.Video> vodList = new ArrayList<>();
            for (VodInfo vodInfo : allVodRecord) {
                Movie.Video vod = new Movie.Video();
                vod.id = vodInfo.id;
                vod.sourceKey = vodInfo.sourceKey;
                vod.name = vodInfo.name;
                vod.pic = vodInfo.pic;
                if (vodInfo.playNote != null && !vodInfo.playNote.isEmpty())
                    vod.note = "上次看到" + vodInfo.playNote;
                vodList.add(vod);
            }
            if (!Hawk.get(HawkConfig.HOME_REC_STYLE, false)) {
                homeHotVodAdapterxu.setNewData(vodList); //xuameng首页多行
            } else {
                homeHotVodAdapter.setNewData(vodList); //xuameng首页单行
            }
        }
    }

    @Override
    protected int getLayoutResID() {
        return R.layout.fragment_user;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        TvRecyclerView hotList1 = view.findViewById(R.id.tvHotList1);
        TvRecyclerView hotList2 = view.findViewById(R.id.tvHotList2);
        if (hotList1 != null && hotList1.getLayoutManager() == null || hotList2 != null && hotList2.getLayoutManager() == null) {
            if (Hawk.get(HawkConfig.HOME_REC_STYLE, false)) {
                tvHotList1.setVisibility(View.VISIBLE);
                tvHotList2.setVisibility(View.GONE);
                tvHotList1.setHasFixedSize(true);
                int spanCount = 5;
                if(isFolederMode()){  //xuameng 增加判断如果style 为 list 就显示文件夹样式
                    tvHotList1.setLayoutManager(new V7LinearLayoutManager(this.mContext, 1, false));
                }else{
                    if (style != null && Hawk.get(HawkConfig.HOME_REC, HawkConfig.DEFAULT_HOME_REC) == 1) {
                        spanCount = ImgUtilHot.spanCountByStyle(style, spanCount);
                    }
                    tvHotList1.setLayoutManager(new V7GridLayoutManager(this.mContext, spanCount));
                }
            } else {
                tvHotList1.setVisibility(View.GONE);
                tvHotList2.setVisibility(View.VISIBLE);
                if(isFolederMode()){  //xuameng 增加判断如果style 为 list 就显示文件夹样式
                    tvHotList2.setLayoutManager(new V7LinearLayoutManager(this.mContext, 1, false));
                }
            }
        }
    }

    @Override
    protected void init() {
        EventBus.getDefault().register(this);
        sourceViewModel = new ViewModelProvider(this).get(SourceViewModel.class);
        tvLive = findViewById(R.id.tvLive);
        tvSearch = findViewById(R.id.tvSearch);
        tvSetting = findViewById(R.id.tvSetting);
        tvCollect = findViewById(R.id.tvFavorite);
        tvHistory = findViewById(R.id.tvHistory);
        tvPush = findViewById(R.id.tvPush);
        tvLive.setOnClickListener(this);
        tvSearch.setOnClickListener(this);
        tvSetting.setOnClickListener(this);
        tvHistory.setOnClickListener(this);
        tvPush.setOnClickListener(this);
        tvCollect.setOnClickListener(this);
        tvLive.setOnFocusChangeListener(focusChangeListener);
        tvSearch.setOnFocusChangeListener(focusChangeListener);
        tvSetting.setOnFocusChangeListener(focusChangeListener);
        tvHistory.setOnFocusChangeListener(focusChangeListener);
        tvPush.setOnFocusChangeListener(focusChangeListener);
        tvCollect.setOnFocusChangeListener(focusChangeListener);
        tvHotList1 = findViewById(R.id.tvHotList1);
        tvHotList2 = findViewById(R.id.tvHotList2);
        //if (Hawk.get(HawkConfig.HOME_REC, 0) == 1 && homeSourceRec != null) {
        if (Hawk.get(HawkConfig.HOME_REC, HawkConfig.DEFAULT_HOME_REC) == 1) {  //xuameng 无论推荐有没有数据
            style = ImgUtilHot.initStyle();
        }

        initPullRefresh();  //xuameng 手机滑动刷新页面
        View root = getView();
        if (root != null) {
            root.setOnTouchListener((v, event) ->
                    handlePullRefreshTouch(v, event));
        }

        tvHotList1.addOnItemTouchListener(new RecyclerView.OnItemTouchListener() {   //xuameng 手机滑动刷新页面
            @Override
            public boolean onInterceptTouchEvent(@NonNull RecyclerView rv, @NonNull MotionEvent e) {
                return handlePullRefreshTouch(rv, e);
            }

            @Override
            public void onTouchEvent(@NonNull RecyclerView rv, @NonNull MotionEvent e) {}

            @Override
            public void onRequestDisallowInterceptTouchEvent(boolean disallowIntercept) {}
        });

        tvHotList2.addOnItemTouchListener(new RecyclerView.OnItemTouchListener() {   //xuameng 手机滑动刷新页面
            @Override
            public boolean onInterceptTouchEvent(@NonNull RecyclerView rv, @NonNull MotionEvent e) {
                return handlePullRefreshTouch(rv, e);
            }

            @Override
            public void onTouchEvent(@NonNull RecyclerView rv, @NonNull MotionEvent e) {}

            @Override
            public void onRequestDisallowInterceptTouchEvent(boolean disallowIntercept) {}
        });

        homeHotVodAdapter = new HomeHotVodAdapter(isFolederMode(), style);   //xuameng 增加传入isFolederMode style为list为true
        homeHotVodAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                if (ApiConfig.get().getSourceBeanList().isEmpty()){
                    App.showToastShort(mContext, "没有可用源！");
                    return;
                }
                Movie.Video vod = ((Movie.Video) adapter.getItem(position));

                if (Hawk.get(HawkConfig.HOME_REC, HawkConfig.DEFAULT_HOME_REC) == 1 && homeSourceRec != null && !TextUtils.isEmpty(vod.action)) {  //xuameng 接口action方法判断
                    sourceViewModel.action(vod.sourceKey, vod.action);
                    return;
                }
                // takagen99: CHeck if in Delete Mode
                if (!TextUtils.isEmpty(vod.id) && Hawk.get(HawkConfig.HOME_REC, HawkConfig.DEFAULT_HOME_REC) == 2 && HawkConfig.hotVodDelete) {
                    homeHotVodAdapter.remove(position);
                    VodInfo vodInfo = RoomDataManger.getVodInfo(vod.sourceKey, vod.id);
                    RoomDataManger.deleteVodRecord(vod.sourceKey, vodInfo);
                    App.showToastShort(mContext, "已删除当前记录！");
                } else if (!TextUtils.isEmpty(vod.id)) { //xuameng 修复首页聚汇推荐单击不能搜索的问题
                    Bundle bundle = new Bundle();
                    bundle.putString("id", vod.id);
                    bundle.putString("sourceKey", vod.sourceKey);
                    //if (vod.id.startsWith("msearch:")) {  xuameng 改成只要有folder就是有下一级直接搜索
                    if (vod.id.startsWith("msearch:") || (vod.tag != null && (vod.tag.equals("folder") || vod.tag.equals("cover")))) {
                        bundle.putString("title", vod.name);
                        if (Hawk.get(HawkConfig.FAST_SEARCH_MODE, false)) {
                            jumpActivity(FastSearchActivity.class, bundle);
                        } else {
                            jumpActivity(SearchActivity.class, bundle);
                        }
                    } else {
                        bundle.putString("title", vod.name);
                        bundle.putString("picture", vod.pic);
                        jumpActivity(DetailActivity.class, bundle);
                    } //xuameng 修复首页聚汇推荐单击不能搜索的问题结束
                } else {
                    Intent newIntent;
                    if (Hawk.get(HawkConfig.FAST_SEARCH_MODE, false)) {
                        newIntent = new Intent(mContext, FastSearchActivity.class);
                    } else {
                        newIntent = new Intent(mContext, SearchActivity.class);
                    }
                    newIntent.putExtra("title", vod.name);
                    newIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    mActivity.startActivity(newIntent);
                }
            }
        });

        homeHotVodAdapterxu = new HomeHotVodAdapterXu(isFolederMode(), style);  //xuameng 增加传入isFolederMode style为list为true
        homeHotVodAdapterxu.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() { //xuameng首页单行
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                if (ApiConfig.get().getSourceBeanList().isEmpty()){
                    App.showToastShort(mContext, "没有可用源！");
                    return;
                }
                Movie.Video vod = ((Movie.Video) adapter.getItem(position));

                if (Hawk.get(HawkConfig.HOME_REC, HawkConfig.DEFAULT_HOME_REC) == 1 && homeSourceRec != null && !TextUtils.isEmpty(vod.action)) {  //xuameng 接口action方法判断
                    sourceViewModel.action(vod.sourceKey, vod.action);
                    return;
                }
                // takagen99: CHeck if in Delete Mode
                if (!TextUtils.isEmpty(vod.id) && Hawk.get(HawkConfig.HOME_REC, HawkConfig.DEFAULT_HOME_REC) == 2 && HawkConfig.hotVodDelete) {
                    homeHotVodAdapterxu.remove(position);
                    VodInfo vodInfo = RoomDataManger.getVodInfo(vod.sourceKey, vod.id);
                    RoomDataManger.deleteVodRecord(vod.sourceKey, vodInfo);
                    App.showToastShort(mContext, "已删除当前记录！");
                } else if (!TextUtils.isEmpty(vod.id)) { //xuameng 修复首页聚汇推荐单击不能搜索的问题
                    Bundle bundle = new Bundle();
                    bundle.putString("id", vod.id);
                    bundle.putString("sourceKey", vod.sourceKey);
                    if (vod.id.startsWith("msearch:")) {
                        bundle.putString("title", vod.name);
                        if (Hawk.get(HawkConfig.FAST_SEARCH_MODE, false)) {
                            jumpActivity(FastSearchActivity.class, bundle);
                        } else {
                            jumpActivity(SearchActivity.class, bundle);
                        }
                    } else {
                        bundle.putString("picture", vod.pic); //xuameng某些网站图片部显示
                        jumpActivity(DetailActivity.class, bundle);
                    } //xuameng 修复首页聚汇推荐单击不能搜索的问题结束
                } else {
                    Intent newIntent;
                    if (Hawk.get(HawkConfig.FAST_SEARCH_MODE, false)) {
                        newIntent = new Intent(mContext, FastSearchActivity.class);
                    } else {
                        newIntent = new Intent(mContext, SearchActivity.class);
                    }
                    newIntent.putExtra("title", vod.name);
                    newIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    mActivity.startActivity(newIntent);
                }
            }
        });
        //xuameng : start
        findViewById(R.id.tvHistory).setOnLongClickListener(new View.OnLongClickListener() { //xuameng长按历史键重载主页数据
            @Override
            public boolean onLongClick(View v) {
                FastClickCheckUtil.check(v);
                if (mActivity instanceof HomeActivity) {
                    ((HomeActivity) mActivity).refreshHome(false);
                    App.showToastShort(mContext, "主页刷新！");
                }
                return true;
            }
        });

        findViewById(R.id.tvSearch).setOnLongClickListener(new View.OnLongClickListener() { //xuameng长按搜索键刷新主页数据
            @Override
            public boolean onLongClick(View v) {
                FastClickCheckUtil.check(v);
                if (mActivity instanceof HomeActivity) {
                    ((HomeActivity) mActivity).refreshHomeSort();
                    App.showToastShort(mContext, "重载数据！");
                }
                return true;
            }
        });

        findViewById(R.id.tvPush).setOnLongClickListener(new View.OnLongClickListener() { //xuameng长按推送键清空缓存并重载主页数据
            @Override
            public boolean onLongClick(View v) {
                FastClickCheckUtil.check(v);
                if (mActivity instanceof HomeActivity) {
                    ((HomeActivity) mActivity).refreshHome();
                    App.showToastShort(mContext, "缓存已清空，并重载主页！");
                }
                return true;
            }
        });

        findViewById(R.id.tvxuameng).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FastClickCheckUtil.check(v);
                xuamengAboutDialog dialog = new xuamengAboutDialog(mActivity);
                dialog.show();
            }
        });

        findViewById(R.id.tvxuameng).setOnLongClickListener(new View.OnLongClickListener() { //xuameng长按许大师制作重启APP
            @Override
            public boolean onLongClick(View v) {
                FastClickCheckUtil.check(v);
                DefaultConfig.restartApp();
                return true;
            }
        });

        findViewById(R.id.tvSetting).setOnLongClickListener(new View.OnLongClickListener() { //xuameng长按设置清空缓存
            @Override
            public boolean onLongClick(View v) {
                FastClickCheckUtil.check(v);
                FileUtils.clearSpiderCacheFiles();
                App.showToastShort(mContext, "缓存已清空！");
                return true;
            }
        });

        findViewById(R.id.tvxuameng).setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override //xuameng许大师制作焦点变大
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    v.animate().scaleX(1.03f).scaleY(1.05f).setDuration(300).setInterpolator(new BounceInterpolator()).start();
                } else {
                    v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(300).setInterpolator(new BounceInterpolator()).start();
                }
            }
        });
        //xuameng : end
        // takagen99 : Long press to trigger Delete Mode for VOD History on Home Page
        homeHotVodAdapter.setOnItemLongClickListener(new BaseQuickAdapter.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(BaseQuickAdapter adapter, View view, int position) {
                if (ApiConfig.get().getSourceBeanList().isEmpty()){
                    App.showToastShort(mContext, "没有可用源！");
                    return false;
                }
                Movie.Video vod = ((Movie.Video) adapter.getItem(position));

                if (Hawk.get(HawkConfig.HOME_REC, HawkConfig.DEFAULT_HOME_REC) == 1 && homeSourceRec != null && !TextUtils.isEmpty(vod.action)) {  //xuameng 接口action方法判断
                    sourceViewModel.action(vod.sourceKey, vod.action);
                    return true;
                }
                // Additional Check if : Home Rec 0=豆瓣, 1=推荐, 2=历史
                if (!TextUtils.isEmpty(vod.id) && Hawk.get(HawkConfig.HOME_REC, HawkConfig.DEFAULT_HOME_REC) == 2) {
                    HawkConfig.hotVodDelete = !HawkConfig.hotVodDelete;
                    homeHotVodAdapter.notifyDataSetChanged();
                } else {
                    Bundle bundle = new Bundle();
                    bundle.putString("title", vod.name);
                    jumpActivity(FastSearchActivity.class, bundle);
                }
                return true;
            }
        });

        homeHotVodAdapterxu.setOnItemLongClickListener(new BaseQuickAdapter.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(BaseQuickAdapter adapter, View view, int position) {
                if (ApiConfig.get().getSourceBeanList().isEmpty()){
                    App.showToastShort(mContext, "没有可用源！");
                    return false;
                }
                Movie.Video vod = ((Movie.Video) adapter.getItem(position));

                if (Hawk.get(HawkConfig.HOME_REC, HawkConfig.DEFAULT_HOME_REC) == 1 && homeSourceRec != null && !TextUtils.isEmpty(vod.action)) {  //xuameng 接口action方法判断
                    sourceViewModel.action(vod.sourceKey, vod.action);
                    return true;
                }
                // Additional Check if : Home Rec 0=豆瓣, 1=推荐, 2=历史
                if (!TextUtils.isEmpty(vod.id) && Hawk.get(HawkConfig.HOME_REC, HawkConfig.DEFAULT_HOME_REC) == 2) {
                    HawkConfig.hotVodDelete = !HawkConfig.hotVodDelete;
                    homeHotVodAdapterxu.notifyDataSetChanged();
                } else {
                    Bundle bundle = new Bundle();
                    bundle.putString("title", vod.name);
                    jumpActivity(FastSearchActivity.class, bundle);
                }
                return true;
            }
        });

        tvHotList1.setOnItemListener(new TvRecyclerView.OnItemListener() {
            @Override
            public void onItemPreSelected(TvRecyclerView parent, View itemView, int position) {
                itemView.animate().scaleX(1.0f).scaleY(1.0f).setDuration(300).setInterpolator(new BounceInterpolator()).start();
            }

            @Override
            public void onItemSelected(TvRecyclerView parent, View itemView, int position) {
                itemView.animate().scaleX(1.05f).scaleY(1.05f).setDuration(300).setInterpolator(new BounceInterpolator()).start();
            }

            @Override
            public void onItemClick(TvRecyclerView parent, View itemView, int position) {

            }
        });
        tvHotList1.setAdapter(homeHotVodAdapter);
        tvHotList2.setOnItemListener(new TvRecyclerView.OnItemListener() {
            @Override
            public void onItemPreSelected(TvRecyclerView parent, View itemView, int position) {
                itemView.animate().scaleX(1.0f).scaleY(1.0f).setDuration(300).setInterpolator(new BounceInterpolator()).start();
            }

            @Override
            public void onItemSelected(TvRecyclerView parent, View itemView, int position) {
                itemView.animate().scaleX(1.05f).scaleY(1.05f).setDuration(300).setInterpolator(new BounceInterpolator()).start();
            }

            @Override
            public void onItemClick(TvRecyclerView parent, View itemView, int position) {

            }
        });
        tvHotList2.setAdapter(homeHotVodAdapterxu); //xuameng首页单行

        initHomeHotVodXu(homeHotVodAdapterxu); //xuameng首页单行

        initHomeHotVod(homeHotVodAdapter);

        sourceViewModel.actionResult.observe(this, new Observer<JSONObject>() {
            @Override
            public void onChanged(JSONObject jsonObject) {
                if (jsonObject == null) return;
                String msg = jsonObject.optString("msg");
                if (!msg.isEmpty()) App.showToastLong(mContext, msg);
            }
        });

    }

    private void initHomeHotVod(HomeHotVodAdapter adapter) {
        if (Hawk.get(HawkConfig.HOME_REC, HawkConfig.DEFAULT_HOME_REC) == 1) {
            if (homeSourceRec != null && !homeSourceRec.isEmpty()) {  //xuameng 接口返回空列表时也走兜底
                adapter.setNewData(homeSourceRec);
                return;
            }
        } else if (Hawk.get(HawkConfig.HOME_REC, HawkConfig.DEFAULT_HOME_REC) == 2) {
            return;
        }
        setDouBanData(adapter);
    }

    private void initHomeHotVodXu(HomeHotVodAdapterXu adapter) { //xuameng首页单行
        if (Hawk.get(HawkConfig.HOME_REC, HawkConfig.DEFAULT_HOME_REC) == 1) {
            if (homeSourceRec != null && !homeSourceRec.isEmpty()) {  //xuameng 接口返回空列表时也走兜底
                adapter.setNewData(homeSourceRec);
                return;
            }
        } else if (Hawk.get(HawkConfig.HOME_REC, HawkConfig.DEFAULT_HOME_REC) == 2) {
            return;
        }
        setDouBanDataXu(adapter);
    }

    private void setDouBanData(HomeHotVodAdapter adapter) {
        try {
            Calendar cal = Calendar.getInstance();
            int year = cal.get(Calendar.YEAR);
            int month = cal.get(Calendar.MONTH) + 1;
            int day = cal.get(Calendar.DATE);
            String today = String.format("%d%d%d", year, month, day);
            String requestDay = Hawk.get("home_hot_day", "");
            if (requestDay.equals(today)) {
                String json = Hawk.get("home_hot", "");
                if (!json.isEmpty()) {
                    ArrayList<Movie.Video> hotMovies = loadHots(json);
                    if (hotMovies != null && hotMovies.size() > 0) {
                        adapter.setNewData(hotMovies);
                        return;
                    }
                }
            }
            String doubanUrl = "https://movie.douban.com/j/new_search_subjects?sort=U&range=0,10&tags=&playable=1&start=0&year_range=" + year + "," + year;
            OkGo.<String>get(doubanUrl)
                    .headers("User-Agent", UA.randomOne())
                    .execute(new AbsCallback<String>() {
                        @Override
                        public void onSuccess(Response<String> response) {
                            String netJson = response.body();
                            Hawk.put("home_hot_day", today);
                            Hawk.put("home_hot", netJson);
                            final ArrayList<Movie.Video> hotMovies = loadHots(netJson);
                            mActivity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    if (hotMovies != null && !hotMovies.isEmpty()) {  //xuameng 豆瓣有数据就用豆瓣
                                        adapter.setNewData(hotMovies);
                                    } else {  //xuameng 豆瓣返回空数据，用默认列表兜底
                                        adapter.setNewData(getDefaultHotVodList());
                                    }
                                }
                            });
                        }

                        @Override
                        public void onError(Response<String> response) {  //xuameng 请求失败用默认列表兜底
                            super.onError(response);
                            mActivity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    adapter.setNewData(getDefaultHotVodList());
                                }
                            });
                        }

                        @Override
                        public String convertResponse(okhttp3.Response response) throws Throwable {
                            return response.body().string();
                        }
                    });
        } catch (Throwable th) {
            th.printStackTrace();
            adapter.setNewData(getDefaultHotVodList());  //xuameng 异常时用默认列表兜底
        }
    }

    private void setDouBanDataXu(HomeHotVodAdapterXu adapter) {
        try {
            Calendar cal = Calendar.getInstance();
            int year = cal.get(Calendar.YEAR);
            int month = cal.get(Calendar.MONTH) + 1;
            int day = cal.get(Calendar.DATE);
            String today = String.format("%d%d%d", year, month, day);
            String requestDay = Hawk.get("home_hot_day", "");
            if (requestDay.equals(today)) {
                String json = Hawk.get("home_hot", "");
                if (!json.isEmpty()) {
                    ArrayList<Movie.Video> hotMovies = loadHots(json);
                    if (hotMovies != null && hotMovies.size() > 0) {
                        adapter.setNewData(hotMovies);
                        return;
                    }
                }
            }
            String doubanUrl = "https://movie.douban.com/j/new_search_subjects?sort=U&range=0,10&tags=&playable=1&start=0&year_range=" + year + "," + year;
            OkGo.<String>get(doubanUrl)
                    .headers("User-Agent", UA.randomOne())
                    .execute(new AbsCallback<String>() {
                        @Override
                        public void onSuccess(Response<String> response) {
                            String netJson = response.body();
                            Hawk.put("home_hot_day", today);
                            Hawk.put("home_hot", netJson);
                            final ArrayList<Movie.Video> hotMovies = loadHots(netJson);
                            mActivity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    if (hotMovies != null && !hotMovies.isEmpty()) {  //xuameng 豆瓣有数据就用豆瓣
                                        adapter.setNewData(hotMovies);
                                    } else {  //xuameng 豆瓣返回空数据，用默认列表兜底
                                        adapter.setNewData(getDefaultHotVodList());
                                    }
                                }
                            });
                        }

                        @Override
                        public void onError(Response<String> response) {  //xuameng 请求失败用默认列表兜底
                            super.onError(response);
                            mActivity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    adapter.setNewData(getDefaultHotVodList());
                                }
                            });
                        }

                        @Override
                        public String convertResponse(okhttp3.Response response) throws Throwable {
                            return response.body().string();
                        }
                    });
        } catch (Throwable th) {
            th.printStackTrace();
            adapter.setNewData(getDefaultHotVodList());  //xuameng 异常时用默认列表兜底
        }
    }

    /**
     * xuameng 首页推荐默认兜底列表
     * 当接口推荐为空、且豆瓣也没有数据或请求失败时显示，避免首页一片空白
     * 注意：下面的海报地址取自豆瓣电影实时数据（截至 2026-12-14 均可正常访问），
     *      访问时依赖后面拼接的 Referer=https://www.douban.com/；评分如需改动直接改数组第 2 列即可
     */
    private ArrayList<Movie.Video> getDefaultHotVodList() {
        ArrayList<Movie.Video> list = new ArrayList<>();
        String[][] defaults = {
                {"肖申克的救赎", "9.7", "https://img3.doubanio.com/view/photo/s_ratio_poster/public/p2936346968.jpg"},
                {"霸王别姬", "9.6", "https://img3.doubanio.com/view/photo/s_ratio_poster/public/p2911205318.jpg"},
                {"阿甘正传", "9.5", "https://img3.doubanio.com/view/photo/s_ratio_poster/public/p510876253.jpg"},
                {"这个杀手不太冷", "9.4", "https://img9.doubanio.com/view/photo/s_ratio_poster/public/p2913554676.jpg"},
                {"泰坦尼克号", "9.5", "https://img9.doubanio.com/view/photo/s_ratio_poster/public/p457760035.jpg"},
                {"千与千寻", "9.4", "https://img3.doubanio.com/view/photo/s_ratio_poster/public/p2557573348.jpg"},
                {"美丽人生", "9.5", "https://img3.doubanio.com/view/photo/s_ratio_poster/public/p2578474613.jpg"},
                {"星际穿越", "9.4", "https://img3.doubanio.com/view/photo/s_ratio_poster/public/p2614988097.jpg"},
                {"盗梦空间", "9.4", "https://img9.doubanio.com/view/photo/s_ratio_poster/public/p513344864.jpg"},
                {"楚门的世界", "9.4", "https://img3.doubanio.com/view/photo/s_ratio_poster/public/p479682972.jpg"},
                {"辛德勒的名单", "9.5", "https://img3.doubanio.com/view/photo/s_ratio_poster/public/p492406163.jpg"},
                {"教父", "9.3", "https://img9.doubanio.com/view/photo/s_ratio_poster/public/p616779645.jpg"},
                {"十二怒汉", "9.4", "https://img3.doubanio.com/view/photo/s_ratio_poster/public/p2173577632.jpg"},
                {"当幸福来敲门", "9.1", "https://img9.doubanio.com/view/photo/s_ratio_poster/public/p2220721286.jpg"},
                {"搏击俱乐部", "9.0", "https://img3.doubanio.com/view/photo/s_ratio_poster/public/p1910931622.jpg"},
                {"指环王3：王者无敌", "9.3", "https://img3.doubanio.com/view/photo/s_ratio_poster/public/p2642829472.jpg"},
                {"哈利·波特与魔法石", "9.2", "https://img3.doubanio.com/view/photo/s_ratio_poster/public/p2913781448.jpg"},
                {"加勒比海盗", "8.9", "https://img9.doubanio.com/view/photo/s_ratio_poster/public/p1596085504.jpg"},
                {"无间道", "9.3", "https://img3.doubanio.com/view/photo/s_ratio_poster/public/p2597979873.jpg"},
                {"大话西游之大圣娶亲", "9.2", "https://img9.doubanio.com/view/photo/s_ratio_poster/public/p2455050536.jpg"}
        };
        for (String[] item : defaults) {
            Movie.Video vod = new Movie.Video();
            vod.name = item[0];
            vod.note = item[1] + " 分";
            if (!TextUtils.isEmpty(item[2])) {
                vod.pic = item[2] + "@User-Agent=" + UA.randomOne() + "@Referer=https://www.douban.com/";
            } else {
                vod.pic = "";
            }
            list.add(vod);
        }
        return list;
    }

    private ArrayList<Movie.Video> loadHots(String json) {
        ArrayList<Movie.Video> result = new ArrayList<>();
        try {
            JsonObject infoJson = new Gson().fromJson(json, JsonObject.class);
            JsonArray array = infoJson.getAsJsonArray("data");
            for (JsonElement ele : array) {
                JsonObject obj = (JsonObject) ele;
                Movie.Video vod = new Movie.Video();
                vod.name = obj.get("title").getAsString();
                vod.note = obj.get("rate").getAsString();
                if (!vod.note.isEmpty()) vod.note += " 分";
                vod.pic = obj.get("cover").getAsString() + "@User-Agent=" + UA.randomOne() + "@Referer=https://www.douban.com/";
                result.add(vod);
            }
        } catch (Throwable th) {

        }
        return result;
    }

    private View.OnFocusChangeListener focusChangeListener = new View.OnFocusChangeListener() {
        @Override
        public void onFocusChange(View v, boolean hasFocus) {
            if (hasFocus)
                v.animate().scaleX(1.05f).scaleY(1.05f).setDuration(300).setInterpolator(new BounceInterpolator()).start();
            else
                v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(300).setInterpolator(new BounceInterpolator()).start();
        }
    };

    @Override
    public void onClick(View v) {

        // takagen99: Remove Delete Mode
        HawkConfig.hotVodDelete = false;

        FastClickCheckUtil.check(v);
        if (v.getId() == R.id.tvLive) {
            jumpActivity(LivePlayActivity.class);
        } else if (v.getId() == R.id.tvSearch) {
            jumpActivity(SearchActivity.class);
        } else if (v.getId() == R.id.tvSetting) {
            jumpActivity(SettingActivity.class);
        } else if (v.getId() == R.id.tvHistory) {
            jumpActivity(HistoryActivity.class);
        } else if (v.getId() == R.id.tvPush) {
            jumpActivity(PushActivity.class);
        } else if (v.getId() == R.id.tvFavorite) {
            jumpActivity(CollectActivity.class);
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void server(ServerEvent event) {
        if (event.type == ServerEvent.SERVER_CONNECTION) {
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        EventBus.getDefault().unregister(this);
    }

    public boolean isFolederMode(){   //xuameng 增加传入isFolederMode style为list为true
        if (style != null && "list".equals(style.type)) {
            return true;   //文件夹模式 
        }
        return false;
    }

    private boolean handlePullRefreshTouch(View view, MotionEvent event) {   //xuameng 手机滑动刷新页面
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                pullRefreshStartX = event.getX();
                pullRefreshStartY = event.getY();
                pullRefreshStartAtTop = !view.canScrollVertically(-1);
                pullRefreshReady = false;
                break;

            case MotionEvent.ACTION_MOVE:
                float diffX = Math.abs(event.getX() - pullRefreshStartX);
                float diffY = event.getY() - pullRefreshStartY;
                pullRefreshReady =
                        pullRefreshStartAtTop &&
                        diffY > pullRefreshThreshold &&
                        diffY > diffX;
                break;

            case MotionEvent.ACTION_UP:
                if (pullRefreshReady) {
                    pullRefreshReady = false;
                    if (mActivity instanceof HomeActivity) {
                        ((HomeActivity) mActivity).refreshHome(false);
                        App.showToastShort(mContext, "主页刷新！");
                    }
                    return true;
                }
                break;

            case MotionEvent.ACTION_CANCEL:
                pullRefreshReady = false;
                break;
        }
        return false;
    }

    private void initPullRefresh() {  //xuameng 手机滑动刷新页面
        pullRefreshThreshold = ViewConfiguration.get(mContext).getScaledTouchSlop() * 6;
    }

}
