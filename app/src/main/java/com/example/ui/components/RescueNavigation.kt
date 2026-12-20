package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuOpen
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.localization.AppLanguage
import com.example.core.localization.LocalAppStrings
import com.example.core.model.RescueSection
import com.example.ui.theme.RescueSurface
import com.example.ui.theme.RescueTeal
import com.example.ui.theme.RescueThemeExtras

/**
 * Sleek persistent desktop/tablet sidebar with collapse support and all 9 sections.
 */
@Composable
fun RescueSidebar(
    selectedSection: RescueSection,
    isExpanded: Boolean,
    language: AppLanguage,
    onSelectSection: (RescueSection) -> Unit,
    onToggleExpand: () -> Unit,
    onToggleLanguage: () -> Unit,
    onOpenGuide: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val tokens = RescueThemeExtras.tokens
    val sidebarWidth by animateDpAsState(
        targetValue = if (isExpanded) 252.dp else 80.dp,
        animationSpec = spring(stiffness = 380f, dampingRatio = 0.85f),
        label = "sidebar_width"
    )

    Column(
        modifier = modifier
            .width(sidebarWidth)
            .fillMaxHeight()
            .background(tokens.sidebarBg)
            .border(BorderStroke(0.5.dp, tokens.subtleBorder))
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(vertical = 14.dp, horizontal = 10.dp)
    ) {
        // Brand Header + collapse toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (isExpanded) Arrangement.SpaceBetween else Arrangement.Center
        ) {
            if (isExpanded) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    BrandEmblem(size = 36.dp)
                    Column {
                        Text(
                            text = strings.appTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = strings.activeStorageBadge,
                            style = MaterialTheme.typography.labelMedium,
                            color = RescueTeal,
                            maxLines = 1
                        )
                    }
                }
            }
            IconButton(
                onClick = onOpenGuide,
                modifier = Modifier.testTag("sidebar_guide_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.HelpOutline,
                    contentDescription = strings.guideButtonDesc,
                    tint = RescueTeal,
                    modifier = Modifier.size(20.dp)
                )
            }
            if (isExpanded) {
                IconButton(
                    onClick = onToggleExpand,
                    modifier = Modifier.testTag("toggle_sidebar_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.MenuOpen,
                        contentDescription = strings.toggleSidebarDesc,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        if (!isExpanded) {
            Spacer(modifier = Modifier.height(6.dp))
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                IconButton(
                    onClick = onToggleExpand,
                    modifier = Modifier.testTag("toggle_sidebar_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Menu,
                        contentDescription = strings.toggleSidebarDesc,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                BrandEmblem(size = 34.dp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider(color = tokens.subtleBorder, thickness = 1.dp)
        Spacer(modifier = Modifier.height(12.dp))

        // 9 Navigation Items
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            RescueSection.entries.forEach { section ->
                val isSelected = section == selectedSection
                SidebarNavItem(
                    section = section,
                    isSelected = isSelected,
                    isExpanded = isExpanded,
                    onClick = { onSelectSection(section) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        HorizontalDivider(color = tokens.subtleBorder, thickness = 1.dp)
        Spacer(modifier = Modifier.height(10.dp))

        // Live Language Switcher button in sidebar footer
        Surface(
            onClick = onToggleLanguage,
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF141414),
            border = BorderStroke(1.dp, tokens.subtleBorder),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("sidebar_language_toggle")
        ) {
            Row(
                modifier = Modifier
                    .height(48.dp)
                    .padding(horizontal = if (isExpanded) 14.dp else 0.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = if (isExpanded) Arrangement.SpaceBetween else Arrangement.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Language,
                        contentDescription = strings.languageLabel,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    if (isExpanded) {
                        Text(
                            text = language.nativeLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
                if (isExpanded) {
                    RescuePill(text = strings.languageSwitchShort, tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
private fun SidebarNavItem(
    section: RescueSection,
    isSelected: Boolean,
    isExpanded: Boolean,
    onClick: () -> Unit
) {
    val strings = LocalAppStrings.current
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) RescueTeal.copy(alpha = 0.14f) else Color.Transparent,
        animationSpec = spring(stiffness = 450f),
        label = "nav_bg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (isSelected) RescueTeal else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = spring(stiffness = 450f),
        label = "nav_fg"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .border(
                width = if (isSelected) 1.dp else 0.dp,
                color = if (isSelected) RescueTeal.copy(alpha = 0.28f) else Color.Transparent,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .testTag(section.testTag)
            .padding(horizontal = if (isExpanded) 12.dp else 0.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (isExpanded) Arrangement.Start else Arrangement.Center
    ) {
        Icon(
            imageVector = if (isSelected) section.selectedIcon else section.unselectedIcon,
            contentDescription = section.title(strings),
            tint = contentColor,
            modifier = Modifier.size(21.dp)
        )
        if (isExpanded) {
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = section.title(strings),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                ),
                color = if (isSelected) MaterialTheme.colorScheme.onBackground else contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(RoundedCornerShape(50))
                        .background(RescueTeal)
                )
            }
        }
    }
}

/**
 * Compact mobile top header showing the active section, emblem, and quick AR/EN switcher.
 */
@Composable
fun RescueMobileTopBar(
    selectedSection: RescueSection,
    onToggleLanguage: () -> Unit,
    onOpenGuide: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val tokens = RescueThemeExtras.tokens
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = tokens.sidebarBg.copy(alpha = 0.94f),
        border = BorderStroke(0.5.dp, tokens.subtleBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BrandEmblem(size = 34.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = selectedSection.title(strings),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = strings.appTitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
            Surface(
                onClick = onOpenGuide,
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF161616),
                border = BorderStroke(1.dp, tokens.subtleBorder),
                modifier = Modifier
                    .size(48.dp)
                    .testTag("topbar_guide_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.HelpOutline,
                        contentDescription = strings.guideButtonDesc,
                        tint = RescueTeal,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
            Surface(
                onClick = onToggleLanguage,
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF161616),
                border = BorderStroke(1.dp, tokens.subtleBorder),
                modifier = Modifier.testTag("topbar_language_toggle")
            ) {
                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Language,
                        contentDescription = strings.languageLabel,
                        tint = RescueTeal,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = strings.languageSwitchShort,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }
    }
}

/**
 * Compact mobile bottom NavigationBar with 4 primary sections + "More" sheet trigger
 * so all 9 destinations stay one tap away without crowding small screens.
 */
@Composable
fun RescueBottomBar(
    selectedSection: RescueSection,
    onSelectSection: (RescueSection) -> Unit,
    onOpenMore: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val tokens = RescueThemeExtras.tokens
    val isSecondaryActive = !selectedSection.isPrimaryBottomNav

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = tokens.sidebarBg,
        border = BorderStroke(0.5.dp, tokens.subtleBorder)
    ) {
        NavigationBar(
            containerColor = Color.Transparent,
            tonalElevation = 0.dp,
            windowInsets = WindowInsets.navigationBars
        ) {
            RescueSection.primaryTabs.forEach { section ->
                val isSelected = selectedSection == section
                NavigationBarItem(
                    selected = isSelected,
                    onClick = { onSelectSection(section) },
                    icon = {
                        Icon(
                            imageVector = if (isSelected) section.selectedIcon else section.unselectedIcon,
                            contentDescription = section.title(strings),
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    label = {
                        Text(
                            text = section.shortTitle(strings),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = RescueTeal,
                        selectedTextColor = RescueTeal,
                        indicatorColor = RescueTeal.copy(alpha = 0.14f),
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.testTag(section.testTag)
                )
            }

            NavigationBarItem(
                selected = isSecondaryActive,
                onClick = onOpenMore,
                icon = {
                    Icon(
                        imageVector = if (isSecondaryActive) Icons.Filled.GridView else Icons.Outlined.GridView,
                        contentDescription = strings.moreLabel,
                        modifier = Modifier.size(22.dp)
                    )
                },
                label = {
                    Text(
                        text = strings.navShortMore,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.labelMedium
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = RescueTeal,
                    selectedTextColor = RescueTeal,
                    indicatorColor = RescueTeal.copy(alpha = 0.14f),
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.testTag("nav_more")
            )
        }
    }
}

/**
 * Rounded charcoal modal sheet presenting the remaining 5 sections on mobile screens.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RescueMoreSectionsSheet(
    selectedSection: RescueSection,
    onSelectSection: (RescueSection) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val tokens = RescueThemeExtras.tokens
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = RescueSurface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = strings.moreSheetTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("more_sheet_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = strings.closeLabel,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            RescueSection.secondaryTabs.forEach { section ->
                val isSelected = section == selectedSection
                Surface(
                    onClick = { onSelectSection(section) },
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) RescueTeal.copy(alpha = 0.14f) else Color(0xFF181818),
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) RescueTeal.copy(alpha = 0.35f) else tokens.subtleBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("${section.testTag}_sheet")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        RescueIconBadge(
                            icon = if (isSelected) section.selectedIcon else section.unselectedIcon,
                            tint = if (isSelected) RescueTeal else MaterialTheme.colorScheme.onSurfaceVariant,
                            containerColor = if (isSelected) RescueTeal.copy(alpha = 0.16f) else Color(0xFF222222),
                            size = 40.dp
                        )
                        Text(
                            text = section.title(strings),
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isSelected) RescueTeal else MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BrandEmblem(
    size: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    Image(
        painter = painterResource(id = R.drawable.ic_rescue_badge),
        contentDescription = strings.brandLogoDesc,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(10.dp))
            .border(1.dp, RescueThemeExtras.tokens.subtleBorder, RoundedCornerShape(10.dp))
    )
}
