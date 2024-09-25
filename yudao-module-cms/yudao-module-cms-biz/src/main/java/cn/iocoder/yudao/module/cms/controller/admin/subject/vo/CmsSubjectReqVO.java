package cn.iocoder.yudao.module.cms.controller.admin.subject.vo;

import lombok.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;
/**
 * @author Lilia
 * @Description
 * @date 2024-05-31 17:03
 **/
@Schema(description = "管理后台 - 科目分页 Request VO")
@Data
@ToString(callSuper = true)
public class CmsSubjectReqVO {

    @Schema(description = "科目名", example = "张三")
    private String name;

    @Schema(description = "所属栏目ID", example = "29518")
    private Long categoryId;

    @Schema(description = "是否默认")
    private Integer isDefault;

    @Schema(description = "所属站点ID", example = "1")
    private Long siteId;

}