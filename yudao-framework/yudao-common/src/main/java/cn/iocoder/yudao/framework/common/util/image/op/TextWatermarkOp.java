package cn.iocoder.yudao.framework.common.util.image.op;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.exception.ImageException;
import cn.iocoder.yudao.framework.common.util.image.WatermarkText;
import cn.iocoder.yudao.framework.common.util.image.enums.WatermarkPosition;
import cn.hutool.core.util.StrUtil;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Objects;

/**
 * @author Lilia
 * @Description 文字水印
 * @date 2025/2/16 20:57
 **/
public class TextWatermarkOp implements ImageOp {

    private final String text;

    private final Font font;

    private final Color color;

    private final float opacity;

    private final WatermarkPosition position;

    private AlphaComposite alphaComposite;

    private FontMetrics fontMetrics;

    private Point point;

    public TextWatermarkOp(String text, Font font, Color color, float opacity, WatermarkPosition position) {
        this.text = text;
        this.font = font;
        this.color = color;
        this.opacity = Math.min(opacity, 1f);
        this.position = position;
    }

    @Override
    public void validate() {
        if (StrUtil.isBlank(this.text)) {
            throw new ImageException("Text cannot be empty for text watermark image op.");
        }
        if (opacity == 0) {
            throw new ImageException("Opacity cannot be zero for text watermark image op.");
        }
    }

    @Override
    public void prepare(int originalWidth, int originalHeight) {
        if (opacity < 1) {
            alphaComposite = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, opacity);
        }
        fontMetrics = this.getFontMetrics(font);
        point = ImageWatermarkOp.calculateWatermarkPoint(originalWidth, originalHeight,
                fontMetrics.stringWidth(text), fontMetrics.getAscent(), 10, position);
    }

    @Override
    public BufferedImage op(BufferedImage image) {
        WatermarkText watermarkText = WatermarkText.of(text, font, color, position, opacity);
        BufferedImage newImage = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = newImage.createGraphics();
        g.drawImage(image, 0, 0, null);
        if (Objects.nonNull(alphaComposite)) {
            g.setComposite(alphaComposite);
        }
        g.setColor(watermarkText.getColor());
        g.setFont(watermarkText.getFont());
        g.drawString(watermarkText.getText(), point.x, point.y + fontMetrics.getAscent() - fontMetrics.getDescent());
        g.dispose();

        return newImage;
    }

    private FontMetrics getFontMetrics(Font font) {
        BufferedImage fontImage = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        Graphics fontImageGraphics = fontImage.getGraphics();
        return fontImageGraphics.getFontMetrics(font);
    }
}
