package cn.iocoder.yudao.framework.common.util.image.op;

import cn.iocoder.yudao.framework.common.exception.ImageException;

import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * @author Lilia
 * @Description 图片裁剪
 * @date 2025/2/16 20:55
 **/
public class CropOp implements ImageOp {

    private final int x;
    private final int y;
    private final int width;
    private final int height;

    public CropOp(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    @Override
    public void validate() {
        if (x < 0 || y < 0 || width <= 0 || height <= 0) {
            throw new ImageException("Invalid crop args: x = %d, y = %d, width = %d, height = %d".formatted(x, y, width, height));
        }
    }

    @Override
    public void prepare(int originalWidth, int originalHeight) {
        if (x + width > originalWidth) {
            throw new ImageException("Crop area exceeds " + x + " + " + width + " >= " + originalWidth);
        }
        if (y + height > originalHeight) {
            throw new ImageException("Crop area exceeds " + y + " + " + height + " >= " + originalHeight);
        }
    }

    @Override
    public BufferedImage op(BufferedImage image) {
        BufferedImage target = new BufferedImage(width, height, image.getType());
        Graphics2D graphics = target.createGraphics();
        graphics.drawImage(image, 0, 0, width, height, x, y, x + width, y + height, null);
        graphics.dispose();
        return target;
    }
}