package cn.iocoder.yudao.module.cms.dal.dto.resource;

import lombok.Data;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/11/12 08:56
 **/
@Data
public class Properties_Image {

    /**
     * 分辨率
     */
    private String resolution;
    /**
     * 色彩模式
     */
    private String colorMode;
    /**
     * 主色调
     */
    private List<String> colors;
    /**
     * 缩略图
     */
    private String thumbnail;

}
