package cn.iocoder.yudao.module.spider.controller.admin.task.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2024-11-01 3:57
 **/
@Schema(description = "管理后台 - Spider任务采集规则测试实例 Response VO")
@Data
public class SpiderTaskTestListRespVO {
    @Schema(description = "规则名")
    private String title;

    @Schema(description = "内容页列表")
    private List<String> urls;
}
