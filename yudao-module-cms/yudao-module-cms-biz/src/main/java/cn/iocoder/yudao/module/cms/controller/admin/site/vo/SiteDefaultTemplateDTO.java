package cn.iocoder.yudao.module.cms.controller.admin.site.vo;

import cn.iocoder.yudao.module.cms.controller.admin.publishPipe.vo.CmsPublishPipePropVO;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import lombok.Data;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/13 11:47
 **/
@Data
public class SiteDefaultTemplateDTO {

    /*
     * 站点ID
     */
    public Long siteId;

    /*
     * 已用到指定栏目IDs
     */
    public List<Long> toCatalogIds;

    /*
     * 默认模板属性
     */
    public List<CmsPublishPipePropVO> publishPipeProps;

}
