package com.stash.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import com.stash.core.ui.components.AlbumSquareCard
import com.stash.core.ui.components.HomeRailCardSize
import com.stash.core.ui.components.SectionHeader
import com.stash.data.ytmusic.model.AlbumSource
import com.stash.data.ytmusic.model.AlbumSummary
import com.stash.data.ytmusic.model.PlaylistSummary

@Composable
internal fun DiscoveryAlbumRow(
    title: String,
    albums: List<AlbumSummary>,
    onOpen: (AlbumSummary) -> Unit,
    topSpacing: Dp = 16.dp,
    lossless: Boolean = true,
    onMore: ((AlbumSummary) -> Unit)? = null,
) {
    Column(
        modifier = Modifier.padding(top = topSpacing),
    ) {
        SectionHeader(title = title)

        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(
                items = albums,
                key = { it.id },
            ) { album ->
                AlbumSquareCard(
                    title = album.title,
                    artist = album.artist,
                    thumbnailUrl = album.thumbnailUrl,
                    year = album.year,
                    isLossless = lossless,
                    size = HomeRailCardSize,
                    onLongClickLabel = onMore?.let {
                        stringResource(R.string.home_card_more, album.title)
                    },
                    onLongClick = onMore?.let { more ->
                        { more(album) }
                    },
                    onClick = {
                        onOpen(album)
                    },
                )
            }
        }
    }
}

@Composable
internal fun DiscoveryPlaylistRow(
    title: String,
    playlists: List<PlaylistSummary>,
    onOpen: (AlbumSummary) -> Unit,
    onSeeAll: () -> Unit,
    topSpacing: Dp = 16.dp,
) {
    Column(
        modifier = Modifier.padding(top = topSpacing),
    ) {
        SectionHeader(
    title = title,
    actionText = "See all",
    onActionClick = onSeeAll,
)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(
                items = playlists,
                key = { it.id },
            ) { playlist ->
                AlbumSquareCard(
                    title = playlist.title,
                    artist = playlist.curator,
                    thumbnailUrl = playlist.thumbnailUrl,
                    year = "${playlist.trackCount} tracks",
                    isLossless = false,
                    size = HomeRailCardSize,
                    onClick = {
                        onOpen(playlist.toDiscoveryAlbum())
                    },
                )
            }
        }
    }
}

private fun PlaylistSummary.toDiscoveryAlbum(): AlbumSummary =
    AlbumSummary(
        id = id,
        title = title,
        artist = curator,
        thumbnailUrl = thumbnailUrl,
        year = null,
        source = AlbumSource.QOBUZ_PLAYLIST,
    )
