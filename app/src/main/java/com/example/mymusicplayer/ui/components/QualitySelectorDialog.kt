package com.example.mymusicplayer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mymusicplayer.model.AudioQuality
import com.example.mymusicplayer.ui.theme.NetEaseRed

/**
 * 音质选择对话框
 */
@Composable
fun QualitySelectorDialog(
    currentQuality: AudioQuality,
    onQualitySelected: (AudioQuality) -> Unit,
    onDismiss: () -> Unit
) {
    val qualities = listOf(
        AudioQuality.STANDARD,
        AudioQuality.HIGH,
        AudioQuality.LOSSLESS,
        AudioQuality.HI_RES
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1E1E2E),
        title = {
            Text(
                text = "选择音质",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                qualities.forEach { quality ->
                    val isSelected = quality == currentQuality
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isSelected) NetEaseRed.copy(alpha = 0.15f)
                                else Color.Transparent
                            )
                            .clickable {
                                onQualitySelected(quality)
                                onDismiss()
                            }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // 音质图标
                        Icon(
                            imageVector = when (quality) {
                                AudioQuality.STANDARD -> Icons.Default.MusicNote
                                AudioQuality.HIGH -> Icons.Default.GraphicEq
                                AudioQuality.LOSSLESS -> Icons.Default.HighQuality
                                AudioQuality.HI_RES -> Icons.Default.SpatialAudio
                            },
                            contentDescription = null,
                            tint = if (isSelected) NetEaseRed else Color.White.copy(alpha = 0.6f),
                            modifier = Modifier.size(22.dp)
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = quality.label,
                                color = if (isSelected) NetEaseRed else Color.White,
                                fontSize = 15.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                            Text(
                                text = when (quality) {
                                    AudioQuality.STANDARD -> "128Kbps · 节省流量"
                                    AudioQuality.HIGH -> "320Kbps · 推荐"
                                    AudioQuality.LOSSLESS -> "FLAC · 无损音质"
                                    AudioQuality.HI_RES -> "Hi-Res · 臻品音质"
                                },
                                color = Color.White.copy(alpha = 0.4f),
                                fontSize = 11.sp
                            )
                        }

                        if (isSelected) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = "已选",
                                tint = NetEaseRed,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消", color = Color.White.copy(alpha = 0.6f))
            }
        }
    )
}

/**
 * 下载对话框（选择音质后下载）
 */
@Composable
fun DownloadDialog(
    songTitle: String,
    onDownload: (AudioQuality) -> Unit,
    onDismiss: () -> Unit
) {
    val qualities = listOf(
        AudioQuality.STANDARD,
        AudioQuality.HIGH,
        AudioQuality.LOSSLESS
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1E1E2E),
        title = {
            Text(
                text = "下载歌曲",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column {
                Text(
                    text = songTitle,
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 13.sp,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                Text(
                    text = "选择音质：",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 14.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                qualities.forEach { quality ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onDownload(quality) }
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = quality == AudioQuality.HIGH,
                            onClick = { onDownload(quality) },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = NetEaseRed,
                                unselectedColor = Color.White.copy(alpha = 0.4f)
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = quality.label,
                                color = Color.White,
                                fontSize = 14.sp
                            )
                            Text(
                                text = when (quality) {
                                    AudioQuality.STANDARD -> "~3MB"
                                    AudioQuality.HIGH -> "~8MB"
                                    AudioQuality.LOSSLESS -> "~30MB"
                                    AudioQuality.HI_RES -> "~50MB"
                                },
                                color = Color.White.copy(alpha = 0.4f),
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消", color = Color.White.copy(alpha = 0.6f))
            }
        }
    )
}
