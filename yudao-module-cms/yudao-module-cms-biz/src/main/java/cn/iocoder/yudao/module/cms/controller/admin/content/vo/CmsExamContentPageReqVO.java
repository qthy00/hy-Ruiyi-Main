package cn.iocoder.yudao.module.cms.controller.admin.content.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * @author Lilia
 * @Description
 * @date 2024/4/19 9:05
 **/
@Schema(description = "CMS-题库分页响应VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CmsExamContentPageReqVO extends PageParam {

    @Schema(description = "索引id")
    private Long id;

    @Schema(description = "归属栏目id")
    private Long classId;

    @Schema(description = "归属站点id")
    private Long siteId;

    @Schema(description = "类型")
    private Integer pattern;

    @Schema(description = "题目类型")
    private Integer questionType;

    @Schema(description = "试题难度")
    private Integer difficulty;

    @Schema(description = "题面内容")
    private String content;

    @Schema(description = "答题次数")
    private Long num;

    @Schema(description = "答题正确次数")
    private Long correctNum;


}