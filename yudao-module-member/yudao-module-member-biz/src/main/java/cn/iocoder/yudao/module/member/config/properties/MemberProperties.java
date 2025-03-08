package cn.iocoder.yudao.module.member.config.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/8 03:50
 **/
@Getter
@Setter
@ConfigurationProperties(prefix = "qthy.member")
public class MemberProperties {

    /**
     * 会员头像等资源上传目录
     */
    private String uploadPath;
}
