package cn.iocoder.yudao.module.spider.controller.admin.task.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2024-11-12 20:07
 **/
@Schema(description = "管理后台 - Spider任务采集规则测试实例 请求 VO")
@Data
public class SpiderTaskSingleReqVO {

    @Schema(description = "采集任务ID", example = "1" )
    @NotNull(message = "采集任务不能为空")
    private Integer taskId;

    @Schema(description = "采集地址", example = "https://www.qthy.cc" )
    @NotNull(message =  "采集地址不能为空")
    private String targetUrl;
}
