package com.example.killbill

import android.os.Bundle
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.killbill.ui.breakdown.ReceiptBreakdownScreen
import com.example.killbill.ui.breakdown.ReceiptBreakdownViewModel
import com.example.killbill.ui.confirmation.ConfirmationScreen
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

    NavHost(navController = navController, startDestination = "new_session") {
        composable("new_session") {
            val viewModel: NewSessionViewModel = viewModel(factory = NewSessionViewModel.Factory)
            NewSessionScreen(
                onStartSession = { payer ->
                    navController.navigate("scan_receipt/$payer")
                },
                onManageItems = { navController.navigate("saved_items") },
                viewModel = viewModel
            )
        }
        composable(
            route = "scan_receipt/{payer}",
            arguments = listOf(navArgument("payer") { type = NavType.StringType })
        ) {
            val payer = it.arguments?.getString("payer") ?: ""
            val scope = rememberCoroutineScope()
            ScanReceiptScreen(
                onImageCropped = { uri ->
                    scope.launch {
                        for(i in 2..4) {
                            scanViewModel.getRecognizedText(uri, i/10f)
                        }
                        
                        val ocrText = scanViewModel.getRecognizedText(uri, 0.3f)
                        val encodedOcrText = Uri.encode(ocrText)
                        navController.navigate("receipt_breakdown/$payer/$encodedOcrText") {
                            popUpTo("scan_receipt/{payer}") { inclusive = true }
                        }
                    }
                },
                onCancelled = {
                    navController.popBackStack()
                }
            )
        }
        composable(
            route = "receipt_breakdown/{payer}/{ocrText}",
            arguments = listOf(
                navArgument("payer") { type = NavType.StringType },
                navArgument("ocrText") { type = NavType.StringType }
            )
        ) {
            val payer = it.arguments?.getString("payer") ?: ""
            val ocrText = it.arguments?.getString("ocrText") ?: ""
            val breakdownViewModel: ReceiptBreakdownViewModel = viewModel(factory = ReceiptBreakdownViewModel.Factory)
            ReceiptBreakdownScreen(
                payer = payer,
                viewModel = breakdownViewModel,
                ocrText = ocrText,
                onConfirm = { items, splits, total ->
                    breakdownViewModel.saveSplits()
                    val itemsJson = Uri.encode(Json.encodeToString(items))
                    val splitsJson = Uri.encode(Json.encodeToString(splits))
                    navController.navigate("confirmation_screen/$payer/$itemsJson/$splitsJson/$total")
                }
            )
        }
        composable(
            route = "confirmation_screen/{payer}/{items}/{splits}/{total}",
            arguments = listOf(
                navArgument("payer") { type = NavType.StringType },
                navArgument("items") { type = NavType.StringType },
                navArgument("splits") { type = NavType.StringType },
                navArgument("total") { type = NavType.FloatType }
            )
        ) {
            val payer = it.arguments?.getString("payer") ?: ""
            ConfirmationScreen(
                payer = payer,
                onScanNext = {
                    navController.navigate("scan_receipt/$payer") {
                        popUpTo("new_session")
                    }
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
    }
}

@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    KillBillTheme {
        KillBillApp()
    }
}
