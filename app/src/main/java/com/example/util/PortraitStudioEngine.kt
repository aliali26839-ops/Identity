package com.example.util

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PointF
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.media.FaceDetector
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

enum class AttireCategory(val arabicTitle: String) {
    NONE("بدون ملابس"),
    MEN("رجالي رسمي"),
    WOMEN("نسائي رسمي"),
    CHILDREN("أطفال ومدارس")
}

enum class AttireRenderStyle {
    MEN_SUIT_TIE,
    MEN_SHIRT_OPEN,
    MEN_BISHT_TRADITIONAL,
    WOMEN_HIJAB_BLAZER,
    WOMEN_BLAZER_OPEN,
    WOMEN_MODEST_BLOUSE,
    WOMEN_IRAQI_ABAYA,
    KIDS_BOYS_SCHOOL,
    KIDS_BOYS_BOWTIE_SUIT,
    KIDS_BOYS_SHIRT,
    KIDS_GIRLS_SCHOOL_PINAFORE,
    KIDS_GIRLS_SCHOOL_HIJAB,
    KIDS_GIRLS_PETER_PAN
}

data class OfficialAttireSpec(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: AttireCategory,
    val renderStyle: AttireRenderStyle,
    val primaryFabricColor: Int,
    val secondaryFabricColor: Int,
    val shirtColor: Int,
    val tieOrAccentColor: Int,
    val includesHeadHijab: Boolean = false
)

enum class OfficialPhotoBackground(
    val id: String,
    val arabicTitle: String,
    val colorInt: Int?
) {
    ORIGINAL("original", "الأصلية", null),
    OFFICIAL_WHITE("white", "أبيض رسمي (الموحدة والجواز)", Color.rgb(255, 255, 255)),
    OFFICIAL_BLUE("light_blue", "أزرق فاتح (المعاملات الحكومية)", Color.rgb(208, 233, 255)),
    OFFICIAL_RED("red", "أحمر رسمي (الهويات)", Color.rgb(212, 38, 42)),
    STUDIO_GRAY("gray", "رمادي استوديو رسمي", Color.rgb(228, 232, 238)),
    KIDS_SKY("kids_sky", "سماوي هادئ (صور الأطفال والمدارس)", Color.rgb(186, 230, 253))
}

data class AttirePlacementState(
    val offsetXNorm: Float = 0f,       // -0.5f .. +0.5f relative to canvas width
    val offsetYNorm: Float = 0f,       // -0.5f .. +0.5f relative to canvas height
    val scale: Float = 1.0f,           // 0.45f .. 2.0f
    val shoulderWidthScale: Float = 1.0f, // 0.65f .. 1.5f
    val verticalHeightScale: Float = 1.0f, // 0.65f .. 1.5f
    val rotationDegrees: Float = 0f,   // -25f .. +25f
    val attireBrightness: Float = 0f   // -40f .. +40f
)

enum class PortraitBeautyFilterPreset(
    val id: String,
    val arabicTitle: String,
    val subtitle: String
) {
    ORIGINAL("original", "طبيعي (أصلي)", "بدون فلاتر تجميل"),
    SKIN_SMOOTHING("skin_smooth", "تنعيم البشرة", "تصفية البشرة وإخفاء الشوائب مع حفظ الملامح"),
    STUDIO_LIGHTING("studio_light", "إضاءة استوديو", "إضاءة وجه احترافية متوازنة وإزالة الظلال"),
    OFFICIAL_ID_COMBO("official_combo", "تجميل الهوية الشامل", "تنعيم البشرة + إضاءة استوديو + وضوح HD"),
    WARM_STUDIO("warm_studio", "إشراق استوديو دافئ", "إضاءة استوديو ناعمة مع دفء طبيعي للبشرة"),
    CRISP_HD("crisp_hd", "وضوح رسمي HD", "إبراز تفاصيل الوجه والملامح للطباعة")
}

enum class PhotoIsolationMode(
    val id: String,
    val arabicTitle: String,
    val shortTitle: String,
    val subtitle: String
) {
    NONE("none", "بدون عزل", "أصلي", "عرض الصورة كاملة بدون عزل للخلفية"),
    PORTRAIT_BOKEH("bokeh", "عزل ضبابي بورتريه", "عزل ضبابي", "إبراز الشخص بوضوح تام مع تمويه ناعم للخلفية"),
    COLOR_POP_BW_BG("color_pop", "عزل لوني سينمائي", "عزل لوني", "الشخص بالألوان الطبيعية والخلفية أبيض وأسود"),
    STUDIO_DARK_VIGNETTE("studio_dark", "عزل إضاءة استوديو", "عزل داكن", "تعتيم وتمويه الخلفية لإبراز الملامح بشكل فخم"),
    TRANSPARENT_CUTOUT("cutout", "عزل وتفريغ شفاف PNG", "تفريغ شفاف", "فصل الشخص عن الخلفية بالكامل مع حواف ناعمة")
}

data class PhotoStudioAdjustmentState(
    val selectedAttire: OfficialAttireSpec? = null,
    val attirePlacement: AttirePlacementState = AttirePlacementState(),
    val activeBeautyPreset: PortraitBeautyFilterPreset = PortraitBeautyFilterPreset.OFFICIAL_ID_COMBO,
    val skinSmoothness: Float = 0.45f,     // 0f .. 1f (فلتر تنعيم البشرة)
    val studioLighting: Float = 0.45f,     // 0f .. 1f (فلتر إضاءة استوديو)
    val hdSharpness: Float = 0.40f,        // 0f .. 1f (رفع الجودة والوضوح HD)
    val faceBrightness: Float = 0.15f,     // -0.5f .. 0.8f (تفتيح الوجه)
    val shadowLift: Float = 0.20f,         // 0f .. 1f (إزالة الظلال)
    val contrast: Float = 0.10f,           // -0.4f .. 0.6f (التباين)
    val saturation: Float = 0.05f,         // -0.6f .. 0.6f (الإشباع)
    val warmth: Float = 0f,                // -0.5f .. 0.5f (الدفء اللوني)
    val backgroundPreset: OfficialPhotoBackground = OfficialPhotoBackground.ORIGINAL,
    val backgroundTolerance: Float = 0.38f, // 0.10f .. 0.80f
    val isolationMode: PhotoIsolationMode = PhotoIsolationMode.NONE,
    val isolationStrength: Float = 0.68f,   // 0.15f .. 1.0f (شدة العزل / الضبابية)
    val isolationSensitivity: Float = 0.48f, // 0.10f .. 0.85f (دقة حدود العزل)
    val tiltDegrees: Float = 0f,           // -45f .. +45f (عجلة تعديل الميلان)
    val rotationDegrees: Int = 0,          // 0, 90, 180, 270
    val flipHorizontal: Boolean = false,   // انعكاس أفقي
    val targetSpecId: String = "photo_id_35x45",
    val targetRepeatCopies: Int = 6,
    val showBiometricGuides: Boolean = true
)

object PortraitStudioCatalog {

    val allAttireSpecs: List<OfficialAttireSpec> = listOf(
        // 1. Men's Official Attire (رجالي رسمي)
        OfficialAttireSpec(
            id = "men_black_suit_red_tie",
            title = "بدلة سوداء + ربطة حمراء",
            subtitle = "الزي الرسمي الأول للمعاملات والجوازات",
            category = AttireCategory.MEN,
            renderStyle = AttireRenderStyle.MEN_SUIT_TIE,
            primaryFabricColor = Color.rgb(24, 26, 30),
            secondaryFabricColor = Color.rgb(42, 46, 54),
            shirtColor = Color.rgb(250, 252, 255),
            tieOrAccentColor = Color.rgb(185, 28, 28)
        ),
        OfficialAttireSpec(
            id = "men_navy_suit_blue_tie",
            title = "بدلة كحلية + ربطة ملكية",
            subtitle = "كحلي دبلوماسي أنيق للمعاملات الرسمية",
            category = AttireCategory.MEN,
            renderStyle = AttireRenderStyle.MEN_SUIT_TIE,
            primaryFabricColor = Color.rgb(20, 38, 76),
            secondaryFabricColor = Color.rgb(32, 58, 108),
            shirtColor = Color.rgb(250, 252, 255),
            tieOrAccentColor = Color.rgb(29, 78, 216)
        ),
        OfficialAttireSpec(
            id = "men_charcoal_suit_gold_tie",
            title = "بدلة رمادية فحمية + ربطة داكنة",
            subtitle = "رمادي رسمي فخم للهويات والوثائق",
            category = AttireCategory.MEN,
            renderStyle = AttireRenderStyle.MEN_SUIT_TIE,
            primaryFabricColor = Color.rgb(52, 57, 66),
            secondaryFabricColor = Color.rgb(74, 80, 92),
            shirtColor = Color.rgb(250, 252, 255),
            tieOrAccentColor = Color.rgb(146, 106, 28)
        ),
        OfficialAttireSpec(
            id = "men_brown_suit_tie",
            title = "بدلة بنية كلاسيكية",
            subtitle = "بني رسمي دافئ مع قميص أبيض وربطة عنق",
            category = AttireCategory.MEN,
            renderStyle = AttireRenderStyle.MEN_SUIT_TIE,
            primaryFabricColor = Color.rgb(68, 44, 32),
            secondaryFabricColor = Color.rgb(94, 62, 46),
            shirtColor = Color.rgb(252, 250, 245),
            tieOrAccentColor = Color.rgb(153, 27, 27)
        ),
        OfficialAttireSpec(
            id = "men_white_shirt_no_tie",
            title = "قميص أبيض رسمي",
            subtitle = "قميص أبيض بياقة رسمية بدون ربطة عنق",
            category = AttireCategory.MEN,
            renderStyle = AttireRenderStyle.MEN_SHIRT_OPEN,
            primaryFabricColor = Color.rgb(246, 248, 252),
            secondaryFabricColor = Color.rgb(226, 232, 240),
            shirtColor = Color.rgb(252, 253, 255),
            tieOrAccentColor = Color.rgb(148, 163, 184)
        ),
        OfficialAttireSpec(
            id = "men_sky_shirt_no_tie",
            title = "قميص سماوي رسمي",
            subtitle = "قميص أزرق سماوي هادئ للمعاملات",
            category = AttireCategory.MEN,
            renderStyle = AttireRenderStyle.MEN_SHIRT_OPEN,
            primaryFabricColor = Color.rgb(214, 234, 252),
            secondaryFabricColor = Color.rgb(184, 214, 244),
            shirtColor = Color.rgb(235, 246, 255),
            tieOrAccentColor = Color.rgb(100, 145, 190)
        ),
        OfficialAttireSpec(
            id = "men_iraqi_bisht_formal",
            title = "بشت عراقي رسمي مذهّب",
            subtitle = "زي عربي رسمي (بشت أسود بطراز ذهبي وثوب أبيض)",
            category = AttireCategory.MEN,
            renderStyle = AttireRenderStyle.MEN_BISHT_TRADITIONAL,
            primaryFabricColor = Color.rgb(22, 22, 26),
            secondaryFabricColor = Color.rgb(38, 38, 44),
            shirtColor = Color.rgb(250, 250, 248),
            tieOrAccentColor = Color.rgb(212, 168, 56)
        ),

        // 2. Women's Official Attire (نسائي رسمي)
        OfficialAttireSpec(
            id = "women_black_hijab_blazer",
            title = "حجاب أسود رسمي + سترة",
            subtitle = "حجاب رسمي مرتب مع سترة سوداء وقميص أبيض",
            category = AttireCategory.WOMEN,
            renderStyle = AttireRenderStyle.WOMEN_HIJAB_BLAZER,
            primaryFabricColor = Color.rgb(24, 26, 32),
            secondaryFabricColor = Color.rgb(40, 44, 52),
            shirtColor = Color.rgb(250, 252, 255),
            tieOrAccentColor = Color.rgb(26, 28, 34),
            includesHeadHijab = true
        ),
        OfficialAttireSpec(
            id = "women_cream_hijab_navy_blazer",
            title = "حجاب أبيض/بيج + سترة كحلية",
            subtitle = "حجاب عاجي ناعم مع سترة كحلية رسمية",
            category = AttireCategory.WOMEN,
            renderStyle = AttireRenderStyle.WOMEN_HIJAB_BLAZER,
            primaryFabricColor = Color.rgb(22, 42, 82),
            secondaryFabricColor = Color.rgb(36, 62, 112),
            shirtColor = Color.rgb(252, 250, 245),
            tieOrAccentColor = Color.rgb(242, 236, 224),
            includesHeadHijab = true
        ),
        OfficialAttireSpec(
            id = "women_maroon_hijab_black_blazer",
            title = "حجاب عنابي رسمي + سترة",
            subtitle = "حجاب عنابي أنيق مع سترة رسمية للمعاملات",
            category = AttireCategory.WOMEN,
            renderStyle = AttireRenderStyle.WOMEN_HIJAB_BLAZER,
            primaryFabricColor = Color.rgb(28, 30, 36),
            secondaryFabricColor = Color.rgb(46, 50, 58),
            shirtColor = Color.rgb(250, 250, 252),
            tieOrAccentColor = Color.rgb(122, 24, 42),
            includesHeadHijab = true
        ),
        OfficialAttireSpec(
            id = "women_iraqi_abaya_hijab",
            title = "عباءة وحجاب عراقي رسمي",
            subtitle = "زي رسمي محتشم كامل للهويات والجوازات",
            category = AttireCategory.WOMEN,
            renderStyle = AttireRenderStyle.WOMEN_IRAQI_ABAYA,
            primaryFabricColor = Color.rgb(18, 20, 24),
            secondaryFabricColor = Color.rgb(34, 36, 42),
            shirtColor = Color.rgb(28, 30, 36),
            tieOrAccentColor = Color.rgb(20, 22, 28),
            includesHeadHijab = true
        ),
        OfficialAttireSpec(
            id = "women_black_blazer_white_blouse",
            title = "سترة نسائية سوداء + قميص أبيض",
            subtitle = "سترة رسمية نسائية أنيقة بدون غطاء رأس",
            category = AttireCategory.WOMEN,
            renderStyle = AttireRenderStyle.WOMEN_BLAZER_OPEN,
            primaryFabricColor = Color.rgb(26, 28, 34),
            secondaryFabricColor = Color.rgb(46, 50, 60),
            shirtColor = Color.rgb(250, 252, 255),
            tieOrAccentColor = Color.rgb(212, 175, 55)
        ),
        OfficialAttireSpec(
            id = "women_navy_blazer_pearl",
            title = "سترة نسائية كحلية رسمية",
            subtitle = "سترة كحلية مع قميص أبيض رسمي للموظفات والمعاملات",
            category = AttireCategory.WOMEN,
            renderStyle = AttireRenderStyle.WOMEN_BLAZER_OPEN,
            primaryFabricColor = Color.rgb(22, 44, 86),
            secondaryFabricColor = Color.rgb(38, 66, 118),
            shirtColor = Color.rgb(252, 253, 255),
            tieOrAccentColor = Color.rgb(226, 232, 240)
        ),
        OfficialAttireSpec(
            id = "women_white_formal_blouse",
            title = "قميص نسائي أبيض بياقة رسمية",
            subtitle = "بلوزة رسمية بيضاء بياقة مغلقة أنيقة",
            category = AttireCategory.WOMEN,
            renderStyle = AttireRenderStyle.WOMEN_MODEST_BLOUSE,
            primaryFabricColor = Color.rgb(248, 250, 252),
            secondaryFabricColor = Color.rgb(226, 232, 240),
            shirtColor = Color.rgb(255, 255, 255),
            tieOrAccentColor = Color.rgb(30, 58, 138)
        ),

        // 3. Children & School Attire (أطفال ومدارس)
        OfficialAttireSpec(
            id = "kids_boys_school_uniform",
            title = "زي مدرسي أولاد (كحلي وأبيض)",
            subtitle = "سترة كحلية مدرسية مع قميص أبيض وربطة عنق",
            category = AttireCategory.CHILDREN,
            renderStyle = AttireRenderStyle.KIDS_BOYS_SCHOOL,
            primaryFabricColor = Color.rgb(24, 48, 96),
            secondaryFabricColor = Color.rgb(38, 68, 128),
            shirtColor = Color.rgb(252, 254, 255),
            tieOrAccentColor = Color.rgb(185, 28, 28)
        ),
        OfficialAttireSpec(
            id = "kids_boys_suit_bowtie",
            title = "بدلة أطفال رسمية + بابيون",
            subtitle = "بدلة أطفال أنيقة للمعاملات والجوازات",
            category = AttireCategory.CHILDREN,
            renderStyle = AttireRenderStyle.KIDS_BOYS_BOWTIE_SUIT,
            primaryFabricColor = Color.rgb(28, 32, 40),
            secondaryFabricColor = Color.rgb(48, 54, 66),
            shirtColor = Color.rgb(252, 253, 255),
            tieOrAccentColor = Color.rgb(190, 24, 45)
        ),
        OfficialAttireSpec(
            id = "kids_boys_white_shirt",
            title = "قميص أطفال أبيض رسمي",
            subtitle = "قميص أبيض مرتب لصور البطاقة الموحدة والمدارس",
            category = AttireCategory.CHILDREN,
            renderStyle = AttireRenderStyle.KIDS_BOYS_SHIRT,
            primaryFabricColor = Color.rgb(246, 249, 255),
            secondaryFabricColor = Color.rgb(219, 234, 254),
            shirtColor = Color.rgb(255, 255, 255),
            tieOrAccentColor = Color.rgb(59, 130, 246)
        ),
        OfficialAttireSpec(
            id = "kids_girls_school_uniform",
            title = "زي مدرسي بنات (صديرية وقميص)",
            subtitle = "صديرية مدرسية كحلية مع قميص أبيض وشريط عنق",
            category = AttireCategory.CHILDREN,
            renderStyle = AttireRenderStyle.KIDS_GIRLS_SCHOOL_PINAFORE,
            primaryFabricColor = Color.rgb(24, 46, 92),
            secondaryFabricColor = Color.rgb(40, 68, 126),
            shirtColor = Color.rgb(253, 254, 255),
            tieOrAccentColor = Color.rgb(219, 39, 119)
        ),
        OfficialAttireSpec(
            id = "kids_girls_white_hijab_school",
            title = "حجاب مدرسي أبيض للبنات + زي مدرسي",
            subtitle = "حجاب أبيض مرتب للطالبات مع الصديرية الكحلية",
            category = AttireCategory.CHILDREN,
            renderStyle = AttireRenderStyle.KIDS_GIRLS_SCHOOL_HIJAB,
            primaryFabricColor = Color.rgb(24, 46, 92),
            secondaryFabricColor = Color.rgb(40, 68, 126),
            shirtColor = Color.rgb(252, 253, 255),
            tieOrAccentColor = Color.rgb(248, 250, 252),
            includesHeadHijab = true
        ),
        OfficialAttireSpec(
            id = "kids_girls_formal_collar",
            title = "ياقة أطفال رسمية للبنات",
            subtitle = "زي أطفال رسمي بياقة دائرية للمعاملات والجواز",
            category = AttireCategory.CHILDREN,
            renderStyle = AttireRenderStyle.KIDS_GIRLS_PETER_PAN,
            primaryFabricColor = Color.rgb(244, 232, 248),
            secondaryFabricColor = Color.rgb(226, 206, 238),
            shirtColor = Color.rgb(255, 255, 255),
            tieOrAccentColor = Color.rgb(168, 85, 247)
        )
    )

    fun byCategory(category: AttireCategory): List<OfficialAttireSpec> {
        return allAttireSpecs.filter { it.category == category }
    }
}

data class DetectedPortraitGeometry(
    val faceFound: Boolean,
    val faceCenterXNorm: Float,
    val faceCenterYNorm: Float,
    val eyeDistanceNorm: Float,
    val chinYNorm: Float
)

object PortraitStudioEngine {

    /**
     * Automatically detects the person's face & neck position using Android's FaceDetector
     * with a smart skin-cluster fallback so Auto-Fit ("التلبيس التلقائي") always places
     * the suit/shirt/hijab/kids uniform accurately on the person!
     */
    suspend fun detectFaceAndComputeAutoPlacement(
        source: Bitmap,
        attire: OfficialAttireSpec?
    ): Pair<DetectedPortraitGeometry, AttirePlacementState> = withContext(Dispatchers.Default) {
        val geometry = detectPortraitGeometryInternal(source)
        val placement = computePlacementFromGeometry(geometry, attire)
        geometry to placement
    }

    private fun detectPortraitGeometryInternal(source: Bitmap): DetectedPortraitGeometry {
        val maxAnalysis = 400
        val scale = min(1f, maxAnalysis.toFloat() / max(source.width, source.height).toFloat())
        // FaceDetector requires even width and RGB_565 config
        var w = max(32, (source.width * scale).roundToInt())
        if (w % 2 != 0) w += 1
        val h = max(32, (source.height * scale).roundToInt())

        val rgb565 = Bitmap.createBitmap(w, h, Bitmap.Config.RGB_565)
        val canvas = Canvas(rgb565)
        canvas.drawBitmap(source, null, RectF(0f, 0f, w.toFloat(), h.toFloat()), null)

        val faces = arrayOfNulls<FaceDetector.Face>(3)
        val detector = FaceDetector(w, h, faces.size)
        val foundCount = detector.findFaces(rgb565, faces)

        if (foundCount > 0) {
            val bestFace = faces.filterNotNull().maxByOrNull { it.eyesDistance() }
            if (bestFace != null && bestFace.eyesDistance() > 6f) {
                val mid = PointF()
                bestFace.getMidPoint(mid)
                val cx = (mid.x / w.toFloat()).coerceIn(0.2f, 0.8f)
                val cy = (mid.y / h.toFloat()).coerceIn(0.15f, 0.72f)
                val eyeDist = (bestFace.eyesDistance() / w.toFloat()).coerceIn(0.08f, 0.42f)
                val chinY = (cy + eyeDist * 1.24f).coerceIn(0.32f, 0.84f)
                return DetectedPortraitGeometry(
                    faceFound = true,
                    faceCenterXNorm = cx,
                    faceCenterYNorm = cy,
                    eyeDistanceNorm = eyeDist,
                    chinYNorm = chinY
                )
            }
        }

        // Smart skin-tone & head silhouette fallback if FaceDetector didn't lock onto eyes
        val argb = Bitmap.createScaledBitmap(source, w, h, true)
        val pixels = IntArray(w * h)
        argb.getPixels(pixels, 0, w, 0, 0, w, h)

        var sumX = 0f
        var sumY = 0f
        var minX = w
        var maxX = 0
        var maxY = 0
        var skinCount = 0

        val searchTop = (h * 0.10f).toInt()
        val searchBottom = (h * 0.72f).toInt()
        val searchLeft = (w * 0.15f).toInt()
        val searchRight = (w * 0.85f).toInt()

        for (y in searchTop until searchBottom) {
            for (x in searchLeft until searchRight) {
                val c = pixels[y * w + x]
                val r = Color.red(c)
                val g = Color.green(c)
                val b = Color.blue(c)
                // Broad human skin-tone heuristic in RGB
                val isSkin = r > 85 && g > 40 && b > 20 &&
                    (r - g) >= 10 && r > b && (max(max(r, g), b) - min(min(r, g), b)) > 15
                if (isSkin) {
                    sumX += x
                    sumY += y
                    if (x < minX) minX = x
                    if (x > maxX) maxX = x
                    if (y > maxY) maxY = y
                    skinCount++
                }
            }
        }

        if (skinCount > (w * h * 0.015f)) {
            val cx = (sumX / skinCount / w.toFloat()).coerceIn(0.28f, 0.72f)
            val cy = (sumY / skinCount / h.toFloat()).coerceIn(0.24f, 0.56f)
            val headSpan = ((maxX - minX).toFloat() / w.toFloat()).coerceIn(0.20f, 0.58f)
            val eyeDist = (headSpan * 0.42f).coerceIn(0.11f, 0.28f)
            val chinY = (cy + eyeDist * 1.22f).coerceIn(0.42f, 0.78f)
            return DetectedPortraitGeometry(
                faceFound = true,
                faceCenterXNorm = cx,
                faceCenterYNorm = cy,
                eyeDistanceNorm = eyeDist,
                chinYNorm = chinY
            )
        }

        // Standard ID portrait default geometry
        return DetectedPortraitGeometry(
            faceFound = false,
            faceCenterXNorm = 0.50f,
            faceCenterYNorm = 0.38f,
            eyeDistanceNorm = 0.16f,
            chinYNorm = 0.58f
        )
    }

    fun computePlacementFromGeometry(
        geometry: DetectedPortraitGeometry,
        attire: OfficialAttireSpec?
    ): AttirePlacementState {
        val offsetX = (geometry.faceCenterXNorm - 0.5f).coerceIn(-0.35f, 0.35f)
        // Base eyeDistance for a standard portrait is ~0.16f
        val computedScale = (geometry.eyeDistanceNorm / 0.16f).coerceIn(0.70f, 1.48f)

        return if (attire?.includesHeadHijab == true) {
            // Align hijab face opening with faceCenterYNorm
            val targetFaceY = 0.40f
            val offsetY = (geometry.faceCenterYNorm - targetFaceY).coerceIn(-0.30f, 0.32f)
            AttirePlacementState(
                offsetXNorm = offsetX,
                offsetYNorm = offsetY,
                scale = computedScale,
                shoulderWidthScale = 1.0f,
                verticalHeightScale = 1.0f,
                rotationDegrees = 0f,
                attireBrightness = 0f
            )
        } else {
            // Align collar V-neck with chinYNorm (default collar anchor sits at Y = 0.60f of canvas)
            val defaultCollarY = 0.60f
            val offsetY = (geometry.chinYNorm - defaultCollarY).coerceIn(-0.32f, 0.32f)
            val childScaleFactor = if (attire?.category == AttireCategory.CHILDREN) 0.94f else 1.0f
            AttirePlacementState(
                offsetXNorm = offsetX,
                offsetYNorm = offsetY,
                scale = (computedScale * childScaleFactor).coerceIn(0.65f, 1.50f),
                shoulderWidthScale = 1.0f,
                verticalHeightScale = 1.0f,
                rotationDegrees = 0f,
                attireBrightness = 0f
            )
        }
    }

    /**
     * Renders the complete studio portrait with:
     * 1. Official Iraqi Background replacement (White, Light Blue, Red, Gray, Sky) if selected
     * 2. Portrait Skin Smoothing & Blemish Softening
     * 3. Face Brightening, Shadow Lift, Contrast, Saturation, Warmth
     * 4. HD Super-Sharpening & Detail Enhancement
     * 5. Official Attire Overlay (Men, Women, Children) with realistic shading and collar/hijab fitting
     */
    suspend fun renderStudioPortrait(
        source: Bitmap,
        state: PhotoStudioAdjustmentState,
        previewMaxDim: Int = 960
    ): Bitmap = withContext(Dispatchers.Default) {
        val maxSide = max(source.width, source.height)
        val scaledSource = if (maxSide > previewMaxDim) {
            val ratio = previewMaxDim.toFloat() / maxSide.toFloat()
            Bitmap.createScaledBitmap(
                source,
                max(1, (source.width * ratio).roundToInt()),
                max(1, (source.height * ratio).roundToInt()),
                true
            )
        } else {
            source
        }

        // Step 0: Precision Tilt Wheel, 90° Rotation & Horizontal Flip Transform
        val workingSource = ImageProcessor.applyGeometryTransform(
            source = scaledSource,
            rotationDegrees = state.rotationDegrees,
            tiltDegrees = state.tiltDegrees,
            flipHorizontal = state.flipHorizontal
        )

        val w = workingSource.width
        val h = workingSource.height
        var pixels = IntArray(w * h)
        workingSource.getPixels(pixels, 0, w, 0, 0, w, h)

        // Step 1: Subject Isolation (عزل الصورة) OR Official Solid Background Replacement
        if (state.isolationMode != PhotoIsolationMode.NONE) {
            pixels = applyPhotoSubjectIsolation(
                pixels = pixels,
                w = w,
                h = h,
                mode = state.isolationMode,
                strength = state.isolationStrength,
                sensitivity = state.isolationSensitivity
            )
        } else {
            val bgColor = state.backgroundPreset.colorInt
            if (bgColor != null) {
                pixels = applyOfficialBackgroundReplacement(
                    pixels = pixels,
                    w = w,
                    h = h,
                    targetBgColor = bgColor,
                    tolerance = state.backgroundTolerance
                )
            }
        }

        // Step 2: Skin Smoothing (Selective Edge-Preserving Portrait Retouch - تنعيم البشرة)
        if (state.skinSmoothness > 0.02f) {
            pixels = applySelectiveSkinSmoothing(
                pixels = pixels,
                w = w,
                h = h,
                strength = state.skinSmoothness.coerceIn(0f, 1f)
            )
        }

        // Step 2.5: Studio Portrait Lighting (إضاءة استوديو احترافية للوجه والهوية)
        if (state.studioLighting > 0.02f) {
            pixels = applyStudioPortraitLighting(
                pixels = pixels,
                w = w,
                h = h,
                strength = state.studioLighting.coerceIn(0f, 1f)
            )
        }

        // Step 3: Shadow Lift & Face Brightening + Warmth
        if (abs(state.faceBrightness) > 0.01f || state.shadowLift > 0.01f || abs(state.warmth) > 0.01f) {
            pixels = applyLightingAndShadowLift(
                pixels = pixels,
                w = w,
                h = h,
                faceBrightness = state.faceBrightness,
                shadowLift = state.shadowLift,
                warmth = state.warmth
            )
        }

        // Step 4: HD Detail Sharpening (Unsharp Mask on Luminance)
        if (state.hdSharpness > 0.02f) {
            pixels = applyHdUnsharpMask(
                pixels = pixels,
                w = w,
                h = h,
                amount = state.hdSharpness.coerceIn(0f, 1f)
            )
        }

        val baseProcessed = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        baseProcessed.setPixels(pixels, 0, w, 0, 0, w, h)

        // Step 5: Global Contrast & Saturation via ColorMatrix + Attire Overlay Canvas
        val finalBitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(finalBitmap)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        if (abs(state.contrast) > 0.01f || abs(state.saturation) > 0.01f) {
            val satMatrix = ColorMatrix().apply {
                setSaturation((1f + state.saturation).coerceIn(0f, 2f))
            }
            val c = (1f + state.contrast).coerceIn(0.5f, 1.8f)
            val translate = (1f - c) * 128f
            val contrastMatrix = ColorMatrix(
                floatArrayOf(
                    c, 0f, 0f, 0f, translate,
                    0f, c, 0f, 0f, translate,
                    0f, 0f, c, 0f, translate,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            satMatrix.postConcat(contrastMatrix)
            paint.colorFilter = ColorMatrixColorFilter(satMatrix)
        }
        canvas.drawBitmap(baseProcessed, 0f, 0f, paint)

        // Step 6: Draw Official Attire Overlay (Men / Women / Children)
        val attire = state.selectedAttire
        if (attire != null && attire.category != AttireCategory.NONE) {
            drawOfficialAttireOnCanvas(
                canvas = canvas,
                canvasWidth = w.toFloat(),
                canvasHeight = h.toFloat(),
                attire = attire,
                placement = state.attirePlacement
            )
        }

        finalBitmap
    }

    /**
     * Flood-fills / segments the outer background from the top/left/right borders
     * with soft edge feathering so the person's face & hair blend naturally onto the
     * official White, Blue, or Red Iraqi transaction background.
     */
    private fun applyOfficialBackgroundReplacement(
        pixels: IntArray,
        w: Int,
        h: Int,
        targetBgColor: Int,
        tolerance: Float
    ): IntArray {
        val out = pixels.copyOf()

        // Sample average border color from top-left, top-right, and top edge
        var sumR = 0L
        var sumG = 0L
        var sumB = 0L
        var count = 0L

        val borderDepth = max(2, min(w, h) / 25)
        for (y in 0 until borderDepth) {
            for (x in 0 until w step 2) {
                val c = pixels[y * w + x]
                sumR += Color.red(c)
                sumG += Color.green(c)
                sumB += Color.blue(c)
                count++
            }
        }
        for (y in borderDepth until (h * 0.45f).toInt() step 2) {
            for (x in 0 until borderDepth) {
                val cL = pixels[y * w + x]
                val cR = pixels[y * w + (w - 1 - x)]
                sumR += Color.red(cL) + Color.red(cR)
                sumG += Color.green(cL) + Color.green(cR)
                sumB += Color.blue(cL) + Color.blue(cR)
                count += 2
            }
        }

        val bgR = (sumR / max(1L, count)).toInt()
        val bgG = (sumG / max(1L, count)).toInt()
        val bgB = (sumB / max(1L, count)).toInt()

        val targetR = Color.red(targetBgColor)
        val targetG = Color.green(targetBgColor)
        val targetB = Color.blue(targetBgColor)

        val maxDist = 45f + tolerance * 175f
        val featherRange = 36f

        val centerProtectedX = w * 0.5f
        val centerProtectedY = h * 0.44f
        val faceProtectRx = w * 0.23f
        val faceProtectRy = h * 0.24f

        for (y in 0 until h) {
            // Scan from left edge inward and right edge inward + top downward
            for (x in 0 until w) {
                // Protect the inner face core oval from accidental background replacement
                val dx = (x - centerProtectedX) / faceProtectRx
                val dy = (y - centerProtectedY) / faceProtectRy
                val radialFaceDist = dx * dx + dy * dy
                if (radialFaceDist < 0.78f) continue

                val idx = y * w + x
                val c = pixels[idx]
                val r = Color.red(c)
                val g = Color.green(c)
                val b = Color.blue(c)

                val colorDist = sqrt(
                    ((r - bgR) * (r - bgR) +
                        (g - bgG) * (g - bgG) +
                        (b - bgB) * (b - bgB)).toFloat()
                )

                val edgeFactor = if (radialFaceDist < 1.15f) {
                    ((radialFaceDist - 0.78f) / 0.37f).coerceIn(0f, 1f)
                } else {
                    1f
                }

                if (colorDist < maxDist) {
                    val rawAlpha = if (colorDist < maxDist - featherRange) {
                        1f
                    } else {
                        1f - ((colorDist - (maxDist - featherRange)) / featherRange).coerceIn(0f, 1f)
                    }
                    val blend = (rawAlpha * edgeFactor).coerceIn(0f, 1f)
                    val nr = (r * (1f - blend) + targetR * blend).roundToInt().coerceIn(0, 255)
                    val ng = (g * (1f - blend) + targetG * blend).roundToInt().coerceIn(0, 255)
                    val nb = (b * (1f - blend) + targetB * blend).roundToInt().coerceIn(0, 255)
                    out[idx] = Color.argb(255, nr, ng, nb)
                }
            }
        }

        return out
    }

    /**
     * Subject & Background Isolation Engine («ميزة عزل الصورة»):
     * Computes a smooth edge-preserving foreground/background probability mask using border
     * color modeling, edge-connected flood guidance, and portrait silhouette prior, then applies:
     * - PORTRAIT_BOKEH: Natural creamy DSLR background blur while keeping the subject razor-sharp
     * - COLOR_POP_BW_BG: Vivid color subject over soft monochrome background
     * - STUDIO_DARK_VIGNETTE: Darkened & softly blurred luxury portrait backdrop
     * - TRANSPARENT_CUTOUT: True alpha-feathered PNG subject cutout
     */
    private fun applyPhotoSubjectIsolation(
        pixels: IntArray,
        w: Int,
        h: Int,
        mode: PhotoIsolationMode,
        strength: Float,
        sensitivity: Float
    ): IntArray {
        val clampedStrength = strength.coerceIn(0.10f, 1.0f)
        val clampedSens = sensitivity.coerceIn(0.10f, 0.85f)
        val bgMask = computeSubjectBackgroundMask(pixels, w, h, clampedSens)

        val out = pixels.copyOf()
        when (mode) {
            PhotoIsolationMode.NONE -> return out

            PhotoIsolationMode.PORTRAIT_BOKEH -> {
                val radius = max(3, (min(w, h) * 0.012f + clampedStrength * min(w, h) * 0.026f).roundToInt().coerceIn(3, 22))
                val blurred = fastSeparableBoxBlur(pixels, w, h, radius)
                for (i in pixels.indices) {
                    val m = (bgMask[i] * (0.55f + 0.45f * clampedStrength)).coerceIn(0f, 1f)
                    if (m <= 0.01f) continue
                    val orig = pixels[i]
                    val blr = blurred[i]
                    val r = (Color.red(orig) * (1f - m) + Color.red(blr) * m).roundToInt().coerceIn(0, 255)
                    val g = (Color.green(orig) * (1f - m) + Color.green(blr) * m).roundToInt().coerceIn(0, 255)
                    val b = (Color.blue(orig) * (1f - m) + Color.blue(blr) * m).roundToInt().coerceIn(0, 255)
                    out[i] = Color.argb(255, r, g, b)
                }
            }

            PhotoIsolationMode.COLOR_POP_BW_BG -> {
                val radius = max(2, (min(w, h) * 0.008f * clampedStrength).roundToInt().coerceIn(2, 10))
                val softBg = fastSeparableBoxBlur(pixels, w, h, radius)
                for (i in pixels.indices) {
                    val m = (bgMask[i] * clampedStrength).coerceIn(0f, 1f)
                    if (m <= 0.01f) continue
                    val orig = pixels[i]
                    val blr = softBg[i]
                    val gray = (0.299f * Color.red(blr) + 0.587f * Color.green(blr) + 0.114f * Color.blue(blr))
                        .roundToInt().coerceIn(0, 255)
                    val r = (Color.red(orig) * (1f - m) + gray * m).roundToInt().coerceIn(0, 255)
                    val g = (Color.green(orig) * (1f - m) + gray * m).roundToInt().coerceIn(0, 255)
                    val b = (Color.blue(orig) * (1f - m) + gray * m).roundToInt().coerceIn(0, 255)
                    out[i] = Color.argb(255, r, g, b)
                }
            }

            PhotoIsolationMode.STUDIO_DARK_VIGNETTE -> {
                val radius = max(3, (min(w, h) * 0.016f * clampedStrength).roundToInt().coerceIn(3, 16))
                val blurred = fastSeparableBoxBlur(pixels, w, h, radius)
                val darkFactor = (1f - 0.72f * clampedStrength).coerceIn(0.16f, 0.85f)
                for (i in pixels.indices) {
                    val m = bgMask[i].coerceIn(0f, 1f)
                    if (m <= 0.01f) continue
                    val orig = pixels[i]
                    val blr = blurred[i]
                    val dr = (Color.red(blr) * darkFactor).roundToInt()
                    val dg = (Color.green(blr) * darkFactor).roundToInt()
                    val db = (Color.blue(blr) * darkFactor).roundToInt()
                    val r = (Color.red(orig) * (1f - m) + dr * m).roundToInt().coerceIn(0, 255)
                    val g = (Color.green(orig) * (1f - m) + dg * m).roundToInt().coerceIn(0, 255)
                    val b = (Color.blue(orig) * (1f - m) + db * m).roundToInt().coerceIn(0, 255)
                    out[i] = Color.argb(255, r, g, b)
                }
            }

            PhotoIsolationMode.TRANSPARENT_CUTOUT -> {
                for (i in pixels.indices) {
                    val m = bgMask[i].coerceIn(0f, 1f)
                    val orig = pixels[i]
                    // Crisp foreground with smoothly feathered transparent edges
                    val alpha = ((1f - m * clampedStrength) * 255f).roundToInt().coerceIn(0, 255)
                    val finalAlpha = if (alpha < 26) 0 else if (alpha > 232) 255 else alpha
                    out[i] = Color.argb(finalAlpha, Color.red(orig), Color.green(orig), Color.blue(orig))
                }
            }
        }
        return out
    }

    /**
     * Computes per-pixel background weight [0f = pure subject, 1f = pure background]
     * using border color sampling + portrait silhouette prior + fast 3x3 mask feathering.
     */
    private fun computeSubjectBackgroundMask(
        pixels: IntArray,
        w: Int,
        h: Int,
        sensitivity: Float
    ): FloatArray {
        val mask = FloatArray(w * h)

        // Sample upper-left, upper-right, and top-center backdrop colors separately to handle gradients
        val border = max(2, min(w, h) / 22)
        var leftR = 0L; var leftG = 0L; var leftB = 0L; var leftN = 0L
        var rightR = 0L; var rightG = 0L; var rightB = 0L; var rightN = 0L
        var topR = 0L; var topG = 0L; var topB = 0L; var topN = 0L

        for (y in 0 until border) {
            for (x in 0 until w step 2) {
                val c = pixels[y * w + x]
                topR += Color.red(c); topG += Color.green(c); topB += Color.blue(c); topN++
            }
        }
        for (y in border until (h * 0.65f).toInt() step 2) {
            for (x in 0 until border) {
                val cl = pixels[y * w + x]
                leftR += Color.red(cl); leftG += Color.green(cl); leftB += Color.blue(cl); leftN++
                val cr = pixels[y * w + (w - 1 - x)]
                rightR += Color.red(cr); rightG += Color.green(cr); rightB += Color.blue(cr); rightN++
            }
        }

        val tR = (topR / max(1L, topN)).toInt()
        val tG = (topG / max(1L, topN)).toInt()
        val tB = (topB / max(1L, topN)).toInt()
        val lR = (leftR / max(1L, leftN)).toInt()
        val lG = (leftG / max(1L, leftN)).toInt()
        val lB = (leftB / max(1L, leftN)).toInt()
        val rR = (rightR / max(1L, rightN)).toInt()
        val rG = (rightG / max(1L, rightN)).toInt()
        val rB = (rightB / max(1L, rightN)).toInt()

        val colorCutoff = 48f + sensitivity * 165f
        val feather = 42f

        val cx = w * 0.50f
        val headCy = h * 0.38f
        val headRx = w * 0.24f
        val headRy = h * 0.25f
        val torsoCy = h * 0.84f
        val torsoRx = w * 0.36f
        val torsoRy = h * 0.34f

        for (y in 0 until h) {
            val row = y * w
            val normY = y.toFloat() / max(1, h - 1)
            for (x in 0 until w) {
                val normX = x.toFloat() / max(1, w - 1)

                // Portrait subject prior: Head oval + Shoulders/Torso dome
                val hdx = (x - cx) / headRx
                val hdy = (y - headCy) / headRy
                val headDist = hdx * hdx + hdy * hdy

                val tdx = (x - cx) / torsoRx
                val tdy = (y - torsoCy) / torsoRy
                val torsoDist = tdx * tdx + tdy * tdy

                val subjectDist = min(headDist, torsoDist)
                if (subjectDist < 0.72f) {
                    mask[row + x] = 0f
                    continue
                }

                // Spatial prior ramps smoothly outside the central silhouette
                val spatialPrior = ((subjectDist - 0.72f) / 0.85f).coerceIn(0f, 1f)

                val c = pixels[row + x]
                val r = Color.red(c)
                val g = Color.green(c)
                val b = Color.blue(c)

                // Compare against the nearest backdrop sample (top / left / right)
                val dTop = sqrt(((r - tR) * (r - tR) + (g - tG) * (g - tG) + (b - tB) * (b - tB)).toFloat())
                val dSide = if (normX < 0.5f) {
                    sqrt(((r - lR) * (r - lR) + (g - lG) * (g - lG) + (b - lB) * (b - lB)).toFloat())
                } else {
                    sqrt(((r - rR) * (r - rR) + (g - rG) * (g - rG) + (b - rB) * (b - rB)).toFloat())
                }
                val bestDist = min(dTop, dSide)

                val colorBgProb = if (bestDist < colorCutoff - feather) {
                    1f
                } else if (bestDist < colorCutoff) {
                    1f - ((bestDist - (colorCutoff - feather)) / feather).coerceIn(0f, 1f)
                } else {
                    0f
                }

                // Combine color similarity with spatial portrait prior (stronger near outer frame edges)
                val edgeBoost = if (normX < 0.14f || normX > 0.86f || normY < 0.10f) 0.35f else 0f
                val combined = (colorBgProb * 0.82f + (spatialPrior * (0.28f + edgeBoost))).coerceIn(0f, 1f)
                mask[row + x] = (combined * spatialPrior.coerceAtLeast(colorBgProb * 0.85f)).coerceIn(0f, 1f)
            }
        }

        // Smooth mask with a fast 2-pass separable box filter for velvety halo-free edges
        val smoothR = max(2, min(w, h) / 90)
        return smoothFloatMask(mask, w, h, smoothR)
    }

    private fun smoothFloatMask(mask: FloatArray, w: Int, h: Int, radius: Int): FloatArray {
        val temp = FloatArray(w * h)
        val out = FloatArray(w * h)
        val div = (radius * 2 + 1).toFloat()

        // Horizontal pass
        for (y in 0 until h) {
            val row = y * w
            var sum = 0f
            for (k in -radius..radius) {
                sum += mask[row + k.coerceIn(0, w - 1)]
            }
            for (x in 0 until w) {
                temp[row + x] = sum / div
                val nextX = (x + radius + 1).coerceIn(0, w - 1)
                val prevX = (x - radius).coerceIn(0, w - 1)
                sum += mask[row + nextX] - mask[row + prevX]
            }
        }

        // Vertical pass
        for (x in 0 until w) {
            var sum = 0f
            for (k in -radius..radius) {
                sum += temp[k.coerceIn(0, h - 1) * w + x]
            }
            for (y in 0 until h) {
                out[y * w + x] = sum / div
                val nextY = (y + radius + 1).coerceIn(0, h - 1)
                val prevY = (y - radius).coerceIn(0, h - 1)
                sum += temp[nextY * w + x] - temp[prevY * w + x]
            }
        }
        return out
    }

    /**
     * Fast O(N) 2-pass separable box blur approximating smooth Gaussian portrait bokeh.
     */
    private fun fastSeparableBoxBlur(pixels: IntArray, w: Int, h: Int, radius: Int): IntArray {
        var current = pixels.copyOf()
        val temp = IntArray(w * h)
        val div = radius * 2 + 1

        repeat(2) {
            // Horizontal pass
            for (y in 0 until h) {
                val row = y * w
                var sr = 0; var sg = 0; var sb = 0
                for (k in -radius..radius) {
                    val c = current[row + k.coerceIn(0, w - 1)]
                    sr += Color.red(c); sg += Color.green(c); sb += Color.blue(c)
                }
                for (x in 0 until w) {
                    temp[row + x] = Color.argb(255, sr / div, sg / div, sb / div)
                    val addC = current[row + (x + radius + 1).coerceIn(0, w - 1)]
                    val subC = current[row + (x - radius).coerceIn(0, w - 1)]
                    sr += Color.red(addC) - Color.red(subC)
                    sg += Color.green(addC) - Color.green(subC)
                    sb += Color.blue(addC) - Color.blue(subC)
                }
            }
            // Vertical pass
            for (x in 0 until w) {
                var sr = 0; var sg = 0; var sb = 0
                for (k in -radius..radius) {
                    val c = temp[k.coerceIn(0, h - 1) * w + x]
                    sr += Color.red(c); sg += Color.green(c); sb += Color.blue(c)
                }
                for (y in 0 until h) {
                    current[y * w + x] = Color.argb(255, sr / div, sg / div, sb / div)
                    val addC = temp[(y + radius + 1).coerceIn(0, h - 1) * w + x]
                    val subC = temp[(y - radius).coerceIn(0, h - 1) * w + x]
                    sr += Color.red(addC) - Color.red(subC)
                    sg += Color.green(addC) - Color.green(subC)
                    sb += Color.blue(addC) - Color.blue(subC)
                }
            }
        }
        return current
    }

    /**
     * Selective edge-preserving skin smoothing filter (فلتر تنعيم البشرة):
     * Detects skin-toned pixels in RGB + YCbCr space and applies a two-scale bilateral kernel
     * where local gradient is low (blemishes/pores/unevenness) while keeping high-contrast
     * facial features (eyes, eyelashes, eyebrows, lips, glasses, hair) 100% sharp.
     */
    fun applySelectiveSkinSmoothing(
        pixels: IntArray,
        w: Int,
        h: Int,
        strength: Float
    ): IntArray {
        val clamped = strength.coerceIn(0f, 1f)
        if (clamped <= 0.01f) return pixels
        val out = pixels.copyOf()
        val rSmall = max(1, (min(w, h) * 0.005f).roundToInt().coerceIn(1, 3))
        val rLarge = max(2, (min(w, h) * 0.011f).roundToInt().coerceIn(2, 6))
        val colorThreshold = (26 + (clamped * 44).roundToInt())
        val blendWeight = (clamped * 0.84f).coerceIn(0f, 0.86f)

        val offsets = intArrayOf(
            -rSmall, 0, rSmall, 0, 0, -rSmall, 0, rSmall,
            -rSmall, -rSmall, rSmall, -rSmall, -rSmall, rSmall, rSmall, rSmall,
            -rLarge, 0, rLarge, 0, 0, -rLarge, 0, rLarge,
            -rLarge, -rLarge, rLarge, -rLarge, -rLarge, rLarge, rLarge, rLarge
        )

        for (y in rLarge until (h - rLarge)) {
            val rowOffset = y * w
            for (x in rLarge until (w - rLarge)) {
                val idx = rowOffset + x
                val center = pixels[idx]
                val cr = Color.red(center)
                val cg = Color.green(center)
                val cb = Color.blue(center)

                // Combined RGB + YCbCr human skin-tone detection
                val yLum = 0.299f * cr + 0.587f * cg + 0.114f * cb
                val cbChroma = 128f - 0.168736f * cr - 0.331264f * cg + 0.5f * cb
                val crChroma = 128f + 0.5f * cr - 0.418688f * cg - 0.081312f * cb
                val isSkinYCbCr = yLum > 45f && cbChroma in 74f..132f && crChroma in 130f..178f
                val isSkinRgb = cr > 70 && cg > 35 && cb > 18 && cr >= cg && (cr - cb) > 8
                if (!isSkinYCbCr && !isSkinRgb) continue

                var sumR = cr * 3
                var sumG = cg * 3
                var sumB = cb * 3
                var totalW = 3

                var i = 0
                while (i < offsets.size) {
                    val nx = x + offsets[i]
                    val ny = y + offsets[i + 1]
                    val nc = pixels[ny * w + nx]
                    val nr = Color.red(nc)
                    val ng = Color.green(nc)
                    val nb = Color.blue(nc)
                    val diff = abs(nr - cr) + abs(ng - cg) + abs(nb - cb)
                    if (diff < colorThreshold) {
                        val wSample = if (diff < colorThreshold / 2) 2 else 1
                        sumR += nr * wSample
                        sumG += ng * wSample
                        sumB += nb * wSample
                        totalW += wSample
                    }
                    i += 2
                }

                if (totalW > 3) {
                    val avgR = sumR.toFloat() / totalW.toFloat()
                    val avgG = sumG.toFloat() / totalW.toFloat()
                    val avgB = sumB.toFloat() / totalW.toFloat()
                    // Gentle skin-tone evenness & radiance boost
                    val radiance = clamped * 4.5f
                    val finalR = (cr * (1f - blendWeight) + avgR * blendWeight + radiance).roundToInt().coerceIn(0, 255)
                    val finalG = (cg * (1f - blendWeight) + avgG * blendWeight + radiance * 0.85f).roundToInt().coerceIn(0, 255)
                    val finalB = (cb * (1f - blendWeight) + avgB * blendWeight + radiance * 0.70f).roundToInt().coerceIn(0, 255)
                    out[idx] = Color.argb(255, finalR, finalG, finalB)
                }
            }
        }
        return out
    }

    /**
     * Professional 3-Point Portrait Studio Lighting filter (فلتر إضاءة استوديو):
     * - Simulates a soft studio key-light + fill-light centered on the portrait face oval
     * - Lifts dark under-eye, neck, and facial shadows without washing out contrast
     * - Applies soft-knee highlight protection (>228) so foreheads and white shirts stay detailed
     * - Adds balanced studio clarity and natural skin tone warmth suitable for official ID photos
     */
    fun applyStudioPortraitLighting(
        pixels: IntArray,
        w: Int,
        h: Int,
        strength: Float
    ): IntArray {
        val s = strength.coerceIn(0f, 1f)
        if (s <= 0.01f) return pixels
        val out = IntArray(w * h)

        val faceCenterX = w * 0.50f
        val faceCenterY = h * 0.42f
        val invRadiusX = 1f / (w * 0.46f).coerceAtLeast(1f)
        val invRadiusY = 1f / (h * 0.48f).coerceAtLeast(1f)

        val keyLightMax = s * 32f
        val shadowFillStrength = s * 0.58f
        val studioContrast = 1f + s * 0.12f

        for (y in 0 until h) {
            val dy = (y - faceCenterY) * invRadiusY
            val dy2 = dy * dy
            val rowOffset = y * w
            for (x in 0 until w) {
                val idx = rowOffset + x
                val c = pixels[idx]
                var r = Color.red(c).toFloat()
                var g = Color.green(c).toFloat()
                var b = Color.blue(c).toFloat()

                // 1. Radial softbox key-light falloff (strongest on face & upper chest)
                val dx = (x - faceCenterX) * invRadiusX
                val dist2 = dx * dx + dy2
                val radialFalloff = (1f - dist2 * 0.65f).coerceIn(0.20f, 1f)
                val keyBoost = keyLightMax * radialFalloff

                // 2. Perceptual shadow fill light (lifts dark shadows on face/eyes/neck)
                val lum = (0.299f * r + 0.587f * g + 0.114f * b) / 255f
                val shadowWeight = (1f - lum) * (1f - lum)
                val fillLight = shadowWeight * shadowFillStrength * 82f * radialFalloff

                r += keyBoost + fillLight
                g += keyBoost * 0.98f + fillLight * 0.98f
                b += keyBoost * 0.95f + fillLight * 0.96f

                // 3. Gentle studio midtone S-curve contrast around pivot 132
                r = 132f + (r - 132f) * studioContrast
                g = 132f + (g - 132f) * studioContrast
                b = 132f + (b - 132f) * studioContrast

                // 4. Soft-knee highlight roll-off above 228 to prevent harsh glare on forehead/cheeks
                if (r > 228f) r = 228f + (r - 228f) * 0.38f
                if (g > 228f) g = 228f + (g - 228f) * 0.38f
                if (b > 228f) b = 228f + (b - 228f) * 0.38f

                out[idx] = Color.argb(
                    255,
                    r.roundToInt().coerceIn(0, 255),
                    g.roundToInt().coerceIn(0, 255),
                    b.roundToInt().coerceIn(0, 255)
                )
            }
        }
        return out
    }

    /**
     * Lifts dark facial shadows, brightens skin midtones, and adjusts color warmth.
     */
    private fun applyLightingAndShadowLift(
        pixels: IntArray,
        w: Int,
        h: Int,
        faceBrightness: Float,
        shadowLift: Float,
        warmth: Float
    ): IntArray {
        val out = IntArray(w * h)
        val brightOffset = faceBrightness * 65f
        val warmR = warmth * 26f
        val warmB = -warmth * 26f

        // Precompute tone-mapping LUT for luminance shadow lift
        val shadowStrength = shadowLift * 0.55f

        for (i in pixels.indices) {
            val c = pixels[i]
            var r = Color.red(c).toFloat()
            var g = Color.green(c).toFloat()
            var b = Color.blue(c).toFloat()

            if (shadowStrength > 0.01f) {
                val lum = (0.299f * r + 0.587f * g + 0.114f * b) / 255f
                val lift = (1f - lum) * (1f - lum) * shadowStrength * 90f
                r += lift
                g += lift
                b += lift
            }

            r += brightOffset + warmR
            g += brightOffset
            b += brightOffset + warmB

            out[i] = Color.argb(
                255,
                r.roundToInt().coerceIn(0, 255),
                g.roundToInt().coerceIn(0, 255),
                b.roundToInt().coerceIn(0, 255)
            )
        }
        return out
    }

    /**
     * Applies an Unsharp Mask (HD Clarity & Detail Enhancer) so low-res portraits become
     * crisp and print-ready.
     */
    private fun applyHdUnsharpMask(
        pixels: IntArray,
        w: Int,
        h: Int,
        amount: Float
    ): IntArray {
        val out = pixels.copyOf()
        val strength = amount * 1.35f

        for (y in 1 until (h - 1)) {
            val row = y * w
            for (x in 1 until (w - 1)) {
                val idx = row + x
                val c = pixels[idx]
                val top = pixels[(y - 1) * w + x]
                val bottom = pixels[(y + 1) * w + x]
                val left = pixels[row + (x - 1)]
                val right = pixels[row + (x + 1)]

                val r = Color.red(c)
                val g = Color.green(c)
                val b = Color.blue(c)

                val blurR = (Color.red(top) + Color.red(bottom) + Color.red(left) + Color.red(right)) * 0.25f
                val blurG = (Color.green(top) + Color.green(bottom) + Color.green(left) + Color.green(right)) * 0.25f
                val blurB = (Color.blue(top) + Color.blue(bottom) + Color.blue(left) + Color.blue(right)) * 0.25f

                val diffR = r - blurR
                val diffG = g - blurG
                val diffB = b - blurB

                // Avoid amplifying tiny sensor noise (threshold = 3 levels)
                val nr = if (abs(diffR) > 3f) (r + diffR * strength).roundToInt().coerceIn(0, 255) else r
                val ng = if (abs(diffG) > 3f) (g + diffG * strength).roundToInt().coerceIn(0, 255) else g
                val nb = if (abs(diffB) > 3f) (b + diffB * strength).roundToInt().coerceIn(0, 255) else b

                out[idx] = Color.argb(255, nr, ng, nb)
            }
        }
        return out
    }

    /**
     * Draws realistic vector/shaded official attire (Men's Suits/Shirts/Bisht, Women's Hijab/Blazers/Abaya,
     * and Children's School Uniforms/Suits) onto the portrait canvas.
     */
    fun drawOfficialAttireOnCanvas(
        canvas: Canvas,
        canvasWidth: Float,
        canvasHeight: Float,
        attire: OfficialAttireSpec,
        placement: AttirePlacementState
    ) {
        val brightShift = placement.attireBrightness.roundToInt()
        val primary = shiftColorBrightness(attire.primaryFabricColor, brightShift)
        val secondary = shiftColorBrightness(attire.secondaryFabricColor, brightShift)
        val shirt = shiftColorBrightness(attire.shirtColor, brightShift)
        val accent = shiftColorBrightness(attire.tieOrAccentColor, brightShift)

        canvas.save()

        val anchorX = canvasWidth * (0.5f + placement.offsetXNorm)
        val baseAnchorY = if (attire.includesHeadHijab) {
            canvasHeight * (0.40f + placement.offsetYNorm)
        } else {
            canvasHeight * (0.60f + placement.offsetYNorm)
        }

        val sx = placement.scale * placement.shoulderWidthScale
        val sy = placement.scale * placement.verticalHeightScale

        canvas.translate(anchorX, baseAnchorY)
        canvas.rotate(placement.rotationDegrees)
        canvas.scale(sx, sy)

        when (attire.renderStyle) {
            AttireRenderStyle.MEN_SUIT_TIE -> {
                drawMenSuitAndTie(canvas, canvasWidth, canvasHeight, primary, secondary, shirt, accent)
            }
            AttireRenderStyle.MEN_SHIRT_OPEN -> {
                drawFormalCollaredShirt(canvas, canvasWidth, canvasHeight, primary, secondary, shirt, accent, isKids = false)
            }
            AttireRenderStyle.MEN_BISHT_TRADITIONAL -> {
                drawIraqiBishtFormal(canvas, canvasWidth, canvasHeight, primary, secondary, shirt, accent)
            }
            AttireRenderStyle.WOMEN_HIJAB_BLAZER -> {
                drawWomenHijabAndBlazer(canvas, canvasWidth, canvasHeight, primary, secondary, shirt, accent)
            }
            AttireRenderStyle.WOMEN_IRAQI_ABAYA -> {
                drawWomenIraqiAbayaAndHijab(canvas, canvasWidth, canvasHeight, primary, secondary, accent)
            }
            AttireRenderStyle.WOMEN_BLAZER_OPEN -> {
                drawWomenFormalBlazer(canvas, canvasWidth, canvasHeight, primary, secondary, shirt, accent)
            }
            AttireRenderStyle.WOMEN_MODEST_BLOUSE -> {
                drawWomenModestBlouse(canvas, canvasWidth, canvasHeight, primary, secondary, shirt, accent)
            }
            AttireRenderStyle.KIDS_BOYS_SCHOOL -> {
                drawMenSuitAndTie(
                    canvas = canvas,
                    w = canvasWidth * 0.90f,
                    h = canvasHeight * 0.92f,
                    suitDark = primary,
                    suitLight = secondary,
                    shirtColor = shirt,
                    tieColor = accent,
                    addSchoolPocketCrest = true
                )
            }
            AttireRenderStyle.KIDS_BOYS_BOWTIE_SUIT -> {
                drawKidsBowtieSuit(canvas, canvasWidth * 0.90f, canvasHeight * 0.92f, primary, secondary, shirt, accent)
            }
            AttireRenderStyle.KIDS_BOYS_SHIRT -> {
                drawFormalCollaredShirt(canvas, canvasWidth * 0.90f, canvasHeight * 0.92f, primary, secondary, shirt, accent, isKids = true)
            }
            AttireRenderStyle.KIDS_GIRLS_SCHOOL_PINAFORE -> {
                drawGirlsSchoolPinafore(canvas, canvasWidth * 0.90f, canvasHeight * 0.92f, primary, secondary, shirt, accent)
            }
            AttireRenderStyle.KIDS_GIRLS_SCHOOL_HIJAB -> {
                drawGirlsSchoolHijabUniform(canvas, canvasWidth * 0.92f, canvasHeight * 0.94f, primary, secondary, shirt, accent)
            }
            AttireRenderStyle.KIDS_GIRLS_PETER_PAN -> {
                drawGirlsPeterPanCollar(canvas, canvasWidth * 0.90f, canvasHeight * 0.92f, primary, secondary, shirt, accent)
            }
        }

        canvas.restore()
    }

    /**
     * Draws a tailored Men's/Boys' Formal Suit with structured shoulders, shirt collar, tie knot, and lapels.
     * Local coordinate origin (0, 0) is the base of the neck / chin anchor.
     */
    private fun drawMenSuitAndTie(
        canvas: Canvas,
        w: Float,
        h: Float,
        suitDark: Int,
        suitLight: Int,
        shirtColor: Int,
        tieColor: Int,
        addSchoolPocketCrest: Boolean = false
    ) {
        val neckHalfW = w * 0.155f
        val shoulderHalfW = w * 0.56f
        val bottomHalfW = w * 0.64f
        val bottomY = h * 0.56f
        val collarTopY = -h * 0.035f
        val vPointY = h * 0.28f

        // 1. Soft shadow under collar/neck for natural blending
        val neckShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                0f, 0f, neckHalfW * 1.4f,
                Color.argb(90, 0, 0, 0),
                Color.TRANSPARENT,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawOval(
            RectF(-neckHalfW * 1.15f, -h * 0.04f, neckHalfW * 1.15f, h * 0.09f),
            neckShadowPaint
        )

        // 2. White Shirt V-insert
        val shirtPath = Path().apply {
            moveTo(-neckHalfW * 1.05f, collarTopY)
            lineTo(neckHalfW * 1.05f, collarTopY)
            lineTo(neckHalfW * 0.85f, vPointY + h * 0.06f)
            lineTo(-neckHalfW * 0.85f, vPointY + h * 0.06f)
            close()
        }
        val shirtPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, collarTopY, 0f, vPointY,
                shirtColor,
                shiftColorBrightness(shirtColor, -18),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(shirtPath, shirtPaint)

        // 3. Silk Tie (Knot + Blade)
        val tieKnotW = neckHalfW * 0.34f
        val tieBladeW = neckHalfW * 0.42f
        val tieTopY = h * 0.035f
        val tieKnotBottomY = h * 0.095f

        val tieBladePath = Path().apply {
            moveTo(-tieKnotW * 0.72f, tieKnotBottomY - 2f)
            lineTo(tieKnotW * 0.72f, tieKnotBottomY - 2f)
            lineTo(tieBladeW, vPointY + h * 0.02f)
            lineTo(0f, vPointY + h * 0.09f)
            lineTo(-tieBladeW, vPointY + h * 0.02f)
            close()
        }
        val tiePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                -tieBladeW, tieTopY, tieBladeW, vPointY,
                shiftColorBrightness(tieColor, 20),
                shiftColorBrightness(tieColor, -28),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(tieBladePath, tiePaint)

        val tieKnotPath = Path().apply {
            moveTo(-tieKnotW, tieTopY)
            lineTo(tieKnotW, tieTopY)
            lineTo(tieKnotW * 0.76f, tieKnotBottomY)
            lineTo(-tieKnotW * 0.76f, tieKnotBottomY)
            close()
        }
        val knotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = shiftColorBrightness(tieColor, 10)
        }
        canvas.drawPath(tieKnotPath, knotPaint)

        // 4. Shirt Collar Wings (Left & Right)
        val collarStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(65, 100, 116, 139)
            style = Paint.Style.STROKE
            strokeWidth = max(1.5f, w * 0.004f)
        }
        val collarWingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = shirtColor
        }

        val leftCollar = Path().apply {
            moveTo(-neckHalfW * 0.98f, collarTopY)
            lineTo(0f, tieTopY + h * 0.008f)
            lineTo(-neckHalfW * 0.46f, h * 0.115f)
            lineTo(-neckHalfW * 1.16f, h * 0.035f)
            close()
        }
        val rightCollar = Path().apply {
            moveTo(neckHalfW * 0.98f, collarTopY)
            lineTo(0f, tieTopY + h * 0.008f)
            lineTo(neckHalfW * 0.46f, h * 0.115f)
            lineTo(neckHalfW * 1.16f, h * 0.035f)
            close()
        }
        canvas.drawPath(leftCollar, collarWingPaint)
        canvas.drawPath(leftCollar, collarStroke)
        canvas.drawPath(rightCollar, collarWingPaint)
        canvas.drawPath(rightCollar, collarStroke)

        // 5. Outer Suit Jacket Body (with curved natural shoulders & V-opening)
        val jacketPath = Path().apply {
            // Start at left inner neck
            moveTo(-neckHalfW * 1.02f, collarTopY)
            // Curve down to V-point center
            lineTo(0f, vPointY)
            // Up to right inner neck
            lineTo(neckHalfW * 1.02f, collarTopY)
            // Right shoulder curve
            cubicTo(
                neckHalfW * 1.8f, -h * 0.01f,
                shoulderHalfW * 0.78f, h * 0.03f,
                shoulderHalfW, h * 0.11f
            )
            // Right outer sleeve down to bottom
            lineTo(bottomHalfW, bottomY)
            // Bottom edge
            lineTo(-bottomHalfW, bottomY)
            // Left outer sleeve up to left shoulder
            lineTo(-shoulderHalfW, h * 0.11f)
            cubicTo(
                -shoulderHalfW * 0.78f, h * 0.03f,
                -neckHalfW * 1.8f, -h * 0.01f,
                -neckHalfW * 1.02f, collarTopY
            )
            close()
        }

        val jacketPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                -shoulderHalfW, 0f, shoulderHalfW, bottomY,
                suitLight,
                suitDark,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(jacketPath, jacketPaint)

        // 6. Tailored Suit Lapels (Left & Right Notched Lapels)
        val lapelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, collarTopY, 0f, vPointY,
                shiftColorBrightness(suitLight, 16),
                suitDark,
                Shader.TileMode.CLAMP
            )
        }
        val lapelEdgeStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(90, 255, 255, 255)
            style = Paint.Style.STROKE
            strokeWidth = max(1.2f, w * 0.003f)
        }

        val leftLapel = Path().apply {
            moveTo(-neckHalfW * 1.02f, collarTopY)
            lineTo(-neckHalfW * 1.52f, h * 0.04f)
            lineTo(-neckHalfW * 1.28f, h * 0.07f)
            lineTo(-neckHalfW * 1.56f, h * 0.095f)
            lineTo(0f, vPointY)
            close()
        }
        val rightLapel = Path().apply {
            moveTo(neckHalfW * 1.02f, collarTopY)
            lineTo(neckHalfW * 1.52f, h * 0.04f)
            lineTo(neckHalfW * 1.28f, h * 0.07f)
            lineTo(neckHalfW * 1.56f, h * 0.095f)
            lineTo(0f, vPointY)
            close()
        }
        canvas.drawPath(leftLapel, lapelPaint)
        canvas.drawPath(leftLapel, lapelEdgeStroke)
        canvas.drawPath(rightLapel, lapelPaint)
        canvas.drawPath(rightLapel, lapelEdgeStroke)

        // Center seam & button below V-point
        val seamPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(110, 0, 0, 0)
            strokeWidth = max(1.5f, w * 0.004f)
        }
        canvas.drawLine(0f, vPointY, 0f, bottomY, seamPaint)

        val buttonPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = shiftColorBrightness(suitDark, -15)
        }
        canvas.drawCircle(0f, vPointY + h * 0.055f, w * 0.015f, buttonPaint)

        // Optional school crest / pocket square
        if (addSchoolPocketCrest) {
            val crestPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(234, 179, 8)
                style = Paint.Style.STROKE
                strokeWidth = max(2f, w * 0.005f)
            }
            val crestX = shoulderHalfW * 0.46f
            val crestY = h * 0.24f
            canvas.drawCircle(crestX, crestY, w * 0.038f, crestPaint)
        }
    }

    /**
     * Draws a crisp Formal Collared Shirt (without tie) for Men or Children.
     */
    private fun drawFormalCollaredShirt(
        canvas: Canvas,
        w: Float,
        h: Float,
        shirtMain: Int,
        shirtShadow: Int,
        collarWhite: Int,
        buttonAccent: Int,
        isKids: Boolean
    ) {
        val neckHalfW = w * (if (isKids) 0.145f else 0.155f)
        val shoulderHalfW = w * (if (isKids) 0.50f else 0.55f)
        val bottomHalfW = w * (if (isKids) 0.56f else 0.62f)
        val bottomY = h * 0.55f
        val collarTopY = -h * 0.03f
        val vOpenY = h * 0.12f

        // Shirt body with open V-neck at top
        val bodyPath = Path().apply {
            moveTo(-neckHalfW, collarTopY)
            lineTo(0f, vOpenY)
            lineTo(neckHalfW, collarTopY)
            cubicTo(
                neckHalfW * 1.75f, -h * 0.005f,
                shoulderHalfW * 0.78f, h * 0.035f,
                shoulderHalfW, h * 0.11f
            )
            lineTo(bottomHalfW, bottomY)
            lineTo(-bottomHalfW, bottomY)
            lineTo(-shoulderHalfW, h * 0.11f)
            cubicTo(
                -shoulderHalfW * 0.78f, h * 0.035f,
                -neckHalfW * 1.75f, -h * 0.005f,
                -neckHalfW, collarTopY
            )
            close()
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                -shoulderHalfW, 0f, shoulderHalfW, bottomY,
                shirtMain,
                shirtShadow,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(bodyPath, bodyPaint)

        // Placket & Buttons down the center
        val placketW = w * 0.036f
        val placketPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = collarWhite
        }
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(85, 100, 116, 139)
            style = Paint.Style.STROKE
            strokeWidth = max(1.4f, w * 0.0035f)
        }
        val placketRect = RectF(-placketW / 2f, vOpenY, placketW / 2f, bottomY)
        canvas.drawRect(placketRect, placketPaint)
        canvas.drawRect(placketRect, strokePaint)

        // Collar wings
        val leftCollar = Path().apply {
            moveTo(-neckHalfW, collarTopY)
            lineTo(0f, vOpenY)
            lineTo(-neckHalfW * 0.68f, h * 0.145f)
            lineTo(-neckHalfW * 1.32f, h * 0.045f)
            close()
        }
        val rightCollar = Path().apply {
            moveTo(neckHalfW, collarTopY)
            lineTo(0f, vOpenY)
            lineTo(neckHalfW * 0.68f, h * 0.145f)
            lineTo(neckHalfW * 1.32f, h * 0.045f)
            close()
        }
        canvas.drawPath(leftCollar, placketPaint)
        canvas.drawPath(leftCollar, strokePaint)
        canvas.drawPath(rightCollar, placketPaint)
        canvas.drawPath(rightCollar, strokePaint)

        val btnPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = buttonAccent
        }
        canvas.drawCircle(0f, vOpenY + h * 0.06f, w * 0.011f, btnPaint)
        canvas.drawCircle(0f, vOpenY + h * 0.15f, w * 0.011f, btnPaint)
        canvas.drawCircle(0f, vOpenY + h * 0.24f, w * 0.011f, btnPaint)
    }

    /**
     * Draws Traditional Iraqi Formal Bisht (black cloak with golden Zari trim over white Dishdasha collar).
     */
    private fun drawIraqiBishtFormal(
        canvas: Canvas,
        w: Float,
        h: Float,
        bishtDark: Int,
        bishtLight: Int,
        thobeWhite: Int,
        goldZari: Int
    ) {
        val neckHalfW = w * 0.155f
        val shoulderHalfW = w * 0.58f
        val bottomHalfW = w * 0.66f
        val bottomY = h * 0.56f
        val collarTopY = -h * 0.03f

        // Inner white Dishdasha / Thobe chest
        val thobePath = Path().apply {
            moveTo(-neckHalfW * 1.1f, collarTopY)
            lineTo(neckHalfW * 1.1f, collarTopY)
            lineTo(neckHalfW * 1.3f, bottomY)
            lineTo(-neckHalfW * 1.3f, bottomY)
            close()
        }
        val thobePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = thobeWhite
        }
        canvas.drawPath(thobePath, thobePaint)

        // Mandarin collar line
        val collarStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(70, 100, 116, 139)
            style = Paint.Style.STROKE
            strokeWidth = max(1.5f, w * 0.004f)
        }
        canvas.drawArc(
            RectF(-neckHalfW, -h * 0.02f, neckHalfW, h * 0.06f),
            0f,
            180f,
            false,
            collarStroke
        )

        // Left & Right Bisht Drapes
        val bishtPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                -shoulderHalfW, 0f, shoulderHalfW, bottomY,
                bishtLight,
                bishtDark,
                Shader.TileMode.CLAMP
            )
        }
        val leftBisht = Path().apply {
            moveTo(-neckHalfW * 0.95f, collarTopY)
            lineTo(-neckHalfW * 0.55f, bottomY)
            lineTo(-bottomHalfW, bottomY)
            lineTo(-shoulderHalfW, h * 0.10f)
            cubicTo(
                -shoulderHalfW * 0.78f, h * 0.02f,
                -neckHalfW * 1.7f, -h * 0.01f,
                -neckHalfW * 0.95f, collarTopY
            )
            close()
        }
        val rightBisht = Path().apply {
            moveTo(neckHalfW * 0.95f, collarTopY)
            lineTo(neckHalfW * 0.55f, bottomY)
            lineTo(bottomHalfW, bottomY)
            lineTo(shoulderHalfW, h * 0.10f)
            cubicTo(
                shoulderHalfW * 0.78f, h * 0.02f,
                neckHalfW * 1.7f, -h * 0.01f,
                neckHalfW * 0.95f, collarTopY
            )
            close()
        }
        canvas.drawPath(leftBisht, bishtPaint)
        canvas.drawPath(rightBisht, bishtPaint)

        // Golden Zari embroidery borders along inner edges
        val zariPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, collarTopY, 0f, bottomY,
                shiftColorBrightness(goldZari, 25),
                shiftColorBrightness(goldZari, -15),
                Shader.TileMode.CLAMP
            )
            style = Paint.Style.STROKE
            strokeWidth = max(5f, w * 0.022f)
        }
        canvas.drawLine(-neckHalfW * 0.92f, collarTopY, -neckHalfW * 0.54f, bottomY, zariPaint)
        canvas.drawLine(neckHalfW * 0.92f, collarTopY, neckHalfW * 0.54f, bottomY, zariPaint)
    }

    /**
     * Draws Women's Official Hijab + Formal Blazer & White Blouse.
     * Local coordinate origin (0, 0) is the center of the face oval!
     */
    private fun drawWomenHijabAndBlazer(
        canvas: Canvas,
        w: Float,
        h: Float,
        blazerDark: Int,
        blazerLight: Int,
        blouseColor: Int,
        hijabColor: Int
    ) {
        val faceRx = w * 0.195f
        val faceRy = h * 0.195f
        val hijabOuterRx = faceRx * 1.38f
        val hijabTopY = -faceRy * 1.35f
        val chinY = faceRy * 1.02f
        val shoulderHalfW = w * 0.55f
        val bottomHalfW = w * 0.63f
        val bottomY = h * 0.68f

        // 1. White Formal Blouse under neck/chest
        val blousePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = blouseColor
        }
        canvas.drawRect(
            RectF(-faceRx * 0.9f, chinY, faceRx * 0.9f, bottomY),
            blousePaint
        )

        // 2. Formal Women's Blazer Over Shoulders
        val blazerPath = Path().apply {
            moveTo(-faceRx * 0.85f, chinY + h * 0.05f)
            lineTo(0f, chinY + h * 0.28f)
            lineTo(faceRx * 0.85f, chinY + h * 0.05f)
            cubicTo(
                faceRx * 1.6f, chinY + h * 0.04f,
                shoulderHalfW * 0.80f, chinY + h * 0.08f,
                shoulderHalfW, chinY + h * 0.16f
            )
            lineTo(bottomHalfW, bottomY)
            lineTo(-bottomHalfW, bottomY)
            lineTo(-shoulderHalfW, chinY + h * 0.16f)
            cubicTo(
                -shoulderHalfW * 0.80f, chinY + h * 0.08f,
                -faceRx * 1.6f, chinY + h * 0.04f,
                -faceRx * 0.85f, chinY + h * 0.05f
            )
            close()
        }
        val blazerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                -shoulderHalfW, chinY, shoulderHalfW, bottomY,
                blazerLight,
                blazerDark,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(blazerPath, blazerPaint)

        // 3. Hijab Wrap Framing the Face (drawn with EVEN_ODD path so face oval stays 100% clear)
        val hijabPath = Path().apply {
            fillType = Path.FillType.EVEN_ODD
            // Outer Hijab silhouette covering head crown, sides, and chest drape
            moveTo(0f, hijabTopY)
            cubicTo(
                hijabOuterRx * 0.95f, hijabTopY,
                hijabOuterRx * 1.12f, -faceRy * 0.25f,
                hijabOuterRx * 1.08f, chinY + h * 0.08f
            )
            cubicTo(
                hijabOuterRx * 0.95f, chinY + h * 0.22f,
                faceRx * 0.45f, chinY + h * 0.25f,
                0f, chinY + h * 0.25f
            )
            cubicTo(
                -faceRx * 0.45f, chinY + h * 0.25f,
                -hijabOuterRx * 0.95f, chinY + h * 0.22f,
                -hijabOuterRx * 1.08f, chinY + h * 0.08f
            )
            cubicTo(
                -hijabOuterRx * 1.12f, -faceRy * 0.25f,
                -hijabOuterRx * 0.95f, hijabTopY,
                0f, hijabTopY
            )
            close()

            // Inner Face Cutout Oval
            addOval(
                RectF(-faceRx, -faceRy, faceRx, faceRy),
                Path.Direction.CCW
            )
        }

        val hijabPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                -hijabOuterRx, hijabTopY, hijabOuterRx, chinY + h * 0.25f,
                shiftColorBrightness(hijabColor, 18),
                shiftColorBrightness(hijabColor, -14),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(hijabPath, hijabPaint)

        // Subtle hijab fold lines for realistic fabric appearance
        val foldStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(60, 255, 255, 255)
            style = Paint.Style.STROKE
            strokeWidth = max(1.4f, w * 0.0035f)
        }
        canvas.drawOval(RectF(-faceRx, -faceRy, faceRx, faceRy), foldStroke)
        canvas.drawArc(
            RectF(-hijabOuterRx * 0.85f, -faceRy * 0.6f, hijabOuterRx * 0.85f, chinY + h * 0.16f),
            18f,
            144f,
            false,
            foldStroke
        )
    }

    /**
     * Draws Traditional Iraqi Women's Modest Abaya & Hijab (full black drape with face oval cutout).
     */
    private fun drawWomenIraqiAbayaAndHijab(
        canvas: Canvas,
        w: Float,
        h: Float,
        abayaDark: Int,
        abayaLight: Int,
        hijabColor: Int
    ) {
        val faceRx = w * 0.19f
        val faceRy = h * 0.19f
        val outerHeadRx = faceRx * 1.44f
        val topY = -faceRy * 1.38f
        val shoulderHalfW = w * 0.58f
        val bottomHalfW = w * 0.66f
        val bottomY = h * 0.68f

        val abayaPath = Path().apply {
            fillType = Path.FillType.EVEN_ODD
            moveTo(0f, topY)
            cubicTo(
                outerHeadRx, topY,
                outerHeadRx * 1.18f, -faceRy * 0.1f,
                shoulderHalfW, faceRy * 1.25f
            )
            lineTo(bottomHalfW, bottomY)
            lineTo(-bottomHalfW, bottomY)
            lineTo(-shoulderHalfW, faceRy * 1.25f)
            cubicTo(
                -outerHeadRx * 1.18f, -faceRy * 0.1f,
                -outerHeadRx, topY,
                0f, topY
            )
            close()

            addOval(RectF(-faceRx, -faceRy, faceRx, faceRy), Path.Direction.CCW)
        }

        val abayaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                -shoulderHalfW, topY, shoulderHalfW, bottomY,
                abayaLight,
                abayaDark,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(abayaPath, abayaPaint)

        val foldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(55, 255, 255, 255)
            style = Paint.Style.STROKE
            strokeWidth = max(1.5f, w * 0.0035f)
        }
        canvas.drawOval(RectF(-faceRx, -faceRy, faceRx, faceRy), foldPaint)
        canvas.drawArc(
            RectF(-faceRx * 1.25f, -faceRy * 0.5f, faceRx * 1.25f, faceRy * 1.55f),
            20f,
            140f,
            false,
            foldPaint
        )
    }

    /**
     * Draws Women's Tailored Formal Blazer with modest high-neck white inner blouse (no hijab).
     */
    private fun drawWomenFormalBlazer(
        canvas: Canvas,
        w: Float,
        h: Float,
        blazerDark: Int,
        blazerLight: Int,
        blouseColor: Int,
        accentColor: Int
    ) {
        val neckHalfW = w * 0.145f
        val shoulderHalfW = w * 0.52f
        val bottomHalfW = w * 0.59f
        val bottomY = h * 0.55f
        val collarTopY = -h * 0.02f
        val vPointY = h * 0.24f

        // Modest high-neck blouse insert
        val blousePath = Path().apply {
            moveTo(-neckHalfW, h * 0.02f)
            quadTo(0f, h * 0.065f, neckHalfW, h * 0.02f)
            lineTo(neckHalfW * 0.8f, vPointY + h * 0.05f)
            lineTo(-neckHalfW * 0.8f, vPointY + h * 0.05f)
            close()
        }
        val blousePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = blouseColor
        }
        canvas.drawPath(blousePath, blousePaint)

        // Tailored Women's Blazer
        val blazerPath = Path().apply {
            moveTo(-neckHalfW, collarTopY)
            lineTo(0f, vPointY)
            lineTo(neckHalfW, collarTopY)
            cubicTo(
                neckHalfW * 1.7f, 0f,
                shoulderHalfW * 0.78f, h * 0.035f,
                shoulderHalfW, h * 0.11f
            )
            lineTo(bottomHalfW, bottomY)
            lineTo(-bottomHalfW, bottomY)
            lineTo(-shoulderHalfW, h * 0.11f)
            cubicTo(
                -shoulderHalfW * 0.78f, h * 0.035f,
                -neckHalfW * 1.7f, 0f,
                -neckHalfW, collarTopY
            )
            close()
        }
        val blazerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                -shoulderHalfW, 0f, shoulderHalfW, bottomY,
                blazerLight,
                blazerDark,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(blazerPath, blazerPaint)

        // Shawl Lapels
        val lapelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = shiftColorBrightness(blazerLight, 15)
        }
        val leftLapel = Path().apply {
            moveTo(-neckHalfW, collarTopY)
            quadTo(-neckHalfW * 1.55f, h * 0.09f, 0f, vPointY)
            close()
        }
        val rightLapel = Path().apply {
            moveTo(neckHalfW, collarTopY)
            quadTo(neckHalfW * 1.55f, h * 0.09f, 0f, vPointY)
            close()
        }
        canvas.drawPath(leftLapel, lapelPaint)
        canvas.drawPath(rightLapel, lapelPaint)

        val btnPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
        }
        canvas.drawCircle(0f, vPointY + h * 0.045f, w * 0.013f, btnPaint)
    }

    /**
     * Draws Women's Crisp Modest Formal White Blouse with collar ribbon.
     */
    private fun drawWomenModestBlouse(
        canvas: Canvas,
        w: Float,
        h: Float,
        blouseMain: Int,
        blouseShadow: Int,
        collarColor: Int,
        ribbonAccent: Int
    ) {
        drawFormalCollaredShirt(canvas, w * 0.94f, h, blouseMain, blouseShadow, collarColor, ribbonAccent, isKids = false)
        // Add a neat formal neck ribbon bow at the collar center
        val ribbonPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ribbonAccent
        }
        val y = h * 0.095f
        val bowW = w * 0.085f
        val bowH = h * 0.035f
        canvas.drawOval(RectF(-bowW, y - bowH, 0f, y + bowH), ribbonPaint)
        canvas.drawOval(RectF(0f, y - bowH, bowW, y + bowH), ribbonPaint)
        canvas.drawCircle(0f, y, w * 0.018f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = shiftColorBrightness(ribbonAccent, -20)
        })
    }

    /**
     * Draws Boys' Formal Suit with a cute Formal Bowtie.
     */
    private fun drawKidsBowtieSuit(
        canvas: Canvas,
        w: Float,
        h: Float,
        suitDark: Int,
        suitLight: Int,
        shirtColor: Int,
        bowtieColor: Int
    ) {
        drawMenSuitAndTie(canvas, w, h, suitDark, suitLight, shirtColor, shirtColor)
        // Draw crisp Bowtie over collar center
        val bowY = h * 0.055f
        val bowHalfW = w * 0.095f
        val bowHalfH = h * 0.034f
        val bowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                -bowHalfW, bowY - bowHalfH, bowHalfW, bowY + bowHalfH,
                shiftColorBrightness(bowtieColor, 18),
                shiftColorBrightness(bowtieColor, -18),
                Shader.TileMode.CLAMP
            )
        }
        val leftWing = Path().apply {
            moveTo(0f, bowY)
            lineTo(-bowHalfW, bowY - bowHalfH)
            lineTo(-bowHalfW, bowY + bowHalfH)
            close()
        }
        val rightWing = Path().apply {
            moveTo(0f, bowY)
            lineTo(bowHalfW, bowY - bowHalfH)
            lineTo(bowHalfW, bowY + bowHalfH)
            close()
        }
        canvas.drawPath(leftWing, bowPaint)
        canvas.drawPath(rightWing, bowPaint)
        canvas.drawRoundRect(
            RectF(-w * 0.02f, bowY - bowHalfH * 0.6f, w * 0.02f, bowY + bowHalfH * 0.6f),
            6f,
            6f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = shiftColorBrightness(bowtieColor, -25) }
        )
    }

    /**
     * Draws Iraqi Girls' School Uniform (White blouse with rounded collar + Navy School Pinafore straps).
     */
    private fun drawGirlsSchoolPinafore(
        canvas: Canvas,
        w: Float,
        h: Float,
        navyDark: Int,
        navyLight: Int,
        shirtWhite: Int,
        ribbonColor: Int
    ) {
        // Base white school blouse
        drawFormalCollaredShirt(
            canvas,
            w,
            h,
            shirtWhite,
            Color.rgb(226, 232, 240),
            shirtWhite,
            ribbonColor,
            isKids = true
        )

        // Navy School Pinafore / Vest over chest & shoulders
        val strapInnerX = w * 0.15f
        val strapOuterX = w * 0.34f
        val chestTopY = h * 0.17f
        val bottomHalfW = w * 0.56f
        val bottomY = h * 0.55f

        val pinaforePath = Path().apply {
            // Left strap
            moveTo(-strapOuterX, h * 0.01f)
            lineTo(-strapInnerX, -h * 0.01f)
            lineTo(-strapInnerX * 0.9f, chestTopY)
            // Across chest
            lineTo(strapInnerX * 0.9f, chestTopY)
            // Right strap
            lineTo(strapInnerX, -h * 0.01f)
            lineTo(strapOuterX, h * 0.01f)
            lineTo(bottomHalfW, bottomY)
            lineTo(-bottomHalfW, bottomY)
            close()
        }
        val pinaforePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                -bottomHalfW, 0f, bottomHalfW, bottomY,
                navyLight,
                navyDark,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(pinaforePath, pinaforePaint)

        // Cute school ribbon tie at neck
        val bowY = h * 0.075f
        val bowW = w * 0.075f
        val bowH = h * 0.028f
        val ribbonPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ribbonColor }
        canvas.drawOval(RectF(-bowW, bowY - bowH, 0f, bowY + bowH), ribbonPaint)
        canvas.drawOval(RectF(0f, bowY - bowH, bowW, bowY + bowH), ribbonPaint)
    }

    /**
     * Draws Girls' White School Hijab + Navy School Uniform.
     */
    private fun drawGirlsSchoolHijabUniform(
        canvas: Canvas,
        w: Float,
        h: Float,
        navyDark: Int,
        navyLight: Int,
        shirtWhite: Int,
        hijabWhite: Int
    ) {
        drawWomenHijabAndBlazer(
            canvas = canvas,
            w = w,
            h = h,
            blazerDark = navyDark,
            blazerLight = navyLight,
            blouseColor = shirtWhite,
            hijabColor = hijabWhite
        )
    }

    /**
     * Draws Girls' Formal Peter-Pan Collar Outfit for ID & Passport photos.
     */
    private fun drawGirlsPeterPanCollar(
        canvas: Canvas,
        w: Float,
        h: Float,
        dressMain: Int,
        dressShadow: Int,
        collarWhite: Int,
        accentColor: Int
    ) {
        val neckHalfW = w * 0.14f
        val shoulderHalfW = w * 0.50f
        val bottomHalfW = w * 0.56f
        val bottomY = h * 0.54f

        val dressPath = Path().apply {
            moveTo(-neckHalfW, 0f)
            quadTo(0f, h * 0.06f, neckHalfW, 0f)
            cubicTo(
                neckHalfW * 1.7f, 0f,
                shoulderHalfW * 0.8f, h * 0.04f,
                shoulderHalfW, h * 0.11f
            )
            lineTo(bottomHalfW, bottomY)
            lineTo(-bottomHalfW, bottomY)
            lineTo(-shoulderHalfW, h * 0.11f)
            cubicTo(
                -shoulderHalfW * 0.8f, h * 0.04f,
                -neckHalfW * 1.7f, 0f,
                -neckHalfW, 0f
            )
            close()
        }
        val dressPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                -shoulderHalfW, 0f, shoulderHalfW, bottomY,
                dressMain,
                dressShadow,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(dressPath, dressPaint)

        // Rounded Peter-Pan Collar
        val collarPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = collarWhite }
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            style = Paint.Style.STROKE
            strokeWidth = max(1.8f, w * 0.004f)
        }
        val leftCollarOval = RectF(-neckHalfW * 1.45f, -h * 0.015f, -w * 0.005f, h * 0.11f)
        val rightCollarOval = RectF(w * 0.005f, -h * 0.015f, neckHalfW * 1.45f, h * 0.11f)
        canvas.drawOval(leftCollarOval, collarPaint)
        canvas.drawOval(leftCollarOval, strokePaint)
        canvas.drawOval(rightCollarOval, collarPaint)
        canvas.drawOval(rightCollarOval, strokePaint)
    }

    private fun shiftColorBrightness(color: Int, delta: Int): Int {
        if (delta == 0) return color
        val r = (Color.red(color) + delta).coerceIn(0, 255)
        val g = (Color.green(color) + delta).coerceIn(0, 255)
        val b = (Color.blue(color) + delta).coerceIn(0, 255)
        return Color.argb(Color.alpha(color), r, g, b)
    }
}
