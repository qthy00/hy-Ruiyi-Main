package cn.iocoder.yudao.module.system.fixed;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description
 * @date 2025/4/1 12:10
 **/
@Component(FixedConfig.BEAN_PREFIX + BackendContext.ID)
public class BackendContext extends FixedConfig {

    @Value("${qthy.cms.server}")
    private String server;

    @Value("${server.port}")
    private String port;

    public static String DEFAULT_VALUE;

    @PostConstruct
    public void init() {
        DEFAULT_VALUE = "//" + server + ":" + port + "/admin-api/";
    }

    public static final String ID = "cms.backend.context";

    public BackendContext() {
        super(ID, "后台访问地址", DEFAULT_VALUE, null);
    }

    public static String getValue() {
        return DEFAULT_VALUE;
    }
}

