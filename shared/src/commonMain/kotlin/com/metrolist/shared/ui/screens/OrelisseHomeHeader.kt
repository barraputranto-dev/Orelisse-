package com.metrolist.shared.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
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

    val recent = recentSongs.distinctBy(SongItem::id).take(12).takeIf { query.isBlank() }.orEmpty()
    if (selectedFilter == HomeBrowseFilter.ALL || selectedFilter == HomeBrowseFilter.MUSIC) {
        recent.firstOrNull()?.let { lastPlayed ->
            item(key = "orelisse_last_played") {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    LastPlayedRow(
                        song = lastPlayed,
                        onSongClick = { onSongClick(lastPlayed) },
                        onPlay = { onPlaySong(lastPlayed) },
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.36f))
                }
            }
        }

        item(key = "orelisse_recently_played") {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Recently Played",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "See All",
                        modifier = Modifier.clip(CircleShape).clickable(onClick = onSeeAll).padding(horizontal = 12.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                if (recent.isNotEmpty()) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        items(recent, key = { "recently-played-${it.id}" }) { song ->
                            RecentlyPlayedCard(song = song, onClick = { onSongClick(song) })
                        }
                    }
                } else {
                    Text(
                        text = "Nothing played yet",
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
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
        modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 14.dp),
        verticalArrangement = Arrangement.spacedBy(17.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = "ORELISSE",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = 36.sp,
                    lineHeight = 42.sp,
                    fontWeight = FontWeight.Normal,
                    letterSpacing = 7.sp,
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
            Text(
                text = "by Janitra Barra",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = 14.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.Normal,
                    fontStyle = FontStyle.Italic,
                    letterSpacing = 0.25.sp,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = currentHomeGreeting(),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 31.sp,
                    lineHeight = 37.sp,
                    fontWeight = FontWeight.Normal,
                    letterSpacing = (-0.4).sp,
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
            placeholder = "Songs, artists, albums",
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
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.36f))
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
        modifier = Modifier.heightIn(min = 40.dp),
        shape = CircleShape,
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.48f)),
        tonalElevation = 0.dp,
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 15.dp, vertical = 9.dp),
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
            modifier = Modifier.size(92.dp).clip(RoundedCornerShape(16.dp)).clickable(onClick = onSongClick),
            contentScale = ContentScale.Crop,
        )
        Spacer(Modifier.width(14.dp))
        Column(
            modifier = Modifier.weight(1f).clickable(onClick = onSongClick),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = "Last played",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 15.sp,
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.Normal,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = song.title,
                style = MaterialTheme.typography.headlineSmall.copy(fontSize = 23.sp, lineHeight = 27.sp),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = song.artists.joinToString(", ") { it.name },
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(10.dp))
        Surface(
            onClick = onPlay,
            modifier = Modifier.size(54.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            shadowElevation = 2.dp,
        ) {
            Icon(
                imageVector = MetrolistIcons.Default.PlayArrow,
                contentDescription = "Play ${song.title}",
                modifier = Modifier.padding(14.dp),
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
        modifier = Modifier.width(156.dp).clickable(onClick = onClick),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        AsyncImage(
            url = song.thumbnail,
            contentDescription = song.title,
            modifier = Modifier.size(156.dp).clip(RoundedCornerShape(20.dp)),
            contentScale = ContentScale.Crop,
        )
        Text(
            text = song.title,
            style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp, lineHeight = 20.sp),
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = song.artists.joinToString(", ") { it.name },
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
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
