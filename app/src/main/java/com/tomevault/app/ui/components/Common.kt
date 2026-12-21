package com.tomevault.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tomevault.app.model.Book
import com.tomevault.app.ui.theme.Background
import com.tomevault.app.ui.theme.Gold
import com.tomevault.app.ui.theme.GoldDim
import com.tomevault.app.ui.theme.Line
import com.tomevault.app.ui.theme.Panel
import com.tomevault.app.ui.theme.PanelRaised
import com.tomevault.app.ui.theme.Red
import com.tomevault.app.ui.theme.RedDeep
import com.tomevault.app.ui.theme.TextDim
import com.tomevault.app.ui.theme.TextPrimary
import com.tomevault.app.ui.theme.TrackDark
import com.tomevault.app.ui.theme.hsl

@Composable
fun Cover(book: Book, width: Int = 100, height: Int = 150, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(width.dp, height.dp)
            .border(1.dp, Line, RoundedCornerShape(6.dp))
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        hsl(book.hue, 0.30f, 0.26f),
                        hsl(book.hue, 0.35f, 0.10f),
                        Color.Black
                    )
                ),
                RoundedCornerShape(6.dp)
            )
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            book.badge?.let { badge ->
                Box(
                    modifier = Modifier
                        .align(Alignment.End)
                        .background(RedDeep, RoundedCornerShape(2.dp))
                        .padding(horizontal = 4.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = badge,
                        fontSize = 6.sp,
                        letterSpacing = 0.08.sp * 6,
                        color = TextPrimary
                    )
                }
                Spacer(Modifier.height(4.dp))
            }
            Text(text = "❖", color = Gold, fontSize = 14.sp)
            Spacer(Modifier.height(4.dp))
            Text(
                text = book.title,
                color = TextPrimary,
                fontSize = if (width > 70) 9.sp else 7.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.Serif,
                lineHeight = 12.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(5.dp))
            Box(
                Modifier
                    .width((width * 0.4f).dp)
                    .height(1.dp)
                    .background(GoldDim)
            )
            Spacer(Modifier.height(5.dp))
            Text(
                text = book.author,
                color = TextDim,
                fontSize = if (width > 70) 7.sp else 6.sp,
                fontStyle = FontStyle.Italic,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (book.progress > 0f) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(Color.Black.copy(alpha = 0.6f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(book.progress.coerceIn(0f, 1f))
                        .height(3.dp)
                        .background(Brush.horizontalGradient(listOf(Red, Gold)))
                )
            }
        }
    }
}

@Composable
fun Chip(label: String, active: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(if (active) Gold else Color.Transparent, RoundedCornerShape(999.dp))
            .border(1.dp, if (active) Gold else Line, RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.5.sp,
            color = if (active) Background else TextDim
        )
    }
}

@Composable
fun Bar(progress: Float, height: Int = 3, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height.dp)
            .background(TrackDark, RoundedCornerShape(2.dp))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .height(height.dp)
                .background(Brush.horizontalGradient(listOf(Red, Gold)))
        )
    }
}

@Composable
fun TopBar(
    title: String,
    sub: String? = null,
    onBack: (() -> Unit)? = null,
    right: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(PanelRaised)
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Gold
                )
            }
        }
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                color = TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (sub != null) {
                Text(
                    text = sub,
                    color = TextDim,
                    fontSize = 9.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        right?.invoke()
    }
    Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
}

@Composable
fun Breadcrumb(trail: List<String>, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        trail.forEachIndexed { index, item ->
            if (index > 0) {
                Text(text = "/", color = Line, fontSize = 9.sp)
            }
            Text(
                text = item,
                color = if (index == trail.lastIndex) Gold else TextDim,
                fontSize = 9.sp
            )
        }
    }
}

@Composable
fun GoldButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(
                Brush.verticalGradient(listOf(Red, RedDeep)),
                RoundedCornerShape(4.dp)
            )
            .border(1.dp, GoldDim, RoundedCornerShape(4.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            color = TextPrimary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp
        )
    }
}

@Composable
fun PanelButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(PanelRaised, RoundedCornerShape(4.dp))
            .border(1.dp, Line, RoundedCornerShape(4.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            color = Gold,
            fontSize = 10.sp
        )
    }
}

@Composable
fun CircleMarker(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(24.dp)
            .border(1.dp, Line, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, color = GoldDim, fontSize = 9.sp)
    }
}
