package cn.iocoder.yudao.module.cms.controller.admin.advertisement.vo;

import cn.iocoder.yudao.module.cms.controller.admin.pageWidget.vo.CmsPageWidgetRespVO;
import cn.iocoder.yudao.module.cms.service.pageWidget.impl.ManualPageWidgetType;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/14 01:25
 **/
@Data
@Accessors(chain = true)
public class ManualPageWidgetVO extends CmsPageWidgetRespVO {

    /**
     * 区块内容
     */
    private List<ManualPageWidgetType.ItemData> content;
}
