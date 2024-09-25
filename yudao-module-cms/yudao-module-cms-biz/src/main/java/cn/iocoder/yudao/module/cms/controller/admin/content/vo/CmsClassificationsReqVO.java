package cn.iocoder.yudao.module.cms.controller.admin.content.vo;

import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2024/5/2 23:05
 **/
@Data
public class CmsClassificationsReqVO {

    private Long categoryId;

    private String categoryName;

    private Long subjectId;

    private String subjectName;

    private Long chapterId;

    private String chapterName;

    private Long sectionId;

    private String sectionName;

}