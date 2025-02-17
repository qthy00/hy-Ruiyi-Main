package cn.iocoder.yudao.module.spider.controller.admin.tasklist.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2024-09-26 21:56
 **/
@Schema(description = "管理后台 - 任务链接规则的新增/修改 Request VO")
@Data
public class TaskUrlRuleSaveReqVO {

    @Schema(description = "索引id", requiredMode = Schema.RequiredMode.REQUIRED, example = "8066")
    private Integer id;

    @Schema(description = "任务id", requiredMode = Schema.RequiredMode.REQUIRED )
    private Long taskId;

    @Schema(description = "规则名称")
    private String name;

    @Schema(description = "规则起始地址")
    private String urls;

    @Schema(description = "规则状态")
    private Integer status;

    @Schema(description = "内容网址获取规则")
    private String urlsRule;

    @Schema(description = "拼接地址")
    private String sewUrl;

    @Schema(description = "设置区域")
    private UrlsSetting urlsSetting;

    @Schema(description = "链接过滤")
    private UrlsFilter urlsFilter;

    static class UrlsSetting {
        @Schema(description = "起始区域")
        private String start;

        @Schema(description = "结束区域")
        private String end;
    }

    static class UrlsFilter {
        @Schema(description = "必须包含")
        private String include;

        @Schema(description = "不得包含")
        private String exclude;
    }

}
