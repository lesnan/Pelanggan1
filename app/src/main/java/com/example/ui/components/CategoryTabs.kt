package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.outlined.ElectricBolt
import androidx.compose.material.icons.outlined.Tv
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CustomerCategory
import com.example.ui.theme.LocalCategoryAccents

@Composable
fun CategoryTabs(
    selectedCategory: CustomerCategory,
    plnCount: Int,
    tvCount: Int,
    onSelectCategory: (CustomerCategory) -> Unit,
    modifier: Modifier = Modifier,
) {
    val accents = LocalCategoryAccents.current

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        CategoryTabCard(
            title = stringResource(R.string.tab_pln),
            count = plnCount,
            selected = selectedCategory == CustomerCategory.PLN,
            accentColor = accents.plnAccent,
            containerColor = accents.plnContainer,
            onContainerColor = accents.plnOnContainer,
            selectedIcon = Icons.Filled.ElectricBolt,
            unselectedIcon = Icons.Outlined.ElectricBolt,
            iconDescription = stringResource(R.string.cd_pln_icon),
            onClick = { onSelectCategory(CustomerCategory.PLN) },
            modifier = Modifier
                .weight(1f)
                .testTag("tab_pln"),
        )

        CategoryTabCard(
            title = stringResource(R.string.tab_tv),
            count = tvCount,
            selected = selectedCategory == CustomerCategory.TV,
            accentColor = accents.tvAccent,
            containerColor = accents.tvContainer,
            onContainerColor = accents.tvOnContainer,
            selectedIcon = Icons.Filled.Tv,
            unselectedIcon = Icons.Outlined.Tv,
            iconDescription = stringResource(R.string.cd_tv_icon),
            onClick = { onSelectCategory(CustomerCategory.TV) },
            modifier = Modifier
                .weight(1f)
                .testTag("tab_tv"),
        )
    }
}

@Composable
private fun CategoryTabCard(
    title: String,
    count: Int,
    selected: Boolean,
    accentColor: Color,
    containerColor: Color,
    onContainerColor: Color,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    iconDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bg by animateColorAsState(
        targetValue = if (selected) containerColor else MaterialTheme.colorScheme.surface,
        animationSpec = spring(),
        label = "tabBg",
    )
    val border by animateColorAsState(
        targetValue = if (selected) accentColor else MaterialTheme.colorScheme.outline,
        animationSpec = spring(),
        label = "tabBorder",
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) onContainerColor else MaterialTheme.colorScheme.onSurface,
        animationSpec = spring(),
        label = "tabContent",
    )

    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = bg,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, border),
        tonalElevation = if (selected) 2.dp else 0.dp,
        modifier = modifier.heightIn(min = 56.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (selected) selectedIcon else unselectedIcon,
                contentDescription = iconDescription,
                tint = if (selected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = contentColor,
                )
                Text(
                    text = stringResource(R.string.count_recorded, count),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (selected) contentColor.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
