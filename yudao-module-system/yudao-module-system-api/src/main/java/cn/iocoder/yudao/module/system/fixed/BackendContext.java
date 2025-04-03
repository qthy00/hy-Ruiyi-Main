package cn.iocoder.yudao.module.system.fixed;

import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description
 * @date 2025/4/1 12:10
 **/
@Component(FixedConfig.BEAN_PREFIX + BackendContext.ID)
public class BackendContext extends FixedConfig {

    public static final String ID = "cms.backend.context";

    private static final String DEFAULT_VALUE = "http://localhost:38080/admin-api/";

    public BackendContext() {
        super(ID, "后台访问地址", DEFAULT_VALUE, null);
    }

    public static String getValue() {
        return DEFAULT_VALUE;
    }
}

