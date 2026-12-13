package com.example.dolar.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CandlestickChart
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CandlestickChart
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.dolar.ui.theme.DolarTheme

enum class DolarRoute(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val isCenterProminent: Boolean = false
) {
    RATES(
        route = "rates",
        label = "Tasas",
        selectedIcon = Icons.Rounded.CandlestickChart,
        unselectedIcon = Icons.Outlined.CandlestickChart
    ),
    SCAN(
        route = "scan",
        label = "Escanear",
        selectedIcon = Icons.Rounded.QrCodeScanner,
        unselectedIcon = Icons.Outlined.QrCodeScanner,
        isCenterProminent = true
    ),
    CALCULATOR(
        route = "calculator",
        label = "Calculadora",
        selectedIcon = Icons.Rounded.Calculate,
        unselectedIcon = Icons.Outlined.Calculate
    )
}

@Composable
fun CentralScannerBottomBar(
    currentRoute: DolarRoute,
    onSelectRoute: (DolarRoute) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DolarTheme.colors
    val spacing = DolarTheme.spacing

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = spacing.lg, vertical = spacing.xs),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(spacing.navBarHeight),
            shape = RoundedCornerShape(24.dp),
            color = colors.surface,
            tonalElevation = 2.dp,
            shadowElevation = 6.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .border(
                        width = 1.dp,
                        color = colors.border,
                        shape = RoundedCornerShape(24.dp)
                    )
                    .padding(horizontal = spacing.sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                SideNavDestination(
                    destination = DolarRoute.RATES,
                    selected = currentRoute == DolarRoute.RATES,
                    onClick = { onSelectRoute(DolarRoute.RATES) },
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.weight(1f))

                SideNavDestination(
                    destination = DolarRoute.CALCULATOR,
                    selected = currentRoute == DolarRoute.CALCULATOR,
                    onClick = { onSelectRoute(DolarRoute.CALCULATOR) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        val isScanSelected = currentRoute == DolarRoute.SCAN
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = (-14).dp)
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .shadow(
                        elevation = if (isScanSelected) 12.dp else 8.dp,
                        shape = CircleShape,
                        ambientColor = colors.scannerButtonBg.copy(alpha = 0.35f),
                        spotColor = colors.scannerButtonBg.copy(alpha = 0.45f)
                    )
                    .clip(CircleShape)
                    .background(colors.scannerButtonBg)
                    .border(
                        width = 3.dp,
                        color = colors.surface,
                        shape = CircleShape
                    )
                    .clickable(
                        role = Role.Button,
                        onClick = { onSelectRoute(DolarRoute.SCAN) }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isScanSelected) DolarRoute.SCAN.selectedIcon else DolarRoute.SCAN.unselectedIcon,
                    contentDescription = DolarRoute.SCAN.label,
                    tint = colors.scannerButtonFg,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = DolarRoute.SCAN.label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (isScanSelected) FontWeight.Bold else FontWeight.SemiBold,
                color = if (isScanSelected) colors.scannerButtonBg else colors.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SideNavDestination(
    destination: DolarRoute,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DolarTheme.colors
    val contentColor = if (selected) colors.officialAccent else colors.onSurfaceVariant

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
            contentDescription = destination.label,
            tint = contentColor,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = destination.label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = contentColor,
            maxLines = 1
        )
    }
}
