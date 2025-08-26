package cn.iocoder.yudao.module.swap.service.price;

import cn.iocoder.yudao.module.cms.api.content.CmsContentApi;
import cn.iocoder.yudao.module.cms.api.content.dto.CmsToolsDTO;
import cn.iocoder.yudao.module.swap.controller.app.order.vo.AppSwapOrderCreateReqVO;
import cn.iocoder.yudao.module.swap.enums.order.PaymentTypeEnum;
import cn.iocoder.yudao.module.swap.service.price.bo.SwapPriceCalculateRespBO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import static cn.iocoder.yudao.framework.common.util.number.MoneyUtils.calculateRatePrice;

/**
 * @author Lilia
 * @Description
 * @date 2025/7/14 18:20
 **/
@Service
public class SwapPriceServiceImpl implements SwapPriceService{


    @Resource
    private CmsContentApi cmsContentApi;

    @Override
    public SwapPriceCalculateRespBO calculateOrderPrice(AppSwapOrderCreateReqVO calculateReqDTO) {
        CmsToolsDTO tool = cmsContentApi.getToolsByContentId(calculateReqDTO.getItemId());
        if(tool == null) {
            throw new RuntimeException("工具不存在");
        }
        int paymentType = tool.getPaymentType();
        int basePrice = tool.getPrice();
        int quantity = calculateReqDTO.getQuantity() != null ? calculateReqDTO.getQuantity() : 1;
        int totalPrice = basePrice;

        String description = "一次购买，终身使用";
        if (paymentType == PaymentTypeEnum.SUBSCRIPTION.getCode()) {
            // 按月订阅
            totalPrice = basePrice * quantity;
            description = "按月订阅：订购时长【" + quantity + "个月】";
        } else if (paymentType == PaymentTypeEnum.PER_USE.getCode()) {
            // 按次购买
            totalPrice = basePrice * quantity;
//            description = "按次购买：购买使用次数【" + quantity + "次】";
            description = "";
        }

        int discount = tool.getDiscount() != null ? tool.getDiscount() : 0;
        int discountPrice = calculateRatePrice(totalPrice, (double) (100 - discount));

        return new SwapPriceCalculateRespBO()
                .setItemId(calculateReqDTO.getItemId())
                .setQuantity(quantity)
                .setTotalPrice(totalPrice)
                .setDiscountPrice(discountPrice)
                .setPointPrice(0)
                .setVipPrice(0)
                .setPayPrice(totalPrice - discountPrice)
                .setItemName(tool.getName())
                .setItemDescription(description)
                .setItemLogo(tool.getLogo());
    }



}
