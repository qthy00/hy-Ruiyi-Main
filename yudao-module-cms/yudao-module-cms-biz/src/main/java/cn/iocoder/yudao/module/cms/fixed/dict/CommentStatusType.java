package cn.iocoder.yudao.module.cms.fixed.dict;

import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.module.system.api.dict.DictDataApi;
import cn.iocoder.yudao.module.system.fixed.FixedDictType;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/18 10:01
 **/
@Component(FixedDictType.BEAN_PREFIX + CommentStatusType.TYPE)
public class CommentStatusType extends FixedDictType {

    public static final String TYPE = "cms_comment_status_type";

    public static final int TO_AUDIT = 0; // 待审核

    public static final int PASSED = 1; // 管理员审核通过

    public static final int NOT_PASSED = 2; // 管理员手动拒绝

    public static final int AUTO_PASSED = 3; // 无需人工审核，但记录为通过

    public static final int AUTO_NOT_PASSED = 4; // 命中敏感词、AI自动拦截

    public static final int USER_DELETE = 5; // 用户自己删除

    public static final int ADMIN_DELETE = 6; // 管理员删除


    private static final DictDataApi dictDataApi = SpringUtils.getBean(DictDataApi.class);

    public CommentStatusType() {
        super(TYPE, "CMS评论状态");
        super.addDictData("待审核", String.valueOf(TO_AUDIT), 0);
        super.addDictData("人工审核通过", String.valueOf(PASSED), 1);
        super.addDictData("人工审核拒绝", String.valueOf(NOT_PASSED), 2);
        super.addDictData("自动通过", String.valueOf(AUTO_PASSED), 3);
        super.addDictData("系统拦截/拒绝", String.valueOf(AUTO_NOT_PASSED), 4);
        super.addDictData("用户删除", String.valueOf(USER_DELETE), 5);
        super.addDictData("管理员删除", String.valueOf(ADMIN_DELETE), 6);

    }

    public static boolean isPassed(int v) {
        return PASSED == v;
    }

    public static <T> void decode(List<T> list, Function<T, String> getter, BiConsumer<T, String> setter) {
        dictDataApi.decode(TYPE, list, getter, setter);
    }
}
