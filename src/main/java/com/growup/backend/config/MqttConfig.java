package com.growup.backend.config;

import org.eclipse.paho.client.mqttv3.MqttClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MqttConfig {

    @Value("${mqtt.broker}")
    private String broker;

    @Value("${mqtt.clientId}")
    private String clientId;

    /**
     * Create MQTT client ONLY.
     * Do NOT connect here.
     * Connection should be handled in MqttService.
     */
    @Bean
    public MqttClient mqttClient() throws Exception {
        return new MqttClient(broker, clientId);
    }
}