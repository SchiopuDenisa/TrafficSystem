package com.example.traffic;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController
public class TrafficController {
    @Autowired
    private RoutingService routingService;
    @GetMapping("/route")
    public Map<String, Object> getRoute(@RequestParam double fromLat, @RequestParam double fromLon,
                                        @RequestParam double toLat, @RequestParam double toLon) {
        return routingService.getRoute(fromLat, fromLon, toLat, toLon);
    }
}