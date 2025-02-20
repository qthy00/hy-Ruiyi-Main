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
@TableName("cms_website_property")
@KeySequence("cms_website_property_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsSitePropertyDO extends BaseDO {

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

}