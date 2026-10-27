package com.practica.rutapaya.data

import com.practica.rutapaya.model.BusRoute
import com.practica.rutapaya.model.BusStop
import com.practica.rutapaya.model.RouteCategory

object SampleData {

    val routes = listOf(
        BusRoute(
            id = "R_TRANSPETROLEA_AV0",
            number = "TP-01",
            companyName = "Transpetrólea",
            name = "Ruta Av. Cero - Ventura Plaza - Malecón - San Mateo",
            windowSignBoard = listOf("VENTURA PLAZA", "EL MALECÓN", "SAN MATEO"),
            busType = "Busetón Urbano (Gris y Rojo)",
            colorHex = 0xFFE53935, // Neon Red
            category = RouteCategory.URBANA,
            schedule = "Lun a Sáb: 05:00 - 22:30 | Dom/Fest: 06:00 - 21:00",
            frequency = "Cada 5 - 7 min",
            fare = "$2.800 COP",
            originTerminal = "Centro (Parque Santander)",
            destinationTerminal = "Redoma de San Mateo",
            streetsUsed = listOf(
                "Avenida Cero",
                "Diagonal Santander",
                "Avenida Los Libertadores (El Malecón)",
                "Calle 10",
                "Avenida 1"
            ),
            stops = listOf(
                BusStop("S101_1", "Parque Santander (Centro)", "Calle 10 con Cra 5", "Frente a la Alcaldía de Cúcuta", 7.8888, -72.5028, true),
                BusStop("S101_2", "Calle 10 con Av. 1", "Calle 10", "Sector Comercial Centro", 7.8888, -72.4995),
                BusStop("S101_3", "Av. Cero con Calle 11", "Avenida Cero", "Entrada Principal Ventura Plaza", 7.8912, -72.4985),
                BusStop("S101_4", "Diagonal Santander", "Diagonal Santander", "Intersección Av. 1 / Ventura", 7.8910, -72.4945),
                BusStop("S101_5", "El Malecón / Unicentro", "Avenida Los Libertadores", "Frente al Malecón de Cúcuta", 7.8985, -72.4865),
                BusStop("S101_6", "Redoma de San Mateo", "Autopista a San Antonio", "Control Terminal San Mateo", 7.9050, -72.4810, true)
            ),
            polylinePoints = listOf(
                // 1. Calle 10 en línea recta hacia el oriente
                Pair(7.8888, -72.5028), // Parque Santander
                Pair(7.8888, -72.5015), // Calle 10 con Cra 3
                Pair(7.8888, -72.5000), // Calle 10 con Cra 1
                Pair(7.8888, -72.4985), // Calle 10 con Av. Cero (Giro a la izquierda al norte)

                // 2. Avenida Cero en línea recta hacia el norte
                Pair(7.8900, -72.4985), // Av. Cero con Calle 11
                Pair(7.8912, -72.4985), // Av. Cero frente a Ventura Plaza
                Pair(7.8920, -72.4985), // Av. Cero con Diagonal Santander (Giro a la derecha)

                // 3. Diagonal Santander hacia El Malecón (Sigue la avenida ancha)
                Pair(7.8915, -72.4965), // Diagonal Santander
                Pair(7.8910, -72.4945), // Diagonal Santander con Av. 1
                Pair(7.8902, -72.4920), // Diagonal Santander
                Pair(7.8895, -72.4895), // Empalme con El Malecón (Giro al norte)

                // 4. Avenida Los Libertadores (El Malecón) bordeando el río
                Pair(7.8920, -72.4880), // El Malecón
                Pair(7.8950, -72.4870), // El Malecón frente a Colsag
                Pair(7.8985, -72.4865), // Frente a Unicentro Cúcuta
                Pair(7.9015, -72.4845), // Autopista hacia San Mateo
                Pair(7.9050, -72.4810)  // Redoma de San Mateo
            ),
            keyLandmarks = listOf(
                "Parque Santander",
                "Centro Comercial Ventura Plaza",
                "Diagonal Santander",
                "El Malecón de Cúcuta",
                "Unicentro Cúcuta",
                "Redoma de San Mateo"
            ),
            description = "Ruta tradicional de la empresa Transpetrólea. Transita por la Calle 10, Avenida Cero, Diagonal Santander y El Malecón hacia San Mateo."
        ),
        BusRoute(
            id = "R_COOTRANSCALL_ATALAYA",
            number = "CC-12",
            companyName = "Cootranscall",
            name = "Ruta Atalaya - Av. Sevilla - Terminal - Centro",
            windowSignBoard = listOf("ATALAYA", "TERMINAL", "CENTRO"),
            busType = "Bus Urbano (Verde y Blanco)",
            colorHex = 0xFF1E88E5, // Electric Blue
            category = RouteCategory.URBANA,
            schedule = "Lun a Sáb: 05:30 - 22:00 | Dom/Fest: 06:30 - 20:30",
            frequency = "Cada 6 - 8 min",
            fare = "$2.800 COP",
            originTerminal = "Ciudad Atalaya (Control Comuneros)",
            destinationTerminal = "Centro (Parque Colón)",
            streetsUsed = listOf(
                "Avenida Kennedy",
                "Autopista Atalaya",
                "Avenida Sevilla",
                "Diagonal Santander",
                "Avenida 6"
            ),
            stops = listOf(
                BusStop("S102_1", "Control Comuneros", "Ciudad Atalaya", "Entrada a Comuneros", 7.9120, -72.5350, true),
                BusStop("S102_2", "Redoma de Claret", "Avenida Kennedy", "Sector Atalaya", 7.9050, -72.5220),
                BusStop("S102_3", "Terminal de Transportes", "Avenida Sevilla", "Entrada Pasajeros Terminal", 7.8980, -72.5080),
                BusStop("S102_4", "Diagonal Santander Cl. 8", "Diagonal Santander", "Zona Comercial", 7.8935, -72.5045),
                BusStop("S102_5", "Parque Colón", "Avenida 6 con Calle 12", "Centro de Cúcuta", 7.8870, -72.4990, true)
            ),
            polylinePoints = listOf(
                Pair(7.9120, -72.5350), // Control Comuneros
                Pair(7.9100, -72.5300), // Av. Kennedy
                Pair(7.9080, -72.5260), // Av. Kennedy
                Pair(7.9050, -72.5220), // Redoma de Claret
                Pair(7.9025, -72.5160), // Autopista Atalaya
                Pair(7.8995, -72.5100), // Autopista Atalaya hacia Sevilla
                Pair(7.8980, -72.5080), // Terminal de Transportes (Av. Sevilla)
                Pair(7.8955, -72.5065), // Av. Sevilla
                Pair(7.8935, -72.5045), // Diagonal Santander con Calle 8
                Pair(7.8915, -72.5020), // Diagonal Santander hacia Centro
                Pair(7.8895, -72.5005), // Conexión a Av. 6
                Pair(7.8870, -72.4990)  // Parque Colón (Centro)
            ),
            keyLandmarks = listOf(
                "Ciudad Atalaya",
                "Redoma de Claret",
                "Terminal de Transportes de Cúcuta",
                "Diagonal Santander",
                "Parque Colón"
            ),
            description = "Línea operada por Cootranscall conectando Atalaya y Terminal con el centro."
        ),
        BusRoute(
            id = "R_COTRANSTEQUENDAMA_UFPS",
            number = "TQ-05",
            companyName = "Cotranstequendama",
            name = "Ruta Universitaria UFPS - Hosp. Erasmo Meoz - Guaimaral - Unicentro",
            windowSignBoard = listOf("UFPS", "ERASMO MEOZ", "UNICENTRO"),
            busType = "Microbús Colectivo (Azul y Blanco)",
            colorHex = 0xFF00E676, // Cyber Emerald Green
            category = RouteCategory.UNIVERSITARIA,
            schedule = "Lun a Vie: 06:00 - 21:30 | Sábados: 06:30 - 14:00",
            frequency = "Cada 6 min (Horas Pico)",
            fare = "$2.600 COP",
            originTerminal = "Campus UFPS (Av. Gran Colombia)",
            destinationTerminal = "CC Unicentro / Pinar del Río",
            streetsUsed = listOf(
                "Avenida Gran Colombia",
                "Avenida Guaimaral",
                "Calle 8N",
                "Avenida Los Libertadores"
            ),
            stops = listOf(
                BusStop("S200_1", "Campus UFPS", "Avenida Gran Colombia", "Entrada Principal UFPS", 7.8950, -72.4880, true),
                BusStop("S200_2", "Hospital Erasmo Meoz", "Avenida Guaimaral", "Entrada Urgencias HUEM", 7.8980, -72.4935),
                BusStop("S200_3", "Guaimaral Calle 8N", "Calle 8N", "Sector Guaimaral", 7.9000, -72.4900),
                BusStop("S200_4", "CC Unicentro Cúcuta", "Avenida Los Libertadores", "Entrada Unicentro", 7.9010, -72.4860, true)
            ),
            polylinePoints = listOf(
                Pair(7.8950, -72.4880), // Campus UFPS
                Pair(7.8950, -72.4910), // Av. Gran Colombia hacia el oeste
                Pair(7.8950, -72.4935), // Giro a Av. Guaimaral
                Pair(7.8980, -72.4935), // Hospital Erasmo Meoz
                Pair(7.9000, -72.4935), // Av. Guaimaral con Calle 8N
                Pair(7.9000, -72.4900), // Calle 8N hacia El Malecón
                Pair(7.8995, -72.4865), // Empalme con Av. Los Libertadores
                Pair(7.9010, -72.4860)  // CC Unicentro
            ),
            keyLandmarks = listOf(
                "Universidad Francisco de Paula Santander (UFPS)",
                "Hospital Universitario Erasmo Meoz (HUEM)",
                "Avenida Gran Colombia",
                "Centro Comercial Unicentro"
            ),
            description = "Ruta universitaria conectando la UFPS, el Hospital Erasmo Meoz y Unicentro."
        ),
        BusRoute(
            id = "R_COOTRAGAS_AEROPUERTO",
            number = "CG-08",
            companyName = "Cootragas",
            name = "Ruta Express Aeropuerto Camilo Daza - Av. Guaimaral - Centro",
            windowSignBoard = listOf("AEROPUERTO", "GUAIMARAL", "CENTRO"),
            busType = "Busetón Colectivo (Naranja y Blanco)",
            colorHex = 0xFFFF9100, // Neon Orange
            category = RouteCategory.EXPRESS,
            schedule = "Lunes a Domingo: 04:30 - 21:00",
            frequency = "Cada 10 min",
            fare = "$3.200 COP",
            originTerminal = "Aeropuerto Internacional Camilo Daza",
            destinationTerminal = "Centro Cúcuta (Parque Santander)",
            streetsUsed = listOf(
                "Avenida Camilo Daza",
                "Avenida Sevilla",
                "Avenida Cero",
                "Calle 10"
            ),
            stops = listOf(
                BusStop("S300_1", "Aeropuerto Camilo Daza", "Avenida Camilo Daza", "Terminal de Pasajeros Aeropuerto", 7.9270, -72.5110, true),
                BusStop("S300_2", "Redoma del Salado", "Avenida Sevilla", "Zona Norte", 7.9150, -72.5050),
                BusStop("S300_3", "Av. Cero Norte", "Avenida Cero", "Zona Comercial Norte", 7.9010, -72.4985),
                BusStop("S300_4", "Centro Parque Santander", "Calle 10", "Centro Comercial e Histórico", 7.8888, -72.5028, true)
            ),
            polylinePoints = listOf(
                Pair(7.9270, -72.5110), // Aeropuerto Camilo Daza
                Pair(7.9200, -72.5080), // Av. Camilo Daza
                Pair(7.9150, -72.5050), // Redoma del Salado
                Pair(7.9080, -72.5010), // Av. Sevilla
                Pair(7.9010, -72.4985), // Av. Cero Norte
                Pair(7.8950, -72.4985), // Av. Cero
                Pair(7.8920, -72.4985), // Av. Cero frente a Ventura Plaza
                Pair(7.8888, -72.4985), // Av. Cero con Calle 10 (Giro al oeste)
                Pair(7.8888, -72.5010), // Calle 10
                Pair(7.8888, -72.5028)  // Parque Santander (Centro)
            ),
            keyLandmarks = listOf(
                "Aeropuerto Camilo Daza",
                "Redoma del Salado",
                "Avenida Cero",
                "Parque Santander"
            ),
            description = "Servicio expreso desde el Aeropuerto Camilo Daza hasta el centro."
        ),
        BusRoute(
            id = "R_TRASAN_PRADOS",
            number = "TS-03",
            companyName = "Trasan",
            name = "Ruta Prados del Este - Av. Demetrio Mendoza - Centro",
            windowSignBoard = listOf("PRADOS DEL ESTE", "DEMETRIO MENDOZA", "CENTRO"),
            busType = "Bus Urbano (Verde y Rojo)",
            colorHex = 0xFFD500F9, // Cyber Magenta
            category = RouteCategory.URBANA,
            schedule = "Lun a Sáb: 05:15 - 21:45 | Dom/Fest: 06:00 - 20:00",
            frequency = "Cada 8 min",
            fare = "$2.800 COP",
            originTerminal = "Prados del Este (BOCONO)",
            destinationTerminal = "Centro (Avenida 5 con Calle 10)",
            streetsUsed = listOf(
                "Avenida Demetrio Mendoza",
                "Avenida Los Libertadores",
                "Diagonal Santander",
                "Calle 10"
            ),
            stops = listOf(
                BusStop("S400_1", "Control Prados del Este", "Prados del Este", "Entrada Principal", 7.8800, -72.4750, true),
                BusStop("S400_2", "Redoma de San Mateo", "Avenida Demetrio Mendoza", "Intersección Boconó", 7.8900, -72.4820),
                BusStop("S400_3", "Diagonal Santander", "Diagonal Santander", "Cerca a Ventura Plaza", 7.8915, -72.4965),
                BusStop("S400_4", "Centro Parque Santander", "Calle 10 con Cra 5", "Parque Santander Centro", 7.8888, -72.5028, true)
            ),
            polylinePoints = listOf(
                Pair(7.8800, -72.4750), // Control Prados del Este (Boconó)
                Pair(7.8850, -72.4790), // Av. Demetrio Mendoza
                Pair(7.8900, -72.4820), // Redoma de San Mateo
                Pair(7.8880, -72.4870), // Vía Puente San Rafael hacia El Malecón
                Pair(7.8895, -72.4895), // Glorieta Malecón con Diagonal Santander
                Pair(7.8910, -72.4945), // Diagonal Santander
                Pair(7.8920, -72.4985), // Diagonal Santander con Av. Cero (Giro al sur)
                Pair(7.8900, -72.4985), // Av. Cero
                Pair(7.8888, -72.4985), // Av. Cero con Calle 10 (Giro al oeste)
                Pair(7.8888, -72.5028)  // Parque Santander (Calle 10 con Cra 5)
            ),
            keyLandmarks = listOf(
                "Prados del Este",
                "Redoma San Mateo",
                "Avenida Demetrio Mendoza",
                "Centro de Cúcuta"
            ),
            description = "Ruta operada por Trasan para la zona oriental de la ciudad por la Avenida Demetrio Mendoza."
        )
    )

    fun searchRoutes(query: String): List<BusRoute> {
        if (query.isBlank()) return routes
        val q = query.trim().lowercase()
        return routes.filter { route ->
            route.number.lowercase().contains(q) ||
                    route.companyName.lowercase().contains(q) ||
                    route.name.lowercase().contains(q) ||
                    route.windowSignBoard.any { it.lowercase().contains(q) } ||
                    route.streetsUsed.any { it.lowercase().contains(q) } ||
                    route.stops.any { it.name.lowercase().contains(q) || it.streetName.lowercase().contains(q) } ||
                    route.keyLandmarks.any { it.lowercase().contains(q) }
        }
    }

    fun findRoutesByStreets(originStreet: String, destStreet: String): List<BusRoute> {
        val o = originStreet.trim().lowercase()
        val d = destStreet.trim().lowercase()

        return routes.filter { route ->
            val passesOrigin = o.isEmpty() || route.streetsUsed.any { it.lowercase().contains(o) } ||
                    route.stops.any { it.streetName.lowercase().contains(o) || it.name.lowercase().contains(o) }
            val passesDest = d.isEmpty() || route.streetsUsed.any { it.lowercase().contains(d) } ||
                    route.stops.any { it.streetName.lowercase().contains(d) || it.name.lowercase().contains(d) }
            passesOrigin && passesDest
        }
    }

    val initialCommunityReports = listOf(
        com.practica.rutapaya.model.TransitReport(
            id = "REP_1",
            routeNumber = "TP-01",
            type = com.practica.rutapaya.model.ReportType.TRAFFIC,
            location = "Redoma de San Mateo",
            description = "Trancón vehicular moderado en hora pico hacia Los Patios.",
            timeAgo = "Hace 10 min",
            votes = 8
        ),
        com.practica.rutapaya.model.TransitReport(
            id = "REP_2",
            routeNumber = "CC-12",
            type = com.practica.rutapaya.model.ReportType.DETOUR,
            location = "Avenida Sevilla / Terminal",
            description = "Obras de bacheo en carril derecho. Tomar precaución.",
            timeAgo = "Hace 25 min",
            votes = 14
        ),
        com.practica.rutapaya.model.TransitReport(
            id = "REP_3",
            routeNumber = "TQ-05",
            type = com.practica.rutapaya.model.ReportType.FULL_BUS,
            location = "Frente a UFPS (Av. Gran Colombia)",
            description = "Busetones con alta ocupación por salida de clases.",
            timeAgo = "Hace 35 min",
            votes = 19
        )
    )
}
