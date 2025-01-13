package cn.iocoder.yudao.module.cms.controller.admin.content.vo;

import lombok.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import java.math.BigDecimal;
/**
 * @author Lilia
 * @Description
 * @date 2024/4/19 9:05
 **/
@Schema(description = "管理后台 - 软件类资讯表 - 正常信息分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CmsContentPageReqVO extends PageParam {

    @Schema(description = "索引id")
    private Long id;

    @Schema(description = "所属数据表")
    private String tableName;

    @Schema(description = "栏目id")
    private Long categoryId;

    @Schema(description = "科目id")
    private Long subjectId;

    @Schema(description = "所属章节")
    private Long chapterId;

    @Schema(description = "所属小节")
    private Long sectionId;

    @Schema(description = "是否已分配科目")
    private Integer subjected;

    @Schema(description = "题目类型")
    private Integer pattern;

    @Schema(description = "题目出处")
    private String origin;

    @Schema(description = "是否有科目")
    private String isExistSubject;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "是否原创-cms_info_original字典")
    private Integer infoOriginal;

    @Schema(description = "是否推荐(可以用户自行购买推荐)，读取时如果非默认值则为推荐信息，从推荐表中获取推荐级别")
    private Boolean recommend;

    @Schema(description = "是否有评论(非默认值则读取评论相关表)")
    private Boolean comment;

    @Schema(description = "状态", example = "1")
    private Boolean status;

    @Schema(description = "题目选项")
    private String optionBox;

    @Schema(description = "答案")
    private String answer;

    @Schema(description = "解析")
    private String analysis;

    @Schema(description = "考点")
    private String point;

    @Schema(description = "排序")
    private String sortField;

    @Schema(description = "排序")
    private String sortOrder;


}