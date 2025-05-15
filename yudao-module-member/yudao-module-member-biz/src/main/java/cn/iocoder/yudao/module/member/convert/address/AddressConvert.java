package cn.iocoder.yudao.module.member.convert.address;

import cn.iocoder.yudao.framework.common.util.validation.ValidationUtils;
import cn.iocoder.yudao.framework.ip.core.utils.AreaUtils;
import cn.iocoder.yudao.module.member.api.address.dto.MemberAddressRespDTO;
import cn.iocoder.yudao.module.member.controller.admin.address.vo.AddressRespVO;
import cn.iocoder.yudao.module.member.controller.app.address.vo.AppAddressCreateReqVO;
import cn.iocoder.yudao.module.member.controller.app.address.vo.AppAddressRespVO;
import cn.iocoder.yudao.module.member.controller.app.address.vo.AppAddressUpdateReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.address.MemberAddressDO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 用户收件地址 Convert
 *
 * @author 芋道源码
 */
@Mapper
public interface AddressConvert {

    AddressConvert INSTANCE = Mappers.getMapper(AddressConvert.class);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userId", ignore = true)
    MemberAddressDO convert(AppAddressCreateReqVO bean);

    @Mapping(target = "userId", ignore = true)
    MemberAddressDO convert(AppAddressUpdateReqVO bean);

    @Mapping(source = "areaId", target = "areaName",  qualifiedByName = "convertAreaIdToAreaName")
    @Mapping(source = "mobile", target = "mobile", qualifiedByName = "maskMobile")
    AppAddressRespVO convert(MemberAddressDO bean);

    List<AppAddressRespVO> convertList(List<MemberAddressDO> list);

    MemberAddressRespDTO convert02(MemberAddressDO bean);

    @Named("convertAreaIdToAreaName")
    default String convertAreaIdToAreaName(Integer areaId) {
        return AreaUtils.format(areaId);
    }

    @Named("maskMobile")
    default String maskMobile(String mobile) {
        if (!ValidationUtils.isMobile(mobile)) {
            return mobile;
        }

        // 去除国家码前缀，仅处理纯手机号部分
        String prefix = "";
        String pureMobile = mobile;

        if (mobile.startsWith("+86")) {
            prefix = "+86";
            pureMobile = mobile.substring(3);
        } else if (mobile.startsWith("0086")) {
            prefix = "0086";
            pureMobile = mobile.substring(4);
        }

        // 确保纯手机号部分是11位
        if (pureMobile.length() != 11) {
            return mobile; // 返回原始字符串，避免格式错误
        }

        // 构造脱敏手机号
        return prefix +
                pureMobile.substring(0, 3) +
                "****" +
                pureMobile.substring(7, 11);
    }

    List<AddressRespVO> convertList2(List<MemberAddressDO> list);

}
