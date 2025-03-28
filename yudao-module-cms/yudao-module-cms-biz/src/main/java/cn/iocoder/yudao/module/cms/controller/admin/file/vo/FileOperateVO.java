package cn.iocoder.yudao.module.cms.controller.admin.file.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/27 14:09
 **/
@Data
@Schema(description = "管理后台 - 文件操作 Response VO")
public class FileOperateVO {

    /*
     * 文件路径
     */
    @NotNull
    @Schema(description = "文件路径")
    private String filePath;

    /*
     * 重名名名称
     */
    @Schema(description = "重名名名称")
    private String rename;

    /*
     * 文件内容
     */
    @Schema(description = "文件内容")
    private String fileContent;
}
