package cn.iocoder.yudao.module.infra.api.file.dto;

import lombok.Data;

/**
 * @author Lilia
 * @Description 文件二次处理的属性
 * @date 2024-11-11 9:41
 **/
@Data
public class FilePropertiesVO {
    private OtherSettingFile file;
    private WatermarkSetting watermark;

    @Data
    public static class OtherSettingFile {
        private String dir;
        private String prefix;
        private String meantimeNum;
        private String blockNum;
    }

    @Data
    public static class WatermarkSetting {
        private WatermarkBaseSetting text;
        private WatermarkImgSetting img;
    }

    @Data
    public static class WatermarkBaseSetting {
        private String name;
        private String position;
        private String color;
        private float transparency;
        private float compressScale;

    }
    @Data
    public static class WatermarkImgSetting {
        private String name;
        private String position;
        private String fileUrl;
        private float transparency;
        private Boolean isSizeLimit;
        private Integer sizeLimit;
        private Boolean isWidthLimit;
        private Integer widthLimit;
        private Boolean isHeightLimit;
        private Integer heightLimit;
        private Integer compress;
        private Integer compressScale;
        private Integer compressWidth;
        private Integer compressHeight;
        private Boolean hasImgType;
        private String imgType;

    }
}
