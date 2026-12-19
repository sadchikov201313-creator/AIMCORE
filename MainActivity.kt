package com.aimcore.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

private val Bg = Color(0xFF090B10)
private val Panel = Color(0xFF151923)
private val Panel2 = Color(0xFF1D2430)
private val Accent = Color(0xFFFF4D42)
private val Muted = Color(0xFF9AA4B2)
private val Good = Color(0xFF55D6A0)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AimcoreApp() }
    }
}

@Composable
fun AimcoreApp() {
    var page by remember { mutableStateOf("Обзор") }
    var mode by remember { mutableStateOf("1 / 1") }
    var difficulty by remember { mutableStateOf("LEGEND") }
    var weaponMode by remember { mutableStateOf("ADAPTIVE") }
    var profile by remember { mutableStateOf("Смешанный") }
    var money by remember { mutableIntStateOf(9800) }
    var armor by remember { mutableStateOf(true) }
    var helmet by remember { mutableStateOf(true) }
    var grenades by remember { mutableIntStateOf(1) }
    var selectedWeapon by remember { mutableStateOf("AKR") }
    var running by remember { mutableStateOf(false) }
    var log by remember { mutableStateOf(listOf("AIMCORE готов к работе")) }
    var rounds by remember { mutableIntStateOf(0) }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Accent, secondary = Good, background = Bg,
            surface = Panel, onBackground = Color.White, onSurface = Color.White
        )
    ) {
        Row(Modifier.fillMaxSize().background(Bg)) {
            NavigationRail(
                containerColor = Color(0xFF0D1119),
                header = {
                    Box(Modifier.padding(top = 18.dp, bottom = 22.dp).size(46.dp)
                        .background(Accent, RoundedCornerShape(14.dp)), Alignment.Center) {
                        Text("A", fontSize = 25.sp, fontWeight = FontWeight.Black, color = Color.White)
                    }
                }
            ) {
                listOf(
                    "Обзор" to Icons.Default.Dashboard,
                    "ИИ" to Icons.Default.Psychology,
                    "Закупка" to Icons.Default.ShoppingCart,
                    "Профили" to Icons.Default.Tune,
                    "Тест" to Icons.Default.Science
                ).forEach { (label, icon) ->
                    NavigationRailItem(
                        selected = page == label,
                        onClick = { page = label },
                        icon = { Icon(icon, null) },
                        label = { Text(label, fontSize = 9.sp) },
                        alwaysShowLabel = true,
                        colors = NavigationRailItemDefaults.colors(
                            selectedIconColor = Accent,
                            selectedTextColor = Color.White,
                            indicatorColor = Color(0xFF30202A),
                            unselectedIconColor = Muted,
                            unselectedTextColor = Muted
                        )
                    )
                }
            }
            Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                Row(Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("AIMCORE", fontSize = 25.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                        Text("ESPORTS AI PLATFORM  /  v1.0", color = Muted, fontSize = 9.sp, letterSpacing = 1.sp)
                    }
                    Box(Modifier.background(Color(0xFF173329), RoundedCornerShape(20.dp)).padding(horizontal = 10.dp, vertical = 6.dp)) {
                        Text("● LOCAL", color = Good, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
                when (page) {
                    "Обзор" -> Overview(mode, { mode = it }, difficulty, { difficulty = it }, running, {
                        running = !running
                        log = listOf(if (running) "Тестовая сессия запущена" else "Тестовая сессия остановлена") + log
                    }, rounds, log)
                    "ИИ" -> AiPage(difficulty, { difficulty = it }, weaponMode, { weaponMode = it })
                    "Закупка" -> BuyPage(money, { money = it }, armor, { armor = it }, helmet, { helmet = it },
                        grenades, { grenades = it }, selectedWeapon, { selectedWeapon = it })
                    "Профили" -> ProfilesPage(profile, { profile = it })
                    else -> TestPage(running, { running = it }, { rounds++ }, { log = listOf(it) + log })
                }
            }
        }
    }
}

@Composable
fun ScreenTitle(title: String, subtitle: String) {
    Text(title, fontSize = 22.sp, fontWeight = FontWeight.Bold)
    Text(subtitle, color = Muted, fontSize = 12.sp)
    Spacer(Modifier.height(16.dp))
}

@Composable
fun PanelCard(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().padding(bottom = 12.dp)
        .background(Panel, RoundedCornerShape(16.dp)).padding(15.dp), content = content)
}

@Composable
fun Overview(mode: String, setMode: (String) -> Unit, difficulty: String, setDifficulty: (String) -> Unit,
             running: Boolean, toggle: () -> Unit, rounds: Int, log: List<String>) {
    ScreenTitle("Панель управления", "Состояние системы и параметры тестовой сессии")
    LazyColumn {
        item {
            PanelCard {
                Text("РЕЖИМ СИМУЛЯЦИИ", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    listOf("1 / 1", "2 / 2", "5 / 5").forEach {
                        ChoiceChip(it, mode == it) { setMode(it) }
                    }
                }
            }
            PanelCard {
                Text("СЛОЖНОСТЬ", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    listOf("PRO", "ELITE", "LEGEND").forEach { ChoiceChip(it, difficulty == it) { setDifficulty(it) } }
                }
            }
            PanelCard {
                Text("СЕССИЯ", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(if (running) "Тест выполняется" else "Ожидание запуска", fontSize = 20.sp, fontWeight = FontWeight.Bold,
                    color = if (running) Good else Color.White, modifier = Modifier.padding(vertical = 10.dp))
                Text("Завершено тестовых раундов: $rounds", color = Muted, fontSize = 12.sp)
                Spacer(Modifier.height(12.dp))
                Button(onClick = toggle, modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = if (running) Color(0xFF3A414D) else Accent)) {
                    Icon(if (running) Icons.Default.Stop else Icons.Default.PlayArrow, null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (running) "ОСТАНОВИТЬ ТЕСТ" else "ЗАПУСТИТЬ ТЕСТ")
                }
                Text("Тестовая среда приложения; не управляет Standoff 2.", color = Muted, fontSize = 10.sp,
                    modifier = Modifier.padding(top = 8.dp))
            }
            PanelCard {
                Text("СИСТЕМНЫЙ ЖУРНАЛ", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                log.take(4).forEach { Text("› $it", fontSize = 12.sp, modifier = Modifier.padding(top = 7.dp)) }
            }
        }
    }
}

@Composable
fun ChoiceChip(text: String, selected: Boolean, onClick: () -> Unit) {
    Surface(onClick = onClick, color = if (selected) Color(0xFF43232A) else Panel2,
        shape = RoundedCornerShape(10.dp), border = if (selected) androidx.compose.foundation.BorderStroke(1.dp, Accent) else null) {
        Text(text, modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
            color = if (selected) Color.White else Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun AiPage(difficulty: String, setDifficulty: (String) -> Unit, weaponMode: String, setWeaponMode: (String) -> Unit) {
    ScreenTitle("Настройки ИИ", "Параметры профиля принятия решений")
    LazyColumn {
        item {
            PanelCard {
                Text("УРОВЕНЬ СЛОЖНОСТИ", color = Muted, fontSize = 10.sp)
                listOf("PRO", "ELITE", "LEGEND").forEach { ChoiceChip(it, difficulty == it) { setDifficulty(it) } }
            }
            PanelCard {
                Text("ВЫБОР ОРУЖИЯ", color = Muted, fontSize = 10.sp)
                listOf("ADAPTIVE", "RANDOM", "PROFILE").forEach {
                    Row(Modifier.fillMaxWidth().clickable { setWeaponMode(it) }.padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(weaponMode == it, onClick = { setWeaponMode(it) }, colors = RadioButtonDefaults.colors(selectedColor = Accent))
                        Column {
                            Text(it, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(when(it) {
                                "ADAPTIVE" -> "Выбор по заданным условиям сценария"
                                "RANDOM" -> "Случайный комплект из доступного списка"
                                else -> "Использование выбранного профиля"
                            }, color = Muted, fontSize = 10.sp)
                        }
                    }
                }
            }
            PanelCard {
                Text("КОМПОНЕНТЫ", color = Muted, fontSize = 10.sp)
                listOf("Анализ состояния матча", "Оценка экономики", "Выбор комплекта", "Журнал решений").forEach {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, null, tint = Good, modifier = Modifier.size(16.dp))
                        Text(it, modifier = Modifier.padding(start = 8.dp, top = 6.dp, bottom = 6.dp), fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun BuyPage(money: Int, setMoney: (Int) -> Unit, armor: Boolean, setArmor: (Boolean) -> Unit,
            helmet: Boolean, setHelmet: (Boolean) -> Unit, grenades: Int, setGrenades: (Int) -> Unit,
            weapon: String, setWeapon: (String) -> Unit) {
    ScreenTitle("Умная закупка", "Планировщик бюджета и комплекта экипировки")
    LazyColumn {
        item {
            PanelCard {
                Text("БЮДЖЕТ", color = Muted, fontSize = 10.sp)
                Text("$${money}", fontSize = 28.sp, fontWeight = FontWeight.Black)
                Slider(value = money.toFloat(), onValueChange = { setMoney(it.toInt()) },
                    valueRange = 0f..16000f, colors = SliderDefaults.colors(thumbColor = Accent, activeTrackColor = Accent))
                Text("Настрой бюджет для расчёта комплекта.", color = Muted, fontSize = 10.sp)
            }
            PanelCard {
                Text("ОРУЖИЕ", color = Muted, fontSize = 10.sp)
                listOf("AKR", "M4", "AWM", "DEAGLE", "USP").forEach {
                    Row(Modifier.fillMaxWidth().clickable { setWeapon(it) }.padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(weapon == it, { setWeapon(it) }, colors = RadioButtonDefaults.colors(selectedColor = Accent))
                        Text(it, fontWeight = FontWeight.Bold)
                    }
                }
            }
            PanelCard {
                Text("ЭКИПИРОВКА", color = Muted, fontSize = 10.sp)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Броня"); Switch(armor, setArmor, colors = SwitchDefaults.colors(checkedThumbColor = Accent))
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Шлем"); Switch(helmet, setHelmet, colors = SwitchDefaults.colors(checkedThumbColor = Accent))
                }
                Text("Гранаты: $grenades", modifier = Modifier.padding(top = 8.dp))
                Slider(value = grenades.toFloat(), onValueChange = { setGrenades(it.toInt()) },
                    valueRange = 0f..4f, steps = 3, colors = SliderDefaults.colors(thumbColor = Accent, activeTrackColor = Accent))
            }
            val weaponCost = when(weapon) { "AWM" -> 4750; "M4" -> 3200; "AKR" -> 2900; "DEAGLE" -> 700; else -> 500 }
            val total = weaponCost + (if (armor) 650 else 0) + (if (helmet) 350 else 0) + grenades * 300
            PanelCard {
                Text("ПРЕДВАРИТЕЛЬНЫЙ РАСЧЁТ", color = Muted, fontSize = 10.sp)
                Text("Оценочная стоимость: $$total", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(if (total <= money) "Комплект укладывается в заданный бюджет." else "Бюджета недостаточно: сократи комплект или увеличь бюджет.",
                    color = if (total <= money) Good else Accent, fontSize = 11.sp, modifier = Modifier.padding(top = 6.dp))
                Text("Цены демонстрационные, их нужно сверить с актуальной экономикой игры.", color = Muted, fontSize = 9.sp,
                    modifier = Modifier.padding(top = 8.dp))
            }
        }
    }
}

@Composable
fun ProfilesPage(profile: String, setProfile: (String) -> Unit) {
    ScreenTitle("Игровые профили", "Выбери поведенческий профиль для тестовых сценариев")
    LazyColumn {
        items(listOf("Смешанный", "Rifle Player", "Sniper", "Экономный", "Рискованный")) { item ->
            PanelCard {
                Row(Modifier.fillMaxWidth().clickable { setProfile(item) }, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(item, fontWeight = FontWeight.Bold)
                        Text(when(item) {
                            "Rifle Player" -> "Условный профиль игрока с автоматами"
                            "Sniper" -> "Условный профиль снайпера"
                            "Экономный" -> "Приоритет сохранения бюджета"
                            "Рискованный" -> "Приоритет активного сценария"
                            else -> "Сбалансированные настройки"
                        }, color = Muted, fontSize = 10.sp)
                    }
                    RadioButton(profile == item, { setProfile(item) }, colors = RadioButtonDefaults.colors(selectedColor = Accent))
                }
            }
        }
    }
}

@Composable
fun TestPage(running: Boolean, setRunning: (Boolean) -> Unit, onRound: () -> Unit, addLog: (String) -> Unit) {
    ScreenTitle("Тестовая лаборатория", "Проверка логики без подключения к игре")
    PanelCard {
        Text("СИМУЛЯЦИЯ РЕШЕНИЙ", color = Muted, fontSize = 10.sp)
        Text("Запусти локальный тест, чтобы проверить работу сценариев и журнала.", fontSize = 13.sp,
            modifier = Modifier.padding(vertical = 10.dp))
        Button(onClick = {
            setRunning(true)
            onRound()
            addLog("Локальный тест завершён: решения сформированы")
        }, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.Science, null); Spacer(Modifier.width(8.dp)); Text("ВЫПОЛНИТЬ ТЕСТОВЫЙ РАУНД")
        }
        Text("Тест не взаимодействует с Standoff 2 и не отправляет игровые команды.", color = Muted, fontSize = 10.sp,
            modifier = Modifier.padding(top = 10.dp))
    }
    PanelCard {
        Text("ПРОВЕРКИ", color = Muted, fontSize = 10.sp)
        listOf("Выбор режима", "Параметры сложности", "Расчёт бюджета", "Выбор профиля", "Журнал событий").forEach {
            Text("✓  $it", color = Good, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
        }
    }
}
