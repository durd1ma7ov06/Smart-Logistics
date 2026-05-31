package com.example.ui.helpers

object Translations {
    private val dictionary = mapOf(
        "app_title" to mapOf(
            "UZ" to "Smart Postal Delivery System",
            "RU" to "Smart Postal Delivery System",
            "EN" to "Smart Postal Delivery System"
        ),
        "app_subtitle" to mapOf(
            "UZ" to "Intellektual kuryer va dron logistika boshqaruvi",
            "RU" to "Интеллектуальное управление курьерами и дронами",
            "EN" to "Autonomous Courier & Drone Logistics Console"
        ),
        "dashboard" to mapOf("UZ" to "Boshqaruv", "RU" to "Панель", "EN" to "Dashboard"),
        "dispatch" to mapOf("UZ" to "Yuborish", "RU" to "Отправка", "EN" to "Dispatch"),
        "tracking" to mapOf("UZ" to "Kuzatuv", "RU" to "Трекинг", "EN" to "Tracking"),
        "drones" to mapOf("UZ" to "Dronlar", "RU" to "Дроны", "EN" to "Drone Fleet"),
        "ai_chat" to mapOf("UZ" to "AI Maslahatchi", "RU" to "ИИ-Помощник", "EN" to "AI Advisor"),
        "admin" to mapOf("UZ" to "Operator", "RU" to "Админ", "EN" to "Admin Pane"),
        "sandbox" to mapOf("UZ" to "Raqamli Imzo", "RU" to "Песочница", "EN" to "Sandbox UI"),
        
        // --- Dashboard / KPI ---
        "total_earnings" to mapOf("UZ" to "Jami Tushum", "RU" to "Общая выручка", "EN" to "Total Revenue"),
        "active_drones" to mapOf("UZ" to "Faol Dronlar", "RU" to "Активные дроны", "EN" to "Active UAVs"),
        "active_couriers" to mapOf("UZ" to "Faol Kuryerlar", "RU" to "Активные курьеры", "EN" to "Active Couriers"),
        "pending_parcels" to mapOf("UZ" to "Kutilayotgan", "RU" to "В очереди", "EN" to "Pending Parcels"),
        "co2_savings" to mapOf("UZ" to "Tejalgan CO2", "RU" to "Сэкономленный CO2", "EN" to "CO2 Abated"),
        "daily_volume" to mapOf("UZ" to "Kunlik Jo'natmalar Statistikasi (Jo'natma soni)", "RU" to "Статистика посылок по дням", "EN" to "Daily Shipments Velocity"),
        "success_rate" to mapOf("UZ" to "Muvaffaqiyat ko'rsatkichi", "RU" to "Успешность доставки", "EN" to "Delivery Success SLA"),
        "system_status" to mapOf("UZ" to "Tizim Holati", "RU" to "Статус системы", "EN" to "Infrastructure Pulse"),
        "operational" to mapOf("UZ" to "Sog'lom", "RU" to "Активен", "EN" to "All Systems nominal"),

        // --- Dispatch / Order form ---
        "dispatch_header" to mapOf("UZ" to "Yangi Aqlli Jo'natma Yarating", "RU" to "Оформить посылку", "EN" to "Initialize Smart Dispatch"),
        "sender_address" to mapOf("UZ" to "Jo'natuvchi manzili", "RU" to "Адрес отправителя", "EN" to "Sender Address"),
        "receiver_address" to mapOf("UZ" to "Qabul qiluvchi manzili", "RU" to "Адрес получателя", "EN" to "Receiver Location"),
        "parcel_type" to mapOf("UZ" to "Jo'natma turi", "RU" to "Тип посылки", "EN" to "Classification"),
        "weight_kg" to mapOf("UZ" to "Og'irligi (kg)", "RU" to "Вес (кг)", "EN" to "Gross Weight (kg)"),
        "priority" to mapOf("UZ" to "Muhimlik darajasi", "RU" to "Приоритет доставки", "EN" to "Priority Ticket"),
        "insurance" to mapOf("UZ" to "Yukni sug'urtalash (+5,000 UZS)", "RU" to "Страхование груза (+5,000 UZS)", "EN" to "Apply Freight Insurance (+5,000 UZS)"),
        "select_transport" to mapOf("UZ" to "Yetkazib berish transportini tanlang", "RU" to "Выберите способ доставки", "EN" to "Select Dynamic Transport Engine"),
        "price_calculator" to mapOf("UZ" to "Narx va ETA Kalkulyatori", "RU" to "Калькулятор стоимости и времени", "EN" to "Price & Fleet ETA Estimator"),
        "distance" to mapOf("UZ" to "Masofa (taxminan)", "RU" to "Расстояние", "EN" to "Total Distance"),
        "final_price" to mapOf("UZ" to "Yakuniy hisob-kitob (so'm)", "RU" to "Итоговая стоимость", "EN" to "Calculated Billing (UZS)"),
        "payment_method" to mapOf("UZ" to "To'lov tizimini tanlang", "RU" to "Выберите платежный шлюз", "EN" to "Select Settlement Gateway"),
        "pay_and_dispatch" to mapOf("UZ" to "To'lash va Jo'natish", "RU" to "Оплатить и Отправить", "EN" to "Authorize & Dispatch Cargo"),

        // --- Tracking ---
        "live_telemetry" to mapOf("UZ" to "Jonli GIS Telemetriya Kuzatuv Xaritasi", "RU" to "Телеметрия отслеживания ГИС", "EN" to "Real-time Autonomous Fleet Tracking"),
        "drone_battery" to mapOf("UZ" to "Dron quvvati", "RU" to "Заряд БПЛА", "EN" to "Battery Power"),
        "status" to mapOf("UZ" to "Holat", "RU" to "Статус", "EN" to "Status"),
        "eta" to mapOf("UZ" to "Yetib borish", "RU" to "Оставшееся время", "EN" to "ETA Window"),
        "telemetry_logs" to mapOf("UZ" to "Xavfsiz parvoz jurnali va hodisalar", "RU" to "Журнал транзита и телеметрии", "EN" to "Autonomous Registry Event Log"),

        // --- Weather ---
        "weather_center" to mapOf("UZ" to "Smart Ob-havo Markazi", "RU" to "Метео-Центр ИИ", "EN" to "Dynamic Weather & Air Matrix"),
        "temp" to mapOf("UZ" to "Harorat", "RU" to "Температура", "EN" to "Harorat / Air Temp"),
        "wind_speed" to mapOf("UZ" to "Shamol tezligi", "RU" to "Скорость ветра", "EN" to "Wind Speed"),
        "fog" to mapOf("UZ" to "Tumanli havo", "RU" to "Туманные помехи", "EN" to "Thick Fog Indicator"),
        "rain" to mapOf("UZ" to "Yomg'ir intensivligi", "RU" to "Уровень осадков", "EN" to "Rain Precipitation %"),

        // --- Custom Drones UI ---
        "drone_fleet_status" to mapOf("UZ" to "Avtonom Dronlar Boshqaruvi", "RU" to "Мониторинг автопарка дронов", "EN" to "UAV Air traffic Controller"),
        "add_drone" to mapOf("UZ" to "Yangi Dron qo'shish", "RU" to "Добавить новый дрон", "EN" to "Register New UAV Unit"),
        "drone_rules" to mapOf("UZ" to "Dron parvoz xavfsizligi qoidalari", "RU" to "Регламент безопасности полетов БПЛА", "EN" to "Civil Drone Safety Regulations"),

        // --- Sandbox integrations ---
        "innovative_sandbox" to mapOf("UZ" to "Innovatsion Integratsiyalar va Qo'shimchalar", "RU" to "Инновационные интеграции", "EN" to "Developer Sandbox Sandbox Suite"),
        "face_verification" to mapOf("UZ" to "Parvoz oldidan Face ID tekshiruvi (AI)", "RU" to "Верификация лица пилота (ИИ)", "EN" to "UAV Pilot Face Recognition"),
        "barcode_scanner" to mapOf("UZ" to "Posilkani QR va Skanerlash moduli", "RU" to "Генератор QR-кода посылки", "EN" to "Dynamic Package barcode-QR Unit"),
        "digital_signature" to mapOf("UZ" to "Paketni qabul qilish elektron imzosi", "RU" to "Электронная подпись получения", "EN" to "In-hand Digital Receipt Signature"),
        "clear_signature" to mapOf("UZ" to "Tozalash", "RU" to "Очистить", "EN" to "Reset Pad"),

        // --- Admin panel ---
        "user_mgmt" to mapOf("UZ" to "Mijozlarni Bloklash/Boshqarish", "RU" to "Управление клиентами", "EN" to "Fraud & User Management"),
        "active_order_queue" to mapOf("UZ" to "Barcha buyurtmalar va dispatcher nazorati", "RU" to "Очередь активных заказов", "EN" to "Global Dispatch & Routing Control"),
        "block" to mapOf("UZ" to "Bloklash", "RU" to "Блок", "EN" to "Suspend Client"),
        "unblock" to mapOf("UZ" to "Faollash", "RU" to "Разблок", "EN" to "Authorize Client")
    )

    fun get(key: String, lang: String): String {
        return dictionary[key]?.get(lang) ?: key
    }
}
