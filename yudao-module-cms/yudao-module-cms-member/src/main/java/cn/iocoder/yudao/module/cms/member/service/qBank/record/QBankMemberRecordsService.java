package cn.iocoder.yudao.module.cms.member.service.qBank.record;

import cn.iocoder.yudao.module.cms.dal.dataobject.content.question.CmsQuestionDO;
import cn.iocoder.yudao.module.cms.member.controller.app.qBank.record.vo.AppAnswerRecordsSaveReqVO;
import cn.iocoder.yudao.module.cms.member.controller.app.qBank.record.vo.AppQuestionAnswerRespVO;

import java.util.List;

/**
 * 用户答题记录 Service 接口
 *
 * @author Lilia
 */
public interface QBankMemberRecordsService {


    List<AppQuestionAnswerRespVO> createExerciseRecords(AppAnswerRecordsSaveReqVO createReqVO);

    void processMistakeRecord(CmsQuestionDO question, Long userId, String typeName);

    Long selectCountByCategoryId(Long categoryId, Long userId);
}