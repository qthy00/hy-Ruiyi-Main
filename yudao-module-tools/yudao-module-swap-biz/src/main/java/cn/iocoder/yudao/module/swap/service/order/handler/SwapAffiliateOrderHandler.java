package cn.iocoder.yudao.module.swap.service.order.handler;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.module.cms.api.content.CmsContentApi;
import cn.iocoder.yudao.module.cms.api.content.dto.CmsToolsDTO;
import cn.iocoder.yudao.module.member.api.user.MemberUserApi;
import cn.iocoder.yudao.module.member.api.user.dto.MemberUserRespDTO;
import cn.iocoder.yudao.module.swap.dal.dataobject.affiliate.SwapAffiliateUserDO;
import cn.iocoder.yudao.module.swap.dal.dataobject.order.SwapOrderDO;
import cn.iocoder.yudao.module.swap.enums.affiliate.AffiliateRecordBizTypeEnum;
import cn.iocoder.yudao.module.swap.service.affiliate.SwapAffiliateRecordService;
import cn.iocoder.yudao.module.swap.service.affiliate.SwapAffiliateUserService;
import cn.iocoder.yudao.module.swap.service.affiliate.bo.AffiliateAddReqBO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * 订单分销的 {@link SwapOrderHandler} 实现类
 *
 * @author 芋道源码
 */
@Component
public class SwapAffiliateOrderHandler implements SwapOrderHandler {

    @Resource
    private MemberUserApi memberUserApi;
    
    @Resource
    private CmsContentApi cmsContentApi;
    
    @Resource
    private SwapAffiliateRecordService affiliateRecordService;
    
    @Resource
    private SwapAffiliateUserService affiliateUserService;

    @Override
    public void beforeOrderCreate(SwapOrderDO order) {
        // 设置订单推广人
        SwapAffiliateUserDO brokerageUser = affiliateUserService.getAffiliateUser(order.getUserId());
        if (brokerageUser != null && brokerageUser.getBindUserId() != null &&
        //        只有绑定的推广的工具才能得到佣金结算
        order.getItemId().equals(brokerageUser.getItemId())) {
            order.setBrokerageUserId(brokerageUser.getBindUserId());
        }
    }

    @Override
    public void afterPayOrder(SwapOrderDO order) {
        if (order.getBrokerageUserId() == null) {
            return;
        }
        addBrokerage(order);
    }

    @Override
    public void afterCancelOrder(SwapOrderDO order) {
        // 如果是未支付的订单，不会产生分销结果，所以直接 return
        if (!order.getPayStatus()) {
            return;
        }
        if (order.getBrokerageUserId() == null) {
            return;
        }
        affiliateRecordService.cancelBrokerage(AffiliateRecordBizTypeEnum.ORDER, String.valueOf(order.getId()));
    }

    /**
     * 创建分销记录
     * <p>
     * 目前是支付成功后，就会创建分销记录。
     * <p>
     * 业内还有两种做法，可以根据自己的业务调整：
     * 1. 确认收货后，才创建分销记录
     * 2. 支付 or 下单成功时，创建分销记录（冻结），确认收货解冻或者 n 天后解冻
     *
     * @param order 订单
     */
    protected void addBrokerage(SwapOrderDO order) {
        MemberUserRespDTO user = memberUserApi.getUser(order.getUserId());
        Assert.notNull(user);
        CmsToolsDTO tool = cmsContentApi.getToolsByContentId(order.getItemId());
        Assert.notNull(tool);
        // 每一个订单项，都会去生成分销记录
        AffiliateAddReqBO bo = new AffiliateAddReqBO()
                .setBizId(String.valueOf(order.getId()))
                .setSourceUserId(order.getUserId())
                .setBasePrice(order.getPayPrice())
                .setTitle(StrUtil.format("{}成功购买{}", user.getNickname(), order.getItemName()))
                .setFirstFixedPrice(tool.getFirstAffiliatePrice())
                .setSecondFixedPrice(tool.getSecondAffiliatePrice());
        affiliateRecordService.addBrokerage(order.getUserId(), order.getSiteId(), AffiliateRecordBizTypeEnum.ORDER, bo);
    }

}
