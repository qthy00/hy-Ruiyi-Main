package cn.iocoder.yudao.module.cms.controller.admin.subject.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2024-06-25 16:57
 **/
@Schema(description = "CMS - 科目章节树 选项添加 VO")
@Data
public class CmsSubjectTreeSaveVO {

    private Long categoryId;

    private String categoryName;

    private Long subjectId;

    private String subjectName;

    private Long chapterId;

    private String chapterName;

    private String sectionName;

    private Integer isDefault;

    private Long siteId;
}
