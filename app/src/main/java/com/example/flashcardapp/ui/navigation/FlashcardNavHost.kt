package com.example.flashcardapp.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.flashcardapp.AppViewModelFactory
import com.example.flashcardapp.ui.library.CARD_ID_ARG
import com.example.flashcardapp.ui.library.CARD_SET_ID_ARG
import com.example.flashcardapp.ui.library.EditorScreen
import com.example.flashcardapp.ui.library.EditorUiState
import com.example.flashcardapp.ui.library.EditorViewModel
import com.example.flashcardapp.ui.library.PROFILE_ID_ARG
import com.example.flashcardapp.ui.library.SET_ID_ARG
import com.example.flashcardapp.ui.library.SetDetailScreen
import com.example.flashcardapp.ui.library.SetDetailUiState
import com.example.flashcardapp.ui.library.SetDetailViewModel
import com.example.flashcardapp.ui.library.SetListScreen
import com.example.flashcardapp.ui.library.SetListViewModel
import com.example.flashcardapp.ui.library.StudyStartState
import com.example.flashcardapp.ui.profile.ProfileScreen
import com.example.flashcardapp.ui.profile.ProfileUiState
import com.example.flashcardapp.ui.profile.ProfileViewModel
import com.example.flashcardapp.ui.study.GradedStudyScreen
import com.example.flashcardapp.ui.study.GradedStudyUiState
import com.example.flashcardapp.ui.study.GradedStudyViewModel
import com.example.flashcardapp.ui.study.ReviewSummaryScreen
import com.example.flashcardapp.ui.study.STUDY_MODE_ARG
import com.example.flashcardapp.ui.study.StudyMode

private const val PROFILES_ROUTE = "profiles"
private const val SET_LIST_ROUTE = "set_list"
private const val SET_DETAIL_ROUTE = "set_detail"
private const val SET_DETAIL_DESTINATION = "$SET_DETAIL_ROUTE/{$PROFILE_ID_ARG}/{$SET_ID_ARG}"
private const val CREATE_SET_ROUTE = "create_set"
private const val EDIT_SET_ROUTE = "edit_set"
private const val CREATE_CARD_ROUTE = "create_card"
private const val EDIT_CARD_ROUTE = "edit_card"
private const val GRADED_STUDY_ROUTE = "graded_study"

@Composable
fun FlashcardNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    viewModelFactory: ViewModelProvider.Factory = AppViewModelFactory.Factory
) {
    val profileViewModel: ProfileViewModel = viewModel(factory = viewModelFactory)
    val uiState by profileViewModel.uiState.collectAsStateWithLifecycle()
    val currentEntry by navController.currentBackStackEntryAsState()
    val activeProfileId = (uiState as? ProfileUiState.Ready)?.activeProfileId
    val loading = uiState == ProfileUiState.Loading

    LaunchedEffect(currentEntry, activeProfileId, loading) {
        val entry = currentEntry ?: return@LaunchedEffect
        if (loading) return@LaunchedEffect

        // While managing profiles, the previous entry still belongs to the active profile.
        val ownedEntry = if (entry.destination.route == PROFILES_ROUTE) {
            navController.previousBackStackEntry
        } else {
            entry
        }
        val stackProfileId = ownedEntry?.arguments?.getLong(PROFILE_ID_ARG)
        if (stackProfileId != activeProfileId) {
            val route = if (activeProfileId == null) PROFILES_ROUTE else "$SET_LIST_ROUTE/$activeProfileId"
            navController.navigate(route) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = PROFILES_ROUTE,
        modifier = modifier
    ) {
        composable(PROFILES_ROUTE) {
            ProfileScreen(
                uiState = uiState,
                onRetry = profileViewModel::retry,
                onSelectProfile = { profileId ->
                    val selectedId = (uiState as? ProfileUiState.Ready)?.activeProfileId
                    if (profileId == selectedId) {
                        val previousId = navController.previousBackStackEntry
                            ?.arguments?.getLong(PROFILE_ID_ARG)
                        if (previousId == profileId) {
                            navController.popBackStack()
                        }
                    } else {
                        profileViewModel.selectProfile(profileId)
                    }
                },
                onCreateProfile = profileViewModel::createProfile,
                onRenameProfile = profileViewModel::renameProfile,
                onDeleteProfile = profileViewModel::deleteProfile
            )
        }
        composable(
            route = "$SET_LIST_ROUTE/{$PROFILE_ID_ARG}",
            arguments = listOf(navArgument(PROFILE_ID_ARG) { type = NavType.LongType })
        ) { entry ->
            val routeProfileId = entry.arguments?.getLong(PROFILE_ID_ARG)
            val ready = uiState as? ProfileUiState.Ready
            if (ready != null && ready.activeProfileId == routeProfileId) {
                val profile = ready.profiles.find { it.id == routeProfileId }
                if (profile != null) {
                    val setListViewModel: SetListViewModel = viewModel(factory = viewModelFactory)
                    val setListUiState by setListViewModel.uiState.collectAsStateWithLifecycle(
                        minActiveState = Lifecycle.State.RESUMED
                    )
                    SetListScreen(
                        profileName = profile.displayName,
                        uiState = setListUiState,
                        onManageProfiles = {
                            navController.navigate(PROFILES_ROUTE) {
                                launchSingleTop = true
                            }
                        },
                        onCreateSet = {
                            navController.navigate("$CREATE_SET_ROUTE/${profile.id}") {
                                launchSingleTop = true
                            }
                        },
                        onOpenSet = { setId ->
                            navController.navigate("$SET_DETAIL_ROUTE/${profile.id}/$setId") {
                                launchSingleTop = true
                            }
                        },
                        onRetry = setListViewModel::retry
                    )
                }
            }
        }
        composable(
            route = SET_DETAIL_DESTINATION,
            arguments = listOf(
                navArgument(PROFILE_ID_ARG) { type = NavType.LongType },
                navArgument(SET_ID_ARG) { type = NavType.LongType }
            )
        ) { entry ->
            val routeProfileId = entry.arguments?.getLong(PROFILE_ID_ARG)
            val routeSetId = entry.arguments?.getLong(SET_ID_ARG)
            val ready = uiState as? ProfileUiState.Ready
            if (routeProfileId != null && routeSetId != null && routeProfileId == ready?.activeProfileId) {
                val setDetailViewModel: SetDetailViewModel = viewModel(factory = viewModelFactory)
                val setDetailUiState by setDetailViewModel.uiState.collectAsStateWithLifecycle(
                    minActiveState = Lifecycle.State.RESUMED
                )
                val returnToSetList: () -> Unit = {
                    if (navController.currentBackStackEntry == entry) {
                        val popped = if (navController.previousBackStackEntry == null) {
                            false
                        } else {
                            navController.popBackStack()
                        }
                        if (!popped) {
                            navController.navigate("$SET_LIST_ROUTE/$routeProfileId") {
                                popUpTo(navController.graph.id) { inclusive = true }
                            }
                        }
                    }
                }
                if (setDetailUiState == SetDetailUiState.Unavailable) {
                    LaunchedEffect(entry) { returnToSetList() }
                } else {
                    val details = setDetailUiState as? SetDetailUiState.Ready
                    val studyStart = details?.studyStart
                    if (studyStart is StudyStartState.Ready) {
                        LaunchedEffect(entry, studyStart) {
                            setDetailViewModel.consumeStudyStart()
                            if (navController.currentBackStackEntry == entry) {
                                navController.navigate(
                                    "$GRADED_STUDY_ROUTE/$routeProfileId/$routeSetId/${studyStart.mode.name}"
                                ) {
                                    launchSingleTop = true
                                }
                            }
                        }
                    }
                    SetDetailScreen(
                        uiState = setDetailUiState,
                        onBack = returnToSetList,
                        onRetry = setDetailViewModel::retry,
                        onAddCard = {
                            navController.navigate("$CREATE_CARD_ROUTE/$routeProfileId/$routeSetId") {
                                launchSingleTop = true
                            }
                        },
                        onEditSet = {
                            navController.navigate("$EDIT_SET_ROUTE/$routeProfileId/$routeSetId") {
                                launchSingleTop = true
                            }
                        },
                        onEditCard = { cardId ->
                            navController.navigate("$EDIT_CARD_ROUTE/$routeProfileId/$routeSetId/$cardId") {
                                launchSingleTop = true
                            }
                        },
                        onDeleteSet = setDetailViewModel::deleteSet,
                        onStartStudy = { setDetailViewModel.prepareStudy(StudyMode.Study) },
                        onStartReview = { setDetailViewModel.prepareStudy(StudyMode.Review) }
                    )
                }
            }
        }

        composable(
            route = "$GRADED_STUDY_ROUTE/{$PROFILE_ID_ARG}/{$SET_ID_ARG}/{$STUDY_MODE_ARG}",
            arguments = listOf(
                navArgument(PROFILE_ID_ARG) { type = NavType.LongType },
                navArgument(SET_ID_ARG) { type = NavType.LongType },
                navArgument(STUDY_MODE_ARG) { type = NavType.StringType }
            )
        ) { entry ->
            GradedStudyDestination(
                entry = entry,
                profileUiState = uiState,
                navController = navController,
                viewModelFactory = viewModelFactory
            )
        }

        composable(
            route = "$CREATE_SET_ROUTE/{$PROFILE_ID_ARG}",
            arguments = listOf(navArgument(PROFILE_ID_ARG) { type = NavType.LongType })
        ) { entry ->
            EditorDestination(
                entry = entry,
                profileUiState = uiState,
                navController = navController,
                viewModelFactory = viewModelFactory
            )
        }
        composable(
            route = "$EDIT_SET_ROUTE/{$PROFILE_ID_ARG}/{$SET_ID_ARG}",
            arguments = listOf(
                navArgument(PROFILE_ID_ARG) { type = NavType.LongType },
                navArgument(SET_ID_ARG) { type = NavType.LongType }
            )
        ) { entry ->
            EditorDestination(
                entry = entry,
                profileUiState = uiState,
                navController = navController,
                viewModelFactory = viewModelFactory
            )
        }
        composable(
            route = "$CREATE_CARD_ROUTE/{$PROFILE_ID_ARG}/{$CARD_SET_ID_ARG}",
            arguments = listOf(
                navArgument(PROFILE_ID_ARG) { type = NavType.LongType },
                navArgument(CARD_SET_ID_ARG) { type = NavType.LongType }
            )
        ) { entry ->
            EditorDestination(
                entry = entry,
                profileUiState = uiState,
                navController = navController,
                viewModelFactory = viewModelFactory
            )
        }
        composable(
            route = "$EDIT_CARD_ROUTE/{$PROFILE_ID_ARG}/{$CARD_SET_ID_ARG}/{$CARD_ID_ARG}",
            arguments = listOf(
                navArgument(PROFILE_ID_ARG) { type = NavType.LongType },
                navArgument(CARD_SET_ID_ARG) { type = NavType.LongType },
                navArgument(CARD_ID_ARG) { type = NavType.LongType }
            )
        ) { entry ->
            EditorDestination(
                entry = entry,
                profileUiState = uiState,
                navController = navController,
                viewModelFactory = viewModelFactory
            )
        }
    }
}

@Composable
private fun GradedStudyDestination(
    entry: NavBackStackEntry,
    profileUiState: ProfileUiState,
    navController: NavHostController,
    viewModelFactory: ViewModelProvider.Factory
) {
    val activeProfileId = (profileUiState as? ProfileUiState.Ready)?.activeProfileId
    val profileId = entry.arguments?.getLong(PROFILE_ID_ARG)
    val setId = entry.arguments?.getLong(SET_ID_ARG)
    if (profileId == null || profileId != activeProfileId || setId == null) return

    fun returnToSetDetail() {
        if (navController.currentBackStackEntry != entry) return
        val previous = navController.previousBackStackEntry
        val previousArgs = previous?.arguments
        val previousIsOrigin = previous?.destination?.route == SET_DETAIL_DESTINATION &&
            previousArgs != null && previousArgs.getLong(PROFILE_ID_ARG) == profileId &&
            previousArgs.getLong(SET_ID_ARG) == setId
        if (!previousIsOrigin || !navController.popBackStack()) {
            navController.navigate("$SET_DETAIL_ROUTE/$profileId/$setId") {
                popUpTo(entry.destination.id) { inclusive = true }
            }
        }
    }
    val mode = entry.arguments?.getString(STUDY_MODE_ARG)
    if (StudyMode.entries.none { it.name == mode }) {
        LaunchedEffect(entry) { returnToSetDetail() }
        return
    }

    val studyViewModel: GradedStudyViewModel = viewModel(factory = viewModelFactory)
    val studyUiState by studyViewModel.uiState.collectAsStateWithLifecycle()
    when (val state = studyUiState) {
        GradedStudyUiState.Empty, GradedStudyUiState.Closed -> {
            LaunchedEffect(entry, state) { returnToSetDetail() }
        }
        is GradedStudyUiState.Finished -> {
            BackHandler(onBack = ::returnToSetDetail)
            ReviewSummaryScreen(counts = state.counts, onDone = ::returnToSetDetail)
        }
        else -> GradedStudyScreen(
            mode = studyViewModel.mode,
            uiState = state,
            onFlip = studyViewModel::flip,
            onGrade = studyViewModel::rate,
            onRetry = studyViewModel::retry,
            onExit = studyViewModel::finishSession
        )
    }
}

@Composable
private fun EditorDestination(
    entry: NavBackStackEntry,
    profileUiState: ProfileUiState,
    navController: NavHostController,
    viewModelFactory: ViewModelProvider.Factory
) {
    val activeProfileId = (profileUiState as? ProfileUiState.Ready)?.activeProfileId
    val routeProfileId = entry.arguments?.getLong(PROFILE_ID_ARG)
    if (routeProfileId == null || routeProfileId != activeProfileId) return

    val editorViewModel: EditorViewModel = viewModel(factory = viewModelFactory)
    val editorUiState by editorViewModel.uiState.collectAsStateWithLifecycle()
    val returnToSetList: () -> Unit = {
        if (navController.currentBackStackEntry == entry) {
            navController.navigate("$SET_LIST_ROUTE/$routeProfileId") {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }
    val returnToParent: () -> Unit = {
        if (navController.currentBackStackEntry == entry) {
            if (navController.previousBackStackEntry == null) {
                returnToSetList()
            } else {
                val popped = navController.popBackStack()
                if (!popped) {
                    returnToSetList()
                }
            }
        }
    }
    when (editorUiState) {
        EditorUiState.Unavailable -> LaunchedEffect(entry) { returnToSetList() }
        EditorUiState.Finished -> LaunchedEffect(entry) { returnToParent() }
        else -> EditorScreen(
            uiState = editorUiState,
            onRetry = editorViewModel::retry,
            onSave = editorViewModel::save,
            onCancel = returnToParent,
            onDeleteCard = editorViewModel::deleteCard
        )
    }
}
