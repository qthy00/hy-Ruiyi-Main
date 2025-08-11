package cn.iocoder.yudao.module.member.mq.config;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


/**
 * @author Lilia
 * @Description
 * @date 2025/5/30 17:43
 **/
@Configuration
public class MemberLikeConfig {

    public static final String EXCHANGE = "member-exchange";
    public static final String QUEUE = "member-like-queue";
    public static final String ROUTING_KEY = "member.like.event";

    @Bean
    public DirectExchange likeExchange() {
        return new DirectExchange(EXCHANGE);
    }

    @Bean
    public Queue likeQueue() {
        return new Queue(QUEUE, true);
    }

    @Bean
    public Binding likeBinding() {
        return BindingBuilder.bind(likeQueue()).to(likeExchange()).with(ROUTING_KEY);
    }
}
