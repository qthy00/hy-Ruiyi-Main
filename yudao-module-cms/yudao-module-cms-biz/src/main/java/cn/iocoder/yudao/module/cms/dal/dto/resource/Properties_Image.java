package cn.iocoder.yudao.module.cms.dal.dto.resource;

import com.baomidou.mybatisplus.annotation.TableField;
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
    @TableField(exist = false)
    private String resolution;
    /**
     * 色彩模式
     */
    @TableField(exist = false)
    private String colorMode;
    /**
     * 主色调
     */
    @TableField(exist = false)
    private List<String> colors;
}
