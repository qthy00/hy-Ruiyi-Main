package cn.iocoder.yudao.module.cms.controller.admin.content.vo.download;

import cn.iocoder.yudao.module.cms.controller.admin.content.vo.BaseContentVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.download.CmsCommonDownloadDO;
import cn.iocoder.yudao.module.cms.enums.CopyrightScopeEnum;
import lombok.Getter;
import lombok.Setter;

import java.util.Objects;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 23:20
 **/
@Getter
@Setter
public class CommonDownloadVO extends BaseContentVO {

    /**
     * 文件名称
     */
    private String fileName;
    /**
     * 版权授权范围：个人非商用、企业商用
     */
    private CopyrightScopeEnum copyrightScope;


    public static CommonDownloadVO newInstance(CmsContentDO content, CmsCommonDownloadDO download) {
        CommonDownloadVO vo = new CommonDownloadVO();
        vo.initByContent(content, true);
        if (Objects.nonNull(download)) {
            vo.initByBaseDO(download);
            vo.setFileName(download.getFileName());
            vo.setCopyrightScope(download.getCopyrightScope());
        }
        return vo;
    }
}
