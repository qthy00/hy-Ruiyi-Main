package cn.iocoder.yudao.module.cms.dal.dataobject.content.tools;

import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2025/6/30 10:27
 **/
@Data
public class CmsToolsHistory {
    /**
     * 版本号
     */
    private String version;

    /**
     * 版本更新说明
     */
    private String updateDescription;

    /**
     * 发布说明
     */
    private String releaseNotes;
}
