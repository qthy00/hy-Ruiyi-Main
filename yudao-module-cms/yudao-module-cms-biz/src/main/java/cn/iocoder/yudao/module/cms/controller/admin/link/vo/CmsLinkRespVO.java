package cn.iocoder.yudao.module.cms.controller.admin.link.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 网站友链配置 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsLinkRespVO {

    @Schema(description = "索引", requiredMode = Schema.RequiredMode.REQUIRED, example = "3738")
    @ExcelProperty("索引")
    private Long id;

    @Schema(description = "归属网站id", requiredMode = Schema.RequiredMode.REQUIRED, example = "23303")
    @ExcelProperty("归属网站id")
    private Long siteId;

    @Schema(description = "分组ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "8996")
    @ExcelProperty("分组ID")
    private Long groupId;

    @Schema(description = "名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    @ExcelProperty("名称")
    private String name;

    @Schema(description = "图标")
    @ExcelProperty("图标")
    private String logo;

    @Schema(description = "图标")
    @ExcelProperty("图标")
    private String src;

    @Schema(description = "链接", requiredMode = Schema.RequiredMode.REQUIRED, example = "https://www.qthy.cc")
    @ExcelProperty("链接")
    private String url;


    @Schema(description = "创建时间")
    @ExcelProperty("创建时间")
    private LocalDateTime updateTime;


}