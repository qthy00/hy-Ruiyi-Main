package cn.iocoder.yudao.framework.mq.rabbitmq.config;

import cn.hutool.core.util.ReflectUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.DefaultJackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.amqp.utils.SerializationUtils;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;

import java.lang.reflect.Field;

/**
 * RabbitMQ 消息队列配置类
 *
 * @author 芋道源码
 */
@AutoConfiguration
@Slf4j
@ConditionalOnClass(name = "org.springframework.amqp.rabbit.core.RabbitTemplate")
public class YudaoRabbitMQAutoConfiguration {

    //static {
    //    // 强制设置 SerializationUtils 的 TRUST_ALL 为 true，避免 RabbitMQ Consumer 反序列化消息报错
    //    // 为什么不通过设置 spring.amqp.deserialization.trust.all 呢？因为可能在 SerializationUtils static 初始化后
    //    Field trustAllField = ReflectUtil.getField(SerializationUtils.class, "TRUST_ALL");
    //    ReflectUtil.removeFinalModify(trustAllField);
    //    ReflectUtil.setFieldValue(SerializationUtils.class, trustAllField, true);
    //}

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jackson2MessageConverter());
        return rabbitTemplate;
    }

    @Bean
    public MessageConverter jackson2MessageConverter() {
        // 创建 Jackson2JsonMessageConverter 并设置类型映射器
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter();

        // 配置 DefaultJackson2JavaTypeMapper 并设置信任的包
        DefaultJackson2JavaTypeMapper typeMapper = new DefaultJackson2JavaTypeMapper();
        typeMapper.setTrustedPackages("cn.iocoder.yudao.module.system.mq.message.sms", "cn.iocoder.yudao.module.spider.mq.message.collection");

        // 将类型映射器设置到转换器上
        converter.setJavaTypeMapper(typeMapper);

        return converter;
    }

}
