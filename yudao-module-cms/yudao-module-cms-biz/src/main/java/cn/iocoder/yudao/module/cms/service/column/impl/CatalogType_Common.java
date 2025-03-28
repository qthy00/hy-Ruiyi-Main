package cn.iocoder.yudao.module.cms.service.column.impl;

import cn.iocoder.yudao.module.cms.service.column.ICatalogType;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description 栏目类型：普通栏目
 * @date 2025/3/3 14:54
 **/
@Component(ICatalogType.BEAN_NAME_PREFIX + CatalogType_Common.ID)
public class CatalogType_Common implements ICatalogType {

    public final static String ID = "common";

    private final static String NAME = "普通栏目";

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getName() {
        return NAME;
    }
}
