package cn.iocoder.yudao.module.swap.service.affiliate;

import cn.iocoder.yudao.module.swap.controller.admin.affiliate.vo.withdraw.SwapAffiliateWithdrawPageReqVO;
import cn.iocoder.yudao.module.swap.controller.admin.affiliate.vo.withdraw.SwapAffiliateWithdrawSaveReqVO;
import cn.iocoder.yudao.module.swap.controller.app.affiliate.vo.withdraw.AppAffiliateWithdrawCreateReqVO;
import cn.iocoder.yudao.module.swap.enums.affiliate.AffiliateWithdrawStatusEnum;
import cn.iocoder.yudao.module.swap.service.affiliate.bo.AffiliateWithdrawSummaryRespBO;
import jakarta.validation.*;
import cn.iocoder.yudao.module.swap.dal.dataobject.affiliate.SwapAffiliateWithdrawDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertMap;

/**
 * 佣金提现 Service 接口
 *
 * @author Lilia
 */
public interface SwapAffiliateWithdrawService {

    /**
     * 创建佣金提现
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createAffiliateWithdraw(@Valid SwapAffiliateWithdrawSaveReqVO createReqVO);

    /**
     * 更新佣金提现
     *
     * @param updateReqVO 更新信息
     */
    void updateAffiliateWithdraw(@Valid SwapAffiliateWithdrawSaveReqVO updateReqVO);

    /**
     * 删除佣金提现
     *
     * @param id 编号
     */
    void deleteAffiliateWithdraw(Long id);

    /**
     * 获得佣金提现
     *
     * @param id 编号
     * @return 佣金提现
     */
    SwapAffiliateWithdrawDO getAffiliateWithdraw(Long id);

    /**
     * 获得佣金提现分页
     *
     * @param pageReqVO 分页查询
     * @return 佣金提现分页
     */
    PageResult<SwapAffiliateWithdrawDO> getAffiliateWithdrawPage(SwapAffiliateWithdrawPageReqVO pageReqVO);

    /**
     * 按照 userId，汇总每个用户的提现
     *
     * @param userIds 用户编号
     * @param status  提现状态
     * @return 用户提现汇总 Map
     */
    default Map<Long, AffiliateWithdrawSummaryRespBO> getWithdrawSummaryMapByUserId(Set<Long> userIds,
                                                                            Collection<AffiliateWithdrawStatusEnum> status){
        return convertMap(getWithdrawSummaryListByUserId(userIds, status), AffiliateWithdrawSummaryRespBO::getUserId);
    }

    /**
     * 按照 userId，汇总每个用户的提现
     *
     * @param userIds 用户编号
     * @param status  提现状态
     * @return 用户提现汇总 List
     */
    List<AffiliateWithdrawSummaryRespBO> getWithdrawSummaryListByUserId(Set<Long> userIds,
                                                                        Collection<AffiliateWithdrawStatusEnum> status);
    /**
     * 【管理员】审核佣金提现
     *
     * @param id          佣金编号
     * @param status      审核状态
     * @param auditReason 驳回原因
     * @param userIp 操作 IP
     */
    void auditBrokerageWithdraw(Long id, AffiliateWithdrawStatusEnum status, String auditReason, String userIp);

    /**
     * 【API】更新佣金提现的转账结果
     *
     * 目前用于支付回调，标记提现转账结果
     *
     * @param id 提现编号
     * @param payTransferId 转账订单编号
     */
    void updateBrokerageWithdrawTransferred(Long id, Long payTransferId);
    /**
     * 【会员】创建佣金提现
     *
     * @param createReqVO 创建信息
     * @return 佣金提现编号
     */
    Long createBrokerageWithdraw(@Valid AppAffiliateWithdrawCreateReqVO createReqVO);
}