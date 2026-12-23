package com.hayriyenisaozkan.kitapligim.ekranlar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.hayriyenisaozkan.kitapligim.KitapViewModel
import com.hayriyenisaozkan.kitapligim.R
import com.hayriyenisaozkan.kitapligim.veri.KitapKaydi

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EkleEkrani(
    viewModel: KitapViewModel,
    geriDon: () -> Unit
) {
    val turler = viewModel.kitapTurleri.filter { it != "Tumu" }

    var kitapAdi by remember { mutableStateOf("") }
    var yazarAdi by remember { mutableStateOf("") }
    var seciliTur by remember { mutableStateOf(turler.first()) }
    var sayfaSayisiMetni by remember { mutableStateOf("") }
    var hataMesaji by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(id = R.string.kitap_ekle)) },
                navigationIcon = {
                    IconButton(onClick = geriDon) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri")
                    }
                }
            )
        }
    ) { icBosluk ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(icBosluk)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = kitapAdi,
                onValueChange = {
                    kitapAdi = it
                    hataMesaji = null
                },
                label = { Text("Kitap Adı") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = yazarAdi,
                onValueChange = {
                    yazarAdi = it
                    hataMesaji = null
                },
                label = { Text("Yazar Adı") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text(text = "Tür Seçin:", style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                turler.forEach { tur ->
                    FilterChip(
                        selected = seciliTur == tur,
                        onClick = { seciliTur = tur },
                        label = { Text(tur) }
                    )
                }
            }

            OutlinedTextField(
                value = sayfaSayisiMetni,
                onValueChange = {
                    sayfaSayisiMetni = it
                    hataMesaji = null
                },
                label = { Text("Toplam Sayfa Sayısı (1 - 5000)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (hataMesaji != null) {
                Text(
                    text = hataMesaji ?: "",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Button(
                onClick = {
                    val sayfa = sayfaSayisiMetni.toIntOrNull()
                    when {
                        kitapAdi.isBlank() -> hataMesaji = "Kitap adı boş bırakılamaz."
                        yazarAdi.isBlank() -> hataMesaji = "Yazar adı boş bırakılamaz."
                        sayfa == null || sayfa < 1 || sayfa > 5000 ->
                            hataMesaji = "Sayfa sayısı 1 ile 5000 arasında olmalıdır."
                        else -> {
                            viewModel.kitapEkle(
                                KitapKaydi(
                                    ad = kitapAdi.trim(),
                                    yazar = yazarAdi.trim(),
                                    tur = seciliTur,
                                    sayfaSayisi = sayfa
                                )
                            )
                            geriDon()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = stringResource(id = R.string.kaydet))
            }
        }
    }
}
