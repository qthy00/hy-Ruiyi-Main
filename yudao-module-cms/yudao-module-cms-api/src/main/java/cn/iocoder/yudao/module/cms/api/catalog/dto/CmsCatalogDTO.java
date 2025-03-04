package cn.iocoder.yudao.module.cms.api.catalog.dto;

import lombok.Data;

import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 08:16
 **/
@Data
public class CmsCatalogDTO {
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
     * 信息归属的数据表
     */
    private String tableName;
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
     * 子栏目id合集【逗号分割】
     */
    private String sonList;
    /**
     * 栏目简介
     */
    private String introduction;
    /**
     * 栏目页关键字
     */
    private String classPageKey;
    /**
     * 所属系统模型ID
     */
    private Integer modelId;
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
     * 枚举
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
    private String link;

    /**
     * 列表页链接（无首页模板时与link一致）
     */
    private String listLink;

    /**
     * 发布通道配置
     */
    private Map<String, Map<String, Object>> publishPipeProps;

    /**
     * 扩展配置
     */
    private Map<String, String> configProps;

}
