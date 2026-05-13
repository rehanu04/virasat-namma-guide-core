package com.masterrlabs.virasatnamma.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.masterrlabs.virasatnamma.ui.screens.agent.HeritageAgentScreen
import com.masterrlabs.virasatnamma.ui.screens.agent.HeritageAgentViewModel
import com.masterrlabs.virasatnamma.ui.screens.audio.EchoChamberScreen
import com.masterrlabs.virasatnamma.ui.screens.audio.VoiceGuideScreen
import com.masterrlabs.virasatnamma.ui.screens.compass.WayfinderScreen
import com.masterrlabs.virasatnamma.ui.screens.home.HomeHubScreen
import com.masterrlabs.virasatnamma.ui.screens.login.LoginScreen
import com.masterrlabs.virasatnamma.ui.screens.login.AuthViewModel
import com.masterrlabs.virasatnamma.ui.screens.passport.PassportScreen
import com.masterrlabs.virasatnamma.ui.screens.profile.ProfileScreen
import com.masterrlabs.virasatnamma.ui.screens.scanner.CipherScannerScreen

object VirasatRoutes {
    const val LOGIN = "login"
    const val HOME = "home/{userName}/{userEmail}"
    const val PROFILE = "profile/{userName}/{userEmail}/{stampCount}"
    const val WAYFINDER = "wayfinder" // Simplified for now as it's hardcoded to Bangalore Palace
    const val CIPHER_SCANNER = "cipher_scanner"
    const val VOICE_GUIDE = "voice_guide/{siteId}"
    const val HERITAGE_AGENT = "heritage_agent"
    const val SITE_DETAIL = "site_detail/{siteId}"
    const val PASSPORT = "passport/{userName}/{userEmail}"

    fun homeRoute(name: String, email: String) = "home/$name/$email"
    fun profileRoute(name: String, email: String, stamps: Int) = "profile/$name/$email/$stamps"
    fun siteDetailRoute(id: String) = "site_detail/$id"
    fun passportRoute(name: String, email: String) = "passport/$name/$email"
    fun voiceGuideRoute(siteId: String = "none") = "voice_guide/$siteId"
}

@Composable
fun VirasatNavGraph(navController: NavHostController) {
    NavHost(navController = navController, startDestination = VirasatRoutes.LOGIN) {
        composable(VirasatRoutes.LOGIN) {
            val authViewModel: AuthViewModel = hiltViewModel()
            LoginScreen(
                onLoginSuccess = { name, email -> 
                    authViewModel.saveUser(name, email)
                    navController.navigate(VirasatRoutes.homeRoute(name, email)) { 
                        popUpTo(VirasatRoutes.LOGIN) { inclusive = true } 
                    } 
                },
                onNavigateToSignup = { /* Optional: Navigate to signup if implemented */ }
            )
        }

        composable(VirasatRoutes.HOME) { backEntry ->
            val name = backEntry.arguments?.getString("userName") ?: "Explorer"
            val email = backEntry.arguments?.getString("userEmail") ?: ""
            HomeHubScreen(navController, name, email)
        }

        composable(VirasatRoutes.WAYFINDER) {
            WayfinderScreen(
                onBack = { navController.popBackStack() },
                onViewDetails = { id -> navController.navigate(VirasatRoutes.voiceGuideRoute(id)) }
            )
        }

        composable(VirasatRoutes.HERITAGE_AGENT) {
            val viewModel: HeritageAgentViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsState()
            
            LaunchedEffect(viewModel.navigationEvent) {
                viewModel.navigationEvent.collect { siteId ->
                    navController.navigate(VirasatRoutes.voiceGuideRoute(siteId))
                }
            }

            HeritageAgentScreen(
                messages = uiState.messages,
                isTyping = uiState.isTyping,
                onSendMessage = { viewModel.sendMessage(it) },
                onNavigateToSite = { id -> navController.navigate(VirasatRoutes.voiceGuideRoute(id)) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(VirasatRoutes.PASSPORT) { backEntry ->
            val name = backEntry.arguments?.getString("userName") ?: ""
            val email = backEntry.arguments?.getString("userEmail") ?: ""
            PassportScreen(name, email, onBack = { navController.popBackStack() })
        }

        composable(VirasatRoutes.PROFILE) { backEntry ->
            val name = backEntry.arguments?.getString("userName") ?: ""
            val email = backEntry.arguments?.getString("userEmail") ?: ""
            val stamps = backEntry.arguments?.getString("stampCount")?.toIntOrNull() ?: 0
            ProfileScreen(name, email, stamps) { navController.popBackStack() }
        }

        composable(VirasatRoutes.CIPHER_SCANNER) { 
            CipherScannerScreen(userEmail = "", onScanSuccess = { navController.popBackStack() }, onBack = { navController.popBackStack() }) 
        }

        composable(VirasatRoutes.VOICE_GUIDE) { backEntry ->
            val siteId = backEntry.arguments?.getString("siteId") ?: "none"
            VoiceGuideScreen(
                selectedSiteId = siteId,
                onBack = { navController.popBackStack() }
            )
        }
    }
}