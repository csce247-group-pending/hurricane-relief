var map = null;
var markers = [];
var routeLine = null;

function createMap() {
    if (map !== null) {
        return;
    }

    map = L.map("map").setView([32.7765, -79.9311], 11);

    L.tileLayer(
        "https://tile.openstreetmap.org/{z}/{x}/{y}.png",
        {
            maxZoom: 19,
            attribution: "&copy; OpenStreetMap contributors"
        }
    ).addTo(map);
}

function createColoredPin(color) {
    return L.divIcon({
        className: "",
        html: `<svg width="25" height="41" viewBox="0 0 25 41" xmlns="http://www.w3.org/2000/svg">
                 <path d="M12.5 0C5.6 0 0 5.6 0 12.5C0 21.9 12.5 41 12.5 41S25 21.9 25 12.5C25 5.6 19.4 0 12.5 0Z"
                       fill="${color}" stroke="#ffffff" stroke-width="2"/>
                 <circle cx="12.5" cy="12.5" r="4.5" fill="#ffffff"/>
               </svg>`,
        iconSize: [25, 41],
        iconAnchor: [12, 41],
        popupAnchor: [1, -34]
    });
}

function createMarker(location) {
    var position = [location.latitude, location.longitude];

    if (location.type === "USER") {
        return L.circleMarker(position, {
            radius: 9,
            fillColor: "#0b2d5b", // Navy
            color: "#ffffff",
            weight: 2,
            fillOpacity: 0.95
        });
    }

    if (location.type === "VOLUNTEER") {
        return L.circleMarker(position, {
            radius: 9,
            fillColor: "#2E7D32", // Green
            color: "#ffffff",
            weight: 2,
            fillOpacity: 0.95
        });
    }

    // Red pin for shelters 
    return L.marker(position, { icon: createColoredPin("#dc2626") });
}

window.showLocations = function(locations) {
    createMap();
    map.invalidateSize();

    markers.forEach(function(marker) {
        marker.remove();
    });

    markers = [];

    var bounds = L.latLngBounds();

    locations.forEach(function(location) {
        var position = [location.latitude, location.longitude];

        var marker = createMarker(location)
            .addTo(map)
            .bindPopup(location.address);

        markers.push(marker);
        bounds.extend(position);
    });

    if (locations.length === 1) {
        map.setView(
            [locations[0].latitude, locations[0].longitude],
            14
        );
    } else if (locations.length > 1) {
        map.fitBounds(bounds, { padding: [20, 20] });
    }
};

window.showRoute = function(routePoints) {
    if (routeLine !== null) {
        routeLine.remove();
    }

    routeLine = L.polyline(
        routePoints,
        {
            color: "blue",
            weight: 5
        }
    ).addTo(map);

    map.fitBounds(
        routeLine.getBounds(),
        { padding: [20, 20] }
    );
};