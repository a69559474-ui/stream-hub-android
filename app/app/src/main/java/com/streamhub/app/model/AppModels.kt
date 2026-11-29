package com.streamhub.app.model

import java.time.LocalDate

enum class ContentCategory(val titleAr: String, val isLive: Boolean = false) {
    MOVIES("أفلام"),
    SERIES("مسلسلات"),
    ANIME("أنمي"),
    SPORTS("قنوات رياضية", isLive = true),
    MIDDLE_EAST("قنوات الشرق الأوسط", isLive = true)
}

enum class SubscriptionTier(
    val titleAr: String,
    val subtitleAr: String,
    val durationDays: Int?
) {
    FREE("مجاني", "وصول محدود للمحتوى المجاني", null),
    DAILY("يومي", "وصول كامل لمدة 24 ساعة", 1),
    WEEKLY("أسبوعي", "وصول كامل لمدة 7 أيام", 7),
    MONTHLY("شهري", "وصول كامل لمدة 30 يوماً", 30),
    YEARLY("سنوي", "وصول كامل لمدة 365 يوماً بأفضل قيمة", 365);

    fun calculateExpiryDate(from: LocalDate = LocalDate.now()): String? {
        val days = durationDays ?: return null
        return from.plusDays(days.toLong()).toString()
    }
}

data class UserSubscription(
    val isActive: Boolean = false,
    val tier: SubscriptionTier = SubscriptionTier.FREE,
    val expiryDate: String? = null
)

data class MediaItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val posterUrl: String,
    val streamUrl: String,
    val category: ContentCategory,
    val isPremiumOnly: Boolean = false
)

object SampleCatalog {
    val items: List<MediaItem> = listOf(
        MediaItem("m1", "رحلة الفجر", "فيلم • 2025 • HD", "", "", ContentCategory.MOVIES, false),
        MediaItem("s1", "مدينة الظلال", "مسلسل • الموسم 1", "", "", ContentCategory.SERIES, true),
        MediaItem("a1", "حارس النجوم", "أنمي • مترجم", "", "", ContentCategory.ANIME, true),
        MediaItem("sp1", "الرياضية المباشرة 1", "بث مباشر • HD", "", "", ContentCategory.SPORTS, true),
        MediaItem("me1", "قناة الشرق الإخبارية", "بث مباشر • الشرق الأوسط", "", "", ContentCategory.MIDDLE_EAST, false)
    )
}
