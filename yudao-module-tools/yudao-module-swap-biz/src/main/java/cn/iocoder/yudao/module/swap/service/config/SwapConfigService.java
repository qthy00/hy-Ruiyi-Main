package cn.iocoder.yudao.module.swap.service.config;

import cn.iocoder.yudao.module.swap.dal.dataobject.config.SwapConfigDO;
import jakarta.validation.*;
import cn.iocoder.yudao.module.swap.controller.admin.config.vo.*;

/**
 * 交易中心配置 Service 接口
 *
 * @author Lilia
 */
public interface SwapConfigService {

    /**
     * 创建交易中心配置
     *
     * @param createReqVO 创建信息
     */
    void saveSwapConfig(@Valid SwapConfigSaveReqVO createReqVO);


    SwapConfigDO getTradeConfig(Long siteId);
}