package com.fsk.core.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    // İsimleri sabit tanımlıyoruz ki hata yapmayalım
    public static final String QUEUE_NAME = "transfer-queue";
    public static final String EXCHANGE_NAME = "transfer-exchange";
    public static final String ROUTING_KEY = "transfer.created";

    /**
     * 1. Kuyruğu Tanımla
     * durable=true: RabbitMQ restart olsa bile kuyruk silinmez
     */
    @Bean
    public Queue queue() {
        return new Queue(QUEUE_NAME, true);
    }

    /**
     * 2. Exchange (Santral) Tanımla
     * TopicExchange: Routing key pattern matching için
     */
    @Bean
    public TopicExchange exchange() {
        return new TopicExchange(EXCHANGE_NAME);
    }

    /**
     * 3. Kuyruk ile Exchange'i Bağla (Binding)
     */
    @Bean
    public Binding binding(Queue queue, TopicExchange exchange) {
        return BindingBuilder.bind(queue).to(exchange).with(ROUTING_KEY);
    }

    /**
     * 4. JSON Dönüştürücü (Mesajları metin değil JSON olarak gitsin diye)
     * JacksonJsonMessageConverter -> Jackson 3 uyumlu yeni converter
     */
    @Bean
    public MessageConverter converter() {
        return new JacksonJsonMessageConverter();
    }

    /**
     * Producer için RabbitTemplate yapılandırması
     * JSON converter ile mesaj gönderecek
     */
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(converter());
        return rabbitTemplate;
    }

}

