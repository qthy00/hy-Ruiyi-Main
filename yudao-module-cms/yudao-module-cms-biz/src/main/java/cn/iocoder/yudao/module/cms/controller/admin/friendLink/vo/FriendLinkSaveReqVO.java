package cn.iocoder.yudao.module.cms.controller.admin.friendLink.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

/**
 * @author qthy-Lilia
 */
@Schema(description = "管理后台 - 网站友链配置新增/修改 Request VO")
@Data
public class FriendLinkSaveReqVO {

    @Schema(description = "索引", requiredMode = Schema.RequiredMode.REQUIRED, example = "10560")
    private Long id;

    @Schema(description = "站点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long webId;

    @Schema(description = "名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    @NotEmpty(message = "名称不能为空")
    private String name;

    @Schema(description = "图标")
    private String logo;

    @Schema(description = "链接", requiredMode = Schema.RequiredMode.REQUIRED, example = "https://www.iocoder.cn")
    @NotEmpty(message = "链接不能为空")
    private String url;

    @Schema(description = "介绍")
    private String introduce;

    @Schema(description = "到期时间")
    private LocalDateTime expirationTime;

    @Schema(description = "点击数次", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long onclick;

    @Schema(description = "排序")
    private Integer myOrder;

    @Schema(description = "状态", example = "1")
    private Integer status;

}