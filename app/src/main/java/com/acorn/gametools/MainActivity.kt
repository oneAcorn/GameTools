package com.acorn.gametools

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { GuideApp() }
    }
}

private val lightPalette = lightColorScheme(
    primary = Color(0xFF166345), onPrimary = Color.White,
    primaryContainer = Color(0xFFDDF3DC), onPrimaryContainer = Color(0xFF13472E),
    background = Color(0xFFF4F5EF), surface = Color(0xFFFEFFF9),
    onBackground = Color(0xFF18261E), onSurface = Color(0xFF18261E),
    onSurfaceVariant = Color(0xFF47584D), outlineVariant = Color(0xFFC9D2C7)
)
private val darkPalette = darkColorScheme(
    primary = Color(0xFF9EDAB5), onPrimary = Color(0xFF103823),
    primaryContainer = Color(0xFF244932), onPrimaryContainer = Color(0xFFC8EFCE),
    background = Color(0xFF101812), surface = Color(0xFF19231C),
    onBackground = Color(0xFFE7EFE6), onSurface = Color(0xFFE7EFE6),
    onSurfaceVariant = Color(0xFFB8C8BA), outlineVariant = Color(0xFF415044)
)

@Composable
internal fun GuideApp() {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) darkPalette else lightPalette) {
        var dimensionName by rememberSaveable { mutableStateOf<String?>(null) }
        var symptomName by rememberSaveable { mutableStateOf<String?>(null) }
        val dimension = guide.find { it.title == dimensionName }
        val symptom = dimension?.symptoms?.find { it.title == symptomName }
        val pageState = rememberSaveableStateHolder()
        val page = when {
            symptom != null -> "trial/${dimension.title}/${symptom.title}"
            dimension != null -> "symptoms/${dimension.title}"
            else -> "home"
        }
        val back = {
            pageState.removeState(page)
            if (symptom != null) symptomName = null else dimensionName = null
        }
        BackHandler(enabled = dimension != null, onBack = back)
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(Modifier.safeDrawingPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    Modifier.widthIn(max = 720.dp).fillMaxWidth().heightIn(min = 56.dp)
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (dimension == null) {
                        Text("THE CREW 2", fontWeight = FontWeight.Black, letterSpacing = 1.sp,
                            color = MaterialTheme.colorScheme.primary)
                    } else {
                        TextButton(onClick = back) {
                            Text(if (symptom == null) "‹  返回维度" else "‹  返回症状")
                        }
                    }
                    Text(
                        when { symptom != null -> "3 / 3   调校建议"; dimension != null -> "2 / 3   选择症状"; else -> "1 / 3   选择维度" },
                        style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                pageState.SaveableStateProvider(page) {
                    Column(
                        Modifier.widthIn(max = 720.dp).fillMaxWidth().verticalScroll(rememberScrollState())
                            .padding(start = 16.dp, end = 16.dp, bottom = 32.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        when {
                            symptom != null -> AdviceScreen(dimension, symptom)
                            dimension != null -> {
                                Banner(dimension.title, "哪种情况最像你开车时遇到的？")
                                dimension.symptoms.forEach { item ->
                                    Surface(onClick = { symptomName = item.title }, shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                                        Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Text(item.title, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                                            Arrow()
                                        }
                                    }
                                }
                            }
                            else -> HomeScreen { dimensionName = it.title }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(select: (Dimension) -> Unit) {
    Banner("公路竞速调校", "在游戏的 Pro Settings 里微调车辆。先选出你最想改善的一项。")
    SectionTitle("想改善哪个维度？")
    BoxWithConstraints {
        val columns = if (maxWidth >= 320.dp && LocalDensity.current.fontScale <= 1.35f) 2 else 1
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            guide.chunked(columns).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { item ->
                        Surface(
                            onClick = { select(item) }, modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                DimensionMark(guide.indexOf(item))
                                Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(item.hint, style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Banner(title: String, subtitle: String) {
    Column(
        Modifier.fillMaxWidth().background(Color(0xFF173D30), RoundedCornerShape(20.dp)).padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineMedium,
            color = Color.White, fontWeight = FontWeight.Bold)
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Color(0xFFD3E7D7))
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(title, Modifier.padding(top = 6.dp).semantics { heading() },
        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
}

@Composable
private fun Arrow() {
    Text("›", Modifier.padding(start = 8.dp), color = MaterialTheme.colorScheme.primary, fontSize = 24.sp)
}

@Composable
private fun AdviceScreen(dimension: Dimension, symptom: Symptom) {
    var selected by rememberSaveable { mutableIntStateOf(0) }
    val trial = symptom.trials[selected]
    val slider = trial.slider
    Banner(symptom.title, "${dimension.title}  /  公路竞速")
    Info("先确认现象", symptom.check)
    SectionTitle("可试的参数（${symptom.trials.size} 项）")
    Text("按症状选择一项，记下原值，每次只调一格。已到端点或车上没有这一项就跳过。", style = MaterialTheme.typography.bodyMedium)
    Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        symptom.trials.forEachIndexed { index, item ->
            val active = index == selected
            val color = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
            Surface(shape = RoundedCornerShape(12.dp), color = color,
                border = BorderStroke(1.dp, if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    Modifier.fillMaxWidth().selectable(active, role = Role.RadioButton, onClick = { selected = index })
                        .heightIn(min = 52.dp).padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(if (index == 0) "首选" else "备选 ${index}", style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary)
                    Column(Modifier.weight(1f)) {
                        Text(item.slider.chinese, fontWeight = FontWeight.Bold)
                        Text(item.action, style = MaterialTheme.typography.bodySmall)
                    }
                    RadioButton(selected = active, onClick = null)
                }
            }
        }
    }
    Surface(shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(slider.english, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(if (slider.classAssist) "全局辅助 · 改动会影响同类别车辆" else "单车设置 · 仅调当前车辆",
                style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Info("建议先${trial.action.substringAfter(" · ")}一格", trial.reason)
            HorizontalDivider()
            Info(slider.up, slider.upEffect)
            Info(slider.down, slider.downEffect)
            HorizontalDivider()
            Info("同时留意", trial.watch)
        }
    }
    SectionTitle("回到同一路段验证")
    Text(symptom.test, style = MaterialTheme.typography.bodyLarge)
    Text(if (symptom.trials.size > 1)
        "同一路段重复试跑仍有改善，就保留这一格。如果更慢或更难控制，先恢复原值，再试符合症状的备选参数。"
    else
        "同一路段重复试跑仍有改善，就保留这一格。如果效果变差，恢复原值，再核对症状。",
        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun Info(title: String, detail: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary)
        Text(detail, style = MaterialTheme.typography.bodyMedium)
    }
}

// Compact line symbols distinguish dimensions while the text carries the accessible label.
@Composable
private fun DimensionMark(index: Int) {
    val ink = MaterialTheme.colorScheme.primary
    Canvas(Modifier.size(30.dp, 25.dp)) {
        val w = size.width / 24f
        val h = size.height / 24f
        fun line(x1: Int, y1: Int, x2: Int, y2: Int) =
            drawLine(ink, Offset(x1 * w, y1 * h), Offset(x2 * w, y2 * h), 2.dp.toPx(), StrokeCap.Round)
        when (index) {
            0 -> { line(2, 18, 8, 12); line(8, 12, 12, 14); line(12, 14, 21, 4); line(16, 4, 21, 4); line(21, 4, 21, 9) }
            1 -> { line(2, 7, 11, 7); line(2, 13, 8, 13); line(12, 4, 21, 12); line(21, 12, 12, 20) }
            2 -> { line(2, 8, 11, 8); line(5, 15, 11, 15); line(15, 4, 15, 19); line(20, 4, 20, 19) }
            3 -> { line(3, 20, 3, 12); line(3, 12, 12, 4); line(12, 4, 21, 4); line(9, 20, 9, 14); line(9, 14, 15, 9); line(15, 9, 21, 9) }
            4 -> { line(2, 10, 21, 10); line(12, 12, 8, 19); line(8, 19, 16, 19); line(16, 19, 12, 12) }
            5 -> { line(2, 18, 10, 18); line(10, 18, 15, 6); line(15, 6, 21, 6); line(18, 3, 21, 6); line(18, 9, 21, 6) }
            6 -> { line(2, 12, 6, 12); line(6, 12, 9, 5); line(9, 5, 13, 17); line(13, 17, 16, 12); line(16, 12, 22, 12) }
            7 -> { line(2, 17, 7, 10); line(7, 10, 12, 17); line(12, 17, 17, 7); line(17, 7, 22, 17) }
        }
    }
}
