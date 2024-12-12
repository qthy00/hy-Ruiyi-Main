package cn.iocoder.yudao.module.bbs.enums;

import cn.hutool.core.util.ObjUtil;
import cn.iocoder.yudao.framework.common.core.IntArrayValuable;
import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * @author Lilia
 * @Description
 * @date 2024-12-10 19:02
 **/
@Getter
@AllArgsConstructor
public enum ForumStatusEnum implements IntArrayValuable {

    UNCHECK(10, "待审核"),
    PUBLISH(20, "已发布"),
    UNCHECK_DEL(110, "待审核删除"),
    PUBLISH_DEL(120, "已发布删除");

    public static final int[] ARRAYS = Arrays.stream(values()).mapToInt(ForumStatusEnum::getStatus).toArray();

    /**
     * 状态值
     */
    private final Integer status;
    /**
     * 状态名
     */
    private final String name;

    @Override
    public int[] array() {
        return ARRAYS;
    }

    public static boolean isUncheck(Integer status) {
        return ObjUtil.equal(UNCHECK.status, status);
    }

    public static boolean isPublish(Integer status) {
        return ObjUtil.equal(PUBLISH.status, status);
    }

}
