package cn.iocoder.yudao.module.swap.service.price;

import cn.iocoder.yudao.module.activation.dal.dataobject.rule.ActivationRuleDO;
import cn.iocoder.yudao.module.activation.service.rule.ActivationRuleService;
import cn.iocoder.yudao.module.cms.api.content.CmsContentApi;
import cn.iocoder.yudao.module.cms.api.content.dto.CmsToolsDTO;
import cn.iocoder.yudao.module.cms.api.questionpackage.CmsQuestionPackageApi;
import cn.iocoder.yudao.module.cms.api.questionpackage.dto.CmsQuestionPackageDTO;
import cn.iocoder.yudao.module.swap.controller.app.order.vo.AppSwapOrderCreateReqVO;
import cn.iocoder.yudao.module.swap.enums.order.PaymentTypeEnum;
import cn.iocoder.yudao.module.swap.enums.order.SwapOrderTypeEnum;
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

    @Resource
    private CmsQuestionPackageApi cmsQuestionPackageApi;

    @Resource
    private ActivationRuleService activationRuleService;

    @Override
    public SwapPriceCalculateRespBO calculateOrderPrice(AppSwapOrderCreateReqVO calculateReqDTO) {
        if(SwapOrderTypeEnum.ACTIVATION_DEPOSIT.equals(calculateReqDTO.getType()) ||
                SwapOrderTypeEnum.ACTIVATION.equals(calculateReqDTO.getType())){
            return calculateActivationPrice(calculateReqDTO);
        }
        if(SwapOrderTypeEnum.QUESTION_BANK.equals(calculateReqDTO.getType())){
            return calculateQuestionPackagePrice(calculateReqDTO);
        }
        return calculateToolsPrice(calculateReqDTO);
    }

    private SwapPriceCalculateRespBO calculateQuestionPackagePrice(AppSwapOrderCreateReqVO calculateReqDTO) {
        CmsQuestionPackageDTO questionPackage = cmsQuestionPackageApi.getQuestionPackage(calculateReqDTO.getItemId());
        if (questionPackage == null) {
            throw new RuntimeException("题库套餐不存在");
        }

        int quantity = 1;
        int totalPrice = questionPackage.getOriginalPrice() != null ? questionPackage.getOriginalPrice() : questionPackage.getPrice();
        int payPrice = questionPackage.getPrice();
        int discountPrice = totalPrice - payPrice;

        String description = questionPackage.getDescription();
        if (description == null) {
            description = "有效期" + questionPackage.getValidDays() + "天";
        }

        return new SwapPriceCalculateRespBO()
                .setItemId(calculateReqDTO.getItemId())
                .setType(SwapOrderTypeEnum.QUESTION_BANK.getType())
                .setQuantity(quantity)
                .setTotalPrice(totalPrice)
                .setDiscountPrice(discountPrice)
                .setPointPrice(0)
                .setVipPrice(0)
                .setPayPrice(payPrice)
                .setItemName(questionPackage.getName())
                .setItemDescription(description)
                .setItemLogo(questionPackage.getIcon());
    }


    private SwapPriceCalculateRespBO calculateToolsPrice(AppSwapOrderCreateReqVO calculateReqDTO) {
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
            // description = "按次购买：购买使用次数【" + quantity + "次】";
            description = "";
        }

        int discount = tool.getDiscount() != null ? tool.getDiscount() : 0;
        int discountPrice = calculateRatePrice(totalPrice, (double) (100 - discount));

        return new SwapPriceCalculateRespBO()
                .setItemId(calculateReqDTO.getItemId())
                .setType(SwapOrderTypeEnum.TOOLS.getType())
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


    private SwapPriceCalculateRespBO calculateActivationPrice(AppSwapOrderCreateReqVO calculateReqDTO){
        ActivationRuleDO rule = activationRuleService.getRule(calculateReqDTO.getItemId());
        int quantity = calculateReqDTO.getQuantity() != null ?
                calculateReqDTO.getQuantity() * rule.getGenerateCount() :
                rule.getGenerateCount();

        int basePrice = rule.getPrice();
        int totalPrice = basePrice * quantity;
        int depositPrice = calculateRatePrice(totalPrice, (double) (100 - rule.getDepositRatio()));

        String subject = calculateReqDTO.getRemark() != null ? calculateReqDTO.getRemark() :
                rule.getDescription() != null ? rule.getDescription()  : "激活码";

        return new SwapPriceCalculateRespBO()
                .setItemId(calculateReqDTO.getItemId())
                .setType(calculateReqDTO.getType().getType())
                .setQuantity(quantity)
                .setTotalPrice(depositPrice)
                .setDiscountPrice(0)
                .setPointPrice(0)
                .setVipPrice(0)
                .setPayPrice(depositPrice)
                .setItemName(rule.getName())
                .setItemDescription(subject);
    }

}
