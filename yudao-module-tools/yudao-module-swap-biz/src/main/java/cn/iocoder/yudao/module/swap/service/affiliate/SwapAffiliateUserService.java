package cn.iocoder.yudao.module.swap.service.affiliate;

import cn.iocoder.yudao.module.swap.controller.admin.affiliate.vo.user.AffiliateUserUpdateEnabledReqVO;
import cn.iocoder.yudao.module.swap.controller.admin.affiliate.vo.user.SwapAffiliateUserPageReqVO;
import cn.iocoder.yudao.module.swap.controller.admin.affiliate.vo.user.SwapAffiliateUserSaveReqVO;
import cn.iocoder.yudao.module.swap.controller.app.affiliate.vo.AppAffiliateUserChildSummaryPageReqVO;
import cn.iocoder.yudao.module.swap.controller.app.affiliate.vo.AppAffiliateUserChildSummaryRespVO;
import cn.iocoder.yudao.module.swap.controller.app.affiliate.vo.AppSwapAffiliateUserSaveReqVO;
import jakarta.validation.*;
import cn.iocoder.yudao.module.swap.dal.dataobject.affiliate.SwapAffiliateUserDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;

import java.time.LocalDateTime;

/**
 * 分销用户 Service 接口
 *
 * @author Lilia
 */
public interface SwapAffiliateUserService {

    /**
     * 创建分销用户
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createAffiliateUser(@Valid SwapAffiliateUserSaveReqVO createReqVO);
    void bindAffiliateUser(@Valid AppSwapAffiliateUserSaveReqVO createReqVO);

    SwapAffiliateUserDO getOrCreateBrokerageUser(Long id, Long siteId);

    /**
     * 获得分销用户
     *
     * @param id 编号
     * @return 分销用户
     */
    SwapAffiliateUserDO getAffiliateUser(Long id);
    /**
     * 获得用户的推广人
     *
     * @param userId 用户编号
     * @return 用户的推广人
     */
    SwapAffiliateUserDO getBindAffiliateUser(Long userId);
    /**
     * 获得分销用户分页
     *
     * @param pageReqVO 分页查询
     * @return 分销用户分页
     */
    PageResult<SwapAffiliateUserDO> getAffiliateUserPage(SwapAffiliateUserPageReqVO pageReqVO);
    /**
     * 修改推广员编号
     *
     * @param updateReqVO 推广员编号
     */
    void updateAffiliateUserId(@Valid SwapAffiliateUserSaveReqVO updateReqVO);
    /**
     * 修改推广资格
     *
     * @param updateReqVO 推广资格
     */
    void updateAffiliateUserEnabled(@Valid AffiliateUserUpdateEnabledReqVO updateReqVO);
    /**
     * 获得推广用户数量
     *
     * @param bindUserId 绑定的推广员编号
     * @param level      推广用户等级
     * @return 推广用户数量
     */
    Long getBrokerageUserCountByBindUserId(Long bindUserId, Integer level, LocalDateTime time);
    /**
     * 更新用户佣金
     *
     * @param id    用户编号
     * @param price 用户可用佣金
     * @return 更新结果
     */
    boolean updateUserPrice(Long id, Integer price);
    /**
     * 更新用户冻结佣金
     *
     * @param id          用户编号
     * @param frozenPrice 用户冻结佣金
     */
    void updateUserFrozenPrice(Long id, Integer frozenPrice);

    /**
     * 更新用户冻结佣金（减少），更新用户佣金（增加）
     *
     * @param id          用户编号
     * @param frozenPrice 减少冻结佣金（负数）
     */
    void updateFrozenPriceDecrAndPriceIncr(Long id, Integer frozenPrice);
    /**
     * 获取用户是否有分销资格
     *
     * @param userId 用户编号
     * @return 是否有分销资格
     */
    Boolean getUserAffiliateEnabled(Long userId, Long siteId);
    /**
     * 获得下级分销统计分页
     *
     * @param pageReqVO 分页查询
     * @param userId    用户编号
     * @return 下级分销统计分页
     */
    PageResult<AppAffiliateUserChildSummaryRespVO> getAffiliateUserChildSummaryPage(AppAffiliateUserChildSummaryPageReqVO pageReqVO, Long userId, Long siteId);




}