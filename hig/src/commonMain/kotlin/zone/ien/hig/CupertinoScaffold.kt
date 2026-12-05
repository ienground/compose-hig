/*
 * Copyright (c) 2023-2024. Compose Cupertino project and open source contributors.
 * Copyright (c) 2025. Scott Lanoue.
 * Copyright (c) 2026. IENGROUND of IENLAB.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */



package zone.ien.hig

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.MutableWindowInsets
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.onConsumedWindowInsetsChanged
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.draw.clipToBounds
import zone.ien.hig.utils.cupertinoReduceTransparency
import zone.ien.hig.utils.LocalCupertinoBackdropCoordinates
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.structuralEqualityPolicy
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.ScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.offset
import androidx.compose.ui.util.fastForEach
import androidx.compose.ui.util.fastMap
import androidx.compose.ui.util.fastMapNotNull
import androidx.compose.ui.util.fastMaxOfOrNull
import zone.ien.hig.theme.CupertinoTheme
import zone.ien.hig.utils.CupertinoGlassDefaults
import zone.ien.hig.utils.LocalCupertinoBackdrop
import zone.ien.hig.utils.LocalCupertinoDialogBackdrop
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.drawPlainBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.runtimeShaderEffect

/**
 * Scaffold implements the basic cupertino and material design visual layout structure.
 *
 * This component provides API to put together several cupertino components to construct your
 * screen, by ensuring proper layout strategy for them and collecting necessary data so these
 * components will work together correctly.
 *
 * Duo에서는 시스템 예약 영역에 맞춰 버튼과 탭을 세로로 배치합니다.
 * 오른쪽 세로 바가 배치될 때는 주 콘텐츠의 스크롤 방향에 따라 상단 제목과 배경을 숨기거나 표시합니다.
 * 중첩 스캐폴드는 전체 폭을 유지하고, 가로 인셋은 가장 안쪽 본문에 한 번 적용합니다.
 *
 * @param modifier the [Modifier] to be applied to this scaffold
 * @param topBar top app bar of the screen, typically a [CupertinoTopAppBar]
 * @param bottomBar bottom bar of the screen, typically a [CupertinoTopAppBar]
 * @param snackbarHost component to host Snackbars
 * @param floatingActionButton Main action button of the screen, typically a FloatingActionButton
 * @param floatingActionButtonPosition position of the FAB on the screen. See [FabPosition].
 * @param containerColor the color used for the background of this scaffold. Use [Color.Transparent]
 * to have no color.
 * @param contentColor the preferred color for content inside this scaffold
 * @param contentWindowInsets window insets to be passed to [content] slot via [PaddingValues]
 * params. Scaffold will take the insets into account from the top/bottom only if the [topBar]/
 * [bottomBar] are not present, as the scaffold expect [topBar]/[bottomBar] to handle insets
 * instead. 부모 레이아웃에서 이미 소비한 인셋은 제외합니다.
 * @param appBarsBlurAlpha app bars opacity level. Default lvl is similar to iOS one and
 * supports [LocalCupertinoReduceTransparency]
 * @param appBarsBlurRadius app bars blur radius. Default radius is similar to iOS one and
 * supports [LocalCupertinoReduceTransparency]
 * @param content content of the screen. The lambda receives a [PaddingValues] that should be
 * applied to the content root via [Modifier.padding] and [Modifier.consumeWindowInsets] to
 * properly offset top and bottom bars. If using [Modifier.verticalScroll] or lazy lists,
 * apply this modifier to the child of the scroll, and not on the scrollable container itself.
 *
 * 플랫폼이 내비게이션 바를 그리는 화면([LocalCupertinoNativeBarsPadding]이 있는 화면)에서는 [topBar]를
 * 그리지 않고, [contentWindowInsets]가 여백을 두는 변을 플랫폼 바 여백으로 바꿉니다([withCupertinoNativeBars]).
 */
@Composable
@ExperimentalCupertinoApi
fun CupertinoScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    snackbarHost: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    floatingActionButtonPosition: FabPosition = FabPosition.End,
    containerColor: Color = CupertinoScaffoldDefaults.containerColor,
    contentColor: Color = CupertinoScaffoldDefaults.contentColor,
    contentWindowInsets: WindowInsets = CupertinoScaffoldDefaults.contentWindowInsets,
    appBarsBlurAlpha: Float = CupertinoScaffoldDefaults.resolvedAppBarsBlurAlpha,
    appBarsBlurRadius: Dp = CupertinoScaffoldDefaults.resolvedAppBarsBlurRadius,
    hasNavigationTitle: Boolean = false,
    content: @Composable (PaddingValues) -> Unit,
) {
    CupertinoScaffold(
        modifier = modifier,
        topBar = topBar,
        bottomBar = bottomBar,
        snackbarHost = snackbarHost,
        floatingActionButton = floatingActionButton,
        floatingActionButtonPosition = floatingActionButtonPosition,
        containerColor = containerColor,
        contentColor = contentColor,
        contentWindowInsets = contentWindowInsets,
        appBarsBlurAlpha = appBarsBlurAlpha,
        appBarsBlurRadius = appBarsBlurRadius,
        hasNavigationTitle = hasNavigationTitle,
        bottomBarBackdropEnabled = true,
        content = content,
    )
}

/**
 * 하단 바 위쪽 backdrop 표시 여부를 설정합니다.
 *
 * @param bottomBarBackdropEnabled `false`면 하단 backdrop을 표시하지 않습니다.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
@ExperimentalCupertinoApi
fun CupertinoScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    bottomBarBackdropEnabled: Boolean,
    snackbarHost: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    floatingActionButtonPosition: FabPosition = FabPosition.End,
    containerColor: Color = CupertinoScaffoldDefaults.containerColor,
    contentColor: Color = CupertinoScaffoldDefaults.contentColor,
    contentWindowInsets: WindowInsets = CupertinoScaffoldDefaults.contentWindowInsets,
    appBarsBlurAlpha: Float = CupertinoScaffoldDefaults.resolvedAppBarsBlurAlpha,
    appBarsBlurRadius: Dp = CupertinoScaffoldDefaults.resolvedAppBarsBlurRadius,
    hasNavigationTitle: Boolean = false,
    content: @Composable (PaddingValues) -> Unit,
) {
    val ownsRightSystemArea = LocalCupertinoRightSystemArea.current
    val barPlacement = if (!ownsRightSystemArea || LocalCupertinoSheetPresentation.current is PresentationStyle.Modal) {
        null
    } else {
        val placement by rememberCupertinoVerticalBarPlacement()
        placement
    }
    val verticalBarPlacement = barPlacement?.takeIf { it.width > 0.dp }
    // 플랫폼 바가 있으면 그 여백이 시스템 영역(상태 바, 홈 인디케이터, 키보드)까지 포함한다.
    // contentWindowInsets가 여백을 두는 변만 플랫폼 바 여백으로 바꾼다(0인 변은 0).
    val nativeBarsPadding = LocalCupertinoNativeBarsPadding.current
    val baseWindowInsets = contentWindowInsets.withCupertinoNativeBars()
    val paneWindowInsets = if (ownsRightSystemArea) baseWindowInsets else
        baseWindowInsets.only(WindowInsetsSides.Left + WindowInsetsSides.Vertical)
    val layoutWindowInsets = if (verticalBarPlacement != null) {
        paneWindowInsets.union(WindowInsets(right = verticalBarPlacement.width))
    } else {
        paneWindowInsets
    }
    val remainingWindowInsets = remember(layoutWindowInsets) {
        MutableWindowInsets(layoutWindowInsets)
    }
    val density = LocalDensity.current
    val nativeContentPadding = if (nativeBarsPadding != null) {
        remember(remainingWindowInsets, density) { NativeBarsContentPadding(remainingWindowInsets, density) }
    } else {
        null
    }
    var isTopBarHidden by remember(verticalBarPlacement != null) { mutableStateOf(false) }
    val topBarVisibility = animateFloatAsState(
        targetValue = if (verticalBarPlacement != null && isTopBarHidden) 0f else 1f,
        animationSpec = cupertinoTween(240),
        label = "CupertinoTopBarVisibility",
    )
    val currentBarPlacement by rememberUpdatedState(verticalBarPlacement)
    val scrollOffset = remember { mutableStateOf(0f) }
    val scrollSource = remember { mutableStateOf<ScrollableState?>(null) }
    val scrollEdgeTarget by remember(density) {
        derivedStateOf(structuralEqualityPolicy()) {
            (scrollOffset.value / with(density) { 24.dp.toPx() }).coerceIn(0f, 1f)
        }
    }
    val scrollEdgeProgress = animateFloatAsState(
        scrollEdgeTarget,
        animationSpec = spring(dampingRatio = 1f, stiffness = 600f),
        label = "TopScrollEdge",
    )
    val scrollConnection = remember(verticalBarPlacement != null) {
        object : NestedScrollConnection {
            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (currentBarPlacement != null && consumed.y != 0f &&
                    scrollSource.value?.isScrollInProgress != false
                ) {
                    isTopBarHidden = consumed.y < 0f
                }
                if (scrollSource.value != null) return Offset.Zero
                scrollOffset.value = if (available.y > 0f && consumed.y == 0f) 0f
                else (scrollOffset.value - consumed.y).coerceAtLeast(0f)
                return Offset.Zero
            }
        }
    }
    val contentCoordinates = remember { mutableStateOf<LayoutCoordinates?>(null) }
    val hasSoftBottomEdge = LocalScaffoldSoftBottomEdge.current && verticalBarPlacement == null
    val sheetBackdrop = LocalCupertinoSheetBackdrop.current.takeIf { containerColor == Color.Transparent }
    val backgroundBackdrop = rememberLayerBackdrop {
        drawRect(containerColor)
        drawContent()
    }
    val contentBackdrop = rememberLayerBackdrop {
        drawRect(containerColor)
        drawContent()
    }
    val softBottomEdgeTint = if (hasSoftBottomEdge) {
        CupertinoGlassDefaults.panelTint.copy(alpha = 0.16f)
    } else {
        Color.Transparent
    }
    val scaffoldCoordinates =
        remember {
            mutableStateOf<LayoutCoordinates?>(null)
        }
    val topBarHeight =
        remember {
            mutableStateOf(0f)
        }

    CupertinoSurface(
        modifier =
            modifier
                .onConsumedWindowInsetsChanged {
                    remainingWindowInsets.insets = layoutWindowInsets.exclude(it)
                }
                .then(if (barPlacement != null) Modifier.clipToBounds() else Modifier)
                .nestedScroll(scrollConnection)
                .onGloballyPositioned {
                    scaffoldCoordinates.value = it
                },
        color = containerColor,
        contentColor = contentColor,
    ) {
        val appbarState = remember { AppBarsState() }

        CompositionLocalProvider(
            LocalNavigationTitleVisible provides
                rememberSaveable(hasNavigationTitle && nativeBarsPadding == null) {
                    mutableStateOf(
                        hasNavigationTitle && nativeBarsPadding == null,
                    )
                },
            LocalNavigationTitleProgress provides
                rememberSaveable(hasNavigationTitle && nativeBarsPadding == null) {
                    mutableStateOf(if (hasNavigationTitle && nativeBarsPadding == null) 0f else 1f)
                },
            LocalTopScrollOffset provides scrollOffset,
            LocalTopScrollSource provides scrollSource,
            LocalTopScrollEdgeProgress provides scrollEdgeProgress,
            LocalCupertinoBackdropCoordinates provides contentCoordinates,
            LocalScaffoldCoordinates provides scaffoldCoordinates,
            LocalTopBarHeight provides topBarHeight,
            LocalScaffoldInsets provides remainingWindowInsets,
            LocalCupertinoVerticalBarPlacement provides barPlacement,
        ) {
            CompositionLocalProvider(
                LocalCupertinoBackdrop provides contentBackdrop,
                LocalCupertinoDialogBackdrop provides contentBackdrop,
            ) {
                ScaffoldLayout(
                    contentBackdrop = contentBackdrop,
                    backgroundBackdrop = backgroundBackdrop,
                    sheetBackdrop = sheetBackdrop,
                    contentCoordinates = contentCoordinates,
                    topBarHeightLocal = topBarHeight,
                    topBarVisibility = topBarVisibility,
                    verticalBarPlacement = verticalBarPlacement,
                    fabPosition = floatingActionButtonPosition,
                    topBar = {
                        // 플랫폼 바가 상단 바 자리를 대신한다.
                        if (nativeBarsPadding == null) {
                            CompositionLocalProvider(
                                LocalContainerColor provides Color.Transparent,
                                LocalAppBarsState provides appbarState,
                                content = topBar,
                            )
                        }
                    },
                    bottomBar = {
                        CompositionLocalProvider(
                            LocalContainerColor provides Color.Transparent,
                            LocalAppBarsState provides appbarState,
                        ) {
                            if (hasSoftBottomEdge) {
                                Column {
                                    Box(
                                        Modifier
                                            .fillMaxWidth()
                                            .height(20.dp)
                                            .drawBackdrop(
                                                backdrop = contentBackdrop,
                                                shape = { RectangleShape },
                                                effects = {
                                                    blur(CupertinoGlassDefaults.blurRadius.toPx())
                                                    runtimeShaderEffect(
                                                        "BottomEdgeFalloff",
                                                        """
                                                            uniform shader content;
                                                            uniform float2 size;

                                                            half4 main(float2 coord) {
                                                                float opacity = smoothstep(0.0, size.y, coord.y);
                                                                return content.eval(coord) * opacity;
                                                            }
                                                        """.trimIndent(),
                                                        "content",
                                                    ) {
                                                        setFloatUniform("size", size.width, size.height)
                                                    }
                                                },
                                                onDrawSurface = {
                                                    drawRect(
                                                        brush = Brush.verticalGradient(
                                                            colors = listOf(
                                                                Color.Transparent,
                                                                softBottomEdgeTint,
                                                            ),
                                                        ),
                                                    )
                                                },
                                            ),
                                    )
                                    bottomBar()
                                }
                            } else {
                                bottomBar()
                            }
                        }
                    },
                    content = content,
                    nativeContentPadding = nativeContentPadding,
                    snackbar = snackbarHost,
                    contentWindowInsets = remainingWindowInsets,
                    fab = floatingActionButton,
                    appBarsAlpha = appBarsBlurAlpha,
                    appBarsBlurRadius = appBarsBlurRadius,
                    appBarsState = appbarState,
                    containerColor = containerColor,
                    bottomBarBackdropEnabled = bottomBarBackdropEnabled,
                )
            }
        }
    }
}

/**
 * 가장자리 구분선을 선택적으로 표시하는 Cupertino 스캐폴드입니다.
 *
 * 하단 막대와 콘텐츠가 자연스럽게 이어져야 하는 화면에서 [hasSoftBottomEdge]를 켭니다.
 */
@Composable
@ExperimentalCupertinoApi
fun CupertinoScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    snackbarHost: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    floatingActionButtonPosition: FabPosition = FabPosition.End,
    containerColor: Color = CupertinoScaffoldDefaults.containerColor,
    contentColor: Color = CupertinoScaffoldDefaults.contentColor,
    contentWindowInsets: WindowInsets = CupertinoScaffoldDefaults.contentWindowInsets,
    appBarsBlurAlpha: Float = CupertinoScaffoldDefaults.resolvedAppBarsBlurAlpha,
    appBarsBlurRadius: Dp = CupertinoScaffoldDefaults.resolvedAppBarsBlurRadius,
    hasNavigationTitle: Boolean = false,
    hasSoftBottomEdge: Boolean,
    content: @Composable (PaddingValues) -> Unit,
) {
    CupertinoScaffold(
        modifier = modifier,
        topBar = topBar,
        bottomBar = bottomBar,
        snackbarHost = snackbarHost,
        floatingActionButton = floatingActionButton,
        floatingActionButtonPosition = floatingActionButtonPosition,
        containerColor = containerColor,
        contentColor = contentColor,
        contentWindowInsets = contentWindowInsets,
        appBarsBlurAlpha = appBarsBlurAlpha,
        appBarsBlurRadius = appBarsBlurRadius,
        hasNavigationTitle = hasNavigationTitle,
        hasSoftBottomEdge = hasSoftBottomEdge,
        bottomBarBackdropEnabled = true,
        content = content,
    )
}

/**
 * 하단 바 위쪽 backdrop 표시 여부를 설정합니다.
 *
 * @param bottomBarBackdropEnabled `false`면 하단 backdrop을 표시하지 않습니다.
 */
@Composable
@ExperimentalCupertinoApi
fun CupertinoScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    bottomBarBackdropEnabled: Boolean,
    snackbarHost: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    floatingActionButtonPosition: FabPosition = FabPosition.End,
    containerColor: Color = CupertinoScaffoldDefaults.containerColor,
    contentColor: Color = CupertinoScaffoldDefaults.contentColor,
    contentWindowInsets: WindowInsets = CupertinoScaffoldDefaults.contentWindowInsets,
    appBarsBlurAlpha: Float = CupertinoScaffoldDefaults.resolvedAppBarsBlurAlpha,
    appBarsBlurRadius: Dp = CupertinoScaffoldDefaults.resolvedAppBarsBlurRadius,
    hasNavigationTitle: Boolean = false,
    hasSoftBottomEdge: Boolean,
    content: @Composable (PaddingValues) -> Unit,
) {
    CompositionLocalProvider(LocalScaffoldSoftBottomEdge provides hasSoftBottomEdge) {
        CupertinoScaffold(
            modifier = modifier,
            topBar = topBar,
            bottomBar = bottomBar,
            snackbarHost = snackbarHost,
            floatingActionButton = floatingActionButton,
            floatingActionButtonPosition = floatingActionButtonPosition,
            containerColor = containerColor,
            contentColor = contentColor,
            contentWindowInsets = contentWindowInsets,
            appBarsBlurAlpha = appBarsBlurAlpha,
            appBarsBlurRadius = appBarsBlurRadius,
            hasNavigationTitle = hasNavigationTitle,
            bottomBarBackdropEnabled = bottomBarBackdropEnabled,
            content = content,
        )
    }
}

@Composable
private fun ScaffoldLayout(
    contentBackdrop: LayerBackdrop,
    backgroundBackdrop: LayerBackdrop,
    sheetBackdrop: LayerBackdrop?,
    contentCoordinates: MutableState<LayoutCoordinates?>,
    appBarsState: AppBarsState,
    topBarHeightLocal: MutableState<Float>,
    topBarVisibility: State<Float>,
    verticalBarPlacement: CupertinoVerticalBarPlacement?,
    fabPosition: FabPosition,
    topBar: @Composable () -> Unit,
    content: @Composable (PaddingValues) -> Unit,
    nativeContentPadding: NativeBarsContentPadding?,
    snackbar: @Composable () -> Unit,
    fab: @Composable () -> Unit,
    contentWindowInsets: WindowInsets,
    appBarsAlpha: Float,
    appBarsBlurRadius: Dp,
    containerColor: Color,
    bottomBarBackdropEnabled: Boolean,
    bottomBar: @Composable () -> Unit,
) {
    SubcomposeLayout { constraints ->
        val layoutWidth = constraints.maxWidth
        val layoutHeight = constraints.maxHeight

        val looseConstraints = constraints.copy(minWidth = 0, minHeight = 0)

        layout(layoutWidth, layoutHeight) {
            val railWidth = verticalBarPlacement?.width?.roundToPx()?.coerceAtMost(layoutWidth) ?: 0
            val topBarMeasurables = subcompose(ScaffoldLayoutContent.TopBar, topBar)
            val verticalTopBarPlaceables = topBarMeasurables
                .filter { it.layoutId == CupertinoVerticalTopBar }
                .map { it.measure(looseConstraints.copy(minWidth = railWidth, maxWidth = railWidth)) }
            val topBarPlaceables = topBarMeasurables
                .filter { it.layoutId != CupertinoVerticalTopBar }
                .map {
                    it.measure(looseConstraints)
                }

            val topBarHeight = topBarPlaceables.fastMaxOfOrNull { it.height } ?: 0
            topBarHeightLocal.value = topBarHeight.toFloat()
            val snackbarPlaceables =
                subcompose(ScaffoldLayoutContent.Snackbar, snackbar).fastMap {
                    // respect only bottom and horizontal for snackbar and fab
                    val leftInset =
                        contentWindowInsets
                            .getLeft(this@SubcomposeLayout, layoutDirection)
                    val rightInset =
                        contentWindowInsets
                            .getRight(this@SubcomposeLayout, layoutDirection)
                    val bottomInset = contentWindowInsets.getBottom(this@SubcomposeLayout)
                    // offset the snackbar constraints by the insets values
                    it.measure(
                        looseConstraints.offset(
                            -leftInset - rightInset,
                            -bottomInset,
                        ),
                    )
                }

            val snackbarHeight = snackbarPlaceables.fastMaxOfOrNull { it.height } ?: 0
            val snackbarWidth = snackbarPlaceables.fastMaxOfOrNull { it.width } ?: 0

            val fabPlaceables =
                subcompose(ScaffoldLayoutContent.Fab, fab).fastMapNotNull { measurable ->
                    // respect only bottom and horizontal for snackbar and fab
                    val leftInset =
                        contentWindowInsets.getLeft(this@SubcomposeLayout, layoutDirection)
                    val rightInset =
                        contentWindowInsets.getRight(this@SubcomposeLayout, layoutDirection)
                    val bottomInset = contentWindowInsets.getBottom(this@SubcomposeLayout)
                    measurable
                        .measure(
                            looseConstraints.offset(
                                -leftInset - rightInset,
                                -bottomInset,
                            ),
                        ).takeIf { it.height != 0 && it.width != 0 }
                }

            val fabPlacement =
                if (fabPlaceables.isNotEmpty()) {
                    val fabWidth = fabPlaceables.fastMaxOfOrNull { it.width } ?: 0
                    val fabHeight = fabPlaceables.fastMaxOfOrNull { it.height } ?: 0
                    val leftInset = contentWindowInsets.getLeft(this@SubcomposeLayout, layoutDirection)
                    val rightInset = contentWindowInsets.getRight(this@SubcomposeLayout, layoutDirection)
                    // FAB distance from the left of the layout, taking into account LTR / RTL
                    val fabLeftOffset =
                        if (fabPosition == FabPosition.End) {
                            if (layoutDirection == LayoutDirection.Ltr) {
                                layoutWidth - rightInset - FabSpacing.roundToPx() - fabWidth
                            } else {
                                leftInset + FabSpacing.roundToPx()
                            }
                        } else {
                            leftInset + (layoutWidth - leftInset - rightInset - fabWidth) / 2
                        }

                    FabPlacement(
                        left = fabLeftOffset,
                        width = fabWidth,
                        height = fabHeight,
                    )
                } else {
                    null
                }

            val bottomBarMeasurables =
                subcompose(ScaffoldLayoutContent.BottomBar) {
                    CompositionLocalProvider(
                        LocalFabPlacement provides fabPlacement,
                        content = bottomBar,
                    )
                }
            val verticalBottomBarPlaceables = bottomBarMeasurables
                .filter { it.layoutId == CupertinoVerticalBottomBar }
                .map { it.measure(looseConstraints.copy(minWidth = railWidth, maxWidth = railWidth)) }
            val bottomBarPlaceables = bottomBarMeasurables
                .filter { it.layoutId != CupertinoVerticalBottomBar }
                .map { it.measure(looseConstraints) }

            val bottomBarHeight = bottomBarPlaceables.fastMaxOfOrNull { it.height }
            val fabOffsetFromBottom =
                fabPlacement?.let {
                    if (bottomBarHeight == null) {
                        it.height + FabSpacing.roundToPx() +
                            contentWindowInsets.getBottom(this@SubcomposeLayout)
                    } else {
                        // Total height is the bottom bar height + the FAB height + the padding
                        // between the FAB and bottom bar
                        bottomBarHeight + it.height + FabSpacing.roundToPx()
                    }
                }

            val snackbarOffsetFromBottom =
                if (snackbarHeight != 0) {
                    snackbarHeight +
                        (
                            fabOffsetFromBottom ?: bottomBarHeight
                                ?: contentWindowInsets.getBottom(this@SubcomposeLayout)
                        )
                } else {
                    0
                }

            if (nativeContentPadding != null) {
                val height = bottomBarHeight.takeIf { bottomBarPlaceables.isNotEmpty() }
                if (nativeContentPadding.bottomBarHeight != height) nativeContentPadding.bottomBarHeight = height
            }

            val bodyContentPlaceables =
                subcompose(ScaffoldLayoutContent.MainContent) {
                    val insets = contentWindowInsets.asPaddingValues(this@SubcomposeLayout)
                    // 플랫폼 바 여백은 프레임마다 바뀔 수 있다(큰 제목이 접히는 동안). 같은 객체를 넘겨
                    // 콘텐츠가 레이아웃 시점에 읽게 한다.
                    val innerPadding = nativeContentPadding ?:
                        PaddingValues(
                            top =
                                if (topBarPlaceables.isEmpty()) {
                                    insets.calculateTopPadding()
                                } else {
                                    topBarHeight.toDp()
                                },
                            bottom =
                                if (bottomBarPlaceables.isEmpty() || bottomBarHeight == null) {
                                    insets.calculateBottomPadding()
                                } else {
                                    bottomBarHeight.toDp()
                                },
                            start = insets.calculateStartPadding((this@SubcomposeLayout).layoutDirection),
                            end = insets.calculateEndPadding((this@SubcomposeLayout).layoutDirection),
                        )

                    val isTopBarTransparent =
                        appBarsState.isTopBarTransparent.value

                    val isBottomBarTransparent =
                        appBarsState.isBottomBarTransparent.value

                    val topBarColor =
                        appBarsState.topBarColor.value.takeIf {
                            it.isSpecified
                        }

                    val bottomBarColor =
                        appBarsState.bottomBarColor.value.takeIf {
                            it.isSpecified
                        }

                    val topColor =
                        if (topBarColor != null) {
                            if (isTopBarTransparent) {
                                topBarColor.copy(alpha = 0f)
                            } else {
                                topBarColor.copy(alpha = appBarsAlpha)
                            }
                        } else {
                            null
                        }

                    val bottomColor =
                        if (bottomBarColor != null) {
                            if (isBottomBarTransparent) {
                                bottomBarColor.copy(alpha = 0f)
                            } else {
                                bottomBarColor.copy(alpha = appBarsAlpha)
                            }
                        } else {
                            null
                        }

                    val topModifier =
                        if (
                            appBarsAlpha < Float.MIN_VALUE ||
                            isTopBarTransparent ||
                            topBarColor == null ||
                            topColor == null
                        ) {
                            Modifier
                        } else {
                            Modifier.haze(
                                Rect(
                                    left = 0f,
                                    top = 0f,
                                    right = layoutWidth.toFloat(),
                                    bottom = topBarHeight * topBarVisibility.value,
                                ),
                                backgroundColor = topBarColor,
                                tint = topColor,
                                blurRadius = appBarsBlurRadius,
                            )
                        }

                    val bottomModifier =
                        if (
                            appBarsAlpha < Float.MIN_VALUE ||
                            isBottomBarTransparent ||
                            bottomBarColor == null ||
                            bottomColor == null
                        ) {
                            Modifier
                        } else {
                            Modifier.haze(
                                Rect(
                                    left = 0f,
                                    top = layoutHeight - (bottomBarHeight ?: 0f).toFloat(),
                                    right = layoutWidth.toFloat(),
                                    bottom = layoutHeight.toFloat(),
                                ),
                                backgroundColor = bottomBarColor,
                                tint = bottomColor,
                                blurRadius = appBarsBlurRadius,
                            )
                        }

                    Box(
                        modifier =
                            topModifier
                                .then(bottomModifier)
                                .layerBackdrop(contentBackdrop)
                                .onGloballyPositioned { contentCoordinates.value = it }
                                // 플랫폼 바 여백에 키보드가 가린 영역이 이미 들어 있다.
                                .then(
                                    if (nativeContentPadding != null) {
                                        Modifier.consumeWindowInsets(WindowInsets.ime)
                                    } else {
                                        Modifier
                                    },
                                ),
                    ) {
                        Box(
                            Modifier
                                .matchParentSize()
                                .layerBackdrop(backgroundBackdrop)
                                .then(
                                    if (sheetBackdrop != null) {
                                        Modifier.drawPlainBackdrop(
                                            backdrop = sheetBackdrop,
                                            shape = { RectangleShape },
                                            effects = {},
                                        )
                                    } else {
                                        Modifier
                                    },
                                ),
                        )
                        CompositionLocalProvider(LocalCupertinoBackdrop provides backgroundBackdrop) {
                            content(innerPadding)
                        }
                    }
                }.fastMap { it.measure(looseConstraints) }

            val bottomBarBackdropPlaceables =
                if (bottomBarBackdropEnabled && bottomBarHeight != null && bottomBarHeight > 0) {
                    subcompose(ScaffoldLayoutContent.BottomBarBackdrop) {
                        val bottomBarColor =
                            appBarsState.bottomBarColor.value.takeIf {
                                it.isSpecified
                            } ?: containerColor
                        val bottomBackdropHeight =
                            with(LocalDensity.current) {
                                bottomBarHeight.toDp() + 64.dp
                            }

                        Box(Modifier.fillMaxSize()) {
                            Box(
                                modifier =
                                    Modifier
                                        .align(Alignment.BottomCenter)
                                        .fillMaxWidth()
                                        .height(bottomBackdropHeight)
                                        .drawPlainBackdrop(
                                            backdrop = contentBackdrop,
                                            shape = { RectangleShape },
                                            effects = {
                                                blur(appBarsBlurRadius.toPx())
                                                runtimeShaderEffect(
                                                    "BottomEdgeBackdropMask",
                                                    """
                                                        uniform shader content;
                                                        uniform float2 size;
                                                        layout(color) uniform half4 tint;
                                                        uniform float tintIntensity;

                                                        half4 main(float2 coord) {
                                                            float progress = clamp(coord.y / size.y, 0.0, 1.0);
                                                            float edgeAlpha = smoothstep(0.0, 0.58, progress);
                                                            half4 blurred = content.eval(coord) * edgeAlpha;
                                                            half4 tintLayer = tint * edgeAlpha;
                                                            return mix(blurred, tintLayer, tintIntensity);
                                                        }
                                                    """.trimIndent(),
                                                    "content",
                                                ) {
                                                    setFloatUniform("size", size.width, size.height)
                                                    setColorUniform("tint", bottomBarColor.copy(alpha = appBarsAlpha))
                                                    setFloatUniform("tintIntensity", 0.24f)
                                                }
                                            },
                                        ),
                            )
                        }
                    }.fastMap { it.measure(looseConstraints) }
                } else {
                    emptyList()
                }

            // Placing to control drawing order to match default elevation of each placeable

            bodyContentPlaceables.fastForEach {
                it.place(0, 0)
            }
            bottomBarBackdropPlaceables.fastForEach {
                it.place(0, 0)
            }
            topBarPlaceables.fastForEach {
                it.placeWithLayer(0, 0) {
                    translationY = -topBarHeight * (1f - topBarVisibility.value)
                    alpha = topBarVisibility.value
                }
            }
            verticalTopBarPlaceables.fastForEach {
                it.place(layoutWidth - railWidth, 0)
            }
            verticalBottomBarPlaceables.fastForEach {
                it.place(layoutWidth - railWidth, layoutHeight - it.height)
            }
            snackbarPlaceables.fastForEach {
                it.place(
                    (layoutWidth - snackbarWidth) / 2 +
                        contentWindowInsets.getLeft(this@SubcomposeLayout, layoutDirection),
                    layoutHeight - snackbarOffsetFromBottom,
                )
            }
            // The bottom bar is always at the bottom of the layout
            bottomBarPlaceables.fastForEach {
                it.place(0, layoutHeight - (bottomBarHeight ?: 0))
            }
            // Explicitly not using placeRelative here as `leftOffset` already accounts for RTL
            fabPlacement?.let { placement ->
                fabPlaceables.fastForEach {
                    it.place(placement.left, layoutHeight - fabOffsetFromBottom!!)
                }
            }
        }
    }
}

/**
 * Object containing various default values for [CupertinoScaffold] component.
 */
@Immutable
object CupertinoScaffoldDefaults {
    val AppBarsBlurAlpha: Float
        get() = blurAlpha(Accessibility.isReduceTransparencyEnabled)

    val AppBarsBlurRadius: Dp
        get() = blurRadius(Accessibility.isReduceTransparencyEnabled)

    internal val resolvedAppBarsBlurAlpha: Float
        @Composable
        @ReadOnlyComposable
        get() = blurAlpha(cupertinoReduceTransparency)

    internal val resolvedAppBarsBlurRadius: Dp
        @Composable
        @ReadOnlyComposable
        get() = blurRadius(cupertinoReduceTransparency)

    private fun blurAlpha(reduceTransparency: Boolean): Float =
        if (reduceTransparency) .85f else .5f

    private fun blurRadius(reduceTransparency: Boolean): Dp =
        if (reduceTransparency) 50.dp else 40.dp

    /**
     * Default insets to be used and consumed by the scaffold content slot
     */
    val contentWindowInsets: WindowInsets
        @Composable
        get() = WindowInsets.systemBars

    val containerColor: Color
        @Composable
        @ReadOnlyComposable
        get() = CupertinoTheme.colorScheme.systemBackground

    val contentColor: Color
        @Composable
        @ReadOnlyComposable
        get() = CupertinoTheme.colorScheme.label
}

/**
 * The possible positions for a [FloatingActionButton] attached to a [Scaffold].
 */
@kotlin.jvm.JvmInline
value class FabPosition internal constructor(
    private val value: Int,
) {
    companion object {
        /**
         * Position FAB at the bottom of the screen in the center, above the [NavigationBar] (if it
         * exists)
         */
        val Center = FabPosition(0)

        /**
         * Position FAB at the bottom of the screen at the end, above the [NavigationBar] (if it
         * exists)
         */
        val End = FabPosition(1)
    }

    override fun toString(): String =
        when (this) {
            Center -> "FabPosition.Center"
            else -> "FabPosition.End"
        }
}

/**
 * Placement information for a [FloatingActionButton] inside a [Scaffold].
 *
 * @property left the FAB's offset from the left edge of the bottom bar, already adjusted for RTL
 * support
 * @property width the width of the FAB
 * @property height the height of the FAB
 */
@Immutable
internal class FabPlacement(
    val left: Int,
    val width: Int,
    val height: Int,
)

/**
 * CompositionLocal containing a [FabPlacement] that is used to calculate the FAB bottom offset.
 */
internal val LocalFabPlacement = staticCompositionLocalOf<FabPlacement?> { null }

internal val LocalScaffoldInsets =
    compositionLocalOf<WindowInsets?> {
        null
    }

internal val LocalScaffoldCoordinates =
    compositionLocalOf<State<LayoutCoordinates?>> {
        mutableStateOf(null)
    }

internal val LocalTopBarHeight =
    compositionLocalOf<State<Float?>> {
        mutableStateOf(null)
    }

// FAB spacing above the bottom bar / bottom of the Scaffold
private val FabSpacing = 16.dp

private enum class ScaffoldLayoutContent { TopBar, MainContent, Snackbar, Fab, BottomBar, BottomBarBackdrop }

internal class AppBarsState(
    val isTopBarTransparent: MutableState<Boolean> = mutableStateOf(true),
    val isBottomBarTransparent: MutableState<Boolean> = mutableStateOf(true),
    val topBarColor: MutableState<Color> = mutableStateOf(Color.Unspecified),
    val bottomBarColor: MutableState<Color> = mutableStateOf(Color.Unspecified),
)

internal val LocalAppBarsState =
    compositionLocalOf<AppBarsState?> {
        null
    }

val LocalContainerColor =
    compositionLocalOf {
        Color.Unspecified
    }

internal val LocalAppBarsBlurAlpha =
    compositionLocalOf<Float?> { null }

internal val LocalAppBarsBlurRadius =
    compositionLocalOf<Dp?> { null }

private val LocalScaffoldSoftBottomEdge = staticCompositionLocalOf { false }

private val LocalTopScrollOffset = compositionLocalOf<MutableState<Float>?> { null }
private val LocalTopScrollSource = compositionLocalOf<MutableState<ScrollableState?>?> { null }

/**
 * 주 콘텐츠의 실제 스크롤 상태를 Top Bar scroll edge에 연결합니다.
 * 플랫폼이 내비게이션 바를 그리는 화면([LocalCupertinoNativeBarsPadding])에서는 아무 일도 하지 않습니다.
 */
@Composable
fun Modifier.cupertinoScrollEdge(state: ScrollableState): Modifier {
    if (LocalCupertinoNativeBarsPadding.current != null) return this
    val offset = LocalTopScrollOffset.current ?: return this
    val source = LocalTopScrollSource.current ?: return this
    val distance = with(LocalDensity.current) { 24.dp.toPx() }
    DisposableEffect(state, source) {
        source.value = state
        onDispose {
            if (source.value === state) {
                source.value = null
                offset.value = 0f
            }
        }
    }
    LaunchedEffect(state, distance) {
        snapshotFlow {
            (when (state) {
                is LazyListState ->
                    if (state.firstVisibleItemIndex == 0) state.firstVisibleItemScrollOffset.toFloat() else distance
                is LazyGridState ->
                    if (state.firstVisibleItemIndex == 0) state.firstVisibleItemScrollOffset.toFloat() else distance
                is ScrollState -> state.value.toFloat()
                else -> if (state.canScrollBackward) distance else 0f
            }).coerceIn(0f, distance)
        }.collect { offset.value = it }
    }
    return this
}
