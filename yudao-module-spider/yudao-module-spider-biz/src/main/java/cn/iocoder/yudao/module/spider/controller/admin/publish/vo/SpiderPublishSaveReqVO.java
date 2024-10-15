package cn.iocoder.yudao.module.spider.controller.admin.publish.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 发布规则新增/修改 Request VO")
@Data
public class SpiderPublishSaveReqVO {

    @Schema(description = "索引id", requiredMode = Schema.RequiredMode.REQUIRED, example = "701")
    private Integer id;

    @Schema(description = "关联任务id", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "关联任务id不能为空")
    private Integer taskIds;

    @Schema(description = "发布名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋艿")
    @NotEmpty(message = "发布名称不能为空")
    private String name;

    @Schema(description = "发布模型：1数据库、2web接口、3本地文件", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "发布模型：1数据库、2web接口、3本地文件不能为空")
    private Integer model;

    @Schema(description = "是否为默认数据源", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否为默认数据源不能为空")
    private Boolean defaultDb;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "状态不能为空")
    private Boolean status;

    @Schema(description = "参数数组", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "参数数组不能为空")
    private String properties;

    @Schema(description = "数据源配置ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "20652")
    @NotNull(message = "数据源配置ID不能为空")
    private Integer dataSourceConfigId;

    @Schema(description = "数据表名", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋艿")
    @NotEmpty(message = "数据表名不能为空")
    private String tableName;

    @Schema(description = "文件类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "文件类型不能为空")
    private Integer fileType;

}