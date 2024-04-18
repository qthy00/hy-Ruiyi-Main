package cn.iocoder.yudao.module.cms.controller.admin.infozone.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Schema(description = "管理后台 - 专区管理新增/修改 Request VO")
@Data
public class InfoZoneSaveReqVO {

    @Schema(description = "索引id", example = "26771")
    private Long id;

    @Schema(description = "归属栏目id", example = "26771")
    private Long classId;

    @Schema(description = "关联信息id", example = "26834")
    private String linkId;

    @Schema(description = "专区名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    @NotEmpty(message = "专区名称不能为空")
    private String name;

    @Schema(description = "专区别名")
    private String bnama;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "专区路由", requiredMode = Schema.RequiredMode.REQUIRED, example = "https://www.iocoder.cn")
    @NotEmpty(message = "专区路由不能为空")
    private String classUrl;

    @Schema(description = "搜索关键字")
    private String keyword;

    @Schema(description = "专区图片")
    private String titleImage;

    @Schema(description = "宣传展示图")
    private String promoImage;

    @Schema(description = "内容简介")
    private String contentIntro;

    @Schema(description = "所属系统模型ID", example = "889")
    private Integer modelId;

    @Schema(description = "列表模板ID", example = "20544")
    private Integer listTempId;

    @Schema(description = "内容模板ID", example = "21321")
    private Integer contentTempId;

    @Schema(description = "点击数")
    private Long onclick;

    @Schema(description = "显示总记录数")
    private Integer maxNum;

    @Schema(description = "排序", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "排序不能为空")
    private Integer myOrder;

    @Schema(description = "赞次数")
    private Long countLike;

    @Schema(description = "踩次数")
    private Long countDisliking;

    @Schema(description = "收藏次数")
    private Long countCollection;

    @Schema(description = "评分")
    private BigDecimal countScore;

    @Schema(description = "信息默认是否审核", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "信息默认是否审核不能为空")
    private Integer isChecked;

    @Schema(description = "是否开启评论", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否开启评论不能为空")
    private Integer isOpenComment;

    @Schema(description = "是否开放投稿", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否开放投稿不能为空")
    private Integer isOpenContribute;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "状态不能为空")
    private Integer status;

}