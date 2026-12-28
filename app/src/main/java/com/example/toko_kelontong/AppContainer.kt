package com.example.toko_kelontong

import android.content.Context
import com.example.toko_kelontong.data.api.AuthApi
import com.example.toko_kelontong.data.api.ReportApi
import com.example.toko_kelontong.data.api.TransactionApi
import com.example.toko_kelontong.data.api.AuthInterceptor
import com.example.toko_kelontong.data.api.CashierApi
import com.example.toko_kelontong.data.api.CatalogApi
import com.example.toko_kelontong.data.api.KasirApi
import com.example.toko_kelontong.data.api.NotifikasiApi
import com.example.toko_kelontong.data.api.RingkasanAkunApi
import com.example.toko_kelontong.data.api.StokMasukApi
import com.example.toko_kelontong.data.api.TokoApi
import com.example.toko_kelontong.data.api.TutupKasApi
import com.example.toko_kelontong.data.local.SessionManager
import com.example.toko_kelontong.data.local.ThemeManager
import com.example.toko_kelontong.data.repository.AuthRepository
import com.example.toko_kelontong.data.repository.CashierRepository
import com.example.toko_kelontong.data.repository.CatalogChanges
import com.example.toko_kelontong.data.repository.CategoryRepository
import com.example.toko_kelontong.data.repository.HomeRepository
import com.example.toko_kelontong.data.repository.KasirRepository
import com.example.toko_kelontong.data.repository.NotifikasiRepository
import com.example.toko_kelontong.data.repository.RingkasanAkunRepository
import com.example.toko_kelontong.data.repository.ProductRepository
import com.example.toko_kelontong.data.repository.UnitRepository
import com.example.toko_kelontong.data.repository.ReportRepository
import com.example.toko_kelontong.data.repository.StokMasukRepository
import com.example.toko_kelontong.data.repository.TokoRepository
import com.example.toko_kelontong.data.repository.TransactionRepository
import com.example.toko_kelontong.data.repository.TutupKasRepository
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class AppContainer(context: Context) {

    val sessionManager = SessionManager(context)
    val themeManager = ThemeManager(context)

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .addInterceptor(AuthInterceptor(sessionManager))
        .apply {
            if (BuildConfig.DEBUG) {
                addInterceptor(
                    HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY }
                )
            }
        }
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val authApi: AuthApi = retrofit.create(AuthApi::class.java)
    private val transactionApi: TransactionApi = retrofit.create(TransactionApi::class.java)
    private val reportApi: ReportApi = retrofit.create(ReportApi::class.java)
    private val catalogApi: CatalogApi = retrofit.create(CatalogApi::class.java)
    private val kasirApi: KasirApi = retrofit.create(KasirApi::class.java)
    private val ringkasanAkunApi: RingkasanAkunApi = retrofit.create(RingkasanAkunApi::class.java)
    private val cashierApi: CashierApi = retrofit.create(CashierApi::class.java)
    private val tokoApi: TokoApi = retrofit.create(TokoApi::class.java)
    private val notifikasiApi: NotifikasiApi = retrofit.create(NotifikasiApi::class.java)
    private val stokMasukApi: StokMasukApi = retrofit.create(StokMasukApi::class.java)
    private val tutupKasApi: TutupKasApi = retrofit.create(TutupKasApi::class.java)

    val authRepository = AuthRepository(authApi, sessionManager)
    val catalogChanges = CatalogChanges()
    val categoryRepository = CategoryRepository(catalogApi, catalogChanges)
    val productRepository = ProductRepository(catalogApi, catalogChanges)
    val unitRepository = UnitRepository(catalogApi, catalogChanges)
    val stokMasukRepository = StokMasukRepository(stokMasukApi, catalogChanges)
    val transactionRepository = TransactionRepository(transactionApi)
    val reportRepository = ReportRepository(reportApi, catalogChanges)
    val kasirRepository = KasirRepository(kasirApi)
    val notifikasiRepository = NotifikasiRepository(notifikasiApi)
    val homeRepository = HomeRepository(reportApi, tokoApi, tutupKasApi, notifikasiRepository)
    val ringkasanAkunRepository = RingkasanAkunRepository(ringkasanAkunApi, notifikasiRepository)
    val cashierRepository = CashierRepository(cashierApi, transactionApi)
    val tokoRepository = TokoRepository(tokoApi)
    val tutupKasRepository = TutupKasRepository(tutupKasApi)
}
