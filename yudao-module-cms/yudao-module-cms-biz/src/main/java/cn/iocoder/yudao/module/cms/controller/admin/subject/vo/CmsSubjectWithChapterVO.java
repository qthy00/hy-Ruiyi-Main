package cn.iocoder.yudao.module.cms.controller.admin.subject.vo;

import cn.iocoder.yudao.module.cms.controller.admin.chapter.vo.CmsChapterSaveReqVO;
import lombok.Data;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2024-11-18 11:00
 **/
@Data
public class CmsSubjectWithChapterVO {
    private Boolean associated;
    private List<Long> subjectIds;
    private Long categoryId;

    private List<Long> associatedCateIds;

    private Long id;
    private String name;
    private String aliasName;
    private Integer myOrder;
    private Long siteId;
    private Integer isDefault;

    private List<CmsChapterSaveReqVO> chapters;


}
