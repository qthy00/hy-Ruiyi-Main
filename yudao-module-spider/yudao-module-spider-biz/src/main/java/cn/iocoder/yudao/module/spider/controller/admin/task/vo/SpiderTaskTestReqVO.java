package cn.iocoder.yudao.module.spider.controller.admin.task.vo;

import cn.iocoder.yudao.module.spider.controller.admin.tasklist.vo.dal.dataobject.tasklist.TaskRuleDO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2024-10-04 6:27
 **/
@Schema(description = "管理后台 - Spider任务采集规则测试实例 请求 VO")
@Data
public class SpiderTaskTestReqVO {

    @Schema(description = "测试地址", example = "https://www.qthy.cc" )
    @NotNull(message = "测试地址不能为空")
    private String url;

    @Schema(description = "采集规则列表")
    private List<TaskRuleDO> taskRule;
}
