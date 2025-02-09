package cn.iocoder.yudao.module.search.controller.admin.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2025/1/20 22:18
 **/
@Schema(description = "CMS - 全文检索（题目） Request VO")
@Data
public class CmsSearchQuestionReqVO extends PageParam {
    @Schema(description = "关键词")
    private String keyword;

    @Schema(description = "重复率")
    private Integer threshold;

    @Schema(description = "是否刷新数据")
    private Boolean cacheClear;

    @Schema(description = "栏目ID")
    private Long categoryId;

    @Schema(description = "起始索引值")
    private Long startId;

    @Schema(description = "结束索引值")
    private Long endId;
}
