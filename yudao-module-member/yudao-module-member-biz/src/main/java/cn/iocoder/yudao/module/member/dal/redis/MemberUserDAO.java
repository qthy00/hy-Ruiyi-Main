package cn.iocoder.yudao.module.member.dal.redis;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;

import cn.iocoder.yudao.module.member.dal.dataobject.stat.MemberStatDataDO;
import cn.iocoder.yudao.module.member.dal.dataobject.user.MemberUserDO;
import cn.iocoder.yudao.module.member.dal.mysql.stat.MemberStatDataMapper;
import cn.iocoder.yudao.module.member.dal.mysql.user.MemberUserMapper;
import cn.iocoder.yudao.module.member.dto.MemberCacheVO;
import cn.iocoder.yudao.module.member.stat.IMemberStatData;
import cn.iocoder.yudao.module.pay.api.wallet.PayWalletApi;
import cn.iocoder.yudao.module.pay.api.wallet.dto.PayWalletRespDTO;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.Map;

import static cn.iocoder.yudao.module.member.dal.redis.RedisKeyConstants.MEMBER_USER;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 18:13
 **/
@Repository
@RequiredArgsConstructor
public class MemberUserDAO {

    private final StringRedisTemplate stringRedisTemplate;

    private final MemberUserMapper memberUserMapper;

    private final PayWalletApi payWalletApi;

    private final MemberStatDataMapper statDataMapper;

    private final Map<String, IMemberStatData> memberStatDataTypes;

    private static String formatKey(Long memberId) {
        return String.format(MEMBER_USER, memberId);
    }

    public MemberCacheVO get(Long memberId) {
        String redisKey = formatKey(memberId);
        String json = stringRedisTemplate.opsForValue().get(redisKey);
        if (json != null) {
            return JsonUtils.parseObject(json, MemberCacheVO.class);
        }
        synchronized (redisKey) {
            json = stringRedisTemplate.opsForValue().get(redisKey);
            if (json != null) {
                return JsonUtils.parseObject(json, MemberCacheVO.class);
            }
            MemberUserDO member = memberUserMapper.selectById(memberId);
            if (member == null) {
                return null;
            }
            MemberCacheVO memberCache = new MemberCacheVO();
            memberCache.setMemberId(memberId);
            memberCache.setUid(member.getUid());
            if (StringUtils.isNotEmpty(member.getNickname())) {
                memberCache.setDisplayName(member.getNickname());
            } else {
                memberCache.setDisplayName(member.getUserName());
            }
            memberCache.setJoinTime(member.getCreateTime());
            memberCache.setCover(member.getCover());
            memberCache.setAvatar(member.getAvatar());
            memberCache.setSlogan(member.getSlogan());
            MemberStatDataDO data = statDataMapper.selectById(memberId);
            if(data != null) {
                memberStatDataTypes.values().forEach(memberStatData -> {
                    Integer value = data.getValue(memberStatData.getField());
                    if (value == null) {
                        value = 0;
                    }
                    memberCache.getStat().put(memberStatData.getType(), value);
                });
            }
            PayWalletRespDTO wallet = payWalletApi.getWallet(memberId);
            memberCache.setBalance(wallet.getBalance());
            set(memberId, memberCache);
            return memberCache;
        }
    }

    public void set(Long memberId, MemberCacheVO user) {
        String redisKey = formatKey(memberId);
        String json = JsonUtils.toJsonString(user);
        stringRedisTemplate.opsForValue().set(redisKey, json);
    }

    public void delete(Long memberId) {
        String redisKey = formatKey(memberId);
        stringRedisTemplate.delete(redisKey);
    }

    public Boolean hasKey(Long memberId) {
        String redisKey = formatKey(memberId);
        return stringRedisTemplate.hasKey(redisKey);
    }
}
