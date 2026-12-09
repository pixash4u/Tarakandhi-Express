package com.example.data

import androidx.annotation.DrawableRes
import com.example.R

// ============================================================================
// TARAKANDHI EXPRESS — EDITABLE ADMIN DATA FILE
// Edit LOCATIONS, BUSES, OFFERS, and POPULAR_ROUTES below to update schedules,
// fares, boarding/dropping stops, and supervisor phone numbers.
// ============================================================================

enum class BusType {
    AC,
    NON_AC,
}

data class LocationItem(
    val id: String,
    val nameEn: String,
    val nameBn: String,
    val hubEn: String,
    val hubBn: String,
)

data class RouteStop(
    val nameEn: String,
    val nameBn: String,
    val time: String,
)

data class BusReview(
    val id: String,
    val busId: String,
    val author: String,
    val rating: Int,
    val comment: String,
    val dateLabel: String,
)

data class BusInfo(
    val id: String,
    val name: String,
    val nameBn: String,
    val coachCode: String,
    val fromId: String,
    val toId: String,
    val departureTime: String,
    val arrivalTime: String,
    val departureMinutes: Int, // minutes from midnight (0..1439) for sorting & time filters
    val durationMinutes: Int,
    val type: BusType,
    val fare: Int,
    val boardingPoints: List<RouteStop>,
    val droppingPoints: List<RouteStop>,
    val supervisorName: String,
    val supervisorNameBn: String,
    val supervisorPhone: String,
    val bookedSeats: List<String>, // 40 total seats: A1..J4
    val rating: Double,
    val reviewCount: Int,
    val defaultReviews: List<BusReview>,
) {
    val totalSeats: Int get() = 40
    val availableSeatsCount: Int get() = (totalSeats - bookedSeats.size).coerceAtLeast(0)
}

data class OfferBanner(
    val id: String,
    val badgeEn: String,
    val badgeBn: String,
    val titleEn: String,
    val titleBn: String,
    val subtitleEn: String,
    val subtitleBn: String,
    @DrawableRes val imageRes: Int,
)

data class PopularRoute(
    val fromId: String,
    val toId: String,
    val durationEn: String,
    val durationBn: String,
    val startingFare: Int,
    val busCount: Int,
)

object BusData {

    // 1. SUPPORTED CITIES / LOCATIONS
    val LOCATIONS: List<LocationItem> = listOf(
        LocationItem(
            id = "dhaka",
            nameEn = "Dhaka",
            nameBn = "ঢাকা",
            hubEn = "Mohakhali / Gabtoli",
            hubBn = "মহাখালী / গাবতলী",
        ),
        LocationItem(
            id = "tarakandi",
            nameEn = "Tarakandi",
            nameBn = "তারাকান্দি",
            hubEn = "Tarakandi Bus Stand",
            hubBn = "তারাকান্দি বাস স্ট্যান্ড",
        ),
        LocationItem(
            id = "jamalpur",
            nameEn = "Jamalpur",
            nameBn = "জামালপুর",
            hubEn = "Town Bypass Terminal",
            hubBn = "টাউন বাইপাস টার্মিনাল",
        ),
        LocationItem(
            id = "sarishabari",
            nameEn = "Sarishabari",
            nameBn = "সরিষাবাড়ী",
            hubEn = "Shimla Bazar Stand",
            hubBn = "শিমলা বাজার স্ট্যান্ড",
        ),
    )

    fun locationById(id: String): LocationItem =
        LOCATIONS.firstOrNull { it.id == id } ?: LOCATIONS.first()

    // 2. HOME CAROUSEL HIGHLIGHTS
    val OFFERS: List<OfferBanner> = listOf(
        OfferBanner(
            id = "offer_1",
            badgeEn = "ZERO FEE BOOKING",
            badgeBn = "কোনো চার্জ নেই",
            titleEn = "Direct Supervisor Call Booking",
            titleBn = "সরাসরি সুপারভাইজারকে কল করে বুকিং",
            subtitleEn = "No gateway charges or login — confirm your seat directly on call.",
            subtitleBn = "কোনো অতিরিক্ত চার্জ বা লগইন ছাড়াই সরাসরি ফোনে আসন নিশ্চিত করুন।",
            imageRes = R.drawable.img_offer_express,
        ),
        OfferBanner(
            id = "offer_2",
            badgeEn = "PREMIUM AC COACH",
            badgeBn = "প্রিমিয়াম এসি কোচ",
            titleEn = "Dhaka – Tarakandi Executive AC",
            titleBn = "ঢাকা – তারাকান্দি এক্সিকিউটিভ এসি",
            subtitleEn = "Spacious 2+2 reclining seats with punctual highway departures.",
            subtitleBn = "আরামদায়ক ২+২ রিক্লাইনিং সিট ও সময়মতো যাত্রা।",
            imageRes = R.drawable.img_offer_comfort,
        ),
        OfferBanner(
            id = "offer_3",
            badgeEn = "DAILY DEPARTURES",
            badgeBn = "প্রতিদিনের ট্রিপ",
            titleEn = "Morning, Afternoon & Night Coaches",
            titleBn = "সকাল, দুপুর ও রাতের নিয়মিত বাস",
            subtitleEn = "Reliable coaches connecting Dhaka, Tarakandi, Jamalpur & Sarishabari.",
            subtitleBn = "ঢাকা, তারাকান্দি, জামালপুর ও সরিষাবাড়ী রুটে নির্ভরযোগ্য সার্ভিস।",
            imageRes = R.drawable.img_offer_express,
        ),
    )

    // 3. POPULAR ROUTES QUICK CARDS
    val POPULAR_ROUTES: List<PopularRoute> = listOf(
        PopularRoute("dhaka", "tarakandi", "4h 30m", "৪ ঘ. ৩০ মি.", 550, 3),
        PopularRoute("tarakandi", "dhaka", "4h 30m", "৪ ঘ. ৩০ মি.", 550, 2),
        PopularRoute("dhaka", "jamalpur", "4h 15m", "৪ ঘ. ১৫ মি.", 520, 2),
        PopularRoute("dhaka", "sarishabari", "4h 45m", "৪ ঘ. ৪৫ মি.", 580, 2),
    )

    // 4. SAMPLE BUS FLEET (10 BUSES ACROSS ALL 6 ROUTE DIRECTIONS)
    val BUSES: List<BusInfo> = listOf(
        // --- Dhaka -> Tarakandi ---
        BusInfo(
            id = "te_101",
            name = "Tarakandhi Royal AC",
            nameBn = "তারাকান্দি রয়্যাল এসি",
            coachCode = "TE-101",
            fromId = "dhaka",
            toId = "tarakandi",
            departureTime = "07:00 AM",
            arrivalTime = "11:30 AM",
            departureMinutes = 7 * 60,
            durationMinutes = 270,
            type = BusType.AC,
            fare = 750,
            boardingPoints = listOf(
                RouteStop("Mohakhali Bus Terminal", "মহাখালী বাস টার্মিনাল", "07:00 AM"),
                RouteStop("Airport Counter", "বিমানবন্দর কাউন্টার", "07:25 AM"),
                RouteStop("Abdullahpur", "আবদুল্লাহপুর", "07:40 AM"),
                RouteStop("Gazipur Chowrasta", "গাজীপুর চৌরাস্তা", "08:05 AM"),
            ),
            droppingPoints = listOf(
                RouteStop("Bhuapur Link Road", "ভুয়াপুর লিংক রোড", "10:45 AM"),
                RouteStop("Jagannathganj Ghat", "জগন্নাথগঞ্জ ঘাট", "11:10 AM"),
                RouteStop("Tarakandi Bazar Stand", "তারাকান্দি বাজার স্ট্যান্ড", "11:30 AM"),
            ),
            supervisorName = "Md. Rafiqul Islam",
            supervisorNameBn = "মোঃ রফিকুল ইসলাম",
            supervisorPhone = "01700000001",
            bookedSeats = listOf("A1", "A2", "B3", "B4", "C1", "D2", "E3", "E4", "F1", "G2"),
            rating = 4.8,
            reviewCount = 142,
            defaultReviews = listOf(
                BusReview("r1", "te_101", "Tanvir Ahmed", 5, "Left Mohakhali right on time. Cooling was great and supervisor Rafiq bhai was very helpful.", "2 days ago"),
                BusReview("r2", "te_101", "Nusrat Jahan", 5, "Clean seats and smooth driving through Tangail highway.", "5 days ago"),
            ),
        ),
        BusInfo(
            id = "te_102",
            name = "Tarakandhi Suprovat Classic",
            nameBn = "তারাকান্দি সুপ্রভাত ক্লাসিক",
            coachCode = "TE-102",
            fromId = "dhaka",
            toId = "tarakandi",
            departureTime = "02:30 PM",
            arrivalTime = "07:15 PM",
            departureMinutes = 14 * 60 + 30,
            durationMinutes = 285,
            type = BusType.NON_AC,
            fare = 550,
            boardingPoints = listOf(
                RouteStop("Mohakhali Bus Terminal", "মহাখালী বাস টার্মিনাল", "02:30 PM"),
                RouteStop("Uttara Azampur", "উত্তরা আজমপুর", "03:00 PM"),
                RouteStop("Chandra Mor", "চন্দ্রা মোড়", "03:45 PM"),
            ),
            droppingPoints = listOf(
                RouteStop("Pingna Bazar", "পিংনা বাজার", "06:45 PM"),
                RouteStop("Tarakandi Fertilizer Gate", "তারাকান্দি সার কারখানা গেট", "07:05 PM"),
                RouteStop("Tarakandi Bus Stand", "তারাকান্দি বাস স্ট্যান্ড", "07:15 PM"),
            ),
            supervisorName = "Kamrul Hasan",
            supervisorNameBn = "কামরুল হাসান",
            supervisorPhone = "01700000002",
            bookedSeats = listOf("A3", "A4", "B1", "C2", "C3", "D4", "H1", "H2"),
            rating = 4.5,
            reviewCount = 96,
            defaultReviews = listOf(
                BusReview("r3", "te_102", "Sajjad Hossain", 4, "Good budget option for afternoon travel. Plenty of legroom.", "1 week ago"),
            ),
        ),
        BusInfo(
            id = "te_103",
            name = "Tarakandhi Night Star AC",
            nameBn = "তারাকান্দি নাইট স্টার এসি",
            coachCode = "TE-103",
            fromId = "dhaka",
            toId = "tarakandi",
            departureTime = "10:15 PM",
            arrivalTime = "02:45 AM",
            departureMinutes = 22 * 60 + 15,
            durationMinutes = 270,
            type = BusType.AC,
            fare = 780,
            boardingPoints = listOf(
                RouteStop("Mohakhali Counter", "মহাখালী কাউন্টার", "10:15 PM"),
                RouteStop("Banani", "বনানী", "10:25 PM"),
                RouteStop("Abdullahpur", "আবদুল্লাহপুর", "10:50 PM"),
            ),
            droppingPoints = listOf(
                RouteStop("Tarakandi Bazar", "তারাকান্দি বাজার", "02:35 AM"),
                RouteStop("Tarakandi Central Stand", "তারাকান্দি কেন্দ্রীয় স্ট্যান্ড", "02:45 AM"),
            ),
            supervisorName = "Shahin Alam",
            supervisorNameBn = "শাহীন আলম",
            supervisorPhone = "01700000003",
            bookedSeats = listOf("A1", "B2", "C1", "C2", "D1", "D2", "E1", "F3", "F4", "G1", "G2", "I3"),
            rating = 4.9,
            reviewCount = 74,
            defaultReviews = listOf(
                BusReview("r4", "te_103", "Mehedi Hasan", 5, "Best night coach to Tarakandi. Quiet cabin and polite staff.", "3 days ago"),
            ),
        ),

        // --- Tarakandi -> Dhaka ---
        BusInfo(
            id = "te_104",
            name = "Tarakandhi Morning Express AC",
            nameBn = "তারাকান্দি মর্নিং এক্সপ্রেস এসি",
            coachCode = "TE-104",
            fromId = "tarakandi",
            toId = "dhaka",
            departureTime = "06:30 AM",
            arrivalTime = "11:00 AM",
            departureMinutes = 6 * 60 + 30,
            durationMinutes = 270,
            type = BusType.AC,
            fare = 750,
            boardingPoints = listOf(
                RouteStop("Tarakandi Bus Stand", "তারাকান্দি বাস স্ট্যান্ড", "06:30 AM"),
                RouteStop("Tarakandi Fertilizer Gate", "সার কারখানা গেট", "06:40 AM"),
                RouteStop("Pingna Bazar", "পিংনা বাজার", "07:00 AM"),
            ),
            droppingPoints = listOf(
                RouteStop("Abdullahpur", "আবদুল্লাহপুর", "10:20 AM"),
                RouteStop("Airport", "বিমানবন্দর", "10:35 AM"),
                RouteStop("Mohakhali Terminal", "মহাখালী টার্মিনাল", "11:00 AM"),
            ),
            supervisorName = "Anisur Rahman",
            supervisorNameBn = "আনিসুর রহমান",
            supervisorPhone = "01700000004",
            bookedSeats = listOf("A1", "A4", "B2", "B3", "C4", "D1", "E2", "F2", "H3", "H4"),
            rating = 4.7,
            reviewCount = 118,
            defaultReviews = listOf(
                BusReview("r5", "te_104", "Farhana Akter", 5, "Reached Mohakhali before 11 AM. Very reliable morning service.", "4 days ago"),
            ),
        ),
        BusInfo(
            id = "te_105",
            name = "Tarakandhi Janani Non-AC",
            nameBn = "তারাকান্দি জননী নন-এসি",
            coachCode = "TE-105",
            fromId = "tarakandi",
            toId = "dhaka",
            departureTime = "03:00 PM",
            arrivalTime = "07:45 PM",
            departureMinutes = 15 * 60,
            durationMinutes = 285,
            type = BusType.NON_AC,
            fare = 550,
            boardingPoints = listOf(
                RouteStop("Tarakandi Central Stand", "তারাকান্দি কেন্দ্রীয় স্ট্যান্ড", "03:00 PM"),
                RouteStop("Jagannathganj Mor", "জগন্নাথগঞ্জ মোড়", "03:20 PM"),
            ),
            droppingPoints = listOf(
                RouteStop("Gazipur Chowrasta", "গাজীপুর চৌরাস্তা", "06:55 PM"),
                RouteStop("Uttara", "উত্তরা", "07:20 PM"),
                RouteStop("Mohakhali Terminal", "মহাখালী টার্মিনাল", "07:45 PM"),
            ),
            supervisorName = "Mizanur Rahman",
            supervisorNameBn = "মিজানুর রহমান",
            supervisorPhone = "01700000005",
            bookedSeats = listOf("B1", "B2", "D3", "E1", "F4", "G3"),
            rating = 4.4,
            reviewCount = 63,
            defaultReviews = listOf(
                BusReview("r6", "te_105", "Rubel Mia", 4, "Easy phone booking with Mizan bhai. Seats were clean.", "1 week ago"),
            ),
        ),

        // --- Dhaka -> Jamalpur ---
        BusInfo(
            id = "te_201",
            name = "Jamalpur Green Line AC",
            nameBn = "জামালপুর গ্রিন লাইন এসি",
            coachCode = "TE-201",
            fromId = "dhaka",
            toId = "jamalpur",
            departureTime = "08:00 AM",
            arrivalTime = "12:15 PM",
            departureMinutes = 8 * 60,
            durationMinutes = 255,
            type = BusType.AC,
            fare = 720,
            boardingPoints = listOf(
                RouteStop("Mohakhali Terminal", "মহাখালী টার্মিনাল", "08:00 AM"),
                RouteStop("Airport Road", "এয়ারপোর্ট রোড", "08:25 AM"),
                RouteStop("Abdullahpur", "আবদুল্লাহপুর", "08:40 AM"),
            ),
            droppingPoints = listOf(
                RouteStop("Nandina Bazar", "নান্দিনা বাজার", "11:45 AM"),
                RouteStop("Jamalpur Bypass Terminal", "জামালপুর বাইপাস টার্মিনাল", "12:15 PM"),
            ),
            supervisorName = "Tariqul Islam",
            supervisorNameBn = "তারিকুল ইসলাম",
            supervisorPhone = "01700000006",
            bookedSeats = listOf("A2", "A3", "B4", "C1", "D3", "E4", "F1", "G4", "I1"),
            rating = 4.7,
            reviewCount = 109,
            defaultReviews = listOf(
                BusReview("r7", "te_201", "Imran Kabir", 5, "Smooth highway ride and great AC temperature.", "6 days ago"),
            ),
        ),
        BusInfo(
            id = "te_202",
            name = "Jamalpur Brahmaputra Classic",
            nameBn = "জামালপুর ব্রহ্মপুত্র ক্লাসিক",
            coachCode = "TE-202",
            fromId = "dhaka",
            toId = "jamalpur",
            departureTime = "09:30 PM",
            arrivalTime = "01:45 AM",
            departureMinutes = 21 * 60 + 30,
            durationMinutes = 255,
            type = BusType.NON_AC,
            fare = 520,
            boardingPoints = listOf(
                RouteStop("Mohakhali Terminal", "মহাখালী টার্মিনাল", "09:30 PM"),
                RouteStop("Uttara House Building", "উত্তরা হাউজ বিল্ডিং", "10:00 PM"),
            ),
            droppingPoints = listOf(
                RouteStop("Jamalpur Gatepar", "জামালপুর গেটপাড়", "01:30 AM"),
                RouteStop("Jamalpur Bypass", "জামালপুর বাইপাস", "01:45 AM"),
            ),
            supervisorName = "Babul Hossain",
            supervisorNameBn = "বাবুল হোসেন",
            supervisorPhone = "01700000007",
            bookedSeats = listOf("A1", "B3", "C2", "D1", "E2", "F3", "J1", "J2"),
            rating = 4.3,
            reviewCount = 54,
            defaultReviews = listOf(
                BusReview("r8", "te_202", "Arifuzzaman", 4, "Reached Jamalpur quickly at night without unnecessary stops.", "2 weeks ago"),
            ),
        ),

        // --- Jamalpur -> Dhaka ---
        BusInfo(
            id = "te_203",
            name = "Jamalpur City Executive AC",
            nameBn = "জামালপুর সিটি এক্সিকিউটিভ এসি",
            coachCode = "TE-203",
            fromId = "jamalpur",
            toId = "dhaka",
            departureTime = "01:30 PM",
            arrivalTime = "05:45 PM",
            departureMinutes = 13 * 60 + 30,
            durationMinutes = 255,
            type = BusType.AC,
            fare = 720,
            boardingPoints = listOf(
                RouteStop("Jamalpur Bypass Terminal", "জামালপুর বাইপাস টার্মিনাল", "01:30 PM"),
                RouteStop("Nandina Mor", "নান্দিনা মোড়", "01:55 PM"),
            ),
            droppingPoints = listOf(
                RouteStop("Uttara", "উত্তরা", "05:15 PM"),
                RouteStop("Mohakhali Terminal", "মহাখালী টার্মিনাল", "05:45 PM"),
            ),
            supervisorName = "Nazmul Huda",
            supervisorNameBn = "নাজমুল হুদা",
            supervisorPhone = "01700000008",
            bookedSeats = listOf("A1", "A2", "B1", "C3", "D4", "E1", "G2"),
            rating = 4.6,
            reviewCount = 81,
            defaultReviews = listOf(
                BusReview("r9", "te_203", "Mahmudul Hasan", 5, "Reserved A1 and A2 via call. Very smooth experience.", "3 days ago"),
            ),
        ),

        // --- Dhaka -> Sarishabari ---
        BusInfo(
            id = "te_301",
            name = "Sarishabari Premier AC",
            nameBn = "সরিষাবাড়ী প্রিমিয়ার এসি",
            coachCode = "TE-301",
            fromId = "dhaka",
            toId = "sarishabari",
            departureTime = "07:45 AM",
            arrivalTime = "12:30 PM",
            departureMinutes = 7 * 60 + 45,
            durationMinutes = 285,
            type = BusType.AC,
            fare = 760,
            boardingPoints = listOf(
                RouteStop("Mohakhali Bus Stand", "মহাখালী বাস স্ট্যান্ড", "07:45 AM"),
                RouteStop("Airport Counter", "বিমানবন্দর কাউন্টার", "08:10 AM"),
                RouteStop("Abdullahpur", "আবদুল্লাহপুর", "08:25 AM"),
            ),
            droppingPoints = listOf(
                RouteStop("Bausi Bazar", "বাউসী বাজার", "12:05 PM"),
                RouteStop("Shimla Bazar Stand", "শিমলা বাজার স্ট্যান্ড", "12:30 PM"),
            ),
            supervisorName = "Jahidul Islam",
            supervisorNameBn = "জাহিদুল ইসলাম",
            supervisorPhone = "01700000009",
            bookedSeats = listOf("A3", "B2", "C1", "C4", "D2", "E3", "F4", "H1"),
            rating = 4.8,
            reviewCount = 91,
            defaultReviews = listOf(
                BusReview("r10", "te_301", "Shakil Ahmed", 5, "Direct coach to Shimla Bazar without changing buses!", "5 days ago"),
            ),
        ),

        // --- Sarishabari -> Dhaka ---
        BusInfo(
            id = "te_302",
            name = "Sarishabari Express Non-AC",
            nameBn = "সরিষাবাড়ী এক্সপ্রেস নন-এসি",
            coachCode = "TE-302",
            fromId = "sarishabari",
            toId = "dhaka",
            departureTime = "10:00 PM",
            arrivalTime = "02:45 AM",
            departureMinutes = 22 * 60,
            durationMinutes = 285,
            type = BusType.NON_AC,
            fare = 580,
            boardingPoints = listOf(
                RouteStop("Shimla Bazar Stand", "শিমলা বাজার স্ট্যান্ড", "10:00 PM"),
                RouteStop("Sarishabari Rail Gate", "সরিষাবাড়ী রেলগেট", "10:15 PM"),
                RouteStop("Bausi Mor", "বাউসী মোড়", "10:35 PM"),
            ),
            droppingPoints = listOf(
                RouteStop("Abdullahpur", "আবদুল্লাহপুর", "02:15 AM"),
                RouteStop("Mohakhali Terminal", "মহাখালী টার্মিনাল", "02:45 AM"),
            ),
            supervisorName = "Sohag Mia",
            supervisorNameBn = "সোহাগ মিয়া",
            supervisorPhone = "01700000010",
            bookedSeats = listOf("A1", "B4", "C3", "D2", "E4", "F1", "G3", "I2", "I3"),
            rating = 4.5,
            reviewCount = 67,
            defaultReviews = listOf(
                BusReview("r11", "te_302", "Naimur Rahman", 4, "Convenient night departure from Shimla Bazar.", "1 week ago"),
            ),
        ),
    )
}
