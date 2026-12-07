package br.edu.ifal.cavalos.data.remote

import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

/** Configura o Retrofit para a Fake API pessoal do projeto. */
object TreinoApiHelper {
    private const val URL_BASE =
        "https://fake-db-pi.vercel.app/dbfake/@8U8p7mM-z5G9/FelipheMP/api-fake-si/"

    val dataSource: TreinoRemoteDataSource by lazy {
        Retrofit.Builder()
            .baseUrl(URL_BASE)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
            .create(TreinoRemoteDataSource::class.java)
    }
}
