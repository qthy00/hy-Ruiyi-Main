package cn.iocoder.yudao.module.member.service.qBank.paper;

import cn.iocoder.yudao.module.member.dal.mysql.qBank.paper.MemberPaperAnswerMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

/**
 * 用户试卷答题 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class MemberPaperAnswerServiceImpl implements MemberPaperAnswerService {

    @Resource
    private MemberPaperAnswerMapper paperAnswerMapper;

}