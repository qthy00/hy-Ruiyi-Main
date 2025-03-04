package cn.iocoder.yudao.module.member.service.stat;

import cn.iocoder.yudao.module.member.controller.admin.user.vo.MemberCacheVO;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 18:01
 **/
public interface MemberStatDataService {

    /**
     * 会员基础数据缓存
     *
     * @param memberId
     * @return
     */
    MemberCacheVO getMemberCache(Long memberId);

    void removeMemberCache(Long memberId);

    /**
     * 更新统计数据
     *
     * @param memberId
     * @param statDataType
     * @param delta
     */
    void changeMemberStatData(Long memberId, String statDataType, Integer delta);
}
