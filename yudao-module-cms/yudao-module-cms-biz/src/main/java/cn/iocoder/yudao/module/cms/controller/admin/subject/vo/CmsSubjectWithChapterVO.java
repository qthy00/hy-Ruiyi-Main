package cn.iocoder.yudao.module.cms.controller.admin.subject.vo;

import cn.iocoder.yudao.module.cms.controller.admin.chapter.vo.CmsChapterSaveReqVO;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;
import java.util.List;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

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
    private Boolean isPublic;

    private List<CmsChapterSaveReqVO> chapters;

    private SubjectInfo info;
    private String properties;

    @Data
    public static class SubjectInfo {

        private String examTime;
        private String registerTime;
        private List<Property> questionInfo;
        private Condition condition;
    }

    @Data
    public static class Property {
        private Integer type;
        private Integer count;
        private Integer score;
    }

    @Data
    public static class Condition {
        private Integer total;
        private Integer pass;
        private Integer time;
    }
}
