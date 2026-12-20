package org.bangkkuser.cattennis.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.bangkkuser.cattennis.R
import org.bangkkuser.cattennis.data.AppPreferences
import org.bangkkuser.cattennis.game.Cat
import org.bangkkuser.cattennis.game.Cats
import org.bangkkuser.cattennis.game.isBossLocked
import org.bangkkuser.cattennis.ui.components.CatImage
import org.bangkkuser.cattennis.ui.components.CatTalkDialog
import org.bangkkuser.cattennis.ui.components.ScreenHeader
import org.bangkkuser.cattennis.ui.components.StatBar
import org.bangkkuser.cattennis.ui.components.rememberClick

@Composable
fun CatsScreen(
    prefs: AppPreferences,
    onBack: () -> Unit,
    onChallenge: (Cat) -> Unit,
) {
    var talkingCat by remember { mutableStateOf<Cat?>(null) }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            ScreenHeader(
                title = stringResource(R.string.cats_title),
                subtitle = stringResource(R.string.cats_subtitle),
                onBack = onBack,
            )
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(Cats.all, key = { it.id }) { cat ->
                    CatCard(
                        cat = cat,
                        locked = cat.isBossLocked(prefs.unlockedIndex),
                        friendlyPoints = prefs.friendlyPoints,
                        onTalk = { talkingCat = cat },
                        onChallenge = { onChallenge(cat) },
                    )
                }
            }
        }
    }

    talkingCat?.let { cat ->
        CatTalkDialog(
            cat = cat,
            onDismiss = { talkingCat = null },
        )
    }
}

@Composable
private fun CatCard(
    cat: Cat,
    locked: Boolean,
    friendlyPoints: Int,
    onTalk: () -> Unit,
    onChallenge: () -> Unit,
) {
    val click = rememberClick()
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        border = if (cat.boss) {
            BorderStroke(1.5.dp, Color(0xFFFFC107))
        } else {
            null
        },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(98.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center,
            ) {
                CatImage(
                    cat = cat,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(6.dp),
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(cat.nameRes),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    if (cat.boss) {
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = Color(0xFFFFC107),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                Text(
                    text = stringResource(cat.taglineRes),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                StatBar(
                    label = stringResource(R.string.stat_speed),
                    value = cat.stats.speed,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(5.dp))
                StatBar(
                    label = stringResource(R.string.stat_precision),
                    value = cat.stats.precision,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(5.dp))
                StatBar(
                    label = stringResource(R.string.stat_size),
                    value = cat.stats.size,
                    color = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(10.dp))
                if (locked) {
                    Text(
                        text = stringResource(
                            R.string.cat_boss_locked_level,
                            cat.bossUnlockIndex ?: 0,
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                    Spacer(Modifier.height(8.dp))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            click()
                            onTalk()
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.cat_talk),
                            maxLines = 1,
                        )
                    }
                    if (!locked) {
                        FilledTonalButton(
                            onClick = {
                                click()
                                onChallenge()
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.challenge),
                                maxLines = 1,
                            )
                        }
                    }
                }
                if (!locked) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.cat_friendly_note_points, friendlyPoints),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
