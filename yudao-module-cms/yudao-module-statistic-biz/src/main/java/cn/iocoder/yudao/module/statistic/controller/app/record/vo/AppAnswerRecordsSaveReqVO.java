package cn.iocoder.yudao.module.statistic.controller.app.record.vo;

import cn.iocoder.yudao.module.statistic.dal.dataobject.record.CmsAnswerRecordsDO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2024-09-13 23:53
 **/
@Schema(description = "APP - 用户答题记录新增/修改 Request VO")
@Data
public class AppAnswerRecordsSaveReqVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "用户唯一id", requiredMode = Schema.RequiredMode.REQUIRED, example = "21169")
    @NotEmpty(message = "用户唯一id不能为空")
    private String uid;

    @Schema(description = "题目")
    private List<CmsAnswerRecordsDO> questions;



}
