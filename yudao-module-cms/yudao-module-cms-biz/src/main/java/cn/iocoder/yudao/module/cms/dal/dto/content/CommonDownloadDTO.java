package cn.iocoder.yudao.module.cms.dal.dto.content;

import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.application.CmsApplicationDO;
import cn.iocoder.yudao.module.cms.enums.CopyrightScopeEnum;
import lombok.Data;
import org.springframework.beans.BeanUtils;

/**
 * @author Lilia
 * @Description
 * @date 2025/4/8 17:59
 **/
@Data
public class CommonDownloadDTO extends BaseContentDTO {
    /**
     * 文件名称
     */
    private String fileName;
    /**
     * 版权授权范围：个人非商用、企业商用
     */
    private CopyrightScopeEnum copyrightScope;

    public static CommonDownloadDTO newInstance(CmsContentDO content, CmsApplicationDO download, boolean preview) {
        CommonDownloadDTO dto = new CommonDownloadDTO();
        dto.initByContent(content, preview);
        BeanUtils.copyProperties(download, dto);
        return dto;
    }
}
