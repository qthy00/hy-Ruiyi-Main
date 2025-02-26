package cn.iocoder.yudao.module.cms.service.column.impl;

import cn.iocoder.yudao.module.cms.service.column.ICatalogType;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/26 20:21
 **/
@Component(ICatalogType.BEAN_NAME_PREFIX + CatalogType_Link.ID)
public class CatalogType_Link implements ICatalogType {

    public final static String ID = "link";

    private final static String NAME = "链接栏目";

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getName() {
        return NAME;
    }
}
