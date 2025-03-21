package cn.iocoder.yudao.module.search.controller.admin.word.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/18 16:06
 **/
@Schema(description = "管理后台 - 搜索词置顶 Request VO")
@Data
public class SearchWordToppingReqVO {

    /**
     * 搜索词IDs
     */
    @Schema(description = "搜索词IDs")
    @NotEmpty
    private List<Long> wordIds;

    /**
     * 指定结束时间
     */
    @Schema(description = "指定结束时间")
    private LocalDateTime topEndTime;
}
