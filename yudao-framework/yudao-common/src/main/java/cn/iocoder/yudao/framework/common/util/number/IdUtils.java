package cn.iocoder.yudao.framework.common.util.number;

import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import com.github.yitter.idgen.YitIdHelper;

/**
 * @author Lilia
 * @Description ID生成器工具类
 * @date 2025/2/21 12:42
 **/
public class IdUtils {

    /**
     * 校验列表中的ID是否正确
     *
     * @param ids
     * @param removeInvalidId
     *            是否移除错误ID
     * @return
     */
    public static boolean validate(List<Long> ids, boolean removeInvalidId) {
        if (ids == null || ids.isEmpty()) {
            return false;
        }
        for (Iterator<Long> iterator = ids.iterator(); iterator.hasNext();) {
            Long id = iterator.next();
            if (id == null || id <= 0) {
                if (removeInvalidId) {
                    iterator.remove();
                } else {
                    return false;
                }
            }
        }
        return !ids.isEmpty();
    }
    public static boolean validate(List<Long> ids) {
        return validate(ids, false);
    }

    public static boolean validate(Long id) {
        return id != null && id > 0;
    }

    /**
     * 获取随机UUID
     *
     * @return 随机UUID
     */
    public static String randomUUID() {
        return UUID.randomUUID().toString();
    }

    public static long getSnowflakeId() {
        return YitIdHelper.nextId();
    }


    /**
     * 简化的UUID，去掉了横线
     *
     * @return 简化的UUID，去掉了横线
     */
    public static String simpleUUID() {
        return UUID.randomUUID().toString().replaceAll("-", "");
    }


}
