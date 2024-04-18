package cn.iocoder.yudao.module.cms.controller.admin.infonewssoftpublish.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.util.*;
import java.math.BigDecimal;
import com.alibaba.excel.annotation.*;
import cn.iocoder.yudao.framework.excel.core.annotations.DictFormat;
import cn.iocoder.yudao.framework.excel.core.convert.DictConvert;

@Schema(description = "管理后台 - 软件类资讯表 - 正常信息 Response VO")
@Data
@ExcelIgnoreUnannotated
public class InfoNewsSoftPublishRespVO {

    @Schema(description = "索引id", requiredMode = Schema.RequiredMode.REQUIRED, example = "3605")
    @ExcelProperty("索引id")
    private Long id;

    @Schema(description = "归属栏目id", requiredMode = Schema.RequiredMode.REQUIRED, example = "4834")
    @ExcelProperty("归属栏目id")
    private Long classId;

    @Schema(description = "是否原创-cms_info_original字典", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty(value = "是否原创-cms_info_original字典", converter = DictConvert.class)
    @DictFormat("cms_info_original") // TODO 代码优化：建议设置到对应的 DictTypeConstants 枚举类中
    private Integer infoOriginal;

    @Schema(description = "标题", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("标题")
    private String title;

    @Schema(description = "副标题")
    @ExcelProperty("副标题")
    private String titleSub;

    @Schema(description = "精简一句话")
    @ExcelProperty("精简一句话")
    private String titleEssence;

    @Schema(description = "关键字")
    @ExcelProperty("关键字")
    private String keyword;

    @Schema(description = "标题图片")
    @ExcelProperty("标题图片")
    private String titleImage;

    @Schema(description = "宣传展示图")
    @ExcelProperty("宣传展示图")
    private String promoImage;

    @Schema(description = "内容简介")
    @ExcelProperty("内容简介")
    private String contentIntro;

    @Schema(description = "内容正文")
    @ExcelProperty("内容正文")
    private String contentText;

    @Schema(description = "关联id", example = "8323")
    @ExcelProperty("关联id")
    private String linkId;

    @Schema(description = "信息来源")
    @ExcelProperty("信息来源")
    private String infoSource;

    @Schema(description = "发布者id", example = "12601")
    @ExcelProperty("发布者id")
    private Long userId;

    @Schema(description = "发布者ip")
    @ExcelProperty("发布者ip")
    private String userIp;

    @Schema(description = "是否外链", example = "https://www.qthy.cc")
    @ExcelProperty("是否外链")
    private String chainUrl;

    @Schema(description = "是否推荐(可以用户自行购买推荐)，读取时如果非默认值则为推荐信息，从推荐表中获取推荐级别", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty(value = "是否推荐(可以用户自行购买推荐)，读取时如果非默认值则为推荐信息，从推荐表中获取推荐级别", converter = DictConvert.class)
    @DictFormat("infra_boolean_string") // TODO 代码优化：建议设置到对应的 DictTypeConstants 枚举类中
    private Boolean paid;

    @Schema(description = "是否有评论(非默认值则读取评论相关表)", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty(value = "是否有评论(非默认值则读取评论相关表)", converter = DictConvert.class)
    @DictFormat("infra_boolean_string") // TODO 代码优化：建议设置到对应的 DictTypeConstants 枚举类中
    private Boolean comment;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty(value = "状态", converter = DictConvert.class)
    @DictFormat("common_status") // TODO 代码优化：建议设置到对应的 DictTypeConstants 枚举类中
    private Boolean status;

    @Schema(description = "点击次数", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("点击次数")
    private Long countClick;

    @Schema(description = "赞次数", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("赞次数")
    private Long countLike;

    @Schema(description = "踩次数", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("踩次数")
    private Long countDisliking;

    @Schema(description = "收藏次数", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("收藏次数")
    private Long countCollection;

    @Schema(description = "评分", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("评分")
    private BigDecimal countScore;

}