package com.izainab.solarsystem

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.zIndex
import com.izainab.solarsystem.ui.theme.Lily_FontFamily
import com.izainab.solarsystem.ui.theme.Rubik_FontFamily
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.ui.graphics.lerp as lerpColor

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EarthScreen()
        }
    }
}

@Composable
fun EarthScreen() {
    val density = LocalDensity.current
    val configuration = LocalConfiguration.current

    val transitionRangePx = remember(density) { with(density) { TRANSITION_RANGE_DP.dp.toPx() } }
    val earthTransition = rememberDragProgress(rangePx = transitionRangePx)

    val screenHeightPx = with(density) { configuration.screenHeightDp.dp.toPx() }
    val bottomPaddingPx = with(density) { 50.dp.toPx() }
    val earthBoxSizePx = with(density) { 200.dp.toPx() }

    val earthMinScale = 1f
    val earthMaxScale = 3.22f

    val headerTravelPx = with(density) { 120.dp.toPx() }
    val swipeUpTravelPx = with(density) { 150.dp.toPx() }

    Scaffold(
        containerColor = BackgroundColor,
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    onDrawBehind {
                        val p = earthTransition.progress
                        val animatedColors =
                            BaseGradientColors.zip(OverlayTargetColors) { from, to ->
                                lerpColor(from, to, p)
                            }
                        drawRect(brush = Brush.verticalGradient(animatedColors))
                    }
                }
                .draggable(
                    orientation = Orientation.Vertical,
                    state = rememberDraggableState { delta -> earthTransition.onDrag(delta) },
                    onDragStopped = { earthTransition.onDragStopped() }
                )
        ) {
            Image(
                painter = painterResource(R.drawable.img_stars),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            val statusBarHeightPx = WindowInsets.statusBars.asPaddingValues(density = density)
                .calculateTopPadding()
                .let { with(density) { it.toPx() } }

            val secondaryHeaderTopPaddingPx = with(density) { 98.dp.toPx() }
            var secondaryHeaderHeightPx by remember { mutableStateOf(0f) }

            val earthTargetCenterY =
                statusBarHeightPx + secondaryHeaderTopPaddingPx + (secondaryHeaderHeightPx / 2f)

            ScreenHeader(
                title = "Earth",
                subtitle = "A tiny blue world drifting\nthrough the endless dark.",
                modifier = Modifier
                    .padding(top = innerPadding.calculateTopPadding() + 56.dp)
                    .graphicsLayer {
                        val p = earthTransition.progress
                        translationY = -headerTravelPx * p
                        alpha = (1f - p * 1.4f).coerceIn(0f, 1f)
                    }
            )

            Image( // earth
                painter = painterResource(R.drawable.img_earth),
                contentDescription = null,
                modifier = Modifier
                    .padding(bottom = 50.dp)
                    .align(Alignment.BottomCenter)
                    .size(200.dp)
                    .graphicsLayer {
                        val p = earthTransition.progress
                        val scale = lerp(earthMaxScale, earthMinScale, p)
                        scaleX = scale
                        scaleY = scale
                        val laidOutTopEdgeY = screenHeightPx - bottomPaddingPx - earthBoxSizePx
                        val boxCenterY = laidOutTopEdgeY + earthBoxSizePx / 2f
                        translationY = (earthTargetCenterY - boxCenterY) * p
                        alpha = lerp(1f, 0.5f, p)
                    }
            )

            SecondaryScreenHeader(
                title = "Our Solar System",
                subtitle = "Earth is only one small part of a much larger story.",
                modifier = Modifier
                    .padding(
                        top = innerPadding.calculateTopPadding() + 98.dp,
                        start = 20.dp,
                        end = 20.dp
                    )
                    .onSizeChanged { size ->
                        val h = size.height.toFloat()
                        if (h != secondaryHeaderHeightPx) secondaryHeaderHeightPx = h
                    }
                    .graphicsLayer {
                        val p = earthTransition.progress
                        translationY = -headerTravelPx * (1f - p)
                        alpha = (p * 1.4f).coerceIn(0f, 1f)
                    }
            )

            SwapUpSection(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = innerPadding.calculateBottomPadding() + 20.dp)
                    .graphicsLayer {
                        val p = earthTransition.progress
                        translationY = swipeUpTravelPx * p
                        alpha = (1f - p * 1.4f).coerceIn(0f, 1f)
                    }
            )

            val listInteractive by remember {
                derivedStateOf { earthTransition.progress >= 0.99f }
            }

            StackedItemsList(
                items = planetDetails,
                earthTransition = earthTransition,
                interactionEnabled = listInteractive,
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .align(Alignment.BottomCenter)
                    .padding(innerPadding)
                    .padding(top = 270.dp, start = 20.dp, end = 20.dp, bottom = 20.dp)
                    .graphicsLayer {
                        val p = earthTransition.progress
                        val listHeightPx =
                            size.height + 60 + innerPadding.calculateBottomPadding().toPx()
                        translationY = listHeightPx * (1f - p)
                    }
            )
        }
    }
}

//region drag/settle primitives
private const val TRANSITION_RANGE_DP = 200

@Stable
class DragProgressState(
    private val anim: Animatable<Float, *>,
    private val scope: CoroutineScope,
    private val rangePx: Float,
) {
    val progress: Float get() = anim.value

    fun onDrag(deltaPx: Float, invert: Boolean = false) {
        scope.launch {
            val sign = if (invert) 1f else -1f
            val newValue = (anim.value + sign * deltaPx / rangePx).coerceIn(0f, 1f)
            anim.snapTo(newValue)
        }
    }

    fun onDragStopped(onSettled: (settledAtEnd: Boolean) -> Unit = {}) {
        scope.launch {
            val settledAtEnd = anim.value > 0.5f
            anim.animateTo(
                targetValue = if (settledAtEnd) 1f else 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
            onSettled(settledAtEnd)
        }
    }
}

@Composable
fun rememberDragProgress(rangePx: Float, initial: Float = 0f): DragProgressState {
    val scope = rememberCoroutineScope()
    val anim = remember { Animatable(initial) }
    return remember(rangePx) { DragProgressState(anim, scope, rangePx) }
}
//endregion

//region stacked list
@Stable
class StackedListState(
    private val onRequestEarthScroll: (deltaPx: Float) -> Unit,
    private val onRequestEarthDragStopped: () -> Unit,
) {
    var stackedCount by mutableIntStateOf(0)
        private set

    private fun controlsEarth(index: Int) = index == 0 && stackedCount == 0

    fun onItemDrag(index: Int, deltaPx: Float, itemDrag: DragProgressState) {
        if (controlsEarth(index)) {
            onRequestEarthScroll(deltaPx)
            return
        }

        itemDrag.onDrag(deltaPx)
    }

    fun onItemDragStopped(index: Int, itemDrag: DragProgressState) {
        if (controlsEarth(index)) {
            onRequestEarthDragStopped()
            return
        }
        itemDrag.onDragStopped { settledStacked ->
            stackedCount = if (settledStacked) maxOf(stackedCount, index)
            else minOf(stackedCount, index - 1)
        }
    }
}

@Composable
fun rememberStackedListState(
    onRequestEarthScroll: (Float) -> Unit,
    onRequestEarthDragStopped: () -> Unit,
): StackedListState {
    return remember {
        StackedListState(onRequestEarthScroll, onRequestEarthDragStopped)
    }
}

@Composable
fun StackedItemsList(
    items: List<PlanetDetails>,
    earthTransition: DragProgressState,
    interactionEnabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val stackSpacingPx = with(density) { 16.dp.toPx() }
    val itemSpacingPx = with(density) { 16.dp.toPx() }

    val listState = rememberStackedListState(
        onRequestEarthScroll = { delta -> earthTransition.onDrag(delta, invert = true) },
        onRequestEarthDragStopped = { earthTransition.onDragStopped() }
    )

    val cardHeights = remember { mutableStateMapOf<Int, Float>() }

    Box(modifier = modifier.fillMaxWidth()) {
        items.forEachIndexed { index, item ->
            val itemDrag = rememberDragProgress(rangePx = stackSpacingPx * 6f)

            val naturalY = remember(cardHeights.toMap(), index) {
                var y = 0f
                for (i in 0 until index) {
                    y += (cardHeights[i] ?: cardHeights[0] ?: 0f) + itemSpacingPx
                }
                y
            }

            val thisItemInteractive = index == 0 || interactionEnabled

            PlanetInfoCard(
                planetDetails = item,
                modifier = Modifier
                    .onSizeChanged { size ->
                        val h = size.height.toFloat()
                        if (cardHeights[index] != h) cardHeights[index] = h
                    }
                    .zIndex(index.toFloat())
                    .graphicsLayer {
                        val isBeingDraggedIn = index == listState.stackedCount + 1
                        val dragLerp = if (isBeingDraggedIn) itemDrag.progress else 0f

                        translationY = when {
                            index < listState.stackedCount -> index * stackSpacingPx
                            index == listState.stackedCount -> index * stackSpacingPx
                            isBeingDraggedIn -> lerp(naturalY, index * stackSpacingPx, dragLerp)
                            else -> naturalY
                        }

                        alpha = when {
                            index < listState.stackedCount -> 0.5f
                            index == listState.stackedCount && isBeingDraggedIn -> lerp(
                                1f,
                                0.5f,
                                dragLerp
                            )

                            else -> 1f
                        }
                    }
                    .then(
                        if (thisItemInteractive) {
                            Modifier.draggable(
                                orientation = Orientation.Vertical,
                                state = rememberDraggableState { delta ->
                                    listState.onItemDrag(index, delta, itemDrag)
                                },
                                onDragStopped = {
                                    listState.onItemDragStopped(index, itemDrag)
                                }
                            )
                        } else {
                            Modifier
                        }
                    )
            )
        }
    }
}
//endregion

//region ui components
@Composable
private fun ScreenHeader(title: String, subtitle: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            color = HeaderTitleColor,
            fontSize = 64.sp,
            fontFamily = Rubik_FontFamily,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.25.sp,
        )
        Text(
            text = subtitle,
            color = HeaderSubTitleColor,
            fontSize = 16.sp,
            fontFamily = Lily_FontFamily,
            fontWeight = FontWeight.Normal,
            letterSpacing = 0.25.sp,
        )
    }
}

@Composable
private fun SecondaryScreenHeader(title: String, subtitle: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            color = HeaderTitleColor,
            fontSize = 24.sp,
            fontFamily = Rubik_FontFamily,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.25.sp,
        )
        Text(
            text = subtitle,
            color = HeaderSubTitleColor,
            fontSize = 16.sp,
            fontFamily = Lily_FontFamily,
            fontWeight = FontWeight.Normal,
            letterSpacing = 0.25.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun SwapUpSection(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "arrow_light_chase")

    val activeIndex = transition.animateFloat(
        initialValue = 0f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "active_arrow_index"
    )


    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy((-4).dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ChaseArrow(activeIndex = activeIndex, myIndex = 0)
        ChaseArrow(activeIndex = activeIndex, myIndex = 1)
        ChaseArrow(activeIndex = activeIndex, myIndex = 2)

        Text(
            text = "Swipe up to explore",
            color = Color.White,
            fontSize = 16.sp,
            fontFamily = Rubik_FontFamily,
            fontWeight = FontWeight.Normal,
            letterSpacing = 0.25.sp,
            modifier = Modifier.padding(top = 14.dp)
        )
    }
}

@Composable
private fun ChaseArrow(activeIndex: State<Float>, myIndex: Int) {
    val painter = painterResource(id = R.drawable.ic_arrow_up)

    Box(
        modifier = Modifier
            .size(24.dp)
            .drawWithCache {
                onDrawWithContent {
                    val litPosition = 2f - (activeIndex.value % 3f)
                    val distance = kotlin.math.abs(litPosition - myIndex)
                    val brightness = (1f - distance).coerceIn(0f, 1f)
                    val color = lerpColor(ArrowColorDim, ArrowColorBright, brightness)

                    with(painter) {
                        draw(
                            size = size,
                            colorFilter = ColorFilter.tint(color)
                        )
                    }
                }
            }
    )
}

@Composable
fun PlanetInfoCard(planetDetails: PlanetDetails, modifier: Modifier = Modifier) {
    Box(modifier = modifier.padding(vertical = 16.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(CardColor, shape = RoundedCornerShape(20.dp))
                .border(width = 0.5.dp, color = CardBorderColor, shape = RoundedCornerShape(20.dp))
        ) {
            CardTitleSection(
                title = planetDetails.name,
                subtitle = planetDetails.subtitle,
                modifier = Modifier.padding(start = 137.dp, top = 14.dp)
            )

            InfoSection(
                planetDetails = planetDetails,
                modifier = Modifier.padding(
                    top = 112.dp,
                    bottom = 20.dp,
                    start = 16.dp,
                    end = 16.dp
                ),
            )
        }

        Image(
            painter = painterResource(id = planetDetails.imgResId),
            contentDescription = null,
            modifier = Modifier
                .size(112.dp)
                .offset(x = 16.dp, y = (-16).dp)
        )
    }
}

@Composable
fun InfoSection(planetDetails: PlanetDetails, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CardInfoItem(
                icon = painterResource(id = R.drawable.ic_weight_scale),
                modifier = Modifier.weight(1f)
            ) {
                CardInfoItemContent(
                    label = "You Would Weigh",
                    value = "${planetDetails.weight.originalValue}${planetDetails.weight.unit} → ${planetDetails.weight.convertedValue}${planetDetails.weight.unit}",
                )
            }

            VerticalDivider(
                thickness = 0.5.dp,
                color = CardBorderColor,
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .height(30.dp)
            )

            CardInfoItem(
                icon = painterResource(id = R.drawable.ic_sun),
                modifier = Modifier.weight(1f)
            ) {
                CardInfoItemContent(
                    label = "One Day",
                    value = planetDetails.equivalentEarthTimeToOneDay
                )
            }
        }

        HorizontalDivider(thickness = 0.5.dp, color = CardBorderColor)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CardInfoItem(
                icon = painterResource(id = R.drawable.ic_temperature),
                modifier = Modifier.weight(1f)
            ) {
                CardInfoItemContent(
                    label = "Temperature",
                    value = planetDetails.temperature.value + planetDetails.temperature.unit +
                            if (planetDetails.temperature.note != null) ", " else "",
                    note = planetDetails.temperature.note,
                )
            }

            VerticalDivider(
                thickness = 0.5.dp,
                color = CardBorderColor,
                modifier = Modifier
                    .padding(16.dp)
                    .height(30.dp)
            )

            CardInfoItem(
                icon = painterResource(id = R.drawable.ic_alert),
                modifier = Modifier.weight(1f)
            ) {
                CardInfoItemContent(label = "Additional info", value = planetDetails.fact)
            }
        }
    }
}

@Composable
fun CardTitleSection(title: String, subtitle: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            color = CardTitleColor,
            fontSize = 18.sp,
            fontFamily = Rubik_FontFamily,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp,
        )
        Text(
            text = subtitle,
            color = CardSubTitleColor,
            fontSize = 14.sp,
            fontFamily = Rubik_FontFamily,
            fontWeight = FontWeight.Normal,
            letterSpacing = 0.25.sp,
        )
    }
}

@Composable
fun CardInfoItem(
    icon: Painter,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(painter = icon, contentDescription = null, modifier = Modifier.size(20.dp))
        Column(modifier = Modifier.fillMaxWidth()) {
            content()
        }
    }
}

@Composable
fun CardInfoItemContent(label: String, value: String, note: String? = null) {
    Text(
        text = label,
        color = CardSubTitleColor,
        fontSize = 12.sp,
        fontFamily = Rubik_FontFamily,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.25.sp,
    )

    Text(
        text = buildAnnotatedString {
            withStyle(
                SpanStyle(
                    color = CardTitleColor,
                    fontSize = 12.sp,
                    fontFamily = Rubik_FontFamily,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.25.sp,
                )
            ) { append(value) }
            note?.let {
                withStyle(
                    SpanStyle(
                        color = CardSubTitleColor,
                        fontSize = 10.sp,
                        fontFamily = Rubik_FontFamily,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.25.sp,
                    )
                ) { append(it) }
            }
        }
    )
}
//endregion

//region colors
val BackgroundColor = Color(0xFF0D0608)
val CardColor = Color(0xCC0B1223)
val CardBorderColor = Color(0xFF2F2E2E)
val CardTitleColor = Color(0xE0FFFFFF)
val CardSubTitleColor = Color(0xA8FFFFFF)
val HeaderTitleColor = Color(0xE0FFFFFF)
val HeaderSubTitleColor = Color(0xE0FFFFFF)
val ArrowColorBright = Color(0xFFFFFFFF)
val ArrowColorDim = Color(0x40FFFFFF)
val EarthGlowColor = Color(0x404197E7)

val BaseGradientColors = listOf(
    Color(0xFF030712),
    Color(0xFF0F172A),
    Color(0xFF1E1B4B),
)

val OverlayTargetColors = listOf(
    Color(0xFF1E1B4B),
    Color(0xFF030712),
    Color(0xFF0F172A),
)
//endregion

//region data
data class PlanetDetails(
    val name: String,
    val subtitle: String,
    @DrawableRes val imgResId: Int,
    val equivalentEarthTimeToOneDay: String,
    val temperature: Temperature,
    val weight: Weight,
    val fact: String
) {
    data class Temperature(val value: String, val unit: String, val note: String? = null)
    data class Weight(val originalValue: String, val convertedValue: String, val unit: String)
}

val planetDetails = listOf(
    PlanetDetails(
        name = "Saturn", subtitle = "The Ring Master", imgResId = R.drawable.img_saturn,
        equivalentEarthTimeToOneDay = "10.7 Hours",
        temperature = PlanetDetails.Temperature("-178", "°C", "Bring a jacket"),
        weight = PlanetDetails.Weight("70", "74", "kg"),
        fact = "Lighter than water"
    ),
    PlanetDetails(
        name = "Mars", subtitle = "The next colony", imgResId = R.drawable.img_mars,
        equivalentEarthTimeToOneDay = "24.6 Hours",
        temperature = PlanetDetails.Temperature("-65", "°C", "Bring a jacket"),
        weight = PlanetDetails.Weight("70", "27", "kg"),
        fact = "Red Dust Storms"
    ),
    PlanetDetails(
        name = "Mercury", subtitle = "The Fastest Planet", imgResId = R.drawable.img_marcury,
        equivalentEarthTimeToOneDay = "24.6 Hours",
        temperature = PlanetDetails.Temperature("167", "°C"),
        weight = PlanetDetails.Weight("70", "26", "kg"),
        fact = "Birthday every 88 days"
    ),
    PlanetDetails(
        name = "Venus", subtitle = "The Toxic Beauty", imgResId = R.drawable.img_venus,
        equivalentEarthTimeToOneDay = "243 Days",
        temperature = PlanetDetails.Temperature("465", "°C"),
        weight = PlanetDetails.Weight("70", "63", "kg"),
        fact = "Sun rises from West"
    ),
    PlanetDetails(
        name = "Jupiter", subtitle = "The Heavy Giant", imgResId = R.drawable.img_jupiter,
        equivalentEarthTimeToOneDay = "9.9 Hours",
        temperature = PlanetDetails.Temperature("-110", "°C", "Bring a jacket"),
        weight = PlanetDetails.Weight("70", "177", "kg"),
        fact = "Has 95 Moons"
    ),
    PlanetDetails(
        name = "Uranus", subtitle = "The Lazy Iceberg", imgResId = R.drawable.img_uranus,
        equivalentEarthTimeToOneDay = "17 Hours",
        temperature = PlanetDetails.Temperature("-224", "°C", "Bring 3 jacket"),
        weight = PlanetDetails.Weight("70", "62", "kg"),
        fact = "diamond Shower"
    ),
    PlanetDetails(
        name = "Neptune", subtitle = "The Windy World", imgResId = R.drawable.img_neptune,
        equivalentEarthTimeToOneDay = "16 Hours",
        temperature = PlanetDetails.Temperature("-214", "°C", "Bring 3 jacket"),
        weight = PlanetDetails.Weight("70", "79", "kg"),
        fact = "Wind faster than Sound"
    ),
)
//endregion