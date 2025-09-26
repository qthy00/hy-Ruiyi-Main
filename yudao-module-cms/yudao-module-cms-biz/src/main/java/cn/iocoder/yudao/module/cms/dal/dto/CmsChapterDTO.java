package cn.iocoder.yudao.module.cms.dal.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 22:45
 **/
@Data
public class CmsChapterDTO {

    private Long id;

    private String name;

    private Long subjectId;

    private Long total;

    private Long myOrder;

    private LocalDateTime createTime;
}

