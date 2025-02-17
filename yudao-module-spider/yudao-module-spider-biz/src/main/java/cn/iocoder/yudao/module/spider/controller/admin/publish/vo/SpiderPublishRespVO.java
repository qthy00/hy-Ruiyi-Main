package cn.iocoder.yudao.module.spider.controller.admin.publish.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;
/**
 * @author Lilia
 * @Description
 * @date 2024-10-16 17:59
 **/
@Schema(description = "管理后台 - 发布规则 Response VO")
@Data
@ExcelIgnoreUnannotated
public class SpiderPublishRespVO {

    @Schema(description = "索引id", requiredMode = Schema.RequiredMode.REQUIRED, example = "701")
    @ExcelProperty("索引id")
    private Integer id;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "关联任务id", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("关联任务id")
    private Integer taskIds;

    @Schema(description = "发布名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋艿")
    @ExcelProperty("发布名称")
    private String name;

    @Schema(description = "发布模型：1数据库、2web接口、3本地文件", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("发布模型：1数据库、2web接口、3本地文件")
    private Integer model;

    @Schema(description = "是否为默认数据源", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否为默认数据源")
    private Integer defaultDb;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("状态")
    private Integer status;

    @Schema(description = "参数数组", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("参数数组")
    private String properties;

    @Schema(description = "数据源配置ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "20652")
    @ExcelProperty("数据源配置ID")
    private Integer dataSourceConfigId;

    @Schema(description = "数据表名", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋艿")
    @ExcelProperty("数据表名")
    private String tableName;

    @Schema(description = "文件类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("文件类型")
    private Integer fileType;

}