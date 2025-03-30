package cn.iocoder.yudao.module.cms.dal.dataobject.siteProperty;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 站点属性分类 DO
 *
 * @author Lilia
 */
@TableName(SitePropertyCateDO.TABLE_NAME)
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SitePropertyCateDO extends BaseDO {

    public static final String TABLE_NAME = "cms_site_property_cate";

    /**
     * ID
     */
    @TableId
    private Long id;
    /**
     * 站点ID
     */
    private Long siteId;
    /**
     * 分类名
     */
    private String cateName;
    /**
     * 描述
     */
    private String cateDesc;

}