package cn.iocoder.yudao.module.cms.controller.admin.content.vo.media;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/25 04:35
 **/
@Schema(description = "管理后台 - 视频截图 Request VO")
@Data
public class VideoScreenshotReqVO {

    @Schema(description = "视频资源路径")
    @NotEmpty
    private String path;


    @Schema(description = "截图时间点")
    @NotNull
    @Min(0)
    private Long timestamp;
}
