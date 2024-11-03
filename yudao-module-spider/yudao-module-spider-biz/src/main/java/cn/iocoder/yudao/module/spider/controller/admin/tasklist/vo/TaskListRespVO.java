package cn.iocoder.yudao.module.spider.controller.admin.tasklist.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;
import cn.iocoder.yudao.framework.excel.core.annotations.DictFormat;
import cn.iocoder.yudao.framework.excel.core.convert.DictConvert;
import cn.iocoder.yudao.module.spider.dal.dataobject.tasklist.TaskUrlDO;
import cn.iocoder.yudao.module.spider.dal.dataobject.tasklist.TaskRuleDO;
import cn.iocoder.yudao.module.spider.dal.dataobject.tasklist.TaskOtherDO;
/**
 * @author Lilia
 * @Description
 * @date 2024-10-03 16:24
 **/

@Schema(description = "管理后台 - 任务列表 Response VO")
@Data
@ExcelIgnoreUnannotated
public class TaskListRespVO {

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "索引id", requiredMode = Schema.RequiredMode.REQUIRED, example = "8066")
    @ExcelProperty("索引id")
    private Integer id;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty(value = "状态", converter = DictConvert.class)
    @DictFormat("common_status") // TODO 代码优化：建议设置到对应的 DictTypeConstants 枚举类中
    private Integer status;

    @Schema(description = "任务名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋艿")
    @ExcelProperty("任务名称")
    private String taskName;

    @Schema(description = "已采集量", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("已采集量")
    private Integer dataVolume;

    @Schema(description = "采集状态", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("采集状态")
    private Integer collectionStatus;

    @Schema(description = "入口链接", example = "https://www.qthy.cc")
    @ExcelProperty("入口链接")
    private String taskUrl;

    @Schema(description = "任务说明")
    @ExcelProperty("任务说明")
    private String taskText;

    @Schema(description = "关联的发布规则")
    @ExcelProperty("关联的发布规则")
    private String publishRules;

    @Schema(description = "链接规则列表")
    @ExcelProperty("链接规则列表")
    private List<TaskUrlDO> taskUrls;

    @Schema(description = "任务规则列表")
    @ExcelProperty("任务规则列表")
    private List<TaskRuleDO> taskRules;

    @Schema(description = "其他设置列表")
    @ExcelProperty("其他设置列表")
    private List<TaskOtherDO> taskOthers;

    @Schema(description = "采集进度索引")
    @ExcelProperty("采集进度索引")
    private String progressIndex;

    @Schema(description = "采集失败链接")
    @ExcelProperty("采集失败链接")
    private String failedUrls;

}