package cn.iocoder.yudao.module.cms.dal.redis.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 每日一练 Redis 存储 DTO
 *
 * @author Lilia
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DailyPracticeRedisDTO {

    /**
     * 题目ID列表（固定20题）
     */
    private List<Long> questionIds;

    /**
     * 是否已完成
     */
    private Boolean completed;

    /**
     * 生成时间
     */
    private LocalDateTime createTime;

    /**
     * 科目ID
     */
    private Long subjectId;
}
