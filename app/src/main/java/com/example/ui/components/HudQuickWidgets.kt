package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SystemDiagnostic
import com.example.ui.theme.*

@Composable
fun HudQuickWidgets(
    diagnostic: SystemDiagnostic,
    onWidgetClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 12.dp)
    ) {
        item {
            HudBadgeItem(
                icon = Icons.Default.BatteryChargingFull,
                title = "Battery",
                subtitle = "${diagnostic.batteryPercentage}%",
                tag = "hud_battery_card",
                onClick = { onWidgetClick("battery settings") }
            )
        }
        item {
            HudBadgeItem(
                icon = Icons.Default.Storage,
                title = "Storage",
                subtitle = "${diagnostic.freeStorageMB / 1024} GB Free",
                tag = "hud_storage_card",
                onClick = { onWidgetClick("diagnostics") }
            )
        }
        item {
            HudBadgeItem(
                icon = Icons.Default.Wifi,
                title = "Wi-Fi",
                subtitle = "Settings",
                tag = "hud_wifi_card",
                onClick = { onWidgetClick("wifi") }
            )
        }
        item {
            HudBadgeItem(
                icon = Icons.Default.CameraAlt,
                title = "Camera",
                subtitle = "Launch",
                tag = "hud_camera_card",
                onClick = { onWidgetClick("camera") }
            )
        }
        item {
            HudBadgeItem(
                icon = Icons.Default.Calculate,
                title = "Quick Math",
                subtitle = "Compute",
                tag = "hud_math_card",
                onClick = { onWidgetClick("calc 12 * 8 + 45") }
            )
        }
    }
}

@Composable
private fun HudBadgeItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .testTag(tag)
            .clip(RoundedCornerShape(12.dp))
            .background(CyberCardBackground)
            .border(1.dp, CyberCardBorder, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = ArcCyan,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(text = title, color = DarkTextSecondary, fontSize = 10.sp)
            Text(text = subtitle, color = ArcCyan, fontSize = 12.sp)
        }
    }
}
