package cn.iocoder.yudao.module.cms.controller.admin.column.vo;

import cn.iocoder.yudao.module.cms.controller.admin.publishPipe.vo.CmsPublishPipePropVO;
import cn.iocoder.yudao.module.cms.controller.admin.subject.vo.CmsSubjectSimpleRespVO;
import cn.iocoder.yudao.module.cms.enums.DictTypeConstants;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;
import cn.iocoder.yudao.framework.excel.core.annotations.DictFormat;
import cn.iocoder.yudao.framework.excel.core.convert.DictConvert;
/**
 * @author 好游-叶福东
 * @date 2024年04月16日 16:23
 *
 *  代码说明：
 *      1.响应数据返回
 *      2.
 */


@Schema(description = "管理后台 - 栏目管理 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsColumnRespVO {

    @Schema(description = "栏目id", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("栏目id")
    private Long id;

    @Schema(description = "父栏目id", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("父栏目id")
    private Long parentId;

    @Schema(description = "站点ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("站点ID")
    private Long siteId;

    @Schema(description = "栏目名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("栏目名称")
    private String name;

    @Schema(description = "栏目简称", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("栏目简称")
    private String aliasName;

    @Schema(description = "栏目别名", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("栏目别名")
    private String alias;

    @Schema(description = "栏目引导图", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("栏目引导图")
    private String logo;

    @Schema(description = "栏目引导图显示地址", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("栏目引导图显示地址")
    private String logoSrc;

    @Schema(description = "所属数据表", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("所属数据表")
    private String tableName;

    @Schema(description = "父栏目id合集【逗号分割】")
    @ExcelProperty("父栏目id合集【逗号分割】")
    private String parentList;

    @Schema(description = "子栏目id合集【逗号分割】")
    @ExcelProperty("子栏目id合集【逗号分割】")
    private String sonList;

    @Schema(description = "栏目类型")
    @ExcelProperty("栏目类型")
    private String catalogType;

    @Schema(description = "科目")
    @ExcelProperty("科目")
    private List<CmsSubjectSimpleRespVO> subjects;

    @Schema(description = "栏目简介")
    @ExcelProperty("栏目简介")
    private String introduction;

    @Schema(description = "栏目页关键字")
    @ExcelProperty("栏目页关键字")
    private String classPageKey;

    @Schema(description = "栏目点击数", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("栏目点击数")
    private Long onclick;

    @Schema(description = "栏目目录")
    @ExcelProperty("栏目目录")
    private String classUrl;

    @Schema(description = "显示总记录数", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("显示总记录数")
    private Integer maxNum;

    @Schema(description = "排序", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("排序")
    private Long myOrder;


    @Schema(description = "是否为终极栏目", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty(value = "是否为终极栏目", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.BOOLEAN_STRING)
    private Boolean isLast;

    @Schema(description = "是否需要审核", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty(value = "是否需要审核", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.BOOLEAN_STRING)
    private Boolean isChecked;

    @Schema(description = "是否开启评论", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty(value = "是否开启评论", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.BOOLEAN_STRING)
    private Boolean isOpenComment;

    @Schema(description = "是否开放投稿", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty(value = "是否开放投稿", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.BOOLEAN_STRING)
    private Boolean isOpenContribute;

    @Schema(description = "状态")
    @ExcelProperty(value = "状态", converter = DictConvert.class)
    @DictFormat("common_status") // TODO 代码优化：建议设置到对应的 DictTypeConstants 枚举类中
    private Integer status;

    @Schema(description = "创建时间")
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "标题栏目跳转地址")
    @ExcelProperty("标题栏目跳转地址")
    private String redirectUrl;

    @Schema(description = "栏目层级")
    @ExcelProperty("栏目层级")
    private Integer level;

    @Schema(description = "子栏目数")
    @ExcelProperty("子栏目数")
    private String childCount;

    @Schema(description = "内容数量")
    @ExcelProperty("内容数量")
    private Integer contentCount;

    @Schema(description = "SEO关键词")
    @ExcelProperty("SEO关键词")
    private String seoKeywords;

    @Schema(description = "SEO描述")
    @ExcelProperty("SEO描述")
    private String seoDescription;

    @Schema(description = "SEO标题")
    @ExcelProperty("SEO标题")
    private String seoTitle;

    @Schema(description = "栏目链接")
    @ExcelProperty("栏目链接")
    private String link;

    @Schema(description = "列表页链接（无首页模板时与link一致）")
    @ExcelProperty("列表页链接（无首页模板时与link一致）")
    private String listLink;

    @Schema(description = "扩展配置")
    @ExcelProperty("扩展配置")
    private Map<String, String> configProps;

    @Schema(description = "是否可见")
    private Boolean visibleFlag;

    @Schema(description = "是否静态化")
    private Boolean staticFlag;

    @Schema(description = "栏目是否在标签中忽略")
    private Boolean tagIgnore;

    @Schema(description = "自定义首页文件名")
    private String indexFileName;

    @Schema(description = "列表页文件名规则")
    private String listNameRule;

    @Schema(description = "详情页文件名规则")
    private String detailNameRule;

    @Schema(description = "栏目发布通道数据")
    private List<CmsPublishPipePropVO> publishPipeData;

}