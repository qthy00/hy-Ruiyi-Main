package cn.iocoder.yudao.module.member.api.stat;

import cn.iocoder.yudao.module.member.dal.dto.MemberCacheVO;
import cn.iocoder.yudao.module.member.service.stat.MemberStatDataService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/22 12:20
 **/
@Service
@Validated
public class MemberStatDataApiImpl implements MemberStatDataApi{

    @Resource
    private MemberStatDataService memberStatDataService;

    @Override
    public MemberCacheVO getMemberCache(Long memberId) {
        return memberStatDataService.getMemberCache(memberId);
    }

    @Override
    public void changeMemberStatData(Long memberId, String statDataType, Integer delta) {
        memberStatDataService.changeMemberStatData(memberId, statDataType, delta);
    }
}
