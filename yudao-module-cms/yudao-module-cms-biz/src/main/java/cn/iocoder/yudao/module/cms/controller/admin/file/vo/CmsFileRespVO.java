package cn.iocoder.yudao.module.cms.controller.admin.file.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/18 18:39
 **/
@Schema(description = "管理后台 - 文件 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsFileRespVO {

    @Schema(description = "目录路径", requiredMode = Schema.RequiredMode.REQUIRED)
    private String filePath;

    @Schema(description = "文件/目录名", requiredMode = Schema.RequiredMode.REQUIRED)
    private String fileName;

    @Schema(description = "是否为目录", requiredMode = Schema.RequiredMode.REQUIRED)
    private Boolean isDirectory;

    @Schema(description = "是否可编辑")
    private Boolean canEdit = false;

    @Schema(description = "文件大小")
    private String fileSize;

    @Schema(description = "修改时间")
    private LocalDateTime modifyTime;
}
