package cn.iocoder.yudao.framework.common.util.image;

import cn.iocoder.yudao.framework.common.util.image.enums.WatermarkPosition;
import lombok.Data;

/**
 * @author Lilia
 * @Description 水印配置类
 * @date 2025/2/16 20:57
 **/
@Data
public class Watermark {

    /**
     * 水印位置
     */
    WatermarkPosition position = WatermarkPosition.BOTTOM_RIGHT;

    /**
     * 不透明度
     */
    private float opacity = 1;
}
