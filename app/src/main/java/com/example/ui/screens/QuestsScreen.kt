package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.QuestCatalog
import com.example.model.PlayerProfile
import com.example.model.QuestDefinition
import com.example.model.QuestReward
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.MintSuccess
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SpaceGroteskFontFamily

private fun rewardLabel(r: QuestReward): String {
    return listOfNotNull(
        r.coins.takeIf { it > 0 }?.let { "$it coins" },
        r.tickets.takeIf { it > 0 }?.let { "$it ticket" }
    ).joinToString(" + ")
}

@Composable
fun QuestsScreen(
    profile: PlayerProfile,
    onClaimQuest: (String) -> Unit
) {
    val questsState = QuestCatalog.freshQuests(profile.quests)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White.copy(alpha = 0.08f),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.TrackChanges, contentDescription = null, tint = Color(0xFF93C5FD), modifier = Modifier.size(24.dp))
                    }
                }
                Column {
                    Text("Quests", fontFamily = SpaceGroteskFontFamily, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("Learn, earn, collect. Missing a day never costs you anything.", fontSize = 13.sp, color = Color.White.copy(alpha = 0.55f))
                }
            }
        }

        item {
            Column(modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth()) {
                Text("Today", fontFamily = SpaceGroteskFontFamily, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("Resets every day", fontSize = 12.sp, color = Color.White.copy(alpha = 0.45f))
            }
        }

        items(QuestCatalog.DAILY_QUESTS, key = { it.id }) { quest ->
            Box(modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth()) {
                QuestCard(
                    quest = quest,
                    value = questsState.daily.valueFor(quest.stat),
                    claimed = quest.id in questsState.daily.claimed,
                    onClaim = { onClaimQuest(quest.id) }
                )
            }
        }

        item {
            Spacer(Modifier.height(4.dp))
            Column(modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth()) {
                Text("This week", fontFamily = SpaceGroteskFontFamily, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("Resets every Monday", fontSize = 12.sp, color = Color.White.copy(alpha = 0.45f))
            }
        }

        items(QuestCatalog.WEEKLY_QUESTS, key = { it.id }) { quest ->
            Box(modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth()) {
                QuestCard(
                    quest = quest,
                    value = questsState.weekly.valueFor(quest.stat),
                    claimed = quest.id in questsState.weekly.claimed,
                    onClaim = { onClaimQuest(quest.id) }
                )
            }
        }

        item {
            Row(
                modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth().padding(top = 4.dp, bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = Color.White.copy(alpha = 0.35f), modifier = Modifier.size(16.dp))
                Text("More quests and events are coming.", fontSize = 12.sp, color = Color.White.copy(alpha = 0.38f))
            }
        }
    }
}

@Composable
private fun QuestCard(
    quest: QuestDefinition,
    value: Int,
    claimed: Boolean,
    onClaim: () -> Unit
) {
    val done = value >= quest.goal
    val pct = (value.coerceAtMost(quest.goal).toFloat() / quest.goal.toFloat()).coerceIn(0f, 1f)
    val icon = if (quest.reward.tickets > 0) Icons.Filled.ConfirmationNumber else Icons.Filled.MonetizationOn

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.White.copy(alpha = 0.06f),
        border = BorderStroke(1.dp, if (done && !claimed) GoldCoin.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.1f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White.copy(alpha = 0.08f),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (claimed) Icons.Filled.Check else icon,
                        contentDescription = null,
                        tint = if (claimed) MintSuccess else GoldCoin,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(quest.title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.1f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction = pct)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(Brush.horizontalGradient(listOf(PrimaryBlue, AccentCyan)))
                    )
                }
                Text(
                    text = "${value.coerceAtMost(quest.goal)} / ${quest.goal} · reward ${rewardLabel(quest.reward)}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White.copy(alpha = 0.48f)
                )
            }

            Button(
                onClick = onClaim,
                enabled = done && !claimed,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (done && !claimed) GoldCoin else Color.White.copy(alpha = 0.08f),
                    contentColor = if (done && !claimed) Color(0xFF2A1A00) else Color.White.copy(alpha = 0.35f),
                    disabledContainerColor = Color.White.copy(alpha = 0.08f),
                    disabledContentColor = Color.White.copy(alpha = 0.35f)
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                modifier = Modifier.testTag("quest_claim_${quest.id}")
            ) {
                Text(
                    text = when {
                        claimed -> "Claimed"
                        done -> "Claim"
                        else -> "In progress"
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
