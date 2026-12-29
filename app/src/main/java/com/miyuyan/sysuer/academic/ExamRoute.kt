package com.miyuyan.sysuer.academic

import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import com.miyuyan.sysuer.theme.design.DesignMenuItem
import androidx.compose.ui.unit.IntRect
import com.miyuyan.sysuer.theme.design.DesignPopupMenu
import com.miyuyan.sysuer.theme.design.onAnchorBoundsChanged
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.nav.navigateBack
import com.miyuyan.sysuer.view.ActivityPager
import com.miyuyan.sysuer.view.StaggerScreen
import com.miyuyan.sysuer.view.StatePage
import com.miyuyan.sysuer.view.exportMarkdownMenuItem
import com.miyuyan.sysuer.theme.design.DesignOutlinedTextField
import kotlinx.serialization.json.JsonObject
import com.miyuyan.sysuer.api.getString

@Composable
fun ExamRoute(
	backStack: MutableList<NavKey>,
	sharedTransitionScope: SharedTransitionScope? = null,
	animatedVisibilityScope: AnimatedVisibilityScope? = null,
) {
	val examViewModel: ExamViewModel = viewModel()
	val terms by examViewModel.termList.collectAsStateWithLifecycle()
	val term by examViewModel.term.collectAsStateWithLifecycle()
	val examWeeks by examViewModel.examWeekList.collectAsStateWithLifecycle()
	val examWeekId by examViewModel.examWeekId.collectAsStateWithLifecycle()
	val examWeek by examViewModel.examWeek.collectAsStateWithLifecycle()
	var termExpanded by remember { mutableStateOf(false) }
	var examExpanded by remember { mutableStateOf(false) }
	val uiState by examViewModel.uiState.collectAsStateWithLifecycle()
	val activity = LocalActivity.current

	LaunchedEffect(Unit) {
		examViewModel.getTerms()
	}
	LaunchedEffect(terms) {
		if (!terms.isNullOrEmpty()) examViewModel.getTerm()
	}
	LaunchedEffect(term) {
		examViewModel.getExamWeek(term)
	}
	LaunchedEffect(examWeekId, term) {
		if (examWeekId != null && term != null) examViewModel.getResult()
	}
	ActivityPager(
		title = stringResource(R.string.exam),
		onNavigationClick = { backStack.navigateBack(activity) },
		isNestedScrollEnabled = false,
		sharedTransitionScope = sharedTransitionScope,
		animatedVisibilityScope = animatedVisibilityScope,
		sharedKey = "Exam",
		topBarMenus = {
			listOf(
				exportMarkdownMenuItem(
					backStack,
					examViewModel.sections,
					stringResource(R.string.exam),
					stringResource(R.string.exam)
				),
			)
		},
		topBarContent = {
			Column(
				modifier = Modifier
					.fillMaxWidth()
					.padding(
						dimensionResource(R.dimen.horizontal_padding),
						dimensionResource(R.dimen.vertical_padding)
					),
				verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.vertical_margin)),
			) {
				var termAnchor by remember { mutableStateOf(IntRect.Zero) }
				ExposedDropdownMenuBox(
					expanded = termExpanded, onExpandedChange = { termExpanded = it }) {
					DesignOutlinedTextField(
						modifier = Modifier
							.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
							.onAnchorBoundsChanged { termAnchor = it }
							.fillMaxWidth(),
						value = term ?: "",
						onValueChange = {},
						readOnly = true,
						singleLine = true,
						label = { Text(stringResource(R.string.term)) },
						labelText = stringResource(R.string.term),
						trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = termExpanded) },
						colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
					)
					DesignPopupMenu(
						expanded = termExpanded,
						onDismissRequest = { termExpanded = false },
						anchorBounds = termAnchor,
						items = terms?.mapNotNull { option ->
							val optionObj = option as? JsonObject ?: return@mapNotNull null
							val termOption = optionObj.getString("acadYearSemester")
							DesignMenuItem(
								text = termOption.orEmpty(),
								selected = termOption == term,
								onClick = { examViewModel.term.value = termOption },
							)
						}.orEmpty(),
					)
				}
				var examAnchor by remember { mutableStateOf(IntRect.Zero) }
				ExposedDropdownMenuBox(
					expanded = examExpanded, onExpandedChange = { examExpanded = it }) {
					DesignOutlinedTextField(
						modifier = Modifier
							.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
							.onAnchorBoundsChanged { examAnchor = it }
							.fillMaxWidth(),
						value = examWeek ?: "",
						onValueChange = {},
						readOnly = true,
						singleLine = true,
						label = { Text(stringResource(R.string.exam_week)) },
						labelText = stringResource(R.string.exam_week),
						trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = examExpanded) },
						colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
					)
					DesignPopupMenu(
						expanded = examExpanded,
						onDismissRequest = { examExpanded = false },
						anchorBounds = examAnchor,
						items = examWeeks?.mapNotNull { option ->
							val optionObj = option as? JsonObject ?: return@mapNotNull null
							val examWeekName = optionObj.getString("examWeekName")
							val examWeekId = optionObj.getString("examWeekId")
							DesignMenuItem(
								text = examWeekName.orEmpty(),
								selected = examWeekName == examWeek,
								onClick = {
									examViewModel.examWeek.value = examWeekName
									examViewModel.examWeekId.value = examWeekId
								},
							)
						}.orEmpty(),
					)
				}
			}
		}) {
		StatePage(state = uiState) {
			StaggerScreen(sections = examViewModel.sections)
		}
	}
}
