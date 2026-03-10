package com.example.traffic;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.graphhopper.GHRequest;
import com.graphhopper.GHResponse;
import com.graphhopper.GraphHopper;
import com.graphhopper.config.Profile;
import com.graphhopper.jackson.Jackson;
import com.graphhopper.routing.ev.DecimalEncodedValue;
import com.graphhopper.util.CustomModel;
import com.graphhopper.util.EdgeIteratorState;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.Locale;
import java.util.Random;
import java.util.stream.Stream;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.graphhopper.ResponsePath;

@Service
public class RoutingService {

    private GraphHopper hopper;
    private DecimalEncodedValue avgSpeedEnc;

    @PostConstruct
    public void init() {
        deleteFolder("target/routing-graph-cache");
        System.out.println("🗺️ Loading Map... this may take a moment.");

        hopper = new GraphHopper();
        hopper.setOSMFile("map-data.osm.pbf");
        hopper.setGraphHopperLocation("target/routing-graph-cache");
        hopper.setEncodedValuesString("car_access, car_average_speed");

        try {
            String carJson = "{ \"speed\": [ { \"if\": \"true\", \"limit_to\": \"car_average_speed\" } ] }";
            ObjectMapper mapper = Jackson.newObjectMapper();
            CustomModel carModel = mapper.readValue(carJson, CustomModel.class);
            hopper.setProfiles(new Profile("car").setCustomModel(carModel));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        hopper.importOrLoad();
        avgSpeedEnc = hopper.getEncodingManager().getDecimalEncodedValue("car_average_speed");
        System.out.println("🗺️ Map Loaded Successfully!");
    }

    public Map<String, Object> getRoute(double fromLat, double fromLon, double toLat, double toLon) {
        GHRequest req = new GHRequest(fromLat, fromLon, toLat, toLon).setProfile("car");
        req.setLocale(Locale.US);

        // --- TRAFFIC LOGIC ---
        GHResponse rsp = hopper.route(req);//starts the algorithm A*
        Map<String, Object> result = new HashMap<>();
        if (rsp.hasErrors()) {
            result.put("error", rsp.getErrors().toString());
            return result;
        }
        ResponsePath path = rsp.getBest();
        //basic info
        result.put("distance", path.getDistance());
        result.put("time", path.getTime() / 1000);

        //coordinates for the Map
        List<List<Double>> points = new ArrayList<>();
        path.getPoints().forEach(p -> points.add(Arrays.asList(p.lat, p.lon)));
        result.put("points", points);

        return result;
    }

    // --- DIRECT GRAPH UPDATE ---
    //this is called by the Kafka Listener
    public void applyJam(int edgeId, double speedFactor) {
        if (hopper == null) return;
        //get the edge from the graph
        try {
            EdgeIteratorState edge = hopper.getBaseGraph().getEdgeIteratorState(edgeId, Integer.MIN_VALUE);
            if (edge != null) {
                //get current speed
                double currentSpeed = edge.get(avgSpeedEnc);
                //calculate new speed
                double newSpeed = currentSpeed * speedFactor;
                //update the graph
                edge.set(avgSpeedEnc, newSpeed);
                System.out.println("🚦 Applied Jam to Edge " + edgeId + ": Speed dropped from " + (int)currentSpeed + " to " + (int)newSpeed + " km/h");
            }
        } catch (Exception e) {
            System.err.println("⚠️ Could not update edge " + edgeId + ": " + e.getMessage());
        }
    }

    public int getRandomRealEdgeId() {
        if (hopper == null || hopper.getBaseGraph() == null) return 0;
        return new Random().nextInt(hopper.getBaseGraph().getEdges());
    }

    private void deleteFolder(String folderPath) {
        try (Stream<Path> walk = Files.walk(Paths.get(folderPath))) {
            walk.sorted(Comparator.reverseOrder()).map(Path::toFile).forEach(File::delete);
        } catch (Exception e) {}
    }
}