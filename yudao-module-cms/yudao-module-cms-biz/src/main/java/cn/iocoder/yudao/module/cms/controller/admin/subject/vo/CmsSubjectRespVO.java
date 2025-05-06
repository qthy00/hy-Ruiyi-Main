package cn.iocoder.yudao.module.cms.controller.admin.subject.vo;

import cn.iocoder.yudao.module.cms.controller.admin.chapter.vo.CmsChapterNodeVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import com.alibaba.excel.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2024-05-31 17:04
 **/
@Schema(description = "管理后台 - 科目 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsSubjectRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("编号")
    private Long id;

    @Schema(description = "科目名", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("科目名")
    private String name;

    @Schema(description = "别名")
    private String aliasName;

    @Schema(description = "是否默认")
    private Integer isDefault;

    @Schema(description = "是否默认")
    private Boolean isPublic;

    @Schema(description = "排序")
    private Integer myOrder;

    @Schema(description = "章节列表")
    private List<CmsChapterNodeVO> chapterList;

    @Schema(description = "关联栏目")
    private List<CmsSubjectTreeVO> associatedCateTags;

    @Schema(description = "考试信息")
    private CmsSubjectWithChapterVO.SubjectInfo properties;

}