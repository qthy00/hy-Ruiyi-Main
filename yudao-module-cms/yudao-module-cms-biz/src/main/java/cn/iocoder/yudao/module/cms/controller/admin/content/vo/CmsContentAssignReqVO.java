package cn.iocoder.yudao.module.cms.controller.admin.content.vo;

import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2025/1/6 21:26
 **/
@Data
public class CmsContentAssignReqVO {

    private Long categoryId;

    private Long subjectId;

    private Long chapterId;

    private Long sectionId;

}
