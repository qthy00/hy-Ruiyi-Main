package cn.iocoder.yudao.server;

// 这是Spring Boot应用程序的启动引导类，用于启动Spring应用
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.boot.SpringApplication;
// 复合注解，包含@Configuration、@EnableAutoConfiguration和@ComponentScan，它可以简化配置和启动Spring Boot应用程序。
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * @author 好游-叶福东
 * @date 2024年04月08日 2:57
 *
 *  代码说明：
 *      1.项目启动入口
 *      2.@SuppressWarnings 用户忽视IDEA报错
 *      3.@SpringBootApplication Spring Boot应用的入口，定义扫描的包路径
 *      4.
 */

@SuppressWarnings("SpringComponentScan") // 忽略 IDEA 无法识别 ${yudao.info.base-package}
@SpringBootApplication(scanBasePackages = {"${yudao.info.base-package}.server", "${yudao.info.base-package}.module"})
// 这是整个Spring Boot应用程序的入口类。
public class YudaoServerApplication {
    public static void main(String[] args) {
        SpringApplication.run(YudaoServerApplication.class, args);
    }

}

