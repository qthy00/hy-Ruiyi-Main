package cn.iocoder.yudao.framework.mybatis.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/2 03:29
 **/
@Configuration
@MapperScan("com.baomidou.mybatisplus.core.mapper")
public class SqlRunnerConfig {
}
