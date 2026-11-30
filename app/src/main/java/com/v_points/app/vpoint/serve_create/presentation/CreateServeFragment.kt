package com.v_points.app.vpoint.serve_create.presentation

import android.os.Bundle
import android.view.View
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.v_points.app.core.AppLayout
import com.v_points.app.core.UiCoreAttr
import com.v_points.app.ui_common.EMPTY_STRING
import com.v_points.app.ui_common.flow.observeFlow
import com.v_points.app.ui_common.fragment.applyWindowColor
import com.v_points.app.ui_common.fragment.base.BaseFragment
import com.v_points.app.ui_common.fragment.showSnack
import com.v_points.app.ui_common.util_class.BundleString
import com.v_points.app.ui_core.setComposeContent
import com.v_points.app.vpoint.game_day.presentation.GameDayFragment.Companion.GAME_DAY_ID
import com.v_points.app.vpoint.serve_create.di.CreateServeComponent
import com.v_points.app.vpoint.serve_create.di.CreateServeComponentModel

class CreateServeFragment : BaseFragment(AppLayout.create_serve_fragment) {

    override val bottomMenuVisible: Boolean = false

    private val gameDayId by BundleString(GAME_DAY_ID, EMPTY_STRING)

    private val component by lazy {
        CreateServeComponent.createCreateServeComponent(CreateServeComponentModel(gameDayId))
    }

    override val viewModel: CreateServeViewModel by viewModels {
        component.viewModelMapFactory()
    }

    override fun onBackPressed() {
        findNavController().popBackStack()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        applyWindowColor(UiCoreAttr.contentBackground)
        WindowInsetsControllerCompat(requireActivity().window, view).isAppearanceLightStatusBars =
            true

        (view as androidx.compose.ui.platform.ComposeView).setComposeContent {
            CreateServeScreen(
                viewModel = viewModel,
                onBackClick = { findNavController().popBackStack() }
            )
        }
    }

    override fun onObserveData() {
        viewModel.getNavigateAction().observeFlow(this) { action ->
            when (action) {
                is CreateServeNavigateAction.ShowSnack -> {
                    showSnack(
                        title = action.message,
                        backgroundColor = action.snackBarType.colorRes
                    )
                }

                CreateServeNavigateAction.SuccessCreated -> {
                    findNavController().popBackStack()
                }
            }
        }
    }
}
