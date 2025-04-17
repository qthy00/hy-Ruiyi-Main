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
@Component(FixedDictType.BEAN_PREFIX + CommentAuditStatus.TYPE)
public class CommentAuditStatus extends FixedDictType {

    public static final String TYPE = "cms_comment_audit_status";

    public static final int TO_AUDIT = 0; // 待审核

    public static final int PASSED = 1; // 审核通过

    public static final int NOT_PASSED = 2; // 审核不通过

    private static final DictDataApi dictDataApi = SpringUtils.getBean(DictDataApi.class);

    public CommentAuditStatus() {
        super(TYPE, "评论状态");
        super.addDictData("待审核", String.valueOf(TO_AUDIT), 1);
        super.addDictData("通过", String.valueOf(PASSED), 2);
        super.addDictData("未通过", String.valueOf(NOT_PASSED), 3);
    }

    public static boolean isPassed(int v) {
        return PASSED == v;
    }

    public static <T> void decode(List<T> list, Function<T, String> getter, BiConsumer<T, String> setter) {
        dictDataApi.decode(TYPE, list, getter, setter);
    }
}
