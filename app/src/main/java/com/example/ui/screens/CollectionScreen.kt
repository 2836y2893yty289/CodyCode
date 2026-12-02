package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.CharacterCatalog
import com.example.model.CodyCharacter
import com.example.model.CodyMood
import com.example.model.PlayerProfile
import com.example.model.Rarity
import com.example.ui.components.CodyAvatar
import com.example.ui.components.RarityBadge
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SpaceGroteskFontFamily

@Composable
fun CollectionScreen(
    profile: PlayerProfile,
    onEquipCharacter: (String) -> Unit
) {
    var filter by remember { mutableStateOf<Rarity?>(null) }
    var selected by remember { mutableStateOf<CodyCharacter?>(null) }

    val owned = remember(profile.ownedCharacterIds) { profile.ownedCharacterIds.toSet() }
    val shelves = remember(filter) {
        val tiers = if (filter == null) CharacterCatalog.RARITY_ORDER else listOf(filter!!)
        tiers.map { r -> r to CharacterCatalog.charactersByRarity(r) }.filter { it.second.isNotEmpty() }
    }

    val discovered = owned.size
    val pct = ((discovered.toDouble() / CharacterCatalog.TOTAL_CHARACTERS) * 100).toInt()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth()) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.05f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Filled.Layers, contentDescription = null, tint = AccentCyan, modifier = Modifier.size(13.dp))
                        Text("ALBUM", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp, color = Color.White.copy(alpha = 0.6f))
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text("Cody Collection", fontFamily = SpaceGroteskFontFamily, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "$discovered of ${CharacterCatalog.TOTAL_CHARACTERS} discovered · $pct% complete",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.6f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChipPill(
                    label = "All ${CharacterCatalog.TOTAL_CHARACTERS}",
                    selected = filter == null,
                    accent = Color.White,
                    onClick = { filter = null },
                    testTag = "filter_all"
                )
                CharacterCatalog.RARITY_LIST.forEach { meta ->
                    FilterChipPill(
                        label = meta.label,
                        selected = filter == meta.rarity,
                        accent = meta.color,
                        onClick = { filter = meta.rarity },
                        testTag = "filter_${meta.rarity.key}"
                    )
                }
            }
        }

        items(shelves, key = { it.first.key }) { (rarity, chars) ->
            Box(modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth()) {
                VaultShelfCard(
                    rarity = rarity,
                    characters = chars,
                    owned = owned,
                    onOpen = { selected = it }
                )
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }

    val charToShow = selected
    if (charToShow != null) {
        CharacterDetailDialog(
            character = charToShow,
            owned = charToShow.id in owned,
            equipped = profile.equippedCharacterId == charToShow.id,
            onEquip = { onEquipCharacter(charToShow.id) },
            onClose = { selected = null }
        )
    }
}

@Composable
private fun FilterChipPill(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = CircleShape,
        color = if (selected) accent.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.04f),
        border = BorderStroke(1.dp, if (selected) accent.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.12f)),
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) accent else Color.White.copy(alpha = 0.55f),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun VaultShelfCard(
    rarity: Rarity,
    characters: List<CodyCharacter>,
    owned: Set<String>,
    onOpen: (CodyCharacter) -> Unit
) {
    val meta = CharacterCatalog.rarityMeta(rarity)
    val ownedCount = characters.count { it.id in owned }

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = Color(0x8C080E1E),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(meta.color)
                    )
                    Text("${meta.label} vault", fontFamily = SpaceGroteskFontFamily, fontSize = 15.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
                Text(
                    text = "$ownedCount/${characters.size}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.5.sp,
                    color = Color.White.copy(alpha = 0.48f)
                )
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(characters, key = { it.id }) { c ->
                    VaultFigureItem(
                        character = c,
                        isOwned = c.id in owned,
                        onOpen = { onOpen(c) }
                    )
                }
            }
        }
    }
}

@Composable
private fun VaultFigureItem(
    character: CodyCharacter,
    isOwned: Boolean,
    onOpen: () -> Unit
) {
    val meta = CharacterCatalog.rarityMeta(character.rarity)
    Column(
        modifier = Modifier
            .width(92.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onOpen)
            .padding(vertical = 4.dp)
            .testTag("vault_figure_${character.id}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(104.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            if (isOwned) {
                CodyAvatar(
                    character = character,
                    size = 86.dp,
                    mood = CodyMood.HAPPY,
                    aura = character.rarity == Rarity.MYTHIC || character.rarity == Rarity.LEGENDARY
                )
            } else {
                Box(
                    modifier = Modifier
                        .padding(bottom = 8.dp)
                        .size(66.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(Color(0xFF232C42), Color(0xFF0A0E18), Color(0xFF02040A))
                            )
                        )
                        .border(1.5.dp, meta.color.copy(alpha = 0.28f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "Locked",
                        tint = Color.White.copy(alpha = 0.3f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Pedestal bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0x66D6E4FF), if (isOwned) meta.color.copy(alpha = 0.55f) else Color(0xD902050C))
                    )
                )
        )

        Spacer(Modifier.height(6.dp))
        Text(
            text = if (isOwned) character.name else "???",
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = if (isOwned) Color.White else Color.White.copy(alpha = 0.32f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = (if (isOwned) meta.label else "Classified").uppercase(),
            fontSize = 8.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp,
            color = if (isOwned) meta.color else Color.White.copy(alpha = 0.22f)
        )
    }
}

@Composable
private fun CharacterDetailDialog(
    character: CodyCharacter,
    owned: Boolean,
    equipped: Boolean,
    onEquip: () -> Unit,
    onClose: () -> Unit
) {
    val meta = CharacterCatalog.rarityMeta(character.rarity)
    Dialog(onDismissRequest = onClose) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color(0xFF080D1E),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(meta.color.copy(alpha = 0.32f), Color(0xFF070B18)),
                                radius = 500f
                            )
                        ),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    CodyAvatar(
                        character = character,
                        size = 165.dp,
                        mood = if (owned) CodyMood.PROUD else CodyMood.HAPPY,
                        aura = owned,
                        silhouette = !owned
                    )
                }

                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (owned) character.name else "Undiscovered",
                                fontFamily = SpaceGroteskFontFamily,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = if (owned) character.trait else "Summon to reveal",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White.copy(alpha = 0.48f)
                            )
                        }
                        RarityBadge(rarity = character.rarity)
                    }

                    Text(
                        text = if (owned) "“${character.line}”" else "This character is still hiding in the gate. Keep summoning to meet them.",
                        fontSize = 13.5.sp,
                        lineHeight = 20.sp,
                        color = Color.White.copy(alpha = 0.65f)
                    )

                    if (owned) {
                        Button(
                            onClick = onEquip,
                            enabled = !equipped,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (equipped) Color.White.copy(alpha = 0.1f) else AccentCyan,
                                contentColor = if (equipped) Color.White.copy(alpha = 0.5f) else Color(0xFF04101F),
                                disabledContainerColor = Color.White.copy(alpha = 0.1f),
                                disabledContentColor = Color.White.copy(alpha = 0.5f)
                            ),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("dialog_equip_button")
                        ) {
                            Icon(
                                imageVector = if (equipped) Icons.Filled.Check else Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (equipped) "Currently equipped" else "Equip as your Cody",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White.copy(alpha = 0.05f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Locked · ${meta.label} tier",
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.45f),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
