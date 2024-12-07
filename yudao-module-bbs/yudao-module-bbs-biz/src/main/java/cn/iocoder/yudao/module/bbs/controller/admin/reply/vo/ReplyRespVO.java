package cn.iocoder.yudao.module.bbs.controller.admin.reply.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 论坛回复 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ReplyRespVO {

    @Schema(description = "索引ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "4216")
    @ExcelProperty("索引ID")
    private Long id;

    @Schema(description = "父回复ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "3928")
    @ExcelProperty("父回复ID")
    private Long pid;

    @Schema(description = "用户唯一ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "11447")
    @ExcelProperty("用户唯一ID")
    private String uid;

    @Schema(description = "被回复用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "17101")
    @ExcelProperty("被回复用户ID")
    private String toUid;

    @Schema(description = "评论ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "19855")
    @ExcelProperty("评论ID")
    private Long commentId;

    @Schema(description = "是否为员工", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否为员工")
    private Boolean staff;

    @Schema(description = "内容", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("内容")
    private String content;

    @Schema(description = "排序", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("排序")
    private Integer sort;

    @Schema(description = "IP地址", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("IP地址")
    private String ip;

    @Schema(description = "状态 10.待审核 20.已发布 ", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("状态 10.待审核 20.已发布 ")
    private Integer status;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}