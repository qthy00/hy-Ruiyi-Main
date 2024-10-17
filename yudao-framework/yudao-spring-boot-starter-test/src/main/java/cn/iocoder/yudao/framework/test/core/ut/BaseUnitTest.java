package cn.iocoder.yudao.framework.test.core.ut;

/**
 * @author hy-yfd
 * @date 2024年10月16日 19:09
 */

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE, classes = BaseUnitTest.Application.class)
@ComponentScan(basePackages = {"cn.iocoder.yudao.module.system.api.tools.ryption"})
@ActiveProfiles("unit-test") // 设置使用 application-unit-test 配置文件
public class BaseUnitTest {
    public static class Application {
    }
}
