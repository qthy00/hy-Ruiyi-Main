package cn.iocoder.yudao.module.member.controller.app.searchHistory.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 用户搜索记录表分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class AppMemberSearchHistoryPageReqVO extends PageParam {

    @Schema(description = "用户uid", example = "9807")
    private Integer uid;

    @Schema(description = "搜索关键词")
    private String keyword;

    @Schema(description = "关键词分词")
    private String vicword;

    @Schema(description = "搜索次数")
    private Integer num;

    @Schema(description = "搜索结果")
    private String result;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}