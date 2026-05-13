package com.example.mymusicplayer.ui.theme

import androidx.compose.ui.graphics.Color

// ============================================================
// 二次元风格配色 — 粉紫渐变主题
// ============================================================

// 主色调 — 樱花粉
val SakuraPink = Color(0xFFFF6B9D)          // 主色：樱花粉
val SakuraPinkDark = Color(0xFFD6336C)      // 深粉（按下）
val SakuraPinkLight = Color(0xFFFF9EBE)     // 浅粉（高亮）

// 辅助色 — 薰衣草紫
val LavenderPurple = Color(0xFFB388FF)      // 薰衣草紫
val LavenderPurpleDark = Color(0xFF7C4DFF)  // 深紫
val LavenderPurpleLight = Color(0xFFE0B0FF) // 浅紫

// 渐变起止色
val GradientStart = Color(0xFFFF6B9D)        // 粉
val GradientEnd = Color(0xFFB388FF)          // 紫
val GradientMid = Color(0xFFFF8FC5)          // 中间色

// 深色主题背景
val DarkBackground = Color(0xFF1A1028)       // 深紫黑背景
val DarkSurface = Color(0xFF251A38)          // 卡片背景
val DarkSurfaceVariant = Color(0xFF2F2245)   // 次级表面
val DarkCard = Color(0xFF2D1F42)             // 卡片色

// 文字颜色
val TextPrimary = Color(0xFFFFFFFF)           // 主文字：白
val TextSecondary = Color(0xFFD4C4E0)         // 次级文字：淡紫白
val TextTertiary = Color(0xFF9E8BAE)          // 三级文字：灰紫

// 功能色
val Divider = Color(0xFF3D2E52)              // 分割线
val ActiveIndicator = Color(0xFFFF6B9D)      // 激活指示器

// 兼容旧代码引用
val NetEaseRed = SakuraPink
val NetEaseRedDark = SakuraPinkDark
val NetEaseRedLight = SakuraPinkLight
val Purple80 = LavenderPurpleLight
val PurpleGrey80 = TextSecondary
val Pink80 = SakuraPinkLight
val Purple40 = LavenderPurple
val PurpleGrey40 = TextSecondary
val Pink40 = SakuraPinkDark
