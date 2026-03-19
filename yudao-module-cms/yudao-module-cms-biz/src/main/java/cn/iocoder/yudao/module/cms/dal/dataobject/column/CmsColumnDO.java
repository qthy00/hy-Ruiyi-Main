package cn.iocoder.yudao.module.cms.dal.dataobject.column;

import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import cn.iocoder.yudao.module.cms.service.publishPipe.impl.PublishPipeProp_IndexTemplate;
import cn.iocoder.yudao.module.cms.service.publishPipe.impl.PublishPipeProp_ListTemplate;
import cn.iocoder.yudao.module.system.fixed.dict.YesOrNo;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author 好游-叶福东
 * @date 2024年04月16日 16:28
 *
 *  代码说明：
 *      1.数据表实体类
 *      2.
 */
@TableName(value = CmsColumnDO.TABLE_NAME, autoResultMap = true)
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsColumnDO extends BaseDO {

    public static final Long PARENT_ID_ROOT = 0L;

    public static final String TABLE_NAME = "cms_column_category";

    /**
     * 栏目id
     */
    @TableId
    private Long id;
    /**
     * 父栏目id
     */
    private Long parentId;
    /**
     * 归属网站id
     */
    private Long siteId;
    /**
     * 栏目名称
     */
    private String name;
    /**
     * 栏目别名
     */
    private String alias;
    /**
     * 栏目简称
     */
    private String aliasName;
    /**
     * 父栏目id合集【逗号分割】
     */
    private String parentList;

    /**
     * 列表模板ID
     */
    private Integer listTempId;
    /**
     * 内容模板ID
     */
    private Integer contentTempId;
    /**
     * 栏目点击数
     */
    private Long onclick;
    /**
     * 栏目绑定域名
     */
    private String classUrl;
    /**
     * 显示总记录数
     */
    private Integer maxNum;
    /**
     * 排序
     */
    private Long myOrder;
    /**
     * 是否为终极栏目
     */
    private Boolean isLast;
    /**
     * 是否需要审核
     */
    private Boolean isChecked;
    /**
     * 是否开启评论
     */
    private Boolean isOpenComment;
    /**
     * 是否开放投稿
     */
    private Boolean isOpenContribute;
    /**
     * 状态
     * 枚举 {@link CommonStatusEnum}
     */
    private Integer status;

    /**
     * 栏目层级
     */
    private Integer level;

    /**
     * 该栏目下的商品ID合集
     */
    private String spuIds;



    /**
     * 父级栏目名称（非表字段）
     */
    @TableField(exist = false)
    private String parentName;
    /**
     * logo
     */
    private String logo;


    /**
     * 栏目类型
     */
    private String catalogType;

    /**
     * 跳转地址，标题栏目跳转地址
     */
    private String redirectUrl;

    /**
     * 是否生成静态页面
     */
    private Boolean staticFlag;

    /**
     * 栏目是否可见
     */
    private Boolean visibleFlag;

    /**
     * 栏目是否在标签中忽略
     */
    private Boolean tagIgnore;

    /**
     * 栏目首页命名
     */
    private String indexFileName;

    /**
     * 列表页命名规则
     */
    private String listNameRule;

    /**
     * 详情页命名规则
     */
    private String detailNameRule;

    /**
     * 子栏目数
     */
    private Integer childCount;

    /**
     * 内容数量
     */
    private Integer contentCount;

    /**
     * SEO关键词
     */
    private String seoKeywords;

    /**
     * SEO描述
     */
    private String seoDescription;

    /**
     * SEO标题
     */
    private String seoTitle;

    /**
     * 链接（非表字段）
     */
    @TableField(exist = false)
    private String link;

    /**
     * 列表页链接（无首页模板时与link一致）
     */
    @TableField(exist = false)
    private String listLink;

    /**
     * 发布通道配置
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, Map<String, Object>> publishPipeProps;

    /**
     * 扩展配置
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, String> configProps;

    /**
     * 链接（内部链接）
     */
    @TableField(exist = false)
    private String internalUrl;

    /**
     * 内容类型
     */
    @TableField(exist = false)
    private String[] contentType;

    /**
     * 是否禁用
     */
    @TableField(exist = false)
    private Boolean disabled;

    /** 子栏目 */
    @TableField(exist = false)
    private List<CmsColumnDO> children = new ArrayList<CmsColumnDO>();



    public Map<String, String> getConfigProps() {
        if (this.configProps == null) {
            this.configProps = new HashMap<>();
        }
        return configProps;
    }

    public Map<String, Object> getPublishPipeProps(String publishPipeCode) {
        if (this.publishPipeProps == null) {
            this.publishPipeProps = new HashMap<>();
        }
        return this.publishPipeProps.computeIfAbsent(publishPipeCode, k -> new HashMap<>());
    }

    public String getIndexTemplate(String publishPipeCode) {
        return PublishPipeProp_IndexTemplate.getValue(publishPipeCode, this.publishPipeProps);
    }

    public String getListTemplate(String publishPipeCode) {
        return PublishPipeProp_ListTemplate.getValue(publishPipeCode, this.publishPipeProps);
    }

    public boolean isStaticize() {
        return YesOrNo.isYes(this.staticFlag);
    }

    public boolean isVisible() {
        return YesOrNo.isYes(this.visibleFlag);
    }

    public boolean isEnable() {
        return CommonStatusEnum.isEnable(this.status);
    }

}