package cn.iocoder.yudao.framework.mq.rabbitmq.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.FanoutExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.DefaultJackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;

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
        typeMapper.setTrustedPackages("cn.iocoder.yudao.module.system.mq.message.sms",
                "cn.iocoder.yudao.module.spider.mq.message.collection",
                "cn.iocoder.yudao.module.member.mq.message",
                "cn.iocoder.yudao.module.cms.mq.message",
                "cn.iocoder.yudao.module.cms.mq");

        // 将类型映射器设置到转换器上
        converter.setJavaTypeMapper(typeMapper);

        return converter;
    }

    // 新增：创建扇出交换机
    @Bean
    public FanoutExchange fanoutExchange() {
        return new FanoutExchange("qthy.cms.site.exchange");
    }

    // 新增：为每个消费者创建独立的队列
    @Bean
    public Queue queue1() {
        return new Queue("qthy.cms.message.site", true);
    }

    @Bean
    public Queue queue2() {
        return new Queue("qthy.cms.message.es", true);
    }

    @Bean("q3")
    public Queue queue3() {
        return new Queue("qthy.cms.message.stat", true);
    }

    @Bean("q4")
    public Queue queue4() {
        return new Queue("qthy.cms.message.member", true);
    }

    // 新增：将队列绑定到扇出交换机
    @Bean
    public Binding bindingQueue1(FanoutExchange fanoutExchange, Queue queue1) {
        return BindingBuilder.bind(queue1).to(fanoutExchange);
    }

    @Bean
    public Binding bindingQueue2(FanoutExchange fanoutExchange, Queue queue2) {
        return BindingBuilder.bind(queue2).to(fanoutExchange);
    }

    @Bean
    public Binding bindingQueue3(FanoutExchange fanoutExchange, @Qualifier("q3") Queue queue3) {
        return BindingBuilder.bind(queue3).to(fanoutExchange);
    }

    @Bean
    public Binding bindingQueue4(FanoutExchange fanoutExchange, @Qualifier("q4") Queue queue4) {
        return BindingBuilder.bind(queue4).to(fanoutExchange);
    }

}
