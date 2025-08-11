package cn.iocoder.yudao.module.member.utils;

import cn.iocoder.yudao.module.member.config.MemberConfig;
import cn.iocoder.yudao.module.member.fixed.MemberResourcePrefix;
import cn.iocoder.yudao.module.system.fixed.BackendContext;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/8 03:47
 **/
public class MemberUtils {

    public static String getMemberResourcePrefix(boolean isPreview) {
        if (isPreview) {
            return BackendContext.getValue() + MemberConfig.getResourcePrefix();
        }
        return MemberResourcePrefix.getValue();
    }
}
