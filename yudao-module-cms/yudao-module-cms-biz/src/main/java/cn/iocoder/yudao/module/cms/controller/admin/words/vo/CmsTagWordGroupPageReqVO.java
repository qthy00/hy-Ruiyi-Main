package cn.iocoder.yudao.module.cms.controller.admin.words.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 标签词组分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CmsTagWordGroupPageReqVO extends PageParam {

    @Schema(description = "父级ID", example = "1718")
    private Long parentId;

    @Schema(description = "名称", example = "王五")
    private String name;

    @Schema(description = "唯一编码")
    private String code;

    @Schema(description = "图片")
    private String logo;

    @Schema(description = "排序标识")
    private Long sortFlag;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

    @Schema(description = "备注", example = "随便")
    private String remark;

    @Schema(description = "所属站点")
    private String owner;

    @Schema(description = "总词数")
    private Long wordTotal;

}