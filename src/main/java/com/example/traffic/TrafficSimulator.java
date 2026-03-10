package com.example.traffic;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@EnableScheduling
public class TrafficSimulator {
    @Autowired
    private KafkaTemplate<String, TrafficEvent> kafkaTemplate;
    @Autowired
    private RoutingService routingService; //we ask this for real map IDs

    @Scheduled(fixedRate = 5000) //every 5 seconds
    public void generateTraffic() {
        //get edge ID from the map
        int roadId = routingService.getRandomRealEdgeId();
        if (roadId == 0) return; //map not loaded
        //simulate a Traffic Jam (0.1 speed factor)
        double speedFactor = 0.1;

        TrafficEvent event = new TrafficEvent(roadId, speedFactor);
        System.out.println("⚠️ Simulator: Created JAM on Real Road Edge ID: " + roadId);
        kafkaTemplate.send("traffic-updates", String.valueOf(roadId), event);
    }
}