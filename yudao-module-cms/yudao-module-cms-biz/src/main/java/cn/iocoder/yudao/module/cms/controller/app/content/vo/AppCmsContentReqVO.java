package cn.iocoder.yudao.module.cms.controller.app.content.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2026/1/20 18:43
 **/
@Schema(description = "用户APP - 信息内容 Request VO")
@Data
public class AppCmsContentReqVO {
    @Schema(description = "所属站点ID")
    private Long siteId;

    @Schema(description = "内容类型")
    private String contentType;

    @Schema(description = "栏目ID")
    private Long catalogId;

    @Schema(description = "栏目ID集")
    private List<Long> catalogIds;

    @Schema(description = "栏目别名")
    private String catalogAlias;

    @Schema(description = "内容状态")
    private String status;

    @Schema(description = "包含内容属性")
    private List<String> hasAttr;

    @Schema(description = "不包含内容属性")
    private List<String> noAttr;

    @Schema(description = "标签")
    private List<String> tags;

    @Schema(description = "排序方式：Recent、Views、Default")
    private String sort;

    @Schema(description = "查询数量")
    private Integer limit;

    @Schema(description = "sql条件")
    private String condition;


}