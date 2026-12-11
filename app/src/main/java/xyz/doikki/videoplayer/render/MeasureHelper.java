package xyz.doikki.videoplayer.render;

import android.view.View;

import xyz.doikki.videoplayer.player.VideoView;

/**
 * @author xuameng
 * @date :2026/12/11 解决原始比例图像超过画布
 * @description:
 */

public class MeasureHelper {

    private int mVideoWidth;

    private int mVideoHeight;

    private int mCurrentScreenScale;

    private int mVideoRotationDegree;

    public void setVideoRotation(int videoRotationDegree) {
        mVideoRotationDegree = videoRotationDegree;
    }

    //xuameng获取视频真实尺寸
    public void setVideoSize(int width, int height) {
        mVideoWidth = width;  
        mVideoHeight = height;
    }

    public void setScreenScale(int screenScale) {
        mCurrentScreenScale = screenScale;
    }

    /**
     * 注意：VideoView的宽高一定要定死，否者以下算法不成立
     */
    public int[] doMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        if (mVideoRotationDegree == 90 || mVideoRotationDegree == 270) { // 软解码时处理旋转信息，交换宽高
            widthMeasureSpec = widthMeasureSpec + heightMeasureSpec;
            heightMeasureSpec = widthMeasureSpec - heightMeasureSpec;
            widthMeasureSpec = widthMeasureSpec - heightMeasureSpec;
        }

        //xuameng获取画布尺寸(1920 1080)
        int width = View.MeasureSpec.getSize(widthMeasureSpec);
        int height = View.MeasureSpec.getSize(heightMeasureSpec);

        int maxWidth = width;    // 容器允许的最大尺寸(画布尺寸)
        int maxHeight = height;

        if (mVideoHeight == 0 || mVideoWidth == 0) {
            return new int[]{width, height};
        }

        //如果设置了比例
        switch (mCurrentScreenScale) {
            case VideoView.SCREEN_SCALE_DEFAULT:  //xuameng默认
            default:
                if (mVideoWidth * height < width * mVideoHeight) {
                    width = height * mVideoWidth / mVideoHeight;
                } else if (mVideoWidth * height > width * mVideoHeight) {
                    height = width * mVideoHeight / mVideoWidth;
                }
                break;
            case VideoView.SCREEN_SCALE_ORIGINAL: //xuameng原始
               //xuameng显示原始尺寸时只缩小不放大，防止超出画布尺寸
                width = mVideoWidth;
                height = mVideoHeight;
                if (width > maxWidth || height > maxHeight) {   // 只在大时缩回，不放大(视频尺寸超过画布尺寸时不放大，反之原始尺寸)
                    float scale = Math.min((float) maxWidth / width, (float) maxHeight / height);
                    width = Math.round(width * scale);
                    height = Math.round(height * scale);
                }
                break;
            case VideoView.SCREEN_SCALE_16_9:  //xuameng 16比9
                if (height > width / 16 * 9) {
                    height = width / 16 * 9;
                } else {
                    width = height / 9 * 16;
                }
                break;
            case VideoView.SCREEN_SCALE_4_3: //xuameng 4比3
                if (height > width / 4 * 3) {
                    height = width / 4 * 3;
                } else {
                    width = height / 3 * 4;
                }
                break;
            case VideoView.SCREEN_SCALE_MATCH_PARENT: //xuameng 填充
                width = widthMeasureSpec;
                height = heightMeasureSpec;
                break;
            case VideoView.SCREEN_SCALE_CENTER_CROP: //xuameng 裁剪
                if (mVideoWidth * height > width * mVideoHeight) {
                    width = height * mVideoWidth / mVideoHeight;
                } else {
                    height = width * mVideoHeight / mVideoWidth;
                }
                break;
        }
        return new int[]{width, height};
    }
}
