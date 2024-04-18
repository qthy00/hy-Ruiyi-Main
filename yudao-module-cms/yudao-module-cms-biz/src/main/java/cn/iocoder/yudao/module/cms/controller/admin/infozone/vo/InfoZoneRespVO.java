package cn.iocoder.yudao.module.cms.controller.admin.infozone.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.util.*;
import java.math.BigDecimal;
import com.alibaba.excel.annotation.*;
import cn.iocoder.yudao.framework.excel.core.annotations.DictFormat;
import cn.iocoder.yudao.framework.excel.core.convert.DictConvert;

@Schema(description = "管理后台 - 专区管理 Response VO")
@Data
@ExcelIgnoreUnannotated
public class InfoZoneRespVO {

    @Schema(description = "索引id", requiredMode = Schema.RequiredMode.REQUIRED, example = "30839")
    @ExcelProperty("索引id")
    private Long id;

    @Schema(description = "归属栏目id", example = "26771")
    @ExcelProperty("归属栏目id")
    private Long classId;

    @Schema(description = "关联信息id", example = "26834")
    @ExcelProperty("关联信息id")
    private String linkId;

    @Schema(description = "专区名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    @ExcelProperty("专区名称")
    private String name;

    @Schema(description = "专区别名")
    @ExcelProperty("专区别名")
    private String bnama;

    @Schema(description = "标题")
    @ExcelProperty("标题")
    private String title;

    @Schema(description = "专区路由", requiredMode = Schema.RequiredMode.REQUIRED, example = "https://www.iocoder.cn")
    @ExcelProperty("专区路由")
    private String classUrl;

    @Schema(description = "搜索关键字")
    @ExcelProperty("搜索关键字")
    private String keyword;

    @Schema(description = "专区图片")
    @ExcelProperty("专区图片")
    private String titleImage;

    @Schema(description = "宣传展示图")
    @ExcelProperty("宣传展示图")
    private String promoImage;

    @Schema(description = "内容简介")
    @ExcelProperty("内容简介")
    private String contentIntro;

    @Schema(description = "所属系统模型ID", example = "889")
    @ExcelProperty("所属系统模型ID")
    private Integer modelId;

    @Schema(description = "列表模板ID", example = "20544")
    @ExcelProperty("列表模板ID")
    private Integer listTempId;

    @Schema(description = "内容模板ID", example = "21321")
    @ExcelProperty("内容模板ID")
    private Integer contentTempId;

    @Schema(description = "点击数")
    @ExcelProperty("点击数")
    private Long onclick;

    @Schema(description = "显示总记录数")
    @ExcelProperty("显示总记录数")
    private Integer maxNum;

    @Schema(description = "排序", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("排序")
    private Integer myOrder;

    @Schema(description = "赞次数")
    @ExcelProperty("赞次数")
    private Long countLike;

    @Schema(description = "踩次数")
    @ExcelProperty("踩次数")
    private Long countDisliking;

    @Schema(description = "收藏次数")
    @ExcelProperty("收藏次数")
    private Long countCollection;

    @Schema(description = "评分")
    @ExcelProperty("评分")
    private BigDecimal countScore;

    @Schema(description = "信息默认是否审核", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty(value = "信息默认是否审核", converter = DictConvert.class)
    @DictFormat("infra_boolean_string") // TODO 代码优化：建议设置到对应的 DictTypeConstants 枚举类中
    private Integer isChecked;

    @Schema(description = "是否开启评论", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty(value = "是否开启评论", converter = DictConvert.class)
    @DictFormat("infra_boolean_string") // TODO 代码优化：建议设置到对应的 DictTypeConstants 枚举类中
    private Integer isOpenComment;

    @Schema(description = "是否开放投稿", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty(value = "是否开放投稿", converter = DictConvert.class)
    @DictFormat("infra_boolean_string") // TODO 代码优化：建议设置到对应的 DictTypeConstants 枚举类中
    private Integer isOpenContribute;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty(value = "状态", converter = DictConvert.class)
    @DictFormat("common_status") // TODO 代码优化：建议设置到对应的 DictTypeConstants 枚举类中
    private Integer status;

}