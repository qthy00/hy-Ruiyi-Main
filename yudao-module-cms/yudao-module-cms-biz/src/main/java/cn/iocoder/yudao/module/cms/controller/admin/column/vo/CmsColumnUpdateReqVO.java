package cn.iocoder.yudao.module.cms.controller.admin.column.vo;

import cn.iocoder.yudao.module.cms.controller.admin.publishPipe.vo.CmsPublishPipePropVO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/3 17:52
 **/
@Schema(description = "管理后台 - 栏目编辑 Request VO")
@Data
public class CmsColumnUpdateReqVO {
    @Schema(description = "栏目ID")
    private Long id;

    @Schema(description = "栏目名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "栏目名称不能为空")
    private String name;

    @Schema(description = "栏目logo", requiredMode = Schema.RequiredMode.REQUIRED)
    private String logo;

    @Schema(description = "栏目别名", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "栏目别名不能为空")
    private String alias;

    @Schema(description = "栏目简称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String aliasName;

    @Schema(description = "栏目目录")
    @NotEmpty(message = "栏目目录不能为空")
    private String classUrl;

    @Schema(description = "栏目简介")
    private String introduction;

    @Schema(description = "是否静态化")
    private Boolean staticFlag;

    @Schema(description = "是否为终极栏目")
    private Boolean isLast;

    @Schema(description = "栏目是否在标签中忽略")
    private Boolean tagIgnore;

    @Schema(description = "栏目类型")
    @NotEmpty
    private String catalogType;

    @Schema(description = "标题栏目跳转地址")
    private String redirectUrl;

    @Schema(description = "内容路径规则")
    private String detailNameRule;

    @Schema(description = "SEO关键词")
    private String seoKeywords;

    @Schema(description = "SEO描述")
    private String seoDescription;

    @Schema(description = "SEO标题")
    private String seoTitle;

    @Schema(description = "排序")
    private String myOrder;

    @Schema(description = "栏目发布通道数据")
    private List<CmsPublishPipePropVO> publishPipeData;

    @Schema(description = "自定义参数")
    private Map<String, Object> params;
}
