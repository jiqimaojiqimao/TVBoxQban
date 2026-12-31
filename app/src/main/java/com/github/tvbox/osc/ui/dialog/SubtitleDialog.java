package com.github.tvbox.osc.ui.dialog;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.TextView;
import androidx.annotation.NonNull;

import com.github.tvbox.osc.R;
import com.github.tvbox.osc.util.FastClickCheckUtil;
import com.github.tvbox.osc.util.SubtitleHelper;

import org.jetbrains.annotations.NotNull;

/**
 * @author xuameng
 * @date :2026/12/09 新增字幕移动
 * @description:
 */

public class SubtitleDialog extends BaseDialog {

    public TextView selectInternal;
    private TextView selectLocal;
    private TextView selectRemote;
    private TextView subtitleSizeMinus;
    private TextView subtitleSizeText;
    private TextView subtitleSizePlus;
    private TextView subtitleTimeMinus;
    private TextView subtitleTimeText;
    private TextView subtitleTimePlus;
    private TextView subtitleStyleOne;
    private TextView subtitleStyleTwo;
    private TextView subtitlePosDown;
    private TextView subtitlePosText;
    private TextView subtitlePosUp;
    private TextView subtitleSizeDefault;
    private TextView subtitleStyleDefault;
    private TextView subtitlePosDefault;
    private View subtitleColorView;                 // xuameng 颜色方块 显示当前选中颜色
    private boolean isExoPlayer = false;            // xuameng 当前是否为 EXO 播放器（决定“默认颜色”下方块显示）

    private SearchSubtitleListener mSearchSubtitleListener;
    private LocalFileChooserListener mLocalFileChooserListener;
    private SubtitleViewListener mSubtitleViewListener;

    private int currentStyle = 0;   //xuameng 字幕颜色信息

    public SubtitleDialog(@NonNull @NotNull Context context) {
        super(context);
        if (context instanceof Activity) {
            setOwnerActivity((Activity) context);
        }
        setContentView(R.layout.dialog_subtitle);
        initView(context);
    }

    private void initView(Context context) {
        selectInternal = findViewById(R.id.selectInternal);
        selectLocal = findViewById(R.id.selectLocal);
        selectRemote = findViewById(R.id.selectRemote);
        subtitleSizeMinus = findViewById(R.id.subtitleSizeMinus);
        subtitleSizeText = findViewById(R.id.subtitleSizeText);
        subtitleSizePlus = findViewById(R.id.subtitleSizePlus);
        subtitleTimeMinus = findViewById(R.id.subtitleTimeMinus);
        subtitleTimeText = findViewById(R.id.subtitleTimeText);
        subtitleTimePlus = findViewById(R.id.subtitleTimePlus);
        subtitleStyleOne = findViewById(R.id.subtitleStyleOne);
        subtitleStyleTwo = findViewById(R.id.subtitleStyleTwo);
        subtitlePosDown = findViewById(R.id.subtitlePosDown);
        subtitlePosText = findViewById(R.id.subtitlePosText);
        subtitlePosUp = findViewById(R.id.subtitlePosUp);
        subtitleSizeDefault = findViewById(R.id.subtitleSizeDefault);
        subtitleStyleDefault = findViewById(R.id.subtitleStyleDefault);
        subtitlePosDefault = findViewById(R.id.subtitlePosDefault);
        subtitleColorView = findViewById(R.id.subtitleStyleColorView);


        // xuameng读取保存的样式 字幕颜色信息
        currentStyle = SubtitleHelper.getTextStyle();

        // xuameng 颜色方块 显示当前选中颜色
        int[] styleColorList = SubtitleHelper.TEXT_STYLE_COLORS;
        int initStyle = currentStyle;
        if (initStyle < 0 || initStyle >= styleColorList.length) {
            initStyle = SubtitleHelper.DEFAULT_TEXT_STYLE;
        }
        refreshColorView(initStyle); // xuameng 颜色方块取色（EXO 且未主动选色时显示黑框透明）

        selectLocal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                FastClickCheckUtil.check(view);
                dismiss();
                mLocalFileChooserListener.openLocalFileChooserDialog();
            }
        });

        selectRemote.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                FastClickCheckUtil.check(view);
                dismiss();
                mSearchSubtitleListener.openSearchSubtitleDialog();
            }
        });

        int size = SubtitleHelper.getTextSize(getOwnerActivity());
        subtitleSizeText.setText(Integer.toString(size));

        subtitleSizeMinus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String sizeStr = subtitleSizeText.getText().toString();
                int curSize = Integer.parseInt(sizeStr);
                curSize -= 2;
                if (curSize <= 12) {
                    curSize = 12;
                }
                subtitleSizeText.setText(Integer.toString(curSize));
                SubtitleHelper.setTextSize(curSize);
                mSubtitleViewListener.setTextSize(curSize);
            }
        });
        subtitleSizePlus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String sizeStr = subtitleSizeText.getText().toString();
                int curSize = Integer.parseInt(sizeStr);
                curSize += 2;
                if (curSize >= 60) {
                    curSize = 60;
                }
                subtitleSizeText.setText(Integer.toString(curSize));
                SubtitleHelper.setTextSize(curSize);
                mSubtitleViewListener.setTextSize(curSize);
            }
        });

        int timeDelay = SubtitleHelper.getTimeDelay();
        String timeStr = "0";
        if (timeDelay != 0) {
            double dbTimeDelay = timeDelay/1000;
            timeStr = Double.toString(dbTimeDelay);
        }
        subtitleTimeText.setText(timeStr);

        subtitleTimeMinus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                FastClickCheckUtil.check(view);
                String timeStr = subtitleTimeText.getText().toString();
                double time = Float.parseFloat(timeStr);
                double oneceDelay = -0.5;
                time += oneceDelay;
                if (time == 0.0) {
                    timeStr = "0";
                } else {
                    timeStr = Double.toString(time);
                }
                subtitleTimeText.setText(timeStr);
                int mseconds = (int)(oneceDelay*1000);
                SubtitleHelper.setTimeDelay((int)(time*1000));
                mSubtitleViewListener.setSubtitleDelay(mseconds);
            }
        });
        subtitleTimePlus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                FastClickCheckUtil.check(view);
                String timeStr = subtitleTimeText.getText().toString();
                double time = Float.parseFloat(timeStr);
                double oneceDelay = 0.5;
                time += oneceDelay;
                if (time == 0.0) {
                    timeStr = "0";
                } else {
                    timeStr = Double.toString(time);
                }
                subtitleTimeText.setText(timeStr);
                int mseconds = (int)(oneceDelay*1000);
                SubtitleHelper.setTimeDelay((int)(time*1000));
                mSubtitleViewListener.setSubtitleDelay(mseconds);
            }
        });
        selectInternal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                FastClickCheckUtil.check(view);
                dismiss();
                mSubtitleViewListener.selectInternalSubtitle();
            }
        });

        subtitleStyleOne.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                int colorCount = SubtitleHelper.TEXT_STYLE_COLORS.length; // xuameng 颜色总数按色板取
                currentStyle = (currentStyle - 1 + colorCount) % colorCount;  // xuameng字幕颜色信息 上一个颜色
                //dismiss();
                mSubtitleViewListener.setTextStyle(currentStyle);
                SubtitleHelper.setTextStyle(currentStyle);  // 保存样式 xuameng字幕颜色信息
            }
        });

        subtitleStyleTwo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                int colorCount = SubtitleHelper.TEXT_STYLE_COLORS.length; // xuameng 颜色总数按色板取
                currentStyle = (currentStyle + 1) % colorCount; // xuameng字幕颜色信息 下一个颜色
                //dismiss();
                mSubtitleViewListener.setTextStyle(currentStyle);
                SubtitleHelper.setTextStyle(currentStyle);  // xuameng字幕颜色信息 保存样式
            }
        });

        // xuameng读取已保存字幕上下移动的档位并显示
        subtitlePosText.setText(Integer.toString(SubtitleHelper.getTextOffset()));

        // xuameng字幕向下移动
        subtitlePosDown.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                int cur = Integer.parseInt(subtitlePosText.getText().toString());
                if (cur > -60) cur -= 1;               // 下移下限 -60
                subtitlePosText.setText(Integer.toString(cur));
                SubtitleHelper.setTextOffset(cur);
                mSubtitleViewListener.setSubtitleOffset(cur);
            }
        });

        // xuameng字幕向上移动
        subtitlePosUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                int cur = Integer.parseInt(subtitlePosText.getText().toString());
                if (cur < 60) cur += 1;                // 上移上限 60
                subtitlePosText.setText(Integer.toString(cur));
                SubtitleHelper.setTextOffset(cur);
                mSubtitleViewListener.setSubtitleOffset(cur);
            }
        });

        // xuameng 字号恢复默认
        if (subtitleSizeDefault != null) {
            subtitleSizeDefault.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    FastClickCheckUtil.check(view);
                    int size = SubtitleHelper.DEFAULT_TEXT_SIZE;
                    subtitleSizeText.setText(Integer.toString(size));
                    SubtitleHelper.setTextSize(size);
                    mSubtitleViewListener.setTextSize(size);
                }
            });
        }

        // xuameng 字幕颜色恢复默认
        if (subtitleStyleDefault != null) {
            subtitleStyleDefault.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    FastClickCheckUtil.check(view);
                    mSubtitleViewListener.setTextStyleDefault();
                }
            });
        }

        // xuameng 字幕位置恢复默认
        if (subtitlePosDefault != null) {
            subtitlePosDefault.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    FastClickCheckUtil.check(view);
                    int offset = SubtitleHelper.DEFAULT_TEXT_OFFSET;
                    subtitlePosText.setText(Integer.toString(offset));
                    SubtitleHelper.setTextOffset(offset);
                    mSubtitleViewListener.setSubtitleOffset(offset);
                }
            });
        }
    }

    public void setLocalFileChooserListener(LocalFileChooserListener localFileChooserListener) {
        mLocalFileChooserListener = localFileChooserListener;
    }

    public interface LocalFileChooserListener {
        void openLocalFileChooserDialog();
    }

    public void setSearchSubtitleListener(SearchSubtitleListener searchSubtitleListener) {
        mSearchSubtitleListener = searchSubtitleListener;
    }

    public interface SearchSubtitleListener {
        void openSearchSubtitleDialog();
    }

    public void setSubtitleViewListener(SubtitleViewListener subtitleViewListener) {
        mSubtitleViewListener = subtitleViewListener;
    }

    public interface SubtitleViewListener {
        void setTextSize(int size);
        void setSubtitleDelay(int milliseconds);
        void selectInternalSubtitle();
        void setTextStyle(int style);
        void setTextStyleDefault();                  // xuameng 字幕颜色恢复默认
        void setSubtitleOffset(int offset);      // xuameng 字幕上下移动
    }

    public void updateStyleButtons(int selectedStyle, int[] subtitleColors) {  //xuameng更新 subtitleDialog中字幕按键颜色
        if (selectedStyle >= 0 && selectedStyle < subtitleColors.length) {
            int colorCount = subtitleColors.length;
            int prevStyle = (selectedStyle - 1 + colorCount) % colorCount;   // xuameng 上个颜色
            int nextStyle = (selectedStyle + 1) % colorCount;                // xuameng 下个颜色
            subtitleStyleOne.setTextColor(subtitleColors[prevStyle]);        // xuameng 按钮显示“上个颜色”
            subtitleStyleTwo.setTextColor(subtitleColors[nextStyle]);        // xuameng 按钮显示“下个颜色”
            refreshColorView(selectedStyle); // xuameng 同步颜色方块（当前颜色；EXO 默认态显示黑框透明）
            currentStyle = selectedStyle; // xuameng更新当前样式
        }
    }

    /** xuameng 告知弹窗当前是否为 EXO 播放器，并立即刷新颜色方块 */
    public void setExoPlayer(boolean exoPlayer) {
        this.isExoPlayer = exoPlayer;
        int style = currentStyle;
        if (style < 0 || style >= SubtitleHelper.TEXT_STYLE_COLORS.length) {
            style = SubtitleHelper.DEFAULT_TEXT_STYLE;
        }
        refreshColorView(style);
    }

    /** xuameng 颜色方块取色：EXO 播放器且用户未主动选色时，显示黑框透明的“原始颜色” */
    private void refreshColorView(int style) {
        if (subtitleColorView == null) return;
        int[] colors = SubtitleHelper.TEXT_STYLE_COLORS;
        if (style < 0 || style >= colors.length) {
            style = SubtitleHelper.DEFAULT_TEXT_STYLE;
        }
        if (isExoPlayer && !SubtitleHelper.isTextStyleOverridden()) {
            GradientDrawable gd = new GradientDrawable();
            gd.setShape(GradientDrawable.RECTANGLE);
            gd.setColor(Color.TRANSPARENT);
            float density = subtitleColorView.getResources().getDisplayMetrics().density;
            gd.setStroke(Math.max(1, (int) (density * 2 + 0.5f)), Color.BLACK);
            subtitleColorView.setBackground(gd);
        } else {
            subtitleColorView.setBackgroundColor(colors[style]);
        }
    }
}
