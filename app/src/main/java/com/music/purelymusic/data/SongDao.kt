//Copyright (c) [2026] [eason204646]
//[purelymusic] is licensed under Mulan PSL v2.
//You can use this software according to the terms and conditions of the Mulan
//PSL v2.
//You may obtain a copy of Mulan PSL v2 at:
//         http://license.coscl.org.cn/MulanPSL2
//THIS SOFTWARE IS PROVIDED ON AN "AS IS" BASIS, WITHOUT WARRANTIES OF ANY
//KIND, EITHER EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO
//NON-INFRINGEMENT, MERCHANTABILITY OR FIT FOR A PARTICULAR PURPOSE.
//See the Mulan PSL v2 for more details.
//
//Mulan Permissive Software License，Version 2
//
//Mulan Permissive Software License，Version 2 (Mulan PSL v2)
//
//January 2020 http://license.coscl.org.cn/MulanPSL2
package com.music.purelymusic.data

import androidx.room.*

@Dao
interface SongDao {
    @Query("SELECT * FROM songs ORDER BY id DESC")
    suspend fun getAllSongs(): List<SongEntity>

    @Query("SELECT * FROM songs WHERE id = :songId")
    suspend fun getSongById(songId: Long): SongEntity?

    @Query("SELECT * FROM songs WHERE musicUri = :musicUri LIMIT 1")
    suspend fun findByMusicUri(musicUri: String): SongEntity?

    @Query("SELECT * FROM songs WHERE title = :title AND artist = :artist LIMIT 1")
    suspend fun findByTitleAndArtist(title: String, artist: String): SongEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSong(song: SongEntity)

    @Update
    suspend fun updateSong(song: SongEntity)

    @Query("SELECT * FROM songs WHERE lastPlayedTime > 0 ORDER BY lastPlayedTime DESC LIMIT 50")
    suspend fun getRecentSongs(): List<SongEntity>

    @Query("UPDATE songs SET lastPlayedTime = :playedAt, playCount = playCount + 1 WHERE id = :songId")
    suspend fun recordPlayback(songId: Long, playedAt: Long)

    // 🚩 v2.5: 搜索歌曲（按歌名或歌手模糊匹配）
    @Query("SELECT * FROM songs WHERE title LIKE '%' || :query || '%' OR artist LIKE '%' || :query || '%' ORDER BY id DESC")
    suspend fun searchSongs(query: String): List<SongEntity>

    // 🚩 v2.5: 获取收藏歌曲
    @Query("SELECT * FROM songs WHERE isFavorite = 1 ORDER BY id DESC")
    suspend fun getFavoriteSongs(): List<SongEntity>

    // 🚩 v2.5: 在收藏中搜索
    @Query("SELECT * FROM songs WHERE isFavorite = 1 AND (title LIKE '%' || :query || '%' OR artist LIKE '%' || :query || '%') ORDER BY id DESC")
    suspend fun searchFavoriteSongs(query: String): List<SongEntity>

    // 🚩 v2.5: 更新收藏状态
    @Query("UPDATE songs SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateSongFavorite(id: Long, isFavorite: Int)

    @Query("UPDATE songs SET albumId = NULL, album = NULL WHERE albumId = :albumId")
    suspend fun clearAlbum(albumId: String)

    @Query("UPDATE songs SET albumId = :albumId, album = :newName WHERE albumId = :albumId OR (albumId IS NULL AND album = :oldName)")
    suspend fun renameAlbumReferences(albumId: String, oldName: String, newName: String)

    @Query("SELECT COUNT(*) FROM songs WHERE musicUri = :path OR coverUri = :path OR lrcPath = :path")
    suspend fun countPathReferences(path: String): Int

    @Delete
    suspend fun deleteSong(song: SongEntity)
}
