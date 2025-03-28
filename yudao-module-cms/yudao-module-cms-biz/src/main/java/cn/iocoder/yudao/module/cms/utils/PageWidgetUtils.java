package cn.iocoder.yudao.module.cms.utils;

import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.advertisement.CmsPageWidgetDO;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/26 17:11
 **/
public class PageWidgetUtils {

    public static String getStaticFileName(CmsPageWidgetDO pw, String staticSuffix) {
        return pw.getCode() + StrUtils.DOT + staticSuffix;
    }
}
