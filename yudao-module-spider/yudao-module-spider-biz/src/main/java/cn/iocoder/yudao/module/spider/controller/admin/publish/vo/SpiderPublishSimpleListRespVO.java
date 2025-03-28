package cn.iocoder.yudao.module.spider.controller.admin.publish.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2024-10-16 17:59
 **/
@Schema(description = "管理后台 - 发布规则精简列表 Response VO")
@Data
public class SpiderPublishSimpleListRespVO {
    @Schema(description = "索引id", requiredMode = Schema.RequiredMode.REQUIRED, example = "701")
    private Integer id;

    @Schema(description = "发布名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;
}
