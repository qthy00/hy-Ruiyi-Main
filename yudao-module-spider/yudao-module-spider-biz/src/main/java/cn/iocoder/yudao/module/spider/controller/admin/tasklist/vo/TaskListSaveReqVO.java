package cn.iocoder.yudao.module.spider.controller.admin.tasklist.vo;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
import cn.iocoder.yudao.module.spider.dal.dataobject.tasklist.TaskUrlDO;
import cn.iocoder.yudao.module.spider.dal.dataobject.tasklist.TaskRuleDO;
import cn.iocoder.yudao.module.spider.dal.dataobject.tasklist.TaskOtherDO;

/**
 * @author Lilia
 * @Description
 * @date 2024-09-30 11:08
 **/
@Schema(description = "管理后台 - 任务列表新增/修改 Request VO")
@Data
public class TaskListSaveReqVO extends BaseDO {

    @Schema(description = "索引id", requiredMode = Schema.RequiredMode.REQUIRED, example = "8066")
    private Integer id;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "状态不能为空")
    private Integer status;

    @Schema(description = "任务名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋艿")
    @NotEmpty(message = "任务名称不能为空")
    private String taskName;

    @Schema(description = "入口链接", example = "https://www.qthy.cc")
    private String taskUrl;

    @Schema(description = "任务说明")
    private String taskText;

    @Schema(description = "采集状态")
    private Integer collectionStatus;

    @Schema(description = "采集量")
    private Integer dataVolume;

    @Schema(description = "采集失败地址")
    private String failedUrls;

    @Schema(description = "采集索引信息")
    private String progressIndex;

    @Schema(description = "关联的发布规则ID")
    private String publishRules;

    @Schema(description = "链接规则列表")
    private List<TaskUrlDO> taskUrls;

    @Schema(description = "任务规则列表")
    private List<TaskRuleDO> taskRules;

    @Schema(description = "其他设置列表")
    private List<TaskOtherDO> taskOthers;

}