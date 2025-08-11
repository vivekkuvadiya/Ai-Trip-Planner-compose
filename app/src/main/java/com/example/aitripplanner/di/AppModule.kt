package com.example.aitripplanner.di

import android.content.Context
import com.example.aitripplanner.data.auth.AuthRepositoryImpl
import com.example.aitripplanner.domain.auth.AuthRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
object AppModule {

    @Provides
    @Singleton
    fun provideAuthRepository(@ApplicationContext context: Context): AuthRepository{
        return AuthRepositoryImpl(context)
    }

}