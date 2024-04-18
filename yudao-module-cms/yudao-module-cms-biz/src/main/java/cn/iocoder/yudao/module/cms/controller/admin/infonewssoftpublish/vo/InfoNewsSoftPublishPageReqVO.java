package cn.iocoder.yudao.module.cms.controller.admin.infonewssoftpublish.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 软件类资讯表 - 正常信息分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class InfoNewsSoftPublishPageReqVO extends PageParam {

    @Schema(description = "索引id")
    private Long id;

    @Schema(description = "是否原创-cms_info_original字典")
    private Integer infoOriginal;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "副标题")
    private String titleSub;

    @Schema(description = "关键字")
    private String keyword;

    @Schema(description = "信息来源")
    private String infoSource;

    @Schema(description = "是否推荐(可以用户自行购买推荐)，读取时如果非默认值则为推荐信息，从推荐表中获取推荐级别")
    private Boolean paid;

    @Schema(description = "是否有评论(非默认值则读取评论相关表)")
    private Boolean comment;

    @Schema(description = "状态", example = "1")
    private Boolean status;

    @Schema(description = "点击次数")
    private Long countClick;

    @Schema(description = "赞次数")
    private Long countLike;

    @Schema(description = "踩次数")
    private Long countDisliking;

    @Schema(description = "收藏次数")
    private Long countCollection;

    @Schema(description = "评分")
    private BigDecimal countScore;

}