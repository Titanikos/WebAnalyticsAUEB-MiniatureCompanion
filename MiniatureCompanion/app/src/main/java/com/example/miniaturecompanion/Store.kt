package com.example.minicompanion

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Sample exchange rates from euros. A real app would fetch live rates. */
enum class Currency(val symbol: String, val label: String, val perEuro: Double) {
    EUR("€", "Euro", 1.0),
    USD("$", "US dollar", 1.08),
    GBP("£", "Pound", 0.85)
}

val LocalCurrency = compositionLocalOf { Currency.EUR }

/** Prices in the data are in euros; this shows them in the chosen currency. */
@Composable
fun money(eur: Double): String {
    val c = LocalCurrency.current
    return c.symbol + "%.2f".format(eur * c.perEuro)
}

fun productKey(p: Product) = p.brand.name + "|" + p.name

/** Every product by key, so the basket can store just keys. */
val PRODUCTS: Map<String, Product> by lazy {
    val all = MODELS.flatMap { it.parts + it.paints + it.primers } + TOOLS + BRUSHES
    all.associateBy { productKey(it) }
}

/** Settings, favourites and basket, saved on the device so they survive closing the app. */
class Store(context: Context) {
    private val sp = context.getSharedPreferences("mini_companion", Context.MODE_PRIVATE)

    var region by mutableStateOf(
        runCatching { Region.valueOf(sp.getString("region", "GR")!!) }.getOrDefault(Region.GR)
    )
        private set
    var currency by mutableStateOf(
        runCatching { Currency.valueOf(sp.getString("currency", "EUR")!!) }.getOrDefault(Currency.EUR)
    )
        private set
    var overseas by mutableStateOf(sp.getBoolean("overseas", false))
        private set
    var favourites by mutableStateOf(sp.getStringSet("favs", emptySet())!!.toSet())
        private set
    var basket by mutableStateOf(sp.getStringSet("basket", emptySet())!!.toSet())
        private set
    var got by mutableStateOf(sp.getStringSet("got", emptySet())!!.toSet())
        private set

    var theme by mutableStateOf(sp.getInt("theme", 0)) // 0 system, 1 light, 2 dark
        private set
    var introDone by mutableStateOf(sp.getBoolean("intro", false))
        private set

    fun updateTheme(t: Int) { theme = t; sp.edit().putInt("theme", t).apply() }
    fun finishIntro() { introDone = true; sp.edit().putBoolean("intro", true).apply() }
    fun replayIntro() { introDone = false; sp.edit().putBoolean("intro", false).apply() }

    fun updateRegion(r: Region) { region = r; sp.edit().putString("region", r.name).apply() }
    fun updateCurrency(c: Currency) { currency = c; sp.edit().putString("currency", c.name).apply() }
    fun updateOverseas(v: Boolean) { overseas = v; sp.edit().putBoolean("overseas", v).apply() }

    fun toggleFavourite(id: String) {
        favourites = if (id in favourites) favourites - id else favourites + id
        sp.edit().putStringSet("favs", favourites).apply()
    }

    fun toggleBasket(key: String) {
        basket = if (key in basket) basket - key else basket + key
        got = got.intersect(basket)
        sp.edit().putStringSet("basket", basket).putStringSet("got", got).apply()
    }

    fun toggleGot(key: String) {
        got = if (key in got) got - key else got + key
        sp.edit().putStringSet("got", got).apply()
    }

    fun clearGot() {
        basket = basket - got
        got = emptySet()
        sp.edit().putStringSet("basket", basket).putStringSet("got", got).apply()
    }
}