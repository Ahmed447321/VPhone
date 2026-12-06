package com.example.vphone

import android.content.Context
import android.net.Uri

/** واجهة المحرك. لتفعيل التشغيل الحقيقي اكتب صنفاً ينفذها فوق محرك عزل مفتوح المصدر (مثل BlackBox) */
interface Engine {
    fun ready(): Boolean
    fun install(ctx: Context, phoneId: Int, apk: Uri): String
    fun apps(phoneId: Int): List<String>
    fun launch(ctx: Context, phoneId: Int, pkg: String): String
}

/** نسخة مؤقتة: تحفظ القوائم فقط ولا تشغّل شيئاً حتى تُربط بمحرك حقيقي */
class StubEngine : Engine {
    override fun ready() = false
    override fun install(ctx: Context, phoneId: Int, apk: Uri) = "المحرك غير مفعّل بعد. راجع README"
    override fun apps(phoneId: Int) = emptyList<String>()
    override fun launch(ctx: Context, phoneId: Int, pkg: String) = "المحرك غير مفعّل بعد"
}
