package cn.iocoder.yudao.module.cms.controller.app.category.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2026/1/19 21:24
 **/
@Schema(description = "用户APP - 栏目/专题列表 Request VO")
@Data
public class AppCmsCatalogListReqVO {
    @Schema(description = "所属站点ID")
    private Long siteId;

    @Schema(description = "栏目/专题别名")
    private String alias;

    @Schema(description = "栏目/专题ID")
    private Long id;

    @Schema(description = "是否为终极栏目")
    private Boolean isLast;

    @Schema(description = "数据获取范围，值为`Root`时忽略属性`id`、`alias`")
    private String level;

    @Schema(description = "是否为专题")
    private Boolean isTopic;

    @Schema(description = "查询数量")
    private Integer limit;

}