package com.hayriyenisaozkan.kitapligim.ekranlar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hayriyenisaozkan.kitapligim.KitapViewModel
import com.hayriyenisaozkan.kitapligim.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetayEkrani(
    kitapId: Int,
    viewModel: KitapViewModel,
    geriDon: () -> Unit
) {
    val durum by viewModel.listeDurumu.collectAsStateWithLifecycle()
    val kitap = durum.kitaplar.find { it.id == kitapId }

    var silmeOnayiGoster by remember { mutableStateOf(false) }

    if (kitap == null) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(text = stringResource(id = R.string.kitap_detayi)) },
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
            ) {
                Text(text = "Kitap kaydı bulunamadı.")
            }
        }
        return
    }

    var okunanMetin by remember(kitap.id) { mutableStateOf(kitap.okunanSayfa.toString()) }
    var seciliPuan by remember(kitap.id) { mutableStateOf(kitap.puan) }
    var hataMesaji by remember { mutableStateOf<String?>(null) }

    if (silmeOnayiGoster) {
        AlertDialog(
            onDismissRequest = { silmeOnayiGoster = false },
            title = { Text(text = stringResource(id = R.string.sil_onay_baslik)) },
            text = { Text(text = stringResource(id = R.string.sil_onay_mesaj)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        silmeOnayiGoster = false
                        viewModel.kitapSil(kitap)
                        geriDon()
                    }
                ) {
                    Text(
                        text = stringResource(id = R.string.sil),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { silmeOnayiGoster = false }) {
                    Text(text = stringResource(id = R.string.iptal))
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(id = R.string.kitap_detayi)) },
                navigationIcon = {
                    IconButton(onClick = geriDon) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri")
                    }
                },
                actions = {
                    IconButton(onClick = { silmeOnayiGoster = true }) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = stringResource(id = R.string.sil),
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            )
        }
    ) { icBosluk ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(icBosluk)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = kitap.ad,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Yazar: ${kitap.yazar}",
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = "Tür: ${kitap.tur} • Toplam: ${kitap.sayfaSayisi} sayfa",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = okunanMetin,
                onValueChange = {
                    okunanMetin = it
                    hataMesaji = null
                },
                label = { Text("Okunan Sayfa (0 - ${kitap.sayfaSayisi})") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "Puanınız:",
                style = MaterialTheme.typography.titleSmall
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                (1..5).forEach { yildiz ->
                    FilterChip(
                        selected = seciliPuan == yildiz,
                        onClick = {
                            seciliPuan = if (seciliPuan == yildiz) null else yildiz
                        },
                        label = { Text("$yildiz ★") }
                    )
                }
            }

            if (hataMesaji != null) {
                Text(
                    text = hataMesaji ?: "",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Button(
                onClick = {
                    val yeniOkunan = okunanMetin.toIntOrNull()
                    if (yeniOkunan == null || yeniOkunan < 0 || yeniOkunan > kitap.sayfaSayisi) {
                        hataMesaji = "Okunan sayfa 0 ile ${kitap.sayfaSayisi} arasında olmalıdır."
                    } else {
                        viewModel.kitapGuncelle(
                            kitap.copy(
                                okunanSayfa = yeniOkunan,
                                puan = seciliPuan
                            )
                        )
                        geriDon()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = stringResource(id = R.string.kaydet))
            }
        }
    }
}
