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
     * KEY 格式：duplicate_group:{userId}:{groupId}
     * VALUE 数据格式 String, {@link CmsQuestionDoc}
     */
    String DUPLICATE_QUESTION_GROUP = "duplicate:group:%s:%s";
    String DUPLICATE_QUESTION_GROUP_LOCK = "duplicate:group:lock:%s:%s";
    String DUPLICATE_QUESTION_CONTENT_LOCK = "duplicate:content:lock:%s";

    /**
     * 题库数据的查重缓存
     * KEY 格式：duplicate:fingerprints:{userId}
     * VALUE 数据格式 String, {@link CmsQuestionDoc}
     */
    String DUPLICATE_QUESTION_FINGERPRINTS = "duplicate:fingerprints:%s";

    /**
     * 题库数据的查重缓存
     * KEY 格式：duplicate:order:{userId}
     * VALUE 数据格式 String, {@link CmsQuestionDoc}
     */
    String DUPLICATE_QUESTION_ORDER = "duplicate:order:%s";
}
