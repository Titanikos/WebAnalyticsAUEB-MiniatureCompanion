package com.example.miniaturecompanion

import android.net.Uri
import androidx.core.net.toUri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val OK = Color(0xFF1F7A45)
private val WARN = Color(0xFF9A5B00)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { App() }
    }
}

@Composable
fun App() {
    val context = LocalContext.current
    val store = remember { Store(context) }
    val scheme = if (isSystemInDarkTheme())
        darkColorScheme(primary = Color(0xFF86A2F7))
    else
        lightColorScheme(primary = Color(0xFF2B4FB8))

    MaterialTheme(colorScheme = scheme) {
        CompositionLocalProvider(LocalCurrency provides store.currency) {
            // rememberSaveable keeps these across rotation and the system recreating the app
            var tab by rememberSaveable { mutableIntStateOf(0) }
            var openId by rememberSaveable { mutableStateOf<String?>(null) }
            var detailTab by rememberSaveable { mutableIntStateOf(0) }
            val fb = remember { mutableStateMapOf<String, String>() }
            val open = MODELS.find { it.id == openId }

            BackHandler(enabled = open != null) { openId = null }

            Scaffold(
                bottomBar = {
                    if (open == null) NavigationBar {
                        NavigationBarItem(
                            selected = tab == 0, onClick = { tab = 0 },
                            icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                            label = { Text("Models") }
                        )
                        NavigationBarItem(
                            selected = tab == 1, onClick = { tab = 1 },
                            icon = { Icon(Icons.Filled.Favorite, contentDescription = null) },
                            label = { Text("Favourites") }
                        )
                        NavigationBarItem(
                            selected = tab == 2, onClick = { tab = 2 },
                            icon = {
                                if (store.basket.isNotEmpty()) {
                                    BadgedBox(badge = { Badge { Text("${store.basket.size}") } }) {
                                        Icon(Icons.Filled.ShoppingCart, contentDescription = null)
                                    }
                                } else Icon(Icons.Filled.ShoppingCart, contentDescription = null)
                            },
                            label = { Text("Basket") }
                        )
                    }
                }
            ) { pad ->
                Box(Modifier.padding(pad).fillMaxSize()) {
                    when {
                        open != null -> DetailScreen(open, detailTab, { detailTab = it }, store, fb, { openId = null })
                        tab == 0 -> ModelsScreen(store) { openId = it.id; detailTab = 0 }
                        tab == 1 -> FavouritesScreen(store) { openId = it.id; detailTab = 0 }
                        else -> BasketScreen(store)
                    }
                }
            }
        }
    }
}

// ---------- Models, Favourites ----------

@Composable
fun ModelCard(m: Model, store: Store, onOpen: (Model) -> Unit) {
    val fav = m.id in store.favourites
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    Text(m.name, fontWeight = FontWeight.Bold)
                    Text("${m.brand.label}, ${m.game}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(m.spec, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = { store.toggleFavourite(m.id) }) {
                    Icon(
                        if (fav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = if (fav) "Remove from favourites" else "Add to favourites",
                        tint = if (fav) Color(0xFFD64550) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Button(onClick = { onOpen(m) }) { Text("Get recommendations") }
        }
    }
}

@Composable
fun SettingsCard(store: Store) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp)) {
            Text("Where you shop", fontWeight = FontWeight.Bold)
            Text("Country", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (r in Region.entries) {
                    FilterChip(selected = store.region == r, onClick = { store.updateRegion(r) }, label = { Text(r.label) })
                }
            }
            Text("Currency", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (c in Currency.entries) {
                    FilterChip(selected = store.currency == c, onClick = { store.updateCurrency(c) }, label = { Text("${c.symbol} ${c.label}") })
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(checked = store.overseas, onCheckedChange = { store.updateOverseas(it) })
                Spacer(Modifier.width(8.dp))
                Text("Include overseas shops")
            }
        }
    }
}

@Composable
fun ModelsScreen(store: Store, onOpen: (Model) -> Unit) {
    var co by rememberSaveable { mutableStateOf<String?>(null) }
    LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Column {
                Text("Choose a model", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                Text("Start with the model you plan to paint or build.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item { SettingsCard(store) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = co == null, onClick = { co = null }, label = { Text("All companies") })
                FilterChip(selected = co == "GW", onClick = { co = "GW" }, label = { Text("Games Workshop") })
                FilterChip(selected = co == "WL", onClick = { co = "WL" }, label = { Text("Warlord Games") })
            }
        }
        items(MODELS.filter { co == null || it.brand.name == co }, key = { it.id }) { m -> ModelCard(m, store, onOpen) }
        item { Text("Mockup with sample data. Names, prices and availability are illustrative.", style = MaterialTheme.typography.bodySmall) }
    }
}

@Composable
fun FavouritesScreen(store: Store, onOpen: (Model) -> Unit) {
    val favs = MODELS.filter { it.id in store.favourites }
    LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text("Favourites", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold) }
        if (favs.isEmpty()) item {
            InfoCard("Nothing here yet", "Tap the heart on a model in the Models tab to keep it here for quick access.")
        }
        items(favs, key = { it.id }) { m -> ModelCard(m, store, onOpen) }
    }
}

// ---------- Basket ----------

@Composable
fun BasketScreen(store: Store) {
    val rows = store.basket.mapNotNull { PRODUCTS[it]?.let { p -> productKey(p) to p } }.sortedBy { it.second.name }
    val toBuy = rows.filter { it.first !in store.got }
    val overseas = toBuy.count { !Recommender.isLocal(it.second.brand, store.region) }
    LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Column {
                Text("Hobby basket", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                Text("Your shopping checklist. Tick items off as you get them.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (rows.isEmpty()) item {
            InfoCard("Your basket is empty", "Open a model and tap “Add to basket” on the parts, paints and tools you want.")
        } else {
            items(rows, key = { it.first }) { (key, p) ->
                val done = key in store.got
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(start = 6.dp, end = 14.dp, top = 6.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = done, onCheckedChange = { store.toggleGot(key) })
                        Column(Modifier.weight(1f).alpha(if (done) 0.5f else 1f)) {
                            Text(p.name, fontWeight = FontWeight.Bold)
                            Text(p.brand.label, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(money(p.price), fontWeight = FontWeight.Bold)
                            TextButton(onClick = { store.toggleBasket(key) }) { Text("Remove") }
                        }
                    }
                }
            }
            item {
                Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                    Column(Modifier.padding(14.dp)) {
                        Text("Still to buy: ${money(toBuy.sumOf { it.second.price })}", fontWeight = FontWeight.Bold)
                        Text("${store.got.size} of ${rows.size} items ticked off")
                        if (overseas > 0) Text("$overseas item${if (overseas > 1) "s ship" else " ships"} from overseas; shipping is not included.", color = WARN)
                        if (store.got.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(onClick = { store.clearGot() }) { Text("Remove ticked items") }
                        }
                    }
                }
            }
        }
    }
}

// ---------- Model detail ----------

@Composable
fun DetailScreen(
    model: Model, tab: Int, onTab: (Int) -> Unit, store: Store,
    fb: SnapshotStateMap<String, String>, onBack: () -> Unit
) {
    val context = LocalContext.current
    val region = store.region
    val overseas = store.overseas
    val parts = Recommender.rank(model.parts, region, overseas)
    val paints = Recommender.rank(model.paints, region, overseas)
    val tools = Recommender.rank(Recommender.toolsFor(model), region, overseas)
    val brushes = Recommender.rank(BRUSHES, region, overseas)
    val hidden = when (tab) {
        0 -> model.parts.size - parts.size
        1 -> model.paints.count { p -> p.alt != null && !Recommender.visible(p.alt.brand, region, overseas) }
        2 -> (TOOLS.size - tools.size) + (BRUSHES.size - brushes.size)
        else -> 0
    }
    val fav = model.id in store.favourites

    LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(model.name, fontWeight = FontWeight.Bold)
                            Text("Planned look: ${model.scheme}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { store.toggleFavourite(model.id) }) {
                            Icon(
                                if (fav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = if (fav) "Remove from favourites" else "Add to favourites",
                                tint = if (fav) Color(0xFFD64550) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    OutlinedButton(onClick = onBack) { Text("Back to models") }
                }
            }
        }
        item { SettingsCard(store) }
        item {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Parts", "Paints", "Tools and brushes", "Tutorials").forEachIndexed { i, label ->
                    FilterChip(selected = tab == i, onClick = { onTab(i) }, label = { Text(label) })
                }
            }
        }
        when (tab) {
            0 -> {
                if (model.parts.isEmpty()) item {
                    InfoCard("No confident matches yet", "The app found no third-party parts that fit this kit well. Tools and paints may still help.")
                }
                items(parts, key = { productKey(it) }) { p -> ProductCard(p, store, fb) }
            }
            1 -> items(paints, key = { productKey(it) }) { p ->
                ProductCard(p, store, fb) {
                    val a = p.alt
                    if (a != null && Recommender.visible(a.brand, region, overseas)) {
                        val ship = if (Recommender.isLocal(a.brand, region)) "" else " (+${money(SHIPPING)} shipping)"
                        Text(
                            "Value option: ${a.brand.label}, ${a.name} ${money(a.price)}, saves ${money(p.price - a.price)}$ship",
                            Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }
            2 -> {
                item { Text("Tools", fontWeight = FontWeight.Bold) }
                items(tools, key = { "t" + productKey(it) }) { p -> ProductCard(p, store, fb) }
                item { Text("Brushes", fontWeight = FontWeight.Bold) }
                items(brushes, key = { "b" + productKey(it) }) { p -> ProductCard(p, store, fb) }
            }
            else -> {
                items(model.tutorials, key = { it.title }) { t ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp)) {
                            Text(t.title, fontWeight = FontWeight.Bold)
                            Text("Video, about ${t.length}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(10.dp))
                            Button(onClick = {
                                CustomTabsIntent.Builder().build()
                                    .launchUrl(context, "https://www.youtube.com/results?search_query=${Uri.encode(t.query)}".toUri())
                            }) { Text("Find on YouTube") }
                            FeedbackRow("${model.id}-v-${t.title}", fb)
                        }
                    }
                }
                item { Text("In the full app these would be specific videos chosen for this model. Here each button opens a YouTube search.", style = MaterialTheme.typography.bodySmall) }
            }
        }
        if (hidden > 0) item {
            InfoCard("$hidden item${if (hidden > 1) "s are" else " is"} hidden", "Not sold in ${region.label}. Turn on “Include overseas shops” to see ${if (hidden > 1) "them" else "it"}.")
        }
        item { Text("Mockup with sample data. Match scores are computed from made-up inputs to show how the model would explain itself.", style = MaterialTheme.typography.bodySmall) }
    }
}

@Composable
fun InfoCard(title: String, body: String) {
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
        Column(Modifier.padding(14.dp)) {
            Text(title, fontWeight = FontWeight.Bold)
            Text(body)
        }
    }
}

@Composable
fun ProductCard(
    p: Product, store: Store, fb: SnapshotStateMap<String, String>,
    extra: @Composable ColumnScope.() -> Unit = {}
) {
    val key = productKey(p)
    val score = Recommender.match(p)
    val color = if (score >= 70) OK else WARN
    val inBasket = key in store.basket
    Card(Modifier.fillMaxWidth().alpha(if (fb[key] == "down") 0.45f else 1f)) {
        Column(Modifier.padding(14.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(p.name, Modifier.weight(1f), fontWeight = FontWeight.Bold)
                Text(money(p.price), fontWeight = FontWeight.Bold)
            }
            Text(p.brand.label, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(Recommender.label(score), color = color, fontWeight = FontWeight.Bold)
                Text("$score% match", color = color)
            }
            Box(
                Modifier.padding(vertical = 6.dp).fillMaxWidth().height(5.dp).clip(RoundedCornerShape(5.dp))
                    .background(MaterialTheme.colorScheme.outlineVariant)
            ) {
                Box(Modifier.fillMaxWidth(score / 100f).fillMaxHeight().background(color))
            }
            Text(p.reason)
            extra()
            if (p.warning != null) Text(p.warning, Modifier.padding(top = 8.dp), color = WARN)
            if (!Recommender.isLocal(p.brand, store.region))
                Text("Ships from overseas, about +${money(SHIPPING)}", Modifier.padding(top = 8.dp), color = WARN, fontWeight = FontWeight.Bold)
            Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (inBasket) OutlinedButton(onClick = { store.toggleBasket(key) }) { Text("In basket, remove") }
                else Button(onClick = { store.toggleBasket(key) }) { Text("Add to basket") }
            }
            FeedbackRow(key, fb)
        }
    }
}

@Composable
fun FeedbackRow(key: String, fb: SnapshotStateMap<String, String>) {
    Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Useful?")
        FeedbackButton("Yes", fb[key] == "up") { if (fb[key] == "up") fb.remove(key) else fb[key] = "up" }
        FeedbackButton("Not for me", fb[key] == "down") { if (fb[key] == "down") fb.remove(key) else fb[key] = "down" }
    }
}

@Composable
fun FeedbackButton(label: String, selected: Boolean, onClick: () -> Unit) {
    if (selected) Button(onClick = onClick) { Text(label) }
    else OutlinedButton(onClick = onClick) { Text(label) }
}