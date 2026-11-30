package io.github.bryceaspringfield.morphe.patches.reddit

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import io.github.bryceaspringfield.morphe.patches.reddit.Constants.COMPATIBILITY_REDDIT
import java.util.logging.Logger

private const val AMOLED_CLASS = "Lio/github/bryceaspringfield/morphe/extension/reddit/Amoled;"
private val amoledLogger = Logger.getLogger("AmoledPatch")

private object NeutralTokensClass : Fingerprint(
    filters = listOf(string("Neutral(background="))
)

private object NeutralTokensConstructor : Fingerprint(
    classFingerprint = NeutralTokensClass,
    name = "<init>",
    custom = { method, _ ->
        method.parameterTypes.size >= 2 && method.parameterTypes.all { it == "J" }
    }
)

@Suppress("unused")
val amoledBackgroundPatch = bytecodePatch(
    name = "Pure black background",
    description = "Adds a switch, off until turned on in Settings > Morphe, which shows the background and surfaces " +
            "of a dark theme in pure black instead of Reddit's dark gray, for OLED screens. " +
            "",
    default = true,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    dependsOn(keywordFilterSettingsPatch)

    execute {
        val method = NeutralTokensConstructor.methodOrNull
        if (method == null) {
            amoledLogger.warning("Could not find Reddit's Neutral color tokens; the pure black background stays gray")
            return@execute
        }
        method.addInstructions(0, """
            invoke-static/range { p1 .. p2 }, $AMOLED_CLASS->background(J)J
            move-result-wide p1
            invoke-static/range { p3 .. p4 }, $AMOLED_CLASS->surface(J)J
            move-result-wide p3
        """.trimIndent())
        amoledLogger.info("Pure black background: routed the Neutral tokens' background and canvas colors through the extension")
    }
}
