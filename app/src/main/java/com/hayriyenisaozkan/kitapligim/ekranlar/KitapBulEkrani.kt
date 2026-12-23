package com.hayriyenisaozkan.kitapligim.ekranlar

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hayriyenisaozkan.kitapligim.KitapViewModel
import com.hayriyenisaozkan.kitapligim.R
import com.hayriyenisaozkan.kitapligim.ag.AramaDurumu
import com.hayriyenisaozkan.kitapligim.ag.OpenLibraryKitap
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun KitapBulEkrani(viewModel: KitapViewModel, geriDon: () -> Unit) {
    val aramaDurumu by viewModel.aramaDurumu.collectAsStateWithLifecycle()
    val kayitliAnahtarlar by viewModel.tumKayitliAnahtarlar.collectAsStateWithLifecycle()
    var sorgu by remember { mutableStateOf("") }
    var secilenKitap by remember { mutableStateOf<OpenLibraryKitap?>(null) }
    val snackbar = remember { SnackbarHostState() }
    val kapsam = rememberCoroutineScope()
    val turler = viewModel.kitapTurleri.filter { it != "Tumu" }

    secilenKitap?.let { kitap ->
        var tur by remember { mutableStateOf(turler.first()) }
        var sayfaStr by remember { mutableStateOf(kitap.medyanSayfa?.takeIf { it in 1..5000 }?.toString() ?: "") }
        var hata by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { secilenKitap = null },
            title = { Text(stringResource(R.string.kitapliga_ekle)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(kitap.baslik.ifBlank { "İsimsiz" }, fontWeight = FontWeight.Bold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        turler.forEach { t ->
                            FilterChip(selected = tur == t, onClick = { tur = t }, label = { Text(t) })
                        }
                    }
                    OutlinedTextField(
                        value = sayfaStr,
                        onValueChange = { sayfaStr = it; hata = null },
                        label = { Text("Sayfa Sayısı (1-5000)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    if (hata != null) Text(hata ?: "", color = MaterialTheme.colorScheme.error)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val s = sayfaStr.toIntOrNull()
                    if (s == null || s !in 1..5000) {
                        hata = "Sayfa 1-5000 arası olmalı."
                    } else {
                        viewModel.openLibraryKitabiKaydet(kitap, tur, s) { msg ->
                            kapsam.launch { snackbar.showSnackbar(msg) }
                        }
                        secilenKitap = null
                    }
                }) { Text(stringResource(R.string.kaydet)) }
            },
            dismissButton = {
                TextButton(onClick = { secilenKitap = null }) { Text(stringResource(R.string.iptal)) }
            }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.kitap_bul)) },
                navigationIcon = {
                    IconButton(onClick = geriDon) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri")
                    }
                }
            )
        }
    ) { pad ->
        Column(Modifier.fillMaxSize().padding(pad).padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = sorgu,
                    onValueChange = { sorgu = it },
                    label = { Text("Kitap veya yazar (en az 2 harf)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(onClick = { viewModel.openLibraryAra(sorgu) }) {
                    Icon(Icons.Default.Search, contentDescription = null)
                    Text(" " + stringResource(R.string.ara))
                }
            }
            Spacer(Modifier.height(16.dp))
            when (val d = aramaDurumu) {
                is AramaDurumu.Bekliyor -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Aramak için yukarıya yazıp Ara'ya basın.")
                }
                is AramaDurumu.Yukleniyor -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                is AramaDurumu.Hata -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(d.mesaj, color = MaterialTheme.colorScheme.error)
                }
                is AramaDurumu.Basarili -> {
                    if (d.sonuclar.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Sonuç bulunamadı.")
                        }
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(d.sonuclar) { kitap ->
                                val varMi = kitap.anahtar.isNotBlank() && kayitliAnahtarlar.contains(kitap.anahtar)
                                Card(Modifier.fillMaxWidth()) {
                                    Column(Modifier.padding(14.dp)) {
                                        Text(kitap.baslik.ifBlank { "İsimsiz" }, fontWeight = FontWeight.Bold)
                                        Text("Yazar: ${kitap.yazarlar.joinToString(", ").ifBlank { "Bilinmiyor" }}")
                                        if (kitap.ilkYayinYili != null) Text("Yıl: ${kitap.ilkYayinYili}")
                                        Spacer(Modifier.height(8.dp))
                                        if (varMi) {
                                            OutlinedButton(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth()) {
                                                Text(stringResource(R.string.kitapliginda))
                                            }
                                        } else {
                                            Button(onClick = { secilenKitap = kitap }, modifier = Modifier.fillMaxWidth()) {
                                                Text(stringResource(R.string.kitapliga_ekle))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
