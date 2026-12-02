package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CharacterCatalog
import com.example.model.Rarity

@Composable
fun RarityBadge(
    rarity: Rarity,
    modifier: Modifier = Modifier,
    showStars: Boolean = true,
    large: Boolean = false
) {
    val meta = CharacterCatalog.rarityMeta(rarity)
    androidx.compose.material3.Surface(
        modifier = modifier,
        shape = CircleShape,
        color = meta.color.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, meta.edgeColor)
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (large) 14.dp else 10.dp,
                vertical = if (large) 6.dp else 4.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (showStars) {
                Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                    repeat(meta.stars) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = meta.color,
                            modifier = Modifier.size(if (large) 12.dp else 10.dp)
                        )
                    }
                }
            }
            Text(
                text = meta.label.uppercase(),
                color = meta.color,
                fontSize = if (large) 11.5.sp else 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp
            )
        }
    }
}
