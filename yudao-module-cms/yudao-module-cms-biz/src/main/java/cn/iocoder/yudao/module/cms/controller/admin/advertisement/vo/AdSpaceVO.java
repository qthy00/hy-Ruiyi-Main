package cn.iocoder.yudao.module.cms.controller.admin.advertisement.vo;

import cn.iocoder.yudao.module.cms.controller.admin.pageWidget.vo.CmsPageWidgetRespVO;
import cn.iocoder.yudao.module.cms.dal.dto.AdSpaceProps;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/26 23:04
 **/
@Data
@Accessors(chain = true)
public class AdSpaceVO extends CmsPageWidgetRespVO {

    /**
     * 广告位自定义属性
     */
    private AdSpaceProps content;
}
