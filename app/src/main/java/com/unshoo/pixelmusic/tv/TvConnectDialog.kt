package com.unshoo.pixelmusic.tv

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.unshoo.pixelmusic.R
import com.unshoo.pixelmusic.data.service.connect.ConnectManager
import com.unshoo.pixelmusic.data.service.connect.DiscoveredDevice
import com.unshoo.pixelmusic.data.service.connect.PixelMusicNativeConnect

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun TvConnectDialog(
    onDismiss: () -> Unit
) {
    val connectManager = remember { ConnectManager.instance }

    DisposableEffect(Unit) {
        connectManager.startDiscovery()
        onDispose {
            connectManager.stopDiscovery()
        }
    }

    val discoveredDevices by connectManager.discoveredDevices.collectAsState()
    val connectedDevice by connectManager.connectedDevice.collectAsState()
    val remotePlayback by connectManager.remotePlayback.collectAsState()
    val isHostRunning by connectManager.isHostRunning.collectAsState()
    val currentHostName = remember { connectManager.getDefaultDeviceName() }
    val displayDevices = remember(discoveredDevices, currentHostName) {
        discoveredDevices.filter { it.name != currentHostName }
    }

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .width(600.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF1E1E24))
                .border(1.dp, Color(0xFF33333F), RoundedCornerShape(24.dp))
                .padding(24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.rounded_devices_24),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Column {
                            Text(
                                text = "PixelMusic Connect",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                text = "Управление через Wi-Fi (ПК, Телефон, ТВ)",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFAAAAAA)
                            )
                        }
                    }

                    // Native Core Badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (PixelMusicNativeConnect.isAvailable) Color(0xFF2E7D32).copy(alpha = 0.3f) else Color(0xFFC62828).copy(alpha = 0.3f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (PixelMusicNativeConnect.isAvailable) "Rust Core: OK" else "Rust Core: N/A",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                            color = if (PixelMusicNativeConnect.isAvailable) Color(0xFF81C784) else Color(0xFFE57373)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Current Device Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF2A2A35))
                        .padding(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.rounded_tv_24),
                            contentDescription = null,
                            tint = Color(0xFF4CAF50),
                            modifier = Modifier.size(24.dp)
                        )

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Этот ТВ (Приёмник)",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White
                            )
                            Text(
                                text = if (isHostRunning) "Готов к приёму команд с других устройств" else "Сервер Connect отключён",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF888888)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(if (isHostRunning) Color(0xFF4CAF50) else Color(0xFFFF9800))
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Discovered Devices Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Доступные устройства в сети",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFFCCCCCC)
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        LoadingIndicator(
                            modifier = Modifier.size(18.dp),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Поиск...",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF888888)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Discovered Devices List
                if (displayDevices.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF252530)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Устройства не найдены",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF888888)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Запустите PixelMusic на ПК или телефоне в одной Wi-Fi сети",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF666666)
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(displayDevices) { device ->
                            DeviceItemCard(
                                device = device,
                                isConnected = connectedDevice?.ip == device.ip && connectedDevice?.port == device.port,
                                onSelect = {
                                    if (connectedDevice?.ip == device.ip) {
                                        connectManager.disconnect()
                                    } else {
                                        connectManager.connectToDevice(device)
                                    }
                                }
                            )
                        }
                    }
                }

                // Remote Controls Card (if connected to a remote host)
                AnimatedVisibility(visible = connectedDevice != null && remotePlayback != null) {
                    val pb = remotePlayback
                    if (pb != null) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFF232838))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "Удалённое управление: ${connectedDevice?.name}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (pb.title.isNotEmpty()) "${pb.title} — ${pb.artist}" else "Воспроизведение не запущено",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = Color.White
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TvDialogIconButton(
                                    iconRes = R.drawable.rounded_skip_previous_filled_24,
                                    onClick = { connectManager.sendRemoteCommand("PREVIOUS") }
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                TvDialogIconButton(
                                    iconRes = if (pb.isPlaying) R.drawable.rounded_pause_filled_24 else R.drawable.rounded_play_arrow_filled_24,
                                    onClick = { connectManager.sendRemoteCommand(if (pb.isPlaying) "PAUSE" else "PLAY") }
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                TvDialogIconButton(
                                    iconRes = R.drawable.rounded_skip_next_filled_24,
                                    onClick = { connectManager.sendRemoteCommand("NEXT") }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Close Button
                var isCloseFocused by remember { mutableStateOf(false) }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isCloseFocused) MaterialTheme.colorScheme.primary else Color(0xFF333342))
                        .onFocusChanged { isCloseFocused = it.isFocused }
                        .focusable()
                        .clickable { onDismiss() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Закрыть",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (isCloseFocused) Color.Black else Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun DeviceItemCard(
    device: DiscoveredDevice,
    isConnected: Boolean,
    onSelect: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }

    val iconRes = when {
        device.name.contains("Desktop", ignoreCase = true) || device.name.contains("PC", ignoreCase = true) -> R.drawable.rounded_devices_24
        device.name.contains("TV", ignoreCase = true) -> R.drawable.rounded_tv_24
        else -> R.drawable.ic_phonef
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
                when {
                    isFocused -> MaterialTheme.colorScheme.primaryContainer
                    isConnected -> Color(0xFF203525)
                    else -> Color(0xFF262633)
                }
            )
            .border(
                width = if (isFocused) 2.dp else if (isConnected) 1.dp else 0.dp,
                color = if (isFocused) MaterialTheme.colorScheme.primary else if (isConnected) Color(0xFF4CAF50) else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            )
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable { onSelect() }
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    tint = if (isFocused) MaterialTheme.colorScheme.primary else Color(0xFFCCCCCC),
                    modifier = Modifier.size(22.dp)
                )

                Column {
                    Text(
                        text = device.name,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = if (isFocused) MaterialTheme.colorScheme.onPrimaryContainer else Color.White
                    )
                    Text(
                        text = "${device.ip}:${device.port}",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = Color(0xFF888888)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isConnected) Color(0xFF4CAF50) else Color(0xFF3B3B4A))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = if (isConnected) "Подключено" else "Подключить",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (isConnected) Color.Black else Color.White
                )
            }
        }
    }
}

@Composable
private fun TvDialogIconButton(
    iconRes: Int,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(if (isFocused) MaterialTheme.colorScheme.primary else Color(0xFF333342))
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = null,
            tint = if (isFocused) Color.Black else Color.White,
            modifier = Modifier.size(18.dp)
        )
    }
}
