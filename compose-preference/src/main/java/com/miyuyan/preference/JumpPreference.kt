package com.miyuyan.preference

import android.content.Intent
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation3.runtime.NavKey

//@Composable
//fun JumpPreference(
//	key: Int,
//	icon: Drawable,
//	modifier: Modifier = Modifier,
//	activity: Class<*>? = null,
//	route: NavKey? = null,
//	backStack: MutableList<NavKey>? = null,
//	sharedTransitionScope: SharedTransitionScope? = null,
//	animatedVisibilityScope: AnimatedVisibilityScope? = null,
//	onClick: (() -> Unit)? = null,
//) {
//	val context = LocalContext.current
//	val resolvedOnClick: () -> Unit = onClick ?: {
//		if (route != null && backStack != null) {
//			backStack.add(route)
//		} else if (activity != null) {
//			context.startActivity(Intent(context, activity))
//		}
//	}
//	Preference(
//		onClick = resolvedOnClick,
//		title = stringResource(key),
//		modifier = modifier.then(
//			if (sharedTransitionScope != null && animatedVisibilityScope != null) {
//			with(sharedTransitionScope) {
//				Modifier.sharedBounds(
//					sharedContentState = rememberSharedContentState(
//						key = route.toString()
//					),
//					animatedVisibilityScope = animatedVisibilityScope,
//				)
//			}
//		} else Modifier),
//		icon = {
//			Icon(
//				icon.toBitmap().asImageBitmap(), contentDescription = null,
//				tint = MaterialTheme.colorScheme.primary,
//			)
//		},
//		trailing = {
//			Icon(
//				tint = MaterialTheme.colorScheme.primary,
//				imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
//				contentDescription = null,
//				modifier = Modifier.size(20.dp),
//			)
//		},
//	)
//}

@Composable
fun JumpPreference(
	title: Int,
	icon: Int,
	modifier: Modifier = Modifier,
	activity: Class<*>? = null,
	route: NavKey? = null,
	summary: String? = null,
	backStack: MutableList<NavKey>? = null,
	sharedTransitionScope: SharedTransitionScope? = null,
	animatedVisibilityScope: AnimatedVisibilityScope? = null,
	onClick: (() -> Unit)? = null,
) {
	val context = LocalContext.current
	val resolvedOnClick: () -> Unit = onClick ?: {
		if (route != null && backStack != null) {
			backStack.add(route)
		} else if (activity != null) {
			context.startActivity(Intent(context, activity))
		}
	}
	val sharedTransitionEnabled = LocalSharedTransitionEnabled.current
	val sharedMod = modifier.then(
		if (sharedTransitionEnabled && route != null && sharedTransitionScope != null && animatedVisibilityScope != null) {
			with(sharedTransitionScope) {
				Modifier.sharedBounds(
					sharedContentState = rememberSharedContentState(
						key = route.toString()
					),
					animatedVisibilityScope = animatedVisibilityScope,
				)
			}
		} else Modifier
	)
	LocalPreferenceStyleRenderer.current.JumpPreferenceItem(
		modifier = sharedMod,
		index = LocalPreferenceIndex.current,
		count = LocalPreferenceCount.current,
		title = stringResource(title),
		onClick = resolvedOnClick,
		enabled = true,
		icon = {
			Icon(
				painterResource(icon),
				tint = MaterialTheme.colorScheme.primary,
				contentDescription = stringResource(title)
			)
		},
		summary = summary,
	)
}