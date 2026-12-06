package com.example.vphone

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.*

class MainActivity : Activity() {
    private val engine: Engine = StubEngine()
    private val max = 48
    private var pending = -1
    private lateinit var adapter: ArrayAdapter<String>
    private val prefs by lazy { getSharedPreferences("phones", MODE_PRIVATE) }
    private val names = mutableListOf<String>()

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        for (i in 0 until prefs.getInt("n", 1)) names.add(prefs.getString("p$i", "هاتف ${i + 1}")!!)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(32, 80, 32, 32) }
        root.addView(TextView(this).apply { text = "هواتفي الافتراضية"; textSize = 24f })
        root.addView(Button(this).apply { text = "إضافة هاتف"; setOnClickListener { addPhone() } })
        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, names)
        root.addView(ListView(this).apply {
            adapter = this@MainActivity.adapter
            setOnItemClickListener { _, _, i, _ -> menu(i) }
        })
        setContentView(root)
        if (!engine.ready()) toast("وضع الواجهة فقط: المحرك غير مفعّل")
    }

    private fun save() {
        prefs.edit().clear().putInt("n", names.size).apply { names.forEachIndexed { i, s -> putString("p$i", s) } }.apply()
        adapter.notifyDataSetChanged()
    }

    private fun addPhone() {
        if (names.size >= max) return toast("الحد الأقصى $max هاتفاً")
        names.add("هاتف ${names.size + 1}"); save()
    }

    private fun menu(i: Int) {
        AlertDialog.Builder(this).setTitle(names[i])
            .setItems(arrayOf("تثبيت APK", "تشغيل تطبيق", "حذف الهاتف")) { _, w ->
                when (w) {
                    0 -> { pending = i; startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).apply { type = "*/*"; addCategory(Intent.CATEGORY_OPENABLE) }, 1) }
                    1 -> pick(i)
                    2 -> { names.removeAt(i); if (names.isEmpty()) names.add("هاتف 1"); save() }
                }
            }.show()
    }

    private fun pick(i: Int) {
        val apps = engine.apps(i)
        if (apps.isEmpty()) return toast("لا توجد تطبيقات مثبّتة في هذا الهاتف")
        AlertDialog.Builder(this).setItems(apps.toTypedArray()) { _, w -> toast(engine.launch(this, i, apps[w])) }.show()
    }

    override fun onActivityResult(req: Int, res: Int, data: Intent?) {
        val uri = data?.data
        if (req == 1 && res == RESULT_OK && uri != null && pending >= 0) toast(engine.install(this, pending, uri))
    }

    private fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_LONG).show()
}
