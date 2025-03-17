package cn.iocoder.yudao.module.cms.dal.dataobject.dynamicPage;

import cn.iocoder.yudao.framework.mybatis.core.type.StringListTypeHandler;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.*;
import java.util.*;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import org.apache.ibatis.type.JdbcType;

/**
 * 动态页面 DO
 *
 * @author Lilia
 */
@TableName(value = CmsDynamicPageDO.TABLE_NAME, autoResultMap=true)
@KeySequence("cms_dynamic_page_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsDynamicPageDO extends BaseDO {

    public static final String TABLE_NAME = "cms_dynamic_page";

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
     * 名称
     */
    private String name;
    /**
     * 编码
     */
    private String code;
    /**
     * 路径
     */
    private String path;
    /**
     * 描述
     */
    private String description;
    /**
     * 初始数据类型
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> initDataTypes;
    /**
     * 发布通道模板配置
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, String> templates;
    /**
     * 备注
     */

    private String remark;

}