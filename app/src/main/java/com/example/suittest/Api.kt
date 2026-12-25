package com.example.suittest

import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

data class User(
    val id: Int,
    val email: String,
    @SerializedName("first_name") val firstName: String,
    @SerializedName("last_name") val lastName: String,
    val avatar: String
) {
    val fullName get() = "$firstName $lastName"
}

data class UserResponse(val page: Int, @SerializedName("total_pages") val totalPages: Int, val data: List<User>)

interface Api {
    @GET("api/users")
    suspend fun users(
        @Query("page") page: Int,
        @Query("per_page") perPage: Int = 10,
        @Header("x-api-key") key: String = BuildConfig.API_KEY
    ): UserResponse

    companion object {
        val instance: Api = Retrofit.Builder()
            .baseUrl("https://reqres.in/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(Api::class.java)
    }
}
