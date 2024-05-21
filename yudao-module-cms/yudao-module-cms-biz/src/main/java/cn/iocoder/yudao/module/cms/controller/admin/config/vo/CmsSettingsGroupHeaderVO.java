package cn.iocoder.yudao.module.cms.controller.admin.config.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * @author Lilia
 * @Description
 * @date 2024-05-20 22:33
 **/
@Data
@ToString(callSuper = true)
public class CmsSettingsGroupHeaderVO {

    private String key;

    private String title;

    private Integer minWidth;

    private String type;

    private String slot;

    private String fixed;
}
