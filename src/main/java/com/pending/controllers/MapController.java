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

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.StackPane;

/**
 * Loads map data and displays locations and routes in the embedded map view.
 */
public class MapController {

    @FXML
    private WebView webView;

    @FXML
    private StackPane mapRoot;

    @FXML
    private Button btnExpand;

    private StackPane fullScreenOverlay;

    private MapLocation[] locationsToShow;
    private String[] markerTypesToShow;
    private ArrayList<Coordinates> routePointsToShow;
    private Application application;
    private boolean isFullScreen = false;

    /**
     * Initializes this component after its FXML fields have been injected.
     */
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
            /**
             * Computes the background result for this asynchronous task.
             */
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

    /**
     * Displays shelters and user on map.
     */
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

    /**
     * Loads map page.
     */
    private void loadMapPage() {
        String mapPage = MapController.class
                .getResource("/com/pending/hurricanerelief/map/map.html")
                .toExternalForm();

        webView.getEngine().load(mapPage);
    }

    /**
     * Displays locations on map.
     */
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

    /**
     * Performs the make java script string operation for this component.
     */
    private String makeJavaScriptString(String text) {
        return "'" + text
                .replace("\\", "\\\\")
                .replace("'", "\\'")
                + "'";
    }

    /**
     * Displays route on map.
     */
    public void showRouteOnMap(Location startingAddress, Location endingAddress) {
        showRouteOnMap(startingAddress, endingAddress, "SHELTER");
    }

    /**
     * Displays route on map.
     */
    public void showRouteOnMap(Location startingAddress, Location endingAddress, String endMarkerType) {
        Task<DrivingRoute> task = new Task<>() {
            /**
             * Computes the background result for this asynchronous task.
             */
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
                    endMarkerType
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

    /**
     * Performs the draw route on map operation for this component.
     */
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

    /**
     * Toggles full screen.
     */
    @FXML
    private void toggleFullScreen() {
        if (webView.getScene() == null
                || !(webView.getScene().getRoot() instanceof AnchorPane rootPane)) {
            return;
        }

        if (!isFullScreen) {
            mapRoot.getChildren().remove(webView);

            fullScreenOverlay = new StackPane();
            fullScreenOverlay.setStyle("-fx-background-color: white;");

            Button closeBtn = new Button("✕");
            closeBtn.setStyle(
                    "-fx-background-color: #0B2D5B; -fx-text-fill: white; "
                    + "-fx-font-weight: bold; -fx-font-size: 14px; "
                    + "-fx-background-radius: 8; -fx-cursor: hand; "
                    + "-fx-padding: 6 10 6 10;"
            );
            closeBtn.setOnAction(e -> toggleFullScreen());
            StackPane.setAlignment(closeBtn, Pos.TOP_RIGHT);
            StackPane.setMargin(closeBtn, new Insets(15.0, 15.0, 0, 0));

            fullScreenOverlay.getChildren().addAll(webView, closeBtn);

            AnchorPane.setTopAnchor(fullScreenOverlay, 0.0);
            AnchorPane.setBottomAnchor(fullScreenOverlay, 0.0);
            AnchorPane.setLeftAnchor(fullScreenOverlay, 0.0);
            AnchorPane.setRightAnchor(fullScreenOverlay, 0.0);

            rootPane.getChildren().add(fullScreenOverlay);
            isFullScreen = true;
        } else {
            if (fullScreenOverlay != null) {
                fullScreenOverlay.getChildren().remove(webView);
                rootPane.getChildren().remove(fullScreenOverlay);
                fullScreenOverlay = null;
            }

            mapRoot.getChildren().add(0, webView);
            isFullScreen = false;
        }

        notifyMapResized();
    }

    /**
     * Performs the notify map resized operation for this component.
     */
    private void notifyMapResized() {
        PauseTransition pause = new PauseTransition(Duration.millis(100));
        pause.setOnFinished(event -> webView.getEngine().executeScript(
                "window.dispatchEvent(new Event('resize'));"
        ));
        pause.play();
    }
}
