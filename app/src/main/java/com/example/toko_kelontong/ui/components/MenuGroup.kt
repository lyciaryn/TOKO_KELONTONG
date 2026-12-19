package com.example.toko_kelontong.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.toko_kelontong.ui.theme.FavrIcons
import com.example.toko_kelontong.ui.theme.FavrTheme
import com.example.toko_kelontong.ui.theme.kaca
import com.example.toko_kelontong.ui.theme.softShadow

/** Kartu putih berisi beberapa [MenuRow] yang dipisah garis tipis, seperti menu di prototype. */
@Composable
fun MenuGroup(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = modifier.fillMaxWidth().kaca(MaterialTheme.shapes.large),
        shape = MaterialTheme.shapes.large,
        color = Color.Transparent,
    ) {
        Column(content = content)
    }
}

/** Satu baris menu: ikon dalam kotak, judul, keterangan, dan panah ke kanan. */
@Composable
fun MenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit,
    showDivider: Boolean = false,
    danger: Boolean = false,
) {
    val colors = FavrTheme.colors
    val tint = if (danger) colors.danger else colors.ink
    Column {
        if (showDivider) HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = colors.line)
        Surface(onClick = onClick, color = Color.Transparent) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Surface(
                    modifier = Modifier.size(40.dp),
                    shape = MaterialTheme.shapes.small,
                    color = if (danger) colors.dangerSoft else colors.track,
                    contentColor = tint,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
                    }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, color = tint)
                    subtitle?.let {
                        Text(
                            it,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.ink3,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Icon(FavrIcons.ChevR, contentDescription = null, tint = colors.ink3)
            }
        }
    }
}

/** Kartu putih berisi beberapa [SwitchRow] (".ns-list"), mis. pilihan notifikasi. */
@Composable
fun SwitchGroup(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = modifier.fillMaxWidth().kaca(MaterialTheme.shapes.large),
        shape = MaterialTheme.shapes.large,
        color = Color.Transparent,
    ) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 4.dp), content = content)
    }
}

/** Satu baris berisi judul, keterangan, dan saklar di kanan (".sw-row"). */
@Composable
fun SwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    showDivider: Boolean = false,
    enabled: Boolean = true,
    /** Ikon dalam kotak 40x40 di kiri (".paylist .mi-ic"), mis. di daftar metode pembayaran. */
    icon: ImageVector? = null,
) {
    val colors = FavrTheme.colors
    Column {
        if (showDivider) HorizontalDivider(color = colors.line)
        Row(
            Modifier
                .fillMaxWidth()
                .toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange)
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (icon != null) 12.dp else 10.dp),
        ) {
            if (icon != null) {
                Box(Modifier.size(40.dp).background(colors.paper, RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, modifier = Modifier.size(19.dp), tint = colors.ink)
                }
            }
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium.copy(fontSize = 13.5.sp), color = colors.ink)
                Text(subtitle, style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp), color = colors.ink3)
            }
            Saklar(checked)
        }
    }
}

/** Saklar 44x26 seperti prototype: abu-abu saat mati, gelap dengan bulatan lime saat menyala (di mode gelap: latar terang, bulatan gelap). */
@Composable
internal fun Saklar(checked: Boolean) {
    val colors = FavrTheme.colors
    val geser by animateDpAsState(if (checked) 18.dp else 0.dp, label = "geser")
    val latar by animateColorAsState(if (checked) colors.ink else colors.track, label = "latar")
    val bulatan by animateColorAsState(if (checked) colors.knobOn else colors.knobOff, label = "bulatan")
    Box(
        Modifier
            .width(44.dp)
            .height(26.dp)
            .background(latar, RoundedCornerShape(13.dp))
            .padding(3.dp),
    ) {
        Box(
            Modifier
                .offset(x = geser)
                .size(20.dp)
                .background(bulatan, CircleShape),
        )
    }
}
