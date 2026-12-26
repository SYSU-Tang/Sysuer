package com.miyuyan.sysuer.nav

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay

@Composable
fun <T : Any> SysuerNavDisplay(
	backStack: List<T>,
	entryProvider: (key: T) -> NavEntry<T>,
) {
	NavDisplay(
			backStack = backStack,
			entryDecorators = listOf(
					rememberSaveableStateHolderNavEntryDecorator(),
					rememberViewModelStoreNavEntryDecorator(),
			),
			predictivePopTransitionSpec = {
				fadeIn() togetherWith fadeOut()
			},
			entryProvider = entryProvider,
	)
}
