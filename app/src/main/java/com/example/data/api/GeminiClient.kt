package com.example.data.api

import android.os.Build
import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiClient {

    private const val MODEL_NAME = "gemini-3.5-flash"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL_NAME:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    /**
     * Sends a prompt to the Gemini API and returns the text response.
     * Falls back to high-quality smart simulated local responses if no API key is set
     * or if the API call fails.
     */
    suspend fun generateResponse(prompt: String, currentLanguage: String = "UZ"): String = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext getSimulatedResponse(prompt, currentLanguage)
        }

        try {
            // Build direct JSON following Gemini REST format: {"contents": [{"parts": [{"text": "prompt"}]}]}
            val jsonObject = JSONObject().apply {
                val contents = JSONArray().apply {
                    val contentObj = JSONObject().apply {
                        val parts = JSONArray().apply {
                            val partObj = JSONObject().apply {
                                put("text", prompt)
                            }
                            put(partObj)
                        }
                        put("parts", parts)
                    }
                    put(contentObj)
                }
                put("contents", contents)
                
                // Add a small system instruction to align the responses and keep them short
                val systemInstruction = JSONObject().apply {
                    val parts = JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", "Siz Smart Postal Delivery (Uzbekiston) sun'iy intellekt yordamchisiz. Javoblarni qisqa, professional, kuryerlikka doir va o'quvchi tanlagan tilda ($currentLanguage: O'zbek, Rus, Ingliz) bering.")
                        })
                    }
                    put("parts", parts)
                }
                put("systemInstruction", systemInstruction)
            }

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val requestBody = jsonObject.toString().toRequestBody(mediaType)
            
            val request = Request.Builder()
                .url("$BASE_URL?key=$apiKey")
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val responseBody = response.body?.string() ?: ""
                    val rootJson = JSONObject(responseBody)
                    val candidates = rootJson.getJSONArray("candidates")
                    val firstCandidate = candidates.getJSONObject(0)
                    val content = firstCandidate.getJSONObject("content")
                    val parts = content.getJSONArray("parts")
                    val firstPart = parts.getJSONObject(0)
                    return@withContext firstPart.getString("text")
                } else {
                    val errorMsg = "API Error: ${response.code} ${response.message}"
                    // Fall back to rule-based simulation on HTTP errors
                    return@withContext getSimulatedResponse(prompt, currentLanguage) + " \n*(Simulyatsiya rejimi: API xatosi tufayli)*"
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return@withContext getSimulatedResponse(prompt, currentLanguage) + " \n*(Simulyatsiya rejimi)*"
        }
    }

    /**
     * A rich rule-based response synthesizer that answers logistics-related questions
     */
    private fun getSimulatedResponse(prompt: String, lang: String): String {
        val p = prompt.lowercase()
        return when (lang) {
            "RU" -> {
                when {
                    p.contains("dron") || p.contains("дрон") -> """
                        🤖 **Дрон-Доставка Smart Postal:**
                        У нас есть 4 типа дронов:
                        • **Mini** (до 2 кг, 5 км) - Идеально для документов.
                        • **Standard** (до 5 кг, 15 км) - Для посылок среднего размера.
                        • **Premium** (до 10 кг, 30 км) - Оснащен GPS и усовершенствованным гироскопом.
                        • **Industrial** (до 20 кг, 50 км) - Подходит для крупных грузов.
                        
                        ⚠️ *Правило ограничений:* Дроны не взлетают при ветре более 12 м/с или сильном дожде.
                    """.trimIndent()
                    p.contains("marshrut") || p.contains("маршрут") || p.contains("путь") -> """
                        ⚡ **Оптимизация маршрутов с помощью ИИ:**
                        Наш искусственный интеллект анализирует:
                        1. Погодные условия (ветер, дождь, туман).
                        2. Плотность дорожного трафика (пробки в Ташкенте).
                        3. Энергоэффективность (минимизация выбросов CO2).
                        
                        Система автоматически рассчитывает самый быстрый и экологичный маршрут для доставки курьером или дроном за миллисекунды.
                    """.trimIndent()
                    p.contains("weather") || p.contains("pogoda") || p.contains("погода") -> """
                        ☀️ **Влияние погоды на доставку:**
                        • **Ясно/Солнечно:** Эффективность дронов 100%, стандартные цены.
                        • **Сильный ветер (12+ м/с):** Дроны отключаются, доставка перенаправляется на электромобили/мотоциклы. Скорость доставки снижается на 20%.
                        • **Сильный дождь/Снег:** Наценка на доставку +15% из-за повышенной сложности. ETA увеличивается на 15-25 минут.
                        • **Туман:** Дроны летят с пониженной на 30% скоростью, используя тепловизоры.
                    """.trimIndent()
                    p.contains("narx") || p.contains("цена") || p.contains("стоимость") -> """
                        💳 **Как рассчитывается тариф?**
                        Цена = Базовый тариф + (Расстояние в км * Коэффициент ТС) + Корректировка погоды + Коэффициент пробок.
                        • Мото-курьер: 3000 сум/км
                        • Электромобиль: 4500 сум/км
                        • Mini-Дрон: 6000 сум/км (экологично!)
                        • Грузовик Van: 8000 сум/км
                    """.trimIndent()
                    else -> """
                        Здравствуйте! Я ИИ-помощник Smart Postal. 📦🤖
                        Я могу рассчитать оптимальный маршрут, рассказать о состоянии дронов, предсказать влияние погоды на время доставки или помочь оформить новый заказ. Что вас интересует?
                    """.trimIndent()
                }
            }
            "EN" -> {
                when {
                    p.contains("drone") || p.contains("fly") -> """
                        🤖 **Smart Postal Drone Fleet:**
                        We offer 4 distinct classes:
                        • **Mini** (0-2 kg, 5 km range) - Best for envelope express.
                        • **Standard** (2-5 kg, 15 km range) - Good all-rounder.
                        • **Premium** (5-10 kg, 30 km range) - Windproof up to 10 m/s.
                        • **Industrial** (10-20 kg, 50 km range) - Heavy-duty deliveries.
                        
                        ⚠️ *Safety Lock:* Flights automatically pause during severe storms or wind speed exceeding 12 m/s.
                    """.trimIndent()
                    p.contains("route") || p.contains("algorithm") || p.contains("map") -> """
                        ⚡ **AI-Powered Route Optimizations:**
                        Our algorithmic server correlates:
                        1. Real-time wind vectors & cloud coverage.
                        2. City traffic indexes (Tashkent central bottlenecks).
                        3. Fleet status & battery depletion forecasting.
                        
                        This secures up to 35% faster delivery times and cuts carbon footprints by transitioning to electric freight.
                    """.trimIndent()
                    p.contains("weather") || p.contains("rain") || p.contains("wind") -> """
                        ⛅ **Weather Dispatcher Insights:**
                        • **Clear Sky:** Optimal operations. High solar panel recharge for support warehouses.
                        • **High Winds (>12 m/s):** Red status. No drone liftoff allowed. Auto-rerouted to ground Electric Vehicles.
                        • **Rain / Snow:** Ground vehicles slow by 15%. Direct +15% surge pricing is enabled.
                        • **Thick Fog:** Multi-spectral lidar sensors activated. Drones and vehicles reduce speed for dynamic safety.
                    """.trimIndent()
                    p.contains("price") || p.contains("cost") || p.contains("payment") -> """
                        💵 **Dynamic Pricing Parameters:**
                        Price = Base rate + (Distance in km × Vehicle Base) + Traffic Factor + Weather Adjustment.
                        • Moto Courier: 3,000 UZS/km
                        • Electric Van: 4,500 UZS/km
                        • Mini Drone: 6,000 UZS/km
                        • Industrial Drone: 16,000 UZS/km
                    """.trimIndent()
                    else -> """
                        Hello! I am your Smart Postal AI System Assistant. 🤖📦
                        I can help compute optimal tracks, detail UAV battery levels, estimate rain/wind logistics delay matrices, or assist in checkout. What can I do for you today?
                    """.trimIndent()
                }
            }
            else -> { // Default "UZ" Uzbek
                when {
                    p.contains("dron") || p.contains("uchish") || p.contains("batareya") -> """
                        🤖 **Smart Postal Dron Parki Ma'lumoti:**
                        Tizimda 4 xil dron mavjud:
                        • **Mini Dron** (0-2 kg, 5 km radius) - Tezkor hujjatlar uchun ideal.
                        • **Standart Dron** (2-5 kg, 15 km radius) - O'rtacha yuklar uchun mo'ljallangan.
                        • **Premium Dron** (5-10 kg, 30 km radius) - GPS kuzatuv barcha sensorlar bilan.
                        • **Sanoat Droni** (10-20 kg, 50 km radius) - Kollektiv jo'natmalar uchun juda qulay.
                        
                        ⚠️ *Xavfsizlik qoidasi:* Shamol tezligi 12 m/s dan oshganda dronlar parvozi avtomatik to'xtatilib, quruqlikdagi transportlar yo'naltiriladi!
                    """.trimIndent()
                    p.contains("marshrut") || p.contains("optimal") || p.contains("yo'l") -> """
                        ⚡ **Sun'iy Intellekt Optimal Marshrut Tanlash Algoritm:**
                        Tizim hisoblash jarayonida quyidagi omillarni tekshiradi:
                        1. Ob-havo ko'rsatkichlari (shamol, yomg'ir, harorat).
                        2. Yo'llardagi tirbandliklar va yo'l ta'mirlash zonalari.
                        3. CO2 emissiyasini kamaytirish darajasi.
                        
                        Natija: Mashina yoki dron eng kam yoqilg'i sarflab, maksimal darajada xavfsiz yetkazish yo'lini tanlaydi.
                    """.trimIndent()
                    p.contains("ob-havo") || p.contains("shamol") || p.contains("yomg") || p.contains("qor") || p.contains("tuman") -> """
                        ⛅ **Ob-havoning yetkazib berishga ta'siri:**
                        • **Ochiq havo:** Hech qanday cheklov yo'q. Parvoz samaradorligi 100%.
                        • **Kuchli shamol (>12 m/s):** Dron parvozlari to'xtatiladi. Buyurtma avtomatik ravishda elektro-kuryerga o'tkaziladi.
                        • **Kuchli yomg'ir yoki Qor:** Yetkazib berish vaqti +20% ga oshadi va narxlarga tirbandlik kabi kichik koeffitsient (+15%) qo'shiladi.
                        • **Tuman:** Dronlar tezligi 30% ga sekinlashib, lidar sensorlar yordamida harakatlanadi.
                    """.trimIndent()
                    p.contains("narx") || p.contains("pul") || p.contains("sum") || p.contains("to'lov") -> """
                        💳 **Narx hisoblash formulasi ochiq tushuntirish:**
                        Narx = Boshlang'ich tarif + (Masofa * Transport turi koeffitsienti) + Ob-havo va Tirbandlik ta'siri.
                        • Moto Kuryer: 3000 so'm/km
                        • Yo'lovchi Kar: 4000 so'm/km
                        • Elektr Transport: 4500 so'm/km (Ekologik, CO2 tejaladi!)
                        • Mini Dron: 6000 so'm/km (Eng tezkor daxshatli tezlik!)
                    """.trimIndent()
                    else -> """
                        Assalomu alaykum! Smart Postal intellektual logistika sun'iy intellekt yordamchisiman. 🤖📦
                        Menga buyurtmalar, dronlarni boshqarish qoidalari, kuryerlar monitoringi yoki kutilayotgan ob-havo ta'siri haqida savol berishingiz mumkin. Sizga qanday yordam bera olaman?
                    """.trimIndent()
                }
            }
        }
    }
}
