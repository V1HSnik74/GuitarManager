package com.vhsnik.guitarmanager.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Speaker
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Speaker
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun TopBarButton(onClick: () -> Unit, icon: ImageVector, contentDesc: String) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val containerColor by animateColorAsState(
        if (isPressed) {
            MaterialTheme.colorScheme.surfaceContainerHigh
        } else MaterialTheme.colorScheme.surfaceContainerHigh.copy(0.8f),
        animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing)
    )
    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 0.dp) {
        IconButton(
            onClick,
            interactionSource = interactionSource,
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(containerColor)
                .border(
                    1.dp, MaterialTheme.colorScheme.outlineVariant.copy(0.4f),
                    CircleShape
                )
        ) {
            Icon(
                icon,
                contentDesc,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun ProfilePick(usernameFirstLetter: String, onClick: () -> Unit = {}) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier.size(36.dp),
        onClick = onClick
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                usernameFirstLetter,
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

enum class BottomNavTab(
    val label: String,
    val iconSelected: ImageVector,
    val icon: ImageVector,
    val isEquip: Boolean? = null
) {
    Home("Главная", Icons.Filled.Home, Icons.Outlined.Home),
    Equipment("Оборудование", Icons.Filled.Speaker, Icons.Outlined.Speaker, true),
    Setups("Пресеты", Icons.Filled.Layers, Icons.Outlined.Layers),
    Profile("Профиль", Icons.Filled.Person, Icons.Outlined.Person)
}

@Composable
fun BottomBar(
    selectedTab: BottomNavTab,
    onTabSelected: (BottomNavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.9f),
            border = BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomNavTab.entries.forEach {
                    BottomNavItem(
                        it.label,
                        selectedTab == it,
                        { onTabSelected(it) },
                        if (selectedTab == it) it.iconSelected else it.icon,
                        Modifier.weight(1f),
                        it.isEquip
                    )
                }
            }
        }
    }
}

@Composable
private fun BottomNavItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    isEquip: Boolean? = null,
) {
    val contentColor = if (selected)
        MaterialTheme.colorScheme.primaryContainer
    else
        MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true),
                onClick = onClick
            )
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = contentColor,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = label,
            style = if (isEquip == true) MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp) else MaterialTheme.typography.labelSmall,
            color = contentColor,
            textAlign = TextAlign.Center
        )
        Box(
            modifier = Modifier
                .width(40.dp)
                .height(2.dp)
                .background(
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                    shape = CircleShape
                )
        )
    }
}

enum class TopBarObjects {
    SEARCH, PROFILE
}

@Composable
fun TopBarVar1(
    tobBarObject: TopBarObjects,
    onClick: () -> Unit = {},
    onClickProfile: () -> Unit = {},
    profileLetter: String = "U"
) {
    Row(
        Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(20.dp, 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppName()
        when (tobBarObject) {
            TopBarObjects.PROFILE -> ProfilePick(profileLetter, onClickProfile)
            TopBarObjects.SEARCH -> TopBarButton(
                onClick,
                Icons.Default.Search,
                "Search"
            )
        }
    }
}

@Composable
fun TopBarVar2(onBackClick: () -> Unit, label: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(20.dp, 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        TopBarButton(
            onBackClick, Icons.AutoMirrored.Rounded.ArrowBack,
            "Назад"
        )
        Text(
            label, style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.size(36.dp))
    }
}