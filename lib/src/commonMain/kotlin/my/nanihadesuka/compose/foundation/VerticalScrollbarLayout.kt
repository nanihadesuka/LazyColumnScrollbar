package my.nanihadesuka.compose.foundation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import my.nanihadesuka.compose.ScrollbarLayoutSide
import my.nanihadesuka.compose.TestTagsScrollbar
import kotlin.math.roundToInt

@Composable
internal fun VerticalScrollbarLayout(
    thumbSizeNormalized: State<Float>,
    thumbOffsetNormalized: State<Float>,
    thumbIsInAction: State<Boolean>,
    thumbIsSelected: State<Boolean>,
    settings: ScrollbarLayoutSettings,
    draggableModifier: Modifier,
    indicator: (@Composable () -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val state = rememberScrollbarLayoutState(
        thumbIsInAction = thumbIsInAction,
        thumbIsSelected = thumbIsSelected,
        settings = settings,
    )

    Layout(
        modifier = modifier.testTag(TestTagsScrollbar.container),
        content = {
            Box(
                modifier = Modifier
                    .padding(
                        start = if (settings.side == ScrollbarLayoutSide.Start) settings.scrollbarPadding else 0.dp,
                        end = if (settings.side == ScrollbarLayoutSide.End) settings.scrollbarPadding else 0.dp,
                    )
                    .width(settings.thumbThickness)
                    .graphicsLayer { alpha = state.hideAlpha.value }
                    .clip(settings.thumbShape)
                    .drawBehind {
                        drawRect(state.thumbColor.value)
                    }
                    .testTag(TestTagsScrollbar.scrollbarThumb)
            )
            when (indicator) {
                null -> Box(Modifier)
                else -> Box(
                    Modifier
                        .testTag(TestTagsScrollbar.scrollbarIndicator)
                        .graphicsLayer { alpha = state.hideAlpha.value }
                ) {
                    ScrollbarIndicator(indicator)
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(settings.scrollbarPadding * 2 + settings.thumbThickness)
                    .run { if (state.activeDraggableModifier.value) then(draggableModifier) else this }
                    .testTag(TestTagsScrollbar.scrollbarContainer)
            )
        },
        measurePolicy = { measurables, constraints ->
            val thumbHeight = (constraints.maxHeight * thumbSizeNormalized.value).roundToInt()
                .coerceIn(constraints.minHeight, constraints.maxHeight)
            val thumbConstraints = constraints.copy(minHeight = thumbHeight, maxHeight = thumbHeight)
            val placeableThumb = measurables[0].measure(thumbConstraints)
            val placeableIndicator = measurables[1].measure(constraints)
            val placeableScrollbarArea = measurables[2].measure(constraints)

            layout(constraints.maxWidth, constraints.maxHeight) {
                val offset = (constraints.maxHeight.toFloat() * thumbOffsetNormalized.value).toInt()

                val hideDisplacementPx = when (settings.side) {
                    ScrollbarLayoutSide.Start -> -state.hideDisplacement.value.roundToPx()
                    ScrollbarLayoutSide.End -> +state.hideDisplacement.value.roundToPx()
                }

                placeableThumb.placeRelative(
                    x = when (settings.side) {
                        ScrollbarLayoutSide.Start -> 0
                        ScrollbarLayoutSide.End -> constraints.maxWidth - placeableThumb.width
                    } + hideDisplacementPx,
                    y = offset
                )

                placeableIndicator.placeRelative(
                    x = when (settings.side) {
                        ScrollbarLayoutSide.Start -> 0 + placeableThumb.width
                        ScrollbarLayoutSide.End -> constraints.maxWidth - placeableThumb.width - placeableIndicator.width
                    } + hideDisplacementPx,
                    y = offset + placeableThumb.height / 2 - placeableIndicator.height / 2
                )
                placeableScrollbarArea.placeRelative(
                    x = when (settings.side) {
                        ScrollbarLayoutSide.Start -> 0
                        ScrollbarLayoutSide.End -> constraints.maxWidth - placeableScrollbarArea.width
                    },
                    y = 0
                )

            }
        }
    )
}



