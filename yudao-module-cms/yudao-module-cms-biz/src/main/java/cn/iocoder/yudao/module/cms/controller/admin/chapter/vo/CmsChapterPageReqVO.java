package cn.iocoder.yudao.module.cms.controller.admin.chapter.vo;

import lombok.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;
/**
 * @author Lilia
 * @Description
 * @date 2024-06-25 17:41
 **/
@Schema(description = "管理后台 - 章节分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CmsChapterPageReqVO extends PageParam {

    @Schema(description = "章节名")
    private String name;

    @Schema(description = "所属科目ID")
    private Long subjectId;

    @Schema(description = "所属站点ID")
    private Long siteId;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}