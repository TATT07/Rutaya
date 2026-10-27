package com.practica.rutapaya.model

import androidx.compose.ui.graphics.Color

enum class RouteCategory(val displayName: String) {
    TODAS("Todas"),
    URBANA("Urbana"),
    EXPRESS("Express"),
    UNIVERSITARIA("Universitaria"),
    NOCTURNA("Nocturna")
}

data class BusStop(
    val id: String,
    val name: String,
    val streetName: String,
    val landmark: String = "",
    val latitude: Double,
    val longitude: Double,
    val isTerminal: Boolean = false
)

enum class ReportType(val title: String) {
    TRAFFIC("Trancón Pesado"),
    RAIN("Lluvia / Vía Mojada"),
    DETOUR("Desvío Vial"),
    FULL_BUS("Buseta Llena")
}

data class TransitReport(
    val id: String,
    val routeNumber: String,
    val type: ReportType,
    val location: String,
    val description: String,
    val timeAgo: String,
    val votes: Int = 1
)

data class StopAlarm(
    val routeId: String,
    val routeNumber: String,
    val stopId: String,
    val stopName: String,
    val targetLatitude: Double,
    val targetLongitude: Double
)

data class BusRoute(
    val id: String,
    val number: String, // e.g. "TP-01", "CC-12", "TQ-05", "TS-03"
    val companyName: String, // e.g. "Transpetrólea", "Cootranscall", "Cotranstequendama", "Trasan", "Cootragas"
    val name: String, // Popular name
    val windowSignBoard: List<String>, // windshield sign board labels e.g. ["VENTURA PLAZA", "EL MALECÓN", "SAN MATEO"]
    val busType: String, // e.g. "Busetón Urbano", "Microbús Colectivo"
    val colorHex: Long,
    val category: RouteCategory,
    val schedule: String,
    val frequency: String,
    val fare: String,
    val originTerminal: String,
    val destinationTerminal: String,
    val streetsUsed: List<String>,
    val stops: List<BusStop>,
    val polylinePoints: List<Pair<Double, Double>>, // Real Lat, Lng coordinates for polyline path
    val keyLandmarks: List<String>,
    val description: String,
    val farePrice: Int = 3000,
    val firstBusTime: String = "05:15 AM",
    val lastBusTime: String = "08:45 PM"
) {
    val color: Color
        get() = Color(colorHex)

    val colorHexStr: String
        get() = String.format("#%06X", 0xFFFFFF and colorHex.toInt())

    val isCurrentlyInService: Boolean
        get() {
            val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
            return hour in 5..21
        }

    /**
     * Serializes this BusRoute into an official RFC 7946 GeoJSON FeatureCollection
     */
    fun toGeoJson(currentBusPos: Pair<Double, Double>? = null): String {
        val polyline = if (polylinePoints.isNotEmpty()) polylinePoints else stops.map { Pair(it.latitude, it.longitude) }
        val polylineCoords = polyline.joinToString(",") { "[${it.second}, ${it.first}]" }

        val stopFeatures = stops.mapIndexed { index, stop ->
            """
            {
              "type": "Feature",
              "geometry": {
                "type": "Point",
                "coordinates": [${stop.longitude}, ${stop.latitude}]
              },
              "properties": {
                "type": "bus_stop",
                "id": "${stop.id}",
                "sequence": ${index + 1},
                "name": "${stop.name.replace("\"", "\\\"")}",
                "street": "${stop.streetName.replace("\"", "\\\"")}",
                "landmark": "${stop.landmark.replace("\"", "\\\"")}",
                "isTerminal": ${stop.isTerminal},
                "color": "$colorHexStr"
              }
            }
            """.trimIndent()
        }.joinToString(",")

        val busFeature = if (currentBusPos != null) {
            """,
            {
              "type": "Feature",
              "geometry": {
                "type": "Point",
                "coordinates": [${currentBusPos.second}, ${currentBusPos.first}]
              },
              "properties": {
                "type": "live_bus",
                "routeNumber": "$number",
                "company": "${companyName.replace("\"", "\\\"")}",
                "routeName": "${name.replace("\"", "\\\"")}",
                "color": "$colorHexStr"
              }
            }
            """.trimIndent()
        } else ""

        return """
        {
          "type": "FeatureCollection",
          "properties": {
            "routeId": "$id",
            "routeNumber": "$number",
            "company": "${companyName.replace("\"", "\\\"")}",
            "name": "${name.replace("\"", "\\\"")}",
            "color": "$colorHexStr",
            "category": "${category.displayName}",
            "origin": "${originTerminal.replace("\"", "\\\"")}",
            "destination": "${destinationTerminal.replace("\"", "\\\"")}"
          },
          "features": [
            {
              "type": "Feature",
              "geometry": {
                "type": "LineString",
                "coordinates": [$polylineCoords]
              },
              "properties": {
                "type": "route_path",
                "routeNumber": "$number",
                "color": "$colorHexStr"
              }
            },
            $stopFeatures
            $busFeature
          ]
        }
        """.trimIndent()
    }
}
