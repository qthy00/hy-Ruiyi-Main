package cn.iocoder.yudao.module.cms.member.service.qBank.mistakes;

import cn.iocoder.yudao.module.cms.member.controller.app.qBank.mistake.vo.AppMistakeStatsRespVO;

/**
 * 用户错题记录 Service 接口
 *
 * @author 叶福东
 */
public interface QBankMemberMistakesService {


    AppMistakeStatsRespVO getMistakeStats(Long userId, Long categoryId);
}