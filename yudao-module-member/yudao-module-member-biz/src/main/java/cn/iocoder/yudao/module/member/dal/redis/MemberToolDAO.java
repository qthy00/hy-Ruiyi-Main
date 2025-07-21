package cn.iocoder.yudao.module.member.dal.redis;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.member.dal.dataobject.tool.MemberToolAccessDO;
import cn.iocoder.yudao.module.member.dal.mysql.tool.MemberToolAccessMapper;
import cn.iocoder.yudao.module.member.dto.MemberCacheVO;
import com.alibaba.excel.exception.ExcelAnalysisException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.time.Duration;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.member.dal.redis.RedisKeyConstants.MEMBER_LIKE_RANK;
import static cn.iocoder.yudao.module.member.dal.redis.RedisKeyConstants.MEMBER_TOOL_ACCESS;
import static cn.iocoder.yudao.module.member.enums.ErrorCodeConstants.TOOL_ACCESS_NOT_EXISTS;

/**
 * @author Lilia
 * @Description
 * @date 2025/7/21 20:50
 **/
@Repository
@RequiredArgsConstructor
public class MemberToolDAO {

    private final MemberToolAccessMapper toolAccessMapper;


    private final StringRedisTemplate stringRedisTemplate;

    private static final Duration CACHE_TTL = Duration.ofDays(7);

    public MemberToolAccessDO get(Long userId, Long toolId, Long siteId) {
        String redisKey = formatKey(userId, toolId);
        String json = stringRedisTemplate.opsForValue().get(redisKey);
        if (json != null) {
            return JsonUtils.parseObject(json, MemberToolAccessDO.class);
        }
        synchronized (redisKey) {
            json = stringRedisTemplate.opsForValue().get(redisKey);
            if (json != null) {
                return JsonUtils.parseObject(json, MemberToolAccessDO.class);
            }

            MemberToolAccessDO access = toolAccessMapper.selectOne(
                    new LambdaQueryWrapperX<MemberToolAccessDO>()
                            .eq(MemberToolAccessDO::getToolId, toolId)
                            .eq(MemberToolAccessDO::getUserId, userId)
                            .eq(MemberToolAccessDO::getSiteId, siteId)
            );
            if(access == null){
               return null;
            }
            set(userId, toolId, access);
            return access;
        }
    }


    public void set(Long userId, Long toolId, MemberToolAccessDO access) {
        String redisKey = formatKey(userId, toolId);
        stringRedisTemplate.opsForValue().set(redisKey, JsonUtils.toJsonString(access));
        stringRedisTemplate.expire(redisKey, CACHE_TTL);
    }

    public void delete(Long userId, Long toolId) {
        String redisKey = formatKey(userId, toolId);
        stringRedisTemplate.delete(redisKey);
    }

    private static String formatKey(Long userId, Long toolId) {
        return String.format(MEMBER_TOOL_ACCESS, userId, toolId);
    }
}
