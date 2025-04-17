package cn.iocoder.yudao.module.cms.dal.dataobject.advertisement;

import lombok.*;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 页面部件 DO
 *
 * @author Lilia
 */
@TableName(CmsPageWidgetDO.TABLE_NAME)
@KeySequence("cms_page_widget_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsPageWidgetDO extends BaseDO {

    public static final String TABLE_NAME = "cms_page_widget";

    /**
     * ID
     */
    @TableId
    private Long id;
    /**
     * 所属站点ID
     */
    private Long siteId;
    /**
     * 所属栏目ID
     */
    private Long catalogId;
    /**
     * 栏目父ID合集
     */
    private String catalogAncestors;
    /**
     * 类型ID
     */
    private String type;
    /**
     * 名称
     */
    private String name;
    /**
     * 编码
     */
    private String code;
    /**
     * 状态
     */
    private Integer status;
    /**
     * 发布通道编码
     */
    private String publishPipeCode;
    /**
     * 模板
     */
    private String template;
    /**
     * 发布目录
     */
    private String path;
    /**
     * 页面部件内容
     */
    private String content;
    /**
     * 备注
     */
    private String remark;



    @TableField(exist = false)
    private Object contentObj;

}