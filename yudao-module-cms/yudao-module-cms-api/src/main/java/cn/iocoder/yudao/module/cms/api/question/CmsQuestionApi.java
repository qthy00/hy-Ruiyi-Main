package cn.iocoder.yudao.module.cms.api.question;

import cn.iocoder.yudao.module.cms.api.question.dto.QuestionDto;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/6 19:21
 **/
public interface CmsQuestionApi {

    /**
     * 分页查询问题
     *
     * @param offset 偏移量
     * @param pageSize 每页大小
     * @return 问题列表
     */
    List<QuestionDto> selectQuestionsByPage(int offset, int pageSize);

    void updateFingerprints(List<QuestionDto> documents);

    void updateFingerprint(Long id, Long fingerprint);
}

