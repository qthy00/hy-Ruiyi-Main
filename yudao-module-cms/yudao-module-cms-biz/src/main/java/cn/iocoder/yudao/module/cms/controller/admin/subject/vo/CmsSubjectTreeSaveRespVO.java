package cn.iocoder.yudao.module.cms.controller.admin.subject.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2024-06-25 16:57
 **/
@Schema(description = "CMS - 科目章节树 选项添加成功后返回 VO")
@Data
public class CmsSubjectTreeSaveRespVO {

    private Long subjectId;

    private Long chapterId;

    private Long sectionId;
}
