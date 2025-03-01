package cn.iocoder.yudao.module.cms.controller.admin.words.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/28 18:51
 **/
@Schema(description = "管理后台 - 标签词批量新增 Request VO")
@Data
public class CmsTagWordBatchSaveReqVO {

    @Schema(description = "分组ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "6541")
    @NotNull(message = "分组ID不能为空")
    private Long groupId;

    @Schema(description = "词汇", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "词汇不能为空")
    private List<String> words;
}
