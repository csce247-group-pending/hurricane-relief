package com.pending.hurricanerelief;

import com.pending.model.data.serializables.Location;
import com.pending.controllers.MapController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class MapApp extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                MapApp.class.getResource("map/map_view.fxml"));

        Parent root = loader.load();
        MapController controller = loader.getController();

        Location userAddress = new Location(
                "SC",
                "Charleston",
                "1 Vendue Range",
                "29401");

        Location[] addresses = {
                new Location(
                        "SC",
                        "Charleston",
                        "1 Vendue Range",
                        "29401"),

                new Location(
                        "SC",
                        "North Charleston",
                        "2950 Carner Avenue",
                        "29405"),

                new Location(
                        "SC",
                        "North Charleston",
                        "3841 Leeds Avenue",
                        "29405"),

                new Location(
                        "SC",
                        "North Charleston",
                        "3625 Ashley Phosphate Road",
                        "29418")
        };

        Scene scene = new Scene(root, 380, 800);

        stage.setScene(scene);
        stage.show();

        // controller.showAddressOnMap(userAddress);
        // controller.showAddressesOnMap(addresses);

        // controller.showRouteOnMap(userAddress, addresses[1]);
        controller.showSheltersAndUserOnMap(userAddress, false, addresses);
        // controller.showSheltersOnMap();

    }

    public static void main(String[] args) {
        launch();
    }
}