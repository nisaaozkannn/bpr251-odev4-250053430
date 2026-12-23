package com.hayriyenisaozkan.kitapligim

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.hayriyenisaozkan.kitapligim.ekranlar.DetayEkrani
import com.hayriyenisaozkan.kitapligim.ekranlar.EkleEkrani
import com.hayriyenisaozkan.kitapligim.ekranlar.KitapBulEkrani
import com.hayriyenisaozkan.kitapligim.ekranlar.ListeEkrani

@Composable
fun KitapligimNavHost() {
    val navController = rememberNavController()
    val viewModel: KitapViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = ListeRota
    ) {
        composable<ListeRota> {
            ListeEkrani(
                viewModel = viewModel,
                detayaGit = { kitapId -> navController.navigate(DetayRota(kitapId)) },
                ekleyeGit = { navController.navigate(EkleRota) },
                kitapBulaGit = { navController.navigate(KitapBulRota) }
            )
        }

        composable<DetayRota> { geriGiris ->
            val rota = geriGiris.toRoute<DetayRota>()
            DetayEkrani(
                kitapId = rota.kitapId,
                viewModel = viewModel,
                geriDon = { navController.popBackStack() }
            )
        }

        composable<EkleRota> {
            EkleEkrani(
                viewModel = viewModel,
                geriDon = { navController.popBackStack() }
            )
        }

        composable<KitapBulRota> {
            KitapBulEkrani(
                viewModel = viewModel,
                geriDon = { navController.popBackStack() }
            )
        }
    }
}
