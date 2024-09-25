package cn.iocoder.yudao.module.cms.controller.admin.friendLink.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;
import cn.iocoder.yudao.framework.excel.core.annotations.DictFormat;
import cn.iocoder.yudao.framework.excel.core.convert.DictConvert;

/**
 * @author qthy-Lilia
 */
@Schema(description = "管理后台 - 网站友链配置 Response VO")
@Data
@ExcelIgnoreUnannotated
public class FriendLinkRespVO {

    @Schema(description = "索引", requiredMode = Schema.RequiredMode.REQUIRED, example = "10560")
    @ExcelProperty("索引")
    private Long id;

    @Schema(description = "名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    @ExcelProperty("名称")
    private String name;

    @Schema(description = "图标")
    @ExcelProperty("图标")
    private String logo;

    @Schema(description = "链接", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("链接")
    private String url;

    @Schema(description = "介绍")
    @ExcelProperty("介绍")
    private String introduce;

    @Schema(description = "到期时间")
    @ExcelProperty("到期时间")
    private LocalDateTime expirationTime;

    @Schema(description = "点击数次", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("点击数次")
    private Long onclick;

    @Schema(description = "状态", example = "1")
    @ExcelProperty(value = "状态", converter = DictConvert.class)
    @DictFormat("common_status") // TODO 代码优化：建议设置到对应的 DictTypeConstants 枚举类中
    private Integer status;

    @Schema(description = "创建时间")
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}