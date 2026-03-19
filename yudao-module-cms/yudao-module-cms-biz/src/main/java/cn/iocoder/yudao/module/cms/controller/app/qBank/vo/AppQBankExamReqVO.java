package cn.iocoder.yudao.module.cms.controller.app.qBank.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2026/1/20 18:43
 **/
@Schema(description = "用户APP - 信息内容 Request VO")
@Data
public class AppQBankExamReqVO {
    @Schema(description = "所属站点ID")
    private Long siteId;

    @Schema(description = "栏目ID")
    private Long catalogId;

    @Schema(description = "栏目别名")
    private String catalogAlias;

    @Schema(description = "栏目数据获取范围，值为`Root`时忽略属性`id`、`alias`")
    private String level;

    @Schema(description = "是否按栏目分组")
    private Boolean group;

    @Schema(description = "查询数量")
    private Integer limit;


}