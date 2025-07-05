package cn.iocoder.yudao.module.member.controller.admin.favorite.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
/**
 * @author Lilia
 * @Description
 * @date 2024-12-20 0:12
 **/
@Schema(description = "管理后台 - 用户收藏表新增/修改 Request VO")
@Data
public class FavoriteSaveReqVO {

    @Schema(description = "索引", requiredMode = Schema.RequiredMode.REQUIRED, example = "2155")
    private Long id;

    @Schema(description = "会员ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "8695")
    private Long userId;

    private Long siteId;

    @Schema(description = "收藏类型: 0 论坛帖子", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private String type;

    @Schema(description = "收藏信息ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "12933")
    @NotNull(message = "收藏信息ID不能为空")
    private Long dataId;

    @Schema(description = "是否收藏")
    @NotNull(message = "是否收藏不能为空")
    private Boolean isFavorite;



}