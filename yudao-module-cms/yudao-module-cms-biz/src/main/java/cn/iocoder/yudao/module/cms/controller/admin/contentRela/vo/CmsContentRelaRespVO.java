package cn.iocoder.yudao.module.cms.controller.admin.contentRela.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 相关内容 Response VO")
@Data
public class CmsContentRelaRespVO {

    @Schema(description = "ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "20515")
    private Long id;

    @Schema(description = "标题", example = "你说的对")
    private String title;

    @Schema(description = "是否置顶")
    private Long topFlag;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "发布时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime publishDate;


}