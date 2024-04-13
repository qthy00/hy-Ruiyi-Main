package cn.iocoder.yudao.module.cms.controller.admin.comment.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;
import cn.iocoder.yudao.framework.excel.core.annotations.DictFormat;
import cn.iocoder.yudao.framework.excel.core.convert.DictConvert;

@Schema(description = "管理后台 - 用户评论 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsCommentRespVO {

    @Schema(description = "索引id", requiredMode = Schema.RequiredMode.REQUIRED, example = "22033")
    @ExcelProperty("索引id")
    private Long id;

    @Schema(description = "评价人的用户编号，关联 MemberUserDO 的 id 编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "30978")
    @ExcelProperty("评价人的用户编号，关联 MemberUserDO 的 id 编号")
    private Long userId;

    @Schema(description = "评价人名称", example = "赵六")
    @ExcelProperty("评价人名称")
    private String userNickname;

    @Schema(description = "是否匿名", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty(value = "是否匿名", converter = DictConvert.class)
    @DictFormat("infra_boolean_string") // TODO 代码优化：建议设置到对应的 DictTypeConstants 枚举类中
    private Boolean anonymous;

    @Schema(description = "是否可见，true:显示false:隐藏")
    @ExcelProperty(value = "是否可见，true:显示false:隐藏", converter = DictConvert.class)
    @DictFormat("infra_boolean_string") // TODO 代码优化：建议设置到对应的 DictTypeConstants 枚举类中
    private Boolean visible;

    @Schema(description = "关联信息id", requiredMode = Schema.RequiredMode.REQUIRED, example = "8860")
    @ExcelProperty("关联信息id")
    private Long dataId;

    @Schema(description = "回复其他评论的id", example = "8455")
    @ExcelProperty("回复其他评论的id")
    private Integer replyId;

    @Schema(description = "评论内容", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("评论内容")
    private String content;

    @Schema(description = "评论图片地址数组")
    @ExcelProperty("评论图片地址数组")
    private String picUrls;

    @Schema(description = "创建时间")
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "归属网站id", example = "24571")
    @ExcelProperty("归属网站id")
    private Long webId;

}