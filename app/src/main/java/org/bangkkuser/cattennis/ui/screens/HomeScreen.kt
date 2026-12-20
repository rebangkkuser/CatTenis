package org.bangkkuser.cattennis.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.List
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SportsTennis
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.bangkkuser.cattennis.R
import org.bangkkuser.cattennis.data.AppPreferences
import org.bangkkuser.cattennis.game.Cat
import org.bangkkuser.cattennis.game.Levels
import org.bangkkuser.cattennis.game.RacketSkin
import org.bangkkuser.cattennis.game.ScenarioId
import org.bangkkuser.cattennis.ui.LocalGameAssets
import org.bangkkuser.cattennis.ui.components.CatImage
import org.bangkkuser.cattennis.ui.components.MenuCard
import org.bangkkuser.cattennis.ui.components.rememberClick

@Composable
fun HomeScreen(
    prefs: AppPreferences,
    onContinue: () -> Unit,
    onOpenLevels: () -> Unit,
    onOpenCats: () -> Unit,
    onOpenScenarios: () -> Unit,
    onOpenRackets: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenDemo: () -> Unit,
    onOpenCatVsCat: () -> Unit,
) {
    val click = rememberClick()
    val featuredLevel = Levels.all[prefs.unlockedIndex.coerceIn(0, Levels.lastIndex)]
    val featuredCat = featuredLevel.cat
    val featuredScenario = prefs.scenarioOverride ?: featuredLevel.scenario
    val continueLabel = if (prefs.unlockedIndex > 0 || prefs.wonLevels.isNotEmpty()) {
        stringResource(R.string.home_continue_level, featuredLevel.number)
    } else {
        stringResource(R.string.home_play)
    }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
        ) {
            Column {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = stringResource(R.string.home_tagline),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Spacer(Modifier.height(18.dp))
            HeroCard(cat = featuredCat, scenario = featuredScenario, racketSkin = prefs.racketSkin)
            Spacer(Modifier.height(16.dp))

            Button(
                onClick = {
                    click()
                    onContinue()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                shape = RoundedCornerShape(20.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                )
                Spacer(Modifier.size(8.dp))
                Text(
                    text = continueLabel,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(
                    R.string.home_progress,
                    prefs.wonLevels.size,
                    Levels.all.size,
                ),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp),
            )

            Spacer(Modifier.height(14.dp))
            MenuCard(
                title = stringResource(R.string.home_demo),
                icon = Icons.Rounded.PlayCircle,
                onClick = onOpenDemo,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(12.dp))
            MenuCard(
                title = stringResource(R.string.home_cat_vs_cat),
                icon = Icons.Rounded.SportsEsports,
                onClick = onOpenCatVsCat,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                MenuCard(
                    title = stringResource(R.string.home_levels),
                    icon = Icons.Rounded.List,
                    onClick = onOpenLevels,
                    modifier = Modifier.weight(1f),
                )
                MenuCard(
                    title = stringResource(R.string.home_cats),
                    icon = Icons.Rounded.Pets,
                    onClick = onOpenCats,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                MenuCard(
                    title = stringResource(R.string.home_scenarios),
                    icon = Icons.Rounded.Landscape,
                    onClick = onOpenScenarios,
                    modifier = Modifier.weight(1f),
                )
                MenuCard(
                    title = stringResource(R.string.home_rackets),
                    icon = Icons.Rounded.SportsTennis,
                    onClick = onOpenRackets,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                MenuCard(
                    title = stringResource(R.string.home_settings),
                    icon = Icons.Rounded.Settings,
                    onClick = onOpenSettings,
                    modifier = Modifier.weight(1f),
                )
                MenuCard(
                    title = stringResource(R.string.home_about),
                    icon = Icons.Rounded.Info,
                    onClick = onOpenAbout,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(20.dp))
            Text(
                text = "${stringResource(R.string.about_created_by)} rebangkkuser",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun HeroCard(cat: Cat, scenario: ScenarioId, racketSkin: RacketSkin) {
    val assets = LocalGameAssets.current
    val racket = assets.racket(racketSkin)
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .height(232.dp),
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        ),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 12.dp)
                    .size(170.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
            )
            CatImage(
                cat = cat,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 12.dp)
                    .size(168.dp),
            )
            Image(
                bitmap = racket,
                contentDescription = stringResource(R.string.cd_racket),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 10.dp, bottom = 4.dp)
                    .size(width = 76.dp, height = 114.dp)
                    .rotate(-24f),
                contentScale = ContentScale.Fit,
            )
            Image(
                bitmap = assets.ball,
                contentDescription = stringResource(R.string.cd_ball),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 92.dp, bottom = 24.dp)
                    .size(38.dp),
                contentScale = ContentScale.Fit,
            )
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth(0.6f)
                    .padding(18.dp),
            ) {
                Text(
                    text = stringResource(R.string.home_featured_cat),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                )
                Text(
                    text = stringResource(cat.nameRes),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                ) {
                    Text(
                        text = stringResource(R.string.home_featured_scenario) + " · " + stringResource(scenario.titleRes),
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }
        }
    }
}
