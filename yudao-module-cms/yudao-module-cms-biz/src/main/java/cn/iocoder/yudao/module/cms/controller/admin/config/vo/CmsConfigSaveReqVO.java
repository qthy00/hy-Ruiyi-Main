package cn.iocoder.yudao.module.cms.controller.admin.config.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
/**
 * @author Lilia
 * @Description
 * @date 2024/4/17 8:48
 **/
@Schema(description = "管理后台 - 网站基础设置新增/修改 Request VO")
@Data
public class CmsConfigSaveReqVO {

    private Integer id;

    @Schema(description = "是否开启屏蔽关键字", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否开启屏蔽关键字不能为空")
    private Boolean shield;

    @Schema(description = "是否开启注册", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否开启注册不能为空")
    private Boolean register;

    @Schema(description = "是否开启投稿", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否开启投稿不能为空")
    private Boolean contribution;

    @Schema(description = "是否开启水印", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否开启水印不能为空")
    private Boolean watermark;

    @Schema(description = "是否开启防采集", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否开启防采集不能为空")
    private Boolean defenseAcq;

    @Schema(description = "评论间隔-秒", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer commentGap;

    @Schema(description = "搜索间隔-秒", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer searchGap;

}