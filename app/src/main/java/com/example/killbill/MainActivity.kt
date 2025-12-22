package com.example.killbill

import android.os.Bundle
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.killbill.ui.breakdown.ReceiptBreakdownScreen
import com.example.killbill.ui.breakdown.ReceiptBreakdownViewModel
import com.example.killbill.ui.confirmation.ConfirmationScreen
import com.example.killbill.ui.history.SessionHistoryScreen
import com.example.killbill.ui.newsession.NewSessionScreen
import com.example.killbill.ui.newsession.NewSessionViewModel
import com.example.killbill.ui.saveditems.SavedItemsScreen
import com.example.killbill.ui.scan.ScanReceiptScreen
import com.example.killbill.ui.scan.ScanViewModel
import com.example.killbill.ui.theme.KillBillTheme
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent {
            KillBillTheme {
                // A surface container using the 'background' color from the theme
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    KillBillApp()
                }
            }
        }
    }
}

@Composable
fun KillBillApp() {
    val navController = rememberNavController()
    val scanViewModel: ScanViewModel = viewModel()
    val newSessionViewModel: NewSessionViewModel = viewModel(factory = NewSessionViewModel.Factory)
    val scope = rememberCoroutineScope()

    NavHost(
        navController = navController,
        startDestination = "new_session",
        modifier = Modifier.safeDrawingPadding()
    ) {
        composable("new_session") {
            NewSessionScreen(
                onStartSession = { payer ->
                    scope.launch {
                        val sessionId = newSessionViewModel.createSession(payer)
                        navController.navigate("scan_receipt/$payer/$sessionId")
                    }
                },
                onManageItems = { navController.navigate("saved_items") },
                onShowHistory = { navController.navigate("session_history") },
                viewModel = newSessionViewModel
            )
        }
        composable(
            route = "scan_receipt/{payer}/{sessionId}",
            arguments = listOf(
                navArgument("payer") { type = NavType.StringType },
                navArgument("sessionId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val payer = backStackEntry.arguments?.getString("payer") ?: ""
            val sessionId = backStackEntry.arguments?.getLong("sessionId") ?: 0L
            ScanReceiptScreen(
                onImageCropped = { uri ->
                    scope.launch {
                        val ocrText = scanViewModel.getRecognizedText(uri, 0.3f)
                        val encodedOcrText = Uri.encode(ocrText)
                        navController.navigate("receipt_breakdown/$payer/$encodedOcrText/$sessionId")
                    }
                },
                onCancelled = {
                    navController.popBackStack()
                }
            )
        }
        composable(
            route = "receipt_breakdown/{payer}/{ocrText}/{sessionId}",
            arguments = listOf(
                navArgument("payer") { type = NavType.StringType },
                navArgument("ocrText") { type = NavType.StringType },
                navArgument("sessionId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val payer = backStackEntry.arguments?.getString("payer") ?: ""
            val ocrText = backStackEntry.arguments?.getString("ocrText") ?: ""
            val sessionId = backStackEntry.arguments?.getLong("sessionId") ?: 0L
            val breakdownViewModel: ReceiptBreakdownViewModel = viewModel(factory = ReceiptBreakdownViewModel.Factory)
            ReceiptBreakdownScreen(
                payer = payer,
                viewModel = breakdownViewModel,
                ocrText = ocrText,
                onConfirm = { items, splits, total ->
                    breakdownViewModel.saveSplits()
                    val itemsJson = Uri.encode(Json.encodeToString(items))
                    val splitsJson = Uri.encode(Json.encodeToString(splits))
                    navController.navigate("confirmation_screen/$payer/$itemsJson/$splitsJson/$total/$sessionId")
                }
            )
        }
        composable(
            route = "confirmation_screen/{payer}/{items}/{splits}/{total}/{sessionId}",
            arguments = listOf(
                navArgument("payer") { type = NavType.StringType },
                navArgument("items") { type = NavType.StringType },
                navArgument("splits") { type = NavType.StringType },
                navArgument("total") { type = NavType.FloatType },
                navArgument("sessionId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val payer = backStackEntry.arguments?.getString("payer") ?: ""
            val sessionId = backStackEntry.arguments?.getLong("sessionId") ?: 0L
            ConfirmationScreen(
                payer = payer,
                onScanNext = {
                    navController.navigate("scan_receipt/$payer/$sessionId")
                },
                onFinish = {
                    navController.navigate("new_session") {
                        popUpTo("new_session") { inclusive = true }
                    }
                }
            )
        }
        composable("saved_items") {
            SavedItemsScreen()
        }
        composable("session_history") {
             SessionHistoryScreen(
                onContinueSession = { sessionId, payer ->
                    navController.navigate("scan_receipt/$payer/$sessionId") {
                        popUpTo("new_session")
                    }
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    KillBillTheme {
        KillBillApp()
    }
}
