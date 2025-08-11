package cn.iocoder.yudao.module.member.controller.admin.searchHistory.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - 用户搜索记录表新增/修改 Request VO")
@Data
public class MemberSearchHistorySaveReqVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "27590")
    private Long id;

    @Schema(description = "用户uid", requiredMode = Schema.RequiredMode.REQUIRED, example = "9807")
    @NotNull(message = "用户uid不能为空")
    private Integer uid;

    @Schema(description = "搜索关键词", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "搜索关键词不能为空")
    private String keyword;

    @Schema(description = "关键词分词", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "关键词分词不能为空")
    private String vicword;

    @Schema(description = "搜索次数", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "搜索次数不能为空")
    private Integer num;

    @Schema(description = "搜索结果")
    private String result;

}