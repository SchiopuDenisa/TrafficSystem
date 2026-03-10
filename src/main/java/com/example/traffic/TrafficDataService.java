package com.example.traffic;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class TrafficDataService {
    @Autowired
    private RoutingService routingService;

    @KafkaListener(topics = "traffic-updates", groupId = "traffic-group")
    public void listen(TrafficEvent event) {
        System.out.println("✅ Monitor: Received update for Edge " + event.getEdgeId());
        routingService.applyJam(event.getEdgeId(), event.getSpeedFactor());
    }
}