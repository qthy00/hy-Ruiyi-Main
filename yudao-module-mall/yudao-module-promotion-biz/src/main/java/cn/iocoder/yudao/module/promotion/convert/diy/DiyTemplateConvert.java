package cn.iocoder.yudao.module.promotion.convert.diy;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.promotion.controller.admin.diy.vo.template.*;
import cn.iocoder.yudao.module.promotion.controller.app.diy.vo.AppDiyTemplatePropertyRespVO;
import cn.iocoder.yudao.module.promotion.dal.dataobject.diy.DiyPageDO;
import cn.iocoder.yudao.module.promotion.dal.dataobject.diy.DiyTemplateDO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 装修模板 Convert
 *
 * @author owen
 */
@Mapper
public interface DiyTemplateConvert {

    DiyTemplateConvert INSTANCE = Mappers.getMapper(DiyTemplateConvert.class);

    @Mappings({
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "used", ignore = true),
            @Mapping(target = "usedTime", ignore = true),
            @Mapping(target = "property", ignore = true),
    })
    DiyTemplateDO convert(DiyTemplateCreateReqVO bean);

    @Mappings({
            @Mapping(target = "used", ignore = true),
            @Mapping(target = "usedTime", ignore = true),
            @Mapping(target = "property", ignore = true),
    })
    DiyTemplateDO convert(DiyTemplateUpdateReqVO bean);

    DiyTemplateRespVO convert(DiyTemplateDO bean);

    List<DiyTemplateRespVO> convertList(List<DiyTemplateDO> list);

    PageResult<DiyTemplateRespVO> convertPage(PageResult<DiyTemplateDO> page);

    DiyTemplatePropertyRespVO convertPropertyVo(DiyTemplateDO diyTemplate, List<DiyPageDO> pages);

    AppDiyTemplatePropertyRespVO convertPropertyVo2(DiyTemplateDO diyTemplate, String home, String user);

    @Mappings({
            @Mapping(target = "name", ignore = true),
            @Mapping(target = "used", ignore = true),
            @Mapping(target = "usedTime", ignore = true),
            @Mapping(target = "remark", ignore = true),
            @Mapping(target = "previewPicUrls", ignore = true)
    })
    DiyTemplateDO convert(DiyTemplatePropertyUpdateRequestVO updateReqVO);

}
