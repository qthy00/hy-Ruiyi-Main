package cn.iocoder.yudao.framework.common.util.image.op;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;

/**
 * @author Lilia
 * @Description 图片翻转
 * @date 2025/2/16 20:56
 **/
public class FlipOp implements ImageOp {

    /**
     * 是否水平翻转
     */
    private final boolean horizontal;

    public FlipOp(boolean horizontal) {
        this.horizontal = horizontal;
    }

    @Override
    public BufferedImage op(BufferedImage image) {
        BufferedImage rotatedImage = new BufferedImage(image.getWidth(), image.getHeight(), image.getType());
        Graphics2D g = (Graphics2D) rotatedImage.getGraphics();

        AffineTransform at = new AffineTransform();
        if (this.horizontal) {
            at.concatenate(AffineTransform.getScaleInstance(-1, 1));
            at.concatenate(AffineTransform.getTranslateInstance(-image.getWidth(), 0));
        } else {
            at.concatenate(AffineTransform.getScaleInstance(1, -1));
            at.concatenate(AffineTransform.getTranslateInstance(0, -image.getHeight()));
        }
        g.setTransform(at);
        g.drawImage(image, 0, 0, null);
        g.dispose();

        return rotatedImage;
    }
}