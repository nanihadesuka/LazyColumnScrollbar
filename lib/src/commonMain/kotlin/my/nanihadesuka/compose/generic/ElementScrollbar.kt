package my.nanihadesuka.compose.generic

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import my.nanihadesuka.compose.ScrollbarSelectionMode
import my.nanihadesuka.compose.ScrollbarSettings
import my.nanihadesuka.compose.controller.StateController
import my.nanihadesuka.compose.foundation.ScrollbarLayoutSettings

@Composable
internal fun <IndicatorValue> ElementScrollbar(
    orientation: Orientation,
    stateController: StateController<IndicatorValue>,
    modifier: Modifier,
    settings: ScrollbarSettings,
    indicatorContent: (@Composable (indicatorValue: IndicatorValue, isThumbSelected: Boolean) -> Unit)?,
) {
    val layoutSettings = remember(settings) {
        ScrollbarLayoutSettings(
            scrollbarPadding = settings.scrollbarPadding,
            thumbShape = settings.thumbShape,
            thumbThickness = settings.thumbThickness,
            thumbUnselectedColor = settings.thumbUnselectedColor,
            thumbSelectedColor = settings.thumbSelectedColor,
            side = settings.side,
            selectionActionable = settings.selectionActionable,
            hideEasingAnimation = settings.hideEasingAnimation,
            hideDisplacement = settings.hideDisplacement,
            hideDelayMillis = settings.hideDelayMillis,
            durationAnimationMillis = settings.durationAnimationMillis,
        )
    }

    val indicator: (@Composable () -> Unit)? = remember(stateController, indicatorContent) {
        indicatorContent?.let {
            { it(stateController.indicatorValue(), stateController.isSelected.value) }
        }
    }

    BoxWithConstraints(modifier) {
        val maxLengthPixels = when (orientation) {
            Orientation.Vertical -> constraints.maxHeight
            Orientation.Horizontal -> constraints.maxWidth
        }.toFloat()

        ScrollbarLayout(
            orientation = orientation,
            thumbSizeNormalized = stateController.thumbSizeNormalized,
            thumbOffsetNormalized = stateController.thumbOffsetNormalized,
            thumbIsInAction = stateController.thumbIsInAction,
            thumbIsSelected = stateController.isSelected,
            settings = layoutSettings,
            indicator = indicator,
            draggableModifier = Modifier.draggable(
                state = rememberDraggableState { deltaPixel ->
                    stateController.onDraggableState(
                        deltaPixels = deltaPixel,
                        maxLengthPixels = maxLengthPixels
                    )
                },
                orientation = orientation,
                enabled = settings.selectionMode != ScrollbarSelectionMode.Disabled,
                startDragImmediately = true,
                onDragStarted = { offsetPixel ->
                    stateController.onDragStarted(
                        offsetPixels = when (orientation) {
                            Orientation.Horizontal -> offsetPixel.x
                            Orientation.Vertical -> offsetPixel.y
                        },
                        maxLengthPixels = maxLengthPixels
                    )
                },
                onDragStopped = {
                    stateController.onDragStopped()
                }
            )
        )
    }
}
