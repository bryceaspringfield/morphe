package io.github.bryceaspringfield.morphe.patches.reddit

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import io.github.bryceaspringfield.morphe.patches.reddit.Constants.COMPATIBILITY_REDDIT
import java.util.logging.Logger

private const val HIDE_GOLD_EXTENSION_CLASS = "Lio/github/bryceaspringfield/morphe/extension/reddit/HideGold;"
private const val POST_AWARDS_ROW = "Lqy4;"
private const val COMMENT_AWARDS_MODEL = "Lcom/reddit/ui/awards/model/CommentAwardsUiModel;"
private const val POST_AWARD_MODEL = "Lvb50;"
private const val POST_ACTION_BAR_DATA = "Ler20;"
private const val AWARDS_LIST_FACTORY = "Lhee;"
private val hideGoldLogger = Logger.getLogger("HideGoldPatch")

private fun app.morphe.patcher.patch.BytecodePatchContext.postAwardsRowHook() {
    val method = mutableClassDefByOrNull(POST_AWARDS_ROW)?.methods?.firstOrNull {
        it.name == "a" && it.returnType == "V" &&
                it.parameterTypes.size == 9 &&
                it.parameterTypes.first().toString() == "Lp7q;"
    }
    if (method == null) {
        hideGoldLogger.warning("The post award row composable is missing; the Hide Reddit Gold switch leaves post award counts shown")
        return
    }
    method.addInstructionsWithLabels(
        0,
        """
            invoke-static { }, $HIDE_GOLD_EXTENSION_CLASS->hidden()Z
            move-result v0
            if-eqz v0, :show_awards
            return-void
            :show_awards
            nop
        """
    )
    hideGoldLogger.info("Hide Reddit Gold: the post award row composable returns early while the switch is on")
}

private fun app.morphe.patcher.patch.BytecodePatchContext.commentAwardsModelHook() {
    val method = mutableClassDefByOrNull(COMMENT_AWARDS_MODEL)?.methods?.firstOrNull {
        it.name == "<init>" && it.parameterTypes.map { p -> p.toString() } ==
                listOf("Ljava/util/List;", "Z", "Z", "Z", "Z")
    }
    if (method == null) {
        hideGoldLogger.warning("The comment awards model constructor is missing; the Hide Reddit Gold switch leaves comment award counts shown")
        return
    }
    method.addInstructionsWithLabels(
        0,
        """
            invoke-static { }, $HIDE_GOLD_EXTENSION_CLASS->hidden()Z
            move-result v0
            if-eqz v0, :show_awards
            invoke-static { }, Ljava/util/Collections;->emptyList()Ljava/util/List;
            move-result-object p1
            const/4 v1, 0
            iput-object p1, p0, Lcom/reddit/ui/awards/model/CommentAwardsUiModel;->b:Ljava/util/List;
            iput v1, p0, Lcom/reddit/ui/awards/model/CommentAwardsUiModel;->a:Z
            iput v1, p0, Lcom/reddit/ui/awards/model/CommentAwardsUiModel;->c:Z
            iput v1, p0, Lcom/reddit/ui/awards/model/CommentAwardsUiModel;->d:Z
            iput v1, p0, Lcom/reddit/ui/awards/model/CommentAwardsUiModel;->e:Z
            return-void
            :show_awards
            nop
        """
    )
    hideGoldLogger.info("Hide Reddit Gold: comment awards models are built empty while the switch is on")
}

private fun app.morphe.patcher.patch.BytecodePatchContext.postAwardModelHook() {
    val method = mutableClassDefByOrNull(POST_AWARD_MODEL)?.methods?.firstOrNull {
        it.name == "<init>" && it.parameterTypes.map { p -> p.toString() } ==
                listOf("Ljava/lang/String;", "I")
    }
    if (method == null) {
        hideGoldLogger.warning("The post award model constructor is missing; the Hide Reddit Gold switch may leave the post award button shown")
        return
    }
    method.addInstructionsWithLabels(
        0,
        """
            invoke-static { }, $HIDE_GOLD_EXTENSION_CLASS->hidden()Z
            move-result v0
            if-eqz v0, :show_awards
            const/4 v1, 0
            iput-object v1, p0, Lvb50;->a:Ljava/lang/String;
            iput v1, p0, Lvb50;->b:I
            return-void
            :show_awards
            nop
        """
    )
    hideGoldLogger.info("Hide Reddit Gold: post award models are built empty while the switch is on")
}

private fun app.morphe.patcher.patch.BytecodePatchContext.postActionBarDataHook() {
    val method = mutableClassDefByOrNull(POST_ACTION_BAR_DATA)?.methods?.firstOrNull {
        it.name == "<init>" && it.parameterTypes.size == 19 &&
                it.parameterTypes[15].toString() == "Lp7q;"
    }
    if (method == null) {
        hideGoldLogger.warning("The post action bar data constructor is missing; the Hide Reddit Gold switch may leave the post award button shown")
        return
    }
    method.addInstructionsWithLabels(
        0,
        """
            invoke-static { }, $HIDE_GOLD_EXTENSION_CLASS->hidden()Z
            move-result v0
            if-eqz v0, :show_awards
            invoke-static { }, Ljava/util/Collections;->emptyList()Ljava/util/List;
            move-result-object v1
            invoke-static { v1 }, $AWARDS_LIST_FACTORY->e0(Ljava/lang/Iterable;)Lp7q;
            move-result-object v2
            iput-object v2, p0, Ler20;->p:Lp7q;
            return-void
            :show_awards
            nop
        """
    )
    hideGoldLogger.info("Hide Reddit Gold: post action bar data is built without awards while the switch is on")
}

@Suppress("unused")
val hideGoldPatch = bytecodePatch(
    name = "Hide Reddit Gold",
    description = "Adds a switch in Settings > Morphe, off by default, that hides the Gold (award) " +
            "button and the award counts on posts and comments.",
    default = true
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    dependsOn(keywordFilterSettingsPatch)

    execute {
        enableFeature("gold")
        postAwardsRowHook()
        commentAwardsModelHook()
        postAwardModelHook()
        postActionBarDataHook()
    }
}
