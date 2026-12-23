package com.xnotes.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DragHandle
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.xnotes.R
import com.xnotes.core.tools.Tool
import com.xnotes.ui.icons.XnotesIcons
import com.xnotes.ui.theme.LocalPalette
import com.xnotes.ui.theme.toComposeColor
import kotlin.math.roundToInt

/** A compact, movable shortcut to the canvas's existing ink colours and stroke tools. */
@Composable
internal fun FloatingInkToolbar(editor: InfiniteEditor, modifier: Modifier = Modifier) {
    val density = LocalDensity.current
    val palette = LocalPalette.current
    var parentSize by remember(editor) { mutableStateOf(IntSize.Zero) }
    var toolbarSize by remember(editor) { mutableStateOf(IntSize.Zero) }
    var position by remember(editor) { mutableStateOf(IntOffset.Zero) }
    var positioned by remember(editor) { mutableStateOf(false) }
    var expanded by remember(editor) { mutableStateOf(true) }
    var pickerOpen by remember(editor) { mutableStateOf(false) }
    val colors = editor.toolbarColors.take(editor.toolbarColorCount.coerceIn(1, editor.toolbarColors.size))
    val corner = RoundedCornerShape(18.dp)
    val availableHeight = (with(density) { parentSize.height.toDp() } - 24.dp).coerceAtLeast(48.dp)
    val swatchesMaxHeight = (availableHeight - 190.dp).coerceAtLeast(48.dp)

    fun clamp(point: IntOffset): IntOffset = IntOffset(
        point.x.coerceIn(0, (parentSize.width - toolbarSize.width).coerceAtLeast(0)),
        point.y.coerceIn(0, (parentSize.height - toolbarSize.height).coerceAtLeast(0)),
    )

    LaunchedEffect(parentSize, toolbarSize, expanded) {
        if (parentSize.width > 0 && parentSize.height > 0 && toolbarSize.width > 0 && toolbarSize.height > 0) {
            position = if (!positioned) {
                positioned = true
                IntOffset(
                    with(density) { 16.dp.roundToPx() }.coerceAtMost((parentSize.width - toolbarSize.width).coerceAtLeast(0)),
                    ((parentSize.height - toolbarSize.height) / 2).coerceAtLeast(0),
                )
            } else clamp(position)
        }
    }

    BoxWithConstraints(modifier.fillMaxSize().onSizeChanged { parentSize = it }) {
        val toolIconSize = 22.dp
        Box(
            Modifier
                .offset { if (positioned) clamp(position) else IntOffset(0, 0) }
                .onSizeChanged { toolbarSize = it }
                .heightIn(max = availableHeight)
                .width(if (expanded) 58.dp else 50.dp)
                .shadow(12.dp, corner, clip = false)
                .clip(corner)
                .background(panelColors().sheet)
                .border(1.dp, palette.border.toComposeColor(), corner),
        ) {
            if (expanded) {
                Column(
                    Modifier.fillMaxWidth().heightIn(max = availableHeight).padding(horizontal = 6.dp, vertical = 5.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(
                        Modifier.fillMaxWidth().height(32.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        DragGrip(
                            modifier = Modifier
                                .weight(1f)
                                .height(32.dp)
                                .pointerInput(parentSize, toolbarSize) {
                                    detectDragGestures { change, dragAmount ->
                                        change.consume()
                                        position = clamp(IntOffset(
                                            position.x + dragAmount.x.roundToInt(),
                                            position.y + dragAmount.y.roundToInt(),
                                        ))
                                    }
                                },
                        )
                        CompactIconButton(
                            icon = Icons.Outlined.ExpandLess,
                            description = stringResource(R.string.floating_toolbar_collapse),
                            onClick = { expanded = false; pickerOpen = false },
                        )
                    }
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(max = swatchesMaxHeight)
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        colors.forEachIndexed { index, rgba ->
                            val color = rgba.toComposeColor()
                            Box(
                                Modifier
                                    .padding(vertical = 2.dp)
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .border(
                                        width = if (editor.activeColorIndex == index) 3.dp else 1.dp,
                                        color = if (editor.activeColorIndex == index) palette.accent.toComposeColor() else palette.border.toComposeColor(),
                                        shape = CircleShape,
                                    )
                                    .clickable(role = Role.RadioButton) { editor.pickColor(index) },
                            )
                        }
                    }
                    Box {
                        CompactIconButton(
                            icon = XnotesIcons.palette,
                            description = stringResource(R.string.floating_toolbar_color_picker),
                            active = pickerOpen,
                            onClick = { pickerOpen = !pickerOpen },
                        )
                        if (pickerOpen) {
                            val index = editor.activeColorIndex.coerceIn(0, editor.toolbarColors.lastIndex)
                            ColorPickerPopup(
                                initial = editor.toolbarColors[index],
                                recents = editor.hostRecentColors,
                                onDismiss = {
                                    editor.rememberSwatchColor(index)
                                    pickerOpen = false
                                },
                                onPick = { editor.setSwatchColor(index, it) },
                            )
                        }
                    }
                    val pen = ImageVector.vectorResource(R.drawable.ic_stroke_regular)
                    val highlighter = ImageVector.vectorResource(R.drawable.ic_stroke_highlighter)
                    FloatingToolButton(
                        icon = pen,
                        label = stringResource(R.string.tool_pen),
                        selected = editor.tool == Tool.PEN,
                        iconSize = toolIconSize,
                        onClick = { editor.armTool(Tool.PEN) },
                    )
                    FloatingToolButton(
                        icon = highlighter,
                        label = stringResource(R.string.tool_highlighter),
                        selected = editor.tool == Tool.HIGHLIGHTER,
                        iconSize = toolIconSize,
                        onClick = { editor.armTool(Tool.HIGHLIGHTER) },
                    )
                    FloatingToolButton(
                        icon = XnotesIcons.eraser,
                        label = stringResource(R.string.tool_eraser),
                        selected = editor.tool == Tool.ERASER,
                        iconSize = toolIconSize,
                        onClick = { editor.armTool(Tool.ERASER) },
                    )
                }
            } else {
                Row(
                    Modifier.fillMaxWidth().height(44.dp).padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    DragGrip(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .pointerInput(parentSize, toolbarSize) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    position = clamp(IntOffset(
                                        position.x + dragAmount.x.roundToInt(),
                                        position.y + dragAmount.y.roundToInt(),
                                    ))
                                }
                            },
                    )
                    CompactIconButton(
                        icon = Icons.Outlined.ExpandMore,
                        description = stringResource(R.string.floating_toolbar_expand),
                        onClick = { expanded = true },
                    )
                }
            }
        }
    }
}

@Composable
private fun DragGrip(modifier: Modifier = Modifier) {
    val tint = LocalPalette.current.textDim.toComposeColor()
    Box(modifier, contentAlignment = Alignment.Center) {
        Icon(
            Icons.Outlined.DragHandle,
            contentDescription = stringResource(R.string.floating_toolbar_drag),
            tint = tint,
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
private fun CompactIconButton(
    icon: ImageVector,
    description: String,
    active: Boolean = false,
    onClick: () -> Unit,
) {
    val palette = LocalPalette.current
    Box(
        Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(if (active) palette.accent.toComposeColor().copy(alpha = 0.16f) else Color.Transparent)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icon,
            contentDescription = description,
            tint = if (active) palette.accent.toComposeColor() else palette.text.toComposeColor(),
            modifier = Modifier.size(19.dp),
        )
    }
}

@Composable
private fun FloatingToolButton(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    iconSize: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit,
) {
    val palette = LocalPalette.current
    val shape = RoundedCornerShape(12.dp)
    Box(
        Modifier
            .size(42.dp)
            .clip(shape)
            .background(if (selected) palette.accent.toComposeColor().copy(alpha = 0.16f) else Color.Transparent)
            .border(
                if (selected) 1.dp else 0.dp,
                if (selected) palette.accent.toComposeColor().copy(alpha = 0.7f) else Color.Transparent,
                shape,
            )
            .clickable(role = Role.RadioButton, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icon,
            contentDescription = label,
            tint = if (selected) palette.accent.toComposeColor() else palette.text.toComposeColor(),
            modifier = Modifier.size(iconSize),
        )
    }
}
