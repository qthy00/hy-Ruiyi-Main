package cn.iocoder.yudao.module.cms.controller.admin.file.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.w3c.dom.stylesheets.LinkStyle;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/27 14:09
 **/
@Data
@Schema(description = "管理后台 - 文件操作 Response VO")
public class FileDeleteVO {

    /*
     * 文件路径
     */
    @NotNull
    @Schema(description = "文件路径")
    private List<String> paths;

}
