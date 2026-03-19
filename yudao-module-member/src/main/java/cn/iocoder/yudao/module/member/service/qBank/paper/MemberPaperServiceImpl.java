package cn.iocoder.yudao.module.member.service.qBank.paper;

import cn.iocoder.yudao.module.member.dal.mysql.qBank.paper.MemberPaperMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

/**
 * 存储用户的交卷情况 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class MemberPaperServiceImpl implements MemberPaperService {

    @Resource
    private MemberPaperMapper paperMapper;



}