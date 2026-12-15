package com.wave.app.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.House
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Subscriptions
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.wave.app.data.Category
import com.wave.app.data.GoalIcon

val Category.icon: ImageVector
    get() = when (this) {
        Category.RENT -> Icons.Rounded.Home
        Category.ELECTRICITY -> Icons.Rounded.Bolt
        Category.NATURAL_GAS -> Icons.Rounded.LocalFireDepartment
        Category.WATER -> Icons.Rounded.WaterDrop
        Category.INTERNET -> Icons.Rounded.Wifi
        Category.MARKET -> Icons.Rounded.ShoppingCart
        Category.SUBSCRIPTION -> Icons.Rounded.Subscriptions
        Category.TRANSPORT -> Icons.Rounded.DirectionsBus
        Category.FOOD -> Icons.Rounded.Restaurant
        Category.HEALTH -> Icons.Rounded.MedicalServices
        Category.CLOTHING -> Icons.Rounded.Checkroom
        Category.FUN -> Icons.Rounded.SportsEsports
        Category.OTHER -> Icons.Rounded.MoreHoriz
    }

val Category.color: Color
    get() = when (this) {
        Category.RENT -> Color(0xFF1B8BB4)
        Category.ELECTRICITY -> Color(0xFFF2B640)
        Category.NATURAL_GAS -> Color(0xFFEF8354)
        Category.WATER -> Color(0xFF4FA3E0)
        Category.INTERNET -> Color(0xFF7A85D6)
        Category.MARKET -> Color(0xFF4FC3C7)
        Category.SUBSCRIPTION -> Color(0xFFB07CD8)
        Category.TRANSPORT -> Color(0xFF5BB98C)
        Category.FOOD -> Color(0xFFE57A8A)
        Category.HEALTH -> Color(0xFF64B5A8)
        Category.CLOTHING -> Color(0xFFD4A373)
        Category.FUN -> Color(0xFF8E7DBE)
        Category.OTHER -> Color(0xFF8A96A3)
    }

val GoalIcon.icon: ImageVector
    get() = when (this) {
        GoalIcon.CAR -> Icons.Rounded.DirectionsCar
        GoalIcon.HOUSE -> Icons.Rounded.House
        GoalIcon.PHONE -> Icons.Rounded.Smartphone
        GoalIcon.COMPUTER -> Icons.Rounded.Computer
        GoalIcon.TRAVEL -> Icons.Rounded.Flight
        GoalIcon.EDUCATION -> Icons.Rounded.School
        GoalIcon.OTHER -> Icons.Rounded.Savings
    }
