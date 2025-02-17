package cn.iocoder.yudao.module.spider.controller.admin.publish.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.security.Key;
import java.util.*;
import jakarta.validation.constraints.*;
/**
 * @author Lilia
 * @Description
 * @date 2024-10-16 4:30
 **/
@Schema(description = "管理后台 - 发布规则新增/修改 Request VO")
@Data
public class SpiderPublishSaveReqVO {

    @Schema(description = "索引id", example = "701")
    private Integer id;

    @Schema(description = "发布名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "好游")
    @NotEmpty(message = "发布名称不能为空")
    private String name;

    @Schema(description = "发布模型", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "发布模型不能为空")
    private Integer model;

    @Schema(description = "是否为默认数据源")
    private Boolean defaultDb;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "状态不能为空")
    private Boolean status;

    @Schema(description = "参数数组")
    private PublishProperties properties;

    @Schema(description = "数据源配置ID", example = "20652")
    private Integer dataSourceConfigId;

    @Schema(description = "数据表名", example = "芋艿")
    private String tableName;

    @Schema(description = "文件类型", example = "1")
    private Integer fileType;


    @Data
    public static class PublishProperties {
        private List<Params> headers;
        private List<Params> body;
    }

    @Data
    public static class Params {
        private String key;
        private String value;
    }

}