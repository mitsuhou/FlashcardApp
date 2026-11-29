package com.example.flashcardapp.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.flashcardapp.AppViewModelFactory
import com.example.flashcardapp.R
import com.example.flashcardapp.ui.profile.ProfileScreen
import com.example.flashcardapp.ui.profile.ProfileUiState
import com.example.flashcardapp.ui.profile.ProfileViewModel
import com.example.flashcardapp.ui.theme.FlashcardAppTheme

private const val PROFILES_ROUTE = "profiles"
private const val SET_LIST_ROUTE = "set_list"
private const val PROFILE_ID_ARG = "profileId"

@Composable
fun FlashcardNavHost(
    modifier: Modifier = Modifier,
    profileViewModel: ProfileViewModel = viewModel(factory = AppViewModelFactory.Factory),
    navController: NavHostController = rememberNavController()
) {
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
                    SetListPlaceholder(
                        profileName = profile.displayName,
                        onManageProfiles = {
                            navController.navigate(PROFILES_ROUTE) {
                                launchSingleTop = true
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SetListPlaceholder(profileName: String, onManageProfiles: () -> Unit) {
    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(R.string.set_list_title),
                style = MaterialTheme.typography.headlineMedium
            )
            Text(stringResource(R.string.set_list_active_profile, profileName))
            Button(onClick = onManageProfiles) {
                Text(stringResource(R.string.set_list_manage_profiles))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SetListPlaceholderPreview() {
    FlashcardAppTheme {
        SetListPlaceholder(profileName = "Linh", onManageProfiles = {})
    }
}
