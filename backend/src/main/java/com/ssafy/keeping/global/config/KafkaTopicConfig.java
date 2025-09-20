package com.ssafy.keeping.global.config;

import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaAdmin;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class KafkaTopicConfig {

    @Value("${spring.kafka.bootstrap-servers:localhost:9092}")
    private String bootstrapServers;

    @Bean
    public KafkaAdmin kafkaAdmin() {
        Map<String, Object> configs = new HashMap<>();
        configs.put(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        return new KafkaAdmin(configs);
    }

    // 결제 완료 이벤트 토픽
    @Bean
    public NewTopic paymentCompletedTopic() {
        return new NewTopic("payment-completed", 3, (short) 1);
    }

    // 포인트 적립 성공 이벤트 토픽
    @Bean
    public NewTopic pointAccumulationSuccessTopic() {
        return new NewTopic("point-accumulation-success", 3, (short) 1);
    }

    // 결제 롤백 이벤트 토픽
    @Bean
    public NewTopic paymentRollbackTopic() {
        return new NewTopic("payment-rollback", 1, (short) 1);
    }

    // Dead Letter Queue 토픽
    @Bean
    public NewTopic paymentSagaDlqTopic() {
        return new NewTopic("payment-saga-dlq", 1, (short) 1);
    }

    // 알림 이벤트 토픽
    @Bean
    public NewTopic notificationTopic() {
        return new NewTopic("payment-notification", 2, (short) 1);
    }

    // 정산 이벤트 토픽
    @Bean
    public NewTopic settlementTopic() {
        return new NewTopic("payment-settlement", 2, (short) 1);
    }
}