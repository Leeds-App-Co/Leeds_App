const map = new maplibregl.Map({
  container: "map",
  style: "https://tiles.openfreemap.org/styles/liberty",
  center: [-1.555, 53.807],
  zoom: 16.3,
  pitch: 60,
  bearing: -20,
});
map.addControl(new maplibregl.NavigationControl({ visualizePitch: true }));

const fromSelect = document.getElementById("from");
const toSelect = document.getElementById("to");
const result = document.getElementById("result");
let buildings = [];
let mapReady = false;

function findBuilding(code) {
  return buildings.find((b) => b.code === code);
}

function addOption(select, building) {
  const option = document.createElement("option");
  option.value = building.code;
  option.textContent = building.name;
  select.appendChild(option);
}

// The route line can only be added once the map style has loaded.
map.on("load", () => {
  map.addSource("route", {
    type: "geojson",
    data: { type: "Feature", geometry: { type: "LineString", coordinates: [] } },
  });
  map.addLayer({
    id: "route-line",
    type: "line",
    source: "route",
    layout: { "line-join": "round", "line-cap": "round" },
    paint: { "line-color": "#005b9f", "line-width": 6 },
  });
  mapReady = true;
});

async function loadBuildings() {
  const response = await fetch("/api/buildings");
  buildings = await response.json();

  buildings.forEach((b) => {
    addOption(fromSelect, b);
    addOption(toSelect, b);

    new maplibregl.Marker()
      .setLngLat([b.longitude, b.latitude])
      .setPopup(new maplibregl.Popup({ offset: 25 }).setText(b.name))
      .addTo(map);
  });

  // Start with two different buildings selected.
  if (buildings.length > 1) {
    toSelect.value = buildings[1].code;
  }
}

function showRoute(route, from, to) {
  map.getSource("route").setData({
    type: "Feature",
    geometry: route.geometry,
  });

  const coords = route.geometry.coordinates;
  const bounds = coords.reduce(
    (b, c) => b.extend(c),
    new maplibregl.LngLatBounds(coords[0], coords[0])
  );
  map.fitBounds(bounds, { padding: 80, duration: 1500 });

  const metres = Math.round(route.distance);
  const minutes = Math.max(1, Math.round(route.duration / 60));
  result.textContent =
    from.name + " to " + to.name + ": " + metres + " m, about " + minutes + " min walk";
}

async function findRoute() {
  const from = findBuilding(fromSelect.value);
  const to = findBuilding(toSelect.value);

  if (!from || !to) {
    result.textContent = "Buildings are still loading. Try again in a moment.";
    return;
  }
  if (from.code === to.code) {
    result.textContent = "Choose two different buildings.";
    return;
  }
  if (!mapReady) {
    result.textContent = "The map is still loading. Try again in a moment.";
    return;
  }

  result.textContent = "Finding route...";

  // The routing service wants longitude first in each pair.
  const url =
    "https://routing.openstreetmap.de/routed-foot/route/v1/foot/" +
    from.longitude + "," + from.latitude + ";" +
    to.longitude + "," + to.latitude +
    "?overview=full&geometries=geojson";

  try {
    const response = await fetch(url);
    const data = await response.json();
    if (data.code !== "Ok" || data.routes.length === 0) {
      result.textContent = "No walking route found between those buildings.";
      return;
    }
    showRoute(data.routes[0], from, to);
  } catch (err) {
    result.textContent = "Could not reach the routing service. Please try again.";
  }
}

document.getElementById("find").addEventListener("click", findRoute);
loadBuildings();
