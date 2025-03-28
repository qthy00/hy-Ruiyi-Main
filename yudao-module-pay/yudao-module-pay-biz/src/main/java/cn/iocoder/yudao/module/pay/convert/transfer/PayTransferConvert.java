package cn.iocoder.yudao.module.pay.convert.transfer;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.pay.core.client.dto.transfer.PayTransferUnifiedReqDTO;
import cn.iocoder.yudao.module.pay.api.transfer.dto.PayTransferCreateReqDTO;
import cn.iocoder.yudao.module.pay.controller.admin.demo.vo.transfer.PayDemoTransferCreateReqVO;
import cn.iocoder.yudao.module.pay.controller.admin.transfer.vo.PayTransferCreateReqVO;
import cn.iocoder.yudao.module.pay.controller.admin.transfer.vo.PayTransferPageItemRespVO;
import cn.iocoder.yudao.module.pay.controller.admin.transfer.vo.PayTransferRespVO;
import cn.iocoder.yudao.module.pay.dal.dataobject.transfer.PayTransferDO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

@Mapper
public interface PayTransferConvert {

    PayTransferConvert INSTANCE = Mappers.getMapper(PayTransferConvert.class);

    @Mappings({
            @Mapping(target = "createTime", ignore = true),
            @Mapping(target = "updateTime", ignore = true),
            @Mapping(target = "creator", ignore = true),
            @Mapping(target = "updater", ignore = true),
            @Mapping(target = "deleted", ignore = true),
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "no", ignore = true),
            @Mapping(target = "appId", ignore = true),
            @Mapping(target = "channelId", ignore = true),
            @Mapping(target = "status", ignore = true),
            @Mapping(target = "successTime", ignore = true),
            @Mapping(target = "notifyUrl", ignore = true),
            @Mapping(target = "channelTransferNo", ignore = true),
            @Mapping(target = "channelErrorCode", ignore = true),
            @Mapping(target = "channelErrorMsg", ignore = true),
            @Mapping(target = "channelNotifyData", ignore = true),
            @Mapping(target = "transMap", ignore = true),
    })
    PayTransferDO convert(PayTransferCreateReqDTO dto);

    @Mapping(target = "outTransferNo", ignore = true)
    PayTransferUnifiedReqDTO convert2(PayTransferDO dto);

    @Mapping(target = "appKey", ignore = true)
    @Mapping(target = "userIp", ignore = true)
    PayTransferCreateReqDTO convert(PayTransferCreateReqVO vo);

    @Mappings({
            @Mapping(target = "appKey", ignore = true),
            @Mapping(target = "channelCode", ignore = true),
            @Mapping(target = "channelExtras", ignore = true),
            @Mapping(target = "userIp", ignore = true),
            @Mapping(target = "merchantTransferId", ignore = true),
            @Mapping(target = "subject", ignore = true),
    })
    PayTransferCreateReqDTO convert(PayDemoTransferCreateReqVO vo);

    PayTransferRespVO convert(PayTransferDO bean);

    PageResult<PayTransferPageItemRespVO> convertPage(PageResult<PayTransferDO> pageResult);

}
