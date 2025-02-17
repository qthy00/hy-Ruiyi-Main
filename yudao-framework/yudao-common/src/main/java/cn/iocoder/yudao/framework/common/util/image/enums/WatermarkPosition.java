package cn.iocoder.yudao.framework.common.util.image.enums;

import java.util.concurrent.ThreadLocalRandom;

/**
 * @author Lilia
 * @Description 图片水印位置枚举
 * @date 2025/2/16 20:54
 **/
public enum WatermarkPosition {

    RANDOM(""), // 随机

    TOP_LEFT("NorthWest"), // 左上

    TOP_CENTER("North"), // 上

    TOP_RIGHT("NorthEast"), // 右上

    CENTER_LEFT("West"), // 左

    CENTER("Center"), // 中

    CENTER_RIGHT("East"), // 右

    BOTTOM_LEFT("SouthWest"), // 左下

    BOTTOM_CENTER("South"), // 下

    BOTTOM_RIGHT("SouthEast"); // 右下

    private final String gmPosition;

    WatermarkPosition(String gmPosition) {
        this.gmPosition = gmPosition;
    }

    public String getGraphicsMagicPosition() {
        return gmPosition;
    }

    public static WatermarkPosition str2Position(String str) {
        WatermarkPosition[] values = WatermarkPosition.values();
        for (WatermarkPosition v : values) {
            if (v.gmPosition.equalsIgnoreCase(str)) {
                return v;
            }
        }
        return WatermarkPosition.BOTTOM_RIGHT;
    }

    public static WatermarkPosition random() {
        return WatermarkPosition.values()[ThreadLocalRandom.current().nextInt(WatermarkPosition.values().length)];
    }
}
