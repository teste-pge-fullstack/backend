package com.pge.rider.config;

import java.util.Map;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.kafka.autoconfigure.KafkaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.JacksonMapperUtils;
import org.springframework.kafka.support.serializer.JacksonJsonDeserializer;
import org.springframework.kafka.support.serializer.JacksonJsonSerializer;

import tools.jackson.databind.json.JsonMapper;

@Configuration
public class KafkaConfig {

    @Value("${app.kafka.topics.ride-events}")
    String rideEventsTopic;

    @Bean
    public JsonMapper kafkaJsonMapper() {
        return JacksonMapperUtils.enhancedJsonMapper();
    }

    @Bean
    public ProducerFactory<String, Object> kafkaProducerFactory(
            KafkaProperties kafkaProperties,
            JsonMapper jsonMapper) {
        Map<String, Object> props = kafkaProperties.buildProducerProperties();
        DefaultKafkaProducerFactory<String, Object> factory = new DefaultKafkaProducerFactory<>(props);
        factory.setValueSerializer(new JacksonJsonSerializer<>(jsonMapper));
        return factory;
    }

    @Bean
    public KafkaTemplate<String, Object> kafkaTemplate(
            ProducerFactory<String, Object> producerFactory) {
        return new KafkaTemplate<>(producerFactory);
    }

    @Bean
    public NewTopic rideEventsTopic() {
        return TopicBuilder.name(rideEventsTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public ConsumerFactory<String, Object> kafkaConsumerFactory(
            KafkaProperties props,
            JsonMapper jsonMapper) {
        Map<String, Object> configs = props.buildConsumerProperties();
        configs.put(JacksonJsonDeserializer.TRUSTED_PACKAGES, "*");
        configs.put(JacksonJsonDeserializer.USE_TYPE_INFO_HEADERS, false);
        configs.put(JacksonJsonDeserializer.VALUE_DEFAULT_TYPE,
                "com.pge.rider.modules.ride.event.RideEvent");

        JacksonJsonDeserializer<Object> deserializer = new JacksonJsonDeserializer<>(jsonMapper);

        return new DefaultKafkaConsumerFactory<>(
                configs,
                new StringDeserializer(),
                deserializer);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, Object> kafkaListenerContainerFactory(
            ConsumerFactory<String, Object> consumerFactory) {
        ConcurrentKafkaListenerContainerFactory<String, Object> factory = new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory);
        return factory;
    }

}
