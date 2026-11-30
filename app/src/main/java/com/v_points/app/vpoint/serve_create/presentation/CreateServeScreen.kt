package com.v_points.app.vpoint.serve_create.presentation

import android.app.Activity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.SportsVolleyball
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.v_points.app.ui_core.components.menu_variants.MenuListCard

@Composable
fun CreateServeScreen(
    viewModel: CreateServeViewModel,
    onBackClick: () -> Unit
) {
    val state = viewModel.getState()

    CreateServeScreenContent(
        state = state,
        onAction = viewModel::onAction,
        onBackClick = onBackClick
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateServeScreenContent(
    modifier: Modifier = Modifier,
    state: CreateServeState,
    onAction: (CreateServeAction) -> Unit,
    onBackClick: () -> Unit
) {
    val surfaceColor = MaterialTheme.colorScheme.surface
    val view = LocalView.current
    SideEffect {
        val window = (view.context as? Activity)?.window
        window?.statusBarColor = surfaceColor.toArgb()
        if (window != null) {
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = true
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = surfaceColor
    ) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            TopAppBar(
                title = {
                    Text(text = "Создать подачу")
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = surfaceColor
                )
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                MenuListCard(
                    title = "Название подачи",
                    subtitle = state.serveName.ifEmpty { "Введите название" },
                    imageVector = Icons.Default.SportsVolleyball,
                    onClick = { onAction(CreateServeAction.OnNameClick) }
                )
            }

            Button(
                onClick = { onAction(CreateServeAction.OnCreateClick) },
                enabled = state.isCreateEnabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(text = "Создать", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CreateServeScreenPreview() {
    MaterialTheme {
        CreateServeScreenContent(
            state = MutableCreateServeState().apply {
                serveName = "Силовая подача"
                isCreateEnabled = true
            },
            onAction = {},
            onBackClick = {}
        )
    }
}
