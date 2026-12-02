package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CharacterCatalog
import com.example.data.CurriculumCatalog
import com.example.data.GameRepository
import com.example.model.CodyMood
import com.example.model.PlayerProfile
import com.example.ui.components.CodyAvatar
import com.example.ui.components.RarityBadge
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.HeartPink
import com.example.ui.theme.MintSuccess
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SpaceGroteskFontFamily

@Composable
fun ProfileScreen(
    profile: PlayerProfile,
    onBuyHeart: ((String) -> Unit) -> Unit,
    onSaveName: (String, (String) -> Unit) -> Unit,
    onToggleSound: () -> Unit
) {
    val hero = CharacterCatalog.characterById(profile.equippedCharacterId)
    val progress = GameRepository.levelProgress(profile.xp)
    val totalStars = profile.lessonStars.values.sum()

    var nameInput by remember { mutableStateOf("") }
    var feedback by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(32.dp),
                color = Color(0xFF080D1E),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            Brush.linearGradient(
                                listOf(PrimaryBlue.copy(alpha = 0.28f), Color.Transparent, FlameOrange.copy(alpha = 0.16f))
                            )
                        )
                        .padding(22.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        CodyAvatar(character = hero, size = 118.dp, mood = CodyMood.PROUD, aura = true)
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            RarityBadge(rarity = hero.rarity)
                            Text(profile.displayName, fontFamily = SpaceGroteskFontFamily, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Text("Equipped: ${hero.name} · ${hero.trait}", fontSize = 12.5.sp, color = Color.White.copy(alpha = 0.55f))
                            Spacer(Modifier.height(2.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.4f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(fraction = (progress.pct / 100f).coerceIn(0f, 1f))
                                        .height(8.dp)
                                        .clip(CircleShape)
                                        .background(Brush.horizontalGradient(listOf(PrimaryBlue, AccentCyan)))
                                )
                            }
                            Text(
                                text = "LEVEL ${progress.level} · ${progress.into}/${progress.need} XP",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp,
                                color = Color.White.copy(alpha = 0.48f)
                            )
                        }
                    }
                }
            }
        }

        // 6 stats in 2x3 grid
        item {
            Column(
                modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    ProfileStatCard(Icons.Filled.MonetizationOn, "Coins", "${profile.coins}", GoldCoin, Modifier.weight(1f))
                    ProfileStatCard(Icons.Filled.ConfirmationNumber, "Tickets", "${profile.tickets}", AccentCyan, Modifier.weight(1f))
                    ProfileStatCard(Icons.Filled.Favorite, "Hearts", "${profile.hearts}/5", HeartPink, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    ProfileStatCard(Icons.Filled.LocalFireDepartment, "Streak", "${profile.streak}d", FlameOrange, Modifier.weight(1f))
                    ProfileStatCard(Icons.Filled.Star, "Stars", "$totalStars", Color(0xFFFFD75E), Modifier.weight(1f))
                    ProfileStatCard(Icons.Filled.AutoAwesome, "Collection", "${profile.ownedCharacterIds.size}/${CharacterCatalog.TOTAL_CHARACTERS}", Color(0xFFA78BFA), Modifier.weight(1f))
                }
            }
        }

        // Hearts Refill Card
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = Color.White.copy(alpha = 0.06f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Hearts", fontFamily = SpaceGroteskFontFamily, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(
                        text = "Each lesson costs one heart. Hearts refill to five every new day, or you can buy one now.",
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = Color.White.copy(alpha = 0.58f)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        repeat(5) { i ->
                            Icon(
                                imageVector = Icons.Filled.Favorite,
                                contentDescription = null,
                                tint = if (i < profile.hearts) HeartPink else Color.White.copy(alpha = 0.16f),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Button(
                        onClick = { onBuyHeart { err -> feedback = err } },
                        enabled = profile.hearts < 5,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White.copy(alpha = 0.1f),
                            contentColor = Color.White,
                            disabledContainerColor = Color.White.copy(alpha = 0.05f),
                            disabledContentColor = Color.White.copy(alpha = 0.35f)
                        ),
                        modifier = Modifier.testTag("profile_buy_heart_button")
                    ) {
                        Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = GoldCoin, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Refill a heart · 40", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Settings Card
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = Color.White.copy(alpha = 0.06f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("Settings", fontFamily = SpaceGroteskFontFamily, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("DISPLAY NAME", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp, color = Color.White.copy(alpha = 0.45f))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = nameInput,
                                onValueChange = { if (it.length <= 24) nameInput = it },
                                placeholder = { Text(profile.displayName, color = Color.White.copy(alpha = 0.3f)) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = AccentCyan.copy(alpha = 0.65f),
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.14f),
                                    focusedContainerColor = Color.Black.copy(alpha = 0.3f),
                                    unfocusedContainerColor = Color.Black.copy(alpha = 0.3f),
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                ),
                                modifier = Modifier.weight(1f).testTag("profile_name_input")
                            )
                            Button(
                                onClick = {
                                    onSaveName(nameInput) { msg ->
                                        nameInput = ""
                                        feedback = msg
                                    }
                                },
                                enabled = nameInput.trim().isNotEmpty(),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = Color(0xFF0B1428),
                                    disabledContainerColor = Color.White.copy(alpha = 0.15f),
                                    disabledContentColor = Color.White.copy(alpha = 0.4f)
                                ),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                                modifier = Modifier.testTag("profile_save_name_button")
                            ) {
                                Text("Save", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White.copy(alpha = 0.04f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(onClick = onToggleSound)
                            .testTag("profile_sound_toggle")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Icon(
                                    imageVector = if (profile.soundOn) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                                    contentDescription = null,
                                    tint = if (profile.soundOn) AccentCyan else Color.White.copy(alpha = 0.4f),
                                    modifier = Modifier.size(18.dp)
                                )
                                Text("Sound effects", fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.85f))
                            }
                            Surface(
                                shape = CircleShape,
                                color = if (profile.soundOn) MintSuccess.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.1f)
                            ) {
                                Text(
                                    text = if (profile.soundOn) "On" else "Off",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (profile.soundOn) MintSuccess else Color.White.copy(alpha = 0.45f),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    if (feedback.isNotEmpty()) {
                        Text(feedback, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = AccentCyan)
                    }
                }
            }
        }

        // Progress Card
        item {
            val pct = (profile.completedLessons.size.toFloat() / CurriculumCatalog.TOTAL_LESSONS.toFloat()).coerceIn(0f, 1f)
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = Color.White.copy(alpha = 0.06f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Progress", fontFamily = SpaceGroteskFontFamily, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(
                        text = "${profile.completedLessons.size} of ${CurriculumCatalog.TOTAL_LESSONS} lessons · ${profile.totalPulls} summons · ${profile.ownedCharacterIds.size} characters discovered",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.58f)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fraction = pct)
                                .height(8.dp)
                                .clip(CircleShape)
                                .background(Brush.horizontalGradient(listOf(PrimaryBlue, AccentCyan, FlameOrange)))
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun ProfileStatCard(
    icon: ImageVector,
    label: String,
    value: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.White.copy(alpha = 0.06f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            Spacer(Modifier.height(4.dp))
            Text(value, fontFamily = SpaceGroteskFontFamily, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text(label.uppercase(), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp, color = Color.White.copy(alpha = 0.4f))
        }
    }
}
