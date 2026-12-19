package com.example.model

enum class DocumentCategory(val arabicTitle: String, val badgeColorHex: Long) {
    IDS("الهويات", 0xFF1F7A4D),
    PERSONAL_PHOTOS("صور المعاملات الشخصية", 0xFFE11D48),
    OFFICIAL_DOCS("وثائق رسمية", 0xFFD9A93A),
    CARDS_AND_JOBS("بطاقات ومصارف", 0xFF2563EB),
    A4_DOCS("وثائق A4", 0xFF7C3AED),
    CUSTOM("مقاسات مخصصة", 0xFF0D9488)
}

data class DocumentSpec(
    val id: String,
    val title: String,
    val widthMm: Float,
    val heightMm: Float,
    val category: DocumentCategory,
    val defaultTwoSided: Boolean = true,
    val isCustom: Boolean = false
) {
    val dimensionsLabel: String
        get() {
            val wStr = if (widthMm % 1f == 0f) widthMm.toInt().toString() else widthMm.toString()
            val hStr = if (heightMm % 1f == 0f) heightMm.toInt().toString() else heightMm.toString()
            return "$wStr×$hStr مم"
        }
}

enum class PageSizeSpec(val label: String, val shortLabel: String, val widthMm: Float, val heightMm: Float) {
    A3("A3 (297×420 مم)", "A3", 297f, 420f),
    A4("A4 (210×297 مم)", "A4", 210f, 297f),
    A5("A5 (148×210 مم)", "A5", 148f, 210f),
    A6("A6 (105×148 مم)", "A6", 105f, 148f),
    PHOTO_4X6("ورق صور 4×6 انج (102×152 مم)", "4×6\"", 101.6f, 152.4f),
    LETTER("Letter (215.9×279.4 مم)", "Ltr", 215.9f, 279.4f)
}

enum class ArrangementMode(val arabicLabel: String) {
    SIDE_BY_SIDE("جنب بعض"),
    STACKED("الوجه فوق الظهر")
}

enum class ShadowStyle(val key: String, val arabicLabel: String) {
    GRAY("gray", "رمادي"),
    BLACK("black", "أسود"),
    NONE("none", "بدون")
}

enum class DocumentFilter(
    val arabicLabel: String,
    val subtitle: String,
    val isPortraitBeautyFilter: Boolean = false
) {
    ORIGINAL("أصلي", "بدون فلتر", false),
    SKIN_SMOOTHING("تنعيم البشرة", "تصفية البشرة مع حفظ دقة الملامح", true),
    STUDIO_LIGHTING("إضاءة استوديو", "إضاءة وجه احترافية وإزالة الظلال", true),
    PORTRAIT_BEAUTY_COMBO("تجميل رسمي شامل", "تنعيم البشرة + إضاءة استوديو معاً", true),
    ENHANCE_CLEAN("توضيح وإزالة الظل", "للمستمسكات والأختام الرسمية", false),
    BLACK_AND_WHITE("أبيض وأسود للطباعة", "تباين عالٍ للاستنساخ الليزري", false),
    GRAYSCALE("تدرج رمادي", "رمادي متوازن للوثائق", false)
}

data class NormalizedCropRect(
    val x: Float = 0.06f,
    val y: Float = 0.06f,
    val w: Float = 0.88f,
    val h: Float = 0.88f
)

data class SheetPageConfig(
    val pageIndex: Int,
    val pageUid: Long = (pageIndex + 1).toLong(),
    val customTitle: String? = null,
    val pageSize: PageSizeSpec = PageSizeSpec.A4,
    val isLandscape: Boolean = false,
    val showGridAndRulers: Boolean = true,
    val snapToGuides: Boolean = true,
    val lastSelectedEntryId: Long? = null,
    val lastSelectedSide: Int = 0
) {
    val effectiveWidthMm: Float
        get() = if (isLandscape) pageSize.heightMm else pageSize.widthMm

    val effectiveHeightMm: Float
        get() = if (isLandscape) pageSize.widthMm else pageSize.heightMm

    val orientationLabel: String
        get() = if (isLandscape) "أفقي" else "عمودي"

    val tabTitle: String
        get() = customTitle?.takeIf { it.isNotBlank() } ?: "صفحة ${pageIndex + 1}"
}

data class SheetEntry(
    val id: Long,
    val spec: DocumentSpec,
    val pageIndex: Int = 0,
    val twoSided: Boolean = spec.defaultTwoSided,
    val repeatCount: Int = 1,
    val rotated: Boolean = false,
    val mode: ArrangementMode = ArrangementMode.SIDE_BY_SIDE,
    val cornerRadiusMm: Float = if (spec.category == DocumentCategory.PERSONAL_PHOTOS) 1f else 3f,
    val shadow: ShadowStyle = ShadowStyle.GRAY,
    val frontImagePath: String? = null,
    val backImagePath: String? = null,
    val frontTiltDegrees: Float = 0f,
    val backTiltDegrees: Float = 0f,
    val frontFlipHorizontal: Boolean = false,
    val backFlipHorizontal: Boolean = false,
    val frontRotationDegrees: Int = 0,
    val backRotationDegrees: Int = 0,
    val memberName: String? = null,
    val customSlotPositionsMm: Map<String, Pair<Float, Float>> = emptyMap()
) {
    fun effectiveDimensionsMm(): Pair<Float, Float> {
        return if (rotated) {
            spec.heightMm to spec.widthMm
        } else {
            spec.widthMm to spec.heightMm
        }
    }

    fun imageForSide(side: Int): String? = if (side == 0) frontImagePath else backImagePath
    fun tiltForSide(side: Int): Float = if (side == 0) frontTiltDegrees else backTiltDegrees
    fun flipForSide(side: Int): Boolean = if (side == 0) frontFlipHorizontal else backFlipHorizontal
    fun rotationForSide(side: Int): Int = if (side == 0) frontRotationDegrees else backRotationDegrees

    companion object {
        fun slotKey(sideIndex: Int, copyIndex: Int): String = "${sideIndex}_${copyIndex}"
    }
}

data class PlacedSlot(
    val entry: SheetEntry,
    val sideIndex: Int, // 0 = الوجه, 1 = الظهر
    val copyIndex: Int = 0, // رقم النسخة المكررة 0..repeatCount-1
    val xMm: Float,
    val yMm: Float,
    val widthMm: Float,
    val heightMm: Float,
    val isCustomPositioned: Boolean = false
)

data class RenderedSheetPage(
    val displayPageNumber: Int,
    val config: SheetPageConfig,
    val slots: List<PlacedSlot>
)

data class PresetTemplate(
    val id: String,
    val title: String,
    val subtitle: String,
    val badgeText: String,
    val docSpecIds: List<Pair<String, Boolean>>, // specId to twoSided
    val defaultRepeatCount: Int = 1,
    val preferredPageSize: PageSizeSpec = PageSizeSpec.A4
)

object IraqiDocumentCatalog {
    val builtInSpecs: List<DocumentSpec> = listOf(
        // 1. الهويات الأساسية
        DocumentSpec(
            id = "national_id",
            title = "البطاقة الوطنية الموحدة",
            widthMm = 85f,
            heightMm = 55f,
            category = DocumentCategory.IDS,
            defaultTwoSided = true
        ),
        DocumentSpec(
            id = "civil_status_id",
            title = "هوية الأحوال المدنية",
            widthMm = 85f,
            heightMm = 105f,
            category = DocumentCategory.IDS,
            defaultTwoSided = true
        ),
        DocumentSpec(
            id = "nationality_cert",
            title = "شهادة الجنسية العراقية",
            widthMm = 165f,
            heightMm = 200f,
            category = DocumentCategory.IDS,
            defaultTwoSided = false
        ),
        DocumentSpec(
            id = "voter_card",
            title = "بطاقة الناخب",
            widthMm = 85f,
            heightMm = 55f,
            category = DocumentCategory.IDS,
            defaultTwoSided = true
        ),

        // 2. صور المعاملات الشخصية العراقية (جميع القياسات الرسمية المعتمدة)
        DocumentSpec(
            id = "photo_id_35x45",
            title = "صورة معاملات وجواز سفر قياسية (3.5×4.5 سم)",
            widthMm = 35f,
            heightMm = 45f,
            category = DocumentCategory.PERSONAL_PHOTOS,
            defaultTwoSided = false
        ),
        DocumentSpec(
            id = "photo_official_40x60",
            title = "صورة معاملات رسمية كبيرة (4×6 سم)",
            widthMm = 40f,
            heightMm = 60f,
            category = DocumentCategory.PERSONAL_PHOTOS,
            defaultTwoSided = false
        ),
        DocumentSpec(
            id = "photo_id_30x40",
            title = "صورة هوية ومدارس/جامعات (3×4 سم)",
            widthMm = 30f,
            heightMm = 40f,
            category = DocumentCategory.PERSONAL_PHOTOS,
            defaultTwoSided = false
        ),
        DocumentSpec(
            id = "photo_biometric_50x50",
            title = "صورة فيزا وبيومترية مربعة (5×5 سم)",
            widthMm = 50f,
            heightMm = 50f,
            category = DocumentCategory.PERSONAL_PHOTOS,
            defaultTwoSided = false
        ),
        DocumentSpec(
            id = "photo_small_badge_25x35",
            title = "صورة باج وهويات صغيرة (2.5×3.5 سم)",
            widthMm = 25f,
            heightMm = 35f,
            category = DocumentCategory.PERSONAL_PHOTOS,
            defaultTwoSided = false
        ),
        DocumentSpec(
            id = "photo_family_60x90",
            title = "صورة معاملة عائلية مشتركة (6×9 سم)",
            widthMm = 60f,
            heightMm = 90f,
            category = DocumentCategory.PERSONAL_PHOTOS,
            defaultTwoSided = false
        ),

        // 3. وثائق رسمية
        DocumentSpec(
            id = "residence_card",
            title = "بطاقة السكن",
            widthMm = 90f,
            heightMm = 60f,
            category = DocumentCategory.OFFICIAL_DOCS,
            defaultTwoSided = true
        ),
        DocumentSpec(
            id = "ration_card",
            title = "البطاقة التموينية",
            widthMm = 90f,
            heightMm = 60f,
            category = DocumentCategory.OFFICIAL_DOCS,
            defaultTwoSided = false
        ),
        DocumentSpec(
            id = "iraqi_passport",
            title = "جواز السفر العراقي",
            widthMm = 88f,
            heightMm = 125f,
            category = DocumentCategory.OFFICIAL_DOCS,
            defaultTwoSided = false
        ),

        // 4. إضافات عراقية رسمية (إجازة السوق، البطاقة الذكية، هوية التقاعد/الموظف)
        DocumentSpec(
            id = "driving_license",
            title = "إجازة السوق العراقية",
            widthMm = 85f,
            heightMm = 55f,
            category = DocumentCategory.CARDS_AND_JOBS,
            defaultTwoSided = true
        ),
        DocumentSpec(
            id = "qi_master_card",
            title = "البطاقة الذكية (كي كارد / ماستر)",
            widthMm = 85f,
            heightMm = 55f,
            category = DocumentCategory.CARDS_AND_JOBS,
            defaultTwoSided = true
        ),
        DocumentSpec(
            id = "employee_pension_id",
            title = "هوية التقاعد / الموظف",
            widthMm = 85f,
            heightMm = 55f,
            category = DocumentCategory.CARDS_AND_JOBS,
            defaultTwoSided = true
        ),

        // 5. وثائق A4
        DocumentSpec(
            id = "residence_confirmation",
            title = "تأييد السكن",
            widthMm = 210f,
            heightMm = 297f,
            category = DocumentCategory.A4_DOCS,
            defaultTwoSided = false
        ),
        DocumentSpec(
            id = "birth_certificate",
            title = "شهادة الولادة",
            widthMm = 210f,
            heightMm = 297f,
            category = DocumentCategory.A4_DOCS,
            defaultTwoSided = false
        ),
        DocumentSpec(
            id = "marriage_contract",
            title = "عقد الزواج",
            widthMm = 210f,
            heightMm = 297f,
            category = DocumentCategory.A4_DOCS,
            defaultTwoSided = false
        ),
        DocumentSpec(
            id = "death_certificate",
            title = "شهادة الوفاة",
            widthMm = 210f,
            heightMm = 297f,
            category = DocumentCategory.A4_DOCS,
            defaultTwoSided = false
        )
    )

    val presetTemplates: List<PresetTemplate> = listOf(
        PresetTemplate(
            id = "photos_8_standard_35x45",
            title = "طباعة 8 صور معاملات وجواز سفر (3.5×4.5 سم)",
            subtitle = "ترتيب شبكي لـ 8 صور شخصية بالمقاس الرسمي الدقيق جاهزة للقص",
            badgeText = "صور معاملات",
            docSpecIds = listOf("photo_id_35x45" to false),
            defaultRepeatCount = 8,
            preferredPageSize = PageSizeSpec.A4
        ),
        PresetTemplate(
            id = "photos_12_id_30x40",
            title = "طباعة 12 صورة هوية ومدارس (3×4 سم)",
            subtitle = "دزينة كاملة (12 صورة شخصية 3×4 سم) مرتبة تلقائياً بالقياس الرسمي",
            badgeText = "دزينة صور 12",
            docSpecIds = listOf("photo_id_30x40" to false),
            defaultRepeatCount = 12,
            preferredPageSize = PageSizeSpec.A4
        ),
        PresetTemplate(
            id = "photos_6_official_40x60",
            title = "طباعة 6 صور معاملات رسمية كبيرة (4×6 سم)",
            subtitle = "6 صور شخصية قياس 4×6 سم للمعاملات الحكومية والتقاعد",
            badgeText = "صور 4×6 سم",
            docSpecIds = listOf("photo_official_40x60" to false),
            defaultRepeatCount = 6,
            preferredPageSize = PageSizeSpec.A4
        ),
        PresetTemplate(
            id = "standard_iraqi_bundle",
            title = "معاملة رسمية شاملة (المستمسكات الثلاثة)",
            subtitle = "البطاقة الوطنية الموحدة + بطاقة السكن + البطاقة التموينية على ورقة A4 واحدة",
            badgeText = "الأكثر طلباً",
            docSpecIds = listOf(
                "national_id" to true,
                "residence_card" to true,
                "ration_card" to false
            )
        ),
        PresetTemplate(
            id = "bundle_with_4_photos",
            title = "معاملة المستمسكات + 4 صور شخصية (3.5×4.5 سم)",
            subtitle = "البطاقة الموحدة + بطاقة السكن + 4 صور شخصية في ورقة واحدة",
            badgeText = "معاملة + صور",
            docSpecIds = listOf(
                "national_id" to true,
                "residence_card" to true,
                "photo_id_35x45" to false
            ),
            defaultRepeatCount = 4
        ),
        PresetTemplate(
            id = "golden_four_bundle",
            title = "معاملة المربع الذهبي الكاملة",
            subtitle = "البطاقة الموحدة + بطاقة السكن + بطاقة الناخب + البطاقة التموينية",
            badgeText = "معاملة دوائر الدولة",
            docSpecIds = listOf(
                "national_id" to true,
                "residence_card" to true,
                "voter_card" to true,
                "ration_card" to false
            )
        ),
        PresetTemplate(
            id = "passport_travel_bundle",
            title = "معاملة جواز السفر والسفر",
            subtitle = "جواز السفر العراقي + البطاقة الوطنية الموحدة + بطاقة السكن",
            badgeText = "الجوازات والسفر",
            docSpecIds = listOf(
                "iraqi_passport" to false,
                "national_id" to true,
                "residence_card" to true
            )
        ),
        PresetTemplate(
            id = "four_national_ids",
            title = "تكرار البطاقة الموحدة (4 نسخ في ورقة)",
            subtitle = "مناسب لمكاتب الاستنساخ أو المعاملات التي تطلب عدة نسخ من الهوية",
            badgeText = "استنساخ سريع",
            docSpecIds = listOf("national_id" to true),
            defaultRepeatCount = 4
        )
    )
}
