package cn.iocoder.yudao.module.cms.controller.admin.config.vo;

import cn.iocoder.yudao.module.cms.enums.DictTypeConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.util.*;
import com.alibaba.excel.annotation.*;
import cn.iocoder.yudao.framework.excel.core.annotations.DictFormat;
import cn.iocoder.yudao.framework.excel.core.convert.DictConvert;
/**
 * @author Lilia
 * @Description
 * @date 2024/4/17 10:29
 **/
@Schema(description = "管理后台 - 网站基础设置 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsConfigRespVO {

    @Schema(description = "索引id", requiredMode = Schema.RequiredMode.REQUIRED, example = "28397")
    @ExcelProperty("索引id")
    private Integer id;

    @Schema(description = "所属网站id", requiredMode = Schema.RequiredMode.REQUIRED, example = "6308")
    @ExcelProperty("所属网站id")
    private Long siteId;

    @Schema(description = "是否开启屏蔽关键字", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty(value = "是否开启屏蔽关键字", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.BOOLEAN_STRING)
    private Boolean shield;

    @Schema(description = "是否开启注册", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty(value = "是否开启注册", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.BOOLEAN_STRING)
    private Boolean register;

    @Schema(description = "是否开启投稿", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty(value = "是否开启投稿", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.BOOLEAN_STRING)
    private Boolean contribution;

    @Schema(description = "是否开启水印", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty(value = "是否开启水印", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.BOOLEAN_STRING)
    private Boolean watermark;

    @Schema(description = "是否开启防采集", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty(value = "是否开启防采集", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.BOOLEAN_STRING)
    private Boolean defenseAcq;

    @Schema(description = "评论间隔-秒", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("评论间隔-秒")
    private Integer commentGap;

    @Schema(description = "搜索间隔-秒", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("搜索间隔-秒")
    private Integer searchGap;
}