package com.metrolist.shared.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.ui.components.InlineSearchField
import com.metrolist.shared.ui.components.images.AsyncImage
import com.metrolist.shared.ui.icons.MetrolistIcons
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

internal fun LazyListScope.orelisseHomeHeader(
    recentSongs: List<SongItem>,
    selectedFilter: HomeBrowseFilter,
    onFilterChange: (HomeBrowseFilter) -> Unit,
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: (String) -> Unit,
    onSongClick: (SongItem) -> Unit,
    onPlaySong: (SongItem) -> Unit,
    onSeeAll: () -> Unit,
    isOffline: Boolean = false,
) {
    item(key = "orelisse_home_identity") {
        OrelisseHomeIdentity(
            query = query,
            onQueryChange = onQueryChange,
            onSearch = onSearch,
            selectedFilter = selectedFilter,
            onFilterChange = onFilterChange,
            isOffline = isOffline,
        )
    }

    val recent = recentSongs
        .distinctBy(SongItem::id)
        .filter { song ->
            query.isBlank() ||
                song.title.contains(query.trim(), ignoreCase = true) ||
                song.artists.any { it.name.contains(query.trim(), ignoreCase = true) }
        }
        .take(12)

    if ((selectedFilter == HomeBrowseFilter.ALL || selectedFilter == HomeBrowseFilter.MUSIC) && recent.isNotEmpty()) {
        item(key = "orelisse_last_played") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "Last Played",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                LastPlayedRow(
                    song = recent.first(),
                    onSongClick = { onSongClick(recent.first()) },
                    onPlay = { onPlaySong(recent.first()) },
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.38f))
            }
        }

        item(key = "orelisse_recently_played") {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Recently Played",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "See All",
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onSeeAll)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(recent, key = { "recently-played-${it.id}" }) { song ->
                        RecentlyPlayedCard(song = song, onClick = { onSongClick(song) })
                    }
                }
            }
        }
    }
}

@Composable
private fun OrelisseHomeIdentity(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: (String) -> Unit,
    selectedFilter: HomeBrowseFilter,
    onFilterChange: (HomeBrowseFilter) -> Unit,
    isOffline: Boolean,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 26.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
            Text(
                text = "ORELISSE",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = 31.sp,
                    lineHeight = 36.sp,
                    fontWeight = FontWeight.Normal,
                    letterSpacing = 4.2.sp,
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
            Text(
                text = "A quieter way to listen",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    fontWeight = FontWeight.Normal,
                    fontStyle = FontStyle.Italic,
                    letterSpacing = 0.55.sp,
                ),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.92f),
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = currentHomeGreeting(),
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = 35.sp,
                    lineHeight = 41.sp,
                    fontWeight = FontWeight.Normal,
                    letterSpacing = (-0.55).sp,
                ),
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (isOffline) {
                Text(
                    text = "Offline mode",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        InlineSearchField(
            query = query,
            onQueryChange = onQueryChange,
            onSearch = onSearch,
            placeholder = "Search music, albums, artists",
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HomeFilterChip("All", HomeBrowseFilter.ALL, selectedFilter, onFilterChange)
            HomeFilterChip("Music", HomeBrowseFilter.MUSIC, selectedFilter, onFilterChange)
            HomeFilterChip("Albums", HomeBrowseFilter.ALBUMS, selectedFilter, onFilterChange)
            HomeFilterChip("Artists", HomeBrowseFilter.ARTISTS, selectedFilter, onFilterChange)
        }
    }
}

@Composable
private fun HomeFilterChip(
    label: String,
    filter: HomeBrowseFilter,
    selectedFilter: HomeBrowseFilter,
    onClick: (HomeBrowseFilter) -> Unit,
) {
    val selected = filter == selectedFilter
    Surface(
        onClick = { onClick(filter) },
        shape = CircleShape,
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.42f)),
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 15.dp, vertical = 8.dp),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
        )
    }
}

@Composable
private fun LastPlayedRow(
    song: SongItem,
    onSongClick: () -> Unit,
    onPlay: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            url = song.thumbnail,
            contentDescription = null,
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(11.dp))
                .clickable(onClick = onSongClick),
            contentScale = ContentScale.Crop,
        )
        Spacer(Modifier.width(12.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .clickable(onClick = onSongClick),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = song.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = song.artists.joinToString(", ") { it.name },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(12.dp))
        Surface(
            onClick = onPlay,
            modifier = Modifier.size(42.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        ) {
            Icon(
                imageVector = MetrolistIcons.Default.PlayArrow,
                contentDescription = "Play ${song.title}",
                modifier = Modifier.padding(10.dp),
            )
        }
    }
}

@Composable
private fun RecentlyPlayedCard(
    song: SongItem,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .width(126.dp)
            .clickable(onClick = onClick),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        AsyncImage(
            url = song.thumbnail,
            contentDescription = song.title,
            modifier = Modifier
                .size(126.dp)
                .clip(RoundedCornerShape(13.dp)),
            contentScale = ContentScale.Crop,
        )
        Text(
            text = song.title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = song.artists.joinToString(", ") { it.name },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private fun currentHomeGreeting(): String {
    val hour = Clock.System.now().toLocalDateTime(TimeZoneContext.System.currentTimeZone()).hour
    return when (hour) {
        in 5..11 -> "Good morning"
        in 12..17 -> "Good afternoon"
        else -> "Good evening"
    }
}
