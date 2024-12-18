package cn.iocoder.yudao.module.member.controller.admin.follow.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
/**
 * @author Lilia
 * @Description
 * @date 2024-12-16 16:04
 **/
@Schema(description = "管理后台 - 用户关注表新增/修改 Request VO")
@Data
public class FollowSaveReqVO {

    @Schema(description = "索引", requiredMode = Schema.RequiredMode.REQUIRED, example = "17963")
    private Long id;

    @Schema(description = "用户UID", requiredMode = Schema.RequiredMode.REQUIRED, example = "7846")
    private Long uerId;

    @Schema(description = "关注话题id", requiredMode = Schema.RequiredMode.REQUIRED, example = "7230")
    private Long topicId;

    @Schema(description = "关注用户id", requiredMode = Schema.RequiredMode.REQUIRED, example = "28878")
    private String memberId;

    @Schema(description = "类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "类型")
    private Integer type;


}