package cn.iocoder.yudao.module.cms.controller.app.content.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author Lilia
 * @Description
 * @date 2025/6/30 23:49
 **/
@Data
@Schema(description = "用户 APP - 在线工具库 Response VO")
public class AppCmsArticleRespVO {

    @Schema(description = "工具ID")
    private Long id;

    @Schema(description = "标题")
    private String title;

    private String contentHtml;

    private LocalDateTime publishDate;
}
