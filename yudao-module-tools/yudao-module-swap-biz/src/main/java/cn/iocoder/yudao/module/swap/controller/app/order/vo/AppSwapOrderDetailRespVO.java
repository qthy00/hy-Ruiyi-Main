package cn.iocoder.yudao.module.swap.controller.app.order.vo;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.dict.core.DictFrameworkUtils;
import cn.iocoder.yudao.module.cms.api.content.dto.CmsToolsDTO;
import cn.iocoder.yudao.module.pay.enums.DictTypeConstants;
import cn.iocoder.yudao.module.swap.dal.dataobject.aftersale.SwapAfterSaleDO;
import cn.iocoder.yudao.module.swap.dal.dataobject.order.SwapOrderDO;
import cn.iocoder.yudao.module.swap.framework.order.config.SwapOrderProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDateTime;

/**
 * @author Lilia
 * @Description
 * @date 2025/7/23 12:19
 **/
@Schema(description = "用户APP - Swap交易订单详情 Response VO")
@Data
public class AppSwapOrderDetailRespVO extends AppSwapOrderRespVO{

    @Schema(description = "订单优惠（总），单位：分")
    private Integer discountPrice;

    @Schema(description = "订单调价（总），单位：分")
    private Integer adjustPrice;

    @Schema(description = "订单完成时间")
    private LocalDateTime finishTime;

    @Schema(description = "订单取消时间")
    private LocalDateTime cancelTime;

    @Schema(description = "支付渠道编码")
    private String payChannelCode;

    @Schema(description = "支付渠道名", example = "微信小程序支付")
    private String payChannelName;

    @Schema(description = "支付订单编号")
    private Long payOrderId;

    @Schema(description = "支付状态 0:未支付 1:已经支付过")
    private Boolean payStatus;

    @Schema(description = "支付时间")
    private LocalDateTime payTime;

    @Schema(description = "积分抵扣的金额")
    private Integer pointPrice;

    @Schema(description = "商品数量")
    private Integer quantity;

    @Schema(description = "收货人手机号")
    private String receiverMobile;

    @Schema(description = "退款金额，单位：分")
    private Integer refundPrice;

    @Schema(description = "售后状态")
    private Integer refundStatus;

    @Schema(description = "商品原价（总），单位：分")
    private Integer totalPrice;

    @Schema(description = "订单类型")
    private Integer type;

    @Schema(description = "用户备注")
    private String userRemark;

    @Schema(description = "VIP 减免金额，单位：分")
    private Integer vipPrice;

    @Schema(description = "售后编号", example = "1024")
    private Long afterSaleId;

    @Schema(description = "售后状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer afterSaleStatus;

    @Schema(description = "付款超时时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime payExpireTime;

    @Schema(description = "工具编号", example = "1024")
    private Long itemId;

    @Schema(description = "工具详情")
    private String description;



    public static AppSwapOrderDetailRespVO newInstance(SwapOrderDO order,
                                                       CmsToolsDTO tool,
                                                       SwapAfterSaleDO afterSale,
                                                       SwapOrderProperties orderProperties) {
        AppSwapOrderDetailRespVO vo = BeanUtils.toBean(order, AppSwapOrderDetailRespVO.class);

        if(tool != null){
            vo.setSubject(tool.getName());
            vo.setDescription(tool.getDescription());
            if(StringUtils.isNotBlank(tool.getIcon())){
                vo.setSubjectLogo(tool.getIcon());
            }
        }

        if(afterSale != null){
            vo.setAfterSaleId(afterSale.getId());
            vo.setAfterSaleStatus(afterSale.getStatus());
        }

        vo.setPayExpireTime(order.getCreateTime().plus(orderProperties.getPayExpireTime()));
        if (StrUtil.isNotEmpty(order.getPayChannelCode())) {
            vo.setPayChannelName(DictFrameworkUtils.getDictDataLabel(DictTypeConstants.CHANNEL_CODE, order.getPayChannelCode()));
        }
        return vo;
    }

}
