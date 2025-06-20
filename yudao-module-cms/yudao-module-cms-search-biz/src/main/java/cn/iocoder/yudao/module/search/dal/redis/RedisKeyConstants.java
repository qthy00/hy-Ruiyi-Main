package cn.iocoder.yudao.module.search.dal.redis;

import cn.iocoder.yudao.module.search.dal.doc.CmsQuestionDoc;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/7 12:18
 **/
public interface RedisKeyConstants {
    /**
     * 题库数据的查重缓存
     * KEY 格式：duplicate_question:{userId}
     * VALUE 数据格式 String, {@link CmsQuestionDoc}
     */
    String DUPLICATE_QUESTION = "duplicate_question:%s";

    /**
     * 题库数据的查重缓存
     * KEY 格式：duplicate_question:{userId}
     * VALUE 数据格式 String, {@link CmsQuestionDoc}
     */
    String DUPLICATE_QUESTION_TASK_STATUS = "duplicate_question_status:%s";
}
