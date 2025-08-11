package cn.iocoder.yudao.module.member.service.vip;

import cn.iocoder.yudao.module.member.dal.dataobject.vip.MemberVipDO;

/**
 * 会员VIP管理 Service 接口
 *
 * @author Lilia
 */
public interface MemberVipService {


    MemberVipDO getVipInfoByUserId(Long userId);

    void UpdateVipInfo(Long userId, Long vipId);
}