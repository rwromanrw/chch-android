package com.rw.chch

import android.app.Application
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.request.crossfade
import coil3.size.Precision

class ChchApp : Application(), SingletonImageLoader.Factory {
    lateinit var api: DvachApi
        private set

    override fun onCreate() {
        super.onCreate()
        api = DvachApi(this)
    }

    override fun newImageLoader(context: android.content.Context): ImageLoader =
        ImageLoader.Builder(context)
            .components { add(OkHttpNetworkFetcherFactory(callFactory = { api.client })) }
            .precision(Precision.EXACT)
            .crossfade(false)
            .build()
}
