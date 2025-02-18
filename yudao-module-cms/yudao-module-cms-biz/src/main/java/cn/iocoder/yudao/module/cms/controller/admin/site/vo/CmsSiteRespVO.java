package cn.iocoder.yudao.module.cms.controller.admin.site.vo;

import cn.iocoder.yudao.module.cms.controller.admin.publishPipe.vo.CmsPublishPipePropVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.util.*;
import java.util.*;

import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import com.alibaba.excel.annotation.*;
import cn.iocoder.yudao.framework.excel.core.annotations.DictFormat;
import cn.iocoder.yudao.framework.excel.core.convert.DictConvert;

/**
 * @author Lilia
 * @Description
 * @date 2024/4/15 11:37
 **/
@Schema(description = "管理后台 - 网站管理 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsSiteRespVO {

    @Schema(description = "站点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "23827")
    @ExcelProperty("站点ID")
    private Long id;

//    @Schema(description = "父站点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "23827")
//    @ExcelProperty("父站点ID")
//    private Long parentId;

    @Schema(description = "网站名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "好游科技")
    @ExcelProperty("网站名称")
    private String name;

    @Schema(description = "描述", example = "")
    @ExcelProperty("描述")
    private String description;

    @Schema(description = "站点LOGO")
    @ExcelProperty("站点LOGO")
    private String logo;

    @Schema(description = "网站链接", example = "https://www.qthy.cc")
    @ExcelProperty("网站链接")
    private String url;

    @Schema(description = "网站路径")
    @ExcelProperty("网站路径")
    private String path;

    @Schema(description = "续费日期")
    @ExcelProperty("续费日期")
    private LocalDateTime overdueTime;

    @Schema(description = "icp信息")
    @ExcelProperty("icp信息")
    private String icp;

    @Schema(description = "排序", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("排序")
    private Integer myOrder;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty(value = "状态", converter = DictConvert.class)
    @DictFormat("common_status")
    private Integer status;

    @Schema(description = "创建时间")
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    private String resourceUrl;

    private String staticSuffix;

    private String seoKeywords;

    private String seoDescription;

    private String seoTitle;

    private Map<String, String> configProps;

    private List<CmsPublishPipePropVO> publishPipeData;

    private Map<String, Object> params;



}