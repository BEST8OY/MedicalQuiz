package com.medqb.app.shared.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.group
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Attending doctor avatar illustrations converted directly from the original SVGs
 * (`viewBox="0 0 80 88"`) into lazy-cached Compose Multiplatform [ImageVector]s.
 */
object DoctorAvatarVectors {

    private var _avatar01: ImageVector? = null

    val Avatar01: ImageVector
        get() = _avatar01 ?: ImageVector.Builder(
            name = "DoctorAvatar.Avatar01",
            defaultWidth = 80.dp,
            defaultHeight = 88.dp,
            viewportWidth = 80f,
            viewportHeight = 88f,
        ).apply {
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveTo(53.48f, 68.5f)
                lineTo(40f, 83.14f)
                lineTo(26.88f, 68.5f)
                lineToRelative(4.9f, -16.7f)
                horizontalLineToRelative(16.44f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(68.7f, 69.28f)
                arcToRelative(20.51f, 20.51f, 0f, false, false, -20.27f, -17.49f)
                horizontalLineToRelative(-0.17f)
                lineTo(40f, 83.14f)
                lineToRelative(-8.26f, -31.35f)
                horizontalLineToRelative(-0.17f)
                arcToRelative(20.49f, 20.49f, 0f, false, false, -20.26f, 17.49f)
                arcToRelative(31.35f, 31.35f, 0f, false, false, 57.39f, 0f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(50.54f, 64.64f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, 8.74f, 0f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, -8.74f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(55.03f, 52.98f)
                verticalLineToRelative(7.29f)
                moveToRelative(-30.19f, -7.29f)
                verticalLineToRelative(9.72f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19.1f, 73.39f)
                horizontalLineToRelative(-2.6f)
                verticalLineToRelative(-4.16f)
                curveToRelative(0f, -3.79f, 2.71f, -6.5f, 6f, -6.5f)
                horizontalLineTo(27f)
                arcToRelative(6f, 6f, 0f, false, true, 6f, 6f)
                verticalLineToRelative(4.7f)
                horizontalLineToRelative(-2.69f)
            }
            path(
                fill = SolidColor(Color(0xFFEAD3C1))
            ) {
                moveTo(40f, 56.49f)
                arcToRelative(9.6f, 9.6f, 0f, false, true, -5.59f, -1.8f)
                arcTo(9.3f, 9.3f, 0f, false, true, 32.68f, 53f)
                lineToRelative(-0.94f, -1.17f)
                lineTo(33.19f, 47f)
                horizontalLineToRelative(13.7f)
                lineToRelative(1.37f, 4.8f)
                lineToRelative(-1.19f, 1.38f)
                arcToRelative(9.37f, 9.37f, 0f, false, true, -4.64f, 3f)
                arcToRelative(9.2f, 9.2f, 0f, false, true, -2.43f, 0.31f)
            }
            path(
                fill = SolidColor(Color(0xFF374751)),
                fillAlpha = 0.1f
            ) {
                moveTo(32.76f, 48.42f)
                curveToRelative(0.33f, 0.26f, 0.57f, 0.43f, 0.9f, 0.66f)
                lineToRelative(0.4f, 0.27f)
                curveToRelative(0.27f, 0.18f, 0.54f, 0.34f, 0.81f, 0.5f)
                arcToRelative(14f, 14f, 0f, false, false, 1.61f, 0.8f)
                arcToRelative(11f, 11f, 0f, false, false, 1.85f, 0.59f)
                lineToRelative(0.34f, 0.06f)
                arcToRelative(3f, 3f, 0f, false, false, 0.39f, 0.06f)
                horizontalLineToRelative(2.13f)
                lineToRelative(0.36f, -0.07f)
                lineToRelative(0.36f, -0.09f)
                arcToRelative(5f, 5f, 0f, false, false, 0.52f, -0.15f)
                arcToRelative(3f, 3f, 0f, false, false, 0.41f, -0.15f)
                horizontalLineToRelative(0.14f)
                lineToRelative(0.35f, -0.14f)
                lineToRelative(0.27f, -0.12f)
                lineToRelative(0.27f, -0.12f)
                arcToRelative(11f, 11f, 0f, false, false, 1.13f, -0.7f)
                lineToRelative(0.3f, -0.17f)
                lineToRelative(0.53f, -0.35f)
                lineToRelative(0.33f, -0.22f)
                curveToRelative(0.25f, -0.17f, 0.51f, -0.36f, 0.76f, -0.56f)
                lineToRelative(0.29f, -0.23f)
                lineToRelative(0.08f, -0.06f)
                lineToRelative(-0.42f, -1.23f)
                lineToRelative(-0.73f, 0.51f)
                lineToRelative(-0.33f, 0.22f)
                curveToRelative(-0.17f, 0.12f, -0.35f, 0.23f, -0.53f, 0.34f)
                lineToRelative(-0.3f, 0.18f)
                quadToRelative(-0.54f, 0.32f, -1.08f, 0.57f)
                lineToRelative(-0.27f, 0.12f)
                lineToRelative(-0.27f, 0.12f)
                lineToRelative(-0.35f, 0.14f)
                lineToRelative(-0.14f, 0.05f)
                lineToRelative(-0.41f, 0.14f)
                lineToRelative(-0.52f, 0.16f)
                lineToRelative(-0.36f, 0.09f)
                lineToRelative(-0.36f, 0.07f)
                horizontalLineToRelative(-0.39f)
                arcToRelative(3f, 3f, 0f, false, true, -0.42f, 0f)
                horizontalLineToRelative(-1.32f)
                lineToRelative(-0.39f, -0.06f)
                lineToRelative(-0.34f, -0.07f)
                arcToRelative(11f, 11f, 0f, false, true, -1.85f, -0.58f)
                arcToRelative(14f, 14f, 0f, false, true, -1.61f, -0.81f)
                curveToRelative(-0.27f, -0.15f, -0.54f, -0.32f, -0.81f, -0.49f)
                lineToRelative(-0.4f, -0.28f)
                lineToRelative(-0.51f, -0.36f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFEAD3C1))
            ) {
                moveTo(58f, 31.49f)
                arcToRelative(1.7f, 1.7f, 0f, false, false, -0.81f, -0.2f)
                curveToRelative(0.28f, -3f, 0.44f, -12.29f, -7.85f, -16.11f)
                curveToRelative(-10f, -4.58f, -20.1f, 0.41f, -20.1f, 0.41f)
                arcToRelative(17.28f, 17.28f, 0f, false, false, -6.53f, 13.55f)
                arcToRelative(18f, 18f, 0f, false, false, 0.1f, 1.95f)
                lineToRelative(-0.21f, 0.05f)
                curveToRelative(-1.38f, 0.4f, -2f, 2.58f, -1.3f, 4.85f)
                reflectiveCurveToRelative(2.33f, 3.79f, 3.71f, 3.39f)
                arcToRelative(1.4f, 1.4f, 0f, false, false, 0.3f, -0.13f)
                curveTo(28.35f, 45.19f, 33.8f, 49.92f, 40f, 49.92f)
                reflectiveCurveTo(51.47f, 45f, 54.56f, 39.22f)
                curveToRelative(1.2f, 0.08f, 2.7f, -1f, 3.64f, -2.71f)
                curveToRelative(1.14f, -2.08f, 1.04f, -4.33f, -0.2f, -5.02f)
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(33.38f, 32.56f)
                arcToRelative(1.65f, 2.21f, 0f, true, false, 3.3f, 0f)
                arcToRelative(1.65f, 2.21f, 0f, true, false, -3.3f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(43.33f, 32.56f)
                arcToRelative(1.65f, 2.21f, 0f, true, false, 3.3f, 0f)
                arcToRelative(1.65f, 2.21f, 0f, true, false, -3.3f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFF9AE7A))
            ) {
                moveTo(33.25f, 6.75f)
                arcToRelative(6.75f, 6.75f, 0f, true, false, 13.5f, 0f)
                arcToRelative(6.75f, 6.75f, 0f, true, false, -13.5f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFF9AE7A))
            ) {
                moveTo(39.51f, 6.68f)
                curveToRelative(-10.37f, 0f, -17.83f, 6.23f, -17.83f, 16.6f)
                curveToRelative(0f, 5.61f, 1.57f, 11.11f, 2.52f, 11f)
                curveToRelative(1.52f, -0.1f, -1.7f, -10.24f, 3.79f, -10.24f)
                horizontalLineToRelative(1.06f)
                curveToRelative(5.83f, 0f, 10.72f, -1.24f, 10.72f, -5.62f)
                curveToRelative(0f, -0.34f, 0f, -1.06f, 0.25f, -1.06f)
                arcToRelative(3.5f, 3.5f, 0f, false, true, 0.12f, 1.14f)
                curveToRelative(0f, 4.36f, 4.84f, 5.59f, 10.64f, 5.59f)
                horizontalLineToRelative(1f)
                curveToRelative(5.85f, 0.6f, 3.46f, 11.07f, 4.78f, 10.21f)
                curveToRelative(0.54f, -0.36f, 1.73f, -5.38f, 1.73f, -11f)
                curveTo(58.32f, 13f, 49.88f, 6.68f, 39.51f, 6.68f)
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(43.71f, 40.82f)
                horizontalLineToRelative(-6.86f)
                arcToRelative(3.43f, 3.43f, 0f, false, false, 6.86f, 0f)
            }
        }.build().also { _avatar01 = it }

    private var _avatar02: ImageVector? = null

    val Avatar02: ImageVector
        get() = _avatar02 ?: ImageVector.Builder(
            name = "DoctorAvatar.Avatar02",
            defaultWidth = 80.dp,
            defaultHeight = 88.dp,
            viewportWidth = 80f,
            viewportHeight = 88f,
        ).apply {
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveTo(53.85f, 67.93f)
                lineTo(39.99f, 82.99f)
                lineTo(26.5f, 67.93f)
                lineToRelative(5f, -17.16f)
                horizontalLineToRelative(17f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFA47B6F))
            ) {
                moveTo(40.05f, 55.47f)
                arcToRelative(10f, 10f, 0f, false, true, -5.73f, -1.8f)
                arcToRelative(9.3f, 9.3f, 0f, false, true, -1.81f, -1.74f)
                lineToRelative(-1f, -1.16f)
                lineTo(33f, 46f)
                horizontalLineToRelative(14.08f)
                lineToRelative(1.42f, 4.8f)
                lineToRelative(-1.23f, 1.38f)
                arcToRelative(9.6f, 9.6f, 0f, false, true, -4.76f, 3f)
                arcToRelative(10f, 10f, 0f, false, true, -2.46f, 0.29f)
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(69.51f, 68.75f)
                arcToRelative(21.08f, 21.08f, 0f, false, false, -20.84f, -18f)
                horizontalLineToRelative(-0.17f)
                lineTo(40f, 83f)
                lineToRelative(-8.5f, -32.23f)
                horizontalLineToRelative(-0.17f)
                arcToRelative(21.08f, 21.08f, 0f, false, false, -20.84f, 18f)
                arcToRelative(32.24f, 32.24f, 0f, false, false, 59f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(50.53f, 63.98f)
                arcToRelative(4.5f, 4.5f, 0f, true, false, 9f, 0f)
                arcToRelative(4.5f, 4.5f, 0f, true, false, -9f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(55.16f, 51.99f)
                verticalLineToRelative(7.5f)
                moveToRelative(-31.05f, -7.5f)
                verticalLineToRelative(9.99f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(18.2f, 73f)
                horizontalLineToRelative(-2.67f)
                verticalLineToRelative(-4.28f)
                curveToRelative(0f, -3.9f, 2.78f, -6.69f, 6.19f, -6.69f)
                horizontalLineToRelative(4.62f)
                arcToRelative(6.19f, 6.19f, 0f, false, true, 6.18f, 6.19f)
                verticalLineToRelative(4.83f)
                horizontalLineToRelative(-2.77f)
            }
            path(
                fill = SolidColor(Color(0xFFA47B6F))
            ) {
                moveTo(54.37f, 22f)
                verticalLineToRelative(14.07f)
                arcTo(12.32f, 12.32f, 0f, false, true, 42f, 48.41f)
                horizontalLineToRelative(-3.88f)
                arcToRelative(12.34f, 12.34f, 0f, false, true, -12.36f, -12.34f)
                verticalLineTo(21.94f)
                lineToRelative(1.6f, -0.79f)
                arcTo(2.9f, 2.9f, 0f, false, false, 29f, 18.54f)
                verticalLineToRelative(-1.17f)
                arcToRelative(0.91f, 0.91f, 0f, false, true, 0.92f, -0.92f)
                horizontalLineTo(50.2f)
                arcToRelative(0.91f, 0.91f, 0f, false, true, 0.92f, 0.92f)
                verticalLineToRelative(1.17f)
                arcToRelative(2.91f, 2.91f, 0f, false, false, 1.62f, 2.61f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF4F5252))
            ) {
                moveTo(40.08f, 36f)
                arcToRelative(1.4f, 1.4f, 0f, false, false, 0f, -0.29f)
                arcToRelative(1.87f, 1.87f, 0f, false, false, -1.88f, -1.61f)
                curveToRelative(-1.5f, 0f, -4.87f, 1.24f, -5.46f, 0f)
                arcToRelative(3.8f, 3.8f, 0f, false, true, -0.24f, -0.74f)
                arcToRelative(2.77f, 2.77f, 0f, false, false, -0.58f, 1.64f)
                curveToRelative(0f, 2.29f, 2.21f, 3.53f, 4.17f, 3.52f)
                curveToRelative(3.33f, 0f, 4f, -1.2f, 4f, -2.41f)
                curveToRelative(0f, -0.06f, -0.01f, -0.11f, -0.01f, -0.11f)
            }
            path(
                fill = SolidColor(Color(0xFFA47B6F))
            ) {
                moveTo(58.14f, 26.73f)
                verticalLineToRelative(2f)
                arcToRelative(3.59f, 3.59f, 0f, false, true, -3.6f, 3.59f)
                horizontalLineToRelative(-0.17f)
                verticalLineToRelative(-9.19f)
                horizontalLineToRelative(0.17f)
                arcToRelative(3.3f, 3.3f, 0f, false, true, 1.05f, 0.17f)
                arcToRelative(3.55f, 3.55f, 0f, false, true, 2.55f, 3.43f)
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(58.44f, 1.81f)
                arcTo(1f, 1f, 0f, false, false, 58f, 1.2f)
                arcToRelative(1f, 1f, 0f, false, false, -0.77f, -0.11f)
                curveToRelative(-2.83f, 0.77f, -6.44f, 0.49f, -9.91f, 0.23f)
                curveTo(42.14f, 1f, 31.89f, 0.56f, 28.4f, 3.41f)
                arcToRelative(6.8f, 6.8f, 0f, false, false, -1.68f, 2.1f)
                lineToRelative(-0.79f, 0.15f)
                curveToRelative(-3f, 0.49f, -5.11f, 5f, -4.6f, 8.09f)
                lineToRelative(1.17f, 7.06f)
                arcToRelative(1.84f, 1.84f, 0f, false, false, 1f, 1.38f)
                arcToRelative(0.7f, 0.7f, 0f, false, false, 0.23f, 0.11f)
                lineToRelative(0.7f, 1f)
                lineToRelative(1.3f, 1.94f)
                verticalLineToRelative(-3.3f)
                lineToRelative(1.6f, -0.79f)
                arcTo(2.91f, 2.91f, 0f, false, false, 29f, 18.54f)
                verticalLineToRelative(-1.17f)
                arcToRelative(0.91f, 0.91f, 0f, false, true, 0.92f, -0.92f)
                horizontalLineTo(50.2f)
                arcToRelative(0.91f, 0.91f, 0f, false, true, 0.92f, 0.92f)
                verticalLineToRelative(1.17f)
                arcToRelative(2.91f, 2.91f, 0f, false, false, 1.62f, 2.61f)
                lineToRelative(1.63f, 0.81f)
                verticalLineToRelative(3.21f)
                lineToRelative(1.22f, -1.87f)
                lineToRelative(0.74f, -1.19f)
                lineToRelative(0.17f, -0.11f)
                arcToRelative(1.9f, 1.9f, 0f, false, false, 0.9f, -1.61f)
                verticalLineToRelative(-4.7f)
                curveToRelative(2.83f, -5.15f, 1.1f, -13.6f, 1.04f, -13.88f)
            }
            path(
                fill = SolidColor(Color(0xFFA47B6F))
            ) {
                moveTo(25.76f, 25.26f)
                verticalLineToRelative(7.08f)
                horizontalLineToRelative(-0.15f)
                arcTo(3.61f, 3.61f, 0f, false, true, 22f, 28.75f)
                verticalLineToRelative(-2f)
                arcToRelative(3.62f, 3.62f, 0f, false, true, 2.47f, -3.41f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(34.15f, 26.31f)
                arcToRelative(1.62f, 2.12f, 0f, true, false, 3.24f, 0f)
                arcToRelative(1.62f, 2.12f, 0f, true, false, -3.24f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(42.74f, 26.31f)
                arcToRelative(1.62f, 2.12f, 0f, true, false, 3.24f, 0f)
                arcToRelative(1.62f, 2.12f, 0f, true, false, -3.24f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(43.6f, 36.55f)
                horizontalLineToRelative(-7.06f)
                arcToRelative(3.53f, 3.53f, 0f, false, false, 7.06f, 0f)
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(40.06f, 36f)
                verticalLineToRelative(-0.29f)
                arcToRelative(1.88f, 1.88f, 0f, false, false, -1.85f, -1.55f)
                curveToRelative(-1.5f, 0f, -4.87f, 1.24f, -5.46f, 0f)
                arcToRelative(3.8f, 3.8f, 0f, false, true, -0.25f, -0.74f)
                arcToRelative(2.84f, 2.84f, 0f, false, false, -0.6f, 1.58f)
                curveToRelative(0f, 2.29f, 2.22f, 3.53f, 4.18f, 3.52f)
                curveToRelative(3.33f, 0f, 4f, -1.2f, 4f, -2.41f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(40.08f, 36f)
                arcToRelative(3f, 3f, 0f, false, true, 0f, -0.29f)
                arcTo(1.87f, 1.87f, 0f, false, true, 42f, 34.1f)
                curveToRelative(1.5f, 0f, 4.87f, 1.24f, 5.46f, 0f)
                arcToRelative(3.8f, 3.8f, 0f, false, false, 0.24f, -0.74f)
                arcToRelative(2.77f, 2.77f, 0f, false, true, 0.53f, 1.64f)
                curveToRelative(0f, 2.29f, -2.21f, 3.53f, -4.17f, 3.52f)
                curveToRelative(-3.33f, 0f, -4f, -1.2f, -4f, -2.41f)
                arcToRelative(0.4f, 0.4f, 0f, false, true, 0.02f, -0.11f)
            }
            path(
                fill = SolidColor(Color(0xFF374751)),
                fillAlpha = 0.1f
            ) {
                moveTo(47.44f, 47.17f)
                arcTo(12.4f, 12.4f, 0f, false, true, 42f, 48.41f)
                horizontalLineToRelative(-3.88f)
                arcToRelative(12.3f, 12.3f, 0f, false, true, -5.52f, -1.3f)
                lineToRelative(-0.44f, 1.47f)
                arcToRelative(12.36f, 12.36f, 0f, false, false, 6f, 1.52f)
                horizontalLineTo(42f)
                arcToRelative(12.06f, 12.06f, 0f, false, false, 5.83f, -1.46f)
                lineToRelative(-0.45f, -1.5f)
            }
        }.build().also { _avatar02 = it }

    private var _avatar03: ImageVector? = null

    val Avatar03: ImageVector
        get() = _avatar03 ?: ImageVector.Builder(
            name = "DoctorAvatar.Avatar03",
            defaultWidth = 80.dp,
            defaultHeight = 88.dp,
            viewportWidth = 80f,
            viewportHeight = 88f,
        ).apply {
            path(
                fill = SolidColor(Color(0xFFD9A87F))
            ) {
                moveTo(40.17f, 53.64f)
                arcToRelative(10f, 10f, 0f, false, true, -5.72f, -1.8f)
                arcToRelative(9.6f, 9.6f, 0f, false, true, -1.81f, -1.74f)
                lineToRelative(-1f, -1.16f)
                lineToRelative(1.46f, -4.8f)
                horizontalLineToRelative(14.11f)
                lineToRelative(1.41f, 4.8f)
                lineToRelative(-1.23f, 1.38f)
                arcToRelative(9.6f, 9.6f, 0f, false, true, -4.75f, 3f)
                arcToRelative(10.2f, 10.2f, 0f, false, true, -2.47f, 0.32f)
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(69.52f, 68.42f)
                arcToRelative(21.07f, 21.07f, 0f, false, false, -20.84f, -18f)
                horizontalLineToRelative(-0.17f)
                lineTo(40f, 82.67f)
                lineToRelative(-8.5f, -32.23f)
                horizontalLineToRelative(-0.17f)
                arcToRelative(21.08f, 21.08f, 0f, false, false, -20.84f, 18f)
                arcToRelative(32.24f, 32.24f, 0f, false, false, 59f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(50.55f, 63.65f)
                arcToRelative(4.5f, 4.5f, 0f, true, false, 9f, 0f)
                arcToRelative(4.5f, 4.5f, 0f, true, false, -9f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(55.17f, 51.66f)
                verticalLineToRelative(7.5f)
                moveToRelative(-31.04f, -7.5f)
                verticalLineToRelative(9.99f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(18.22f, 72.65f)
                horizontalLineToRelative(-2.67f)
                verticalLineToRelative(-4.28f)
                curveToRelative(0f, -3.9f, 2.78f, -6.69f, 6.18f, -6.69f)
                horizontalLineToRelative(4.62f)
                arcToRelative(6.19f, 6.19f, 0f, false, true, 6.19f, 6.19f)
                verticalLineToRelative(4.83f)
                horizontalLineToRelative(-2.77f)
            }
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveToRelative(40.017f, 49.484f)
                lineToRelative(4.278f, 4.278f)
                lineToRelative(-4.278f, 4.278f)
                lineToRelative(-4.278f, -4.278f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveToRelative(43.99f, 67.64f)
                lineToRelative(-3.97f, -15.02f)
                lineToRelative(-3.97f, 15.02f)
                lineToRelative(3.97f, 15.03f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFD9A87F))
            ) {
                moveToRelative(54.31f, 21.83f)
                lineToRelative(-1.09f, 14.1f)
                arcToRelative(12.32f, 12.32f, 0f, false, true, -12.34f, 12.34f)
                horizontalLineToRelative(-1.74f)
                arcToRelative(12.34f, 12.34f, 0f, false, true, -12.36f, -12.34f)
                lineToRelative(-1.09f, -14.12f)
                lineToRelative(1.6f, -0.79f)
                arcToRelative(2.9f, 2.9f, 0f, false, false, 1.61f, -2.62f)
                verticalLineToRelative(-1.17f)
                arcToRelative(0.91f, 0.91f, 0f, false, true, 0.92f, -0.91f)
                horizontalLineToRelative(20.32f)
                arcToRelative(0.9f, 0.9f, 0f, false, true, 0.91f, 0.91f)
                verticalLineToRelative(1.17f)
                arcToRelative(2.91f, 2.91f, 0f, false, false, 1.62f, 2.6f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751)),
                fillAlpha = 0.1f
            ) {
                moveTo(48f, 46f)
                arcToRelative(13.85f, 13.85f, 0f, false, true, -5.75f, 1.24f)
                horizontalLineToRelative(-4.13f)
                arcToRelative(13.7f, 13.7f, 0f, false, true, -5.86f, -1.3f)
                lineToRelative(-0.48f, 1.47f)
                arcToRelative(13.8f, 13.8f, 0f, false, false, 6.34f, 1.52f)
                horizontalLineToRelative(4.16f)
                arcToRelative(13.5f, 13.5f, 0f, false, false, 6.21f, -1.46f)
                lineTo(48f, 45.92f)
            }
            path(
                fill = SolidColor(Color(0xFFD9A87F))
            ) {
                moveTo(54.94f, 20f)
                curveToRelative(-1f, -3.75f, -3f, -7.41f, -6.46f, -9.24f)
                arcToRelative(20f, 20f, 0f, false, false, -4.75f, -1.6f)
                arcToRelative(20.6f, 20.6f, 0f, false, false, -4.26f, -0.73f)
                arcTo(20.6f, 20.6f, 0f, false, false, 32.18f, 10f)
                arcToRelative(9.4f, 9.4f, 0f, false, false, -3.71f, 2f)
                curveToRelative(-1.82f, 1.84f, -1.83f, 4.77f, -1.52f, 7.34f)
                curveToRelative(0.16f, 1.34f, 0.38f, 2.67f, 0.65f, 4f)
                curveToRelative(0.36f, 1.78f, 0.93f, 3.7f, 2.45f, 4.69f)
                arcToRelative(6f, 6f, 0f, false, false, 4.5f, 0.51f)
                arcToRelative(31f, 31f, 0f, false, true, 4.55f, -1f)
                curveToRelative(3.23f, -0.17f, 8f, 2.79f, 10.88f, 0.46f)
                curveToRelative(1f, -0.83f, 1.53f, -2.29f, 2.22f, -3.38f)
                curveToRelative(0.92f, -1.39f, 3.21f, -2.79f, 2.74f, -4.62f)
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(52.11f, 30.44f)
                verticalLineToRelative(-8.51f)
                arcToRelative(13.24f, 13.24f, 0f, false, false, -1.44f, -6.18f)
                curveToRelative(-1.08f, -2f, -2.87f, -4.08f, -5.74f, -4.08f)
                reflectiveCurveTo(43.09f, 14f, 40f, 14f)
                curveToRelative(-3.05f, 0f, -1.91f, -2.35f, -4.89f, -2.35f)
                reflectiveCurveToRelative(-4.66f, 2f, -5.74f, 4.08f)
                arcTo(13.3f, 13.3f, 0f, false, false, 28f, 21.89f)
                lineToRelative(-0.06f, 8.54f)
                arcToRelative(2.08f, 2.08f, 0f, false, true, -2.08f, 2.08f)
                curveToRelative(-1.54f, 0f, -0.62f, -3.42f, -0.62f, -5f)
                lineToRelative(-1f, -12.8f)
                curveToRelative(0f, -6.11f, 7.12f, -10f, 13.22f, -10f)
                horizontalLineToRelative(5.27f)
                curveToRelative(6.1f, 0f, 13.22f, 3.86f, 13.22f, 10f)
                lineToRelative(-1.14f, 12.85f)
                curveToRelative(0f, 1.54f, 0.92f, 5f, -0.62f, 5f)
                arcToRelative(2.08f, 2.08f, 0f, false, true, -2.08f, -2.12f)
            }
            path(
                fill = SolidColor(Color(0xFFD9A87F))
            ) {
                moveTo(26.8f, 25.75f)
                verticalLineToRelative(7.15f)
                horizontalLineToRelative(-0.15f)
                arcTo(3.61f, 3.61f, 0f, false, true, 23f, 29.3f)
                verticalLineToRelative(-0.93f)
                arcTo(3.62f, 3.62f, 0f, false, true, 25.5f, 25f)
                reflectiveCurveToRelative(1.3f, -0.49f, 1.3f, 0.75f)
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(33f, 28.04f)
                arcToRelative(1.62f, 2.12f, 0f, true, false, 3.24f, 0f)
                arcToRelative(1.62f, 2.12f, 0f, true, false, -3.24f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(43.76f, 28.04f)
                arcToRelative(1.62f, 2.12f, 0f, true, false, 3.24f, 0f)
                arcToRelative(1.62f, 2.12f, 0f, true, false, -3.24f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(43.53f, 38f)
                horizontalLineToRelative(-7.06f)
                arcToRelative(3.53f, 3.53f, 0f, false, false, 7.06f, 0f)
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(28f, 21.89f)
                curveToRelative(8.07f, -6.58f, 16.6f, -5.41f, 22.72f, -6.14f)
                reflectiveCurveToRelative(1.69f, -3.43f, 1.69f, -3.43f)
                lineToRelative(-8.68f, -3.16f)
                lineToRelative(-9.11f, -0.74f)
                lineTo(28.47f, 12f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFD9A87F))
            ) {
                moveTo(53.21f, 25.75f)
                verticalLineToRelative(7.15f)
                horizontalLineToRelative(0.15f)
                arcTo(3.61f, 3.61f, 0f, false, false, 57f, 29.3f)
                verticalLineToRelative(-0.93f)
                arcTo(3.61f, 3.61f, 0f, false, false, 54.51f, 25f)
                reflectiveCurveToRelative(-1.3f, -0.49f, -1.3f, 0.75f)
            }
        }.build().also { _avatar03 = it }

    private var _avatar04: ImageVector? = null

    val Avatar04: ImageVector
        get() = _avatar04 ?: ImageVector.Builder(
            name = "DoctorAvatar.Avatar04",
            defaultWidth = 80.dp,
            defaultHeight = 88.dp,
            viewportWidth = 80f,
            viewportHeight = 88f,
        ).apply {
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveTo(53.48f, 68.5f)
                lineTo(40f, 83.14f)
                lineTo(26.88f, 68.5f)
                lineToRelative(4.9f, -16.7f)
                horizontalLineToRelative(16.44f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(68.7f, 69.28f)
                arcToRelative(20.51f, 20.51f, 0f, false, false, -20.27f, -17.49f)
                horizontalLineToRelative(-0.17f)
                lineTo(40f, 83.14f)
                lineToRelative(-8.26f, -31.35f)
                horizontalLineToRelative(-0.17f)
                arcToRelative(20.49f, 20.49f, 0f, false, false, -20.26f, 17.49f)
                arcToRelative(31.35f, 31.35f, 0f, false, false, 57.39f, 0f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(50.54f, 64.64f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, 8.74f, 0f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, -8.74f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(55.03f, 52.98f)
                verticalLineToRelative(7.29f)
                moveToRelative(-30.19f, -7.29f)
                verticalLineToRelative(9.72f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19.1f, 73.39f)
                horizontalLineToRelative(-2.6f)
                verticalLineToRelative(-4.16f)
                curveToRelative(0f, -3.79f, 2.71f, -6.5f, 6f, -6.5f)
                horizontalLineTo(27f)
                arcToRelative(6f, 6f, 0f, false, true, 6f, 6f)
                verticalLineToRelative(4.7f)
                horizontalLineToRelative(-2.69f)
            }
            path(
                fill = SolidColor(Color(0xFFA47B6F))
            ) {
                moveTo(40f, 56.49f)
                arcToRelative(9.6f, 9.6f, 0f, false, true, -5.59f, -1.8f)
                arcTo(9.3f, 9.3f, 0f, false, true, 32.68f, 53f)
                lineToRelative(-0.94f, -1.17f)
                lineTo(33.19f, 47f)
                horizontalLineToRelative(13.7f)
                lineToRelative(1.37f, 4.8f)
                lineToRelative(-1.19f, 1.38f)
                arcToRelative(9.37f, 9.37f, 0f, false, true, -4.64f, 3f)
                arcToRelative(9.2f, 9.2f, 0f, false, true, -2.43f, 0.31f)
            }
            path(
                fill = SolidColor(Color(0xFF374751)),
                fillAlpha = 0.1f
            ) {
                moveTo(32.76f, 48.42f)
                curveToRelative(0.33f, 0.26f, 0.57f, 0.43f, 0.9f, 0.66f)
                lineToRelative(0.4f, 0.27f)
                curveToRelative(0.27f, 0.18f, 0.54f, 0.34f, 0.81f, 0.5f)
                arcToRelative(14f, 14f, 0f, false, false, 1.61f, 0.8f)
                arcToRelative(11f, 11f, 0f, false, false, 1.85f, 0.59f)
                lineToRelative(0.34f, 0.06f)
                arcToRelative(3f, 3f, 0f, false, false, 0.39f, 0.06f)
                horizontalLineToRelative(2.13f)
                lineToRelative(0.36f, -0.07f)
                lineToRelative(0.36f, -0.09f)
                arcToRelative(5f, 5f, 0f, false, false, 0.52f, -0.15f)
                arcToRelative(3f, 3f, 0f, false, false, 0.41f, -0.15f)
                horizontalLineToRelative(0.14f)
                lineToRelative(0.35f, -0.14f)
                lineToRelative(0.27f, -0.12f)
                lineToRelative(0.27f, -0.12f)
                arcToRelative(11f, 11f, 0f, false, false, 1.13f, -0.7f)
                lineToRelative(0.3f, -0.17f)
                lineToRelative(0.53f, -0.35f)
                lineToRelative(0.33f, -0.22f)
                curveToRelative(0.25f, -0.17f, 0.51f, -0.36f, 0.76f, -0.56f)
                lineToRelative(0.29f, -0.23f)
                lineToRelative(0.08f, -0.06f)
                lineToRelative(-0.42f, -1.23f)
                lineToRelative(-0.73f, 0.51f)
                lineToRelative(-0.33f, 0.22f)
                curveToRelative(-0.17f, 0.12f, -0.35f, 0.23f, -0.53f, 0.34f)
                lineToRelative(-0.3f, 0.18f)
                quadToRelative(-0.54f, 0.32f, -1.08f, 0.57f)
                lineToRelative(-0.27f, 0.12f)
                lineToRelative(-0.27f, 0.12f)
                lineToRelative(-0.35f, 0.14f)
                lineToRelative(-0.14f, 0.05f)
                lineToRelative(-0.41f, 0.14f)
                lineToRelative(-0.52f, 0.16f)
                lineToRelative(-0.36f, 0.09f)
                lineToRelative(-0.36f, 0.07f)
                horizontalLineToRelative(-0.39f)
                arcToRelative(3f, 3f, 0f, false, true, -0.42f, 0f)
                horizontalLineToRelative(-1.32f)
                lineToRelative(-0.39f, -0.06f)
                lineToRelative(-0.34f, -0.07f)
                arcToRelative(11f, 11f, 0f, false, true, -1.85f, -0.58f)
                arcToRelative(14f, 14f, 0f, false, true, -1.61f, -0.81f)
                curveToRelative(-0.27f, -0.15f, -0.54f, -0.32f, -0.81f, -0.49f)
                lineToRelative(-0.4f, -0.28f)
                lineToRelative(-0.51f, -0.36f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFA47B6F))
            ) {
                moveTo(58f, 31.49f)
                arcToRelative(1.7f, 1.7f, 0f, false, false, -0.81f, -0.2f)
                curveToRelative(0.28f, -3f, 0.44f, -12.29f, -7.85f, -16.11f)
                curveToRelative(-10f, -4.58f, -20.1f, 0.41f, -20.1f, 0.41f)
                arcToRelative(17.28f, 17.28f, 0f, false, false, -6.53f, 13.55f)
                arcToRelative(18f, 18f, 0f, false, false, 0.1f, 1.95f)
                lineToRelative(-0.21f, 0.05f)
                curveToRelative(-1.38f, 0.4f, -2f, 2.58f, -1.3f, 4.85f)
                reflectiveCurveToRelative(2.33f, 3.79f, 3.71f, 3.39f)
                arcToRelative(1.4f, 1.4f, 0f, false, false, 0.3f, -0.13f)
                curveTo(28.35f, 45.19f, 33.8f, 49.92f, 40f, 49.92f)
                reflectiveCurveTo(51.47f, 45f, 54.56f, 39.22f)
                curveToRelative(1.2f, 0.08f, 2.7f, -1f, 3.64f, -2.71f)
                curveToRelative(1.14f, -2.08f, 1.04f, -4.33f, -0.2f, -5.02f)
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(33.38f, 31.47f)
                arcToRelative(1.65f, 2.21f, 0f, true, false, 3.3f, 0f)
                arcToRelative(1.65f, 2.21f, 0f, true, false, -3.3f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(43.33f, 31.47f)
                arcToRelative(1.65f, 2.21f, 0f, true, false, 3.3f, 0f)
                arcToRelative(1.65f, 2.21f, 0f, true, false, -3.3f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(33.25f, 6.75f)
                arcToRelative(6.75f, 6.75f, 0f, true, false, 13.5f, 0f)
                arcToRelative(6.75f, 6.75f, 0f, true, false, -13.5f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(39.51f, 6.68f)
                curveToRelative(-10.37f, 0f, -17.83f, 6.23f, -17.83f, 16.6f)
                curveToRelative(0f, 5.61f, 1.57f, 11.11f, 2.52f, 11f)
                curveToRelative(1.52f, -0.1f, -1.7f, -10.24f, 3.79f, -10.24f)
                horizontalLineToRelative(1.06f)
                curveToRelative(5.83f, 0f, 10.72f, -1.24f, 10.72f, -5.62f)
                curveToRelative(0f, -0.34f, 0f, -1.06f, 0.25f, -1.06f)
                arcToRelative(3.5f, 3.5f, 0f, false, true, 0.12f, 1.14f)
                curveToRelative(0f, 4.36f, 4.84f, 5.59f, 10.64f, 5.59f)
                horizontalLineToRelative(1f)
                curveToRelative(5.85f, 0.6f, 3.46f, 11.07f, 4.78f, 10.21f)
                curveToRelative(0.54f, -0.36f, 1.73f, -5.38f, 1.73f, -11f)
                curveTo(58.32f, 13f, 49.88f, 6.68f, 39.51f, 6.68f)
                moveToRelative(4.2f, 34.14f)
                horizontalLineToRelative(-6.86f)
                arcToRelative(3.43f, 3.43f, 0f, false, false, 6.86f, 0f)
            }
            path(
                stroke = SolidColor(Color(0xFFFFFFFF)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(46.24f, 35.58f)
                horizontalLineTo(44f)
                arcToRelative(2.68f, 2.68f, 0f, false, true, -2.62f, -2.12f)
                lineToRelative(-1f, -4.77f)
                horizontalLineToRelative(9.61f)
                lineToRelative(-1.08f, 4.8f)
                arcToRelative(2.66f, 2.66f, 0f, false, true, -2.67f, 2.09f)
                moveToRelative(-10.24f, 0f)
                horizontalLineToRelative(-2.3f)
                arcToRelative(2.66f, 2.66f, 0f, false, true, -2.61f, -2.12f)
                lineToRelative(-1f, -4.77f)
                horizontalLineToRelative(9.6f)
                lineToRelative(-1.07f, 4.8f)
                arcTo(2.67f, 2.67f, 0f, false, true, 36f, 35.58f)
                moveToRelative(-13.31f, -6.89f)
                horizontalLineToRelative(35.29f)
            }
        }.build().also { _avatar04 = it }

    private var _avatar05: ImageVector? = null

    val Avatar05: ImageVector
        get() = _avatar05 ?: ImageVector.Builder(
            name = "DoctorAvatar.Avatar05",
            defaultWidth = 80.dp,
            defaultHeight = 88.dp,
            viewportWidth = 80f,
            viewportHeight = 88f,
        ).apply {
            path(
                fill = SolidColor(Color(0xFFFFFFFF))
            ) {
                moveTo(53.88f, 67.94f)
                horizontalLineTo(26.52f)
                lineToRelative(5f, -17.14f)
                horizontalLineToRelative(17f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(69.52f, 68.75f)
                arcToRelative(21.07f, 21.07f, 0f, false, false, -20.84f, -18f)
                horizontalLineToRelative(-0.17f)
                lineTo(40f, 83f)
                lineToRelative(-8.5f, -32.23f)
                horizontalLineToRelative(-0.17f)
                arcToRelative(21.08f, 21.08f, 0f, false, false, -20.84f, 18f)
                arcToRelative(32.24f, 32.24f, 0f, false, false, 59f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveToRelative(49.66f, 10.8f)
                lineToRelative(0.43f, 14.8f)
                reflectiveCurveToRelative(5.94f, 2.1f, 7.64f, 0.4f)
                reflectiveCurveToRelative(2.07f, -5.76f, 2.07f, -5.76f)
                arcToRelative(8.6f, 8.6f, 0f, false, false, -5.31f, -8f)
                close()
                moveToRelative(-19.29f, 0f)
                lineToRelative(-0.43f, 14.8f)
                reflectiveCurveTo(24f, 27.7f, 22.3f, 26f)
                reflectiveCurveToRelative(-2.07f, -5.76f, -2.07f, -5.76f)
                arcToRelative(8.6f, 8.6f, 0f, false, true, 5.31f, -8f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFD9A87F))
            ) {
                moveTo(57.68f, 25.6f)
                curveToRelative(0f, 9.76f, -7.91f, 18.9f, -17.66f, 18.9f)
                reflectiveCurveToRelative(-17.67f, -9.14f, -17.67f, -18.9f)
                arcToRelative(17.67f, 17.67f, 0f, false, true, 35.33f, 0f)
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(33.01f, 26f)
                arcToRelative(1.62f, 2.12f, 0f, true, false, 3.24f, 0f)
                arcToRelative(1.62f, 2.12f, 0f, true, false, -3.24f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(43.78f, 26f)
                arcToRelative(1.62f, 2.12f, 0f, true, false, 3.24f, 0f)
                arcToRelative(1.62f, 2.12f, 0f, true, false, -3.24f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(35.02f, 18.01f)
                horizontalLineToRelative(9.99f)
                moveToRelative(-7.49f, -3.74f)
                horizontalLineToRelative(5f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(50.55f, 63.98f)
                arcToRelative(4.5f, 4.5f, 0f, true, false, 9f, 0f)
                arcToRelative(4.5f, 4.5f, 0f, true, false, -9f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(55.17f, 51.99f)
                verticalLineToRelative(7.5f)
                moveToRelative(-31.04f, -7.5f)
                verticalLineToRelative(9.99f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(18.22f, 73f)
                horizontalLineToRelative(-2.67f)
                verticalLineToRelative(-4.28f)
                curveToRelative(0f, -3.9f, 2.78f, -6.69f, 6.18f, -6.69f)
                horizontalLineToRelative(4.62f)
                arcToRelative(6.19f, 6.19f, 0f, false, true, 6.19f, 6.19f)
                verticalLineToRelative(4.83f)
                horizontalLineToRelative(-2.77f)
            }
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveToRelative(40.014f, 49.818f)
                lineToRelative(4.278f, 4.278f)
                lineToRelative(-4.278f, 4.278f)
                lineToRelative(-4.278f, -4.278f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveToRelative(43.99f, 67.97f)
                lineToRelative(-3.97f, -15.02f)
                lineToRelative(-3.97f, 15.02f)
                lineTo(40.02f, 83f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(57.37f, 29f)
                reflectiveCurveToRelative(-2.92f, 8.15f, -8.57f, 9.54f)
                verticalLineToRelative(-0.34f)
                curveToRelative(0f, -3.77f, -3.06f, -4.23f, -6.83f, -4.23f)
                horizontalLineToRelative(-3.84f)
                curveToRelative(-3.77f, 0f, -6.83f, 0.46f, -6.83f, 4.23f)
                verticalLineToRelative(0.3f)
                curveTo(25.79f, 37f, 22.66f, 29f, 22.66f, 29f)
                arcToRelative(23.5f, 23.5f, 0f, false, false, 1.44f, 9.12f)
                arcToRelative(4f, 4f, 0f, false, false, 3.27f, 6.37f)
                arcToRelative(5f, 5f, 0f, false, false, 0f, 0.54f)
                arcToRelative(4.31f, 4.31f, 0f, false, false, 4.3f, 4.3f)
                horizontalLineToRelative(0.22f)
                curveToRelative(1.23f, 2.55f, 4.44f, 3.16f, 8.2f, 3.16f)
                reflectiveCurveToRelative(7f, -0.61f, 8.21f, -3.16f)
                horizontalLineToRelative(0.22f)
                arcTo(4.3f, 4.3f, 0f, false, false, 52.77f, 45f)
                arcToRelative(5f, 5f, 0f, false, false, 0f, -0.54f)
                arcToRelative(4f, 4f, 0f, false, false, 3.38f, -6.22f)
                curveToRelative(1f, -2.4f, 1.22f, -5.44f, 1.22f, -9.24f)
            }
            path(
                fill = SolidColor(Color(0xFFD9A87F))
            ) {
                moveTo(43.53f, 38f)
                horizontalLineToRelative(-7.06f)
                arcToRelative(3.53f, 3.53f, 0f, false, false, 7.06f, 0f)
            }
        }.build().also { _avatar05 = it }

    private var _avatar06: ImageVector? = null

    val Avatar06: ImageVector
        get() = _avatar06 ?: ImageVector.Builder(
            name = "DoctorAvatar.Avatar06",
            defaultWidth = 80.dp,
            defaultHeight = 88.dp,
            viewportWidth = 80f,
            viewportHeight = 88f,
        ).apply {
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveToRelative(58.32f, 23.37f)
                lineToRelative(-1.09f, 16.46f)
                arcToRelative(8.47f, 8.47f, 0f, false, true, -8.48f, 8.48f)
                horizontalLineTo(31.24f)
                arcToRelative(8.48f, 8.48f, 0f, false, true, -8.48f, -8.48f)
                lineToRelative(-1.09f, -16.1f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveTo(53.48f, 68.5f)
                lineTo(40f, 83.14f)
                lineTo(26.88f, 68.5f)
                lineToRelative(4.9f, -16.7f)
                horizontalLineToRelative(16.44f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(68.7f, 69.28f)
                arcToRelative(20.51f, 20.51f, 0f, false, false, -20.27f, -17.49f)
                horizontalLineToRelative(-0.17f)
                lineTo(40f, 83.14f)
                lineToRelative(-8.26f, -31.35f)
                horizontalLineToRelative(-0.17f)
                arcToRelative(20.49f, 20.49f, 0f, false, false, -20.26f, 17.49f)
                arcToRelative(31.35f, 31.35f, 0f, false, false, 57.39f, 0f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(50.54f, 64.64f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, 8.74f, 0f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, -8.74f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(55.03f, 52.98f)
                verticalLineToRelative(7.29f)
                moveToRelative(-30.19f, -7.29f)
                verticalLineToRelative(9.72f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19.1f, 73.39f)
                horizontalLineToRelative(-2.6f)
                verticalLineToRelative(-4.16f)
                curveToRelative(0f, -3.79f, 2.71f, -6.5f, 6f, -6.5f)
                horizontalLineTo(27f)
                arcToRelative(6f, 6f, 0f, false, true, 6f, 6f)
                verticalLineToRelative(4.7f)
                horizontalLineToRelative(-2.69f)
            }
            path(
                fill = SolidColor(Color(0xFFD9A87F))
            ) {
                moveTo(40f, 56.49f)
                arcToRelative(9.6f, 9.6f, 0f, false, true, -5.59f, -1.8f)
                arcTo(9.3f, 9.3f, 0f, false, true, 32.68f, 53f)
                lineToRelative(-0.94f, -1.17f)
                lineTo(33.19f, 47f)
                horizontalLineToRelative(13.7f)
                lineToRelative(1.37f, 4.8f)
                lineToRelative(-1.19f, 1.38f)
                arcToRelative(9.37f, 9.37f, 0f, false, true, -4.64f, 3f)
                arcToRelative(9.2f, 9.2f, 0f, false, true, -2.43f, 0.31f)
            }
            path(
                fill = SolidColor(Color(0xFF374751)),
                fillAlpha = 0.1f
            ) {
                moveTo(32.76f, 48.42f)
                curveToRelative(0.33f, 0.26f, 0.57f, 0.43f, 0.9f, 0.66f)
                lineToRelative(0.4f, 0.27f)
                curveToRelative(0.27f, 0.18f, 0.54f, 0.34f, 0.81f, 0.5f)
                arcToRelative(14f, 14f, 0f, false, false, 1.61f, 0.8f)
                arcToRelative(11f, 11f, 0f, false, false, 1.85f, 0.59f)
                lineToRelative(0.34f, 0.06f)
                arcToRelative(3f, 3f, 0f, false, false, 0.39f, 0.06f)
                horizontalLineToRelative(2.13f)
                lineToRelative(0.36f, -0.07f)
                lineToRelative(0.36f, -0.09f)
                arcToRelative(5f, 5f, 0f, false, false, 0.52f, -0.15f)
                arcToRelative(3f, 3f, 0f, false, false, 0.41f, -0.15f)
                horizontalLineToRelative(0.14f)
                lineToRelative(0.35f, -0.14f)
                lineToRelative(0.27f, -0.12f)
                lineToRelative(0.27f, -0.12f)
                arcToRelative(11f, 11f, 0f, false, false, 1.13f, -0.7f)
                lineToRelative(0.3f, -0.17f)
                lineToRelative(0.53f, -0.35f)
                lineToRelative(0.33f, -0.22f)
                curveToRelative(0.25f, -0.17f, 0.51f, -0.36f, 0.76f, -0.56f)
                lineToRelative(0.29f, -0.23f)
                lineToRelative(0.08f, -0.06f)
                lineToRelative(-0.42f, -1.23f)
                lineToRelative(-0.73f, 0.51f)
                lineToRelative(-0.33f, 0.22f)
                curveToRelative(-0.17f, 0.12f, -0.35f, 0.23f, -0.53f, 0.34f)
                lineToRelative(-0.3f, 0.18f)
                quadToRelative(-0.54f, 0.32f, -1.08f, 0.57f)
                lineToRelative(-0.27f, 0.12f)
                lineToRelative(-0.27f, 0.12f)
                lineToRelative(-0.35f, 0.14f)
                lineToRelative(-0.14f, 0.05f)
                lineToRelative(-0.41f, 0.14f)
                lineToRelative(-0.52f, 0.16f)
                lineToRelative(-0.36f, 0.09f)
                lineToRelative(-0.36f, 0.07f)
                horizontalLineToRelative(-0.39f)
                arcToRelative(3f, 3f, 0f, false, true, -0.42f, 0f)
                horizontalLineToRelative(-1.32f)
                lineToRelative(-0.39f, -0.06f)
                lineToRelative(-0.34f, -0.07f)
                arcToRelative(11f, 11f, 0f, false, true, -1.85f, -0.58f)
                arcToRelative(14f, 14f, 0f, false, true, -1.61f, -0.81f)
                curveToRelative(-0.27f, -0.15f, -0.54f, -0.32f, -0.81f, -0.49f)
                lineToRelative(-0.4f, -0.28f)
                lineToRelative(-0.51f, -0.36f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFD9A87F))
            ) {
                moveTo(58f, 31.49f)
                arcToRelative(1.7f, 1.7f, 0f, false, false, -0.81f, -0.2f)
                curveToRelative(0.28f, -3f, 0.44f, -12.29f, -7.85f, -16.11f)
                curveToRelative(-10f, -4.58f, -20.1f, 0.41f, -20.1f, 0.41f)
                arcToRelative(17.28f, 17.28f, 0f, false, false, -6.53f, 13.55f)
                arcToRelative(18f, 18f, 0f, false, false, 0.1f, 1.95f)
                lineToRelative(-0.21f, 0.05f)
                curveToRelative(-1.38f, 0.4f, -2f, 2.58f, -1.3f, 4.85f)
                reflectiveCurveToRelative(2.33f, 3.79f, 3.71f, 3.39f)
                arcToRelative(1.4f, 1.4f, 0f, false, false, 0.3f, -0.13f)
                curveTo(28.35f, 45.19f, 33.8f, 49.92f, 40f, 49.92f)
                reflectiveCurveTo(51.47f, 45f, 54.56f, 39.22f)
                curveToRelative(1.2f, 0.08f, 2.7f, -1f, 3.64f, -2.71f)
                curveToRelative(1.14f, -2.08f, 1.04f, -4.33f, -0.2f, -5.02f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(33.49f, 32.56f)
                curveToRelative(0f, -0.86f, 1f, -1.56f, 2.21f, -1.56f)
                reflectiveCurveToRelative(2.2f, 0.7f, 2.2f, 1.56f)
                moveToRelative(5.1f, 0f)
                arcToRelative(2.14f, 2.14f, 0f, false, true, 4.17f, 0f)
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(52.33f, 20.27f)
                curveToRelative(0f, 4.38f, -17.45f, 3.86f, -23.28f, 3.86f)
                horizontalLineToRelative(-1.06f)
                curveToRelative(-5.49f, 0f, -2.27f, 10.14f, -3.79f, 10.24f)
                curveToRelative(-0.95f, 0.06f, -2.52f, -5.44f, -2.52f, -11f)
                curveToRelative(0f, -10.37f, 7.46f, -16.6f, 17.83f, -16.6f)
                reflectiveCurveTo(58.32f, 13f, 58.32f, 23.37f)
                curveToRelative(0f, 5.61f, -1.19f, 10.63f, -1.73f, 11f)
                curveToRelative(-0.91f, 0.59f, -0.05f, -4.22f, -1.36f, -7.45f)
                curveToRelative(-1.47f, -3.25f, -2.9f, -6.65f, -2.9f, -6.65f)
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(43.71f, 40.82f)
                horizontalLineToRelative(-6.86f)
                arcToRelative(3.43f, 3.43f, 0f, false, false, 6.86f, 0f)
            }
        }.build().also { _avatar06 = it }

    private var _avatar07: ImageVector? = null

    val Avatar07: ImageVector
        get() = _avatar07 ?: ImageVector.Builder(
            name = "DoctorAvatar.Avatar07",
            defaultWidth = 80.dp,
            defaultHeight = 88.dp,
            viewportWidth = 80f,
            viewportHeight = 88f,
        ).apply {
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveTo(53.48f, 68.5f)
                lineTo(40f, 83.14f)
                lineTo(26.88f, 68.5f)
                lineToRelative(4.9f, -16.7f)
                horizontalLineToRelative(16.44f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(68.7f, 69.28f)
                arcToRelative(20.51f, 20.51f, 0f, false, false, -20.27f, -17.49f)
                horizontalLineToRelative(-0.17f)
                lineTo(40f, 83.14f)
                lineToRelative(-8.26f, -31.35f)
                horizontalLineToRelative(-0.17f)
                arcToRelative(20.49f, 20.49f, 0f, false, false, -20.26f, 17.49f)
                arcToRelative(31.35f, 31.35f, 0f, false, false, 57.39f, 0f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(50.54f, 64.64f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, 8.74f, 0f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, -8.74f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(55.03f, 52.98f)
                verticalLineToRelative(7.29f)
                moveToRelative(-30.19f, -7.29f)
                verticalLineToRelative(9.72f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19.1f, 73.39f)
                horizontalLineToRelative(-2.6f)
                verticalLineToRelative(-4.16f)
                curveToRelative(0f, -3.79f, 2.71f, -6.5f, 6f, -6.5f)
                horizontalLineTo(27f)
                arcToRelative(6f, 6f, 0f, false, true, 6f, 6f)
                verticalLineToRelative(4.7f)
                horizontalLineToRelative(-2.69f)
            }
            path(
                fill = SolidColor(Color(0xFFEAD3C1))
            ) {
                moveTo(40f, 56.49f)
                arcToRelative(9.6f, 9.6f, 0f, false, true, -5.59f, -1.8f)
                arcTo(9.3f, 9.3f, 0f, false, true, 32.68f, 53f)
                lineToRelative(-0.94f, -1.17f)
                lineTo(33.19f, 47f)
                horizontalLineToRelative(13.7f)
                lineToRelative(1.37f, 4.8f)
                lineToRelative(-1.19f, 1.38f)
                arcToRelative(9.37f, 9.37f, 0f, false, true, -4.64f, 3f)
                arcToRelative(9.2f, 9.2f, 0f, false, true, -2.43f, 0.31f)
            }
            path(
                fill = SolidColor(Color(0xFF374751)),
                fillAlpha = 0.1f
            ) {
                moveTo(32.76f, 48.42f)
                curveToRelative(0.33f, 0.26f, 0.57f, 0.43f, 0.9f, 0.66f)
                lineToRelative(0.4f, 0.27f)
                curveToRelative(0.27f, 0.18f, 0.54f, 0.34f, 0.81f, 0.5f)
                arcToRelative(14f, 14f, 0f, false, false, 1.61f, 0.8f)
                arcToRelative(11f, 11f, 0f, false, false, 1.85f, 0.59f)
                lineToRelative(0.34f, 0.06f)
                arcToRelative(3f, 3f, 0f, false, false, 0.39f, 0.06f)
                horizontalLineToRelative(2.13f)
                lineToRelative(0.36f, -0.07f)
                lineToRelative(0.36f, -0.09f)
                arcToRelative(5f, 5f, 0f, false, false, 0.52f, -0.15f)
                arcToRelative(3f, 3f, 0f, false, false, 0.41f, -0.15f)
                horizontalLineToRelative(0.14f)
                lineToRelative(0.35f, -0.14f)
                lineToRelative(0.27f, -0.12f)
                lineToRelative(0.27f, -0.12f)
                arcToRelative(11f, 11f, 0f, false, false, 1.13f, -0.7f)
                lineToRelative(0.3f, -0.17f)
                lineToRelative(0.53f, -0.35f)
                lineToRelative(0.33f, -0.22f)
                curveToRelative(0.25f, -0.17f, 0.51f, -0.36f, 0.76f, -0.56f)
                lineToRelative(0.29f, -0.23f)
                lineToRelative(0.08f, -0.06f)
                lineToRelative(-0.42f, -1.23f)
                lineToRelative(-0.73f, 0.51f)
                lineToRelative(-0.33f, 0.22f)
                curveToRelative(-0.17f, 0.12f, -0.35f, 0.23f, -0.53f, 0.34f)
                lineToRelative(-0.3f, 0.18f)
                quadToRelative(-0.54f, 0.32f, -1.08f, 0.57f)
                lineToRelative(-0.27f, 0.12f)
                lineToRelative(-0.27f, 0.12f)
                lineToRelative(-0.35f, 0.14f)
                lineToRelative(-0.14f, 0.05f)
                lineToRelative(-0.41f, 0.14f)
                lineToRelative(-0.52f, 0.16f)
                lineToRelative(-0.36f, 0.09f)
                lineToRelative(-0.36f, 0.07f)
                horizontalLineToRelative(-0.39f)
                arcToRelative(3f, 3f, 0f, false, true, -0.42f, 0f)
                horizontalLineToRelative(-1.32f)
                lineToRelative(-0.39f, -0.06f)
                lineToRelative(-0.34f, -0.07f)
                arcToRelative(11f, 11f, 0f, false, true, -1.85f, -0.58f)
                arcToRelative(14f, 14f, 0f, false, true, -1.61f, -0.81f)
                curveToRelative(-0.27f, -0.15f, -0.54f, -0.32f, -0.81f, -0.49f)
                lineToRelative(-0.4f, -0.28f)
                lineToRelative(-0.51f, -0.36f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFEAD3C1))
            ) {
                moveTo(58f, 31.49f)
                arcToRelative(1.7f, 1.7f, 0f, false, false, -0.81f, -0.2f)
                curveToRelative(0.28f, -3f, 0.44f, -12.29f, -7.85f, -16.11f)
                curveToRelative(-10f, -4.58f, -20.1f, 0.41f, -20.1f, 0.41f)
                arcToRelative(17.28f, 17.28f, 0f, false, false, -6.53f, 13.55f)
                arcToRelative(18f, 18f, 0f, false, false, 0.1f, 1.95f)
                lineToRelative(-0.21f, 0.05f)
                curveToRelative(-1.38f, 0.4f, -2f, 2.58f, -1.3f, 4.85f)
                reflectiveCurveToRelative(2.33f, 3.79f, 3.71f, 3.39f)
                arcToRelative(1.4f, 1.4f, 0f, false, false, 0.3f, -0.13f)
                curveTo(28.35f, 45.19f, 33.8f, 49.92f, 40f, 49.92f)
                reflectiveCurveTo(51.47f, 45f, 54.56f, 39.22f)
                curveToRelative(1.2f, 0.08f, 2.7f, -1f, 3.64f, -2.71f)
                curveToRelative(1.14f, -2.08f, 1.04f, -4.33f, -0.2f, -5.02f)
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(52.33f, 20.27f)
                curveToRelative(0f, 4.38f, -17.45f, 3.86f, -23.28f, 3.86f)
                horizontalLineToRelative(-1.06f)
                curveToRelative(-5.49f, 0f, -2.27f, 10.14f, -3.79f, 10.24f)
                curveToRelative(-0.95f, 0.06f, -2.52f, -5.44f, -2.52f, -11f)
                curveToRelative(0f, -10.37f, 7.46f, -16.6f, 17.83f, -16.6f)
                reflectiveCurveTo(58.32f, 13f, 58.32f, 23.37f)
                curveToRelative(0f, 5.61f, -1.19f, 10.63f, -1.73f, 11f)
                curveToRelative(-0.91f, 0.59f, -0.05f, -4.22f, -1.36f, -7.45f)
                curveToRelative(-1.47f, -3.25f, -2.9f, -6.65f, -2.9f, -6.65f)
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(43.71f, 40.82f)
                horizontalLineToRelative(-6.86f)
                arcToRelative(3.43f, 3.43f, 0f, false, false, 6.86f, 0f)
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(32.86f, 32.56f)
                arcToRelative(1.78f, 2.38f, 0f, true, false, 3.56f, 0f)
                arcToRelative(1.78f, 2.38f, 0f, true, false, -3.56f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(43.58f, 32.56f)
                arcToRelative(1.78f, 2.38f, 0f, true, false, 3.56f, 0f)
                arcToRelative(1.78f, 2.38f, 0f, true, false, -3.56f, 0f)
                close()
            }
        }.build().also { _avatar07 = it }

    private var _avatar08: ImageVector? = null

    val Avatar08: ImageVector
        get() = _avatar08 ?: ImageVector.Builder(
            name = "DoctorAvatar.Avatar08",
            defaultWidth = 80.dp,
            defaultHeight = 88.dp,
            viewportWidth = 80f,
            viewportHeight = 88f,
        ).apply {
            path(
                fill = SolidColor(Color(0xFFF9AE7A))
            ) {
                moveTo(16.33f, 24.08f)
                arcToRelative(23.67f, 23.5f, 0f, true, false, 47.34f, 0f)
                arcToRelative(23.67f, 23.5f, 0f, true, false, -47.34f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFFFFFFF))
            ) {
                moveTo(53.48f, 68.5f)
                lineTo(40f, 83.14f)
                lineTo(26.88f, 68.5f)
                lineToRelative(4.9f, -16.7f)
                horizontalLineToRelative(16.44f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(68.7f, 69.28f)
                arcToRelative(20.51f, 20.51f, 0f, false, false, -20.27f, -17.49f)
                horizontalLineToRelative(-0.17f)
                lineTo(40f, 83.14f)
                lineToRelative(-8.26f, -31.35f)
                horizontalLineToRelative(-0.17f)
                arcToRelative(20.49f, 20.49f, 0f, false, false, -20.26f, 17.49f)
                arcToRelative(31.35f, 31.35f, 0f, false, false, 57.39f, 0f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(50.54f, 64.64f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, 8.74f, 0f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, -8.74f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(55.03f, 52.98f)
                verticalLineToRelative(7.29f)
                moveToRelative(-30.19f, -7.29f)
                verticalLineToRelative(9.72f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19.1f, 73.39f)
                horizontalLineToRelative(-2.6f)
                verticalLineToRelative(-4.16f)
                curveToRelative(0f, -3.79f, 2.71f, -6.5f, 6f, -6.5f)
                horizontalLineTo(27f)
                arcToRelative(6f, 6f, 0f, false, true, 6f, 6f)
                verticalLineToRelative(4.7f)
                horizontalLineToRelative(-2.69f)
            }
            path(
                fill = SolidColor(Color(0xFFA47B6F))
            ) {
                moveTo(40f, 56.49f)
                arcToRelative(9.6f, 9.6f, 0f, false, true, -5.59f, -1.8f)
                arcTo(9.3f, 9.3f, 0f, false, true, 32.68f, 53f)
                lineToRelative(-0.94f, -1.17f)
                lineTo(33.19f, 47f)
                horizontalLineToRelative(13.7f)
                lineToRelative(1.37f, 4.8f)
                lineToRelative(-1.19f, 1.38f)
                arcToRelative(9.37f, 9.37f, 0f, false, true, -4.64f, 3f)
                arcToRelative(9.2f, 9.2f, 0f, false, true, -2.43f, 0.31f)
            }
            path(
                fill = SolidColor(Color(0xFFA47B6F))
            ) {
                moveToRelative(54.22f, 22.82f)
                lineToRelative(0.9f, 8.78f)
                verticalLineToRelative(1.07f)
                arcToRelative(2f, 2f, 0f, false, true, 0f, 0.23f)
                arcToRelative(0.7f, 0.7f, 0f, false, true, 0f, 0.14f)
                arcToRelative(2f, 2f, 0f, false, true, 0f, 0.25f)
                arcToRelative(4f, 4f, 0f, false, true, -0.06f, 0.47f)
                arcToRelative(0.5f, 0.5f, 0f, false, true, 0f, 0.12f)
                verticalLineToRelative(0.24f)
                curveToRelative(0f, 0.12f, 0f, 0.23f, -0.07f, 0.35f)
                reflectiveCurveToRelative(-0.06f, 0.32f, -0.1f, 0.47f)
                verticalLineToRelative(0.07f)
                lineToRelative(-0.06f, 0.25f)
                verticalLineToRelative(0.29f)
                arcToRelative(0.5f, 0.5f, 0f, false, true, 0f, 0.11f)
                arcToRelative(0.2f, 0.2f, 0f, false, true, 0f, 0.08f)
                curveToRelative(-0.07f, 0.27f, -0.16f, 0.54f, -0.25f, 0.8f)
                reflectiveCurveToRelative(-0.08f, 0.25f, -0.13f, 0.38f)
                reflectiveCurveToRelative(-0.09f, 0.22f, -0.13f, 0.34f)
                arcToRelative(1f, 1f, 0f, false, false, 0f, 0.1f)
                curveToRelative(0f, 0.11f, -0.08f, 0.21f, -0.13f, 0.32f)
                reflectiveCurveToRelative(-0.11f, 0.25f, -0.17f, 0.38f)
                reflectiveCurveToRelative(-0.1f, 0.23f, -0.15f, 0.34f)
                lineToRelative(-0.18f, 0.36f)
                curveToRelative(-0.06f, 0.12f, -0.12f, 0.25f, -0.19f, 0.37f)
                reflectiveCurveToRelative(-0.26f, 0.48f, -0.4f, 0.72f)
                lineToRelative(-0.19f, 0.32f)
                arcToRelative(44f, 44f, 0f, false, true, -2.7f, 3.77f)
                lineToRelative(-0.27f, 0.32f)
                lineToRelative(-0.4f, 0.43f)
                lineToRelative(-0.36f, 0.38f)
                curveToRelative(-0.34f, 0.34f, -0.68f, 0.66f, -1f, 1f)
                lineToRelative(-0.21f, 0.19f)
                lineToRelative(-0.37f, 0.3f)
                lineToRelative(-0.29f, 0.23f)
                curveToRelative(-0.25f, 0.2f, -0.51f, 0.38f, -0.76f, 0.56f)
                lineToRelative(-0.33f, 0.22f)
                curveToRelative(-0.17f, 0.12f, -0.35f, 0.23f, -0.53f, 0.34f)
                lineToRelative(-0.3f, 0.18f)
                quadToRelative(-0.54f, 0.32f, -1.08f, 0.57f)
                lineToRelative(-0.27f, 0.12f)
                lineToRelative(-0.27f, 0.12f)
                lineToRelative(-0.35f, 0.14f)
                lineToRelative(-0.14f, 0.05f)
                lineToRelative(-0.41f, 0.14f)
                lineToRelative(-0.52f, 0.16f)
                lineToRelative(-0.36f, 0.09f)
                lineToRelative(-0.36f, 0.07f)
                horizontalLineToRelative(-0.39f)
                arcToRelative(3f, 3f, 0f, false, true, -0.42f, 0f)
                horizontalLineTo(39.5f)
                lineToRelative(-0.39f, -0.06f)
                lineToRelative(-0.34f, -0.07f)
                arcToRelative(11f, 11f, 0f, false, true, -1.85f, -0.58f)
                arcToRelative(14f, 14f, 0f, false, true, -1.61f, -0.81f)
                curveToRelative(-0.27f, -0.15f, -0.54f, -0.32f, -0.81f, -0.49f)
                lineToRelative(-0.4f, -0.28f)
                arcToRelative(14f, 14f, 0f, false, true, -1.24f, -0.94f)
                curveToRelative(-0.12f, -0.09f, -0.23f, -0.19f, -0.34f, -0.29f)
                lineToRelative(-0.78f, -0.03f)
                curveToRelative(-0.27f, -0.25f, -0.54f, -0.51f, -0.8f, -0.78f)
                lineToRelative(-0.3f, -0.32f)
                arcToRelative(12f, 12f, 0f, false, true, -0.82f, -0.92f)
                lineToRelative(-0.29f, -0.36f)
                curveToRelative(-0.36f, -0.44f, -1.4f, -1.65f, -1.72f, -2.13f)
                curveToRelative(-0.08f, -0.13f, -0.16f, -0.26f, -0.25f, -0.39f)
                lineToRelative(-0.28f, -0.47f)
                arcToRelative(16f, 16f, 0f, false, true, -1f, -1.86f)
                lineToRelative(-0.12f, -0.28f)
                arcToRelative(3f, 3f, 0f, false, true, -0.15f, -0.36f)
                curveToRelative(-0.07f, -0.18f, -0.14f, -0.35f, -0.2f, -0.53f)
                reflectiveCurveToRelative(-0.12f, -0.35f, -0.18f, -0.53f)
                reflectiveCurveToRelative(-0.11f, -0.35f, -0.16f, -0.52f)
                reflectiveCurveToRelative(-0.11f, -0.38f, -0.16f, -0.57f)
                verticalLineToRelative(-0.06f)
                quadToRelative(-0.11f, -0.39f, -0.18f, -0.81f)
                curveToRelative(-0.07f, -0.35f, -0.13f, -0.72f, -0.17f, -1.09f)
                verticalLineTo(32.2f)
                lineToRelative(0.7f, -9.35f)
                curveToRelative(0f, -7.45f, 6.41f, -13.5f, 14.31f, -13.5f)
                arcToRelative(15f, 15f, 0f, false, true, 5.86f, 1.17f)
                arcTo(14.5f, 14.5f, 0f, false, true, 49f, 12.37f)
                arcToRelative(14f, 14f, 0f, false, true, 2.21f, 2.12f)
                arcToRelative(13f, 13f, 0f, false, true, 3f, 8.21f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751)),
                fillAlpha = 0.1f
            ) {
                moveTo(32.76f, 48.42f)
                curveToRelative(0.33f, 0.26f, 0.57f, 0.43f, 0.9f, 0.66f)
                lineToRelative(0.4f, 0.27f)
                curveToRelative(0.27f, 0.18f, 0.54f, 0.34f, 0.81f, 0.5f)
                arcToRelative(14f, 14f, 0f, false, false, 1.61f, 0.8f)
                arcToRelative(11f, 11f, 0f, false, false, 1.85f, 0.59f)
                lineToRelative(0.34f, 0.06f)
                arcToRelative(3f, 3f, 0f, false, false, 0.39f, 0.06f)
                horizontalLineToRelative(2.13f)
                lineToRelative(0.36f, -0.07f)
                lineToRelative(0.36f, -0.09f)
                arcToRelative(5f, 5f, 0f, false, false, 0.52f, -0.15f)
                arcToRelative(3f, 3f, 0f, false, false, 0.41f, -0.15f)
                horizontalLineToRelative(0.14f)
                lineToRelative(0.35f, -0.14f)
                lineToRelative(0.27f, -0.12f)
                lineToRelative(0.27f, -0.12f)
                arcToRelative(11f, 11f, 0f, false, false, 1.13f, -0.7f)
                lineToRelative(0.3f, -0.17f)
                lineToRelative(0.53f, -0.35f)
                lineToRelative(0.33f, -0.22f)
                curveToRelative(0.25f, -0.17f, 0.51f, -0.36f, 0.76f, -0.56f)
                lineToRelative(0.29f, -0.23f)
                lineToRelative(0.08f, -0.06f)
                lineToRelative(-0.42f, -1.23f)
                lineToRelative(-0.73f, 0.51f)
                lineToRelative(-0.33f, 0.22f)
                curveToRelative(-0.17f, 0.12f, -0.35f, 0.23f, -0.53f, 0.34f)
                lineToRelative(-0.3f, 0.18f)
                quadToRelative(-0.54f, 0.32f, -1.08f, 0.57f)
                lineToRelative(-0.27f, 0.12f)
                lineToRelative(-0.27f, 0.12f)
                lineToRelative(-0.35f, 0.14f)
                lineToRelative(-0.14f, 0.05f)
                lineToRelative(-0.41f, 0.14f)
                lineToRelative(-0.52f, 0.16f)
                lineToRelative(-0.36f, 0.09f)
                lineToRelative(-0.36f, 0.07f)
                horizontalLineToRelative(-0.39f)
                arcToRelative(3f, 3f, 0f, false, true, -0.42f, 0f)
                horizontalLineToRelative(-1.32f)
                lineToRelative(-0.39f, -0.06f)
                lineToRelative(-0.34f, -0.07f)
                arcToRelative(11f, 11f, 0f, false, true, -1.85f, -0.58f)
                arcToRelative(14f, 14f, 0f, false, true, -1.61f, -0.81f)
                curveToRelative(-0.27f, -0.15f, -0.54f, -0.32f, -0.81f, -0.49f)
                lineToRelative(-0.4f, -0.28f)
                lineToRelative(-0.51f, -0.36f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(32.86f, 32.45f)
                arcToRelative(1.78f, 2.38f, 0f, true, false, 3.56f, 0f)
                arcToRelative(1.78f, 2.38f, 0f, true, false, -3.56f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(43.58f, 32.45f)
                arcToRelative(1.78f, 2.38f, 0f, true, false, 3.56f, 0f)
                arcToRelative(1.78f, 2.38f, 0f, true, false, -3.56f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(43.71f, 41.68f)
                horizontalLineToRelative(-6.86f)
                arcToRelative(3.43f, 3.43f, 0f, false, false, 6.86f, 0f)
            }
            path(
                fill = SolidColor(Color(0xFFF9AE7A))
            ) {
                moveTo(20.46f, 13.32f)
                arcToRelative(19.5f, 10.74f, 0f, true, false, 39f, 0f)
                arcToRelative(19.5f, 10.74f, 0f, true, false, -39f, 0f)
                close()
            }
        }.build().also { _avatar08 = it }

    private var _avatar09: ImageVector? = null

    val Avatar09: ImageVector
        get() = _avatar09 ?: ImageVector.Builder(
            name = "DoctorAvatar.Avatar09",
            defaultWidth = 80.dp,
            defaultHeight = 88.dp,
            viewportWidth = 80f,
            viewportHeight = 88f,
        ).apply {
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveTo(53.85f, 67.6f)
                lineTo(39.99f, 82.66f)
                lineTo(26.5f, 67.6f)
                lineToRelative(5.1f, -16.8f)
                horizontalLineToRelative(16.8f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFD9A87F))
            ) {
                moveTo(40.05f, 55.14f)
                arcToRelative(10f, 10f, 0f, false, true, -5.73f, -1.8f)
                arcToRelative(9.6f, 9.6f, 0f, false, true, -1.81f, -1.74f)
                lineToRelative(-1f, -1.16f)
                lineToRelative(1.49f, -4.8f)
                horizontalLineToRelative(14.08f)
                lineToRelative(1.42f, 4.8f)
                lineToRelative(-1.23f, 1.38f)
                arcToRelative(9.6f, 9.6f, 0f, false, true, -4.76f, 3f)
                arcToRelative(10f, 10f, 0f, false, true, -2.46f, 0.32f)
                moveToRelative(15.31f, -29.38f)
                curveToRelative(1.93f, 0f, 2.4f, 0.47f, 2.4f, 2.4f)
                reflectiveCurveToRelative(-0.88f, 4.57f, -2.81f, 4.57f)
                close()
                moveToRelative(-30.67f, 0f)
                curveToRelative(-1.92f, 0f, -2.4f, 0.47f, -2.4f, 2.4f)
                reflectiveCurveToRelative(0.89f, 4.57f, 2.81f, 4.57f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(69.51f, 68.42f)
                arcToRelative(21.08f, 21.08f, 0f, false, false, -20.84f, -18f)
                horizontalLineToRelative(-0.17f)
                lineTo(40f, 82.67f)
                lineToRelative(-8.5f, -32.23f)
                horizontalLineToRelative(-0.17f)
                arcToRelative(21.08f, 21.08f, 0f, false, false, -20.84f, 18f)
                arcToRelative(32.24f, 32.24f, 0f, false, false, 59f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(50.53f, 63.65f)
                arcToRelative(4.5f, 4.5f, 0f, true, false, 9f, 0f)
                arcToRelative(4.5f, 4.5f, 0f, true, false, -9f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(55.16f, 51.66f)
                verticalLineToRelative(7.5f)
                moveToRelative(-31.05f, -7.5f)
                verticalLineToRelative(9.99f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(18.2f, 72.65f)
                horizontalLineToRelative(-2.67f)
                verticalLineToRelative(-4.28f)
                curveToRelative(0f, -3.9f, 2.78f, -6.69f, 6.19f, -6.69f)
                horizontalLineToRelative(4.62f)
                arcToRelative(6.19f, 6.19f, 0f, false, true, 6.18f, 6.19f)
                verticalLineToRelative(4.83f)
                horizontalLineToRelative(-2.77f)
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(55.41f, 23.93f)
                verticalLineToRelative(2.49f)
                arcTo(11.06f, 11.06f, 0f, false, false, 52.73f, 20f)
                arcToRelative(28f, 28f, 0f, false, true, -2.92f, -3.84f)
                curveToRelative(-1f, -1.81f, 0.14f, -5.46f, 0f, -5.7f)
                reflectiveCurveToRelative(-1f, -0.29f, -1f, -0.29f)
                reflectiveCurveTo(47f, 15.21f, 40f, 15.21f)
                reflectiveCurveToRelative(-8.75f, -5.09f, -8.75f, -5.09f)
                reflectiveCurveToRelative(-0.9f, 0.05f, -1f, 0.29f)
                reflectiveCurveToRelative(1f, 3.89f, 0f, 5.7f)
                arcTo(28f, 28f, 0f, false, true, 27.33f, 20f)
                arcToRelative(11f, 11f, 0f, false, false, -2.67f, 6.5f)
                verticalLineToRelative(-2.52f)
                curveToRelative(0f, -8.5f, -0.43f, -16.49f, 15.39f, -16.49f)
                reflectiveCurveToRelative(15.36f, 7.94f, 15.36f, 16.44f)
            }
            path(
                fill = SolidColor(Color(0xFFD9A87F))
            ) {
                moveTo(55.4f, 25.62f)
                curveToRelative(-0.09f, 8.79f, -1.2f, 23.86f, -15.4f, 23.86f)
                curveToRelative(-14.34f, 0f, -15.32f, -15f, -15.37f, -23.83f)
                arcToRelative(10.25f, 10.25f, 0f, false, true, 2.67f, -6.19f)
                arcToRelative(27f, 27f, 0f, false, false, 2.91f, -3.64f)
                curveToRelative(1f, -1.73f, -0.14f, -5.2f, 0f, -5.43f)
                reflectiveCurveToRelative(1f, -0.27f, 1f, -0.27f)
                reflectiveCurveTo(33f, 15f, 40f, 15f)
                reflectiveCurveToRelative(8.74f, -4.84f, 8.74f, -4.84f)
                reflectiveCurveToRelative(0.89f, 0.05f, 1f, 0.27f)
                reflectiveCurveToRelative(-1f, 3.7f, 0f, 5.43f)
                arcToRelative(27f, 27f, 0f, false, false, 2.92f, 3.64f)
                arcToRelative(10.33f, 10.33f, 0f, false, true, 2.74f, 6.12f)
            }
            path(
                fill = SolidColor(Color(0xFF374751)),
                fillAlpha = 0.1f
            ) {
                moveTo(32.14f, 48.33f)
                arcTo(14.14f, 14.14f, 0f, false, false, 40f, 50.44f)
                arcToRelative(13.9f, 13.9f, 0f, false, false, 7.84f, -2.13f)
                lineToRelative(-0.23f, -0.8f)
                arcToRelative(14.06f, 14.06f, 0f, false, true, -7.61f, 2f)
                arcToRelative(14.3f, 14.3f, 0f, false, true, -7.66f, -1.95f)
            }
            path(
                fill = SolidColor(Color(0xFFD9A87F))
            ) {
                moveTo(55.4f, 26.57f)
                verticalLineToRelative(-0.09f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(47.65f, 32.94f)
                horizontalLineToRelative(-2.4f)
                arcToRelative(2.78f, 2.78f, 0f, false, true, -2.72f, -2.21f)
                lineToRelative(-1.05f, -5f)
                horizontalLineToRelative(10f)
                lineToRelative(-1.12f, 5f)
                arcToRelative(2.78f, 2.78f, 0f, false, true, -2.71f, 2.21f)
                close()
                moveToRelative(-12.91f, 0f)
                horizontalLineToRelative(-2.39f)
                arcToRelative(2.78f, 2.78f, 0f, false, true, -2.72f, -2.21f)
                lineToRelative(-1.05f, -5f)
                horizontalLineToRelative(10f)
                lineToRelative(-1.12f, 5f)
                arcToRelative(2.78f, 2.78f, 0f, false, true, -2.72f, 2.21f)
                close()
                moveTo(24.5f, 25.76f)
                horizontalLineToRelative(31.06f)
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(33.56f, 30.35f)
                arcToRelative(3.28f, 3.28f, 0f, false, true, -2.13f, -1.1f)
                arcToRelative(3.28f, 3.28f, 0f, false, true, 2.13f, -1.1f)
                arcToRelative(3.28f, 3.28f, 0f, false, true, 2.12f, 1.1f)
                arcToRelative(3.28f, 3.28f, 0f, false, true, -2.12f, 1.1f)
                moveToRelative(12.94f, 0f)
                arcToRelative(3.28f, 3.28f, 0f, false, true, -2.12f, -1.1f)
                arcToRelative(3.28f, 3.28f, 0f, false, true, 2.12f, -1.1f)
                arcToRelative(3.28f, 3.28f, 0f, false, true, 2.12f, 1.1f)
                arcToRelative(3.28f, 3.28f, 0f, false, true, -2.12f, 1.1f)
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(43.56f, 39.06f)
                horizontalLineTo(36.5f)
                arcToRelative(3.53f, 3.53f, 0f, false, false, 7.06f, 0f)
            }
        }.build().also { _avatar09 = it }

    private var _avatar10: ImageVector? = null

    val Avatar10: ImageVector
        get() = _avatar10 ?: ImageVector.Builder(
            name = "DoctorAvatar.Avatar10",
            defaultWidth = 80.dp,
            defaultHeight = 88.dp,
            viewportWidth = 80f,
            viewportHeight = 88f,
        ).apply {
            path(
                fill = SolidColor(Color(0xFFFFFFFF))
            ) {
                moveTo(53.2f, 68.5f)
                lineTo(39.72f, 83.14f)
                lineTo(26.6f, 68.5f)
                lineToRelative(4.9f, -16.7f)
                horizontalLineToRelative(16.44f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(68.42f, 69.28f)
                arcToRelative(20.51f, 20.51f, 0f, false, false, -20.27f, -17.49f)
                horizontalLineTo(48f)
                lineToRelative(-8.28f, 31.35f)
                lineToRelative(-8.26f, -31.35f)
                horizontalLineToRelative(-0.17f)
                arcTo(20.49f, 20.49f, 0f, false, false, 11f, 69.28f)
                arcToRelative(31.35f, 31.35f, 0f, false, false, 57.39f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(50.26f, 64.64f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, 8.74f, 0f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, -8.74f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(54.76f, 52.98f)
                verticalLineToRelative(7.29f)
                moveToRelative(-30.2f, -7.29f)
                verticalLineToRelative(9.72f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(18.82f, 73.39f)
                horizontalLineToRelative(-2.6f)
                verticalLineToRelative(-4.16f)
                curveToRelative(0f, -3.79f, 2.71f, -6.5f, 6f, -6.5f)
                horizontalLineToRelative(4.5f)
                arcToRelative(6f, 6f, 0f, false, true, 6f, 6f)
                verticalLineToRelative(4.7f)
                horizontalLineToRelative(-2.69f)
            }
            path(
                fill = SolidColor(Color(0xFFD9A87F))
            ) {
                moveTo(39.75f, 56.49f)
                arcToRelative(9.6f, 9.6f, 0f, false, true, -5.59f, -1.8f)
                arcTo(9.3f, 9.3f, 0f, false, true, 32.4f, 53f)
                lineToRelative(-0.94f, -1.17f)
                lineTo(32.91f, 47f)
                horizontalLineToRelative(13.7f)
                lineTo(48f, 51.79f)
                lineToRelative(-1.2f, 1.38f)
                arcToRelative(9.37f, 9.37f, 0f, false, true, -4.64f, 3f)
                arcToRelative(9.2f, 9.2f, 0f, false, true, -2.41f, 0.32f)
            }
            path(
                fill = SolidColor(Color(0xFFD9A87F))
            ) {
                moveToRelative(53.94f, 22.82f)
                lineToRelative(0.9f, 8.78f)
                verticalLineToRelative(1.07f)
                arcToRelative(2f, 2f, 0f, false, true, 0f, 0.23f)
                arcToRelative(0.7f, 0.7f, 0f, false, true, 0f, 0.14f)
                arcToRelative(2f, 2f, 0f, false, true, 0f, 0.25f)
                arcToRelative(4f, 4f, 0f, false, true, -0.06f, 0.47f)
                arcToRelative(0.5f, 0.5f, 0f, false, true, 0f, 0.12f)
                verticalLineToRelative(0.24f)
                curveToRelative(0f, 0.12f, -0.05f, 0.23f, -0.07f, 0.35f)
                reflectiveCurveToRelative(-0.06f, 0.32f, -0.1f, 0.47f)
                verticalLineToRelative(0.07f)
                lineToRelative(-0.06f, 0.25f)
                verticalLineToRelative(0.29f)
                arcToRelative(0.5f, 0.5f, 0f, false, true, 0f, 0.11f)
                arcToRelative(0.2f, 0.2f, 0f, false, true, 0f, 0.08f)
                curveToRelative(-0.07f, 0.27f, -0.16f, 0.54f, -0.25f, 0.8f)
                reflectiveCurveToRelative(-0.08f, 0.25f, -0.13f, 0.38f)
                reflectiveCurveToRelative(-0.09f, 0.22f, -0.13f, 0.34f)
                arcToRelative(1f, 1f, 0f, false, false, 0f, 0.1f)
                curveToRelative(0f, 0.11f, -0.08f, 0.21f, -0.13f, 0.32f)
                reflectiveCurveToRelative(-0.11f, 0.25f, -0.16f, 0.38f)
                lineToRelative(-0.16f, 0.34f)
                lineToRelative(-0.18f, 0.36f)
                curveToRelative(-0.06f, 0.12f, -0.12f, 0.25f, -0.19f, 0.37f)
                reflectiveCurveToRelative(-0.26f, 0.48f, -0.4f, 0.72f)
                lineToRelative(-0.19f, 0.32f)
                arcToRelative(44f, 44f, 0f, false, true, -2.7f, 3.77f)
                lineToRelative(-0.27f, 0.32f)
                lineToRelative(-0.4f, 0.43f)
                lineToRelative(-0.36f, 0.38f)
                curveToRelative(-0.34f, 0.34f, -0.68f, 0.66f, -1f, 1f)
                lineToRelative(-0.21f, 0.19f)
                lineToRelative(-0.37f, 0.3f)
                lineToRelative(-0.29f, 0.23f)
                curveToRelative(-0.25f, 0.2f, -0.51f, 0.38f, -0.76f, 0.56f)
                lineToRelative(-0.33f, 0.22f)
                curveToRelative(-0.17f, 0.12f, -0.35f, 0.23f, -0.53f, 0.34f)
                lineToRelative(-0.3f, 0.18f)
                quadToRelative(-0.54f, 0.32f, -1.08f, 0.57f)
                lineToRelative(-0.27f, 0.12f)
                lineToRelative(-0.27f, 0.12f)
                lineToRelative(-0.35f, 0.14f)
                lineToRelative(-0.14f, 0.05f)
                lineToRelative(-0.41f, 0.14f)
                lineToRelative(-0.52f, 0.16f)
                lineToRelative(-0.36f, 0.09f)
                lineToRelative(-0.36f, 0.07f)
                horizontalLineToRelative(-0.39f)
                arcToRelative(3f, 3f, 0f, false, true, -0.42f, 0f)
                horizontalLineToRelative(-1.32f)
                lineToRelative(-0.39f, -0.06f)
                lineToRelative(-0.34f, -0.07f)
                arcToRelative(11f, 11f, 0f, false, true, -1.85f, -0.58f)
                arcToRelative(14f, 14f, 0f, false, true, -1.61f, -0.81f)
                curveToRelative(-0.27f, -0.15f, -0.54f, -0.32f, -0.81f, -0.49f)
                lineToRelative(-0.4f, -0.28f)
                arcToRelative(14f, 14f, 0f, false, true, -1.24f, -0.94f)
                curveToRelative(-0.12f, -0.09f, -0.23f, -0.19f, -0.34f, -0.29f)
                lineToRelative(-0.78f, -0.03f)
                curveToRelative(-0.27f, -0.25f, -0.54f, -0.51f, -0.8f, -0.78f)
                lineToRelative(-0.3f, -0.32f)
                arcToRelative(12f, 12f, 0f, false, true, -0.82f, -0.92f)
                lineToRelative(-0.29f, -0.36f)
                curveToRelative(-0.36f, -0.44f, -1.4f, -1.65f, -1.72f, -2.13f)
                curveToRelative(-0.08f, -0.13f, -0.16f, -0.26f, -0.25f, -0.39f)
                lineToRelative(-0.28f, -0.5f)
                arcToRelative(16f, 16f, 0f, false, true, -1f, -1.86f)
                lineToRelative(-0.12f, -0.28f)
                arcToRelative(3f, 3f, 0f, false, true, -0.15f, -0.36f)
                curveToRelative(-0.07f, -0.18f, -0.14f, -0.35f, -0.2f, -0.53f)
                lineToRelative(-0.14f, -0.57f)
                curveToRelative(-0.06f, -0.17f, -0.11f, -0.35f, -0.16f, -0.52f)
                reflectiveCurveToRelative(-0.11f, -0.38f, -0.16f, -0.57f)
                verticalLineToRelative(-0.06f)
                quadToRelative(-0.11f, -0.39f, -0.18f, -0.81f)
                curveToRelative(-0.07f, -0.35f, -0.13f, -0.72f, -0.17f, -1.09f)
                verticalLineToRelative(-1.82f)
                lineToRelative(0.7f, -9.35f)
                curveToRelative(0f, -7.45f, 6.41f, -13.5f, 14.31f, -13.5f)
                arcToRelative(15f, 15f, 0f, false, true, 5.86f, 1.17f)
                arcToRelative(14.5f, 14.5f, 0f, false, true, 3.21f, 1.88f)
                arcToRelative(14f, 14f, 0f, false, true, 2.21f, 2.12f)
                arcToRelative(13f, 13f, 0f, false, true, 3f, 8.21f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751)),
                fillAlpha = 0.1f
            ) {
                moveTo(32.48f, 48.42f)
                curveToRelative(0.33f, 0.26f, 0.57f, 0.43f, 0.9f, 0.66f)
                lineToRelative(0.4f, 0.27f)
                curveToRelative(0.27f, 0.18f, 0.54f, 0.34f, 0.81f, 0.5f)
                arcToRelative(14f, 14f, 0f, false, false, 1.61f, 0.8f)
                arcToRelative(11f, 11f, 0f, false, false, 1.85f, 0.59f)
                lineToRelative(0.34f, 0.06f)
                arcToRelative(3f, 3f, 0f, false, false, 0.39f, 0.06f)
                horizontalLineToRelative(2.13f)
                lineToRelative(0.36f, -0.07f)
                lineToRelative(0.36f, -0.09f)
                arcToRelative(5f, 5f, 0f, false, false, 0.52f, -0.15f)
                arcToRelative(3f, 3f, 0f, false, false, 0.41f, -0.15f)
                horizontalLineToRelative(0.14f)
                lineToRelative(0.35f, -0.14f)
                lineToRelative(0.27f, -0.12f)
                lineToRelative(0.27f, -0.12f)
                arcToRelative(11f, 11f, 0f, false, false, 1.08f, -0.57f)
                lineToRelative(0.3f, -0.17f)
                lineToRelative(0.53f, -0.35f)
                lineToRelative(0.33f, -0.22f)
                curveToRelative(0.25f, -0.17f, 0.51f, -0.36f, 0.76f, -0.56f)
                lineToRelative(0.29f, -0.23f)
                lineToRelative(0.08f, -0.06f)
                lineToRelative(-0.37f, -1.36f)
                lineToRelative(-0.73f, 0.51f)
                lineToRelative(-0.33f, 0.22f)
                curveToRelative(-0.17f, 0.12f, -0.35f, 0.23f, -0.53f, 0.34f)
                lineToRelative(-0.3f, 0.18f)
                quadToRelative(-0.54f, 0.32f, -1.08f, 0.57f)
                lineToRelative(-0.27f, 0.12f)
                lineToRelative(-0.27f, 0.12f)
                lineToRelative(-0.35f, 0.14f)
                lineToRelative(-0.14f, 0.05f)
                lineToRelative(-0.41f, 0.14f)
                lineToRelative(-0.52f, 0.16f)
                lineToRelative(-0.36f, 0.09f)
                lineToRelative(-0.36f, 0.07f)
                horizontalLineToRelative(-0.39f)
                arcToRelative(3f, 3f, 0f, false, true, -0.42f, 0f)
                horizontalLineToRelative(-1.32f)
                lineToRelative(-0.39f, -0.06f)
                lineToRelative(-0.34f, -0.07f)
                arcToRelative(11f, 11f, 0f, false, true, -1.85f, -0.58f)
                arcToRelative(14f, 14f, 0f, false, true, -1.61f, -0.81f)
                curveToRelative(-0.27f, -0.15f, -0.54f, -0.32f, -0.81f, -0.49f)
                lineToRelative(-0.4f, -0.28f)
                lineToRelative(-0.51f, -0.36f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(32.58f, 32.45f)
                arcToRelative(1.78f, 2.38f, 0f, true, false, 3.56f, 0f)
                arcToRelative(1.78f, 2.38f, 0f, true, false, -3.56f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(43.3f, 32.45f)
                arcToRelative(1.78f, 2.38f, 0f, true, false, 3.56f, 0f)
                arcToRelative(1.78f, 2.38f, 0f, true, false, -3.56f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF4A423E))
            ) {
                moveTo(63.55f, 17.36f)
                curveTo(56.89f, 7.19f, 39.44f, 3.19f, 37f, 3.07f)
                reflectiveCurveToRelative(-4f, 2.54f, -4f, 2.54f)
                arcToRelative(5.35f, 5.35f, 0f, false, false, -4.12f, -0.48f)
                curveToRelative(-2.54f, 0.6f, -10.54f, 7.27f, -15.27f, 16.72f)
                curveToRelative(-4.24f, 8.49f, -2.78f, 21f, -1.93f, 21.86f)
                reflectiveCurveToRelative(12.38f, -2.17f, 18.66f, 1.16f)
                curveToRelative(-2.24f, -2.93f, -6f, -7.47f, -5.72f, -13.22f)
                curveToRelative(0.09f, -1.6f, 1f, -1.58f, 2.28f, -0.35f)
                curveToRelative(1f, 1.15f, -3.66f, -5.78f, -0.2f, -10.69f)
                arcToRelative(15.3f, 15.3f, 0f, false, true, 2.72f, -2.25f)
                curveToRelative(0.29f, -0.27f, 6.1f, 4.2f, 11.94f, 7.26f)
                arcToRelative(55.7f, 55.7f, 0f, false, false, 13f, 4.45f)
                curveToRelative(0f, 8.43f, -4.14f, 13f, -5.81f, 15.18f)
                curveToRelative(8.49f, -4.53f, 19.88f, -1.43f, 20.48f, -2f)
                curveToRelative(0.34f, -5.25f, 1.19f, -15.71f, -5.48f, -25.89f)
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(43.43f, 41.68f)
                horizontalLineToRelative(-6.86f)
                arcToRelative(3.43f, 3.43f, 0f, false, false, 6.86f, 0f)
            }
        }.build().also { _avatar10 = it }

    private var _avatar11: ImageVector? = null

    val Avatar11: ImageVector
        get() = _avatar11 ?: ImageVector.Builder(
            name = "DoctorAvatar.Avatar11",
            defaultWidth = 80.dp,
            defaultHeight = 88.dp,
            viewportWidth = 80f,
            viewportHeight = 88f,
        ).apply {
            path(
                fill = SolidColor(Color(0xFFE8C47A))
            ) {
                moveTo(21.2f, 24f)
                curveToRelative(-2.8f, 6f, -4.2f, 15.5f, -3.2f, 24.5f)
                curveToRelative(0.6f, 5.2f, 2.8f, 8.2f, 7.5f, 8.5f)
                horizontalLineToRelative(29f)
                curveToRelative(4.7f, -0.3f, 6.9f, -3.3f, 7.5f, -8.5f)
                curveToRelative(1f, -9f, -0.4f, -18.5f, -3.2f, -24.5f)
                curveTo(56.5f, 14f, 49.5f, 7.5f, 40f, 7.5f)
                reflectiveCurveTo(23.5f, 14f, 21.2f, 24f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveTo(53.48f, 68.5f)
                lineTo(40f, 83.14f)
                lineTo(26.88f, 68.5f)
                lineToRelative(4.9f, -16.7f)
                horizontalLineToRelative(16.44f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(68.7f, 69.28f)
                arcToRelative(20.51f, 20.51f, 0f, false, false, -20.27f, -17.49f)
                horizontalLineToRelative(-0.17f)
                lineTo(40f, 83.14f)
                lineToRelative(-8.26f, -31.35f)
                horizontalLineToRelative(-0.17f)
                arcToRelative(20.49f, 20.49f, 0f, false, false, -20.26f, 17.49f)
                arcToRelative(31.35f, 31.35f, 0f, false, false, 57.39f, 0f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(50.54f, 64.64f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, 8.74f, 0f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, -8.74f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(55.03f, 52.98f)
                verticalLineToRelative(7.29f)
                moveToRelative(-30.19f, -7.29f)
                verticalLineToRelative(9.72f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19.1f, 73.39f)
                horizontalLineToRelative(-2.6f)
                verticalLineToRelative(-4.16f)
                curveToRelative(0f, -3.79f, 2.71f, -6.5f, 6f, -6.5f)
                horizontalLineTo(27f)
                arcToRelative(6f, 6f, 0f, false, true, 6f, 6f)
                verticalLineToRelative(4.7f)
                horizontalLineToRelative(-2.69f)
            }
            path(
                fill = SolidColor(Color(0xFFEAD3C1))
            ) {
                moveTo(40f, 56.49f)
                arcToRelative(9.6f, 9.6f, 0f, false, true, -5.59f, -1.8f)
                arcTo(9.3f, 9.3f, 0f, false, true, 32.68f, 53f)
                lineToRelative(-0.94f, -1.17f)
                lineTo(33.19f, 47f)
                horizontalLineToRelative(13.7f)
                lineToRelative(1.37f, 4.8f)
                lineToRelative(-1.19f, 1.38f)
                arcToRelative(9.37f, 9.37f, 0f, false, true, -4.64f, 3f)
                arcToRelative(9.2f, 9.2f, 0f, false, true, -2.43f, 0.31f)
            }
            path(
                fill = SolidColor(Color(0xFF374751)),
                fillAlpha = 0.1f
            ) {
                moveTo(32.76f, 48.42f)
                curveToRelative(0.33f, 0.26f, 0.57f, 0.43f, 0.9f, 0.66f)
                lineToRelative(0.4f, 0.27f)
                curveToRelative(0.27f, 0.18f, 0.54f, 0.34f, 0.81f, 0.5f)
                arcToRelative(14f, 14f, 0f, false, false, 1.61f, 0.8f)
                arcToRelative(11f, 11f, 0f, false, false, 1.85f, 0.59f)
                lineToRelative(0.34f, 0.06f)
                arcToRelative(3f, 3f, 0f, false, false, 0.39f, 0.06f)
                horizontalLineToRelative(2.13f)
                lineToRelative(0.36f, -0.07f)
                lineToRelative(0.36f, -0.09f)
                arcToRelative(5f, 5f, 0f, false, false, 0.52f, -0.15f)
                arcToRelative(3f, 3f, 0f, false, false, 0.41f, -0.15f)
                horizontalLineToRelative(0.14f)
                lineToRelative(0.35f, -0.14f)
                lineToRelative(0.27f, -0.12f)
                lineToRelative(0.27f, -0.12f)
                arcToRelative(11f, 11f, 0f, false, false, 1.13f, -0.7f)
                lineToRelative(0.3f, -0.17f)
                lineToRelative(0.53f, -0.35f)
                lineToRelative(0.33f, -0.22f)
                curveToRelative(0.25f, -0.17f, 0.51f, -0.36f, 0.76f, -0.56f)
                lineToRelative(0.29f, -0.23f)
                lineToRelative(0.08f, -0.06f)
                lineToRelative(-0.42f, -1.23f)
                lineToRelative(-0.73f, 0.51f)
                lineToRelative(-0.33f, 0.22f)
                curveToRelative(-0.17f, 0.12f, -0.35f, 0.23f, -0.53f, 0.34f)
                lineToRelative(-0.3f, 0.18f)
                quadToRelative(-0.54f, 0.32f, -1.08f, 0.57f)
                lineToRelative(-0.27f, 0.12f)
                lineToRelative(-0.27f, 0.12f)
                lineToRelative(-0.35f, 0.14f)
                lineToRelative(-0.14f, 0.05f)
                lineToRelative(-0.41f, 0.14f)
                lineToRelative(-0.52f, 0.16f)
                lineToRelative(-0.36f, 0.09f)
                lineToRelative(-0.36f, 0.07f)
                horizontalLineToRelative(-0.39f)
                arcToRelative(3f, 3f, 0f, false, true, -0.42f, 0f)
                horizontalLineToRelative(-1.32f)
                lineToRelative(-0.39f, -0.06f)
                lineToRelative(-0.34f, -0.07f)
                arcToRelative(11f, 11f, 0f, false, true, -1.85f, -0.58f)
                arcToRelative(14f, 14f, 0f, false, true, -1.61f, -0.81f)
                curveToRelative(-0.27f, -0.15f, -0.54f, -0.32f, -0.81f, -0.49f)
                lineToRelative(-0.4f, -0.28f)
                lineToRelative(-0.51f, -0.36f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFEAD3C1))
            ) {
                moveTo(58f, 31.49f)
                arcToRelative(1.7f, 1.7f, 0f, false, false, -0.81f, -0.2f)
                curveToRelative(0.28f, -3f, 0.44f, -12.29f, -7.85f, -16.11f)
                curveToRelative(-10f, -4.58f, -20.1f, 0.41f, -20.1f, 0.41f)
                arcToRelative(17.28f, 17.28f, 0f, false, false, -6.53f, 13.55f)
                arcToRelative(18f, 18f, 0f, false, false, 0.1f, 1.95f)
                lineToRelative(-0.21f, 0.05f)
                curveToRelative(-1.38f, 0.4f, -2f, 2.58f, -1.3f, 4.85f)
                reflectiveCurveToRelative(2.33f, 3.79f, 3.71f, 3.39f)
                arcToRelative(1.4f, 1.4f, 0f, false, false, 0.3f, -0.13f)
                curveTo(28.35f, 45.19f, 33.8f, 49.92f, 40f, 49.92f)
                reflectiveCurveTo(51.47f, 45f, 54.56f, 39.22f)
                curveToRelative(1.2f, 0.08f, 2.7f, -1f, 3.64f, -2.71f)
                curveToRelative(1.14f, -2.08f, 1.04f, -4.33f, -0.2f, -5.02f)
            }
            path(
                fill = SolidColor(Color(0xFFE8C47A))
            ) {
                moveTo(21.2f, 24f)
                curveTo(21.2f, 13.8f, 29.2f, 7.5f, 40f, 7.5f)
                reflectiveCurveTo(58.8f, 13.8f, 58.8f, 24f)
                curveTo(58.8f, 26.8f, 58.2f, 29.4f, 57.4f, 31.5f)
                curveTo(56.6f, 28.1f, 55.3f, 25.3f, 53f, 23.5f)
                curveTo(46.5f, 25.3f, 38.5f, 24.3f, 31.5f, 16.5f)
                curveTo(28f, 19.7f, 24.2f, 24.1f, 22.6f, 31.5f)
                curveTo(21.8f, 29.4f, 21.2f, 26.8f, 21.2f, 24f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(33.22f, 32.56f)
                arcToRelative(1.68f, 2.24f, 0f, true, false, 3.36f, 0f)
                arcToRelative(1.68f, 2.24f, 0f, true, false, -3.36f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(43.42f, 32.56f)
                arcToRelative(1.68f, 2.24f, 0f, true, false, 3.36f, 0f)
                arcToRelative(1.68f, 2.24f, 0f, true, false, -3.36f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(43.43f, 40.82f)
                horizontalLineToRelative(-6.86f)
                arcToRelative(3.43f, 3.43f, 0f, false, false, 6.86f, 0f)
            }
        }.build().also { _avatar11 = it }

    private var _avatar12: ImageVector? = null

    val Avatar12: ImageVector
        get() = _avatar12 ?: ImageVector.Builder(
            name = "DoctorAvatar.Avatar12",
            defaultWidth = 80.dp,
            defaultHeight = 88.dp,
            viewportWidth = 80f,
            viewportHeight = 88f,
        ).apply {
            path(
                fill = SolidColor(Color(0xFFFFFFFF))
            ) {
                moveTo(53.88f, 67.94f)
                lineTo(40f, 83f)
                lineTo(26.52f, 67.94f)
                lineToRelative(5f, -17.14f)
                horizontalLineToRelative(17f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFEAD3C1))
            ) {
                moveTo(40.17f, 53.64f)
                arcToRelative(10f, 10f, 0f, false, true, -5.72f, -1.8f)
                arcToRelative(9.6f, 9.6f, 0f, false, true, -1.81f, -1.74f)
                lineToRelative(-1f, -1.16f)
                lineToRelative(1.46f, -4.8f)
                horizontalLineToRelative(14.11f)
                lineToRelative(1.41f, 4.8f)
                lineToRelative(-1.23f, 1.38f)
                arcToRelative(9.6f, 9.6f, 0f, false, true, -4.75f, 3f)
                arcToRelative(10.2f, 10.2f, 0f, false, true, -2.47f, 0.32f)
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(69.51f, 68.75f)
                arcToRelative(21.08f, 21.08f, 0f, false, false, -20.84f, -18f)
                horizontalLineToRelative(-0.17f)
                lineTo(40f, 83f)
                lineToRelative(-8.5f, -32.23f)
                horizontalLineToRelative(-0.17f)
                arcToRelative(21.08f, 21.08f, 0f, false, false, -20.84f, 18f)
                arcToRelative(32.24f, 32.24f, 0f, false, false, 59f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(50.53f, 63.98f)
                arcToRelative(4.5f, 4.5f, 0f, true, false, 9f, 0f)
                arcToRelative(4.5f, 4.5f, 0f, true, false, -9f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(55.16f, 51.99f)
                verticalLineToRelative(7.5f)
                moveToRelative(-31.05f, -7.5f)
                verticalLineToRelative(9.99f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(18.2f, 73f)
                horizontalLineToRelative(-2.67f)
                verticalLineToRelative(-4.28f)
                curveToRelative(0f, -3.9f, 2.78f, -6.69f, 6.19f, -6.69f)
                horizontalLineToRelative(4.62f)
                arcToRelative(6.19f, 6.19f, 0f, false, true, 6.18f, 6.19f)
                verticalLineToRelative(4.83f)
                horizontalLineToRelative(-2.77f)
            }
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveToRelative(40.014f, 49.818f)
                lineToRelative(4.278f, 4.278f)
                lineToRelative(-4.278f, 4.278f)
                lineToRelative(-4.278f, -4.278f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveToRelative(43.99f, 67.97f)
                lineToRelative(-3.97f, -15.02f)
                lineToRelative(-3.97f, 15.02f)
                lineTo(40.02f, 83f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751)),
                fillAlpha = 0.1f
            ) {
                moveTo(47.44f, 47.4f)
                arcTo(12.4f, 12.4f, 0f, false, true, 42f, 48.64f)
                horizontalLineToRelative(-3.88f)
                arcToRelative(12.3f, 12.3f, 0f, false, true, -5.52f, -1.3f)
                lineToRelative(-0.44f, 1.47f)
                arcToRelative(12.36f, 12.36f, 0f, false, false, 6f, 1.52f)
                horizontalLineTo(42f)
                arcToRelative(12.06f, 12.06f, 0f, false, false, 5.83f, -1.46f)
                lineToRelative(-0.45f, -1.5f)
            }
            path(
                fill = SolidColor(Color(0xFFEAD3C1))
            ) {
                moveTo(25.8f, 24.5f)
                horizontalLineToRelative(-0.2f)
                arcToRelative(3.6f, 3.6f, 0f, false, false, -3.6f, 3.6f)
                verticalLineToRelative(1.2f)
                arcToRelative(3.6f, 3.6f, 0f, false, false, 3.6f, 3.6f)
                horizontalLineToRelative(0.2f)
                close()
                moveToRelative(28.4f, 0f)
                horizontalLineToRelative(0.2f)
                arcToRelative(3.6f, 3.6f, 0f, false, true, 3.6f, 3.6f)
                verticalLineToRelative(1.2f)
                arcToRelative(3.6f, 3.6f, 0f, false, true, -3.6f, 3.6f)
                horizontalLineToRelative(-0.2f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFEAD3C1))
            ) {
                moveTo(54.3f, 21.8f)
                verticalLineToRelative(14.27f)
                arcToRelative(12.34f, 12.34f, 0f, false, true, -12.34f, 12.34f)
                horizontalLineToRelative(-3.92f)
                arcTo(12.34f, 12.34f, 0f, false, true, 25.7f, 36.07f)
                verticalLineTo(21.8f)
                curveToRelative(0f, -6.8f, 5.4f, -11f, 14.3f, -11f)
                reflectiveCurveToRelative(14.3f, 4.2f, 14.3f, 11f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF5C463A))
            ) {
                moveTo(25.5f, 29.2f)
                lineTo(24.5f, 23.5f)
                curveTo(23.6f, 15.5f, 27.2f, 8.5f, 34.5f, 6.8f)
                curveTo(39.5f, 5.2f, 48.5f, 5.8f, 53.5f, 10.2f)
                curveTo(56.2f, 12.6f, 56.8f, 17.5f, 55.6f, 23.5f)
                lineTo(54.5f, 29.2f)
                horizontalLineToRelative(-1.5f)
                lineToRelative(0.2f, -7.7f)
                curveTo(52.6f, 18.2f, 50.5f, 16.2f, 47.2f, 15.8f)
                curveTo(41.5f, 15.2f, 35.5f, 16.5f, 31.2f, 14.5f)
                curveTo(28.8f, 16f, 27f, 18.4f, 26.8f, 21.5f)
                lineTo(27f, 29.2f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF5C463A))
            ) {
                moveTo(25.5f, 28.5f)
                verticalLineTo(36f)
                arcToRelative(12.6f, 12.6f, 0f, false, false, 12.6f, 12.6f)
                horizontalLineToRelative(3.8f)
                arcTo(12.6f, 12.6f, 0f, false, false, 54.5f, 36f)
                verticalLineToRelative(-7.5f)
                lineToRelative(-1.5f, 0.5f)
                curveToRelative(-0.4f, 4.4f, -2.4f, 7.2f, -6.2f, 7.2f)
                curveToRelative(-1f, -1.7f, -2.3f, -2f, -4.8f, -2f)
                horizontalLineToRelative(-4f)
                curveToRelative(-2.5f, 0f, -3.8f, 0.3f, -4.8f, 2f)
                curveToRelative(-3.8f, 0f, -5.8f, -2.8f, -6.2f, -7.2f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(32.98f, 27.5f)
                arcToRelative(1.62f, 2.12f, 0f, true, false, 3.24f, 0f)
                arcToRelative(1.62f, 2.12f, 0f, true, false, -3.24f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(43.78f, 27.5f)
                arcToRelative(1.62f, 2.12f, 0f, true, false, 3.24f, 0f)
                arcToRelative(1.62f, 2.12f, 0f, true, false, -3.24f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(43.53f, 37.8f)
                horizontalLineToRelative(-7.06f)
                arcToRelative(3.53f, 3.53f, 0f, false, false, 7.06f, 0f)
            }
        }.build().also { _avatar12 = it }

    private var _avatar13: ImageVector? = null

    val Avatar13: ImageVector
        get() = _avatar13 ?: ImageVector.Builder(
            name = "DoctorAvatar.Avatar13",
            defaultWidth = 80.dp,
            defaultHeight = 88.dp,
            viewportWidth = 80f,
            viewportHeight = 88f,
        ).apply {
            path(
                fill = SolidColor(Color(0xFFFFFFFF))
            ) {
                moveTo(53.88f, 67.94f)
                horizontalLineTo(26.52f)
                lineToRelative(5f, -17.14f)
                horizontalLineToRelative(17f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE8CBB4))
            ) {
                moveTo(40.17f, 53.64f)
                arcToRelative(10f, 10f, 0f, false, true, -5.72f, -1.8f)
                arcToRelative(9.6f, 9.6f, 0f, false, true, -1.81f, -1.74f)
                lineToRelative(-1f, -1.16f)
                lineToRelative(1.46f, -4.8f)
                horizontalLineToRelative(14.11f)
                lineToRelative(1.41f, 4.8f)
                lineToRelative(-1.23f, 1.38f)
                arcToRelative(9.6f, 9.6f, 0f, false, true, -4.75f, 3f)
                arcToRelative(10.2f, 10.2f, 0f, false, true, -2.47f, 0.32f)
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(69.51f, 68.75f)
                arcToRelative(21.08f, 21.08f, 0f, false, false, -20.84f, -18f)
                horizontalLineToRelative(-0.17f)
                lineTo(40f, 83f)
                lineToRelative(-8.5f, -32.23f)
                horizontalLineToRelative(-0.17f)
                arcToRelative(21.08f, 21.08f, 0f, false, false, -20.84f, 18f)
                arcToRelative(32.24f, 32.24f, 0f, false, false, 59f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(50.53f, 63.98f)
                arcToRelative(4.5f, 4.5f, 0f, true, false, 9f, 0f)
                arcToRelative(4.5f, 4.5f, 0f, true, false, -9f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(55.16f, 51.99f)
                verticalLineToRelative(7.5f)
                moveToRelative(-31.05f, -7.5f)
                verticalLineToRelative(9.99f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(18.2f, 73f)
                horizontalLineToRelative(-2.67f)
                verticalLineToRelative(-4.28f)
                curveToRelative(0f, -3.9f, 2.78f, -6.69f, 6.19f, -6.69f)
                horizontalLineToRelative(4.62f)
                arcToRelative(6.19f, 6.19f, 0f, false, true, 6.18f, 6.19f)
                verticalLineToRelative(4.83f)
                horizontalLineToRelative(-2.77f)
            }
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveToRelative(40.014f, 49.818f)
                lineToRelative(4.278f, 4.278f)
                lineToRelative(-4.278f, 4.278f)
                lineToRelative(-4.278f, -4.278f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveToRelative(43.99f, 67.97f)
                lineToRelative(-3.97f, -15.02f)
                lineToRelative(-3.97f, 15.02f)
                lineTo(40.02f, 83f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751)),
                fillAlpha = 0.1f
            ) {
                moveTo(32.14f, 48.33f)
                arcTo(14.14f, 14.14f, 0f, false, false, 40f, 50.44f)
                arcToRelative(13.9f, 13.9f, 0f, false, false, 7.84f, -2.13f)
                lineToRelative(-0.23f, -0.8f)
                arcToRelative(14.06f, 14.06f, 0f, false, true, -7.61f, 2f)
                arcToRelative(14.3f, 14.3f, 0f, false, true, -7.66f, -1.95f)
            }
            path(
                fill = SolidColor(Color(0xFFE8CBB4))
            ) {
                moveTo(55.36f, 25.76f)
                curveToRelative(1.93f, 0f, 2.4f, 0.47f, 2.4f, 2.4f)
                reflectiveCurveToRelative(-0.88f, 4.57f, -2.81f, 4.57f)
                close()
                moveToRelative(-30.67f, 0f)
                curveToRelative(-1.92f, 0f, -2.4f, 0.47f, -2.4f, 2.4f)
                reflectiveCurveToRelative(0.89f, 4.57f, 2.81f, 4.57f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE8CBB4))
            ) {
                moveTo(55.4f, 25.6f)
                curveToRelative(-0.09f, 8.8f, -1.2f, 23.88f, -15.4f, 23.88f)
                reflectiveCurveTo(24.69f, 34.4f, 24.6f, 25.6f)
                curveTo(24.6f, 14f, 30.4f, 8.4f, 40f, 8.4f)
                reflectiveCurveTo(55.4f, 14f, 55.4f, 25.6f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFC2D0D8))
            ) {
                moveTo(24.6f, 26.2f)
                curveTo(23.2f, 22f, 23.2f, 17.5f, 23.6f, 14.5f)
                curveTo(24.6f, 8.2f, 31.2f, 5.4f, 40f, 5.4f)
                reflectiveCurveTo(55.4f, 8.2f, 56.4f, 14.5f)
                curveTo(56.8f, 17.5f, 56.8f, 22f, 55.4f, 26.2f)
                curveTo(55f, 23.4f, 54.4f, 21f, 53.2f, 19.4f)
                curveTo(51.8f, 17.4f, 51f, 14.6f, 49.7f, 13.8f)
                curveTo(47.9f, 12.7f, 43.9f, 14.8f, 40f, 14.8f)
                curveTo(36.1f, 14.8f, 32.1f, 12.7f, 30.3f, 13.8f)
                curveTo(29f, 14.6f, 28.2f, 17.4f, 26.8f, 19.4f)
                curveTo(25.6f, 21f, 25f, 23.4f, 24.6f, 26.2f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(35.5f, 21.2f)
                horizontalLineToRelative(9f)
                moveToRelative(-6.8f, -3f)
                horizontalLineToRelative(4.6f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(29f, 29.25f)
                arcToRelative(4.5f, 4.5f, 0f, true, false, 9f, 0f)
                arcToRelative(4.5f, 4.5f, 0f, true, false, -9f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(42f, 29.25f)
                arcToRelative(4.5f, 4.5f, 0f, true, false, 9f, 0f)
                arcToRelative(4.5f, 4.5f, 0f, true, false, -9f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(38f, 29.25f)
                horizontalLineToRelative(4f)
                moveToRelative(-17.4f, 0f)
                horizontalLineToRelative(4.4f)
                moveToRelative(22f, 0f)
                horizontalLineToRelative(4.4f)
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(33.5f, 30.35f)
                arcToRelative(3.28f, 3.28f, 0f, false, true, -2.12f, -1.1f)
                arcToRelative(3.28f, 3.28f, 0f, false, true, 2.12f, -1.1f)
                arcToRelative(3.28f, 3.28f, 0f, false, true, 2.12f, 1.1f)
                arcToRelative(3.28f, 3.28f, 0f, false, true, -2.12f, 1.1f)
                moveToRelative(13f, 0f)
                arcToRelative(3.28f, 3.28f, 0f, false, true, -2.12f, -1.1f)
                arcToRelative(3.28f, 3.28f, 0f, false, true, 2.12f, -1.1f)
                arcToRelative(3.28f, 3.28f, 0f, false, true, 2.12f, 1.1f)
                arcToRelative(3.28f, 3.28f, 0f, false, true, -2.12f, 1.1f)
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(43.53f, 39.2f)
                horizontalLineToRelative(-7.06f)
                arcToRelative(3.53f, 3.53f, 0f, false, false, 7.06f, 0f)
            }
        }.build().also { _avatar13 = it }

    private var _avatar14: ImageVector? = null

    val Avatar14: ImageVector
        get() = _avatar14 ?: ImageVector.Builder(
            name = "DoctorAvatar.Avatar14",
            defaultWidth = 80.dp,
            defaultHeight = 88.dp,
            viewportWidth = 80f,
            viewportHeight = 88f,
        ).apply {
            path(
                fill = SolidColor(Color(0xFFF9AE7A))
            ) {
                moveTo(59.2f, 24.2f)
                curveToRelative(0f, 6.8f, -0.6f, 13.8f, -1.6f, 18.3f)
                arcToRelative(8.5f, 8.5f, 0f, false, true, -8.3f, 7f)
                horizontalLineTo(30.7f)
                arcToRelative(8.5f, 8.5f, 0f, false, true, -8.3f, -7f)
                curveToRelative(-1f, -4.5f, -1.6f, -11.5f, -1.6f, -18.3f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFFFFFFF))
            ) {
                moveTo(53.48f, 68.5f)
                lineTo(40f, 83.14f)
                lineTo(26.88f, 68.5f)
                lineToRelative(4.9f, -16.7f)
                horizontalLineToRelative(16.44f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(68.7f, 69.28f)
                arcToRelative(20.51f, 20.51f, 0f, false, false, -20.27f, -17.49f)
                horizontalLineToRelative(-0.17f)
                lineTo(40f, 83.14f)
                lineToRelative(-8.26f, -31.35f)
                horizontalLineToRelative(-0.17f)
                arcToRelative(20.49f, 20.49f, 0f, false, false, -20.26f, 17.49f)
                arcToRelative(31.35f, 31.35f, 0f, false, false, 57.39f, 0f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(50.54f, 64.64f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, 8.74f, 0f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, -8.74f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(55.03f, 52.98f)
                verticalLineToRelative(7.29f)
                moveToRelative(-30.19f, -7.29f)
                verticalLineToRelative(9.72f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19.1f, 73.39f)
                horizontalLineToRelative(-2.6f)
                verticalLineToRelative(-4.16f)
                curveToRelative(0f, -3.79f, 2.71f, -6.5f, 6f, -6.5f)
                horizontalLineTo(27f)
                arcToRelative(6f, 6f, 0f, false, true, 6f, 6f)
                verticalLineToRelative(4.7f)
                horizontalLineToRelative(-2.69f)
            }
            path(
                fill = SolidColor(Color(0xFFEAD3C1))
            ) {
                moveTo(40f, 56.49f)
                arcToRelative(9.6f, 9.6f, 0f, false, true, -5.59f, -1.8f)
                arcTo(9.3f, 9.3f, 0f, false, true, 32.68f, 53f)
                lineToRelative(-0.94f, -1.17f)
                lineTo(34f, 47f)
                horizontalLineToRelative(12f)
                lineToRelative(2.26f, 4.8f)
                lineToRelative(-1.19f, 1.38f)
                arcToRelative(9.37f, 9.37f, 0f, false, true, -4.64f, 3f)
                arcToRelative(9.2f, 9.2f, 0f, false, true, -2.43f, 0.31f)
            }
            path(
                fill = SolidColor(Color(0xFF374751)),
                fillAlpha = 0.1f
            ) {
                moveTo(33.4f, 48.6f)
                arcToRelative(11.5f, 11.5f, 0f, false, false, 13.2f, 0f)
                lineToRelative(-0.4f, -1.2f)
                arcToRelative(11f, 11f, 0f, false, true, -12.4f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFEAD3C1))
            ) {
                moveTo(55.2f, 29.5f)
                curveToRelative(0f, 10.6f, -5.4f, 20.2f, -15.2f, 20.2f)
                reflectiveCurveTo(24.8f, 40.1f, 24.8f, 29.5f)
                curveTo(24.8f, 19.5f, 31.6f, 12f, 40f, 12f)
                reflectiveCurveToRelative(15.2f, 7.5f, 15.2f, 17.5f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFF9AE7A))
            ) {
                moveTo(20.8f, 24.2f)
                curveTo(20.8f, 13.5f, 28.8f, 6.8f, 40f, 6.8f)
                reflectiveCurveTo(59.2f, 13.5f, 59.2f, 24.2f)
                curveTo(59.2f, 29.7f, 58.6f, 35.4f, 57.8f, 39f)
                curveTo(56.2f, 36.2f, 55f, 30f, 54f, 24.2f)
                curveTo(49.5f, 25.4f, 44.5f, 25f, 40f, 23.6f)
                curveTo(35.5f, 25f, 30.5f, 25.4f, 26f, 24.2f)
                curveTo(25f, 30f, 23.8f, 36.2f, 22.2f, 39f)
                curveTo(21.4f, 35.4f, 20.8f, 29.7f, 20.8f, 24.2f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(32.8f, 32.8f)
                arcToRelative(2.25f, 1.65f, 0f, false, true, 4.5f, 0f)
                moveToRelative(5.4f, 0f)
                arcToRelative(2.25f, 1.65f, 0f, false, true, 4.5f, 0f)
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(43.55f, 40.9f)
                horizontalLineToRelative(-7.1f)
                arcToRelative(3.55f, 3.55f, 0f, false, false, 7.1f, 0f)
            }
        }.build().also { _avatar14 = it }

    private var _avatar15: ImageVector? = null

    val Avatar15: ImageVector
        get() = _avatar15 ?: ImageVector.Builder(
            name = "DoctorAvatar.Avatar15",
            defaultWidth = 80.dp,
            defaultHeight = 88.dp,
            viewportWidth = 80f,
            viewportHeight = 88f,
        ).apply {
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveTo(53.85f, 67.93f)
                lineTo(39.99f, 82.99f)
                lineTo(26.5f, 67.93f)
                lineToRelative(5f, -17.16f)
                horizontalLineToRelative(17f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFEAD3C1))
            ) {
                moveTo(40.05f, 55.47f)
                arcToRelative(10f, 10f, 0f, false, true, -5.73f, -1.8f)
                arcToRelative(9.3f, 9.3f, 0f, false, true, -1.81f, -1.74f)
                lineToRelative(-1f, -1.16f)
                lineTo(33f, 46f)
                horizontalLineToRelative(14.08f)
                lineToRelative(1.42f, 4.8f)
                lineToRelative(-1.23f, 1.38f)
                arcToRelative(9.6f, 9.6f, 0f, false, true, -4.76f, 3f)
                arcToRelative(10f, 10f, 0f, false, true, -2.46f, 0.29f)
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(69.51f, 68.75f)
                arcToRelative(21.08f, 21.08f, 0f, false, false, -20.84f, -18f)
                horizontalLineToRelative(-0.17f)
                lineTo(40f, 83f)
                lineToRelative(-8.5f, -32.23f)
                horizontalLineToRelative(-0.17f)
                arcToRelative(21.08f, 21.08f, 0f, false, false, -20.84f, 18f)
                arcToRelative(32.24f, 32.24f, 0f, false, false, 59f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(50.53f, 63.98f)
                arcToRelative(4.5f, 4.5f, 0f, true, false, 9f, 0f)
                arcToRelative(4.5f, 4.5f, 0f, true, false, -9f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(55.16f, 51.99f)
                verticalLineToRelative(7.5f)
                moveToRelative(-31.05f, -7.5f)
                verticalLineToRelative(9.99f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(18.2f, 73f)
                horizontalLineToRelative(-2.67f)
                verticalLineToRelative(-4.28f)
                curveToRelative(0f, -3.9f, 2.78f, -6.69f, 6.19f, -6.69f)
                horizontalLineToRelative(4.62f)
                arcToRelative(6.19f, 6.19f, 0f, false, true, 6.18f, 6.19f)
                verticalLineToRelative(4.83f)
                horizontalLineToRelative(-2.77f)
            }
            path(
                fill = SolidColor(Color(0xFFEAD3C1))
            ) {
                moveTo(25.8f, 24.5f)
                horizontalLineToRelative(-0.2f)
                arcToRelative(3.6f, 3.6f, 0f, false, false, -3.6f, 3.6f)
                verticalLineToRelative(1.2f)
                arcToRelative(3.6f, 3.6f, 0f, false, false, 3.6f, 3.6f)
                horizontalLineToRelative(0.2f)
                close()
                moveToRelative(28.4f, 0f)
                horizontalLineToRelative(0.2f)
                arcToRelative(3.6f, 3.6f, 0f, false, true, 3.6f, 3.6f)
                verticalLineToRelative(1.2f)
                arcToRelative(3.6f, 3.6f, 0f, false, true, -3.6f, 3.6f)
                horizontalLineToRelative(-0.2f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFEAD3C1))
            ) {
                moveTo(54.3f, 21.8f)
                verticalLineToRelative(14.27f)
                arcToRelative(12.34f, 12.34f, 0f, false, true, -12.34f, 12.34f)
                horizontalLineToRelative(-3.92f)
                arcTo(12.34f, 12.34f, 0f, false, true, 25.7f, 36.07f)
                verticalLineTo(21.8f)
                curveToRelative(0f, -6.8f, 5.4f, -11f, 14.3f, -11f)
                reflectiveCurveToRelative(14.3f, 4.2f, 14.3f, 11f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751)),
                fillAlpha = 0.1f
            ) {
                moveTo(47.44f, 47.17f)
                arcTo(12.4f, 12.4f, 0f, false, true, 42f, 48.41f)
                horizontalLineToRelative(-3.88f)
                arcToRelative(12.3f, 12.3f, 0f, false, true, -5.52f, -1.3f)
                lineToRelative(-0.44f, 1.47f)
                arcToRelative(12.36f, 12.36f, 0f, false, false, 6f, 1.52f)
                horizontalLineTo(42f)
                arcToRelative(12.06f, 12.06f, 0f, false, false, 5.83f, -1.46f)
                lineToRelative(-0.45f, -1.5f)
            }
            path(
                fill = SolidColor(Color(0xFFE6C27A))
            ) {
                moveTo(25.7f, 25.2f)
                lineTo(24.5f, 20f)
                curveTo(24f, 13.5f, 26.8f, 8.2f, 32f, 6.8f)
                curveTo(36.8f, 4f, 46.5f, 3.6f, 52.8f, 7.8f)
                curveTo(56.2f, 10f, 56.6f, 15.2f, 55.5f, 20.5f)
                lineTo(54.3f, 25.2f)
                lineTo(53f, 19.2f)
                curveTo(52.4f, 15.8f, 50.2f, 14f, 46.8f, 14f)
                curveTo(41.8f, 14f, 37.5f, 16f, 32.5f, 16f)
                curveTo(29f, 16f, 27.4f, 17.4f, 27f, 19.8f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(32.88f, 28f)
                arcToRelative(1.72f, 2.24f, 0f, true, false, 3.44f, 0f)
                arcToRelative(1.72f, 2.24f, 0f, true, false, -3.44f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(43.68f, 28f)
                arcToRelative(1.72f, 2.24f, 0f, true, false, 3.44f, 0f)
                arcToRelative(1.72f, 2.24f, 0f, true, false, -3.44f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(43.8f, 38f)
                horizontalLineToRelative(-7.6f)
                arcToRelative(3.8f, 3.8f, 0f, false, false, 7.6f, 0f)
            }
        }.build().also { _avatar15 = it }

    private var _avatar16: ImageVector? = null

    val Avatar16: ImageVector
        get() = _avatar16 ?: ImageVector.Builder(
            name = "DoctorAvatar.Avatar16",
            defaultWidth = 80.dp,
            defaultHeight = 88.dp,
            viewportWidth = 80f,
            viewportHeight = 88f,
        ).apply {
            path(
                fill = SolidColor(Color(0xFF4A423E))
            ) {
                moveTo(21.8f, 24.5f)
                curveToRelative(-0.4f, 8.5f, -0.2f, 15.8f, 1.6f, 19.8f)
                curveToRelative(1.4f, 3.2f, 5f, 4.4f, 9.2f, 4.4f)
                horizontalLineToRelative(14.8f)
                curveToRelative(4.2f, 0f, 7.8f, -1.2f, 9.2f, -4.4f)
                curveToRelative(1.8f, -4f, 2f, -11.3f, 1.6f, -19.8f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveTo(53.48f, 68.5f)
                lineTo(40f, 83.14f)
                lineTo(26.88f, 68.5f)
                lineToRelative(4.9f, -16.7f)
                horizontalLineToRelative(16.44f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(68.7f, 69.28f)
                arcToRelative(20.51f, 20.51f, 0f, false, false, -20.27f, -17.49f)
                horizontalLineToRelative(-0.17f)
                lineTo(40f, 83.14f)
                lineToRelative(-8.26f, -31.35f)
                horizontalLineToRelative(-0.17f)
                arcToRelative(20.49f, 20.49f, 0f, false, false, -20.26f, 17.49f)
                arcToRelative(31.35f, 31.35f, 0f, false, false, 57.39f, 0f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(50.54f, 64.64f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, 8.74f, 0f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, -8.74f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(55.03f, 52.98f)
                verticalLineToRelative(7.29f)
                moveToRelative(-30.19f, -7.29f)
                verticalLineToRelative(9.72f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19.1f, 73.39f)
                horizontalLineToRelative(-2.6f)
                verticalLineToRelative(-4.16f)
                curveToRelative(0f, -3.79f, 2.71f, -6.5f, 6f, -6.5f)
                horizontalLineTo(27f)
                arcToRelative(6f, 6f, 0f, false, true, 6f, 6f)
                verticalLineToRelative(4.7f)
                horizontalLineToRelative(-2.69f)
            }
            path(
                fill = SolidColor(Color(0xFFE6C6AD))
            ) {
                moveTo(40f, 56.49f)
                arcToRelative(9.6f, 9.6f, 0f, false, true, -5.59f, -1.8f)
                arcTo(9.3f, 9.3f, 0f, false, true, 32.68f, 53f)
                lineToRelative(-0.94f, -1.17f)
                lineTo(33.19f, 47f)
                horizontalLineToRelative(13.7f)
                lineToRelative(1.37f, 4.8f)
                lineToRelative(-1.19f, 1.38f)
                arcToRelative(9.37f, 9.37f, 0f, false, true, -4.64f, 3f)
                arcToRelative(9.2f, 9.2f, 0f, false, true, -2.43f, 0.31f)
            }
            path(
                fill = SolidColor(Color(0xFF374751)),
                fillAlpha = 0.1f
            ) {
                moveTo(32.76f, 48.42f)
                arcToRelative(12f, 12f, 0f, false, false, 14.48f, 0f)
                lineToRelative(-0.42f, -1.23f)
                arcToRelative(11.5f, 11.5f, 0f, false, true, -13.64f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE6C6AD))
            ) {
                moveTo(58f, 31.49f)
                arcToRelative(1.7f, 1.7f, 0f, false, false, -0.81f, -0.2f)
                curveToRelative(0.28f, -3f, 0.44f, -12.29f, -7.85f, -16.11f)
                curveToRelative(-10f, -4.58f, -20.1f, 0.41f, -20.1f, 0.41f)
                arcToRelative(17.28f, 17.28f, 0f, false, false, -6.53f, 13.55f)
                arcToRelative(18f, 18f, 0f, false, false, 0.1f, 1.95f)
                lineToRelative(-0.21f, 0.05f)
                curveToRelative(-1.38f, 0.4f, -2f, 2.58f, -1.3f, 4.85f)
                reflectiveCurveToRelative(2.33f, 3.79f, 3.71f, 3.39f)
                arcToRelative(1.4f, 1.4f, 0f, false, false, 0.3f, -0.13f)
                curveTo(28.35f, 45.19f, 33.8f, 49.92f, 40f, 49.92f)
                reflectiveCurveTo(51.47f, 45f, 54.56f, 39.22f)
                curveToRelative(1.2f, 0.08f, 2.7f, -1f, 3.64f, -2.71f)
                curveToRelative(1.14f, -2.08f, 1.04f, -4.33f, -0.2f, -5.02f)
            }
            path(
                fill = SolidColor(Color(0xFF4A423E))
            ) {
                moveTo(21.8f, 24.5f)
                curveTo(21.8f, 13.6f, 29.5f, 7.4f, 40f, 7.4f)
                reflectiveCurveTo(58.2f, 13.6f, 58.2f, 24.5f)
                curveTo(58.2f, 27f, 57.9f, 29.5f, 57.3f, 31.3f)
                curveTo(56.7f, 27.9f, 55.5f, 24.7f, 52.8f, 22.8f)
                curveTo(47.4f, 22f, 41.2f, 21.2f, 36f, 17.2f)
                curveTo(32.6f, 20f, 29.2f, 21.6f, 26.2f, 23.2f)
                curveTo(24.2f, 25.4f, 23.3f, 28.2f, 22.7f, 31.3f)
                curveTo(22.1f, 29.5f, 21.8f, 27f, 21.8f, 24.5f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(47f, 35.58f)
                horizontalLineToRelative(-2.3f)
                arcToRelative(2.67f, 2.67f, 0f, false, true, -2.61f, -2.12f)
                lineToRelative(-1f, -4.77f)
                horizontalLineToRelative(9.6f)
                lineToRelative(-1.08f, 4.8f)
                arcTo(2.67f, 2.67f, 0f, false, true, 47f, 35.58f)
                moveToRelative(-11.7f, 0f)
                horizontalLineTo(33f)
                arcToRelative(2.67f, 2.67f, 0f, false, true, -2.61f, -2.09f)
                lineToRelative(-1.08f, -4.8f)
                horizontalLineToRelative(9.6f)
                lineToRelative(-1f, 4.77f)
                arcToRelative(2.67f, 2.67f, 0f, false, true, -2.61f, 2.12f)
                moveTo(22.69f, 28.69f)
                horizontalLineToRelative(34.62f)
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(34.1f, 33.05f)
                arcToRelative(3.1f, 3.1f, 0f, false, true, -2f, -1.05f)
                arcToRelative(3.1f, 3.1f, 0f, false, true, 2f, -1.05f)
                arcToRelative(3.1f, 3.1f, 0f, false, true, 2f, 1.05f)
                arcToRelative(3.1f, 3.1f, 0f, false, true, -2f, 1.05f)
                moveToRelative(11.8f, 0f)
                arcToRelative(3.1f, 3.1f, 0f, false, true, -2f, -1.05f)
                arcToRelative(3.1f, 3.1f, 0f, false, true, 2f, -1.05f)
                arcToRelative(3.1f, 3.1f, 0f, false, true, 2f, 1.05f)
                arcToRelative(3.1f, 3.1f, 0f, false, true, -2f, 1.05f)
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(43.43f, 40.9f)
                horizontalLineToRelative(-6.86f)
                arcToRelative(3.43f, 3.43f, 0f, false, false, 6.86f, 0f)
            }
        }.build().also { _avatar16 = it }

    private var _avatar17: ImageVector? = null

    val Avatar17: ImageVector
        get() = _avatar17 ?: ImageVector.Builder(
            name = "DoctorAvatar.Avatar17",
            defaultWidth = 80.dp,
            defaultHeight = 88.dp,
            viewportWidth = 80f,
            viewportHeight = 88f,
        ).apply {
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveTo(53.85f, 67.93f)
                lineTo(39.99f, 82.99f)
                lineTo(26.5f, 67.93f)
                lineToRelative(5f, -17.16f)
                horizontalLineToRelative(17f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFDFB899))
            ) {
                moveTo(40.05f, 55.47f)
                arcToRelative(10f, 10f, 0f, false, true, -5.73f, -1.8f)
                arcToRelative(9.3f, 9.3f, 0f, false, true, -1.81f, -1.74f)
                lineToRelative(-1f, -1.16f)
                lineTo(33f, 46f)
                horizontalLineToRelative(14.08f)
                lineToRelative(1.42f, 4.8f)
                lineToRelative(-1.23f, 1.38f)
                arcToRelative(9.6f, 9.6f, 0f, false, true, -4.76f, 3f)
                arcToRelative(10f, 10f, 0f, false, true, -2.46f, 0.29f)
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(69.51f, 68.75f)
                arcToRelative(21.08f, 21.08f, 0f, false, false, -20.84f, -18f)
                horizontalLineToRelative(-0.17f)
                lineTo(40f, 83f)
                lineToRelative(-8.5f, -32.23f)
                horizontalLineToRelative(-0.17f)
                arcToRelative(21.08f, 21.08f, 0f, false, false, -20.84f, 18f)
                arcToRelative(32.24f, 32.24f, 0f, false, false, 59f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(50.53f, 63.98f)
                arcToRelative(4.5f, 4.5f, 0f, true, false, 9f, 0f)
                arcToRelative(4.5f, 4.5f, 0f, true, false, -9f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(55.16f, 51.99f)
                verticalLineToRelative(7.5f)
                moveToRelative(-31.05f, -7.5f)
                verticalLineToRelative(9.99f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(18.2f, 73f)
                horizontalLineToRelative(-2.67f)
                verticalLineToRelative(-4.28f)
                curveToRelative(0f, -3.9f, 2.78f, -6.69f, 6.19f, -6.69f)
                horizontalLineToRelative(4.62f)
                arcToRelative(6.19f, 6.19f, 0f, false, true, 6.18f, 6.19f)
                verticalLineToRelative(4.83f)
                horizontalLineToRelative(-2.77f)
            }
            path(
                fill = SolidColor(Color(0xFFDFB899))
            ) {
                moveTo(25.8f, 24.5f)
                horizontalLineToRelative(-0.2f)
                arcToRelative(3.6f, 3.6f, 0f, false, false, -3.6f, 3.6f)
                verticalLineToRelative(1.2f)
                arcToRelative(3.6f, 3.6f, 0f, false, false, 3.6f, 3.6f)
                horizontalLineToRelative(0.2f)
                close()
                moveToRelative(28.4f, 0f)
                horizontalLineToRelative(0.2f)
                arcToRelative(3.6f, 3.6f, 0f, false, true, 3.6f, 3.6f)
                verticalLineToRelative(1.2f)
                arcToRelative(3.6f, 3.6f, 0f, false, true, -3.6f, 3.6f)
                horizontalLineToRelative(-0.2f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFDFB899))
            ) {
                moveTo(54.3f, 21.8f)
                verticalLineToRelative(14.27f)
                arcToRelative(12.34f, 12.34f, 0f, false, true, -12.34f, 12.34f)
                horizontalLineToRelative(-3.92f)
                arcTo(12.34f, 12.34f, 0f, false, true, 25.7f, 36.07f)
                verticalLineTo(21.8f)
                curveToRelative(0f, -6.8f, 5.4f, -11f, 14.3f, -11f)
                reflectiveCurveToRelative(14.3f, 4.2f, 14.3f, 11f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751)),
                fillAlpha = 0.1f
            ) {
                moveTo(47.44f, 47.17f)
                arcTo(12.4f, 12.4f, 0f, false, true, 42f, 48.41f)
                horizontalLineToRelative(-3.88f)
                arcToRelative(12.3f, 12.3f, 0f, false, true, -5.52f, -1.3f)
                lineToRelative(-0.44f, 1.47f)
                arcToRelative(12.36f, 12.36f, 0f, false, false, 6f, 1.52f)
                horizontalLineTo(42f)
                arcToRelative(12.06f, 12.06f, 0f, false, false, 5.83f, -1.46f)
                lineToRelative(-0.45f, -1.5f)
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(25.7f, 25.6f)
                curveTo(24f, 23f, 23.2f, 18.8f, 24.2f, 14.8f)
                curveTo(25f, 11.4f, 27.6f, 8.2f, 31.8f, 7.2f)
                curveTo(35.5f, 4.8f, 42.8f, 4.4f, 47.6f, 6.8f)
                curveTo(52.4f, 7.4f, 55.6f, 10.8f, 56f, 15.2f)
                curveTo(56.8f, 19f, 56f, 23f, 54.3f, 25.6f)
                lineTo(53f, 20f)
                curveTo(52.2f, 16.8f, 50f, 14.8f, 46.8f, 15.2f)
                curveTo(43.4f, 15.6f, 40.4f, 13.6f, 36.2f, 14.8f)
                curveTo(32.6f, 15.8f, 28.4f, 15.6f, 27f, 19.8f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(32.4f, 28.4f)
                arcToRelative(2.25f, 1.65f, 0f, false, true, 4.5f, 0f)
                moveToRelative(6.2f, 0f)
                arcToRelative(2.25f, 1.65f, 0f, false, true, 4.5f, 0f)
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(43.53f, 37.3f)
                horizontalLineToRelative(-7.06f)
                arcToRelative(3.53f, 3.53f, 0f, false, false, 7.06f, 0f)
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(40f, 34.4f)
                curveToRelative(-2.6f, 0f, -5.2f, 1.2f, -6f, 3.2f)
                curveToRelative(-0.2f, 0.5f, 0.2f, 0.9f, 0.8f, 0.8f)
                curveToRelative(1.6f, -0.3f, 3.4f, -0.6f, 5.2f, -0.6f)
                reflectiveCurveToRelative(3.6f, 0.3f, 5.2f, 0.6f)
                curveToRelative(0.6f, 0.1f, 1f, -0.3f, 0.8f, -0.8f)
                curveToRelative(-0.8f, -2f, -3.4f, -3.2f, -6f, -3.2f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(37f, 44.1f)
                curveToRelative(1.8f, 0.6f, 4.2f, 0.6f, 6f, 0f)
                curveToRelative(-0.4f, 1.8f, -1.6f, 2.8f, -3f, 2.8f)
                reflectiveCurveToRelative(-2.6f, -1f, -3f, -2.8f)
                close()
            }
        }.build().also { _avatar17 = it }

    private var _avatar18: ImageVector? = null

    val Avatar18: ImageVector
        get() = _avatar18 ?: ImageVector.Builder(
            name = "DoctorAvatar.Avatar18",
            defaultWidth = 80.dp,
            defaultHeight = 88.dp,
            viewportWidth = 80f,
            viewportHeight = 88f,
        ).apply {
            path(
                fill = SolidColor(Color(0xFFC2D0D8))
            ) {
                moveTo(59.4f, 25f)
                curveToRelative(2.4f, 2.5f, 2.8f, 6.4f, 1f, 9.8f)
                curveToRelative(1.4f, 3.4f, 0.2f, 7.2f, -2.8f, 9f)
                curveToRelative(-2.4f, 1.5f, -5.8f, 1.4f, -8.4f, 0.4f)
                horizontalLineTo(30.8f)
                curveToRelative(-2.6f, 1f, -6f, 1.1f, -8.4f, -0.4f)
                curveToRelative(-3f, -1.8f, -4.2f, -5.6f, -2.8f, -9f)
                curveToRelative(-1.8f, -3.4f, -1.4f, -7.3f, 1f, -9.8f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFFFFFFF))
            ) {
                moveTo(53.48f, 68.5f)
                lineTo(40f, 83.14f)
                lineTo(26.88f, 68.5f)
                lineToRelative(4.9f, -16.7f)
                horizontalLineToRelative(16.44f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(68.7f, 69.28f)
                arcToRelative(20.51f, 20.51f, 0f, false, false, -20.27f, -17.49f)
                horizontalLineToRelative(-0.17f)
                lineTo(40f, 83.14f)
                lineToRelative(-8.26f, -31.35f)
                horizontalLineToRelative(-0.17f)
                arcToRelative(20.49f, 20.49f, 0f, false, false, -20.26f, 17.49f)
                arcToRelative(31.35f, 31.35f, 0f, false, false, 57.39f, 0f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(50.54f, 64.64f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, 8.74f, 0f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, -8.74f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(55.03f, 52.98f)
                verticalLineToRelative(7.29f)
                moveToRelative(-30.19f, -7.29f)
                verticalLineToRelative(9.72f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19.1f, 73.39f)
                horizontalLineToRelative(-2.6f)
                verticalLineToRelative(-4.16f)
                curveToRelative(0f, -3.79f, 2.71f, -6.5f, 6f, -6.5f)
                horizontalLineTo(27f)
                arcToRelative(6f, 6f, 0f, false, true, 6f, 6f)
                verticalLineToRelative(4.7f)
                horizontalLineToRelative(-2.69f)
            }
            path(
                fill = SolidColor(Color(0xFFEAD3C1))
            ) {
                moveTo(40f, 56.49f)
                arcToRelative(9.6f, 9.6f, 0f, false, true, -5.59f, -1.8f)
                arcTo(9.3f, 9.3f, 0f, false, true, 32.68f, 53f)
                lineToRelative(-0.94f, -1.17f)
                lineTo(33.19f, 47f)
                horizontalLineToRelative(13.7f)
                lineToRelative(1.37f, 4.8f)
                lineToRelative(-1.19f, 1.38f)
                arcToRelative(9.37f, 9.37f, 0f, false, true, -4.64f, 3f)
                arcToRelative(9.2f, 9.2f, 0f, false, true, -2.43f, 0.31f)
            }
            path(
                fill = SolidColor(Color(0xFF374751)),
                fillAlpha = 0.1f
            ) {
                moveTo(32.76f, 48.42f)
                curveToRelative(0.33f, 0.26f, 0.57f, 0.43f, 0.9f, 0.66f)
                lineToRelative(0.4f, 0.27f)
                curveToRelative(0.27f, 0.18f, 0.54f, 0.34f, 0.81f, 0.5f)
                arcToRelative(14f, 14f, 0f, false, false, 1.61f, 0.8f)
                arcToRelative(11f, 11f, 0f, false, false, 1.85f, 0.59f)
                lineToRelative(0.34f, 0.06f)
                arcToRelative(3f, 3f, 0f, false, false, 0.39f, 0.06f)
                horizontalLineToRelative(2.13f)
                lineToRelative(0.36f, -0.07f)
                lineToRelative(0.36f, -0.09f)
                arcToRelative(5f, 5f, 0f, false, false, 0.52f, -0.15f)
                arcToRelative(3f, 3f, 0f, false, false, 0.41f, -0.15f)
                horizontalLineToRelative(0.14f)
                lineToRelative(0.35f, -0.14f)
                lineToRelative(0.27f, -0.12f)
                lineToRelative(0.27f, -0.12f)
                arcToRelative(11f, 11f, 0f, false, false, 1.13f, -0.7f)
                lineToRelative(0.3f, -0.17f)
                lineToRelative(0.53f, -0.35f)
                lineToRelative(0.33f, -0.22f)
                curveToRelative(0.25f, -0.17f, 0.51f, -0.36f, 0.76f, -0.56f)
                lineToRelative(0.29f, -0.23f)
                lineToRelative(0.08f, -0.06f)
                lineToRelative(-0.42f, -1.23f)
                lineToRelative(-0.73f, 0.51f)
                lineToRelative(-0.33f, 0.22f)
                curveToRelative(-0.17f, 0.12f, -0.35f, 0.23f, -0.53f, 0.34f)
                lineToRelative(-0.3f, 0.18f)
                quadToRelative(-0.54f, 0.32f, -1.08f, 0.57f)
                lineToRelative(-0.27f, 0.12f)
                lineToRelative(-0.27f, 0.12f)
                lineToRelative(-0.35f, 0.14f)
                lineToRelative(-0.14f, 0.05f)
                lineToRelative(-0.41f, 0.14f)
                lineToRelative(-0.52f, 0.16f)
                lineToRelative(-0.36f, 0.09f)
                lineToRelative(-0.36f, 0.07f)
                horizontalLineToRelative(-0.39f)
                arcToRelative(3f, 3f, 0f, false, true, -0.42f, 0f)
                horizontalLineToRelative(-1.32f)
                lineToRelative(-0.39f, -0.06f)
                lineToRelative(-0.34f, -0.07f)
                arcToRelative(11f, 11f, 0f, false, true, -1.85f, -0.58f)
                arcToRelative(14f, 14f, 0f, false, true, -1.61f, -0.81f)
                curveToRelative(-0.27f, -0.15f, -0.54f, -0.32f, -0.81f, -0.49f)
                lineToRelative(-0.4f, -0.28f)
                lineToRelative(-0.51f, -0.36f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFEAD3C1))
            ) {
                moveTo(58f, 31.49f)
                arcToRelative(1.7f, 1.7f, 0f, false, false, -0.81f, -0.2f)
                curveToRelative(0.28f, -3f, 0.44f, -12.29f, -7.85f, -16.11f)
                curveToRelative(-10f, -4.58f, -20.1f, 0.41f, -20.1f, 0.41f)
                arcToRelative(17.28f, 17.28f, 0f, false, false, -6.53f, 13.55f)
                arcToRelative(18f, 18f, 0f, false, false, 0.1f, 1.95f)
                lineToRelative(-0.21f, 0.05f)
                curveToRelative(-1.38f, 0.4f, -2f, 2.58f, -1.3f, 4.85f)
                reflectiveCurveToRelative(2.33f, 3.79f, 3.71f, 3.39f)
                arcToRelative(1.4f, 1.4f, 0f, false, false, 0.3f, -0.13f)
                curveTo(28.35f, 45.19f, 33.8f, 49.92f, 40f, 49.92f)
                reflectiveCurveTo(51.47f, 45f, 54.56f, 39.22f)
                curveToRelative(1.2f, 0.08f, 2.7f, -1f, 3.64f, -2.71f)
                curveToRelative(1.14f, -2.08f, 1.04f, -4.33f, -0.2f, -5.02f)
            }
            path(
                fill = SolidColor(Color(0xFFC2D0D8))
            ) {
                moveTo(20.6f, 25f)
                curveTo(19f, 19.8f, 20.8f, 13.8f, 25.6f, 11.2f)
                curveTo(28f, 6.8f, 34f, 5.2f, 40f, 6f)
                curveTo(46f, 5.2f, 52f, 6.8f, 54.4f, 11.2f)
                curveTo(59.2f, 13.8f, 61f, 19.8f, 59.4f, 25f)
                curveTo(58.8f, 27.6f, 58.2f, 30.2f, 57.2f, 32f)
                curveTo(56.2f, 27.2f, 54.2f, 23.6f, 50.8f, 22f)
                curveTo(45.6f, 21.6f, 40f, 20.4f, 35.2f, 17.4f)
                curveTo(31.6f, 20f, 28f, 21.6f, 25.6f, 24.2f)
                curveTo(24f, 26.6f, 23.4f, 29.4f, 22.8f, 32f)
                curveTo(21.8f, 30.2f, 21.2f, 27.6f, 20.6f, 25f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(33.35f, 32.56f)
                arcToRelative(1.65f, 2.21f, 0f, true, false, 3.3f, 0f)
                arcToRelative(1.65f, 2.21f, 0f, true, false, -3.3f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(43.35f, 32.56f)
                arcToRelative(1.65f, 2.21f, 0f, true, false, 3.3f, 0f)
                arcToRelative(1.65f, 2.21f, 0f, true, false, -3.3f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(43.43f, 40.82f)
                horizontalLineToRelative(-6.86f)
                arcToRelative(3.43f, 3.43f, 0f, false, false, 6.86f, 0f)
            }
        }.build().also { _avatar18 = it }

    private var _avatar19: ImageVector? = null

    val Avatar19: ImageVector
        get() = _avatar19 ?: ImageVector.Builder(
            name = "DoctorAvatar.Avatar19",
            defaultWidth = 80.dp,
            defaultHeight = 88.dp,
            viewportWidth = 80f,
            viewportHeight = 88f,
        ).apply {
            path(
                fill = SolidColor(Color(0xFFFFFFFF))
            ) {
                moveTo(53.88f, 67.94f)
                horizontalLineTo(26.52f)
                lineToRelative(5f, -17.14f)
                horizontalLineToRelative(17f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFF0DCCB))
            ) {
                moveTo(40.17f, 53.64f)
                arcToRelative(10f, 10f, 0f, false, true, -5.72f, -1.8f)
                arcToRelative(9.6f, 9.6f, 0f, false, true, -1.81f, -1.74f)
                lineToRelative(-1f, -1.16f)
                lineToRelative(1.46f, -4.8f)
                horizontalLineToRelative(14.11f)
                lineToRelative(1.41f, 4.8f)
                lineToRelative(-1.23f, 1.38f)
                arcToRelative(9.6f, 9.6f, 0f, false, true, -4.75f, 3f)
                arcToRelative(10.2f, 10.2f, 0f, false, true, -2.47f, 0.32f)
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(69.51f, 68.75f)
                arcToRelative(21.08f, 21.08f, 0f, false, false, -20.84f, -18f)
                horizontalLineToRelative(-0.17f)
                lineTo(40f, 83f)
                lineToRelative(-8.5f, -32.23f)
                horizontalLineToRelative(-0.17f)
                arcToRelative(21.08f, 21.08f, 0f, false, false, -20.84f, 18f)
                arcToRelative(32.24f, 32.24f, 0f, false, false, 59f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(50.53f, 63.98f)
                arcToRelative(4.5f, 4.5f, 0f, true, false, 9f, 0f)
                arcToRelative(4.5f, 4.5f, 0f, true, false, -9f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(55.16f, 51.99f)
                verticalLineToRelative(7.5f)
                moveToRelative(-31.05f, -7.5f)
                verticalLineToRelative(9.99f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(18.2f, 73f)
                horizontalLineToRelative(-2.67f)
                verticalLineToRelative(-4.28f)
                curveToRelative(0f, -3.9f, 2.78f, -6.69f, 6.19f, -6.69f)
                horizontalLineToRelative(4.62f)
                arcToRelative(6.19f, 6.19f, 0f, false, true, 6.18f, 6.19f)
                verticalLineToRelative(4.83f)
                horizontalLineToRelative(-2.77f)
            }
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveToRelative(40.014f, 49.818f)
                lineToRelative(4.278f, 4.278f)
                lineToRelative(-4.278f, 4.278f)
                lineToRelative(-4.278f, -4.278f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveToRelative(43.99f, 67.97f)
                lineToRelative(-3.97f, -15.02f)
                lineToRelative(-3.97f, 15.02f)
                lineTo(40.02f, 83f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFF0DCCB))
            ) {
                moveTo(55.36f, 25.76f)
                curveToRelative(1.93f, 0f, 2.4f, 0.47f, 2.4f, 2.4f)
                reflectiveCurveToRelative(-0.88f, 4.57f, -2.81f, 4.57f)
                close()
                moveToRelative(-30.67f, 0f)
                curveToRelative(-1.92f, 0f, -2.4f, 0.47f, -2.4f, 2.4f)
                reflectiveCurveToRelative(0.89f, 4.57f, 2.81f, 4.57f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFF0DCCB))
            ) {
                moveTo(55.4f, 25.6f)
                curveToRelative(-0.09f, 8.8f, -1.2f, 23.88f, -15.4f, 23.88f)
                reflectiveCurveTo(24.69f, 34.4f, 24.6f, 25.6f)
                verticalLineTo(23.5f)
                arcToRelative(15.4f, 14.8f, 0f, false, true, 30.8f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFD98A57))
            ) {
                moveTo(55.2f, 30.2f)
                curveTo(55.4f, 39.2f, 54.4f, 50.5f, 40f, 50.5f)
                reflectiveCurveTo(24.6f, 39.2f, 24.8f, 30.2f)
                curveTo(25.6f, 34.2f, 28.2f, 37.2f, 32f, 37.6f)
                curveTo(33.4f, 35.8f, 35.6f, 35.4f, 38f, 35.4f)
                horizontalLineToRelative(4f)
                curveTo(44.4f, 35.4f, 46.6f, 35.8f, 48f, 37.6f)
                curveTo(51.8f, 37.2f, 54.4f, 34.2f, 55.2f, 30.2f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(30.8f, 25.6f)
                horizontalLineToRelative(5.4f)
                arcToRelative(2.2f, 2.2f, 0f, false, true, 2.2f, 2.2f)
                verticalLineToRelative(2.6f)
                arcToRelative(2.2f, 2.2f, 0f, false, true, -2.2f, 2.2f)
                horizontalLineToRelative(-5.4f)
                arcToRelative(2.2f, 2.2f, 0f, false, true, -2.2f, -2.2f)
                verticalLineToRelative(-2.6f)
                arcToRelative(2.2f, 2.2f, 0f, false, true, 2.2f, -2.2f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(43.8f, 25.6f)
                horizontalLineToRelative(5.4f)
                arcToRelative(2.2f, 2.2f, 0f, false, true, 2.2f, 2.2f)
                verticalLineToRelative(2.6f)
                arcToRelative(2.2f, 2.2f, 0f, false, true, -2.2f, 2.2f)
                horizontalLineToRelative(-5.4f)
                arcToRelative(2.2f, 2.2f, 0f, false, true, -2.2f, -2.2f)
                verticalLineToRelative(-2.6f)
                arcToRelative(2.2f, 2.2f, 0f, false, true, 2.2f, -2.2f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(38.4f, 28.4f)
                horizontalLineToRelative(3.2f)
                moveToRelative(-17f, 0f)
                horizontalLineToRelative(4f)
                moveToRelative(22.8f, 0f)
                horizontalLineToRelative(4f)
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(31.88f, 29.1f)
                arcToRelative(1.62f, 2.12f, 0f, true, false, 3.24f, 0f)
                arcToRelative(1.62f, 2.12f, 0f, true, false, -3.24f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(44.88f, 29.1f)
                arcToRelative(1.62f, 2.12f, 0f, true, false, 3.24f, 0f)
                arcToRelative(1.62f, 2.12f, 0f, true, false, -3.24f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(43.53f, 39f)
                horizontalLineToRelative(-7.06f)
                arcToRelative(3.53f, 3.53f, 0f, false, false, 7.06f, 0f)
            }
        }.build().also { _avatar19 = it }

    private var _avatar20: ImageVector? = null

    val Avatar20: ImageVector
        get() = _avatar20 ?: ImageVector.Builder(
            name = "DoctorAvatar.Avatar20",
            defaultWidth = 80.dp,
            defaultHeight = 88.dp,
            viewportWidth = 80f,
            viewportHeight = 88f,
        ).apply {
            path(
                fill = SolidColor(Color(0xFF6B4F3F))
            ) {
                moveTo(20.6f, 24.5f)
                curveTo(19.2f, 35f, 18.2f, 46f, 18f, 56.5f)
                curveToRelative(2f, 2.2f, 5.5f, 3.5f, 10f, 3.5f)
                horizontalLineToRelative(24f)
                curveToRelative(4.5f, 0f, 8f, -1.3f, 10f, -3.5f)
                curveToRelative(-0.2f, -10.5f, -1.2f, -21.5f, -2.6f, -32f)
                curveTo(57.2f, 13.2f, 49.8f, 6.8f, 40f, 6.8f)
                reflectiveCurveTo(22.8f, 13.2f, 20.6f, 24.5f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveTo(53.48f, 68.5f)
                lineTo(40f, 83.14f)
                lineTo(26.88f, 68.5f)
                lineToRelative(4.9f, -16.7f)
                horizontalLineToRelative(16.44f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(68.7f, 69.28f)
                arcToRelative(20.51f, 20.51f, 0f, false, false, -20.27f, -17.49f)
                horizontalLineToRelative(-0.17f)
                lineTo(40f, 83.14f)
                lineToRelative(-8.26f, -31.35f)
                horizontalLineToRelative(-0.17f)
                arcToRelative(20.49f, 20.49f, 0f, false, false, -20.26f, 17.49f)
                arcToRelative(31.35f, 31.35f, 0f, false, false, 57.39f, 0f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(50.54f, 64.64f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, 8.74f, 0f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, -8.74f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(55.03f, 52.98f)
                verticalLineToRelative(7.29f)
                moveToRelative(-30.19f, -7.29f)
                verticalLineToRelative(9.72f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19.1f, 73.39f)
                horizontalLineToRelative(-2.6f)
                verticalLineToRelative(-4.16f)
                curveToRelative(0f, -3.79f, 2.71f, -6.5f, 6f, -6.5f)
                horizontalLineTo(27f)
                arcToRelative(6f, 6f, 0f, false, true, 6f, 6f)
                verticalLineToRelative(4.7f)
                horizontalLineToRelative(-2.69f)
            }
            path(
                fill = SolidColor(Color(0xFFEAD3C1))
            ) {
                moveTo(40f, 56.49f)
                arcToRelative(9.6f, 9.6f, 0f, false, true, -5.59f, -1.8f)
                arcTo(9.3f, 9.3f, 0f, false, true, 32.68f, 53f)
                lineToRelative(-0.94f, -1.17f)
                lineTo(34f, 47f)
                horizontalLineToRelative(12f)
                lineToRelative(2.26f, 4.8f)
                lineToRelative(-1.19f, 1.38f)
                arcToRelative(9.37f, 9.37f, 0f, false, true, -4.64f, 3f)
                arcToRelative(9.2f, 9.2f, 0f, false, true, -2.43f, 0.31f)
            }
            path(
                fill = SolidColor(Color(0xFF374751)),
                fillAlpha = 0.1f
            ) {
                moveTo(33.4f, 48.6f)
                arcToRelative(11.5f, 11.5f, 0f, false, false, 13.2f, 0f)
                lineToRelative(-0.4f, -1.2f)
                arcToRelative(11f, 11f, 0f, false, true, -12.4f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFEAD3C1))
            ) {
                moveTo(55.2f, 29.5f)
                curveToRelative(0f, 10.6f, -5.4f, 20.2f, -15.2f, 20.2f)
                reflectiveCurveTo(24.8f, 40.1f, 24.8f, 29.5f)
                curveTo(24.8f, 19.5f, 31.6f, 12f, 40f, 12f)
                reflectiveCurveToRelative(15.2f, 7.5f, 15.2f, 17.5f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF6B4F3F))
            ) {
                moveTo(20.6f, 24.5f)
                curveTo(22.8f, 13.2f, 30.2f, 6.8f, 40f, 6.8f)
                reflectiveCurveTo(57.2f, 13.2f, 59.4f, 24.5f)
                curveTo(60.2f, 29.8f, 60.9f, 36.2f, 61.3f, 42.1f)
                curveTo(58.2f, 40.3f, 55.8f, 36.2f, 54.8f, 30.5f)
                curveTo(53.6f, 24.2f, 49.4f, 18.2f, 40f, 15.2f)
                curveTo(30.6f, 18.2f, 26.4f, 24.2f, 25.2f, 30.5f)
                curveTo(24.2f, 36.2f, 21.8f, 40.3f, 18.7f, 42.1f)
                curveTo(19.1f, 36.2f, 19.8f, 29.8f, 20.6f, 24.5f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(32.86f, 32.45f)
                arcToRelative(1.78f, 2.38f, 0f, true, false, 3.56f, 0f)
                arcToRelative(1.78f, 2.38f, 0f, true, false, -3.56f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(43.58f, 32.45f)
                arcToRelative(1.78f, 2.38f, 0f, true, false, 3.56f, 0f)
                arcToRelative(1.78f, 2.38f, 0f, true, false, -3.56f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(43.43f, 41.2f)
                horizontalLineToRelative(-6.86f)
                arcToRelative(3.43f, 3.43f, 0f, false, false, 6.86f, 0f)
            }
        }.build().also { _avatar20 = it }

    private var _avatar21: ImageVector? = null

    val Avatar21: ImageVector
        get() = _avatar21 ?: ImageVector.Builder(
            name = "DoctorAvatar.Avatar21",
            defaultWidth = 80.dp,
            defaultHeight = 88.dp,
            viewportWidth = 80f,
            viewportHeight = 88f,
        ).apply {
            path(
                fill = SolidColor(Color(0xFFF9AE7A))
            ) {
                moveTo(21.5f, 30f)
                arcToRelative(18.5f, 17f, 0f, true, false, 37f, 0f)
                arcToRelative(18.5f, 17f, 0f, true, false, -37f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFF9AE7A))
            ) {
                moveTo(30.5f, 14f)
                arcToRelative(9.5f, 9.5f, 0f, true, false, 19f, 0f)
                arcToRelative(9.5f, 9.5f, 0f, true, false, -19f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFF9AE7A))
            ) {
                moveTo(20.5f, 16.5f)
                arcToRelative(8f, 8f, 0f, true, false, 16f, 0f)
                arcToRelative(8f, 8f, 0f, true, false, -16f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFF9AE7A))
            ) {
                moveTo(43.5f, 16.5f)
                arcToRelative(8f, 8f, 0f, true, false, 16f, 0f)
                arcToRelative(8f, 8f, 0f, true, false, -16f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFF9AE7A))
            ) {
                moveTo(14.5f, 25f)
                arcToRelative(7.5f, 7.5f, 0f, true, false, 15f, 0f)
                arcToRelative(7.5f, 7.5f, 0f, true, false, -15f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFF9AE7A))
            ) {
                moveTo(50.5f, 25f)
                arcToRelative(7.5f, 7.5f, 0f, true, false, 15f, 0f)
                arcToRelative(7.5f, 7.5f, 0f, true, false, -15f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFF9AE7A))
            ) {
                moveTo(14.5f, 35f)
                arcToRelative(7f, 7f, 0f, true, false, 14f, 0f)
                arcToRelative(7f, 7f, 0f, true, false, -14f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFF9AE7A))
            ) {
                moveTo(51.5f, 35f)
                arcToRelative(7f, 7f, 0f, true, false, 14f, 0f)
                arcToRelative(7f, 7f, 0f, true, false, -14f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFF9AE7A))
            ) {
                moveTo(18.5f, 43.5f)
                arcToRelative(6.5f, 6.5f, 0f, true, false, 13f, 0f)
                arcToRelative(6.5f, 6.5f, 0f, true, false, -13f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFF9AE7A))
            ) {
                moveTo(48.5f, 43.5f)
                arcToRelative(6.5f, 6.5f, 0f, true, false, 13f, 0f)
                arcToRelative(6.5f, 6.5f, 0f, true, false, -13f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFF9AE7A))
            ) {
                moveTo(25.5f, 46f)
                arcToRelative(5.5f, 5.5f, 0f, true, false, 11f, 0f)
                arcToRelative(5.5f, 5.5f, 0f, true, false, -11f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFF9AE7A))
            ) {
                moveTo(43.5f, 46f)
                arcToRelative(5.5f, 5.5f, 0f, true, false, 11f, 0f)
                arcToRelative(5.5f, 5.5f, 0f, true, false, -11f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFFFFFFF))
            ) {
                moveTo(53.48f, 68.5f)
                lineTo(40f, 83.14f)
                lineTo(26.88f, 68.5f)
                lineToRelative(4.9f, -16.7f)
                horizontalLineToRelative(16.44f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(68.7f, 69.28f)
                arcToRelative(20.51f, 20.51f, 0f, false, false, -20.27f, -17.49f)
                horizontalLineToRelative(-0.17f)
                lineTo(40f, 83.14f)
                lineToRelative(-8.26f, -31.35f)
                horizontalLineToRelative(-0.17f)
                arcToRelative(20.49f, 20.49f, 0f, false, false, -20.26f, 17.49f)
                arcToRelative(31.35f, 31.35f, 0f, false, false, 57.39f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(50.54f, 64.64f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, 8.74f, 0f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, -8.74f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(55.03f, 52.98f)
                verticalLineToRelative(7.29f)
                moveToRelative(-30.19f, -7.29f)
                verticalLineToRelative(9.72f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19.1f, 73.39f)
                horizontalLineToRelative(-2.6f)
                verticalLineToRelative(-4.16f)
                curveToRelative(0f, -3.79f, 2.71f, -6.5f, 6f, -6.5f)
                horizontalLineTo(27f)
                arcToRelative(6f, 6f, 0f, false, true, 6f, 6f)
                verticalLineToRelative(4.7f)
                horizontalLineToRelative(-2.69f)
            }
            path(
                fill = SolidColor(Color(0xFFEAD3C1))
            ) {
                moveTo(40f, 56.49f)
                arcToRelative(9.6f, 9.6f, 0f, false, true, -5.59f, -1.8f)
                arcTo(9.3f, 9.3f, 0f, false, true, 32.68f, 53f)
                lineToRelative(-0.94f, -1.17f)
                lineToRelative(2.26f, -4.83f)
                horizontalLineToRelative(12f)
                lineToRelative(2.26f, 4.8f)
                lineToRelative(-1.19f, 1.38f)
                arcToRelative(9.37f, 9.37f, 0f, false, true, -4.64f, 3f)
                arcToRelative(9.2f, 9.2f, 0f, false, true, -2.43f, 0.31f)
            }
            path(
                fill = SolidColor(Color(0xFF374751)),
                fillAlpha = 0.1f
            ) {
                moveTo(33.4f, 48.6f)
                arcToRelative(11.5f, 11.5f, 0f, false, false, 13.2f, 0f)
                lineToRelative(-0.4f, -1.2f)
                arcToRelative(11f, 11f, 0f, false, true, -12.4f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFEAD3C1))
            ) {
                moveTo(40f, 15.2f)
                curveToRelative(-8.6f, 0f, -14.6f, 6.4f, -14.6f, 15.2f)
                curveToRelative(0f, 10.6f, 5.4f, 19.5f, 14.6f, 19.5f)
                reflectiveCurveToRelative(14.6f, -8.9f, 14.6f, -19.5f)
                curveToRelative(0f, -8.8f, -6f, -15.2f, -14.6f, -15.2f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFF9AE7A))
            ) {
                moveTo(24.2f, 27.4f)
                curveToRelative(-0.4f, -7.4f, 5.4f, -15.1f, 15.8f, -15.1f)
                reflectiveCurveToRelative(16.2f, 7.7f, 15.8f, 15.1f)
                curveToRelative(-1.8f, 0.4f, -3.5f, -1.2f, -4.1f, -3f)
                curveToRelative(-2f, 2f, -5.3f, 2.2f, -7.7f, 0.4f)
                curveToRelative(-2.3f, 2f, -5.7f, 2f, -8f, 0f)
                curveToRelative(-2.4f, 1.8f, -5.7f, 1.6f, -7.7f, -0.4f)
                curveToRelative(-0.6f, 1.8f, -2.3f, 3.4f, -4.1f, 3f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(32.89f, 32.45f)
                arcToRelative(1.75f, 2.32f, 0f, true, false, 3.5f, 0f)
                arcToRelative(1.75f, 2.32f, 0f, true, false, -3.5f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(43.61f, 32.45f)
                arcToRelative(1.75f, 2.32f, 0f, true, false, 3.5f, 0f)
                arcToRelative(1.75f, 2.32f, 0f, true, false, -3.5f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(43.43f, 40.82f)
                horizontalLineToRelative(-6.86f)
                arcToRelative(3.43f, 3.43f, 0f, false, false, 6.86f, 0f)
            }
        }.build().also { _avatar21 = it }

    private var _avatar22: ImageVector? = null

    val Avatar22: ImageVector
        get() = _avatar22 ?: ImageVector.Builder(
            name = "DoctorAvatar.Avatar22",
            defaultWidth = 80.dp,
            defaultHeight = 88.dp,
            viewportWidth = 80f,
            viewportHeight = 88f,
        ).apply {
            path(
                fill = SolidColor(Color(0xFFFFFFFF))
            ) {
                moveTo(53.48f, 68.5f)
                lineTo(40f, 83.14f)
                lineTo(26.88f, 68.5f)
                lineToRelative(4.9f, -16.7f)
                horizontalLineToRelative(16.44f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveTo(40f, 6.8f)
                curveToRelative(-12.2f, 0f, -20.4f, 8.8f, -20.4f, 21.6f)
                curveToRelative(0f, 10.2f, 3.2f, 18.4f, 6.2f, 25.2f)
                curveToRelative(3.4f, 4f, 8.6f, 6.2f, 14.2f, 6.2f)
                reflectiveCurveToRelative(10.8f, -2.2f, 14.2f, -6.2f)
                curveToRelative(3f, -6.8f, 6.2f, -15f, 6.2f, -25.2f)
                curveTo(60.4f, 15.6f, 52.2f, 6.8f, 40f, 6.8f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(68.7f, 69.28f)
                arcToRelative(20.51f, 20.51f, 0f, false, false, -20.27f, -17.49f)
                horizontalLineToRelative(-0.17f)
                lineTo(40f, 83.14f)
                lineToRelative(-8.26f, -31.35f)
                horizontalLineToRelative(-0.17f)
                arcToRelative(20.49f, 20.49f, 0f, false, false, -20.26f, 17.49f)
                arcToRelative(31.35f, 31.35f, 0f, false, false, 57.39f, 0f)
            }
            path(
                fill = SolidColor(Color(0xFF374751)),
                fillAlpha = 0.1f
            ) {
                moveTo(29.4f, 45.2f)
                curveToRelative(3f, 4f, 6.8f, 6.2f, 10.6f, 6.2f)
                reflectiveCurveToRelative(7.6f, -2.2f, 10.6f, -6.2f)
                curveToRelative(-3f, 3f, -6.8f, 4.2f, -10.6f, 4.2f)
                reflectiveCurveToRelative(-7.6f, -1.2f, -10.6f, -4.2f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(50.54f, 64.64f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, 8.74f, 0f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, -8.74f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(55.03f, 52.98f)
                verticalLineToRelative(7.29f)
                moveToRelative(-30.19f, -7.29f)
                verticalLineToRelative(9.72f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19.1f, 73.39f)
                horizontalLineToRelative(-2.6f)
                verticalLineToRelative(-4.16f)
                curveToRelative(0f, -3.79f, 2.71f, -6.5f, 6f, -6.5f)
                horizontalLineTo(27f)
                arcToRelative(6f, 6f, 0f, false, true, 6f, 6f)
                verticalLineToRelative(4.7f)
                horizontalLineToRelative(-2.69f)
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(54.2f, 30.8f)
                curveToRelative(0f, 5.2f, -2.2f, 9.2f, -14.2f, 9.2f)
                reflectiveCurveToRelative(-14.2f, -4f, -14.2f, -9.2f)
                curveToRelative(0f, -8.6f, 6f, -15f, 14.2f, -15f)
                reflectiveCurveToRelative(14.2f, 6.4f, 14.2f, 15f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFD9A87F))
            ) {
                moveTo(54.2f, 30.8f)
                curveToRelative(0f, 9.4f, -6.4f, 18.6f, -14.2f, 18.6f)
                reflectiveCurveTo(25.8f, 40.2f, 25.8f, 30.8f)
                curveToRelative(0f, -5f, 4.6f, -10.2f, 14.2f, -10.2f)
                reflectiveCurveToRelative(14.2f, 5.2f, 14.2f, 10.2f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(32.95f, 32.4f)
                arcToRelative(1.65f, 2.2f, 0f, true, false, 3.3f, 0f)
                arcToRelative(1.65f, 2.2f, 0f, true, false, -3.3f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(43.75f, 32.4f)
                arcToRelative(1.65f, 2.2f, 0f, true, false, 3.3f, 0f)
                arcToRelative(1.65f, 2.2f, 0f, true, false, -3.3f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(30.2f, 32.4f)
                arcToRelative(4.4f, 4.4f, 0f, true, false, 8.8f, 0f)
                arcToRelative(4.4f, 4.4f, 0f, true, false, -8.8f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(41f, 32.4f)
                arcToRelative(4.4f, 4.4f, 0f, true, false, 8.8f, 0f)
                arcToRelative(4.4f, 4.4f, 0f, true, false, -8.8f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(39f, 32.4f)
                horizontalLineTo(41f)
                moveTo(30.2f, 32.4f)
                horizontalLineTo(25.8f)
                moveTo(49.8f, 32.4f)
                horizontalLineTo(54.2f)
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(43.43f, 40.6f)
                horizontalLineToRelative(-6.86f)
                arcToRelative(3.43f, 3.43f, 0f, false, false, 6.86f, 0f)
            }
        }.build().also { _avatar22 = it }

    private var _avatar23: ImageVector? = null

    val Avatar23: ImageVector
        get() = _avatar23 ?: ImageVector.Builder(
            name = "DoctorAvatar.Avatar23",
            defaultWidth = 80.dp,
            defaultHeight = 88.dp,
            viewportWidth = 80f,
            viewportHeight = 88f,
        ).apply {
            path(
                fill = SolidColor(Color(0xFFFFFFFF))
            ) {
                moveTo(53.48f, 68.5f)
                lineTo(40f, 83.14f)
                lineTo(26.88f, 68.5f)
                lineToRelative(4.9f, -16.7f)
                horizontalLineToRelative(16.44f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(68.7f, 69.28f)
                arcToRelative(20.51f, 20.51f, 0f, false, false, -20.27f, -17.49f)
                horizontalLineToRelative(-0.17f)
                lineTo(40f, 83.14f)
                lineToRelative(-8.26f, -31.35f)
                horizontalLineToRelative(-0.17f)
                arcToRelative(20.49f, 20.49f, 0f, false, false, -20.26f, 17.49f)
                arcToRelative(31.35f, 31.35f, 0f, false, false, 57.39f, 0f)
            }
            path(
                fill = SolidColor(Color(0xFFA47B6F))
            ) {
                moveTo(40f, 54.8f)
                arcToRelative(9.6f, 9.6f, 0f, false, true, -5.59f, -1.8f)
                arcToRelative(9.3f, 9.3f, 0f, false, true, -1.73f, -1.7f)
                lineToRelative(-0.94f, -1.17f)
                lineToRelative(1.45f, -3.63f)
                horizontalLineToRelative(13.7f)
                lineToRelative(1.37f, 3.6f)
                lineToRelative(-1.19f, 1.38f)
                arcToRelative(9.37f, 9.37f, 0f, false, true, -4.64f, 3f)
                arcToRelative(9.2f, 9.2f, 0f, false, true, -2.43f, 0.32f)
            }
            path(
                fill = SolidColor(Color(0xFF374751)),
                fillAlpha = 0.1f
            ) {
                moveTo(32.6f, 47.6f)
                arcToRelative(12.2f, 12.2f, 0f, false, false, 14.8f, 0f)
                lineToRelative(-0.35f, -1.1f)
                arcToRelative(11.8f, 11.8f, 0f, false, true, -14.1f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveToRelative(40f, 51f)
                lineToRelative(4f, 4f)
                lineToRelative(-4f, 4f)
                lineToRelative(-4f, -4f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveTo(43.7f, 68.5f)
                lineTo(40f, 54f)
                lineToRelative(-3.7f, 14.5f)
                lineTo(40f, 83.14f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(50.54f, 64.64f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, 8.74f, 0f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, -8.74f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(55.03f, 52.98f)
                verticalLineToRelative(7.29f)
                moveToRelative(-30.19f, -7.29f)
                verticalLineToRelative(9.72f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19.1f, 73.39f)
                horizontalLineToRelative(-2.6f)
                verticalLineToRelative(-4.16f)
                curveToRelative(0f, -3.79f, 2.71f, -6.5f, 6f, -6.5f)
                horizontalLineTo(27f)
                arcToRelative(6f, 6f, 0f, false, true, 6f, 6f)
                verticalLineToRelative(4.7f)
                horizontalLineToRelative(-2.69f)
            }
            path(
                fill = SolidColor(Color(0xFFA47B6F))
            ) {
                moveTo(55.3f, 25.8f)
                curveToRelative(1.93f, 0f, 2.4f, 0.47f, 2.4f, 2.4f)
                reflectiveCurveToRelative(-0.88f, 4.57f, -2.81f, 4.57f)
                close()
                moveToRelative(-30.6f, 0f)
                curveToRelative(-1.92f, 0f, -2.4f, 0.47f, -2.4f, 2.4f)
                reflectiveCurveToRelative(0.89f, 4.57f, 2.81f, 4.57f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFA47B6F))
            ) {
                moveTo(55.4f, 25.6f)
                curveToRelative(-0.1f, 8.8f, -1.8f, 23.4f, -15.4f, 23.4f)
                reflectiveCurveTo(24.7f, 34.4f, 24.6f, 25.6f)
                curveToRelative(0f, -7.2f, 6.2f, -11.2f, 15.4f, -11.2f)
                reflectiveCurveToRelative(15.4f, 4f, 15.4f, 11.2f)
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(24.6f, 26.2f)
                lineTo(23.4f, 22.8f)
                curveToRelative(-2.6f, -0.4f, -4.2f, -2.6f, -3.8f, -5.2f)
                arcToRelative(4.8f, 4.8f, 0f, false, true, 3.4f, -4.6f)
                arcToRelative(5.5f, 5.5f, 0f, false, true, 4.8f, -6.2f)
                arcToRelative(5.8f, 5.8f, 0f, false, true, 7.2f, -2.4f)
                arcToRelative(6.2f, 6.2f, 0f, false, true, 10f, 0f)
                arcToRelative(5.8f, 5.8f, 0f, false, true, 7.2f, 2.4f)
                arcToRelative(5.5f, 5.5f, 0f, false, true, 4.8f, 6.2f)
                arcToRelative(4.8f, 4.8f, 0f, false, true, 3.4f, 4.6f)
                curveToRelative(0.4f, 2.6f, -1.2f, 4.8f, -3.8f, 5.2f)
                lineToRelative(-1.2f, 3.4f)
                curveToRelative(-0.2f, -3.8f, -1.4f, -6.6f, -3.6f, -7.4f)
                curveToRelative(-3.4f, -1f, -7.4f, -1.2f, -11.8f, -1.2f)
                reflectiveCurveToRelative(-8.4f, 0.2f, -11.8f, 1.2f)
                curveToRelative(-2.2f, 0.8f, -3.4f, 3.6f, -3.6f, 7.4f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(32.99f, 28.8f)
                arcToRelative(1.65f, 2.2f, 0f, true, false, 3.3f, 0f)
                arcToRelative(1.65f, 2.2f, 0f, true, false, -3.3f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(43.71f, 28.8f)
                arcToRelative(1.65f, 2.2f, 0f, true, false, 3.3f, 0f)
                arcToRelative(1.65f, 2.2f, 0f, true, false, -3.3f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(32.6f, 38.6f)
                curveToRelative(0f, -2.4f, 3.2f, -3.2f, 7.4f, -3.2f)
                reflectiveCurveToRelative(7.4f, 0.8f, 7.4f, 3.2f)
                curveToRelative(0f, 6f, -3.2f, 10.6f, -7.4f, 10.6f)
                reflectiveCurveToRelative(-7.4f, -4.6f, -7.4f, -10.6f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(43.43f, 38.8f)
                horizontalLineToRelative(-6.86f)
                arcToRelative(3.43f, 3.43f, 0f, false, false, 6.86f, 0f)
            }
        }.build().also { _avatar23 = it }

    private var _avatar24: ImageVector? = null

    val Avatar24: ImageVector
        get() = _avatar24 ?: ImageVector.Builder(
            name = "DoctorAvatar.Avatar24",
            defaultWidth = 80.dp,
            defaultHeight = 88.dp,
            viewportWidth = 80f,
            viewportHeight = 88f,
        ).apply {
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveTo(53.85f, 67.93f)
                lineTo(39.99f, 82.99f)
                lineTo(26.5f, 67.93f)
                lineToRelative(5f, -17.16f)
                horizontalLineToRelative(17f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFA47B6F))
            ) {
                moveTo(40.05f, 55.47f)
                arcToRelative(10f, 10f, 0f, false, true, -5.73f, -1.8f)
                arcToRelative(9.3f, 9.3f, 0f, false, true, -1.81f, -1.74f)
                lineToRelative(-1f, -1.16f)
                lineTo(33f, 46f)
                horizontalLineToRelative(14.08f)
                lineToRelative(1.42f, 4.8f)
                lineToRelative(-1.23f, 1.38f)
                arcToRelative(9.6f, 9.6f, 0f, false, true, -4.76f, 3f)
                arcToRelative(10f, 10f, 0f, false, true, -2.46f, 0.29f)
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(69.51f, 68.75f)
                arcToRelative(21.08f, 21.08f, 0f, false, false, -20.84f, -18f)
                horizontalLineToRelative(-0.17f)
                lineTo(40f, 83f)
                lineToRelative(-8.5f, -32.23f)
                horizontalLineToRelative(-0.17f)
                arcToRelative(21.08f, 21.08f, 0f, false, false, -20.84f, 18f)
                arcToRelative(32.24f, 32.24f, 0f, false, false, 59f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(50.53f, 63.98f)
                arcToRelative(4.5f, 4.5f, 0f, true, false, 9f, 0f)
                arcToRelative(4.5f, 4.5f, 0f, true, false, -9f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(55.16f, 51.99f)
                verticalLineToRelative(7.5f)
                moveToRelative(-31.05f, -7.5f)
                verticalLineToRelative(9.99f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(18.2f, 73f)
                horizontalLineToRelative(-2.67f)
                verticalLineToRelative(-4.28f)
                curveToRelative(0f, -3.9f, 2.78f, -6.69f, 6.19f, -6.69f)
                horizontalLineToRelative(4.62f)
                arcToRelative(6.19f, 6.19f, 0f, false, true, 6.18f, 6.19f)
                verticalLineToRelative(4.83f)
                horizontalLineToRelative(-2.77f)
            }
            path(
                fill = SolidColor(Color(0xFFA47B6F))
            ) {
                moveTo(25.8f, 25.2f)
                verticalLineToRelative(7.1f)
                horizontalLineToRelative(-0.15f)
                arcTo(3.6f, 3.6f, 0f, false, true, 22f, 28.7f)
                verticalLineToRelative(-0.8f)
                arcToRelative(3.6f, 3.6f, 0f, false, true, 2.47f, -3.4f)
                close()
                moveToRelative(28.4f, 0f)
                verticalLineToRelative(7.1f)
                horizontalLineToRelative(0.15f)
                arcTo(3.6f, 3.6f, 0f, false, false, 58f, 28.7f)
                verticalLineToRelative(-0.8f)
                arcToRelative(3.6f, 3.6f, 0f, false, false, -2.47f, -3.4f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFA47B6F))
            ) {
                moveTo(54.3f, 15f)
                verticalLineToRelative(21.07f)
                arcTo(12.32f, 12.32f, 0f, false, true, 42f, 48.41f)
                horizontalLineToRelative(-4f)
                arcToRelative(12.32f, 12.32f, 0f, false, true, -12.3f, -12.34f)
                verticalLineTo(15f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751)),
                fillAlpha = 0.1f
            ) {
                moveTo(47.44f, 47.17f)
                arcTo(12.4f, 12.4f, 0f, false, true, 42f, 48.41f)
                horizontalLineToRelative(-4f)
                arcToRelative(12.3f, 12.3f, 0f, false, true, -5.4f, -1.3f)
                lineToRelative(-0.44f, 1.47f)
                arcToRelative(12.36f, 12.36f, 0f, false, false, 5.84f, 1.52f)
                horizontalLineTo(42f)
                arcToRelative(12.06f, 12.06f, 0f, false, false, 5.83f, -1.46f)
                lineToRelative(-0.45f, -1.5f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(25.5f, 25.5f)
                lineToRelative(-0.7f, -15.8f)
                arcTo(4.5f, 4.5f, 0f, false, true, 29.3f, 5.2f)
                horizontalLineToRelative(21.4f)
                arcToRelative(4.5f, 4.5f, 0f, false, true, 4.5f, 4.5f)
                lineToRelative(-0.7f, 15.8f)
                horizontalLineToRelative(-1.3f)
                lineToRelative(-0.4f, -5.4f)
                arcToRelative(2.4f, 2.4f, 0f, false, false, -2.4f, -2.4f)
                horizontalLineTo(29.6f)
                arcToRelative(2.4f, 2.4f, 0f, false, false, -2.4f, 2.4f)
                lineToRelative(-0.4f, 5.4f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(33.12f, 27.4f)
                arcToRelative(1.68f, 2.2f, 0f, true, false, 3.36f, 0f)
                arcToRelative(1.68f, 2.2f, 0f, true, false, -3.36f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(43.52f, 27.4f)
                arcToRelative(1.68f, 2.2f, 0f, true, false, 3.36f, 0f)
                arcToRelative(1.68f, 2.2f, 0f, true, false, -3.36f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(43.53f, 37.5f)
                horizontalLineToRelative(-7.06f)
                arcToRelative(3.53f, 3.53f, 0f, false, false, 7.06f, 0f)
            }
        }.build().also { _avatar24 = it }

    private var _avatar25: ImageVector? = null

    val Avatar25: ImageVector
        get() = _avatar25 ?: ImageVector.Builder(
            name = "DoctorAvatar.Avatar25",
            defaultWidth = 80.dp,
            defaultHeight = 88.dp,
            viewportWidth = 80f,
            viewportHeight = 88f,
        ).apply {
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveTo(53.85f, 67.93f)
                lineTo(39.99f, 82.99f)
                lineTo(26.5f, 67.93f)
                lineToRelative(5f, -17.16f)
                horizontalLineToRelative(17f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFEAD3C1))
            ) {
                moveTo(40.05f, 55.47f)
                arcToRelative(10f, 10f, 0f, false, true, -5.73f, -1.8f)
                arcToRelative(9.3f, 9.3f, 0f, false, true, -1.81f, -1.74f)
                lineToRelative(-1f, -1.16f)
                lineTo(33f, 46f)
                horizontalLineToRelative(14.08f)
                lineToRelative(1.42f, 4.8f)
                lineToRelative(-1.23f, 1.38f)
                arcToRelative(9.6f, 9.6f, 0f, false, true, -4.76f, 3f)
                arcToRelative(10f, 10f, 0f, false, true, -2.46f, 0.29f)
            }
            path(
                fill = SolidColor(Color(0xFF374751)),
                fillAlpha = 0.1f
            ) {
                moveTo(32.8f, 48.2f)
                arcToRelative(13.5f, 13.5f, 0f, false, false, 7.2f, 2f)
                arcToRelative(13.5f, 13.5f, 0f, false, false, 7.2f, -2f)
                lineToRelative(-0.4f, -1.2f)
                arcToRelative(13.2f, 13.2f, 0f, false, true, -6.8f, 1.8f)
                arcToRelative(13.2f, 13.2f, 0f, false, true, -6.8f, -1.8f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(69.51f, 68.75f)
                arcToRelative(21.08f, 21.08f, 0f, false, false, -20.84f, -18f)
                horizontalLineToRelative(-0.17f)
                lineTo(40f, 83f)
                lineToRelative(-8.5f, -32.23f)
                horizontalLineToRelative(-0.17f)
                arcToRelative(21.08f, 21.08f, 0f, false, false, -20.84f, 18f)
                arcToRelative(32.24f, 32.24f, 0f, false, false, 59f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(50.53f, 63.98f)
                arcToRelative(4.5f, 4.5f, 0f, true, false, 9f, 0f)
                arcToRelative(4.5f, 4.5f, 0f, true, false, -9f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(55.16f, 51.99f)
                verticalLineToRelative(7.5f)
                moveToRelative(-31.05f, -7.5f)
                verticalLineToRelative(9.99f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(18.2f, 73f)
                horizontalLineToRelative(-2.67f)
                verticalLineToRelative(-4.28f)
                curveToRelative(0f, -3.9f, 2.78f, -6.69f, 6.19f, -6.69f)
                horizontalLineToRelative(4.62f)
                arcToRelative(6.19f, 6.19f, 0f, false, true, 6.18f, 6.19f)
                verticalLineToRelative(4.83f)
                horizontalLineToRelative(-2.77f)
            }
            path(
                fill = SolidColor(Color(0xFFEAD3C1))
            ) {
                moveTo(24.4f, 25.5f)
                curveToRelative(-1.9f, 0f, -2.4f, 0.5f, -2.4f, 2.4f)
                reflectiveCurveToRelative(0.9f, 4.6f, 2.8f, 4.6f)
                close()
                moveToRelative(31.2f, 0f)
                curveToRelative(1.9f, 0f, 2.4f, 0.5f, 2.4f, 2.4f)
                reflectiveCurveToRelative(-0.9f, 4.6f, -2.8f, 4.6f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFEAD3C1))
            ) {
                moveTo(56.2f, 26.8f)
                curveToRelative(0f, 10.2f, -7.2f, 22.2f, -16.2f, 22.2f)
                reflectiveCurveTo(23.8f, 37f, 23.8f, 26.8f)
                arcToRelative(16.2f, 16.2f, 0f, true, true, 32.4f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF4A423E))
            ) {
                moveTo(40f, 34.6f)
                curveToRelative(-4f, 0f, -7.2f, 1.7f, -7.4f, 4.8f)
                curveToRelative(-0.2f, 4.5f, 2.5f, 9.9f, 7.4f, 9.9f)
                reflectiveCurveToRelative(7.6f, -5.4f, 7.4f, -9.9f)
                curveToRelative(-0.2f, -3.1f, -3.4f, -4.8f, -7.4f, -4.8f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(43.5f, 38.8f)
                horizontalLineToRelative(-7f)
                arcToRelative(3.5f, 3.5f, 0f, false, false, 7f, 0f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(47.65f, 32.94f)
                horizontalLineToRelative(-2.4f)
                arcToRelative(2.78f, 2.78f, 0f, false, true, -2.72f, -2.21f)
                lineToRelative(-1.05f, -5f)
                horizontalLineToRelative(10f)
                lineToRelative(-1.12f, 5f)
                arcToRelative(2.78f, 2.78f, 0f, false, true, -2.71f, 2.21f)
                close()
                moveToRelative(-12.91f, 0f)
                horizontalLineToRelative(-2.39f)
                arcToRelative(2.78f, 2.78f, 0f, false, true, -2.72f, -2.21f)
                lineToRelative(-1.05f, -5f)
                horizontalLineToRelative(10f)
                lineToRelative(-1.12f, 5f)
                arcToRelative(2.78f, 2.78f, 0f, false, true, -2.72f, 2.21f)
                close()
                moveTo(23.6f, 25.76f)
                horizontalLineTo(56.4f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(31.5f, 29.8f)
                curveToRelative(0f, -0.9f, 0.93f, -1.6f, 2.08f, -1.6f)
                reflectiveCurveToRelative(2.08f, 0.7f, 2.08f, 1.6f)
                moveToRelative(8.74f, 0f)
                curveToRelative(0f, -0.9f, 0.93f, -1.6f, 2.08f, -1.6f)
                reflectiveCurveToRelative(2.08f, 0.7f, 2.08f, 1.6f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(35.5f, 20.4f)
                horizontalLineToRelative(9f)
                moveToRelative(-6.7f, -3.4f)
                horizontalLineToRelative(4.4f)
            }
        }.build().also { _avatar25 = it }

    private var _avatar26: ImageVector? = null

    val Avatar26: ImageVector
        get() = _avatar26 ?: ImageVector.Builder(
            name = "DoctorAvatar.Avatar26",
            defaultWidth = 80.dp,
            defaultHeight = 88.dp,
            viewportWidth = 80f,
            viewportHeight = 88f,
        ).apply {
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(38.5f, 8.8f)
                curveToRelative(2f, -5.4f, 10.7f, -6.4f, 17.1f, -2.6f)
                curveToRelative(7f, 4.2f, 11.2f, 13.2f, 9.8f, 23.6f)
                curveToRelative(-1f, 6.4f, -3.8f, 10.4f, -6.8f, 11.4f)
                curveToRelative(1.2f, -4.8f, 1f, -11f, -1.4f, -16.8f)
                curveToRelative(-2.8f, -6.8f, -9f, -11f, -17.2f, -12.2f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveTo(36.6f, 9.8f)
                curveToRelative(-0.4f, -2.2f, 1.8f, -4f, 4.8f, -4f)
                reflectiveCurveToRelative(5.2f, 1.6f, 5f, 3.8f)
                curveToRelative(-3f, 1f, -6.8f, 1f, -9.8f, 0.2f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFFFFFFF))
            ) {
                moveTo(53.48f, 68.5f)
                lineTo(40f, 83.14f)
                lineTo(26.88f, 68.5f)
                lineToRelative(4.9f, -16.7f)
                horizontalLineToRelative(16.44f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(68.7f, 69.28f)
                arcToRelative(20.51f, 20.51f, 0f, false, false, -20.27f, -17.49f)
                horizontalLineToRelative(-0.17f)
                lineTo(40f, 83.14f)
                lineToRelative(-8.26f, -31.35f)
                horizontalLineToRelative(-0.17f)
                arcToRelative(20.49f, 20.49f, 0f, false, false, -20.26f, 17.49f)
                arcToRelative(31.35f, 31.35f, 0f, false, false, 57.39f, 0f)
            }
            path(
                fill = SolidColor(Color(0xFFA47B6F))
            ) {
                moveTo(40f, 54.8f)
                arcToRelative(9.6f, 9.6f, 0f, false, true, -5.59f, -1.8f)
                arcToRelative(9.3f, 9.3f, 0f, false, true, -1.73f, -1.7f)
                lineToRelative(-0.94f, -1.17f)
                lineToRelative(1.45f, -3.63f)
                horizontalLineToRelative(13.7f)
                lineToRelative(1.37f, 3.6f)
                lineToRelative(-1.19f, 1.38f)
                arcToRelative(9.37f, 9.37f, 0f, false, true, -4.64f, 3f)
                arcToRelative(9.2f, 9.2f, 0f, false, true, -2.43f, 0.32f)
            }
            path(
                fill = SolidColor(Color(0xFF374751)),
                fillAlpha = 0.1f
            ) {
                moveTo(32.76f, 48.42f)
                arcToRelative(12f, 12f, 0f, false, false, 14.48f, 0f)
                lineToRelative(-0.42f, -1.23f)
                arcToRelative(11.5f, 11.5f, 0f, false, true, -13.64f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveToRelative(40f, 51f)
                lineToRelative(4f, 4f)
                lineToRelative(-4f, 4f)
                lineToRelative(-4f, -4f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveTo(43.7f, 68.5f)
                lineTo(40f, 54f)
                lineToRelative(-3.7f, 14.5f)
                lineTo(40f, 83.14f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(50.54f, 64.64f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, 8.74f, 0f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, -8.74f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(55.03f, 52.98f)
                verticalLineToRelative(7.29f)
                moveToRelative(-30.19f, -7.29f)
                verticalLineToRelative(9.72f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19.1f, 73.39f)
                horizontalLineToRelative(-2.6f)
                verticalLineToRelative(-4.16f)
                curveToRelative(0f, -3.79f, 2.71f, -6.5f, 6f, -6.5f)
                horizontalLineTo(27f)
                arcToRelative(6f, 6f, 0f, false, true, 6f, 6f)
                verticalLineToRelative(4.7f)
                horizontalLineToRelative(-2.69f)
            }
            path(
                fill = SolidColor(Color(0xFFA47B6F))
            ) {
                moveTo(58f, 31.49f)
                arcToRelative(1.7f, 1.7f, 0f, false, false, -0.81f, -0.2f)
                curveToRelative(0.28f, -3f, 0.44f, -12.29f, -7.85f, -16.11f)
                curveToRelative(-10f, -4.58f, -20.1f, 0.41f, -20.1f, 0.41f)
                arcToRelative(17.28f, 17.28f, 0f, false, false, -6.53f, 13.55f)
                arcToRelative(18f, 18f, 0f, false, false, 0.1f, 1.95f)
                lineToRelative(-0.21f, 0.05f)
                curveToRelative(-1.38f, 0.4f, -2f, 2.58f, -1.3f, 4.85f)
                reflectiveCurveToRelative(2.33f, 3.79f, 3.71f, 3.39f)
                arcToRelative(1.4f, 1.4f, 0f, false, false, 0.3f, -0.13f)
                curveTo(28.35f, 45.19f, 33.8f, 49.92f, 40f, 49.92f)
                reflectiveCurveTo(51.47f, 45f, 54.56f, 39.22f)
                curveToRelative(1.2f, 0.08f, 2.7f, -1f, 3.64f, -2.71f)
                curveToRelative(1.14f, -2.08f, 1.04f, -4.33f, -0.2f, -5.02f)
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(40f, 8.4f)
                curveToRelative(-10.6f, 0f, -18.2f, 6.2f, -18.2f, 16.4f)
                curveToRelative(0f, 5f, 1f, 9.2f, 2f, 9.2f)
                curveToRelative(1.2f, 0f, -0.2f, -9.4f, 5f, -10.8f)
                curveToRelative(4.8f, -1.4f, 8.4f, -3.2f, 11.2f, -4.6f)
                curveToRelative(2.8f, 1.4f, 6.4f, 3.2f, 11.2f, 4.6f)
                curveToRelative(5.2f, 1.4f, 3.8f, 10.8f, 5f, 10.8f)
                curveToRelative(1f, 0f, 2f, -4.2f, 2f, -9.2f)
                curveToRelative(0f, -10.2f, -7.6f, -16.4f, -18.2f, -16.4f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(32.89f, 32.56f)
                arcToRelative(1.75f, 2.32f, 0f, true, false, 3.5f, 0f)
                arcToRelative(1.75f, 2.32f, 0f, true, false, -3.5f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(43.61f, 32.56f)
                arcToRelative(1.75f, 2.32f, 0f, true, false, 3.5f, 0f)
                arcToRelative(1.75f, 2.32f, 0f, true, false, -3.5f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(43.43f, 40.82f)
                horizontalLineToRelative(-6.86f)
                arcToRelative(3.43f, 3.43f, 0f, false, false, 6.86f, 0f)
            }
        }.build().also { _avatar26 = it }

    private var _avatar27: ImageVector? = null

    val Avatar27: ImageVector
        get() = _avatar27 ?: ImageVector.Builder(
            name = "DoctorAvatar.Avatar27",
            defaultWidth = 80.dp,
            defaultHeight = 88.dp,
            viewportWidth = 80f,
            viewportHeight = 88f,
        ).apply {
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveTo(53.48f, 68.5f)
                lineTo(40f, 83.14f)
                lineTo(26.88f, 68.5f)
                lineToRelative(4.9f, -16.7f)
                horizontalLineToRelative(16.44f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(68.7f, 69.28f)
                arcToRelative(20.51f, 20.51f, 0f, false, false, -20.27f, -17.49f)
                horizontalLineToRelative(-0.17f)
                lineTo(40f, 83.14f)
                lineToRelative(-8.26f, -31.35f)
                horizontalLineToRelative(-0.17f)
                arcToRelative(20.49f, 20.49f, 0f, false, false, -20.26f, 17.49f)
                arcToRelative(31.35f, 31.35f, 0f, false, false, 57.39f, 0f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(50.54f, 64.64f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, 8.74f, 0f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, -8.74f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(55.03f, 52.98f)
                verticalLineToRelative(7.29f)
                moveToRelative(-30.19f, -7.29f)
                verticalLineToRelative(9.72f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19.1f, 73.39f)
                horizontalLineToRelative(-2.6f)
                verticalLineToRelative(-4.16f)
                curveToRelative(0f, -3.79f, 2.71f, -6.5f, 6f, -6.5f)
                horizontalLineTo(27f)
                arcToRelative(6f, 6f, 0f, false, true, 6f, 6f)
                verticalLineToRelative(4.7f)
                horizontalLineToRelative(-2.69f)
            }
            path(
                fill = SolidColor(Color(0xFFEAD3C1))
            ) {
                moveTo(40f, 56.49f)
                arcToRelative(9.6f, 9.6f, 0f, false, true, -5.59f, -1.8f)
                arcTo(9.3f, 9.3f, 0f, false, true, 32.68f, 53f)
                lineToRelative(-0.94f, -1.17f)
                lineTo(33.19f, 47f)
                horizontalLineToRelative(13.7f)
                lineToRelative(1.37f, 4.8f)
                lineToRelative(-1.19f, 1.38f)
                arcToRelative(9.37f, 9.37f, 0f, false, true, -4.64f, 3f)
                arcToRelative(9.2f, 9.2f, 0f, false, true, -2.43f, 0.31f)
            }
            path(
                fill = SolidColor(Color(0xFF374751)),
                fillAlpha = 0.1f
            ) {
                moveTo(32.6f, 47.6f)
                arcToRelative(12.2f, 12.2f, 0f, false, false, 14.8f, 0f)
                lineToRelative(-0.35f, -1.1f)
                arcToRelative(11.8f, 11.8f, 0f, false, true, -14.1f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFEAD3C1))
            ) {
                moveTo(55.3f, 25.8f)
                curveToRelative(1.93f, 0f, 2.4f, 0.47f, 2.4f, 2.4f)
                reflectiveCurveToRelative(-0.88f, 4.57f, -2.81f, 4.57f)
                close()
                moveToRelative(-30.6f, 0f)
                curveToRelative(-1.92f, 0f, -2.4f, 0.47f, -2.4f, 2.4f)
                reflectiveCurveToRelative(0.89f, 4.57f, 2.81f, 4.57f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFEAD3C1))
            ) {
                moveTo(55.4f, 25.6f)
                curveToRelative(-0.1f, 8.8f, -1.8f, 23.4f, -15.4f, 23.4f)
                reflectiveCurveTo(24.7f, 34.4f, 24.6f, 25.6f)
                curveToRelative(0f, -7.2f, 6.2f, -11.2f, 15.4f, -11.2f)
                reflectiveCurveToRelative(15.4f, 4f, 15.4f, 11.2f)
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(24.6f, 25.8f)
                curveTo(23.6f, 15.5f, 27.2f, 8.2f, 40f, 8.2f)
                reflectiveCurveToRelative(16.4f, 7.3f, 15.4f, 17.6f)
                curveToRelative(-0.8f, -5.3f, -3.2f, -8.2f, -7.6f, -8.6f)
                curveToRelative(-3.6f, -0.4f, -6f, 1.6f, -7.8f, 1.6f)
                reflectiveCurveToRelative(-4.2f, -2f, -7.8f, -1.6f)
                curveToRelative(-4.4f, 0.4f, -6.8f, 3.3f, -7.6f, 8.6f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(32.01f, 29.2f)
                arcToRelative(1.55f, 2f, 0f, true, false, 3.1f, 0f)
                arcToRelative(1.55f, 2f, 0f, true, false, -3.1f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(44.93f, 29.2f)
                arcToRelative(1.55f, 2f, 0f, true, false, 3.1f, 0f)
                arcToRelative(1.55f, 2f, 0f, true, false, -3.1f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(47.65f, 32.94f)
                horizontalLineToRelative(-2.4f)
                arcToRelative(2.78f, 2.78f, 0f, false, true, -2.72f, -2.21f)
                lineToRelative(-1.05f, -5f)
                horizontalLineToRelative(10f)
                lineToRelative(-1.12f, 5f)
                arcToRelative(2.78f, 2.78f, 0f, false, true, -2.71f, 2.21f)
                close()
                moveToRelative(-12.91f, 0f)
                horizontalLineToRelative(-2.39f)
                arcToRelative(2.78f, 2.78f, 0f, false, true, -2.72f, -2.21f)
                lineToRelative(-1.05f, -5f)
                horizontalLineToRelative(10f)
                lineToRelative(-1.12f, 5f)
                arcToRelative(2.78f, 2.78f, 0f, false, true, -2.72f, 2.21f)
                close()
                moveTo(24.5f, 25.76f)
                horizontalLineToRelative(31.06f)
            }
            path(
                fill = SolidColor(Color(0xFFFFFFFF))
            ) {
                moveTo(43.43f, 39.6f)
                horizontalLineToRelative(-6.86f)
                arcToRelative(3.43f, 3.43f, 0f, false, false, 6.86f, 0f)
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(40f, 37.4f)
                curveToRelative(-1.6f, -1f, -5.6f, -1f, -7.4f, 1.4f)
                curveToRelative(-0.4f, 0.6f, 0f, 1.6f, 1.4f, 1.6f)
                curveToRelative(2.2f, 0f, 4.6f, -0.6f, 6f, -1.2f)
                curveToRelative(1.4f, 0.6f, 3.8f, 1.2f, 6f, 1.2f)
                curveToRelative(1.4f, 0f, 1.8f, -1f, 1.4f, -1.6f)
                curveToRelative(-1.8f, -2.4f, -5.8f, -2.4f, -7.4f, -1.4f)
                close()
            }
        }.build().also { _avatar27 = it }

    private var _avatar28: ImageVector? = null

    val Avatar28: ImageVector
        get() = _avatar28 ?: ImageVector.Builder(
            name = "DoctorAvatar.Avatar28",
            defaultWidth = 80.dp,
            defaultHeight = 88.dp,
            viewportWidth = 80f,
            viewportHeight = 88f,
        ).apply {
            path(
                fill = SolidColor(Color(0xFF4A423E))
            ) {
                moveTo(52f, 22.5f)
                curveToRelative(7.8f, -1f, 14f, 4f, 14.6f, 11.4f)
                curveToRelative(0.5f, 6f, -1.4f, 11.6f, -4.6f, 14.6f)
                curveToRelative(-1.4f, 1.3f, -4.2f, 0.9f, -5f, -1f)
                curveToRelative(-1.2f, -2.8f, -0.6f, -6.8f, -2f, -10f)
                curveToRelative(-1.4f, -3.2f, -4f, -5.2f, -5.4f, -8.2f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF00B291)),
                strokeLineWidth = 2.2f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(57.1f, 24.4f)
                curveToRelative(1.2f, 1.2f, 1.9f, 2.7f, 2f, 4.4f)
            }
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveTo(53.48f, 68.5f)
                lineTo(40f, 83.14f)
                lineTo(26.88f, 68.5f)
                lineToRelative(4.9f, -16.7f)
                horizontalLineToRelative(16.44f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(68.7f, 69.28f)
                arcToRelative(20.51f, 20.51f, 0f, false, false, -20.27f, -17.49f)
                horizontalLineToRelative(-0.17f)
                lineTo(40f, 83.14f)
                lineToRelative(-8.26f, -31.35f)
                horizontalLineToRelative(-0.17f)
                arcToRelative(20.49f, 20.49f, 0f, false, false, -20.26f, 17.49f)
                arcToRelative(31.35f, 31.35f, 0f, false, false, 57.39f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(50.54f, 64.64f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, 8.74f, 0f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, -8.74f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(55.03f, 52.98f)
                verticalLineToRelative(7.29f)
                moveToRelative(-30.19f, -7.29f)
                verticalLineToRelative(9.72f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19.1f, 73.39f)
                horizontalLineToRelative(-2.6f)
                verticalLineToRelative(-4.16f)
                curveToRelative(0f, -3.79f, 2.71f, -6.5f, 6f, -6.5f)
                horizontalLineTo(27f)
                arcToRelative(6f, 6f, 0f, false, true, 6f, 6f)
                verticalLineToRelative(4.7f)
                horizontalLineToRelative(-2.69f)
            }
            path(
                fill = SolidColor(Color(0xFFEAD3C1))
            ) {
                moveTo(40f, 56.49f)
                arcToRelative(9.6f, 9.6f, 0f, false, true, -5.59f, -1.8f)
                arcTo(9.3f, 9.3f, 0f, false, true, 32.68f, 53f)
                lineToRelative(-0.94f, -1.17f)
                lineTo(33.19f, 47f)
                horizontalLineToRelative(13.7f)
                lineToRelative(1.37f, 4.8f)
                lineToRelative(-1.19f, 1.38f)
                arcToRelative(9.37f, 9.37f, 0f, false, true, -4.64f, 3f)
                arcToRelative(9.2f, 9.2f, 0f, false, true, -2.43f, 0.31f)
            }
            path(
                fill = SolidColor(Color(0xFF374751)),
                fillAlpha = 0.1f
            ) {
                moveTo(32.76f, 48.42f)
                arcToRelative(12f, 12f, 0f, false, false, 14.48f, 0f)
                lineToRelative(-0.42f, -1.23f)
                arcToRelative(11.5f, 11.5f, 0f, false, true, -13.64f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFEAD3C1))
            ) {
                moveTo(58f, 31.49f)
                arcToRelative(1.7f, 1.7f, 0f, false, false, -0.81f, -0.2f)
                curveToRelative(0.28f, -3f, 0.44f, -12.29f, -7.85f, -16.11f)
                curveToRelative(-10f, -4.58f, -20.1f, 0.41f, -20.1f, 0.41f)
                arcToRelative(17.28f, 17.28f, 0f, false, false, -6.53f, 13.55f)
                arcToRelative(18f, 18f, 0f, false, false, 0.1f, 1.95f)
                lineToRelative(-0.21f, 0.05f)
                curveToRelative(-1.38f, 0.4f, -2f, 2.58f, -1.3f, 4.85f)
                reflectiveCurveToRelative(2.33f, 3.79f, 3.71f, 3.39f)
                arcToRelative(1.4f, 1.4f, 0f, false, false, 0.3f, -0.13f)
                curveTo(28.35f, 45.19f, 33.8f, 49.92f, 40f, 49.92f)
                reflectiveCurveTo(51.47f, 45f, 54.56f, 39.22f)
                curveToRelative(1.2f, 0.08f, 2.7f, -1f, 3.64f, -2.71f)
                curveToRelative(1.14f, -2.08f, 1.04f, -4.33f, -0.2f, -5.02f)
            }
            path(
                fill = SolidColor(Color(0xFF4A423E))
            ) {
                moveTo(40.5f, 7.5f)
                curveToRelative(-10.5f, 0f, -18.4f, 6.4f, -18.4f, 16.5f)
                curveToRelative(0f, 4.8f, 0.9f, 9f, 2f, 9.4f)
                curveToRelative(0.8f, 0.3f, 1.1f, -6.5f, 3.9f, -9.2f)
                curveToRelative(4.2f, -4f, 12.9f, -3.9f, 19.1f, -6.9f)
                curveToRelative(3.2f, -1.5f, 5.4f, 1.6f, 6.4f, 5.2f)
                curveToRelative(1.1f, 3.8f, 1.2f, 10.2f, 2.4f, 10f)
                curveToRelative(0.8f, -0.2f, 2f, -4.5f, 2f, -8.8f)
                curveToRelative(0f, -9.9f, -7.5f, -16.2f, -17.4f, -16.2f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(32.6f, 32.2f)
                arcToRelative(1.6f, 2.1f, 0f, true, false, 3.2f, 0f)
                arcToRelative(1.6f, 2.1f, 0f, true, false, -3.2f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(44.2f, 32.2f)
                arcToRelative(1.6f, 2.1f, 0f, true, false, 3.2f, 0f)
                arcToRelative(1.6f, 2.1f, 0f, true, false, -3.2f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(29.4f, 32.2f)
                arcToRelative(4.8f, 4.8f, 0f, true, false, 9.6f, 0f)
                arcToRelative(4.8f, 4.8f, 0f, true, false, -9.6f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(41f, 32.2f)
                arcToRelative(4.8f, 4.8f, 0f, true, false, 9.6f, 0f)
                arcToRelative(4.8f, 4.8f, 0f, true, false, -9.6f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(39f, 32.2f)
                horizontalLineTo(41f)
                moveTo(29.4f, 32.2f)
                horizontalLineTo(22.8f)
                moveTo(50.6f, 32.2f)
                horizontalLineTo(57.2f)
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(43.43f, 40.82f)
                horizontalLineToRelative(-6.86f)
                arcToRelative(3.43f, 3.43f, 0f, false, false, 6.86f, 0f)
            }
        }.build().also { _avatar28 = it }

    private var _avatar29: ImageVector? = null

    val Avatar29: ImageVector
        get() = _avatar29 ?: ImageVector.Builder(
            name = "DoctorAvatar.Avatar29",
            defaultWidth = 80.dp,
            defaultHeight = 88.dp,
            viewportWidth = 80f,
            viewportHeight = 88f,
        ).apply {
            path(
                fill = SolidColor(Color(0xFF4A423E))
            ) {
                moveTo(18f, 14f)
                arcToRelative(6.5f, 6.5f, 0f, true, false, 13f, 0f)
                arcToRelative(6.5f, 6.5f, 0f, true, false, -13f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF4A423E))
            ) {
                moveTo(49f, 14f)
                arcToRelative(6.5f, 6.5f, 0f, true, false, 13f, 0f)
                arcToRelative(6.5f, 6.5f, 0f, true, false, -13f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFFFFFFF))
            ) {
                moveTo(53.48f, 68.5f)
                lineTo(40f, 83.14f)
                lineTo(26.88f, 68.5f)
                lineToRelative(4.9f, -16.7f)
                horizontalLineToRelative(16.44f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(68.7f, 69.28f)
                arcToRelative(20.51f, 20.51f, 0f, false, false, -20.27f, -17.49f)
                horizontalLineToRelative(-0.17f)
                lineTo(40f, 83.14f)
                lineToRelative(-8.26f, -31.35f)
                horizontalLineToRelative(-0.17f)
                arcToRelative(20.49f, 20.49f, 0f, false, false, -20.26f, 17.49f)
                arcToRelative(31.35f, 31.35f, 0f, false, false, 57.39f, 0f)
            }
            path(
                fill = SolidColor(Color(0xFFD9A87F))
            ) {
                moveTo(40f, 54.8f)
                arcToRelative(9.6f, 9.6f, 0f, false, true, -5.59f, -1.8f)
                arcToRelative(9.3f, 9.3f, 0f, false, true, -1.73f, -1.7f)
                lineToRelative(-0.94f, -1.17f)
                lineToRelative(1.45f, -3.63f)
                horizontalLineToRelative(13.7f)
                lineToRelative(1.37f, 3.6f)
                lineToRelative(-1.19f, 1.38f)
                arcToRelative(9.37f, 9.37f, 0f, false, true, -4.64f, 3f)
                arcToRelative(9.2f, 9.2f, 0f, false, true, -2.43f, 0.32f)
            }
            path(
                fill = SolidColor(Color(0xFF374751)),
                fillAlpha = 0.1f
            ) {
                moveTo(32.76f, 48.42f)
                arcToRelative(12f, 12f, 0f, false, false, 14.48f, 0f)
                lineToRelative(-0.42f, -1.23f)
                arcToRelative(11.5f, 11.5f, 0f, false, true, -13.64f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveToRelative(40f, 51f)
                lineToRelative(4f, 4f)
                lineToRelative(-4f, 4f)
                lineToRelative(-4f, -4f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveTo(43.7f, 68.5f)
                lineTo(40f, 54f)
                lineToRelative(-3.7f, 14.5f)
                lineTo(40f, 83.14f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(50.54f, 64.64f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, 8.74f, 0f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, -8.74f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(55.03f, 52.98f)
                verticalLineToRelative(7.29f)
                moveToRelative(-30.19f, -7.29f)
                verticalLineToRelative(9.72f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19.1f, 73.39f)
                horizontalLineToRelative(-2.6f)
                verticalLineToRelative(-4.16f)
                curveToRelative(0f, -3.79f, 2.71f, -6.5f, 6f, -6.5f)
                horizontalLineTo(27f)
                arcToRelative(6f, 6f, 0f, false, true, 6f, 6f)
                verticalLineToRelative(4.7f)
                horizontalLineToRelative(-2.69f)
            }
            path(
                fill = SolidColor(Color(0xFFD9A87F))
            ) {
                moveTo(58f, 31.49f)
                arcToRelative(1.7f, 1.7f, 0f, false, false, -0.81f, -0.2f)
                curveToRelative(0.28f, -3f, 0.44f, -12.29f, -7.85f, -16.11f)
                curveToRelative(-10f, -4.58f, -20.1f, 0.41f, -20.1f, 0.41f)
                arcToRelative(17.28f, 17.28f, 0f, false, false, -6.53f, 13.55f)
                arcToRelative(18f, 18f, 0f, false, false, 0.1f, 1.95f)
                lineToRelative(-0.21f, 0.05f)
                curveToRelative(-1.38f, 0.4f, -2f, 2.58f, -1.3f, 4.85f)
                reflectiveCurveToRelative(2.33f, 3.79f, 3.71f, 3.39f)
                arcToRelative(1.4f, 1.4f, 0f, false, false, 0.3f, -0.13f)
                curveTo(28.35f, 45.19f, 33.8f, 49.92f, 40f, 49.92f)
                reflectiveCurveTo(51.47f, 45f, 54.56f, 39.22f)
                curveToRelative(1.2f, 0.08f, 2.7f, -1f, 3.64f, -2.71f)
                curveToRelative(1.14f, -2.08f, 1.04f, -4.33f, -0.2f, -5.02f)
            }
            path(
                fill = SolidColor(Color(0xFF4A423E))
            ) {
                moveTo(40f, 8.8f)
                curveToRelative(-10.6f, 0f, -18.2f, 6.2f, -18.2f, 16.4f)
                curveToRelative(0f, 4.6f, 1f, 8.6f, 2f, 8.6f)
                curveToRelative(1f, 0f, 0f, -7.6f, 4.6f, -10.2f)
                curveToRelative(3.6f, -2f, 7.8f, -3f, 11.6f, -3f)
                reflectiveCurveToRelative(8f, 1f, 11.6f, 3f)
                curveToRelative(4.6f, 2.6f, 3.6f, 10.2f, 4.6f, 10.2f)
                curveToRelative(1f, 0f, 2f, -4f, 2f, -8.6f)
                curveToRelative(0f, -10.2f, -7.6f, -16.4f, -18.2f, -16.4f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveTo(22.1f, 22.4f)
                curveTo(24.5f, 15.2f, 31.2f, 12f, 40f, 12f)
                reflectiveCurveToRelative(15.5f, 3.2f, 17.9f, 10.4f)
                lineToRelative(-0.3f, 2f)
                curveToRelative(-2.8f, -6.6f, -9.2f, -9.8f, -17.6f, -9.8f)
                reflectiveCurveToRelative(-14.8f, 3.2f, -17.6f, 9.8f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(32.86f, 32.56f)
                arcToRelative(1.78f, 2.38f, 0f, true, false, 3.56f, 0f)
                arcToRelative(1.78f, 2.38f, 0f, true, false, -3.56f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(43.58f, 32.56f)
                arcToRelative(1.78f, 2.38f, 0f, true, false, 3.56f, 0f)
                arcToRelative(1.78f, 2.38f, 0f, true, false, -3.56f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(43.43f, 40.82f)
                horizontalLineToRelative(-6.86f)
                arcToRelative(3.43f, 3.43f, 0f, false, false, 6.86f, 0f)
            }
        }.build().also { _avatar29 = it }

    private var _avatar30: ImageVector? = null

    val Avatar30: ImageVector
        get() = _avatar30 ?: ImageVector.Builder(
            name = "DoctorAvatar.Avatar30",
            defaultWidth = 80.dp,
            defaultHeight = 88.dp,
            viewportWidth = 80f,
            viewportHeight = 88f,
        ).apply {
            path(
                fill = SolidColor(Color(0xFFFFFFFF))
            ) {
                moveTo(53.48f, 68.5f)
                lineTo(40f, 83.14f)
                lineTo(26.88f, 68.5f)
                lineToRelative(4.9f, -16.7f)
                horizontalLineToRelative(16.44f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(68.7f, 69.28f)
                arcToRelative(20.51f, 20.51f, 0f, false, false, -20.27f, -17.49f)
                horizontalLineToRelative(-0.17f)
                lineTo(40f, 83.14f)
                lineToRelative(-8.26f, -31.35f)
                horizontalLineToRelative(-0.17f)
                arcToRelative(20.49f, 20.49f, 0f, false, false, -20.26f, 17.49f)
                arcToRelative(31.35f, 31.35f, 0f, false, false, 57.39f, 0f)
            }
            path(
                fill = SolidColor(Color(0xFFEAD3C1))
            ) {
                moveTo(40f, 54.8f)
                arcToRelative(9.6f, 9.6f, 0f, false, true, -5.59f, -1.8f)
                arcToRelative(9.3f, 9.3f, 0f, false, true, -1.73f, -1.7f)
                lineToRelative(-0.94f, -1.17f)
                lineToRelative(1.45f, -3.63f)
                horizontalLineToRelative(13.7f)
                lineToRelative(1.37f, 3.6f)
                lineToRelative(-1.19f, 1.38f)
                arcToRelative(9.37f, 9.37f, 0f, false, true, -4.64f, 3f)
                arcToRelative(9.2f, 9.2f, 0f, false, true, -2.43f, 0.32f)
            }
            path(
                fill = SolidColor(Color(0xFF374751)),
                fillAlpha = 0.1f
            ) {
                moveTo(47.44f, 47.17f)
                arcTo(12.4f, 12.4f, 0f, false, true, 42f, 48.41f)
                horizontalLineToRelative(-4f)
                arcToRelative(12.3f, 12.3f, 0f, false, true, -5.4f, -1.3f)
                lineToRelative(-0.44f, 1.47f)
                arcToRelative(12.36f, 12.36f, 0f, false, false, 5.84f, 1.52f)
                horizontalLineTo(42f)
                arcToRelative(12.06f, 12.06f, 0f, false, false, 5.83f, -1.46f)
                lineToRelative(-0.45f, -1.5f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveToRelative(40f, 51f)
                lineToRelative(4f, 4f)
                lineToRelative(-4f, 4f)
                lineToRelative(-4f, -4f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveTo(43.7f, 68.5f)
                lineTo(40f, 54f)
                lineToRelative(-3.7f, 14.5f)
                lineTo(40f, 83.14f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(50.54f, 64.64f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, 8.74f, 0f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, -8.74f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(55.03f, 52.98f)
                verticalLineToRelative(7.29f)
                moveToRelative(-30.19f, -7.29f)
                verticalLineToRelative(9.72f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19.1f, 73.39f)
                horizontalLineToRelative(-2.6f)
                verticalLineToRelative(-4.16f)
                curveToRelative(0f, -3.79f, 2.71f, -6.5f, 6f, -6.5f)
                horizontalLineTo(27f)
                arcToRelative(6f, 6f, 0f, false, true, 6f, 6f)
                verticalLineToRelative(4.7f)
                horizontalLineToRelative(-2.69f)
            }
            path(
                fill = SolidColor(Color(0xFFEAD3C1))
            ) {
                moveTo(57.9f, 26.73f)
                verticalLineToRelative(2f)
                arcToRelative(3.59f, 3.59f, 0f, false, true, -3.6f, 3.59f)
                horizontalLineToRelative(-0.17f)
                verticalLineToRelative(-9.19f)
                horizontalLineToRelative(0.17f)
                arcToRelative(3.3f, 3.3f, 0f, false, true, 1.05f, 0.17f)
                arcToRelative(3.55f, 3.55f, 0f, false, true, 2.55f, 3.43f)
                close()
                moveToRelative(-35.8f, 0f)
                verticalLineToRelative(2f)
                arcToRelative(3.59f, 3.59f, 0f, false, false, 3.6f, 3.59f)
                horizontalLineToRelative(0.17f)
                verticalLineToRelative(-9.19f)
                horizontalLineToRelative(-0.17f)
                arcToRelative(3.3f, 3.3f, 0f, false, false, -1.05f, 0.17f)
                arcToRelative(3.55f, 3.55f, 0f, false, false, -2.55f, 3.43f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFEAD3C1))
            ) {
                moveTo(54.3f, 22f)
                verticalLineToRelative(14.07f)
                arcTo(12.32f, 12.32f, 0f, false, true, 42f, 48.41f)
                horizontalLineToRelative(-4f)
                arcToRelative(12.32f, 12.32f, 0f, false, true, -12.3f, -12.34f)
                verticalLineTo(22f)
                arcToRelative(14.3f, 11.5f, 0f, false, true, 28.6f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFF9AE7A))
            ) {
                moveTo(54.3f, 31.4f)
                verticalLineToRelative(4.7f)
                arcTo(12.5f, 12.5f, 0f, false, true, 42f, 48.8f)
                horizontalLineToRelative(-4f)
                arcToRelative(12.5f, 12.5f, 0f, false, true, -12.3f, -12.7f)
                verticalLineToRelative(-4.7f)
                curveToRelative(1.5f, 0.2f, 2.7f, 5.8f, 6.3f, 6.4f)
                curveToRelative(2f, -2.2f, 4.8f, -3f, 8f, -3f)
                reflectiveCurveToRelative(6f, 0.8f, 8f, 3f)
                curveToRelative(3.6f, -0.6f, 4.8f, -6.2f, 6.3f, -6.4f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFF9AE7A))
            ) {
                moveTo(24.6f, 25.4f)
                curveToRelative(-1.2f, -6.6f, -0.2f, -12.8f, 4f, -15f)
                curveToRelative(3.6f, -5.8f, 15.8f, -7f, 23f, -3f)
                curveToRelative(4.6f, 2.6f, 5.2f, 10.8f, 3.8f, 18f)
                lineToRelative(-1.6f, 0.8f)
                curveToRelative(-0.2f, -4.8f, -1.8f, -7.4f, -5.4f, -7.8f)
                curveToRelative(-5.8f, -0.6f, -12.2f, 0.2f, -17.2f, -1.6f)
                curveToRelative(-3.4f, 1.4f, -4.8f, 4.6f, -5f, 9.4f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(32.98f, 28f)
                arcToRelative(1.62f, 2.12f, 0f, true, false, 3.24f, 0f)
                arcToRelative(1.62f, 2.12f, 0f, true, false, -3.24f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(43.78f, 28f)
                arcToRelative(1.62f, 2.12f, 0f, true, false, 3.24f, 0f)
                arcToRelative(1.62f, 2.12f, 0f, true, false, -3.24f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFFFFFFF))
            ) {
                moveTo(43.43f, 38.4f)
                horizontalLineToRelative(-6.86f)
                arcToRelative(3.43f, 3.43f, 0f, false, false, 6.86f, 0f)
            }
        }.build().also { _avatar30 = it }

    private var _avatar31: ImageVector? = null

    val Avatar31: ImageVector
        get() = _avatar31 ?: ImageVector.Builder(
            name = "DoctorAvatar.Avatar31",
            defaultWidth = 80.dp,
            defaultHeight = 88.dp,
            viewportWidth = 80f,
            viewportHeight = 88f,
        ).apply {
            path(
                fill = SolidColor(Color(0xFFFFFFFF))
            ) {
                moveTo(53.85f, 67.93f)
                lineTo(40f, 83f)
                lineTo(26.5f, 67.93f)
                lineToRelative(5f, -17.16f)
                horizontalLineToRelative(17f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFD9A87F))
            ) {
                moveTo(40.17f, 53.64f)
                arcToRelative(10f, 10f, 0f, false, true, -5.72f, -1.8f)
                arcToRelative(9.6f, 9.6f, 0f, false, true, -1.81f, -1.74f)
                lineToRelative(-1f, -1.16f)
                lineToRelative(1.46f, -4.8f)
                horizontalLineToRelative(14.11f)
                lineToRelative(1.41f, 4.8f)
                lineToRelative(-1.23f, 1.38f)
                arcToRelative(9.6f, 9.6f, 0f, false, true, -4.75f, 3f)
                arcToRelative(10.2f, 10.2f, 0f, false, true, -2.47f, 0.32f)
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(69.51f, 68.75f)
                arcToRelative(21.08f, 21.08f, 0f, false, false, -20.84f, -18f)
                horizontalLineToRelative(-0.17f)
                lineTo(40f, 83f)
                lineToRelative(-8.5f, -32.23f)
                horizontalLineToRelative(-0.17f)
                arcToRelative(21.08f, 21.08f, 0f, false, false, -20.84f, 18f)
                arcToRelative(32.24f, 32.24f, 0f, false, false, 59f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(50.53f, 63.98f)
                arcToRelative(4.5f, 4.5f, 0f, true, false, 9f, 0f)
                arcToRelative(4.5f, 4.5f, 0f, true, false, -9f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(55.16f, 51.99f)
                verticalLineToRelative(7.5f)
                moveToRelative(-31.05f, -7.5f)
                verticalLineToRelative(9.99f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(18.2f, 73f)
                horizontalLineToRelative(-2.67f)
                verticalLineToRelative(-4.28f)
                curveToRelative(0f, -3.9f, 2.78f, -6.69f, 6.19f, -6.69f)
                horizontalLineToRelative(4.62f)
                arcToRelative(6.19f, 6.19f, 0f, false, true, 6.18f, 6.19f)
                verticalLineToRelative(4.83f)
                horizontalLineToRelative(-2.77f)
            }
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveToRelative(40.01f, 49.82f)
                lineToRelative(4.28f, 4.28f)
                lineToRelative(-4.28f, 4.28f)
                lineToRelative(-4.28f, -4.28f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveToRelative(43.99f, 67.97f)
                lineToRelative(-3.98f, -15.02f)
                lineToRelative(-3.98f, 15.02f)
                lineTo(40.01f, 83f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFD9A87F))
            ) {
                moveTo(25.4f, 25.5f)
                verticalLineToRelative(6.8f)
                horizontalLineToRelative(-0.2f)
                arcTo(3.4f, 3.4f, 0f, false, true, 21.8f, 29f)
                verticalLineToRelative(-0.8f)
                arcToRelative(3.4f, 3.4f, 0f, false, true, 2.4f, -3.3f)
                reflectiveCurveToRelative(1.2f, -0.4f, 1.2f, 0.6f)
                close()
                moveToRelative(29.2f, 0f)
                verticalLineToRelative(6.8f)
                horizontalLineToRelative(0.2f)
                arcTo(3.4f, 3.4f, 0f, false, false, 58.2f, 29f)
                verticalLineToRelative(-0.8f)
                arcToRelative(3.4f, 3.4f, 0f, false, false, -2.4f, -3.3f)
                reflectiveCurveToRelative(-1.2f, -0.4f, -1.2f, 0.6f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFD9A87F))
            ) {
                moveTo(54.6f, 22f)
                verticalLineToRelative(13.5f)
                curveToRelative(0f, 5.5f, -6.5f, 9.5f, -14.6f, 9.5f)
                reflectiveCurveToRelative(-14.6f, -4f, -14.6f, -9.5f)
                verticalLineTo(22f)
                curveToRelative(0f, -7f, 6.5f, -12f, 14.6f, -12f)
                reflectiveCurveToRelative(14.6f, 5f, 14.6f, 12f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(55.6f, 23.5f)
                curveToRelative(0.3f, 6.2f, -0.1f, 12.8f, -1.6f, 17.8f)
                curveToRelative(-2.2f, 6.8f, -7.4f, 10.4f, -14f, 10.4f)
                reflectiveCurveToRelative(-11.8f, -3.6f, -14f, -10.4f)
                curveToRelative(-1.5f, -5f, -1.9f, -11.6f, -1.6f, -17.8f)
                horizontalLineToRelative(2.4f)
                curveToRelative(0.1f, 5.4f, 1.1f, 10f, 3.4f, 11.4f)
                curveToRelative(1.4f, 0.8f, 3.2f, 0.5f, 5.5f, 0.1f)
                curveToRelative(1.4f, -0.3f, 2.9f, -0.4f, 4.3f, -0.4f)
                reflectiveCurveToRelative(2.9f, 0.1f, 4.3f, 0.4f)
                curveToRelative(2.3f, 0.4f, 4.1f, 0.7f, 5.5f, -0.1f)
                curveToRelative(2.3f, -1.4f, 3.3f, -6f, 3.4f, -11.4f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveTo(40f, 18.2f)
                curveToRelative(-5.5f, 0f, -12f, 2.4f, -16.2f, 6.8f)
                curveToRelative(-0.8f, -2.2f, -1.8f, -6f, -1.8f, -9.2f)
                curveTo(22f, 7.5f, 29.8f, 3.2f, 40f, 3.2f)
                reflectiveCurveTo(58f, 7.5f, 58f, 15.8f)
                curveToRelative(0f, 3.2f, -1f, 7f, -1.8f, 9.2f)
                curveToRelative(-4.2f, -4.4f, -10.7f, -6.8f, -16.2f, -6.8f)
                close()
            }
            group(
                clipPathData = PathBuilder().apply {
                    moveTo(40f, 18.2f)
                    curveToRelative(-5.5f, 0f, -12f, 2.4f, -16.2f, 6.8f)
                    curveToRelative(-0.8f, -2.2f, -1.8f, -6f, -1.8f, -9.2f)
                    curveTo(22f, 7.5f, 29.8f, 3.2f, 40f, 3.2f)
                    reflectiveCurveTo(58f, 7.5f, 58f, 15.8f)
                    curveToRelative(0f, 3.2f, -1f, 7f, -1.8f, 9.2f)
                    curveToRelative(-4.2f, -4.4f, -10.7f, -6.8f, -16.2f, -6.8f)
                    close()
                }.nodes,
            ) {
                path(
                    stroke = SolidColor(Color(0xFF374751)),
                    strokeAlpha = 0.12f,
                    strokeLineWidth = 1.8f,
                    strokeLineCap = StrokeCap.Round
                ) {
                    moveTo(40f, 16.6f)
                    quadTo(48f, 11.8f, 58f, 11.4f)
                    moveTo(40f, 16.6f)
                    quadTo(32f, 11.8f, 22f, 11.4f)
                    moveTo(37.5f, 13.6f)
                    quadTo(46f, 8.6f, 56.5f, 7.4f)
                    moveTo(40.5f, 11.2f)
                    quadTo(32.5f, 8.2f, 23.5f, 7.4f)
                }
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(32.95f, 28.6f)
                arcToRelative(1.65f, 2.15f, 0f, true, false, 3.3f, 0f)
                arcToRelative(1.65f, 2.15f, 0f, true, false, -3.3f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(43.75f, 28.6f)
                arcToRelative(1.65f, 2.15f, 0f, true, false, 3.3f, 0f)
                arcToRelative(1.65f, 2.15f, 0f, true, false, -3.3f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(43.5f, 38.8f)
                horizontalLineToRelative(-7f)
                arcToRelative(3.5f, 3.5f, 0f, false, false, 7f, 0f)
            }
        }.build().also { _avatar31 = it }

    private var _avatar32: ImageVector? = null

    val Avatar32: ImageVector
        get() = _avatar32 ?: ImageVector.Builder(
            name = "DoctorAvatar.Avatar32",
            defaultWidth = 80.dp,
            defaultHeight = 88.dp,
            viewportWidth = 80f,
            viewportHeight = 88f,
        ).apply {
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveTo(53.48f, 68.5f)
                lineTo(40f, 83.14f)
                lineTo(26.88f, 68.5f)
                lineToRelative(4.9f, -16.7f)
                horizontalLineToRelative(16.44f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(68.7f, 69.28f)
                arcToRelative(20.51f, 20.51f, 0f, false, false, -20.27f, -17.49f)
                horizontalLineToRelative(-0.17f)
                lineTo(40f, 83.14f)
                lineToRelative(-8.26f, -31.35f)
                horizontalLineToRelative(-0.17f)
                arcToRelative(20.49f, 20.49f, 0f, false, false, -20.26f, 17.49f)
                arcToRelative(31.35f, 31.35f, 0f, false, false, 57.39f, 0f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(50.54f, 64.64f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, 8.74f, 0f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, -8.74f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(55.03f, 52.98f)
                verticalLineToRelative(7.29f)
                moveToRelative(-30.19f, -7.29f)
                verticalLineToRelative(9.72f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19.1f, 73.39f)
                horizontalLineToRelative(-2.6f)
                verticalLineToRelative(-4.16f)
                curveToRelative(0f, -3.79f, 2.71f, -6.5f, 6f, -6.5f)
                horizontalLineTo(27f)
                arcToRelative(6f, 6f, 0f, false, true, 6f, 6f)
                verticalLineToRelative(4.7f)
                horizontalLineToRelative(-2.69f)
            }
            path(
                fill = SolidColor(Color(0xFFD9A87F))
            ) {
                moveTo(40f, 56.49f)
                arcToRelative(9.6f, 9.6f, 0f, false, true, -5.59f, -1.8f)
                arcTo(9.3f, 9.3f, 0f, false, true, 32.68f, 53f)
                lineToRelative(-0.94f, -1.17f)
                lineTo(33.19f, 47f)
                horizontalLineToRelative(13.7f)
                lineToRelative(1.37f, 4.8f)
                lineToRelative(-1.19f, 1.38f)
                arcToRelative(9.37f, 9.37f, 0f, false, true, -4.64f, 3f)
                arcToRelative(9.2f, 9.2f, 0f, false, true, -2.43f, 0.31f)
            }
            path(
                fill = SolidColor(Color(0xFF374751)),
                fillAlpha = 0.1f
            ) {
                moveTo(47.44f, 47.17f)
                arcTo(12.4f, 12.4f, 0f, false, true, 42f, 48.41f)
                horizontalLineToRelative(-4f)
                arcToRelative(12.3f, 12.3f, 0f, false, true, -5.4f, -1.3f)
                lineToRelative(-0.44f, 1.47f)
                arcToRelative(12.36f, 12.36f, 0f, false, false, 5.84f, 1.52f)
                horizontalLineTo(42f)
                arcToRelative(12.06f, 12.06f, 0f, false, false, 5.83f, -1.46f)
                lineToRelative(-0.45f, -1.5f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFD9A87F))
            ) {
                moveTo(57.9f, 26.73f)
                verticalLineToRelative(2f)
                arcToRelative(3.59f, 3.59f, 0f, false, true, -3.6f, 3.59f)
                horizontalLineToRelative(-0.17f)
                verticalLineToRelative(-9.19f)
                horizontalLineToRelative(0.17f)
                arcToRelative(3.3f, 3.3f, 0f, false, true, 1.05f, 0.17f)
                arcToRelative(3.55f, 3.55f, 0f, false, true, 2.55f, 3.43f)
                close()
                moveToRelative(-35.8f, 0f)
                verticalLineToRelative(2f)
                arcToRelative(3.59f, 3.59f, 0f, false, false, 3.6f, 3.59f)
                horizontalLineToRelative(0.17f)
                verticalLineToRelative(-9.19f)
                horizontalLineToRelative(-0.17f)
                arcToRelative(3.3f, 3.3f, 0f, false, false, -1.05f, 0.17f)
                arcToRelative(3.55f, 3.55f, 0f, false, false, -2.55f, 3.43f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFD9A87F))
            ) {
                moveTo(54.3f, 22f)
                verticalLineToRelative(14.07f)
                arcTo(12.32f, 12.32f, 0f, false, true, 42f, 48.41f)
                horizontalLineToRelative(-4f)
                arcToRelative(12.32f, 12.32f, 0f, false, true, -12.3f, -12.34f)
                verticalLineTo(22f)
                arcToRelative(14.3f, 11.5f, 0f, false, true, 28.6f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF4A423E))
            ) {
                moveTo(24.2f, 24.4f)
                curveToRelative(-1.4f, -5.2f, -0.8f, -11.6f, 3.4f, -14f)
                curveToRelative(2.2f, -4f, 7.8f, -6f, 14f, -5.4f)
                curveToRelative(3.8f, -1.6f, 9.6f, -0.4f, 11.4f, 3.2f)
                curveToRelative(3.8f, 2.4f, 4.6f, 9.4f, 2.8f, 16.2f)
                lineToRelative(-1.8f, 1f)
                curveToRelative(-0.2f, -4.8f, -1.8f, -7.2f, -6.2f, -7.4f)
                curveToRelative(-5.4f, -0.2f, -11f, -1.2f, -15.8f, 0.2f)
                curveToRelative(-4.2f, 1.2f, -5.8f, 3f, -6f, 7.2f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(32.78f, 28.6f)
                arcToRelative(1.62f, 2.12f, 0f, true, false, 3.24f, 0f)
                arcToRelative(1.62f, 2.12f, 0f, true, false, -3.24f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(43.98f, 28.6f)
                arcToRelative(1.62f, 2.12f, 0f, true, false, 3.24f, 0f)
                arcToRelative(1.62f, 2.12f, 0f, true, false, -3.24f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(31.6f, 25.2f)
                horizontalLineToRelative(5.6f)
                arcToRelative(1.8f, 1.8f, 0f, false, true, 1.8f, 1.8f)
                verticalLineToRelative(3.2f)
                arcToRelative(1.8f, 1.8f, 0f, false, true, -1.8f, 1.8f)
                horizontalLineToRelative(-5.6f)
                arcToRelative(1.8f, 1.8f, 0f, false, true, -1.8f, -1.8f)
                verticalLineToRelative(-3.2f)
                arcToRelative(1.8f, 1.8f, 0f, false, true, 1.8f, -1.8f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(42.8f, 25.2f)
                horizontalLineToRelative(5.6f)
                arcToRelative(1.8f, 1.8f, 0f, false, true, 1.8f, 1.8f)
                verticalLineToRelative(3.2f)
                arcToRelative(1.8f, 1.8f, 0f, false, true, -1.8f, 1.8f)
                horizontalLineToRelative(-5.6f)
                arcToRelative(1.8f, 1.8f, 0f, false, true, -1.8f, -1.8f)
                verticalLineToRelative(-3.2f)
                arcToRelative(1.8f, 1.8f, 0f, false, true, 1.8f, -1.8f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(39f, 28.2f)
                horizontalLineTo(41f)
                moveTo(29.8f, 28.2f)
                horizontalLineTo(25.2f)
                moveTo(50.2f, 28.2f)
                horizontalLineTo(54.8f)
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(43.43f, 38.4f)
                horizontalLineToRelative(-6.86f)
                arcToRelative(3.43f, 3.43f, 0f, false, false, 6.86f, 0f)
            }
        }.build().also { _avatar32 = it }

    private var _avatar33: ImageVector? = null

    val Avatar33: ImageVector
        get() = _avatar33 ?: ImageVector.Builder(
            name = "DoctorAvatar.Avatar33",
            defaultWidth = 80.dp,
            defaultHeight = 88.dp,
            viewportWidth = 80f,
            viewportHeight = 88f,
        ).apply {
            path(
                fill = SolidColor(Color(0xFF4A423E))
            ) {
                moveTo(22.2f, 26.8f)
                curveToRelative(-1.4f, 6.6f, -1.6f, 13.4f, 0.6f, 17.2f)
                curveToRelative(1.4f, 2.2f, 4.8f, 2.8f, 8.6f, 2.8f)
                horizontalLineToRelative(17.2f)
                curveToRelative(3.8f, 0f, 7.2f, -0.6f, 8.6f, -2.8f)
                curveToRelative(2.2f, -3.8f, 2f, -10.6f, 0.6f, -17.2f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveTo(53.48f, 68.5f)
                lineTo(40f, 83.14f)
                lineTo(26.88f, 68.5f)
                lineToRelative(4.9f, -16.7f)
                horizontalLineToRelative(16.44f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(68.7f, 69.28f)
                arcToRelative(20.51f, 20.51f, 0f, false, false, -20.27f, -17.49f)
                horizontalLineToRelative(-0.17f)
                lineTo(40f, 83.14f)
                lineToRelative(-8.26f, -31.35f)
                horizontalLineToRelative(-0.17f)
                arcToRelative(20.49f, 20.49f, 0f, false, false, -20.26f, 17.49f)
                arcToRelative(31.35f, 31.35f, 0f, false, false, 57.39f, 0f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(50.54f, 64.64f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, 8.74f, 0f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, -8.74f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(55.03f, 52.98f)
                verticalLineToRelative(7.29f)
                moveToRelative(-30.19f, -7.29f)
                verticalLineToRelative(9.72f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19.1f, 73.39f)
                horizontalLineToRelative(-2.6f)
                verticalLineToRelative(-4.16f)
                curveToRelative(0f, -3.79f, 2.71f, -6.5f, 6f, -6.5f)
                horizontalLineTo(27f)
                arcToRelative(6f, 6f, 0f, false, true, 6f, 6f)
                verticalLineToRelative(4.7f)
                horizontalLineToRelative(-2.69f)
            }
            path(
                fill = SolidColor(Color(0xFFEAD3C1))
            ) {
                moveTo(40f, 56.49f)
                arcToRelative(9.6f, 9.6f, 0f, false, true, -5.59f, -1.8f)
                arcTo(9.3f, 9.3f, 0f, false, true, 32.68f, 53f)
                lineToRelative(-0.94f, -1.17f)
                lineTo(33.19f, 47f)
                horizontalLineToRelative(13.7f)
                lineToRelative(1.37f, 4.8f)
                lineToRelative(-1.19f, 1.38f)
                arcToRelative(9.37f, 9.37f, 0f, false, true, -4.64f, 3f)
                arcToRelative(9.2f, 9.2f, 0f, false, true, -2.43f, 0.31f)
            }
            path(
                fill = SolidColor(Color(0xFF374751)),
                fillAlpha = 0.1f
            ) {
                moveTo(32.76f, 48.42f)
                arcToRelative(12f, 12f, 0f, false, false, 14.48f, 0f)
                lineToRelative(-0.42f, -1.23f)
                arcToRelative(11.5f, 11.5f, 0f, false, true, -13.64f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFEAD3C1))
            ) {
                moveTo(58f, 31.49f)
                arcToRelative(1.7f, 1.7f, 0f, false, false, -0.81f, -0.2f)
                curveToRelative(0.28f, -3f, 0.44f, -12.29f, -7.85f, -16.11f)
                curveToRelative(-10f, -4.58f, -20.1f, 0.41f, -20.1f, 0.41f)
                arcToRelative(17.28f, 17.28f, 0f, false, false, -6.53f, 13.55f)
                arcToRelative(18f, 18f, 0f, false, false, 0.1f, 1.95f)
                lineToRelative(-0.21f, 0.05f)
                curveToRelative(-1.38f, 0.4f, -2f, 2.58f, -1.3f, 4.85f)
                reflectiveCurveToRelative(2.33f, 3.79f, 3.71f, 3.39f)
                arcToRelative(1.4f, 1.4f, 0f, false, false, 0.3f, -0.13f)
                curveTo(28.35f, 45.19f, 33.8f, 49.92f, 40f, 49.92f)
                reflectiveCurveTo(51.47f, 45f, 54.56f, 39.22f)
                curveToRelative(1.2f, 0.08f, 2.7f, -1f, 3.64f, -2.71f)
                curveToRelative(1.14f, -2.08f, 1.04f, -4.33f, -0.2f, -5.02f)
            }
            path(
                fill = SolidColor(Color(0xFF4A423E))
            ) {
                moveTo(22.2f, 20.5f)
                horizontalLineToRelative(8f)
                curveToRelative(-5f, 4.3f, -5.4f, 12.7f, -6.6f, 12.7f)
                curveToRelative(-1f, 0f, -1.8f, -5.8f, -1.4f, -12.7f)
                close()
                moveToRelative(35.6f, 0f)
                horizontalLineToRelative(-8f)
                curveToRelative(5f, 4.3f, 5.4f, 12.7f, 6.6f, 12.7f)
                curveToRelative(1f, 0f, 1.8f, -5.8f, 1.4f, -12.7f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveTo(21.6f, 19.6f)
                curveToRelative(-1.8f, -5.4f, 0.8f, -11.8f, 10f, -12.8f)
                curveToRelative(2.8f, -0.3f, 5.6f, -0.4f, 8.4f, -0.4f)
                reflectiveCurveToRelative(5.6f, 0.1f, 8.4f, 0.4f)
                curveToRelative(9.2f, 1f, 11.8f, 7.4f, 10f, 12.8f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveTo(22.4f, 18.6f)
                curveToRelative(5.4f, -1f, 11.4f, -1.4f, 17.6f, -1.4f)
                reflectiveCurveToRelative(12.2f, 0.4f, 17.6f, 1.4f)
                curveToRelative(0.8f, 0.2f, 1.2f, 0.9f, 1.1f, 1.8f)
                lineToRelative(-0.3f, 2.2f)
                curveToRelative(-0.1f, 0.7f, -0.7f, 1.1f, -1.4f, 1f)
                curveToRelative(-5.4f, -1.1f, -11.2f, -1.6f, -17f, -1.6f)
                reflectiveCurveToRelative(-11.6f, 0.5f, -17f, 1.6f)
                curveToRelative(-0.7f, 0.1f, -1.3f, -0.3f, -1.4f, -1f)
                lineToRelative(-0.3f, -2.2f)
                curveToRelative(-0.1f, -0.9f, 0.3f, -1.6f, 1.1f, -1.8f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751)),
                fillAlpha = 0.1f
            ) {
                moveTo(22.4f, 18.6f)
                curveToRelative(5.4f, -1f, 11.4f, -1.4f, 17.6f, -1.4f)
                reflectiveCurveToRelative(12.2f, 0.4f, 17.6f, 1.4f)
                curveToRelative(0.8f, 0.2f, 1.2f, 0.9f, 1.1f, 1.8f)
                lineToRelative(-0.3f, 2.2f)
                curveToRelative(-0.1f, 0.7f, -0.7f, 1.1f, -1.4f, 1f)
                curveToRelative(-5.4f, -1.1f, -11.2f, -1.6f, -17f, -1.6f)
                reflectiveCurveToRelative(-11.6f, 0.5f, -17f, 1.6f)
                curveToRelative(-0.7f, 0.1f, -1.3f, -0.3f, -1.4f, -1f)
                lineToRelative(-0.3f, -2.2f)
                curveToRelative(-0.1f, -0.9f, 0.3f, -1.6f, 1.1f, -1.8f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(33f, 32.56f)
                arcToRelative(2.2f, 1.56f, 0f, false, true, 4.4f, 0f)
                moveToRelative(5.2f, 0f)
                arcToRelative(2.2f, 1.56f, 0f, false, true, 4.4f, 0f)
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(43.43f, 40.82f)
                horizontalLineToRelative(-6.86f)
                arcToRelative(3.43f, 3.43f, 0f, false, false, 6.86f, 0f)
            }
        }.build().also { _avatar33 = it }

    private var _avatar34: ImageVector? = null

    val Avatar34: ImageVector
        get() = _avatar34 ?: ImageVector.Builder(
            name = "DoctorAvatar.Avatar34",
            defaultWidth = 80.dp,
            defaultHeight = 88.dp,
            viewportWidth = 80f,
            viewportHeight = 88f,
        ).apply {
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveTo(53.48f, 68.5f)
                lineTo(40f, 83.14f)
                lineTo(26.88f, 68.5f)
                lineToRelative(4.9f, -16.7f)
                horizontalLineToRelative(16.44f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(68.7f, 69.28f)
                arcToRelative(20.51f, 20.51f, 0f, false, false, -20.27f, -17.49f)
                horizontalLineToRelative(-0.17f)
                lineTo(40f, 83.14f)
                lineToRelative(-8.26f, -31.35f)
                horizontalLineToRelative(-0.17f)
                arcToRelative(20.49f, 20.49f, 0f, false, false, -20.26f, 17.49f)
                arcToRelative(31.35f, 31.35f, 0f, false, false, 57.39f, 0f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(50.54f, 64.64f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, 8.74f, 0f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, -8.74f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(55.03f, 52.98f)
                verticalLineToRelative(7.29f)
                moveToRelative(-30.19f, -7.29f)
                verticalLineToRelative(9.72f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19.1f, 73.39f)
                horizontalLineToRelative(-2.6f)
                verticalLineToRelative(-4.16f)
                curveToRelative(0f, -3.79f, 2.71f, -6.5f, 6f, -6.5f)
                horizontalLineTo(27f)
                arcToRelative(6f, 6f, 0f, false, true, 6f, 6f)
                verticalLineToRelative(4.7f)
                horizontalLineToRelative(-2.69f)
            }
            path(
                fill = SolidColor(Color(0xFFA47B6F))
            ) {
                moveTo(40f, 56.49f)
                arcToRelative(9.6f, 9.6f, 0f, false, true, -5.59f, -1.8f)
                arcTo(9.3f, 9.3f, 0f, false, true, 32.68f, 53f)
                lineToRelative(-0.94f, -1.17f)
                lineTo(33.19f, 47f)
                horizontalLineToRelative(13.7f)
                lineToRelative(1.37f, 4.8f)
                lineToRelative(-1.19f, 1.38f)
                arcToRelative(9.37f, 9.37f, 0f, false, true, -4.64f, 3f)
                arcToRelative(9.2f, 9.2f, 0f, false, true, -2.43f, 0.31f)
            }
            path(
                fill = SolidColor(Color(0xFF374751)),
                fillAlpha = 0.1f
            ) {
                moveTo(32.6f, 47.6f)
                arcToRelative(12.2f, 12.2f, 0f, false, false, 14.8f, 0f)
                lineToRelative(-0.35f, -1.1f)
                arcToRelative(11.8f, 11.8f, 0f, false, true, -14.1f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFA47B6F))
            ) {
                moveTo(55.3f, 25.8f)
                curveToRelative(1.93f, 0f, 2.4f, 0.47f, 2.4f, 2.4f)
                reflectiveCurveToRelative(-0.88f, 4.57f, -2.81f, 4.57f)
                close()
                moveToRelative(-30.6f, 0f)
                curveToRelative(-1.92f, 0f, -2.4f, 0.47f, -2.4f, 2.4f)
                reflectiveCurveToRelative(0.89f, 4.57f, 2.81f, 4.57f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFA47B6F))
            ) {
                moveTo(55.4f, 25.6f)
                curveToRelative(-0.1f, 8.8f, -1.8f, 23.4f, -15.4f, 23.4f)
                reflectiveCurveTo(24.7f, 34.4f, 24.6f, 25.6f)
                curveToRelative(0f, -7.2f, 6.2f, -11.2f, 15.4f, -11.2f)
                reflectiveCurveToRelative(15.4f, 4f, 15.4f, 11.2f)
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(24.6f, 21.8f)
                horizontalLineToRelative(2.2f)
                lineToRelative(-0.8f, 5.2f)
                horizontalLineToRelative(-1.4f)
                close()
                moveToRelative(30.8f, 0f)
                horizontalLineToRelative(-2.2f)
                lineToRelative(0.8f, 5.2f)
                horizontalLineToRelative(1.4f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveTo(24f, 19.6f)
                curveToRelative(-1.6f, -5.4f, 0.8f, -11.8f, 8.8f, -12.8f)
                curveToRelative(2.4f, -0.3f, 4.8f, -0.4f, 7.2f, -0.4f)
                reflectiveCurveToRelative(4.8f, 0.1f, 7.2f, 0.4f)
                curveToRelative(8f, 1f, 10.4f, 7.4f, 8.8f, 12.8f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveTo(24.6f, 18.6f)
                curveToRelative(4.8f, -0.9f, 10f, -1.3f, 15.4f, -1.3f)
                reflectiveCurveToRelative(10.6f, 0.4f, 15.4f, 1.3f)
                curveToRelative(0.7f, 0.2f, 1.1f, 0.8f, 1f, 1.7f)
                lineToRelative(-0.3f, 2.1f)
                curveToRelative(-0.1f, 0.7f, -0.7f, 1.1f, -1.3f, 1f)
                curveToRelative(-4.8f, -1f, -9.8f, -1.4f, -14.8f, -1.4f)
                reflectiveCurveToRelative(-10f, 0.4f, -14.8f, 1.4f)
                curveToRelative(-0.6f, 0.1f, -1.2f, -0.3f, -1.3f, -1f)
                lineToRelative(-0.3f, -2.1f)
                curveToRelative(-0.1f, -0.9f, 0.3f, -1.5f, 1f, -1.7f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751)),
                fillAlpha = 0.1f
            ) {
                moveTo(24.6f, 18.6f)
                curveToRelative(4.8f, -0.9f, 10f, -1.3f, 15.4f, -1.3f)
                reflectiveCurveToRelative(10.6f, 0.4f, 15.4f, 1.3f)
                curveToRelative(0.7f, 0.2f, 1.1f, 0.8f, 1f, 1.7f)
                lineToRelative(-0.3f, 2.1f)
                curveToRelative(-0.1f, 0.7f, -0.7f, 1.1f, -1.3f, 1f)
                curveToRelative(-4.8f, -1f, -9.8f, -1.4f, -14.8f, -1.4f)
                reflectiveCurveToRelative(-10f, 0.4f, -14.8f, 1.4f)
                curveToRelative(-0.6f, 0.1f, -1.2f, -0.3f, -1.3f, -1f)
                lineToRelative(-0.3f, -2.1f)
                curveToRelative(-0.1f, -0.9f, 0.3f, -1.5f, 1f, -1.7f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(32.78f, 29f)
                arcToRelative(1.62f, 2.12f, 0f, true, false, 3.24f, 0f)
                arcToRelative(1.62f, 2.12f, 0f, true, false, -3.24f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(43.98f, 29f)
                arcToRelative(1.62f, 2.12f, 0f, true, false, 3.24f, 0f)
                arcToRelative(1.62f, 2.12f, 0f, true, false, -3.24f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFFFFFFFF)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(30f, 29f)
                arcToRelative(4.4f, 4.4f, 0f, true, false, 8.8f, 0f)
                arcToRelative(4.4f, 4.4f, 0f, true, false, -8.8f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFFFFFFFF)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(41.2f, 29f)
                arcToRelative(4.4f, 4.4f, 0f, true, false, 8.8f, 0f)
                arcToRelative(4.4f, 4.4f, 0f, true, false, -8.8f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFFFFFFFF)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(38.8f, 29f)
                horizontalLineTo(41.2f)
                moveTo(30f, 29f)
                horizontalLineTo(24.6f)
                moveTo(50f, 29f)
                horizontalLineTo(55.4f)
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(32.6f, 38.6f)
                curveToRelative(0f, -2.4f, 3.2f, -3.2f, 7.4f, -3.2f)
                reflectiveCurveToRelative(7.4f, 0.8f, 7.4f, 3.2f)
                curveToRelative(0f, 6f, -3.2f, 10.6f, -7.4f, 10.6f)
                reflectiveCurveToRelative(-7.4f, -4.6f, -7.4f, -10.6f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(43.43f, 38.8f)
                horizontalLineToRelative(-6.86f)
                arcToRelative(3.43f, 3.43f, 0f, false, false, 6.86f, 0f)
            }
        }.build().also { _avatar34 = it }

    private var _avatar35: ImageVector? = null

    val Avatar35: ImageVector
        get() = _avatar35 ?: ImageVector.Builder(
            name = "DoctorAvatar.Avatar35",
            defaultWidth = 80.dp,
            defaultHeight = 88.dp,
            viewportWidth = 80f,
            viewportHeight = 88f,
        ).apply {
            path(
                fill = SolidColor(Color(0xFFFFFFFF))
            ) {
                moveTo(53.85f, 67.93f)
                lineTo(40f, 83f)
                lineTo(26.5f, 67.93f)
                lineToRelative(5f, -17.16f)
                horizontalLineToRelative(17f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFA47B6F))
            ) {
                moveTo(40.17f, 53.64f)
                arcToRelative(10f, 10f, 0f, false, true, -5.72f, -1.8f)
                arcToRelative(9.6f, 9.6f, 0f, false, true, -1.81f, -1.74f)
                lineToRelative(-1f, -1.16f)
                lineToRelative(1.46f, -4.8f)
                horizontalLineToRelative(14.11f)
                lineToRelative(1.41f, 4.8f)
                lineToRelative(-1.23f, 1.38f)
                arcToRelative(9.6f, 9.6f, 0f, false, true, -4.75f, 3f)
                arcToRelative(10.2f, 10.2f, 0f, false, true, -2.47f, 0.32f)
            }
            path(
                fill = SolidColor(Color(0xFF374751)),
                fillAlpha = 0.1f
            ) {
                moveTo(47.44f, 48.3f)
                arcTo(12.4f, 12.4f, 0f, false, true, 41f, 49.7f)
                horizontalLineToRelative(-2f)
                arcToRelative(12.3f, 12.3f, 0f, false, true, -6.4f, -1.4f)
                lineToRelative(-0.44f, 1.47f)
                arcToRelative(12.36f, 12.36f, 0f, false, false, 6.84f, 1.52f)
                horizontalLineToRelative(2f)
                arcToRelative(12.06f, 12.06f, 0f, false, false, 6.83f, -1.46f)
                lineToRelative(-0.39f, -1.53f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(69.51f, 68.75f)
                arcToRelative(21.08f, 21.08f, 0f, false, false, -20.84f, -18f)
                horizontalLineToRelative(-0.17f)
                lineTo(40f, 83f)
                lineToRelative(-8.5f, -32.23f)
                horizontalLineToRelative(-0.17f)
                arcToRelative(21.08f, 21.08f, 0f, false, false, -20.84f, 18f)
                arcToRelative(32.24f, 32.24f, 0f, false, false, 59f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(50.53f, 63.98f)
                arcToRelative(4.5f, 4.5f, 0f, true, false, 9f, 0f)
                arcToRelative(4.5f, 4.5f, 0f, true, false, -9f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(55.16f, 51.99f)
                verticalLineToRelative(7.5f)
                moveToRelative(-31.05f, -7.5f)
                verticalLineToRelative(9.99f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(18.2f, 73f)
                horizontalLineToRelative(-2.67f)
                verticalLineToRelative(-4.28f)
                curveToRelative(0f, -3.9f, 2.78f, -6.69f, 6.19f, -6.69f)
                horizontalLineToRelative(4.62f)
                arcToRelative(6.19f, 6.19f, 0f, false, true, 6.18f, 6.19f)
                verticalLineToRelative(4.83f)
                horizontalLineToRelative(-2.77f)
            }
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveToRelative(40.01f, 49.82f)
                lineToRelative(4.28f, 4.28f)
                lineToRelative(-4.28f, 4.28f)
                lineToRelative(-4.28f, -4.28f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveToRelative(43.99f, 67.97f)
                lineToRelative(-3.98f, -15.02f)
                lineToRelative(-3.98f, 15.02f)
                lineTo(40.01f, 83f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(55.6f, 25.5f)
                curveToRelative(0.6f, -2.5f, 1f, -5.8f, 0.6f, -9.2f)
                curveToRelative(-0.7f, -6f, -6.2f, -10.6f, -15.6f, -10.8f)
                curveToRelative(-7.4f, -0.2f, -14.6f, 3.5f, -15.9f, 9.8f)
                curveToRelative(-0.6f, 3f, -0.3f, 6.8f, 0.3f, 10.2f)
                horizontalLineToRelative(30.6f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFA47B6F))
            ) {
                moveTo(26.8f, 25.75f)
                verticalLineToRelative(7.15f)
                horizontalLineToRelative(-0.15f)
                arcTo(3.61f, 3.61f, 0f, false, true, 23f, 29.3f)
                verticalLineToRelative(-0.93f)
                arcTo(3.62f, 3.62f, 0f, false, true, 25.5f, 25f)
                reflectiveCurveToRelative(1.3f, -0.49f, 1.3f, 0.75f)
                close()
                moveToRelative(26.41f, 0f)
                verticalLineToRelative(7.15f)
                horizontalLineToRelative(0.15f)
                arcTo(3.61f, 3.61f, 0f, false, false, 57f, 29.3f)
                verticalLineToRelative(-0.93f)
                arcTo(3.61f, 3.61f, 0f, false, false, 54.51f, 25f)
                reflectiveCurveToRelative(-1.3f, -0.49f, -1.3f, 0.75f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFA47B6F))
            ) {
                moveTo(54.3f, 21.8f)
                lineToRelative(-1f, 14.1f)
                arcTo(12.3f, 12.3f, 0f, false, true, 41f, 48.2f)
                horizontalLineToRelative(-2f)
                arcToRelative(12.3f, 12.3f, 0f, false, true, -12.3f, -12.3f)
                lineToRelative(-1f, -14.1f)
                curveToRelative(0f, -5.4f, 5.8f, -9.4f, 14.3f, -9.4f)
                reflectiveCurveToRelative(14.3f, 4f, 14.3f, 9.4f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(55.6f, 25.5f)
                curveToRelative(0.6f, -2.5f, 1f, -5.8f, 0.6f, -9.2f)
                curveToRelative(-0.7f, -6f, -6.2f, -10.6f, -15.6f, -10.8f)
                curveToRelative(-7.4f, -0.2f, -14.6f, 3.5f, -15.9f, 9.8f)
                curveToRelative(-0.6f, 3f, -0.3f, 6.8f, 0.3f, 10.2f)
                curveToRelative(0.3f, 1.2f, 1.4f, 1.3f, 1.6f, -0.2f)
                lineToRelative(0.4f, -5.4f)
                curveToRelative(0.2f, -2.2f, 1.4f, -4f, 3.6f, -4.5f)
                curveToRelative(5.4f, -1.2f, 12.2f, -0.8f, 17.6f, -2.2f)
                curveToRelative(2.4f, -0.6f, 4.4f, 1.4f, 4.8f, 4.4f)
                lineToRelative(0.7f, 7.7f)
                curveToRelative(0.2f, 1.5f, 1.5f, 1.5f, 1.9f, 0.2f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(54.5f, 29f)
                lineToRelative(-0.5f, 6.9f)
                arcTo(14f, 14f, 0f, false, true, 40f, 49.9f)
                arcToRelative(14f, 14f, 0f, false, true, -14f, -14f)
                lineTo(25.5f, 29f)
                horizontalLineToRelative(1.8f)
                lineToRelative(0.7f, 5.5f)
                curveToRelative(0.5f, 3.6f, 2.6f, 6.5f, 5.8f, 7.7f)
                curveToRelative(1.8f, 0.7f, 3.9f, 1f, 6.2f, 1f)
                reflectiveCurveToRelative(4.4f, -0.3f, 6.2f, -1f)
                curveToRelative(3.2f, -1.2f, 5.3f, -4.1f, 5.8f, -7.7f)
                lineToRelative(0.7f, -5.5f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFFFFFFF))
            ) {
                moveTo(43.43f, 38.6f)
                horizontalLineToRelative(-6.86f)
                arcToRelative(3.43f, 3.43f, 0f, false, false, 6.86f, 0f)
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(40f, 35.1f)
                curveToRelative(-2.8f, 0f, -5.4f, 0.8f, -6.6f, 2.3f)
                curveToRelative(-0.3f, 0.4f, 0f, 1f, 0.5f, 1f)
                curveToRelative(1.8f, 0f, 3.9f, -0.7f, 6.1f, -0.7f)
                reflectiveCurveToRelative(4.3f, 0.7f, 6.1f, 0.7f)
                curveToRelative(0.5f, 0f, 0.8f, -0.6f, 0.5f, -1f)
                curveToRelative(-1.2f, -1.5f, -3.8f, -2.3f, -6.6f, -2.3f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(33.8f, 28.9f)
                arcToRelative(3.28f, 3.28f, 0f, false, true, -2.12f, -1.1f)
                arcToRelative(3.28f, 3.28f, 0f, false, true, 2.12f, -1.1f)
                arcToRelative(3.28f, 3.28f, 0f, false, true, 2.12f, 1.1f)
                arcToRelative(3.28f, 3.28f, 0f, false, true, -2.12f, 1.1f)
                moveToRelative(12.4f, 0f)
                arcToRelative(3.28f, 3.28f, 0f, false, true, -2.12f, -1.1f)
                arcToRelative(3.28f, 3.28f, 0f, false, true, 2.12f, -1.1f)
                arcToRelative(3.28f, 3.28f, 0f, false, true, 2.12f, 1.1f)
                arcToRelative(3.28f, 3.28f, 0f, false, true, -2.12f, 1.1f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(28.9f, 27.8f)
                arcToRelative(4.9f, 4.9f, 0f, true, false, 9.8f, 0f)
                arcToRelative(4.9f, 4.9f, 0f, true, false, -9.8f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(41.3f, 27.8f)
                arcToRelative(4.9f, 4.9f, 0f, true, false, 9.8f, 0f)
                arcToRelative(4.9f, 4.9f, 0f, true, false, -9.8f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(38.7f, 27.6f)
                arcToRelative(2.4f, 2.4f, 0f, false, true, 2.6f, 0f)
                moveTo(25.8f, 27.6f)
                horizontalLineToRelative(3.1f)
                moveToRelative(22.2f, 0f)
                horizontalLineToRelative(3.1f)
                moveTo(36.4f, 19.6f)
                horizontalLineToRelative(7.2f)
            }
        }.build().also { _avatar35 = it }

    private var _avatar36: ImageVector? = null

    val Avatar36: ImageVector
        get() = _avatar36 ?: ImageVector.Builder(
            name = "DoctorAvatar.Avatar36",
            defaultWidth = 80.dp,
            defaultHeight = 88.dp,
            viewportWidth = 80f,
            viewportHeight = 88f,
        ).apply {
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(10f, 14f)
                arcToRelative(9.5f, 9.5f, 0f, true, false, 19f, 0f)
                arcToRelative(9.5f, 9.5f, 0f, true, false, -19f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(51f, 14f)
                arcToRelative(9.5f, 9.5f, 0f, true, false, 19f, 0f)
                arcToRelative(9.5f, 9.5f, 0f, true, false, -19f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFFFFFFF))
            ) {
                moveTo(53.48f, 68.5f)
                lineTo(40f, 83.14f)
                lineTo(26.88f, 68.5f)
                lineToRelative(4.9f, -16.7f)
                horizontalLineToRelative(16.44f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(68.7f, 69.28f)
                arcToRelative(20.51f, 20.51f, 0f, false, false, -20.27f, -17.49f)
                horizontalLineToRelative(-0.17f)
                lineTo(40f, 83.14f)
                lineToRelative(-8.26f, -31.35f)
                horizontalLineToRelative(-0.17f)
                arcToRelative(20.49f, 20.49f, 0f, false, false, -20.26f, 17.49f)
                arcToRelative(31.35f, 31.35f, 0f, false, false, 57.39f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(50.54f, 64.64f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, 8.74f, 0f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, -8.74f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(55.03f, 52.98f)
                verticalLineToRelative(7.29f)
                moveToRelative(-30.19f, -7.29f)
                verticalLineToRelative(9.72f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19.1f, 73.39f)
                horizontalLineToRelative(-2.6f)
                verticalLineToRelative(-4.16f)
                curveToRelative(0f, -3.79f, 2.71f, -6.5f, 6f, -6.5f)
                horizontalLineTo(27f)
                arcToRelative(6f, 6f, 0f, false, true, 6f, 6f)
                verticalLineToRelative(4.7f)
                horizontalLineToRelative(-2.69f)
            }
            path(
                fill = SolidColor(Color(0xFFA47B6F))
            ) {
                moveTo(40f, 56.49f)
                arcToRelative(9.6f, 9.6f, 0f, false, true, -5.59f, -1.8f)
                arcTo(9.3f, 9.3f, 0f, false, true, 32.68f, 53f)
                lineToRelative(-0.94f, -1.17f)
                lineTo(33.19f, 47f)
                horizontalLineToRelative(13.7f)
                lineToRelative(1.37f, 4.8f)
                lineToRelative(-1.19f, 1.38f)
                arcToRelative(9.37f, 9.37f, 0f, false, true, -4.64f, 3f)
                arcToRelative(9.2f, 9.2f, 0f, false, true, -2.43f, 0.31f)
            }
            path(
                fill = SolidColor(Color(0xFF374751)),
                fillAlpha = 0.1f
            ) {
                moveTo(32.76f, 48.42f)
                arcToRelative(12f, 12f, 0f, false, false, 14.48f, 0f)
                lineToRelative(-0.42f, -1.23f)
                arcToRelative(11.5f, 11.5f, 0f, false, true, -13.64f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFA47B6F))
            ) {
                moveTo(58f, 31.49f)
                arcToRelative(1.7f, 1.7f, 0f, false, false, -0.81f, -0.2f)
                curveToRelative(0.28f, -3f, 0.44f, -12.29f, -7.85f, -16.11f)
                curveToRelative(-10f, -4.58f, -20.1f, 0.41f, -20.1f, 0.41f)
                arcToRelative(17.28f, 17.28f, 0f, false, false, -6.53f, 13.55f)
                arcToRelative(18f, 18f, 0f, false, false, 0.1f, 1.95f)
                lineToRelative(-0.21f, 0.05f)
                curveToRelative(-1.38f, 0.4f, -2f, 2.58f, -1.3f, 4.85f)
                reflectiveCurveToRelative(2.33f, 3.79f, 3.71f, 3.39f)
                arcToRelative(1.4f, 1.4f, 0f, false, false, 0.3f, -0.13f)
                curveTo(28.35f, 45.19f, 33.8f, 49.92f, 40f, 49.92f)
                reflectiveCurveTo(51.47f, 45f, 54.56f, 39.22f)
                curveToRelative(1.2f, 0.08f, 2.7f, -1f, 3.64f, -2.71f)
                curveToRelative(1.14f, -2.08f, 1.04f, -4.33f, -0.2f, -5.02f)
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(40f, 9f)
                curveToRelative(-10.2f, 0f, -17.8f, 6.2f, -17.8f, 16.2f)
                curveToRelative(0f, 5f, 1.2f, 8.8f, 2.1f, 8.8f)
                curveToRelative(1.1f, 0f, -0.9f, -9.2f, 4.2f, -9.8f)
                curveToRelative(4.8f, -0.6f, 9.9f, -1.7f, 11.1f, -5.6f)
                curveToRelative(0.1f, -0.4f, 0.3f, -0.4f, 0.4f, 0f)
                curveToRelative(1.2f, 3.9f, 6.3f, 5f, 11.1f, 5.6f)
                curveToRelative(5.1f, 0.6f, 3.1f, 9.8f, 4.2f, 9.8f)
                curveToRelative(0.9f, 0f, 2.1f, -3.8f, 2.1f, -8.8f)
                curveTo(57.8f, 15.2f, 50.2f, 9f, 40f, 9f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF00B291)),
                strokeLineWidth = 2.5f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(24.2f, 21.2f)
                lineTo(29.4f, 14.2f)
                moveToRelative(26.4f, 7f)
                lineToRelative(-5.2f, -7f)
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(32.82f, 32.4f)
                arcToRelative(1.78f, 2.38f, 0f, true, false, 3.56f, 0f)
                arcToRelative(1.78f, 2.38f, 0f, true, false, -3.56f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(43.62f, 32.4f)
                arcToRelative(1.78f, 2.38f, 0f, true, false, 3.56f, 0f)
                arcToRelative(1.78f, 2.38f, 0f, true, false, -3.56f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(43.43f, 40.82f)
                horizontalLineToRelative(-6.86f)
                arcToRelative(3.43f, 3.43f, 0f, false, false, 6.86f, 0f)
            }
        }.build().also { _avatar36 = it }

    private var _avatar37: ImageVector? = null

    val Avatar37: ImageVector
        get() = _avatar37 ?: ImageVector.Builder(
            name = "DoctorAvatar.Avatar37",
            defaultWidth = 80.dp,
            defaultHeight = 88.dp,
            viewportWidth = 80f,
            viewportHeight = 88f,
        ).apply {
            path(
                fill = SolidColor(Color(0xFFFFFFFF))
            ) {
                moveTo(53.48f, 68.5f)
                lineTo(40f, 83.14f)
                lineTo(26.88f, 68.5f)
                lineToRelative(4.9f, -16.7f)
                horizontalLineToRelative(16.44f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveTo(40f, 7.5f)
                curveToRelative(-11.8f, 0f, -20.4f, 8.8f, -20.4f, 21.8f)
                curveToRelative(0f, 10f, 1.4f, 19.8f, 3f, 27.2f)
                curveToRelative(4.2f, 3.2f, 9.4f, 10f, 17.4f, 10f)
                reflectiveCurveToRelative(13.2f, -6.8f, 17.4f, -10f)
                curveToRelative(1.6f, -7.4f, 3f, -17.2f, 3f, -27.2f)
                curveTo(60.4f, 16.3f, 51.8f, 7.5f, 40f, 7.5f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751)),
                fillAlpha = 0.1f
            ) {
                moveTo(28f, 53.5f)
                curveToRelative(6.5f, 4.2f, 14.5f, 4.4f, 23f, 1.2f)
                lineToRelative(-0.4f, 2.2f)
                curveToRelative(-8.2f, 3f, -16f, 2.8f, -22.4f, -1.2f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(68.7f, 69.28f)
                arcToRelative(20.51f, 20.51f, 0f, false, false, -20.27f, -17.49f)
                horizontalLineToRelative(-0.17f)
                lineTo(40f, 83.14f)
                lineToRelative(-8.26f, -31.35f)
                horizontalLineToRelative(-0.17f)
                arcToRelative(20.49f, 20.49f, 0f, false, false, -20.26f, 17.49f)
                arcToRelative(31.35f, 31.35f, 0f, false, false, 57.39f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(50.54f, 64.64f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, 8.74f, 0f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, -8.74f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(55.03f, 52.98f)
                verticalLineToRelative(7.29f)
                moveToRelative(-30.19f, -7.29f)
                verticalLineToRelative(9.72f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19.1f, 73.39f)
                horizontalLineToRelative(-2.6f)
                verticalLineToRelative(-4.16f)
                curveToRelative(0f, -3.79f, 2.71f, -6.5f, 6f, -6.5f)
                horizontalLineTo(27f)
                arcToRelative(6f, 6f, 0f, false, true, 6f, 6f)
                verticalLineToRelative(4.7f)
                horizontalLineToRelative(-2.69f)
            }
            path(
                fill = SolidColor(Color(0xFF374751)),
                fillAlpha = 0.1f
            ) {
            }
            path(
                fill = SolidColor(Color(0xFF374751)),
                fillAlpha = 0.1f
            ) {
                moveTo(38.5f, 19.5f)
                curveToRelative(4.4f, -3.4f, 8.8f, -5.9f, 12.8f, -7.4f)
                curveToRelative(0.8f, 0.6f, 1.6f, 1.3f, 2.2f, 2.1f)
                curveToRelative(-4f, 1.6f, -8.6f, 4f, -13.6f, 6.8f)
                close()
                moveTo(32.4f, 46.2f)
                curveToRelative(2.2f, 2.8f, 4.8f, 4.8f, 7.6f, 4.8f)
                reflectiveCurveToRelative(5.4f, -2f, 7.6f, -4.8f)
                curveToRelative(-2.2f, 2.2f, -4.8f, 3.5f, -7.6f, 3.5f)
                reflectiveCurveToRelative(-5.4f, -1.3f, -7.6f, -3.5f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFD9A87F))
            ) {
                moveTo(40f, 18.8f)
                curveToRelative(-6.5f, 1f, -13.8f, 5.7f, -13.8f, 12.5f)
                curveToRelative(0f, 9.6f, 6f, 18.4f, 13.8f, 18.4f)
                reflectiveCurveToRelative(13.8f, -8.8f, 13.8f, -18.4f)
                curveToRelative(0f, -6.8f, -7.3f, -11.5f, -13.8f, -12.5f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(32.6f, 32.4f)
                curveToRelative(0f, -0.95f, 1.05f, -1.7f, 2.35f, -1.7f)
                reflectiveCurveToRelative(2.35f, 0.75f, 2.35f, 1.7f)
                moveToRelative(5.4f, 0f)
                curveToRelative(0f, -0.95f, 1.05f, -1.7f, 2.35f, -1.7f)
                reflectiveCurveToRelative(2.35f, 0.75f, 2.35f, 1.7f)
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(43.43f, 40.6f)
                horizontalLineToRelative(-6.86f)
                arcToRelative(3.43f, 3.43f, 0f, false, false, 6.86f, 0f)
            }
        }.build().also { _avatar37 = it }

    private var _avatar38: ImageVector? = null

    val Avatar38: ImageVector
        get() = _avatar38 ?: ImageVector.Builder(
            name = "DoctorAvatar.Avatar38",
            defaultWidth = 80.dp,
            defaultHeight = 88.dp,
            viewportWidth = 80f,
            viewportHeight = 88f,
        ).apply {
            path(
                fill = SolidColor(Color(0xFF4A423E))
            ) {
                moveTo(21.8f, 25.5f)
                arcToRelative(18.2f, 17.8f, 0f, true, false, 36.4f, 0f)
                arcToRelative(18.2f, 17.8f, 0f, true, false, -36.4f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveTo(53.48f, 68.5f)
                lineTo(40f, 83.14f)
                lineTo(26.88f, 68.5f)
                lineToRelative(4.9f, -16.7f)
                horizontalLineToRelative(16.44f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(68.7f, 69.28f)
                arcToRelative(20.51f, 20.51f, 0f, false, false, -20.27f, -17.49f)
                horizontalLineToRelative(-0.17f)
                lineTo(40f, 83.14f)
                lineToRelative(-8.26f, -31.35f)
                horizontalLineToRelative(-0.17f)
                arcToRelative(20.49f, 20.49f, 0f, false, false, -20.26f, 17.49f)
                arcToRelative(31.35f, 31.35f, 0f, false, false, 57.39f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(50.54f, 64.64f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, 8.74f, 0f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, -8.74f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(55.03f, 52.98f)
                verticalLineToRelative(7.29f)
                moveToRelative(-30.19f, -7.29f)
                verticalLineToRelative(9.72f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19.1f, 73.39f)
                horizontalLineToRelative(-2.6f)
                verticalLineToRelative(-4.16f)
                curveToRelative(0f, -3.79f, 2.71f, -6.5f, 6f, -6.5f)
                horizontalLineTo(27f)
                arcToRelative(6f, 6f, 0f, false, true, 6f, 6f)
                verticalLineToRelative(4.7f)
                horizontalLineToRelative(-2.69f)
            }
            path(
                fill = SolidColor(Color(0xFFD9A87F))
            ) {
                moveTo(40f, 56.49f)
                arcToRelative(9.6f, 9.6f, 0f, false, true, -5.59f, -1.8f)
                arcTo(9.3f, 9.3f, 0f, false, true, 32.68f, 53f)
                lineToRelative(-0.94f, -1.17f)
                lineTo(33.19f, 47f)
                horizontalLineToRelative(13.7f)
                lineToRelative(1.37f, 4.8f)
                lineToRelative(-1.19f, 1.38f)
                arcToRelative(9.37f, 9.37f, 0f, false, true, -4.64f, 3f)
                arcToRelative(9.2f, 9.2f, 0f, false, true, -2.43f, 0.31f)
            }
            path(
                fill = SolidColor(Color(0xFF374751)),
                fillAlpha = 0.1f
            ) {
                moveTo(32.76f, 48.42f)
                arcToRelative(12f, 12f, 0f, false, false, 14.48f, 0f)
                lineToRelative(-0.42f, -1.23f)
                arcToRelative(11.5f, 11.5f, 0f, false, true, -13.64f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF4A423E))
            ) {
                moveTo(19.4f, 39.2f)
                arcToRelative(3.4f, 4f, 0f, true, false, 6.8f, 0f)
                arcToRelative(3.4f, 4f, 0f, true, false, -6.8f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF4A423E))
            ) {
                moveTo(18.4f, 44.8f)
                arcToRelative(3.1f, 3.8f, 0f, true, false, 6.2f, 0f)
                arcToRelative(3.1f, 3.8f, 0f, true, false, -6.2f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF4A423E))
            ) {
                moveTo(17.4f, 50f)
                arcToRelative(2.8f, 3.5f, 0f, true, false, 5.6f, 0f)
                arcToRelative(2.8f, 3.5f, 0f, true, false, -5.6f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF4A423E))
            ) {
                moveTo(18f, 52.8f)
                curveToRelative(0.6f, 2.2f, 1.8f, 3.6f, 2.5f, 3.6f)
                reflectiveCurveToRelative(1.8f, -1.4f, 2.1f, -3.6f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF4A423E))
            ) {
                moveTo(53.8f, 39.2f)
                arcToRelative(3.4f, 4f, 0f, true, false, 6.8f, 0f)
                arcToRelative(3.4f, 4f, 0f, true, false, -6.8f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF4A423E))
            ) {
                moveTo(55.4f, 44.8f)
                arcToRelative(3.1f, 3.8f, 0f, true, false, 6.2f, 0f)
                arcToRelative(3.1f, 3.8f, 0f, true, false, -6.2f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF4A423E))
            ) {
                moveTo(57f, 50f)
                arcToRelative(2.8f, 3.5f, 0f, true, false, 5.6f, 0f)
                arcToRelative(2.8f, 3.5f, 0f, true, false, -5.6f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF4A423E))
            ) {
                moveTo(57.4f, 52.8f)
                curveToRelative(0.3f, 2.2f, 1.4f, 3.6f, 2.1f, 3.6f)
                reflectiveCurveToRelative(1.9f, -1.4f, 2.5f, -3.6f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF00B291)),
                strokeLineWidth = 2.2f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(18f, 52.2f)
                horizontalLineToRelative(4.4f)
                moveToRelative(35.2f, 0f)
                horizontalLineTo(62f)
            }
            path(
                fill = SolidColor(Color(0xFFD9A87F))
            ) {
                moveTo(58f, 31.49f)
                arcToRelative(1.7f, 1.7f, 0f, false, false, -0.81f, -0.2f)
                curveToRelative(0.28f, -3f, 0.44f, -12.29f, -7.85f, -16.11f)
                curveToRelative(-10f, -4.58f, -20.1f, 0.41f, -20.1f, 0.41f)
                arcToRelative(17.28f, 17.28f, 0f, false, false, -6.53f, 13.55f)
                arcToRelative(18f, 18f, 0f, false, false, 0.1f, 1.95f)
                lineToRelative(-0.21f, 0.05f)
                curveToRelative(-1.38f, 0.4f, -2f, 2.58f, -1.3f, 4.85f)
                reflectiveCurveToRelative(2.33f, 3.79f, 3.71f, 3.39f)
                arcToRelative(1.4f, 1.4f, 0f, false, false, 0.3f, -0.13f)
                curveTo(28.35f, 45.19f, 33.8f, 49.92f, 40f, 49.92f)
                reflectiveCurveTo(51.47f, 45f, 54.56f, 39.22f)
                curveToRelative(1.2f, 0.08f, 2.7f, -1f, 3.64f, -2.71f)
                curveToRelative(1.14f, -2.08f, 1.04f, -4.33f, -0.2f, -5.02f)
            }
            path(
                fill = SolidColor(Color(0xFF4A423E))
            ) {
                moveTo(40f, 7.7f)
                curveToRelative(-10.3f, 0f, -18.2f, 6.6f, -18.2f, 17.3f)
                curveToRelative(0f, 5.4f, 1.3f, 10.6f, 2.3f, 10.6f)
                curveToRelative(1.2f, 0f, -0.6f, -9.5f, 4.2f, -11.2f)
                curveToRelative(4.8f, -1.7f, 10.2f, -3.4f, 11.5f, -7.4f)
                curveToRelative(0.1f, -0.4f, 0.3f, -0.4f, 0.4f, 0f)
                curveToRelative(1.3f, 4f, 6.7f, 5.7f, 11.5f, 7.4f)
                curveToRelative(4.8f, 1.7f, 3f, 11.2f, 4.2f, 11.2f)
                curveToRelative(1f, 0f, 2.3f, -5.2f, 2.3f, -10.6f)
                curveTo(58.2f, 14.3f, 50.3f, 7.7f, 40f, 7.7f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(32.1f, 32.4f)
                arcToRelative(1.6f, 2.15f, 0f, true, false, 3.2f, 0f)
                arcToRelative(1.6f, 2.15f, 0f, true, false, -3.2f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(44.7f, 32.4f)
                arcToRelative(1.6f, 2.15f, 0f, true, false, 3.2f, 0f)
                arcToRelative(1.6f, 2.15f, 0f, true, false, -3.2f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(43.43f, 41.2f)
                horizontalLineToRelative(-6.86f)
                arcToRelative(3.43f, 3.43f, 0f, false, false, 6.86f, 0f)
            }
            path(
                stroke = SolidColor(Color(0xFFFFFFFF)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(34.8f, 35.8f)
                horizontalLineToRelative(-2.2f)
                arcToRelative(3.4f, 3.4f, 0f, false, true, -3.4f, -3.4f)
                verticalLineToRelative(-0.8f)
                arcToRelative(2.2f, 2.2f, 0f, false, true, 2.2f, -2.2f)
                horizontalLineTo(36f)
                arcToRelative(2.2f, 2.2f, 0f, false, true, 2.2f, 2.2f)
                verticalLineToRelative(0.8f)
                arcToRelative(3.4f, 3.4f, 0f, false, true, -3.4f, 3.4f)
                close()
                moveToRelative(12.6f, 0f)
                horizontalLineToRelative(-2.2f)
                arcToRelative(3.4f, 3.4f, 0f, false, true, -3.4f, -3.4f)
                verticalLineToRelative(-0.8f)
                arcToRelative(2.2f, 2.2f, 0f, false, true, 2.2f, -2.2f)
                horizontalLineToRelative(4.6f)
                arcToRelative(2.2f, 2.2f, 0f, false, true, 2.2f, 2.2f)
                verticalLineToRelative(0.8f)
                arcToRelative(3.4f, 3.4f, 0f, false, true, -3.4f, 3.4f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFFFFFFFF)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(38.2f, 31.8f)
                horizontalLineTo(41.8f)
                moveTo(29.2f, 31.8f)
                horizontalLineTo(22.7f)
                moveTo(50.8f, 31.8f)
                horizontalLineTo(57.3f)
            }
        }.build().also { _avatar38 = it }

    private var _avatar39: ImageVector? = null

    val Avatar39: ImageVector
        get() = _avatar39 ?: ImageVector.Builder(
            name = "DoctorAvatar.Avatar39",
            defaultWidth = 80.dp,
            defaultHeight = 88.dp,
            viewportWidth = 80f,
            viewportHeight = 88f,
        ).apply {
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(22.4f, 27.6f)
                curveToRelative(-1.2f, 5.6f, -1.2f, 11.6f, 0.8f, 15.2f)
                curveToRelative(1.4f, 2.2f, 4.6f, 3f, 8.4f, 3f)
                horizontalLineToRelative(16.8f)
                curveToRelative(3.8f, 0f, 7f, -0.8f, 8.4f, -3f)
                curveToRelative(2f, -3.6f, 2f, -9.6f, 0.8f, -15.2f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveTo(53.48f, 68.5f)
                lineTo(40f, 83.14f)
                lineTo(26.88f, 68.5f)
                lineToRelative(4.9f, -16.7f)
                horizontalLineToRelative(16.44f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(68.7f, 69.28f)
                arcToRelative(20.51f, 20.51f, 0f, false, false, -20.27f, -17.49f)
                horizontalLineToRelative(-0.17f)
                lineTo(40f, 83.14f)
                lineToRelative(-8.26f, -31.35f)
                horizontalLineToRelative(-0.17f)
                arcToRelative(20.49f, 20.49f, 0f, false, false, -20.26f, 17.49f)
                arcToRelative(31.35f, 31.35f, 0f, false, false, 57.39f, 0f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(50.54f, 64.64f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, 8.74f, 0f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, -8.74f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(55.03f, 52.98f)
                verticalLineToRelative(7.29f)
                moveToRelative(-30.19f, -7.29f)
                verticalLineToRelative(9.72f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19.1f, 73.39f)
                horizontalLineToRelative(-2.6f)
                verticalLineToRelative(-4.16f)
                curveToRelative(0f, -3.79f, 2.71f, -6.5f, 6f, -6.5f)
                horizontalLineTo(27f)
                arcToRelative(6f, 6f, 0f, false, true, 6f, 6f)
                verticalLineToRelative(4.7f)
                horizontalLineToRelative(-2.69f)
            }
            path(
                fill = SolidColor(Color(0xFFD9A87F))
            ) {
                moveTo(40f, 56.49f)
                arcToRelative(9.6f, 9.6f, 0f, false, true, -5.59f, -1.8f)
                arcTo(9.3f, 9.3f, 0f, false, true, 32.68f, 53f)
                lineToRelative(-0.94f, -1.17f)
                lineTo(33.19f, 47f)
                horizontalLineToRelative(13.7f)
                lineToRelative(1.37f, 4.8f)
                lineToRelative(-1.19f, 1.38f)
                arcToRelative(9.37f, 9.37f, 0f, false, true, -4.64f, 3f)
                arcToRelative(9.2f, 9.2f, 0f, false, true, -2.43f, 0.31f)
            }
            path(
                fill = SolidColor(Color(0xFF374751)),
                fillAlpha = 0.1f
            ) {
                moveTo(32.76f, 48.42f)
                arcToRelative(12f, 12f, 0f, false, false, 14.48f, 0f)
                lineToRelative(-0.42f, -1.23f)
                arcToRelative(11.5f, 11.5f, 0f, false, true, -13.64f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFD9A87F))
            ) {
                moveTo(58f, 31.49f)
                arcToRelative(1.7f, 1.7f, 0f, false, false, -0.81f, -0.2f)
                curveToRelative(0.28f, -3f, 0.44f, -12.29f, -7.85f, -16.11f)
                curveToRelative(-10f, -4.58f, -20.1f, 0.41f, -20.1f, 0.41f)
                arcToRelative(17.28f, 17.28f, 0f, false, false, -6.53f, 13.55f)
                arcToRelative(18f, 18f, 0f, false, false, 0.1f, 1.95f)
                lineToRelative(-0.21f, 0.05f)
                curveToRelative(-1.38f, 0.4f, -2f, 2.58f, -1.3f, 4.85f)
                reflectiveCurveToRelative(2.33f, 3.79f, 3.71f, 3.39f)
                arcToRelative(1.4f, 1.4f, 0f, false, false, 0.3f, -0.13f)
                curveTo(28.35f, 45.19f, 33.8f, 49.92f, 40f, 49.92f)
                reflectiveCurveTo(51.47f, 45f, 54.56f, 39.22f)
                curveToRelative(1.2f, 0.08f, 2.7f, -1f, 3.64f, -2.71f)
                curveToRelative(1.14f, -2.08f, 1.04f, -4.33f, -0.2f, -5.02f)
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(22.2f, 20.5f)
                horizontalLineToRelative(8f)
                curveToRelative(-5f, 4.3f, -5.4f, 12.7f, -6.6f, 12.7f)
                curveToRelative(-1f, 0f, -1.8f, -5.8f, -1.4f, -12.7f)
                close()
                moveToRelative(35.6f, 0f)
                horizontalLineToRelative(-8f)
                curveToRelative(5f, 4.3f, 5.4f, 12.7f, 6.6f, 12.7f)
                curveToRelative(1f, 0f, 1.8f, -5.8f, 1.4f, -12.7f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveTo(21.6f, 19.6f)
                curveToRelative(-1.8f, -5.4f, 0.8f, -11.8f, 10f, -12.8f)
                curveToRelative(2.8f, -0.3f, 5.6f, -0.4f, 8.4f, -0.4f)
                reflectiveCurveToRelative(5.6f, 0.1f, 8.4f, 0.4f)
                curveToRelative(9.2f, 1f, 11.8f, 7.4f, 10f, 12.8f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveTo(22.4f, 18.6f)
                curveToRelative(5.4f, -1f, 11.4f, -1.4f, 17.6f, -1.4f)
                reflectiveCurveToRelative(12.2f, 0.4f, 17.6f, 1.4f)
                curveToRelative(0.8f, 0.2f, 1.2f, 0.9f, 1.1f, 1.8f)
                lineToRelative(-0.3f, 2.2f)
                curveToRelative(-0.1f, 0.7f, -0.7f, 1.1f, -1.4f, 1f)
                curveToRelative(-5.4f, -1.1f, -11.2f, -1.6f, -17f, -1.6f)
                reflectiveCurveToRelative(-11.6f, 0.5f, -17f, 1.6f)
                curveToRelative(-0.7f, 0.1f, -1.3f, -0.3f, -1.4f, -1f)
                lineToRelative(-0.3f, -2.2f)
                curveToRelative(-0.1f, -0.9f, 0.3f, -1.6f, 1.1f, -1.8f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751)),
                fillAlpha = 0.1f
            ) {
                moveTo(22.4f, 18.6f)
                curveToRelative(5.4f, -1f, 11.4f, -1.4f, 17.6f, -1.4f)
                reflectiveCurveToRelative(12.2f, 0.4f, 17.6f, 1.4f)
                curveToRelative(0.8f, 0.2f, 1.2f, 0.9f, 1.1f, 1.8f)
                lineToRelative(-0.3f, 2.2f)
                curveToRelative(-0.1f, 0.7f, -0.7f, 1.1f, -1.4f, 1f)
                curveToRelative(-5.4f, -1.1f, -11.2f, -1.6f, -17f, -1.6f)
                reflectiveCurveToRelative(-11.6f, 0.5f, -17f, 1.6f)
                curveToRelative(-0.7f, 0.1f, -1.3f, -0.3f, -1.4f, -1f)
                lineToRelative(-0.3f, -2.2f)
                curveToRelative(-0.1f, -0.9f, 0.3f, -1.6f, 1.1f, -1.8f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(32.8f, 31.4f)
                arcToRelative(2.2f, 1.56f, 0f, false, true, 4.4f, 0f)
                moveToRelative(5.6f, 0f)
                arcToRelative(2.2f, 1.56f, 0f, false, true, 4.4f, 0f)
            }
            path(
                stroke = SolidColor(Color(0xFFFFFFFF)),
                strokeLineWidth = 1.4f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(26.8f, 36.6f)
                lineTo(22f, 33.4f)
                moveToRelative(5.4f, 8.4f)
                lineToRelative(-4.6f, -3.2f)
                moveToRelative(30.4f, -2f)
                lineTo(58f, 33.4f)
                moveToRelative(-5.4f, 8.4f)
                lineToRelative(4.6f, -3.2f)
            }
            path(
                fill = SolidColor(Color(0xFFFFFFFF))
            ) {
                moveTo(26.6f, 36.2f)
                curveToRelative(4f, -1.4f, 8.6f, -1.8f, 13.4f, -1.8f)
                reflectiveCurveToRelative(9.4f, 0.4f, 13.4f, 1.8f)
                curveToRelative(-0.2f, 6.4f, -5.2f, 13.4f, -13.4f, 13.4f)
                reflectiveCurveToRelative(-13.2f, -7f, -13.4f, -13.4f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeAlpha = 0.12f,
                strokeLineWidth = 1.3f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(30.4f, 39.4f)
                quadToRelative(9.6f, 1.6f, 19.2f, 0f)
                moveToRelative(-17.8f, 4f)
                quadToRelative(8.2f, 1.6f, 16.4f, 0f)
            }
        }.build().also { _avatar39 = it }

    private var _avatar40: ImageVector? = null

    val Avatar40: ImageVector
        get() = _avatar40 ?: ImageVector.Builder(
            name = "DoctorAvatar.Avatar40",
            defaultWidth = 80.dp,
            defaultHeight = 88.dp,
            viewportWidth = 80f,
            viewportHeight = 88f,
        ).apply {
            path(
                fill = SolidColor(Color(0xFFFFFFFF))
            ) {
                moveTo(53.85f, 67.93f)
                lineTo(40f, 83f)
                lineTo(26.5f, 67.93f)
                lineToRelative(5f, -17.16f)
                horizontalLineToRelative(17f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFEAD3C1))
            ) {
                moveTo(40.17f, 53.64f)
                arcToRelative(10f, 10f, 0f, false, true, -5.72f, -1.8f)
                arcToRelative(9.6f, 9.6f, 0f, false, true, -1.81f, -1.74f)
                lineToRelative(-1f, -1.16f)
                lineToRelative(1.46f, -4.8f)
                horizontalLineToRelative(14.11f)
                lineToRelative(1.41f, 4.8f)
                lineToRelative(-1.23f, 1.38f)
                arcToRelative(9.6f, 9.6f, 0f, false, true, -4.75f, 3f)
                arcToRelative(10.2f, 10.2f, 0f, false, true, -2.47f, 0.32f)
            }
            path(
                fill = SolidColor(Color(0xFF374751)),
                fillAlpha = 0.1f
            ) {
                moveTo(47.4f, 46.9f)
                arcTo(12.3f, 12.3f, 0f, false, true, 40.9f, 48.2f)
                horizontalLineToRelative(-1.8f)
                arcToRelative(12.3f, 12.3f, 0f, false, true, -6.5f, -1.3f)
                lineToRelative(-0.44f, 1.47f)
                arcToRelative(12.4f, 12.4f, 0f, false, false, 6.94f, 1.43f)
                horizontalLineToRelative(1.8f)
                arcToRelative(12.4f, 12.4f, 0f, false, false, 6.94f, -1.43f)
                lineToRelative(-0.44f, -1.47f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(69.51f, 68.75f)
                arcToRelative(21.08f, 21.08f, 0f, false, false, -20.84f, -18f)
                horizontalLineToRelative(-0.17f)
                lineTo(40f, 83f)
                lineToRelative(-8.5f, -32.23f)
                horizontalLineToRelative(-0.17f)
                arcToRelative(21.08f, 21.08f, 0f, false, false, -20.84f, 18f)
                arcToRelative(32.24f, 32.24f, 0f, false, false, 59f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(50.53f, 63.98f)
                arcToRelative(4.5f, 4.5f, 0f, true, false, 9f, 0f)
                arcToRelative(4.5f, 4.5f, 0f, true, false, -9f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(55.16f, 51.99f)
                verticalLineToRelative(7.5f)
                moveToRelative(-31.05f, -7.5f)
                verticalLineToRelative(9.99f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(18.2f, 73f)
                horizontalLineToRelative(-2.67f)
                verticalLineToRelative(-4.28f)
                curveToRelative(0f, -3.9f, 2.78f, -6.69f, 6.19f, -6.69f)
                horizontalLineToRelative(4.62f)
                arcToRelative(6.19f, 6.19f, 0f, false, true, 6.18f, 6.19f)
                verticalLineToRelative(4.83f)
                horizontalLineToRelative(-2.77f)
            }
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveToRelative(40.01f, 49.82f)
                lineToRelative(4.28f, 4.28f)
                lineToRelative(-4.28f, 4.28f)
                lineToRelative(-4.28f, -4.28f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveToRelative(43.99f, 67.97f)
                lineToRelative(-3.98f, -15.02f)
                lineToRelative(-3.98f, 15.02f)
                lineTo(40.01f, 83f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFF9AE7A))
            ) {
                moveTo(55.6f, 25.5f)
                curveToRelative(0.6f, -2.4f, 1.1f, -6f, 0.5f, -9.8f)
                curveToRelative(-0.8f, -5.5f, -5.6f, -10.2f, -15.2f, -10.2f)
                curveToRelative(-7.5f, 0f, -12.8f, 3.2f, -14.8f, 7.4f)
                curveToRelative(-0.9f, 1.8f, -1.5f, 4.2f, -1.5f, 6.8f)
                curveToRelative(0f, 2.6f, 0.4f, 5.2f, 0.9f, 6.6f)
                horizontalLineToRelative(30.1f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFEAD3C1))
            ) {
                moveTo(26.8f, 25.75f)
                verticalLineToRelative(7.15f)
                horizontalLineToRelative(-0.15f)
                arcTo(3.61f, 3.61f, 0f, false, true, 23f, 29.3f)
                verticalLineToRelative(-0.93f)
                arcTo(3.62f, 3.62f, 0f, false, true, 25.5f, 25f)
                reflectiveCurveToRelative(1.3f, -0.49f, 1.3f, 0.75f)
                close()
                moveToRelative(26.41f, 0f)
                verticalLineToRelative(7.15f)
                horizontalLineToRelative(0.15f)
                arcTo(3.61f, 3.61f, 0f, false, false, 57f, 29.3f)
                verticalLineToRelative(-0.93f)
                arcTo(3.61f, 3.61f, 0f, false, false, 54.51f, 25f)
                reflectiveCurveToRelative(-1.3f, -0.49f, -1.3f, 0.75f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFEAD3C1))
            ) {
                moveTo(54.3f, 21.8f)
                lineToRelative(-1.1f, 14.1f)
                arcTo(12.3f, 12.3f, 0f, false, true, 40.9f, 48.2f)
                horizontalLineToRelative(-1.8f)
                arcToRelative(12.3f, 12.3f, 0f, false, true, -12.3f, -12.3f)
                lineToRelative(-1.1f, -14.1f)
                curveToRelative(0f, -5.4f, 5.8f, -9.4f, 14.3f, -9.4f)
                reflectiveCurveToRelative(14.3f, 4f, 14.3f, 9.4f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFF9AE7A))
            ) {
                moveTo(55.6f, 25.5f)
                curveToRelative(0.6f, -2.4f, 1.1f, -6f, 0.5f, -9.8f)
                curveToRelative(-0.8f, -5.5f, -5.6f, -10.2f, -15.2f, -10.2f)
                curveToRelative(-7.5f, 0f, -12.8f, 3.2f, -14.8f, 7.4f)
                curveToRelative(-0.9f, 1.8f, -1.5f, 4.2f, -1.5f, 6.8f)
                curveToRelative(0f, 2.6f, 0.4f, 5.2f, 0.9f, 6.6f)
                curveToRelative(0.4f, 1f, 1.4f, 0.8f, 1.5f, -0.5f)
                lineToRelative(0.3f, -4.8f)
                curveToRelative(0.2f, -2.4f, 1.8f, -4.2f, 4.6f, -4.4f)
                curveToRelative(5.4f, -0.4f, 12.2f, -0.8f, 17f, -3.4f)
                curveToRelative(2.4f, -1.3f, 4.2f, 1.2f, 4.5f, 4.5f)
                lineToRelative(0.6f, 7.8f)
                curveToRelative(0.1f, 1.2f, 1.3f, 1.2f, 1.6f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(35.4f, 22f)
                horizontalLineToRelative(9.2f)
                moveToRelative(-6.9f, -3.2f)
                horizontalLineToRelative(4.6f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(32.4f, 29.3f)
                curveToRelative(0f, -0.9f, 1f, -1.65f, 2.25f, -1.65f)
                reflectiveCurveToRelative(2.25f, 0.75f, 2.25f, 1.65f)
                moveToRelative(6.2f, 0f)
                curveToRelative(0f, -0.9f, 1f, -1.65f, 2.25f, -1.65f)
                reflectiveCurveToRelative(2.25f, 0.75f, 2.25f, 1.65f)
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(43.4f, 37.8f)
                horizontalLineToRelative(-6.8f)
                arcToRelative(3.4f, 3.4f, 0f, false, false, 6.8f, 0f)
            }
            path(
                fill = SolidColor(Color(0xFFF9AE7A))
            ) {
                moveTo(40f, 34.4f)
                curveToRelative(-3.8f, 0f, -7.2f, 1.5f, -8.2f, 3.8f)
                curveToRelative(-0.3f, 0.7f, 0.4f, 1.4f, 1.2f, 1.1f)
                curveToRelative(2.2f, -0.8f, 4.6f, -1.3f, 7f, -1.3f)
                reflectiveCurveToRelative(4.8f, 0.5f, 7f, 1.3f)
                curveToRelative(0.8f, 0.3f, 1.5f, -0.4f, 1.2f, -1.1f)
                curveToRelative(-1f, -2.3f, -4.4f, -3.8f, -8.2f, -3.8f)
                close()
            }
        }.build().also { _avatar40 = it }

    private var _avatar41: ImageVector? = null

    val Avatar41: ImageVector
        get() = _avatar41 ?: ImageVector.Builder(
            name = "DoctorAvatar.Avatar41",
            defaultWidth = 80.dp,
            defaultHeight = 88.dp,
            viewportWidth = 80f,
            viewportHeight = 88f,
        ).apply {
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveTo(53.48f, 68.5f)
                lineTo(40f, 83.14f)
                lineTo(26.88f, 68.5f)
                lineToRelative(4.9f, -16.7f)
                horizontalLineToRelative(16.44f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(68.7f, 69.28f)
                arcToRelative(20.51f, 20.51f, 0f, false, false, -20.27f, -17.49f)
                horizontalLineToRelative(-0.17f)
                lineTo(40f, 83.14f)
                lineToRelative(-8.26f, -31.35f)
                horizontalLineToRelative(-0.17f)
                arcToRelative(20.49f, 20.49f, 0f, false, false, -20.26f, 17.49f)
                arcToRelative(31.35f, 31.35f, 0f, false, false, 57.39f, 0f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(50.54f, 64.64f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, 8.74f, 0f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, -8.74f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(55.03f, 52.98f)
                verticalLineToRelative(7.29f)
                moveToRelative(-30.19f, -7.29f)
                verticalLineToRelative(9.72f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19.1f, 73.39f)
                horizontalLineToRelative(-2.6f)
                verticalLineToRelative(-4.16f)
                curveToRelative(0f, -3.79f, 2.71f, -6.5f, 6f, -6.5f)
                horizontalLineTo(27f)
                arcToRelative(6f, 6f, 0f, false, true, 6f, 6f)
                verticalLineToRelative(4.7f)
                horizontalLineToRelative(-2.69f)
            }
            path(
                fill = SolidColor(Color(0xFFEAD3C1))
            ) {
                moveTo(40f, 56.49f)
                arcToRelative(9.6f, 9.6f, 0f, false, true, -5.59f, -1.8f)
                arcTo(9.3f, 9.3f, 0f, false, true, 32.68f, 53f)
                lineToRelative(-0.94f, -1.17f)
                lineTo(33.19f, 47f)
                horizontalLineToRelative(13.7f)
                lineToRelative(1.37f, 4.8f)
                lineToRelative(-1.19f, 1.38f)
                arcToRelative(9.37f, 9.37f, 0f, false, true, -4.64f, 3f)
                arcToRelative(9.2f, 9.2f, 0f, false, true, -2.43f, 0.31f)
            }
            path(
                fill = SolidColor(Color(0xFF374751)),
                fillAlpha = 0.1f
            ) {
                moveTo(47.44f, 47.17f)
                arcTo(12.4f, 12.4f, 0f, false, true, 42f, 48.41f)
                horizontalLineToRelative(-4f)
                arcToRelative(12.3f, 12.3f, 0f, false, true, -5.4f, -1.3f)
                lineToRelative(-0.44f, 1.47f)
                arcToRelative(12.36f, 12.36f, 0f, false, false, 5.84f, 1.52f)
                horizontalLineTo(42f)
                arcToRelative(12.06f, 12.06f, 0f, false, false, 5.83f, -1.46f)
                lineToRelative(-0.45f, -1.5f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFEAD3C1))
            ) {
                moveTo(57.9f, 26.73f)
                verticalLineToRelative(2f)
                arcToRelative(3.59f, 3.59f, 0f, false, true, -3.6f, 3.59f)
                horizontalLineToRelative(-0.17f)
                verticalLineToRelative(-9.19f)
                horizontalLineToRelative(0.17f)
                arcToRelative(3.3f, 3.3f, 0f, false, true, 1.05f, 0.17f)
                arcToRelative(3.55f, 3.55f, 0f, false, true, 2.55f, 3.43f)
                close()
                moveToRelative(-35.8f, 0f)
                verticalLineToRelative(2f)
                arcToRelative(3.59f, 3.59f, 0f, false, false, 3.6f, 3.59f)
                horizontalLineToRelative(0.17f)
                verticalLineToRelative(-9.19f)
                horizontalLineToRelative(-0.17f)
                arcToRelative(3.3f, 3.3f, 0f, false, false, -1.05f, 0.17f)
                arcToRelative(3.55f, 3.55f, 0f, false, false, -2.55f, 3.43f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFEAD3C1))
            ) {
                moveTo(54.3f, 22f)
                verticalLineToRelative(14.07f)
                arcTo(12.32f, 12.32f, 0f, false, true, 42f, 48.41f)
                horizontalLineToRelative(-4f)
                arcToRelative(12.32f, 12.32f, 0f, false, true, -12.3f, -12.34f)
                verticalLineTo(22f)
                arcToRelative(14.3f, 11.5f, 0f, false, true, 28.6f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFF9AE7A))
            ) {
                moveTo(25.7f, 21.8f)
                horizontalLineToRelative(2.2f)
                lineToRelative(-0.6f, 5.2f)
                horizontalLineToRelative(-1.6f)
                close()
                moveToRelative(28.6f, 0f)
                horizontalLineToRelative(-2.2f)
                lineToRelative(0.6f, 5.2f)
                horizontalLineToRelative(1.6f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFF9AE7A))
            ) {
                moveTo(54.3f, 31.4f)
                verticalLineToRelative(4.7f)
                arcTo(12.5f, 12.5f, 0f, false, true, 42f, 48.8f)
                horizontalLineToRelative(-4f)
                arcToRelative(12.5f, 12.5f, 0f, false, true, -12.3f, -12.7f)
                verticalLineToRelative(-4.7f)
                curveToRelative(1.5f, 0.2f, 2.7f, 5.8f, 6.3f, 6.4f)
                curveToRelative(2f, -2.2f, 4.8f, -3f, 8f, -3f)
                reflectiveCurveToRelative(6f, 0.8f, 8f, 3f)
                curveToRelative(3.6f, -0.6f, 4.8f, -6.2f, 6.3f, -6.4f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveTo(24f, 19.6f)
                curveToRelative(-1.6f, -5.4f, 0.8f, -11.8f, 8.8f, -12.8f)
                curveToRelative(2.4f, -0.3f, 4.8f, -0.4f, 7.2f, -0.4f)
                reflectiveCurveToRelative(4.8f, 0.1f, 7.2f, 0.4f)
                curveToRelative(8f, 1f, 10.4f, 7.4f, 8.8f, 12.8f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveTo(24.6f, 18.6f)
                curveToRelative(4.8f, -0.9f, 10f, -1.3f, 15.4f, -1.3f)
                reflectiveCurveToRelative(10.6f, 0.4f, 15.4f, 1.3f)
                curveToRelative(0.7f, 0.2f, 1.1f, 0.8f, 1f, 1.7f)
                lineToRelative(-0.3f, 2.1f)
                curveToRelative(-0.1f, 0.7f, -0.7f, 1.1f, -1.3f, 1f)
                curveToRelative(-4.8f, -1f, -9.8f, -1.4f, -14.8f, -1.4f)
                reflectiveCurveToRelative(-10f, 0.4f, -14.8f, 1.4f)
                curveToRelative(-0.6f, 0.1f, -1.2f, -0.3f, -1.3f, -1f)
                lineToRelative(-0.3f, -2.1f)
                curveToRelative(-0.1f, -0.9f, 0.3f, -1.5f, 1f, -1.7f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751)),
                fillAlpha = 0.1f
            ) {
                moveTo(24.6f, 18.6f)
                curveToRelative(4.8f, -0.9f, 10f, -1.3f, 15.4f, -1.3f)
                reflectiveCurveToRelative(10.6f, 0.4f, 15.4f, 1.3f)
                curveToRelative(0.7f, 0.2f, 1.1f, 0.8f, 1f, 1.7f)
                lineToRelative(-0.3f, 2.1f)
                curveToRelative(-0.1f, 0.7f, -0.7f, 1.1f, -1.3f, 1f)
                curveToRelative(-4.8f, -1f, -9.8f, -1.4f, -14.8f, -1.4f)
                reflectiveCurveToRelative(-10f, 0.4f, -14.8f, 1.4f)
                curveToRelative(-0.6f, 0.1f, -1.2f, -0.3f, -1.3f, -1f)
                lineToRelative(-0.3f, -2.1f)
                curveToRelative(-0.1f, -0.9f, 0.3f, -1.5f, 1f, -1.7f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(32.78f, 28.6f)
                arcToRelative(1.62f, 2.12f, 0f, true, false, 3.24f, 0f)
                arcToRelative(1.62f, 2.12f, 0f, true, false, -3.24f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(43.98f, 28.6f)
                arcToRelative(1.62f, 2.12f, 0f, true, false, 3.24f, 0f)
                arcToRelative(1.62f, 2.12f, 0f, true, false, -3.24f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(31.6f, 25.2f)
                horizontalLineToRelative(5.6f)
                arcToRelative(1.8f, 1.8f, 0f, false, true, 1.8f, 1.8f)
                verticalLineToRelative(3.2f)
                arcToRelative(1.8f, 1.8f, 0f, false, true, -1.8f, 1.8f)
                horizontalLineToRelative(-5.6f)
                arcToRelative(1.8f, 1.8f, 0f, false, true, -1.8f, -1.8f)
                verticalLineToRelative(-3.2f)
                arcToRelative(1.8f, 1.8f, 0f, false, true, 1.8f, -1.8f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(42.8f, 25.2f)
                horizontalLineToRelative(5.6f)
                arcToRelative(1.8f, 1.8f, 0f, false, true, 1.8f, 1.8f)
                verticalLineToRelative(3.2f)
                arcToRelative(1.8f, 1.8f, 0f, false, true, -1.8f, 1.8f)
                horizontalLineToRelative(-5.6f)
                arcToRelative(1.8f, 1.8f, 0f, false, true, -1.8f, -1.8f)
                verticalLineToRelative(-3.2f)
                arcToRelative(1.8f, 1.8f, 0f, false, true, 1.8f, -1.8f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(39f, 28.2f)
                horizontalLineTo(41f)
                moveTo(29.8f, 28.2f)
                horizontalLineTo(25.2f)
                moveTo(50.2f, 28.2f)
                horizontalLineTo(54.8f)
            }
            path(
                fill = SolidColor(Color(0xFFFFFFFF))
            ) {
                moveTo(43.43f, 38.4f)
                horizontalLineToRelative(-6.86f)
                arcToRelative(3.43f, 3.43f, 0f, false, false, 6.86f, 0f)
            }
        }.build().also { _avatar41 = it }

    private var _avatar42: ImageVector? = null

    val Avatar42: ImageVector
        get() = _avatar42 ?: ImageVector.Builder(
            name = "DoctorAvatar.Avatar42",
            defaultWidth = 80.dp,
            defaultHeight = 88.dp,
            viewportWidth = 80f,
            viewportHeight = 88f,
        ).apply {
            path(
                fill = SolidColor(Color(0xFFF9AE7A))
            ) {
                moveTo(21.8f, 23.4f)
                curveToRelative(-1.4f, 7.6f, -2.2f, 16.1f, -0.2f, 20.8f)
                curveToRelative(1.4f, 3.2f, 5.4f, 4f, 9.6f, 4f)
                horizontalLineToRelative(17.6f)
                curveToRelative(4.2f, 0f, 8.2f, -0.8f, 9.6f, -4f)
                curveToRelative(2f, -4.7f, 1.2f, -13.2f, -0.2f, -20.8f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveTo(53.48f, 68.5f)
                lineTo(40f, 83.14f)
                lineTo(26.88f, 68.5f)
                lineToRelative(4.9f, -16.7f)
                horizontalLineToRelative(16.44f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(68.7f, 69.28f)
                arcToRelative(20.51f, 20.51f, 0f, false, false, -20.27f, -17.49f)
                horizontalLineToRelative(-0.17f)
                lineTo(40f, 83.14f)
                lineToRelative(-8.26f, -31.35f)
                horizontalLineToRelative(-0.17f)
                arcToRelative(20.49f, 20.49f, 0f, false, false, -20.26f, 17.49f)
                arcToRelative(31.35f, 31.35f, 0f, false, false, 57.39f, 0f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(50.54f, 64.64f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, 8.74f, 0f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, -8.74f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(55.03f, 52.98f)
                verticalLineToRelative(7.29f)
                moveToRelative(-30.19f, -7.29f)
                verticalLineToRelative(9.72f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19.1f, 73.39f)
                horizontalLineToRelative(-2.6f)
                verticalLineToRelative(-4.16f)
                curveToRelative(0f, -3.79f, 2.71f, -6.5f, 6f, -6.5f)
                horizontalLineTo(27f)
                arcToRelative(6f, 6f, 0f, false, true, 6f, 6f)
                verticalLineToRelative(4.7f)
                horizontalLineToRelative(-2.69f)
            }
            path(
                fill = SolidColor(Color(0xFFEAD3C1))
            ) {
                moveTo(40f, 56.49f)
                arcToRelative(9.6f, 9.6f, 0f, false, true, -5.59f, -1.8f)
                arcTo(9.3f, 9.3f, 0f, false, true, 32.68f, 53f)
                lineToRelative(-0.94f, -1.17f)
                lineTo(33.19f, 47f)
                horizontalLineToRelative(13.7f)
                lineToRelative(1.37f, 4.8f)
                lineToRelative(-1.19f, 1.38f)
                arcToRelative(9.37f, 9.37f, 0f, false, true, -4.64f, 3f)
                arcToRelative(9.2f, 9.2f, 0f, false, true, -2.43f, 0.31f)
            }
            path(
                fill = SolidColor(Color(0xFF374751)),
                fillAlpha = 0.1f
            ) {
                moveTo(32.76f, 48.42f)
                arcToRelative(12f, 12f, 0f, false, false, 14.48f, 0f)
                lineToRelative(-0.42f, -1.23f)
                arcToRelative(11.5f, 11.5f, 0f, false, true, -13.64f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFEAD3C1))
            ) {
                moveTo(58f, 31.49f)
                arcToRelative(1.7f, 1.7f, 0f, false, false, -0.81f, -0.2f)
                curveToRelative(0.28f, -3f, 0.44f, -12.29f, -7.85f, -16.11f)
                curveToRelative(-10f, -4.58f, -20.1f, 0.41f, -20.1f, 0.41f)
                arcToRelative(17.28f, 17.28f, 0f, false, false, -6.53f, 13.55f)
                arcToRelative(18f, 18f, 0f, false, false, 0.1f, 1.95f)
                lineToRelative(-0.21f, 0.05f)
                curveToRelative(-1.38f, 0.4f, -2f, 2.58f, -1.3f, 4.85f)
                reflectiveCurveToRelative(2.33f, 3.79f, 3.71f, 3.39f)
                arcToRelative(1.4f, 1.4f, 0f, false, false, 0.3f, -0.13f)
                curveTo(28.35f, 45.19f, 33.8f, 49.92f, 40f, 49.92f)
                reflectiveCurveTo(51.47f, 45f, 54.56f, 39.22f)
                curveToRelative(1.2f, 0.08f, 2.7f, -1f, 3.64f, -2.71f)
                curveToRelative(1.14f, -2.08f, 1.04f, -4.33f, -0.2f, -5.02f)
            }
            path(
                fill = SolidColor(Color(0xFFF9AE7A))
            ) {
                moveTo(39.5f, 6.8f)
                curveTo(29f, 6.8f, 21.8f, 13.2f, 21.8f, 23.4f)
                curveToRelative(0f, 4.5f, 0.9f, 8.6f, 1.8f, 9.2f)
                curveToRelative(0.9f, 0.6f, 0.8f, -6.4f, 3.4f, -9.2f)
                curveToRelative(3.2f, -3.4f, 9.2f, -1.4f, 15.6f, -3.6f)
                curveToRelative(3.6f, -1.2f, 5.4f, -2.6f, 5.8f, -2.6f)
                curveToRelative(0.5f, 0f, 1.4f, 3.2f, 4.8f, 5.6f)
                curveToRelative(2.8f, 2f, 2.1f, 9.6f, 3.2f, 9.4f)
                curveToRelative(1f, -0.2f, 1.9f, -4.5f, 1.9f, -8.8f)
                curveToRelative(0f, -10.2f, -8.4f, -16.6f, -18.8f, -16.6f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(32.85f, 31.8f)
                arcToRelative(1.65f, 2.2f, 0f, true, false, 3.3f, 0f)
                arcToRelative(1.65f, 2.2f, 0f, true, false, -3.3f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(43.85f, 31.8f)
                arcToRelative(1.65f, 2.2f, 0f, true, false, 3.3f, 0f)
                arcToRelative(1.65f, 2.2f, 0f, true, false, -3.3f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(29.9f, 31.8f)
                arcToRelative(4.6f, 4.6f, 0f, true, false, 9.2f, 0f)
                arcToRelative(4.6f, 4.6f, 0f, true, false, -9.2f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(40.9f, 31.8f)
                arcToRelative(4.6f, 4.6f, 0f, true, false, 9.2f, 0f)
                arcToRelative(4.6f, 4.6f, 0f, true, false, -9.2f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(39.1f, 31.8f)
                horizontalLineTo(40.9f)
                moveTo(29.9f, 31.8f)
                horizontalLineTo(22.9f)
                moveTo(50.1f, 31.8f)
                horizontalLineTo(57.1f)
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(43.43f, 40.82f)
                horizontalLineToRelative(-6.86f)
                arcToRelative(3.43f, 3.43f, 0f, false, false, 6.86f, 0f)
            }
        }.build().also { _avatar42 = it }

    private var _avatar43: ImageVector? = null

    val Avatar43: ImageVector
        get() = _avatar43 ?: ImageVector.Builder(
            name = "DoctorAvatar.Avatar43",
            defaultWidth = 80.dp,
            defaultHeight = 88.dp,
            viewportWidth = 80f,
            viewportHeight = 88f,
        ).apply {
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveTo(53.48f, 68.5f)
                lineTo(40f, 83.14f)
                lineTo(26.88f, 68.5f)
                lineToRelative(4.9f, -16.7f)
                horizontalLineToRelative(16.44f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(68.7f, 69.28f)
                arcToRelative(20.51f, 20.51f, 0f, false, false, -20.27f, -17.49f)
                horizontalLineToRelative(-0.17f)
                lineTo(40f, 83.14f)
                lineToRelative(-8.26f, -31.35f)
                horizontalLineToRelative(-0.17f)
                arcToRelative(20.49f, 20.49f, 0f, false, false, -20.26f, 17.49f)
                arcToRelative(31.35f, 31.35f, 0f, false, false, 57.39f, 0f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(50.54f, 64.64f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, 8.74f, 0f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, -8.74f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(55.03f, 52.98f)
                verticalLineToRelative(7.29f)
                moveToRelative(-30.19f, -7.29f)
                verticalLineToRelative(9.72f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19.1f, 73.39f)
                horizontalLineToRelative(-2.6f)
                verticalLineToRelative(-4.16f)
                curveToRelative(0f, -3.79f, 2.71f, -6.5f, 6f, -6.5f)
                horizontalLineTo(27f)
                arcToRelative(6f, 6f, 0f, false, true, 6f, 6f)
                verticalLineToRelative(4.7f)
                horizontalLineToRelative(-2.69f)
            }
            path(
                fill = SolidColor(Color(0xFFA47B6F))
            ) {
                moveTo(40f, 56.49f)
                arcToRelative(9.6f, 9.6f, 0f, false, true, -5.59f, -1.8f)
                arcTo(9.3f, 9.3f, 0f, false, true, 32.68f, 53f)
                lineToRelative(-0.94f, -1.17f)
                lineTo(33.19f, 47f)
                horizontalLineToRelative(13.7f)
                lineToRelative(1.37f, 4.8f)
                lineToRelative(-1.19f, 1.38f)
                arcToRelative(9.37f, 9.37f, 0f, false, true, -4.64f, 3f)
                arcToRelative(9.2f, 9.2f, 0f, false, true, -2.43f, 0.31f)
            }
            path(
                fill = SolidColor(Color(0xFF374751)),
                fillAlpha = 0.1f
            ) {
                moveTo(32.6f, 47.6f)
                arcToRelative(12.2f, 12.2f, 0f, false, false, 14.8f, 0f)
                lineToRelative(-0.35f, -1.1f)
                arcToRelative(11.8f, 11.8f, 0f, false, true, -14.1f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFA47B6F))
            ) {
                moveTo(55.3f, 25.8f)
                curveToRelative(1.93f, 0f, 2.4f, 0.47f, 2.4f, 2.4f)
                reflectiveCurveToRelative(-0.88f, 4.57f, -2.81f, 4.57f)
                close()
                moveToRelative(-30.6f, 0f)
                curveToRelative(-1.92f, 0f, -2.4f, 0.47f, -2.4f, 2.4f)
                reflectiveCurveToRelative(0.89f, 4.57f, 2.81f, 4.57f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFA47B6F))
            ) {
                moveTo(55.4f, 25.6f)
                curveToRelative(-0.1f, 8.8f, -1.8f, 23.4f, -15.4f, 23.4f)
                reflectiveCurveTo(24.7f, 34.4f, 24.6f, 25.6f)
                arcToRelative(15.4f, 16.4f, 0f, false, true, 30.8f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(55f, 32f)
                curveToRelative(-0.4f, 8.6f, -3.2f, 17.6f, -15f, 17.6f)
                reflectiveCurveTo(25.4f, 40.6f, 25f, 32f)
                curveToRelative(1.4f, 0f, 2.6f, 5.8f, 6.6f, 6.4f)
                curveToRelative(2f, -2.2f, 5f, -3f, 8.4f, -3f)
                reflectiveCurveToRelative(6.4f, 0.8f, 8.4f, 3f)
                curveToRelative(4f, -0.6f, 5.2f, -6.4f, 6.6f, -6.4f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(32.78f, 28.4f)
                arcToRelative(1.62f, 2.12f, 0f, true, false, 3.24f, 0f)
                arcToRelative(1.62f, 2.12f, 0f, true, false, -3.24f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(43.98f, 28.4f)
                arcToRelative(1.62f, 2.12f, 0f, true, false, 3.24f, 0f)
                arcToRelative(1.62f, 2.12f, 0f, true, false, -3.24f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFFFFFFFF)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(29.9f, 28.4f)
                arcToRelative(4.5f, 4.5f, 0f, true, false, 9f, 0f)
                arcToRelative(4.5f, 4.5f, 0f, true, false, -9f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFFFFFFFF)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(41.1f, 28.4f)
                arcToRelative(4.5f, 4.5f, 0f, true, false, 9f, 0f)
                arcToRelative(4.5f, 4.5f, 0f, true, false, -9f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFFFFFFFF)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(38.9f, 28.4f)
                horizontalLineTo(41.1f)
                moveTo(29.9f, 28.4f)
                horizontalLineTo(24.6f)
                moveTo(50.1f, 28.4f)
                horizontalLineTo(55.4f)
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(43.43f, 39.2f)
                horizontalLineToRelative(-6.86f)
                arcToRelative(3.43f, 3.43f, 0f, false, false, 6.86f, 0f)
            }
        }.build().also { _avatar43 = it }

    private var _avatar44: ImageVector? = null

    val Avatar44: ImageVector
        get() = _avatar44 ?: ImageVector.Builder(
            name = "DoctorAvatar.Avatar44",
            defaultWidth = 80.dp,
            defaultHeight = 88.dp,
            viewportWidth = 80f,
            viewportHeight = 88f,
        ).apply {
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(16.5f, 34f)
                arcToRelative(5.5f, 5.5f, 0f, true, false, 11f, 0f)
                arcToRelative(5.5f, 5.5f, 0f, true, false, -11f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(52.5f, 34f)
                arcToRelative(5.5f, 5.5f, 0f, true, false, 11f, 0f)
                arcToRelative(5.5f, 5.5f, 0f, true, false, -11f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(19f, 40.5f)
                arcToRelative(5f, 5f, 0f, true, false, 10f, 0f)
                arcToRelative(5f, 5f, 0f, true, false, -10f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(51f, 40.5f)
                arcToRelative(5f, 5f, 0f, true, false, 10f, 0f)
                arcToRelative(5f, 5f, 0f, true, false, -10f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFFFFFFF))
            ) {
                moveTo(53.48f, 68.5f)
                lineTo(40f, 83.14f)
                lineTo(26.88f, 68.5f)
                lineToRelative(4.9f, -16.7f)
                horizontalLineToRelative(16.44f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(68.7f, 69.28f)
                arcToRelative(20.51f, 20.51f, 0f, false, false, -20.27f, -17.49f)
                horizontalLineToRelative(-0.17f)
                lineTo(40f, 83.14f)
                lineToRelative(-8.26f, -31.35f)
                horizontalLineToRelative(-0.17f)
                arcToRelative(20.49f, 20.49f, 0f, false, false, -20.26f, 17.49f)
                arcToRelative(31.35f, 31.35f, 0f, false, false, 57.39f, 0f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(50.54f, 64.64f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, 8.74f, 0f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, -8.74f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(55.03f, 52.98f)
                verticalLineToRelative(7.29f)
                moveToRelative(-30.19f, -7.29f)
                verticalLineToRelative(9.72f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19.1f, 73.39f)
                horizontalLineToRelative(-2.6f)
                verticalLineToRelative(-4.16f)
                curveToRelative(0f, -3.79f, 2.71f, -6.5f, 6f, -6.5f)
                horizontalLineTo(27f)
                arcToRelative(6f, 6f, 0f, false, true, 6f, 6f)
                verticalLineToRelative(4.7f)
                horizontalLineToRelative(-2.69f)
            }
            path(
                fill = SolidColor(Color(0xFFA47B6F))
            ) {
                moveTo(40f, 56.49f)
                arcToRelative(9.6f, 9.6f, 0f, false, true, -5.59f, -1.8f)
                arcTo(9.3f, 9.3f, 0f, false, true, 32.68f, 53f)
                lineToRelative(-0.94f, -1.17f)
                lineTo(33.19f, 47f)
                horizontalLineToRelative(13.7f)
                lineToRelative(1.37f, 4.8f)
                lineToRelative(-1.19f, 1.38f)
                arcToRelative(9.37f, 9.37f, 0f, false, true, -4.64f, 3f)
                arcToRelative(9.2f, 9.2f, 0f, false, true, -2.43f, 0.31f)
            }
            path(
                fill = SolidColor(Color(0xFF374751)),
                fillAlpha = 0.1f
            ) {
                moveTo(32.76f, 48.42f)
                arcToRelative(12f, 12f, 0f, false, false, 14.48f, 0f)
                lineToRelative(-0.42f, -1.23f)
                arcToRelative(11.5f, 11.5f, 0f, false, true, -13.64f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFA47B6F))
            ) {
                moveTo(58f, 31.49f)
                arcToRelative(1.7f, 1.7f, 0f, false, false, -0.81f, -0.2f)
                curveToRelative(0.28f, -3f, 0.44f, -12.29f, -7.85f, -16.11f)
                curveToRelative(-10f, -4.58f, -20.1f, 0.41f, -20.1f, 0.41f)
                arcToRelative(17.28f, 17.28f, 0f, false, false, -6.53f, 13.55f)
                arcToRelative(18f, 18f, 0f, false, false, 0.1f, 1.95f)
                lineToRelative(-0.21f, 0.05f)
                curveToRelative(-1.38f, 0.4f, -2f, 2.58f, -1.3f, 4.85f)
                reflectiveCurveToRelative(2.33f, 3.79f, 3.71f, 3.39f)
                arcToRelative(1.4f, 1.4f, 0f, false, false, 0.3f, -0.13f)
                curveTo(28.35f, 45.19f, 33.8f, 49.92f, 40f, 49.92f)
                reflectiveCurveTo(51.47f, 45f, 54.56f, 39.22f)
                curveToRelative(1.2f, 0.08f, 2.7f, -1f, 3.64f, -2.71f)
                curveToRelative(1.14f, -2.08f, 1.04f, -4.33f, -0.2f, -5.02f)
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(22.2f, 21.6f)
                curveToRelative(-0.5f, 4.2f, 0.4f, 9.8f, 1.6f, 9.8f)
                curveToRelative(1f, 0f, 0.8f, -5.6f, 4.8f, -8.2f)
                lineToRelative(-1.2f, -2.2f)
                close()
                moveToRelative(35.6f, 0f)
                curveToRelative(0.5f, 4.2f, -0.4f, 9.8f, -1.6f, 9.8f)
                curveToRelative(-1f, 0f, -0.8f, -5.6f, -4.8f, -8.2f)
                lineToRelative(1.2f, -2.2f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveTo(21f, 21.4f)
                curveTo(17.6f, 15.6f, 20.4f, 6.2f, 31f, 4.6f)
                curveTo(34f, 4.1f, 37f, 4f, 40f, 4f)
                reflectiveCurveToRelative(6f, 0.1f, 9f, 0.6f)
                curveToRelative(10.6f, 1.6f, 13.4f, 11f, 10f, 16.8f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeAlpha = 0.1f,
                strokeLineWidth = 1.4f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(30.5f, 17.6f)
                curveToRelative(-1f, -4.6f, 0.5f, -9f, 3.7f, -10.8f)
                moveToRelative(15.3f, 10.8f)
                curveToRelative(1f, -4.6f, -0.5f, -9f, -3.7f, -10.8f)
            }
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveTo(22.2f, 19.6f)
                curveToRelative(5.6f, -1f, 11.6f, -1.4f, 17.8f, -1.4f)
                reflectiveCurveToRelative(12.2f, 0.4f, 17.8f, 1.4f)
                curveToRelative(0.7f, 0.2f, 1.1f, 0.8f, 1f, 1.6f)
                lineToRelative(-0.2f, 1.6f)
                curveToRelative(-0.1f, 0.6f, -0.7f, 1f, -1.4f, 0.9f)
                curveToRelative(-5.6f, -1f, -11.4f, -1.5f, -17.2f, -1.5f)
                reflectiveCurveToRelative(-11.6f, 0.5f, -17.2f, 1.5f)
                curveToRelative(-0.7f, 0.1f, -1.3f, -0.3f, -1.4f, -0.9f)
                lineToRelative(-0.2f, -1.6f)
                curveToRelative(-0.1f, -0.8f, 0.3f, -1.4f, 1f, -1.6f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751)),
                fillAlpha = 0.1f
            ) {
                moveTo(22.2f, 19.6f)
                curveToRelative(5.6f, -1f, 11.6f, -1.4f, 17.8f, -1.4f)
                reflectiveCurveToRelative(12.2f, 0.4f, 17.8f, 1.4f)
                curveToRelative(0.7f, 0.2f, 1.1f, 0.8f, 1f, 1.6f)
                lineToRelative(-0.2f, 1.6f)
                curveToRelative(-0.1f, 0.6f, -0.7f, 1f, -1.4f, 0.9f)
                curveToRelative(-5.6f, -1f, -11.4f, -1.5f, -17.2f, -1.5f)
                reflectiveCurveToRelative(-11.6f, 0.5f, -17.2f, 1.5f)
                curveToRelative(-0.7f, 0.1f, -1.3f, -0.3f, -1.4f, -0.9f)
                lineToRelative(-0.2f, -1.6f)
                curveToRelative(-0.1f, -0.8f, 0.3f, -1.4f, 1f, -1.6f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(32.86f, 32.56f)
                arcToRelative(1.78f, 2.38f, 0f, true, false, 3.56f, 0f)
                arcToRelative(1.78f, 2.38f, 0f, true, false, -3.56f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(43.58f, 32.56f)
                arcToRelative(1.78f, 2.38f, 0f, true, false, 3.56f, 0f)
                arcToRelative(1.78f, 2.38f, 0f, true, false, -3.56f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(43.43f, 40.82f)
                horizontalLineToRelative(-6.86f)
                arcToRelative(3.43f, 3.43f, 0f, false, false, 6.86f, 0f)
            }
        }.build().also { _avatar44 = it }

    private var _avatar45: ImageVector? = null

    val Avatar45: ImageVector
        get() = _avatar45 ?: ImageVector.Builder(
            name = "DoctorAvatar.Avatar45",
            defaultWidth = 80.dp,
            defaultHeight = 88.dp,
            viewportWidth = 80f,
            viewportHeight = 88f,
        ).apply {
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveTo(53.48f, 68.5f)
                lineTo(40f, 83.14f)
                lineTo(26.88f, 68.5f)
                lineToRelative(4.9f, -16.7f)
                horizontalLineToRelative(16.44f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(68.7f, 69.28f)
                arcToRelative(20.51f, 20.51f, 0f, false, false, -20.27f, -17.49f)
                horizontalLineToRelative(-0.17f)
                lineTo(40f, 83.14f)
                lineToRelative(-8.26f, -31.35f)
                horizontalLineToRelative(-0.17f)
                arcToRelative(20.49f, 20.49f, 0f, false, false, -20.26f, 17.49f)
                arcToRelative(31.35f, 31.35f, 0f, false, false, 57.39f, 0f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(50.54f, 64.64f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, 8.74f, 0f)
                arcToRelative(4.37f, 4.37f, 0f, true, false, -8.74f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(55.03f, 52.98f)
                verticalLineToRelative(7.29f)
                moveToRelative(-30.19f, -7.29f)
                verticalLineToRelative(9.72f)
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19.1f, 73.39f)
                horizontalLineToRelative(-2.6f)
                verticalLineToRelative(-4.16f)
                curveToRelative(0f, -3.79f, 2.71f, -6.5f, 6f, -6.5f)
                horizontalLineTo(27f)
                arcToRelative(6f, 6f, 0f, false, true, 6f, 6f)
                verticalLineToRelative(4.7f)
                horizontalLineToRelative(-2.69f)
            }
            path(
                fill = SolidColor(Color(0xFFEAD3C1))
            ) {
                moveTo(40f, 56.49f)
                arcToRelative(9.6f, 9.6f, 0f, false, true, -5.59f, -1.8f)
                arcTo(9.3f, 9.3f, 0f, false, true, 32.68f, 53f)
                lineToRelative(-0.94f, -1.17f)
                lineTo(33.19f, 47f)
                horizontalLineToRelative(13.7f)
                lineToRelative(1.37f, 4.8f)
                lineToRelative(-1.19f, 1.38f)
                arcToRelative(9.37f, 9.37f, 0f, false, true, -4.64f, 3f)
                arcToRelative(9.2f, 9.2f, 0f, false, true, -2.43f, 0.31f)
            }
            path(
                fill = SolidColor(Color(0xFF374751)),
                fillAlpha = 0.1f
            ) {
                moveTo(32.6f, 47.6f)
                arcToRelative(12.2f, 12.2f, 0f, false, false, 14.8f, 0f)
                lineToRelative(-0.35f, -1.1f)
                arcToRelative(11.8f, 11.8f, 0f, false, true, -14.1f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFEAD3C1))
            ) {
                moveTo(55.3f, 25.8f)
                curveToRelative(1.93f, 0f, 2.4f, 0.47f, 2.4f, 2.4f)
                reflectiveCurveToRelative(-0.88f, 4.57f, -2.81f, 4.57f)
                close()
                moveToRelative(-30.6f, 0f)
                curveToRelative(-1.92f, 0f, -2.4f, 0.47f, -2.4f, 2.4f)
                reflectiveCurveToRelative(0.89f, 4.57f, 2.81f, 4.57f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFEAD3C1))
            ) {
                moveTo(55.4f, 25.6f)
                curveToRelative(-0.1f, 8.8f, -1.8f, 23.4f, -15.4f, 23.4f)
                reflectiveCurveTo(24.7f, 34.4f, 24.6f, 25.6f)
                curveToRelative(0f, -7.2f, 6.2f, -11.2f, 15.4f, -11.2f)
                reflectiveCurveToRelative(15.4f, 4f, 15.4f, 11.2f)
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(24.6f, 21.8f)
                horizontalLineToRelative(2.8f)
                curveToRelative(-0.6f, 2f, -1f, 4f, -1.2f, 5.4f)
                horizontalLineToRelative(-1.6f)
                close()
                moveToRelative(30.8f, 0f)
                horizontalLineToRelative(-2.8f)
                curveToRelative(0.6f, 2f, 1f, 4f, 1.2f, 5.4f)
                horizontalLineToRelative(1.6f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(24f, 19.6f)
                curveToRelative(-1.6f, -5.4f, 0.8f, -11.8f, 8.8f, -12.8f)
                curveToRelative(2.4f, -0.3f, 4.8f, -0.4f, 7.2f, -0.4f)
                reflectiveCurveToRelative(4.8f, 0.1f, 7.2f, 0.4f)
                curveToRelative(8f, 1f, 10.4f, 7.4f, 8.8f, 12.8f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF00B291))
            ) {
                moveTo(24.6f, 18.6f)
                curveToRelative(4.8f, -0.9f, 10f, -1.3f, 15.4f, -1.3f)
                reflectiveCurveToRelative(10.6f, 0.4f, 15.4f, 1.3f)
                curveToRelative(0.7f, 0.2f, 1.1f, 0.8f, 1f, 1.7f)
                lineToRelative(-0.3f, 2.1f)
                curveToRelative(-0.1f, 0.7f, -0.7f, 1.1f, -1.3f, 1f)
                curveToRelative(-4.8f, -1f, -9.8f, -1.4f, -14.8f, -1.4f)
                reflectiveCurveToRelative(-10f, 0.4f, -14.8f, 1.4f)
                curveToRelative(-0.6f, 0.1f, -1.2f, -0.3f, -1.3f, -1f)
                lineToRelative(-0.3f, -2.1f)
                curveToRelative(-0.1f, -0.9f, 0.3f, -1.5f, 1f, -1.7f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(32.01f, 29.2f)
                arcToRelative(1.55f, 2f, 0f, true, false, 3.1f, 0f)
                arcToRelative(1.55f, 2f, 0f, true, false, -3.1f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF374751))
            ) {
                moveTo(44.93f, 29.2f)
                arcToRelative(1.55f, 2f, 0f, true, false, 3.1f, 0f)
                arcToRelative(1.55f, 2f, 0f, true, false, -3.1f, 0f)
                close()
            }
            path(
                stroke = SolidColor(Color(0xFF374751)),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineMiter = 10f
            ) {
                moveTo(47.65f, 32.94f)
                horizontalLineToRelative(-2.4f)
                arcToRelative(2.78f, 2.78f, 0f, false, true, -2.72f, -2.21f)
                lineToRelative(-1.05f, -5f)
                horizontalLineToRelative(10f)
                lineToRelative(-1.12f, 5f)
                arcToRelative(2.78f, 2.78f, 0f, false, true, -2.71f, 2.21f)
                close()
                moveToRelative(-12.91f, 0f)
                horizontalLineToRelative(-2.39f)
                arcToRelative(2.78f, 2.78f, 0f, false, true, -2.72f, -2.21f)
                lineToRelative(-1.05f, -5f)
                horizontalLineToRelative(10f)
                lineToRelative(-1.12f, 5f)
                arcToRelative(2.78f, 2.78f, 0f, false, true, -2.72f, 2.21f)
                close()
                moveTo(24.5f, 25.76f)
                horizontalLineToRelative(31.06f)
            }
            path(
                fill = SolidColor(Color(0xFFFFFFFF))
            ) {
                moveTo(43.43f, 39.6f)
                horizontalLineToRelative(-6.86f)
                arcToRelative(3.43f, 3.43f, 0f, false, false, 6.86f, 0f)
            }
            path(
                fill = SolidColor(Color(0xFFE3ECF0))
            ) {
                moveTo(40f, 37.4f)
                curveToRelative(-1.6f, -1f, -5.6f, -1f, -7.4f, 1.4f)
                curveToRelative(-0.4f, 0.6f, 0f, 1.6f, 1.4f, 1.6f)
                curveToRelative(2.2f, 0f, 4.6f, -0.6f, 6f, -1.2f)
                curveToRelative(1.4f, 0.6f, 3.8f, 1.2f, 6f, 1.2f)
                curveToRelative(1.4f, 0f, 1.8f, -1f, 1.4f, -1.6f)
                curveToRelative(-1.8f, -2.4f, -5.8f, -2.4f, -7.4f, -1.4f)
                close()
            }
        }.build().also { _avatar45 = it }

    val all: List<() -> ImageVector> = listOf(
        ::Avatar01,
        ::Avatar02,
        ::Avatar03,
        ::Avatar04,
        ::Avatar05,
        ::Avatar06,
        ::Avatar07,
        ::Avatar08,
        ::Avatar09,
        ::Avatar10,
        ::Avatar11,
        ::Avatar12,
        ::Avatar13,
        ::Avatar14,
        ::Avatar15,
        ::Avatar16,
        ::Avatar17,
        ::Avatar18,
        ::Avatar19,
        ::Avatar20,
        ::Avatar21,
        ::Avatar22,
        ::Avatar23,
        ::Avatar24,
        ::Avatar25,
        ::Avatar26,
        ::Avatar27,
        ::Avatar28,
        ::Avatar29,
        ::Avatar30,
        ::Avatar31,
        ::Avatar32,
        ::Avatar33,
        ::Avatar34,
        ::Avatar35,
        ::Avatar36,
        ::Avatar37,
        ::Avatar38,
        ::Avatar39,
        ::Avatar40,
        ::Avatar41,
        ::Avatar42,
        ::Avatar43,
        ::Avatar44,
        ::Avatar45,
    )
}
