package com.example.pharmacyredis.config;

import com.example.pharmacyredis.service.PharmacyAlertSubscriber;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.data.redis.listener.adapter.MessageListenerAdapter;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
public class RedisPubSubConfig {

    public static final String PHARMACY_ALERTS_CHANNEL = "pharmacy-alerts";

    @Bean
    ChannelTopic pharmacyAlertsTopic() {
        return new ChannelTopic(PHARMACY_ALERTS_CHANNEL);
    }

    @Bean
    MessageListenerAdapter pharmacyAlertListenerAdapter(PharmacyAlertSubscriber subscriber) {
        MessageListenerAdapter adapter = new MessageListenerAdapter(subscriber, "handleMessage");
        adapter.setSerializer(new StringRedisSerializer());
        return adapter;
    }

    @Bean
    RedisMessageListenerContainer redisMessageListenerContainer(
            RedisConnectionFactory connectionFactory,
            MessageListenerAdapter pharmacyAlertListenerAdapter,
            ChannelTopic pharmacyAlertsTopic) {

        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        container.addMessageListener(pharmacyAlertListenerAdapter, pharmacyAlertsTopic);
        return container;
    }
}
