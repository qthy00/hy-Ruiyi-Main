package cn.iocoder.yudao.module.trade.convert.config;

import cn.iocoder.yudao.module.trade.controller.admin.config.vo.TradeConfigRespVO;
import cn.iocoder.yudao.module.trade.controller.admin.config.vo.TradeConfigSaveReqVO;
import cn.iocoder.yudao.module.trade.controller.app.config.vo.AppTradeConfigRespVO;
import cn.iocoder.yudao.module.trade.dal.dataobject.config.TradeConfigDO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

/**
 * 交易中心配置 Convert
 *
 * @author owen
 */
@Mapper
public interface TradeConfigConvert {

    TradeConfigConvert INSTANCE = Mappers.getMapper(TradeConfigConvert.class);

    @Mapping(target = "id", ignore = true)
    TradeConfigDO convert(TradeConfigSaveReqVO bean);

    @Mapping(target = "tencentLbsKey", ignore = true)
    TradeConfigRespVO convert(TradeConfigDO bean);

    @Mapping(target = "tencentLbsKey", ignore = true)
    AppTradeConfigRespVO convert02(TradeConfigDO tradeConfig);
}
