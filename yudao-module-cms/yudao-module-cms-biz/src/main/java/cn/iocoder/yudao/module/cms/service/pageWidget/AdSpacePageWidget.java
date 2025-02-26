package cn.iocoder.yudao.module.cms.service.pageWidget;

import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.advertisement.CmsAdvertisementDO;
import cn.iocoder.yudao.module.cms.service.advertisement.CmsAdvertisementService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/26 22:54
 **/
@Component
public class AdSpacePageWidget extends AbstractPageWidget{

    @Resource
    private CmsAdvertisementService advertisementService;

    @Override
    public void delete() {
        super.delete();
        // 删除广告版位相关的广告
        advertisementService.removeByAdSpaceId(this.getPageWidgetEntity().getId());
        // TODO 删除广告统计数据
    }
}
