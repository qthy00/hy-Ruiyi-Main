package cn.iocoder.yudao.framework.common.util.image;

import cn.iocoder.yudao.framework.common.exception.ImageException;
import cn.iocoder.yudao.framework.common.util.image.enums.WatermarkPosition;
import lombok.Data;
import cn.hutool.core.lang.Assert;

import java.awt.*;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/16 20:58
 **/
@Data
public class WatermarkText extends Watermark {

    /**
     * 文字
     */
    private String text;

    /**
     * 字体信息
     */
    private Font font;

    /**
     * 文字颜色
     */
    private Color color;

    private WatermarkText() {}

    public static WatermarkText of(String text, WatermarkPosition position) {
        Assert.notEmpty(text, () -> new ImageException("Watermark text is empty."));
        return of(text, new Font("宋体", Font.BOLD, 24), Color.BLACK, position, 1f);
    }

    public static WatermarkText of(String text, Font font, Color color, WatermarkPosition position, float opacity) {
        Assert.notEmpty(text, () -> new ImageException("Watermark text is empty."));
        if (position == WatermarkPosition.RANDOM) {
            position = WatermarkPosition.random();
        }
        WatermarkText watermarkText = new WatermarkText();
        watermarkText.setText(text);
        watermarkText.setFont(font);
        watermarkText.setColor(color);
        watermarkText.setOpacity(opacity);
        watermarkText.setPosition(position);
        return watermarkText;
    }
}
