package cn.iocoder.yudao.module.swap.service.price;

import cn.iocoder.yudao.module.cms.api.content.CmsContentApi;
import cn.iocoder.yudao.module.cms.api.content.dto.CmsToolsDTO;
import cn.iocoder.yudao.module.swap.controller.app.order.vo.AppSwapOrderCreateReqVO;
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

        SwapPriceCalculateRespBO calculateRespBO = new SwapPriceCalculateRespBO();

        CmsToolsDTO tool = cmsContentApi.getToolsByContentId(calculateReqDTO.getItemId());

        // 商品项
        calculateRespBO.setItemId(calculateReqDTO.getItemId());
        Integer discountPrice = calculateRatePrice(tool.getPrice(), tool.getDiscount() / 100.0);
        calculateRespBO
                .setTotalPrice(tool.getPrice())
                .setDiscountPrice(discountPrice)
                .setPointPrice(0)
                .setVipPrice(0)
                .setPayPrice(tool.getPrice() - discountPrice)
                .setSubject(tool.getName())
                .setDescription(tool.getDescription());

        return calculateRespBO;
    }



}
