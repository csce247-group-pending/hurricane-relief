package com.pending.controllers;

import java.util.ArrayList;
import com.pending.location.*;
import com.pending.model.Application;
import com.pending.model.data.serializables.Location;

import javafx.animation.PauseTransition;
import javafx.concurrent.Task;
import javafx.concurrent.Worker;
import javafx.fxml.FXML;
import javafx.scene.web.WebView;
import javafx.util.Duration;

/**
 * Loads map data and displays locations and routes in the embedded map view.
 */
public class MapController {

    @FXML
    private WebView webView;
    private MapLocation[] locationsToShow;
    private String[] markerTypesToShow;
    private ArrayList<Coordinates> routePointsToShow;
    private Application application;

    @FXML
    private void initialize() {
        application = Application.getInstance();
        webView.getEngine().getLoadWorker().stateProperty().addListener(
                (observable, oldState, newState) -> {
                    if (newState == Worker.State.SUCCEEDED) {
                        PauseTransition pause =
                                new PauseTransition(Duration.millis(250));

                        pause.setOnFinished(event -> {
                            showLocationsOnMap();
                            drawRouteOnMap();
                        });

                        pause.play();
                    }
                }
        );
    }

    /**
     * Shows a single address on the map
     * @param address The address to show
     */
    public void showAddressOnMap(Location address) {
        showAddressesOnMap(new Location[]{address});
    }

    /**
     * Shows an array of addresses as points on a map
     * @param addresses The array of addresses to show
     */
    public void showAddressesOnMap(Location[] addresses) {
        if (addresses == null || addresses.length == 0) {
            throw new IllegalArgumentException(
                    "You must provide at least one address."
            );
        }

        Task<MapLocation[]> task = new Task<>() {
            @Override
            protected MapLocation[] call() throws Exception {
                MapLocation[] locations = new MapLocation[addresses.length];

                for (int i = 0; i < addresses.length; i++) {
                    Coordinates coordinates = MapTools.getInstance()
                            .getCoordinates(addresses[i]);

                    locations[i] = new MapLocation(
                            addresses[i],
                            coordinates
                    );
                }

                return locations;
            }
        };

        task.setOnSucceeded(event -> {
            locationsToShow = task.getValue();
            loadMapPage();
        });

        task.setOnFailed(event -> {
            task.getException().printStackTrace();
        });

        Thread backgroundThread = new Thread(task);
        backgroundThread.setDaemon(true);
        backgroundThread.start();
    }

    /**
     * Shows all shelters on the map (red pins)
     */
    public void showSheltersOnMap() {
        ArrayList<Location> addresses = application.getShelterLocations();

        if (addresses == null || addresses.isEmpty()) {
            throw new IllegalArgumentException(
                    "You must provide at least one address."
            );
        }

        markerTypesToShow = null;
        routePointsToShow = null;
        showAddressesOnMap(addresses.toArray(new Location[0]));
    }

    /**
     * Shows all shelters plus the current user's location on the map
     */
    public void showSheltersOnMapWithCurrLocation() {
        ArrayList<Location> addresses = application.getShelterLocations();
        Location userAddress = application.getUserLocation();

        if (addresses == null || addresses.isEmpty()) {
            throw new IllegalArgumentException(
                    "You must provide at least one address."
            );
        }

        if (userAddress == null) {
            showSheltersOnMap();
            return;
        }

        // Replace with your Application facade's volunteer check if named differently
        boolean isVolunteer = application.isVolunteer();

        routePointsToShow = null;
        showSheltersAndUserOnMap(
                userAddress,
                isVolunteer,
                addresses.toArray(new Location[0])
        );
    }

    public void showSheltersAndUserOnMap(Location userAddress, boolean isVolunteer, Location[] shelterAddresses) {
        int shelterCount = (shelterAddresses == null) ? 0 : shelterAddresses.length;
        Location[] allAddresses = new Location[shelterCount + 1];
        String[] types = new String[shelterCount + 1];

        allAddresses[0] = userAddress;
        types[0] = isVolunteer ? "VOLUNTEER" : "USER";

        for (int i = 0; i < shelterCount; i++) {
            allAddresses[i + 1] = shelterAddresses[i];
            types[i + 1] = "SHELTER";
        }

        markerTypesToShow = types;
        showAddressesOnMap(allAddresses);
    }

    private void loadMapPage() {
        String mapPage = MapController.class
                .getResource("/com/pending/hurricanerelief/map/map.html")
                .toExternalForm();

        webView.getEngine().load(mapPage);
    }

    private void showLocationsOnMap() {
        if (locationsToShow == null) {
            return;
        }

        StringBuilder javascript = new StringBuilder(
                "window.showLocations(["
        );

        for (int i = 0; i < locationsToShow.length; i++) {
            MapLocation location = locationsToShow[i];

            double latitude = location.getCoordinates().getLatitude();
            double longitude = location.getCoordinates().getLongitude();
            String address = location.getLocation().toString();
            String type = (markerTypesToShow != null && i < markerTypesToShow.length)
                    ? markerTypesToShow[i]
                    : "SHELTER";

            javascript.append("{")
                    .append("latitude: ")
                    .append(latitude)
                    .append(", longitude: ")
                    .append(longitude)
                    .append(", address: ")
                    .append(makeJavaScriptString(address))
                    .append(", type: ")
                    .append(makeJavaScriptString(type))
                    .append("}");

            if (i < locationsToShow.length - 1) {
                javascript.append(",");
            }
        }

        javascript.append("]);");

        webView.getEngine().executeScript(javascript.toString());
    }

    private String makeJavaScriptString(String text) {
        return "'" + text
                .replace("\\", "\\\\")
                .replace("'", "\\'")
                + "'";
    }

    /**
     * Shows a route line on map from one address to another
     * @param startingAddress The address the route starts from
     * @param endingAddress The address the route ends on
     */
    public void showRouteOnMap(Location startingAddress, Location endingAddress) {
        Task<DrivingRoute> task = new Task<>() {
            @Override
            protected DrivingRoute call() throws Exception {
                return MapTools.getInstance()
                        .getDrivingRoute(startingAddress, endingAddress);
            }
        };

        task.setOnSucceeded(event -> {
            DrivingRoute route = task.getValue();

            locationsToShow = new MapLocation[]{
                    route.getStartingLocation(),
                    route.getEndingLocation()
            };

            markerTypesToShow = new String[]{
                    application.isVolunteer() ? "VOLUNTEER" : "USER",
                    "SHELTER"
            };

            routePointsToShow = route.getRoutePoints();

            loadMapPage();
        });

        task.setOnFailed(event -> {
            task.getException().printStackTrace();
        });

        Thread backgroundThread = new Thread(task);
        backgroundThread.setDaemon(true);
        backgroundThread.start();
    }

    private void drawRouteOnMap() {
        if (routePointsToShow == null) {
            return;
        }

        StringBuilder javascript = new StringBuilder(
                "window.showRoute(["
        );

        for (int i = 0; i < routePointsToShow.size(); i++) {
            Coordinates point = routePointsToShow.get(i);

            javascript.append("[")
                    .append(point.getLatitude())
                    .append(",")
                    .append(point.getLongitude())
                    .append("]");

            if (i < routePointsToShow.size() - 1) {
                javascript.append(",");
            }
        }

        javascript.append("]);");

        webView.getEngine().executeScript(javascript.toString());
    }
}