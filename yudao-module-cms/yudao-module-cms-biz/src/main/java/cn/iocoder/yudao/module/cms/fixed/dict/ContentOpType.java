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
 * @Description  内容操作类型
 * @date 2025/3/4 06:29
 **/
@Component(FixedDictType.BEAN_PREFIX + ContentOpType.TYPE)
public class ContentOpType extends FixedDictType {

    public static final String TYPE = "cms_content_op_type";

    public static final String ADD = "ADD";

    public static final String UPDATE = "UPDATE";

    public static final String DELETE = "DELETE";

    public static final String LOCK = "LOCK";

    public static final String UNLOCK = "UNLOCK";

    public static final String TO_PUBLISH = "TO_PUBLISH";

    public static final String PUBLISH = "PUBLISH";

    public static final String OFFLINE = "OFFLINE";

    public static final String SORT = "SORT";

    public static final String TOP = "TOP";

    public static final String CANCEL_TOP = "CANCEL_TOP";

    private static final DictDataApi dictDataApi = SpringUtils.getBean(DictDataApi.class);

    public ContentOpType() {
        super(TYPE, "内容操作类型");
        super.addDictData("新建", ADD, 1);
        super.addDictData("修改", UPDATE, 1);
        super.addDictData("删除", DELETE, 1);
        super.addDictData("锁定", LOCK, 1);
        super.addDictData("解锁", UNLOCK, 1);
        super.addDictData("待发布", TO_PUBLISH, 1);
        super.addDictData("发布", PUBLISH, 1);
        super.addDictData("下线", OFFLINE, 1);
        super.addDictData("排序", SORT, 1);
        super.addDictData("置顶", TOP, 1);
        super.addDictData("取消置顶", CANCEL_TOP, 1);
    }

    public static <T> void decode(List<T> list, Function<T, String> getter, BiConsumer<T, String> setter) {
        dictDataApi.decode(TYPE, list, getter, setter);
    }
}

