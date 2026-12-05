package com.github.tvbox.osc.ui.adapter;

import android.text.TextUtils;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.github.tvbox.osc.R;
import com.github.tvbox.osc.api.ApiConfig;
import com.github.tvbox.osc.bean.Movie;
import com.github.tvbox.osc.picasso.RoundTransformation;
import com.github.tvbox.osc.util.DefaultConfig;
import com.github.tvbox.osc.util.HawkConfig;
import com.github.tvbox.osc.util.MD5;
import com.orhanobut.hawk.Hawk;
import com.squareup.picasso.Picasso;
import com.github.tvbox.osc.util.ImgUtilHot;   //xuameng base64图片
import android.view.ViewGroup;

import java.util.ArrayList;

import me.jessyan.autosize.utils.AutoSizeUtils;

public class HomeHotVodAdapterXu extends BaseQuickAdapter<Movie.Video, BaseViewHolder> {

    private int defaultWidth;
    private final ImgUtilHot.Style style;
    private boolean mShowList ; //xuameng 判断是否 style为list

    /**xuameng 增加 boolean showList 判断是否 style为list 是就显示文件夹样式
     * style 数据结构：ratio 指定宽高比（宽 / 高），type 表示风格（例如 rect、list）
     */
    public HomeHotVodAdapterXu(boolean showList, ImgUtilHot.Style style) {
        super( showList ? R.layout.item_list:R.layout.item_user_hot_vod_xu, new ArrayList<>());
        this.mShowList = showList; //xuameng 判断是否 style为list
        if (style != null) {
            if (showList || "list".equals(style.type)) {   //如果 showList或 style = list 用item_list显示文件夹样式
                style = null;
            } else {
                this.defaultWidth = ImgUtilHot.getStyleDefaultWidth(style);   //style 来设置图片的宽高比例
            }
        }
        this.style = style;
    }

    @Override
    protected void convert(BaseViewHolder helper, Movie.Video item) {
    	// takagen99: Add Delete Mode
        FrameLayout tvDel = helper.getView(R.id.delFrameLayout);
        if ( !this.mShowList && tvDel != null){
            if (HawkConfig.hotVodDelete) {   //xuameng增加判断item_list中没有tvDel
                tvDel.setVisibility(View.VISIBLE);
            } else {
                tvDel.setVisibility(View.GONE);
            }
        }

        TextView tvRate = helper.getView(R.id.tvRate);
        if (Hawk.get(HawkConfig.HOME_REC, HawkConfig.DEFAULT_HOME_REC) == 2 && !this.mShowList && tvRate != null){  //xuameng增加判断item_list中没有tvRate
            tvRate.setText(ApiConfig.get().getSource(item.sourceKey).getName());
        }else if(Hawk.get(HawkConfig.HOME_REC, HawkConfig.DEFAULT_HOME_REC) == 0 && !this.mShowList && tvRate != null){
            tvRate.setText("聚汇热播");          //xuameng显示主页聚汇热播左上小字
        }else if(Hawk.get(HawkConfig.HOME_REC, HawkConfig.DEFAULT_HOME_REC) == 1 && !this.mShowList && tvRate != null){
            tvRate.setText("聚汇推荐");
        }else {
            if (!this.mShowList && tvRate != null){
                tvRate.setVisibility(View.GONE);
            }
        }

        TextView tvNote = helper.getView(R.id.tvNote);  //xuameng 去掉无效字符
        String note = item.note == null ? "" : item.note
                .replaceAll("<[^>]+>", "")
                .replace("&nbsp;", " ")
                .trim();
        tvNote.setText(note.isEmpty() ? "暂无信息" : note);

        TextView tvName = helper.getView(R.id.tvName); //xuameng 去掉无效字符
        String name = item.name == null ? "" : item.name
                .replaceAll("<[^>]+>", "")
                .replace("&nbsp;", " ")
                .trim();
        tvName.setText(name.isEmpty() ? "聚汇影视" : name);

        ImageView ivThumb = helper.getView(R.id.ivThumb);

        int newWidth;
        int newHeight;
        if (this.mShowList){  //xuameng判断是否显示列表
            newWidth = 100;
            newHeight = newWidth;
        } else {
            newWidth = ImgUtilHot.defaultWidth;
            newHeight = ImgUtilHot.defaultHeight;
        }
        if (style != null && !this.mShowList) {  //xuameng判断是否显示列表
            newWidth = defaultWidth;
            float safeRatio = ImgUtilHot.normalizeRatio(style.ratio);  //xuameng normalizeRatio强行指定ratio值防止用户乱写
            newHeight = (int) (newWidth / safeRatio);
        }

        int radius = AutoSizeUtils.mm2px(mContext, 5);  //xuameng Base64 图片 圆角设置

        //由于部分电视机使用glide报错
        if (!TextUtils.isEmpty(item.pic)) {
            item.pic=item.pic.trim();
            if(ImgUtilHot.isBase64Image(item.pic)){
                // xuameng 如果是 Base64 图片，解码并设置
                ivThumb.setImageBitmap(
                    ImgUtilHot.decodeBase64ToRoundBitmap(item.pic, radius)   //xuameng 用这个方法进行圆角设置
                );
            }else {
                Picasso.get()
                        .load(DefaultConfig.checkReplaceProxy(item.pic))
                        .transform(new RoundTransformation(MD5.string2MD5(item.pic))
                                .centerCorp(true)
                                .override(AutoSizeUtils.mm2px(mContext, newWidth), AutoSizeUtils.mm2px(mContext, newHeight))
                                .roundRadius(AutoSizeUtils.mm2px(mContext, 10), RoundTransformation.RoundType.ALL))
                        .placeholder(R.drawable.img_loading_placeholder)
                        .noFade()
                     //   .error(R.drawable.img_loading_placeholder)
                        .error(ImgUtilHot.createTextDrawable(item.name))
                        .into(ivThumb);
            }
        } else {
           // ivThumb.setImageResource(R.drawable.img_loading_placeholder);
            ivThumb.setImageDrawable(ImgUtilHot.createTextDrawable(item.name));
        }
        applyStyleToImage(ivThumb);//动态设置宽高
    }
    /**
     * 根据传入的 style 动态设置 ImageView 的高度：高度 = 宽度 / ratio
     */
    private void applyStyleToImage(final ImageView ivThumb) {
        if(style!=null && !this.mShowList){  //xuameng判断是否显示列表
            ViewGroup container = (ViewGroup) ivThumb.getParent();
            int width = defaultWidth;
            float safeRatio = ImgUtilHot.normalizeRatio(style.ratio);
            int height = (int) (width / safeRatio);
            ViewGroup.LayoutParams containerParams = container.getLayoutParams();
            containerParams.height = AutoSizeUtils.mm2px(mContext, height); // 高度
            containerParams.width = AutoSizeUtils.mm2px(mContext, width); // 宽度
            container.setLayoutParams(containerParams);
        }
    }
}
