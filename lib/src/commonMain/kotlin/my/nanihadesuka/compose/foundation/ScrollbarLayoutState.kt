package my.nanihadesuka.compose.foundation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.tween
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import my.nanihadesuka.compose.ScrollbarSelectionActionable

@Composable
internal fun rememberScrollbarLayoutState(
    thumbIsInAction: State<Boolean>,
    thumbIsSelected: State<Boolean>,
    settings: ScrollbarLayoutSettings,
): ScrollbarLayoutState {
    val settingsUpdated by rememberUpdatedState(settings)
    val activeDraggableState = remember {
        // Read initial state without subscribing the layout recompose scope to thumbIsInAction.
        mutableStateOf(Snapshot.withoutReadObservation { thumbIsInAction.value })
    }
    val hideAlphaAnimatable = remember { Animatable(0f, Float.VectorConverter) }
    val hideDisplacementAnimatable = remember { Animatable(settings.hideDisplacement, Dp.VectorConverter) }
    val selectedFractionAnimatable = remember { Animatable(0f, Float.VectorConverter) }

    LaunchedEffect(thumbIsInAction, thumbIsSelected) {
        var initialized = false
        snapshotFlow { Triple(thumbIsInAction.value, thumbIsSelected.value, settingsUpdated) }
            .distinctUntilChanged()
            .collectLatest { (inAction, selected, currentSettings) ->
                val targetSelectedFraction = if (selected) 1f else 0f

                if (!initialized) {
                    initialized = true
                    hideAlphaAnimatable.snapTo(if (inAction) 1f else 0f)
                    hideDisplacementAnimatable.snapTo(if (inAction) 0.dp else currentSettings.hideDisplacement)
                    selectedFractionAnimatable.snapTo(targetSelectedFraction)
                    activeDraggableState.value = inAction
                    return@collectLatest
                }

                coroutineScope {
                    launch {
                        selectedFractionAnimatable.animateTo(targetSelectedFraction, tween(durationMillis = 50))
                    }

                    if (inAction) {
                        activeDraggableState.value = true
                        val showDuration = currentSettings.durationAnimationMillis / 4
                        launch { hideAlphaAnimatable.animateTo(1f, tween(durationMillis = showDuration, easing = currentSettings.hideEasingAnimation)) }
                        launch { hideDisplacementAnimatable.animateTo(0.dp, tween(durationMillis = showDuration, easing = currentSettings.hideEasingAnimation)) }
                    } else {
                        delay(currentSettings.hideDelayMillis.toLong())
                        launch { hideAlphaAnimatable.animateTo(0f, tween(durationMillis = currentSettings.durationAnimationMillis, easing = currentSettings.hideEasingAnimation)) }
                        launch {
                            hideDisplacementAnimatable.animateTo(
                                currentSettings.hideDisplacement,
                                tween(durationMillis = currentSettings.durationAnimationMillis, easing = currentSettings.hideEasingAnimation),
                            )
                        }
                        launch {
                            delay(currentSettings.durationAnimationMillis.toLong())
                            activeDraggableState.value = false
                        }
                    }
                }
            }
    }

    val activeDraggableModifier = remember {
        derivedStateOf {
            settingsUpdated.selectionActionable == ScrollbarSelectionActionable.Always || activeDraggableState.value
        }
    }

    val thumbColor = remember {
        derivedStateOf {
            lerp(settingsUpdated.thumbUnselectedColor, settingsUpdated.thumbSelectedColor, selectedFractionAnimatable.value)
        }
    }

    return remember {
        ScrollbarLayoutState(
            activeDraggableModifier = activeDraggableModifier,
            thumbColor = thumbColor,
            hideDisplacement = hideDisplacementAnimatable.asState(),
            hideAlpha = hideAlphaAnimatable.asState(),
        )
    }
}

internal data class ScrollbarLayoutState(
    val activeDraggableModifier: State<Boolean>,
    val thumbColor: State<Color>,
    val hideAlpha: State<Float>,
    val hideDisplacement: State<Dp>
)
