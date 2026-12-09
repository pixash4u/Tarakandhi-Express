package com.example.i18n

import com.example.data.CalendarDate
import java.util.Locale

enum class AppLanguage(val code: String, val label: String) {
    EN("en", "English"),
    BN("bn", "বাংলা"),
}

enum class ThemePreference(val key: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark"),
}

data class LocalizedStrings(
    val appName: String,
    val tagline: String,
    val greetingMorning: String,
    val greetingAfternoon: String,
    val greetingEvening: String,
    val greetingSubtitle: String,
    val navHome: String,
    val navFavorites: String,
    val navReminders: String,
    val navMore: String,
    val fromLabel: String,
    val toLabel: String,
    val swapCities: String,
    val journeyDate: String,
    val today: String,
    val tomorrow: String,
    val busType: String,
    val typeAll: String,
    val typeAc: String,
    val typeNonAc: String,
    val searchBuses: String,
    val specialOffers: String,
    val popularRoutes: String,
    val popularRoutesSubtitle: String,
    val whyTitle: String,
    val whyTrustedTitle: String,
    val whyTrustedDesc: String,
    val whyPhoneTitle: String,
    val whyPhoneDesc: String,
    val whyComfortTitle: String,
    val whyComfortDesc: String,
    val tapToSearch: String,
    val sameRouteError: String,
    val busesFoundSuffix: String,
    val sortBy: String,
    val sortTime: String,
    val sortPrice: String,
    val sortRating: String,
    val timeAll: String,
    val timeMorning: String,
    val timeAfternoon: String,
    val timeNight: String,
    val seatsLeftSuffix: String,
    val viewDetails: String,
    val callToBook: String,
    val noBusesTitle: String,
    val noBusesSubtitle: String,
    val clearFilters: String,
    val swapAndRetry: String,
    val back: String,
    val setReminder: String,
    val reminderActive: String,
    val tabSeatPlan: String,
    val tabBoardingDropping: String,
    val tabReviews: String,
    val driverLabel: String,
    val frontLabel: String,
    val seatAvailable: String,
    val seatBooked: String,
    val seatSelected: String,
    val selectedSeatsPrefix: String,
    val totalLabel: String,
    val mentionSeatsNotePrefix: String,
    val mentionSeatsNoteSuffix: String,
    val noOnlineBookingNote: String,
    val callSupervisorToBook: String,
    val supervisorLabel: String,
    val verifiedSupervisor: String,
    val callNow: String,
    val whatsapp: String,
    val boardingPoints: String,
    val droppingPoints: String,
    val ratingOutOf5: String,
    val reviewsLabel: String,
    val writeReview: String,
    val reviewSheetTitle: String,
    val yourRating: String,
    val yourNameOptional: String,
    val yourComment: String,
    val commentPlaceholder: String,
    val submitReview: String,
    val cancel: String,
    val noReviewsYet: String,
    val favoritesTitle: String,
    val favoritesSubtitle: String,
    val emptyFavoritesTitle: String,
    val emptyFavoritesSubtitle: String,
    val exploreBuses: String,
    val remindersTitle: String,
    val remindersSubtitle: String,
    val emptyRemindersTitle: String,
    val emptyRemindersSubtitle: String,
    val removeReminder: String,
    val departureLabel: String,
    val moreTitle: String,
    val preferencesSection: String,
    val languageLabel: String,
    val appearanceLabel: String,
    val themeSystem: String,
    val themeLight: String,
    val themeDark: String,
    val aboutSection: String,
    val aboutAppTitle: String,
    val aboutAppDesc: String,
    val contactSupportTitle: String,
    val contactSupportDesc: String,
    val helplineNumber: String,
    val appVersionLabel: String,
    val bookingNoticeTitle: String,
    val bookingNoticeBody: String,
    val toastFavoriteAdded: String,
    val toastFavoriteRemoved: String,
    val toastReminderSet: String,
    val toastReminderRemoved: String,
    val toastReviewSubmitted: String,
    val toastReviewEmpty: String,
    val toastDialerError: String,
    val takaSymbol: String,
)

private val EnglishStrings = LocalizedStrings(
    appName = "Tarakandhi Express",
    tagline = "Direct Supervisor Phone Booking",
    greetingMorning = "Good Morning",
    greetingAfternoon = "Good Afternoon",
    greetingEvening = "Good Evening",
    greetingSubtitle = "Check schedules, pick your preferred seats, and call the bus supervisor directly.",
    navHome = "Home",
    navFavorites = "Favorites",
    navReminders = "Reminders",
    navMore = "More",
    fromLabel = "From",
    toLabel = "To",
    swapCities = "Swap cities",
    journeyDate = "Journey Date",
    today = "Today",
    tomorrow = "Tomorrow",
    busType = "Coach Type",
    typeAll = "All",
    typeAc = "AC",
    typeNonAc = "Non-AC",
    searchBuses = "Search Buses",
    specialOffers = "Travel Highlights",
    popularRoutes = "Popular Routes",
    popularRoutesSubtitle = "Tap any route to view today's buses",
    whyTitle = "Why Tarakandhi Express",
    whyTrustedTitle = "Trusted Supervisors",
    whyTrustedDesc = "Verified bus staff",
    whyPhoneTitle = "Easy Phone Booking",
    whyPhoneDesc = "Zero online fees",
    whyComfortTitle = "Comfortable Journey",
    whyComfortDesc = "Clean AC & Non-AC",
    tapToSearch = "View Buses",
    sameRouteError = "Origin and destination cannot be the same",
    busesFoundSuffix = "buses available",
    sortBy = "Sort",
    sortTime = "Time",
    sortPrice = "Fare",
    sortRating = "Rating",
    timeAll = "Any Time",
    timeMorning = "Morning",
    timeAfternoon = "Afternoon",
    timeNight = "Night",
    seatsLeftSuffix = "seats left",
    viewDetails = "View Details",
    callToBook = "Call to Book",
    noBusesTitle = "No buses match your filters",
    noBusesSubtitle = "Try clearing coach or time filters, or swap your route direction.",
    clearFilters = "Clear Filters",
    swapAndRetry = "Swap Route",
    back = "Back",
    setReminder = "Remind Me",
    reminderActive = "Reminder Set",
    tabSeatPlan = "Seat Plan",
    tabBoardingDropping = "Boarding & Dropping",
    tabReviews = "Reviews",
    driverLabel = "Driver",
    frontLabel = "Front",
    seatAvailable = "Available",
    seatBooked = "Booked",
    seatSelected = "Selected",
    selectedSeatsPrefix = "Selected",
    totalLabel = "Est. Total",
    mentionSeatsNotePrefix = "Tell supervisor seats",
    mentionSeatsNoteSuffix = "on the call",
    noOnlineBookingNote = "Seat selection is for preview only — book by phone call",
    callSupervisorToBook = "Call Supervisor to Book",
    supervisorLabel = "Bus Supervisor",
    verifiedSupervisor = "Verified Direct Line",
    callNow = "Call Now",
    whatsapp = "WhatsApp",
    boardingPoints = "Boarding Points",
    droppingPoints = "Dropping Points",
    ratingOutOf5 = "out of 5",
    reviewsLabel = "reviews",
    writeReview = "Write a Review",
    reviewSheetTitle = "Share Your Experience",
    yourRating = "Your Rating",
    yourNameOptional = "Your Name (Optional)",
    yourComment = "Your Review",
    commentPlaceholder = "How was the punctuality, seat comfort, and supervisor behavior?",
    submitReview = "Submit Review",
    cancel = "Cancel",
    noReviewsYet = "No reviews yet. Be the first to review this coach.",
    favoritesTitle = "Saved Buses",
    favoritesSubtitle = "Quick access to your preferred coaches",
    emptyFavoritesTitle = "No saved buses yet",
    emptyFavoritesSubtitle = "Tap the heart icon on any bus card to keep it handy here.",
    exploreBuses = "Explore Routes",
    remindersTitle = "Journey Reminders",
    remindersSubtitle = "Upcoming trips you saved for quick calling",
    emptyRemindersTitle = "No reminders scheduled",
    emptyRemindersSubtitle = "Open any bus details page and tap Remind Me for your journey date.",
    removeReminder = "Remove",
    departureLabel = "Departs",
    moreTitle = "More & Settings",
    preferencesSection = "Preferences",
    languageLabel = "Language",
    appearanceLabel = "Theme",
    themeSystem = "System",
    themeLight = "Light",
    themeDark = "Dark",
    aboutSection = "Information & Support",
    aboutAppTitle = "About Tarakandhi Express",
    aboutAppDesc = "Tarakandhi Express is a dedicated passenger information guide for Dhaka, Tarakandi, Jamalpur, and Sarishabari routes. Check schedules, preview seats, and call bus supervisors directly with zero online booking fees.",
    contactSupportTitle = "24/7 Passenger Helpline",
    contactSupportDesc = "Need route assistance or supervisor contact updates?",
    helplineNumber = "01700-000099",
    appVersionLabel = "App Version",
    bookingNoticeTitle = "Phone-Only Booking",
    bookingNoticeBody = "No online payment or account needed. Confirm seats directly with the supervisor over phone or WhatsApp.",
    toastFavoriteAdded = "Added to Favorites",
    toastFavoriteRemoved = "Removed from Favorites",
    toastReminderSet = "Reminder saved for your journey",
    toastReminderRemoved = "Reminder removed",
    toastReviewSubmitted = "Thank you! Review published",
    toastReviewEmpty = "Please write a brief comment first",
    toastDialerError = "Unable to open phone or WhatsApp app",
    takaSymbol = "৳",
)

private val BanglaStrings = LocalizedStrings(
    appName = "তারাকান্দি এক্সপ্রেস",
    tagline = "সুপারভাইজারের সাথে সরাসরি ফোনে বুকিং",
    greetingMorning = "শুভ সকাল",
    greetingAfternoon = "শুভ অপরাহ্ণ",
    greetingEvening = "শুভ সন্ধ্যা",
    greetingSubtitle = "বাসের সময়সূচি দেখুন, পছন্দের আসন বাছাই করুন এবং সরাসরি সুপারভাইজারকে কল করুন।",
    navHome = "হোম",
    navFavorites = "পছন্দ",
    navReminders = "রিমাইন্ডার",
    navMore = "আরও",
    fromLabel = "কোথা থেকে",
    toLabel = "কোথায় যাবেন",
    swapCities = "স্থান অদলবদল করুন",
    journeyDate = "যাত্রার তারিখ",
    today = "আজ",
    tomorrow = "আগামীকাল",
    busType = "বাসের ধরন",
    typeAll = "সব",
    typeAc = "এসি",
    typeNonAc = "নন-এসি",
    searchBuses = "বাস খুঁজুন",
    specialOffers = "ভ্রমণ সুবিধা",
    popularRoutes = "জনপ্রিয় রুট",
    popularRoutesSubtitle = "আজকের বাস দেখতে যেকোনো রুটে ট্যাপ করুন",
    whyTitle = "কেন তারাকান্দি এক্সপ্রেস",
    whyTrustedTitle = "বিশ্বস্ত সুপারভাইজার",
    whyTrustedDesc = "যাচাইকৃত বাস স্টাফ",
    whyPhoneTitle = "সহজ ফোন বুকিং",
    whyPhoneDesc = "কোনো অনলাইন চার্জ নেই",
    whyComfortTitle = "আরামদায়ক যাত্রা",
    whyComfortDesc = "পরিচ্ছন্ন এসি ও নন-এসি",
    tapToSearch = "বাস দেখুন",
    sameRouteError = "যাত্রা শুরু ও গন্তব্য একই হতে পারবে না",
    busesFoundSuffix = "টি বাস পাওয়া গেছে",
    sortBy = "সাজান",
    sortTime = "সময়",
    sortPrice = "ভাড়া",
    sortRating = "রেটিং",
    timeAll = "সব সময়",
    timeMorning = "সকাল",
    timeAfternoon = "দুপুর",
    timeNight = "রাত",
    seatsLeftSuffix = "টি আসন খালি",
    viewDetails = "বিস্তারিত",
    callToBook = "কল করে বুক",
    noBusesTitle = "কোনো বাস পাওয়া যায়নি",
    noBusesSubtitle = "ফিল্টার পরিবর্তন করে দেখুন অথবা রুট অদলবদল করে চেষ্টা করুন।",
    clearFilters = "ফিল্টার মুছুন",
    swapAndRetry = "রুট বদলান",
    back = "ফিরে যান",
    setReminder = "রিমাইন্ডার দিন",
    reminderActive = "রিমাইন্ডার সেট",
    tabSeatPlan = "সিট প্ল্যান",
    tabBoardingDropping = "বোর্ডিং ও ড্রপিং",
    tabReviews = "রিভিউ",
    driverLabel = "চালক",
    frontLabel = "সামনে",
    seatAvailable = "খালি",
    seatBooked = "বুকড",
    seatSelected = "নির্বাচিত",
    selectedSeatsPrefix = "নির্বাচিত",
    totalLabel = "সম্ভাব্য ভাড়া",
    mentionSeatsNotePrefix = "কলে আসন",
    mentionSeatsNoteSuffix = "উল্লেখ করুন",
    noOnlineBookingNote = "আসন নির্বাচন শুধু দেখার জন্য — বুক করতে সুপারভাইজারকে কল করুন",
    callSupervisorToBook = "বুক করতে সুপারভাইজারকে কল করুন",
    supervisorLabel = "বাস সুপারভাইজার",
    verifiedSupervisor = "সরাসরি যোগাযোগ নম্বর",
    callNow = "কল করুন",
    whatsapp = "হোয়াটসঅ্যাপ",
    boardingPoints = "বোর্ডিং পয়েন্ট",
    droppingPoints = "ড্রপিং পয়েন্ট",
    ratingOutOf5 = "৫ এর মধ্যে",
    reviewsLabel = "টি রিভিউ",
    writeReview = "রিভিউ লিখুন",
    reviewSheetTitle = "আপনার ভ্রমণ অভিজ্ঞতা লিখুন",
    yourRating = "আপনার রেটিং",
    yourNameOptional = "আপনার নাম (ঐচ্ছিক)",
    yourComment = "আপনার মন্তব্য",
    commentPlaceholder = "বাসের সময়ানুবর্তিতা, আসনের আরাম ও সুপারভাইজারের ব্যবহার কেমন ছিল?",
    submitReview = "রিভিউ জমা দিন",
    cancel = "বাতিল",
    noReviewsYet = "এখনো কোনো রিভিউ নেই। প্রথম রিভিউ দিন।",
    favoritesTitle = "পছন্দের বাস",
    favoritesSubtitle = "আপনার সংরক্ষিত বাসগুলোর তালিকা",
    emptyFavoritesTitle = "কোনো বাস সংরক্ষিত নেই",
    emptyFavoritesSubtitle = "যেকোনো বাসের হার্ট আইকনে ট্যাপ করে এখানে সংরক্ষণ করুন।",
    exploreBuses = "রুট দেখুন",
    remindersTitle = "যাত্রার রিমাইন্ডার",
    remindersSubtitle = "আসন্ন যাত্রাগুলোর তালিকা",
    emptyRemindersTitle = "কোনো রিমাইন্ডার সেট করা নেই",
    emptyRemindersSubtitle = "বাসের বিস্তারিত পাতায় গিয়ে আপনার যাত্রার তারিখের জন্য রিমাইন্ডার দিন।",
    removeReminder = "মুছুন",
    departureLabel = "ছাড়বে",
    moreTitle = "আরও ও সেটিংস",
    preferencesSection = "পছন্দসমূহ",
    languageLabel = "ভাষা",
    appearanceLabel = "থিম",
    themeSystem = "সিস্টেম",
    themeLight = "লাইট",
    themeDark = "ডার্ক",
    aboutSection = "তথ্য ও সহায়তা",
    aboutAppTitle = "তারাকান্দি এক্সপ্রেস সম্পর্কে",
    aboutAppDesc = "তারাকান্দি এক্সপ্রেস হলো ঢাকা, তারাকান্দি, জামালপুর এবং সরিষাবাড়ী রুটের যাত্রীদের জন্য একটি নির্ভরযোগ্য তথ্যসেবা। সময়সূচি দেখুন, আসন যাচাই করুন এবং কোনো বাড়তি চার্জ ছাড়াই সরাসরি সুপারভাইজারকে কল করে আসন নিশ্চিত করুন।",
    contactSupportTitle = "২৪/৭ যাত্রী সহায়তা",
    contactSupportDesc = "রুট বা সুপারভাইজার নম্বর সংক্রান্ত যেকোনো তথ্যের জন্য কল করুন",
    helplineNumber = "০১৭০০-০০০০৯৯",
    appVersionLabel = "অ্যাপ সংস্করণ",
    bookingNoticeTitle = "শুধুমাত্র ফোনে বুকিং",
    bookingNoticeBody = "কোনো অনলাইন পেমেন্ট বা লগইনের প্রয়োজন নেই। সরাসরি কল বা হোয়াটসঅ্যাপে সুপারভাইজারের সাথে সিট নিশ্চিত করুন।",
    toastFavoriteAdded = "পছন্দের তালিকায় যোগ হয়েছে",
    toastFavoriteRemoved = "পছন্দের তালিকা থেকে সরানো হয়েছে",
    toastReminderSet = "আপনার যাত্রার রিমাইন্ডার সংরক্ষিত হয়েছে",
    toastReminderRemoved = "রিমাইন্ডার মুছে ফেলা হয়েছে",
    toastReviewSubmitted = "ধন্যবাদ! আপনার রিভিউ প্রকাশিত হয়েছে",
    toastReviewEmpty = "অনুগ্রহ করে একটি মন্তব্য লিখুন",
    toastDialerError = "ফোন ডায়ালার বা হোয়াটসঅ্যাপ খোলা যায়নি",
    takaSymbol = "৳",
)

fun stringsFor(language: AppLanguage): LocalizedStrings =
    if (language == AppLanguage.BN) BanglaStrings else EnglishStrings

private val banglaDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

fun localizeDigits(raw: String, language: AppLanguage): String {
    if (language != AppLanguage.BN) return raw
    val sb = StringBuilder(raw.length)
    for (ch in raw) {
        if (ch in '0'..'9') {
            sb.append(banglaDigits[ch - '0'])
        } else {
            sb.append(ch)
        }
    }
    return sb.toString()
}

fun formatNumber(value: Int, language: AppLanguage): String =
    localizeDigits(value.toString(), language)

fun formatFare(amount: Int, language: AppLanguage): String {
    val formatted = String.format(Locale.US, "%,d", amount)
    return "৳${localizeDigits(formatted, language)}"
}

fun formatRating(rating: Double, language: AppLanguage): String {
    val formatted = String.format(Locale.US, "%.1f", rating)
    return localizeDigits(formatted, language)
}

/**
 * Converts "06:30 AM" or "10:15 PM" into localized display.
 */
fun formatBusTime(time12h: String, language: AppLanguage): String {
    if (language == AppLanguage.EN) return time12h
    val parts = time12h.trim().split(" ")
    if (parts.size != 2) return localizeDigits(time12h, language)
    val clock = localizeDigits(parts[0], language)
    val hour = parts[0].substringBefore(":").toIntOrNull() ?: 0
    val isPm = parts[1].equals("PM", ignoreCase = true)
    val period = when {
        !isPm && hour in 4..11 -> "সকাল"
        !isPm -> "রাত"
        isPm && (hour == 12 || hour in 1..3) -> "দুপুর"
        isPm && hour in 4..5 -> "বিকাল"
        isPm && hour in 6..7 -> "সন্ধ্যা"
        else -> "রাত"
    }
    return "$period $clock"
}

fun formatDuration(minutes: Int, language: AppLanguage): String {
    val h = minutes / 60
    val m = minutes % 60
    return if (language == AppLanguage.BN) {
        val hs = if (h > 0) "${formatNumber(h, language)} ঘ." else ""
        val ms = if (m > 0) " ${formatNumber(m, language)} মি." else ""
        "$hs$ms".trim()
    } else {
        val hs = if (h > 0) "${h}h" else ""
        val ms = if (m > 0) " ${m}m" else ""
        "$hs$ms".trim()
    }
}

private val banglaMonths = listOf(
    "জানু", "ফেব্রু", "মার্চ", "এপ্রিল", "মে", "জুন",
    "জুলাই", "আগস্ট", "সেপ্টে", "অক্টো", "নভে", "ডিসে"
)

private val banglaDays = mapOf(
    1 to "সোম", 2 to "মঙ্গল", 3 to "বুধ", 4 to "বৃহঃ",
    5 to "শুক্র", 6 to "শনি", 7 to "রবি"
)

private val englishMonths = listOf(
    "Jan", "Feb", "Mar", "Apr", "May", "Jun",
    "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
)

private val englishDays = mapOf(
    1 to "Mon", 2 to "Tue", 3 to "Wed", 4 to "Thu",
    5 to "Fri", 6 to "Sat", 7 to "Sun"
)

fun formatJourneyDate(date: CalendarDate, language: AppLanguage): String {
    return if (language == AppLanguage.BN) {
        val dayName = banglaDays[date.dayOfWeek()] ?: ""
        val dayNum = formatNumber(date.day, language)
        val monthName = banglaMonths[(date.month - 1).coerceIn(0, 11)]
        "$dayName, $dayNum $monthName"
    } else {
        val dayName = englishDays[date.dayOfWeek()] ?: ""
        val monthName = englishMonths[(date.month - 1).coerceIn(0, 11)]
        "$dayName, ${date.day} $monthName"
    }
}
