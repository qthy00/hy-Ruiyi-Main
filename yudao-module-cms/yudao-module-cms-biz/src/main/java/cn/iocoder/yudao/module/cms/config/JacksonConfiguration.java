package cn.iocoder.yudao.module.cms.config;

import cn.iocoder.yudao.module.cms.enums.CmsQuestionPatternEnum;
import cn.iocoder.yudao.module.cms.utils.CmsBaseEnumDeserializer;
import cn.iocoder.yudao.module.cms.utils.CmsBaseEnumSerializer;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Configuration;

/**
 * @author Lilia
 * @Description
 * @date 2024-09-24 9:39
 **/
@Configuration
public class JacksonConfiguration {
    public Jackson2ObjectMapperBuilderCustomizer jackson2ObjectMapperBuilderCustomizer() {
        return builder -> {
            //统一将 Long 类型序列化为 String
            builder.serializerByType(Long.class, ToStringSerializer.instance)
                    .serializerByType(CmsQuestionPatternEnum.class, new CmsBaseEnumSerializer())
                    .deserializerByType(CmsQuestionPatternEnum.class, new CmsBaseEnumDeserializer())
                    .serializationInclusion(JsonInclude.Include.NON_NULL); // 忽略为空的字段
        };
    }

}
