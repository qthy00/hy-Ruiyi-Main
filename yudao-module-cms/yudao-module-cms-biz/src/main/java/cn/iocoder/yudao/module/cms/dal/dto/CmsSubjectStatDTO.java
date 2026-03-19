package cn.iocoder.yudao.module.cms.dal.dto;

import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 22:45
 **/
@Data
public class CmsSubjectStatDTO {

    private Long subjectId;

    private String subjectName;

    private Long doneCount;

    private Long correctCount;

    private Double correctRate;
}

