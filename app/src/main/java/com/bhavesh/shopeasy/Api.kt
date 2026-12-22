package com.bhavesh.shopeasy

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

interface ShopApi {
    @GET("products")
    suspend fun products(): List<Product>

    companion object {
        val instance: ShopApi by lazy {
            Retrofit.Builder()
                .baseUrl("https://fakestoreapi.com/")
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ShopApi::class.java)
        }
    }
}
