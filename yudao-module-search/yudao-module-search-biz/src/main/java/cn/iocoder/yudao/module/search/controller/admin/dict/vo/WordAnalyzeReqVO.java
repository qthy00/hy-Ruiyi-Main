package cn.iocoder.yudao.module.search.controller.admin.dict.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/18 14:51
 **/
@Schema(description = "管理后台 - 检索词 Request VO")
@Data
public class WordAnalyzeReqVO {

    @Schema(description = "类型")
    @NotEmpty(message = "类型不能为空")
    private String type;

    @Schema(description = "文本")
    @NotEmpty(message = "文本不能为空")
    private String text;
}
