package cn.iocoder.yudao.module.cms.controller.admin.subject.vo;

import cn.iocoder.yudao.module.cms.controller.admin.chapter.vo.CmsChapterSaveReqVO;
import cn.iocoder.yudao.module.cms.dal.dto.PaperTypeDistributionDTO;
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

    private List<Long> categoryIds;

    private Long id;
    private String name;
    private String aliasName;
    private Integer myOrder;
    private Long siteId;
    private Integer isDefault;
    private Boolean isPublic;

    private List<CmsChapterSaveReqVO> chapters;

    private SubjectInfo properties;

    @Data
    public static class SubjectInfo {

        /**
         * 考试时间
         */
        private String examTime;
        /**
         * 查分时间
         */
        private String scoreTime;
        /**
         * 报名时间
         */
        private String[] registerTime;
        /**
         * 题目类型
         */
        private List<PaperTypeDistributionDTO> questionInfo;
        /**
         * 考试分值
         */
        private Condition condition;
    }

    @Data
    public static class Condition {
        /**
         * 总分
         */
        private Integer total;
        /**
         * 及格分
         */
        private Integer pass;
        /**
         * 考试时长
         */
        private Integer time;
    }
}
