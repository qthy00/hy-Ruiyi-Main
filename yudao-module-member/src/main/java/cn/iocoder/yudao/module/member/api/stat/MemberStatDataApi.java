package cn.iocoder.yudao.module.member.api.stat;

import cn.iocoder.yudao.module.member.dal.dto.MemberCacheVO;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/22 11:14
 **/
public interface MemberStatDataApi {
    /**
     * 会员基础数据缓存
     *
     * @param memberId
     * @return
     */
    MemberCacheVO getMemberCache(Long memberId);

    /**
     * 更新统计数据
     *
     * @param memberId
     * @param statDataType
     * @param delta
     */
    void changeMemberStatData(Long memberId, String statDataType, Integer delta);
}
