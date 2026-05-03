package com.battery.passport.mqtt;

import com.battery.passport.domain.telemetry.TelemetryEvent;
import com.battery.passport.repository.BatteryPackRepository;
import com.battery.passport.service.TelemetryService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@ConditionalOnProperty(name = "mqtt.enabled", havingValue = "true", matchIfMissing = true)
public class MqttTelemetryHandler {

    private static final Logger log = LoggerFactory.getLogger(MqttTelemetryHandler.class);

    private final TelemetryService telemetryService;
    private final BatteryPackRepository batteryRepository;
    private final ObjectMapper objectMapper;

    public MqttTelemetryHandler(TelemetryService telemetryService,
                                BatteryPackRepository batteryRepository,
                                ObjectMapper objectMapper) {
        this.telemetryService = telemetryService;
        this.batteryRepository = batteryRepository;
        this.objectMapper = objectMapper;
    }

    @ServiceActivator(inputChannel = "mqttInputChannel")
    public void handleMessage(Message<?> message) {
        String topic = (String) message.getHeaders().get("mqtt_receivedTopic");
        String payload = message.getPayload().toString();

        log.debug("MQTT received: topic={}, payload={}", topic, payload);

        try {
            // 解析 topic: battery/{id}/telemetry
            String[] parts = topic.split("/");
            if (parts.length < 3 || !"battery".equals(parts[0]) || !"telemetry".equals(parts[2])) {
                log.warn("Unknown topic format: {}", topic);
                return;
            }

            Long batteryId = Long.parseLong(parts[1]);

            if (!batteryRepository.existsById(batteryId)) {
                log.warn("MQTT telemetry for unknown batteryId: {}", batteryId);
                return;
            }

            JsonNode json = objectMapper.readTree(payload);

            TelemetryEvent event = new TelemetryEvent();
            event.setBatteryId(batteryId);
            event.setBatteryCode(json.has("code") ? json.get("code").asText() : null);
            event.setVoltage(json.has("voltage") ? json.get("voltage").asDouble() : null);
            event.setTemperature(json.has("temperature") ? json.get("temperature").asDouble() : null);
            event.setCycleCount(json.has("cycleCount") ? json.get("cycleCount").asInt() : null);
            event.setAlarmCode(json.has("alarmCode") ? json.get("alarmCode").asText() : null);
            event.setRecordedAt(json.has("timestamp")
                    ? Instant.parse(json.get("timestamp").asText())
                    : Instant.now());

            telemetryService.ingest(event);
            log.debug("Telemetry ingested: batteryId={}, voltage={}, temp={}",
                    batteryId, event.getVoltage(), event.getTemperature());

        } catch (Exception e) {
            log.error("Failed to process MQTT message: {}", payload, e);
        }
    }
}
