package cn.iocoder.yudao.module.bbs.controller.admin.comment.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 论坛评论 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ForumCommentRespVO {

    @Schema(description = "索引ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "8176")
    @ExcelProperty("索引ID")
    private Long id;

    @Schema(description = "用户唯一ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "4908")
    @ExcelProperty("用户唯一ID")
    private String uid;

    @Schema(description = "帖子ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "16098")
    @ExcelProperty("帖子ID")
    private Long postId;

    @Schema(description = "是否为员工", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否为员工")
    private Boolean staff;

    @Schema(description = "话题", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("话题")
    private String content;

    @Schema(description = "排序", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("排序")
    private Integer sort;

    @Schema(description = "IP地址", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("IP地址")
    private String ip;

    @Schema(description = "状态 10.待审核 20.已发布 110.待审核用户删除 120.已发布用户删除 100010.待审核员工删除 100020.已发布员工删除", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("状态 10.待审核 20.已发布 110.待审核用户删除 120.已发布用户删除 100010.待审核员工删除 100020.已发布员工删除")
    private Integer status;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}