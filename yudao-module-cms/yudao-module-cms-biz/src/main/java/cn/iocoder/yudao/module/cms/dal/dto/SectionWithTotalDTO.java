package cn.iocoder.yudao.module.cms.dal.dto;

import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2025/9/4 09:16
 **/
@Data
public class SectionWithTotalDTO {
    private Long chapterId;
    private Long sectionId;
    private String sectionName;
    // 其他必要的小节字段
    private Long sectionTotal;
}