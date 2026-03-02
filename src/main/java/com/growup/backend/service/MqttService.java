package com.growup.backend.service;

import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.eclipse.paho.client.mqttv3.IMqttToken;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class MqttService {

    private final MqttClient mqttClient;

    @Value("${mqtt.username:}")
    private String username;

    @Value("${mqtt.password:}")
    private String password;

    public MqttService(MqttClient mqttClient) {
        this.mqttClient = mqttClient;
    }

    /**
     * Ensures connection without crashing application.
     */
    private synchronized void ensureConnected() {

        if (mqttClient.isConnected()) {
            return;
        }

        try {
            MqttConnectOptions options = new MqttConnectOptions();
            options.setCleanSession(false);
            options.setAutomaticReconnect(true);

            if (username != null && !username.isEmpty()) {
                options.setUserName(username);
                options.setPassword(password.toCharArray());
            }

            mqttClient.connect(options);

            System.out.println("✅ MQTT Connected");

        } catch (Exception e) {
            System.out.println("⚠ MQTT Broker not available. Running in offline mode.");
        }
    }

    /**
     * Publish message safely.
     * If broker is offline, it will not crash.
     */
    public void publish(String topic, String payload) {

        try {
            ensureConnected();

            if (!mqttClient.isConnected()) {
                System.out.println("⚠ Skipping publish (broker offline): " + topic);
                return;
            }

            MqttMessage message = new MqttMessage(payload.getBytes());
            message.setQos(1);
            message.setRetained(true); // IoT state persistence

            mqttClient.publish(topic, message);

        } catch (Exception e) {
            System.out.println("❌ Failed to publish to topic: " + topic);
        }
    }
}