package cn.iocoder.yudao.module.member.service.vip;

import java.util.*;
import jakarta.validation.*;
import cn.iocoder.yudao.module.member.controller.admin.vip.vo.*;
import cn.iocoder.yudao.module.member.dal.dataobject.vip.MemberVipTypeDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 会员VIP类型 Service 接口
 *
 * @author Lilia
 */
public interface MemberVipTypeService {

    /**
     * 创建会员VIP类型
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createVipType(@Valid MemberVipTypeSaveReqVO createReqVO);

    /**
     * 更新会员VIP类型
     *
     * @param updateReqVO 更新信息
     */
    void updateVipType(@Valid MemberVipTypeSaveReqVO updateReqVO);

    /**
     * 删除会员VIP类型
     *
     * @param id 编号
     */
    void deleteVipType(Long id);

    /**
     * 获得会员VIP类型
     *
     * @param id 编号
     * @return 会员VIP类型
     */
    MemberVipTypeDO getVipType(Long id);

    /**
     * 获得会员VIP类型分页
     *
     * @param pageReqVO 分页查询
     * @return 会员VIP类型分页
     */
    PageResult<MemberVipTypeDO> getVipTypePage(MemberVipTypePageReqVO pageReqVO);

    List<MemberVipTypeDO> getVipTypeList(Long siteId);
}