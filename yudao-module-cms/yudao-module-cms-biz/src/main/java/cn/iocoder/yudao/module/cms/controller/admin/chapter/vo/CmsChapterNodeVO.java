package cn.iocoder.yudao.module.cms.controller.admin.chapter.vo;

import cn.iocoder.yudao.module.cms.controller.admin.section.vo.CmsSectionRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.section.CmsSectionDO;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2024-06-29 15:50
 **/
@Schema(description = "管理后台 - 章节 Response VO")
@Data
public class CmsChapterNodeVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "章节名")
    private String name;

    @Schema(description = "所属科目ID")
    private Long subjectId;

    @Schema(description = "科目名")
    private String subjectName;

    @Schema(description = "排序")
    private Integer myOrder;

    @Schema(description = "小节列表")
    private List<CmsSectionRespVO> sectionList;

}