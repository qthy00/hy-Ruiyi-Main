package cn.iocoder.yudao.module.member.service.stat;

import cn.iocoder.yudao.module.member.controller.admin.user.vo.MemberCacheVO;
import cn.iocoder.yudao.module.member.dal.dataobject.stat.MemberStatDataDO;
import cn.iocoder.yudao.module.member.dal.dataobject.user.MemberUserDO;
import cn.iocoder.yudao.module.member.dal.mysql.stat.MemberStatDataMapper;
import cn.iocoder.yudao.module.member.dal.redis.MemberUserDAO;
import cn.iocoder.yudao.module.member.service.user.MemberUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;

import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.member.enums.ErrorCodeConstants.MEMBER_STAT_DATA_NOT_EXISTS;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 18:02
 **/
@Service
@Valid
@Slf4j
@RequiredArgsConstructor
public class MemberStatDataServiceImpl implements MemberStatDataService{

    private final Map<String, IMemberStatData> memberStatDataTypes;

    private final RedissonClient redissonClient;

    private final MemberUserService memberService;

    private final MemberUserDAO memberCache;

    private final MemberStatDataMapper memberStatDataMapper;



    @Override
    public MemberCacheVO getMemberCache(Long memberId) {
        return memberCache.get(memberId);
    }

    @Override
    public void removeMemberCache(Long memberId) {
        this.memberCache.delete(memberId);
    }

    @Override
    public void changeMemberStatData(Long memberId, String statDataType, Integer delta) {
        IMemberStatData memberStatData = this.getMemberStatData(statDataType);
        if (memberStatData == null) {
            return;
        }
        MemberUserDO member = this.memberService.getUser(memberId);
        if (member == null) {
            return;
        }
        RLock lock = redissonClient.getLock("MemberStatData_" + memberId);
        lock.lock();
        try {
            MemberStatDataDO data = this.getMemberStatData(memberId);
            if (data == null) {
                data = new MemberStatDataDO();
                data.setMemberId(memberId);
            }

            Integer value = data.getValue(memberStatData.getField());
            if (value == null) {
                value = 0;
            }
            value += delta;
            data.setValue(memberStatData.getField(), value);
            this.memberStatDataMapper.insertOrUpdate(data);
            this.memberCache.delete(memberId);
        } finally {
            lock.unlock();
        }
    }

    private MemberStatDataDO getMemberStatData(Long memberId) {
        return this.memberStatDataMapper.selectById(memberId);
    }

    private IMemberStatData getMemberStatData(String type) {
        return this.memberStatDataTypes.get(IMemberStatData.BEAN_PREFIX + type);
    }
}
