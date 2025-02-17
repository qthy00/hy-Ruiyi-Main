package cn.iocoder.yudao.framework.common.util.image.op;

import cn.iocoder.yudao.framework.common.exception.ImageException;

import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * @author Lilia
 * @Description 图片缩放
 * @date 2025/2/16 20:52
 **/
public class ResizeOp implements ImageOp {

    private int width;
    private int height;

    public ResizeOp(int width, int height) {
        this.width = width;
        this.height = height;
    }

    @Override
    public void validate() {
        if (width <= 0 || height <= 0) {
            throw new ImageException("Invalid resize args: width = %d, height = %d".formatted(width, height));
        }
    }

    @Override
    public void prepare(int originalWidth, int originalHeight) {
        double rate = calResizeRate(originalWidth, originalHeight, width, height);
        if (rate >= 1) {
            this.width = originalWidth;
            this.height = originalHeight;
            return;
        }
        width = (int) (originalWidth * rate);
        height = (int) (originalHeight * rate);
    }

    @Override
    public BufferedImage op(BufferedImage image) {
        Image resizeImage = image.getScaledInstance(width, height, Image.SCALE_SMOOTH);
        BufferedImage newImage = new BufferedImage(width, height, image.getType());
        Graphics2D g2d = newImage.createGraphics();
        g2d.drawImage(resizeImage, 0, 0, null);
        g2d.dispose();
        return newImage;
    }

    public static double calResizeRate(int width, int height, int toWidth, int toHeight) {
        double rate;
        if (toWidth == 0 && height > toHeight) {
            rate = toHeight * 1.0 / height;
        } else if (toHeight == 0 && width > toWidth) {
            rate = toWidth * 1.0 / width;
        } else {
            rate = Math.min(toWidth * 1.0 / width, toHeight * 1.0 / height);
        }
        return Math.min(rate, 1);
    }
}
