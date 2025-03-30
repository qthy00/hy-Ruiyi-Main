package cn.iocoder.yudao.module.cms.dal.dataobject.siteProperty;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 站点自定义属性 DO
 *
 * @author Lilia
 */
@TableName(CmsSitePropertyDO.TABLE_NAME)
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsSitePropertyDO extends BaseDO {



    public static final String TABLE_NAME = "cms_site_property";

    /**
     * 属性ID
     */
    @TableId
    private Long id;
    /**
     * 站点ID
     */
    private Long siteId;
    /**
     * 属性名称
     */
    private String propName;
    /**
     * 属性编码
     */
    private String propCode;
    /**
     * 属性值
     */
    private String propValue;
    /**
     * 备注
     */
    private String remark;
    /**
     * 分类ID
     */
    private Long categoryId;

}