package cn.iocoder.yudao.module.cms.utils;

import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils;
import cn.iocoder.yudao.module.infra.tools.string.SimHashUtil;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * @author Lilia
 * @Description  常用的工具方法
 * @date 2024-06-05 11:29
 **/
public class CmsCommonUtils {

    public static Long getTenantId() {
        Long tenantId = TenantContextHolder.getTenantId();
        return tenantId != null ? tenantId : 0L;
    }

    public static String getUserId() {
        Long userId = WebFrameworkUtils.getLoginUserId();
        return userId != null ? userId.toString() : "";
    }

    public static List<Set<Long>> compareSets(List<Long> listA, List<Long> listB) {
        // 将 List 转换为 Set
        Set<Long> setA = new HashSet<>(listA);
        Set<Long> setB = new HashSet<>(listB);

        // A 独有的元素
        Set<Long> onlyInA = new HashSet<>(setA);
        onlyInA.removeAll(setB);

        // B 独有的元素
        Set<Long> onlyInB = new HashSet<>(setB);
        onlyInB.removeAll(setA);

        // A 和 B 共有的元素
        Set<Long> common = new HashSet<>(setA);
        common.retainAll(setB);

        // 创建结果集合
        List<Set<Long>> result = new ArrayList<>();
        result.add(onlyInA);
        result.add(onlyInB);
        result.add(common);

        return result;
    }


    public static long getFingerprint(String text) {
        // 清洗文本，只保留字母、数字和中文字符, 避免了正则表达式的开销，适合处理大量数据
        StringBuilder cleanedText = new StringBuilder();
        for (char c : text.toCharArray()) {
            if (Character.isLetterOrDigit(c) || Character.toString(c).matches("[\\u4e00-\\u9fa5]")) {
                cleanedText.append(c);
            }
        }
        text = cleanedText.toString();
        return SimHashUtil.computeSimHash(text);
    }
}
