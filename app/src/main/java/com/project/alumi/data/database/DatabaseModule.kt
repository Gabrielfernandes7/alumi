package com.project.alumi.data.database

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun database(@ApplicationContext context: Context): AlumiDatabase =
        Room.databaseBuilder(context, AlumiDatabase::class.java, "alumi.db").build()

    @Provides
    fun bookmarkDao(database: AlumiDatabase): BookmarkDao = database.bookmarkDao()

    @Provides
    fun highlightDao(database: AlumiDatabase): HighlightDao = database.highlightDao()
}
