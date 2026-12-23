package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.game.ShapeKind

@Composable
fun ShapePreviewIcon(
    kind: ShapeKind,
    size: Dp = 28.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val maxDim = maxOf(kind.baseWidth, kind.baseHeight)
        val pxPerUnit = (this.size.minDimension * 0.72f) / maxDim
        drawShapeGeometry(
            kind = kind,
            center = Offset(this.size.width * 0.5f, this.size.height * 0.5f),
            angleRad = 0f,
            pxPerUnit = pxPerUnit,
            customWidth = kind.baseWidth,
            customHeight = kind.baseHeight,
            localVerts = kind.localVertices(),
            isGhost = false,
            impactFlash = 0f
        )
    }
}
