package cn.iocoder.yudao.module.cms.controller.admin.content.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2024/4/26 14:00
 **/
@Schema(description = "管理后台 - 软件类资讯表 - 正常信息新增/修改 Request VO")
@Data
public class CmsContentNewsSaveReqVO {

    @Schema(description = "所属表名")
    private String tableName;

    @Schema(description = "索引id")
    private Long id;

    @Schema(description = "栏目id")
    private Long classId;

    @Schema(description = "站点id")
    private Long siteId;

    @Schema(description = "是否原创-cms_info_original字典", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer infoOriginal;

    @Schema(description = "标题", requiredMode = Schema.RequiredMode.REQUIRED)
    private String title;

    @Schema(description = "副标题")
    private String titleSub;

    @Schema(description = "精简一句话")
    private String titleEssence;

    @Schema(description = "关键字")
    private String keyword;

    @Schema(description = "标题图片")
    private String titleImage;

    @Schema(description = "宣传展示图")
    private String promoImage;

    @Schema(description = "内容简介")
    private String contentIntro;

    @Schema(description = "内容正文")
    private String contentText;

    @Schema(description = "关联id", example = "8323")
    private String linkId;

    @Schema(description = "信息来源")
    private String infoSource;

    @Schema(description = "是否外链", example = "https://www.qthy.cc")
    private String chainUrl;

    @Schema(description = "是否推荐")
    private Boolean recommend;

    @Schema(description = "是否有评论(非默认值则读取评论相关表)")
    private Boolean comment;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Boolean status;

    @Schema(description = "点击次数")
    private Long countClick;

    @Schema(description = "赞次数")
    private Long countLike;

    @Schema(description = "踩次数")
    private Long countDisliking;

    @Schema(description = "收藏次数")
    private Long countCollection;

    @Schema(description = "评分")
    private BigDecimal countScore;

    @Schema(description = "标签ID")
    private BigDecimal tagId;

    // ========== 题库专属字段 ==========
    @Schema(description = "类型[0单项,1多选,2判断,4填空,5案例]")
    private Integer pattern;

    @Schema(description = "题目类型[0采集题,1历年真题,2AI出题,3用户上传]")
    private Integer questionType;

    @Schema(description = "题面内容")
    private String content;

    @Schema(description = "题目选项")
    private String optionBox;

    @Schema(description = "答案")
    private String answer;

    @Schema(description = "解析")
    private String analysis;

    @Schema(description = "考点")
    private String point;

    @Schema(description = "关联标签和栏目")
    private List<CmsClassificationsReqVO> classifications;

    @Schema(description = "通用题干")
    private String parentQuestion;

    //@Schema(description = "子题目列表")
    //private List<subQuestion> questionList;

    //@Data
    //public static class subQuestion{
    //
    //    @Schema(description = "子题目索引id")
    //    private Long id;
    //
    //    @Schema(description = "子题目题面内容")
    //    private String content;
    //
    //    @Schema(description = "子题目答案")
    //    private String answer;
    //
    //    @Schema(description = "子题目选项")
    //    private String optionBox;
    //
    //    @Schema(description = "子题目考点")
    //    private String point;
    //
    //    @Schema(description = "子题目解析")
    //    private String analysis;
    //
    //    @Schema(description = "子题目类型[0单项,1多选,2判断,4填空,5案例]")
    //    private Integer parentSonPattern;
    //
    //    @Schema(description = "父级题目下的子题目排序")
    //    private Integer parentSonOrder;
    //}

}