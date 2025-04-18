package cn.iocoder.yudao.module.cms.controller.admin.model.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 内容模型分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CmsModelPageReqVO extends PageParam {


    @Schema(description = "模型名称", example = "赵六")
    private String name;

    @Schema(description = "模型编码", example = "code")
    private String code;

    @Schema(description = "所属站点ID")
    private Long ownerId;

    @Schema(description = "所属站点ID")
    private String ownerType;

    @Schema(description = "内容类型", example = "image")
    private List<String> contentType;

}