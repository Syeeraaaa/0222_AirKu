package com.example.a0222_airku.view

import android.content.ActivityNotFoundException
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import coil.compose.AsyncImage
import com.example.a0222_airku.R
import com.example.a0222_airku.apiservice.ApiConfig
import com.example.a0222_airku.modeldata.Konstanta
import com.example.a0222_airku.repository.HasilFoto
import com.example.a0222_airku.repository.PenyimpananFoto
import com.example.a0222_airku.uicontroller.route.DestinasiNavigasi
import com.example.a0222_airku.uicontroller.viewmodel.PesanAksi
import com.example.a0222_airku.uicontroller.viewmodel.StatusMuat
import com.example.a0222_airku.uicontroller.viewmodel.millisKeIso
import java.io.File
import java.text.NumberFormat
import java.util.Locale

// ===== Kerangka halaman menu utama: top bar + menu bawah + tombol tambah (opsional) =====
@Composable
fun KerangkaMenu(
    destinasi: DestinasiNavigasi,
    menu: List<ItemMenu>,
    onPilihMenu: (String) -> Unit,
    modifier: Modifier = Modifier,
    tombolTambah: (() -> Unit)? = null,
    konten: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        modifier = modifier,
        topBar = { AirKuTopAppBar(judul = stringResource(destinasi.titleRes), bisaKembali = false) },
        bottomBar = { MenuBawah(menu = menu, ruteAktif = destinasi.route, onPilihMenu = onPilihMenu) },
        floatingActionButton = {
            if (tombolTambah != null) {
                FloatingActionButton(onClick = tombolTambah) {
                    Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.tombol_tambah))
                }
            }
        },
        content = konten,
    )
}

// ===== Isi halaman sesuai status muat (loading / gagal / tidak ditemukan / data) =====
@Composable
fun <T> KontenStatus(
    status: StatusMuat<T>,
    onCobaLagi: () -> Unit,
    modifier: Modifier = Modifier,
    konten: @Composable (T) -> Unit,
) {
    when (status) {
        is StatusMuat.Memuat -> LayarMemuat(modifier = modifier)
        is StatusMuat.Gagal -> LayarGagal(pesan = status.pesan, onCobaLagi = onCobaLagi, modifier = modifier)
        is StatusMuat.TidakDitemukan ->
            LayarGagal(pesan = stringResource(R.string.data_tidak_ditemukan), onCobaLagi = onCobaLagi, modifier = modifier)
        is StatusMuat.Sukses -> konten(status.data)
    }
}

// ===== Tampilan daftar kosong =====
@Composable
fun LayarKosong(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize().padding(dimensionResource(R.dimen.padding_besar)), contentAlignment = Alignment.Center) {
        Text(
            text = stringResource(R.string.data_kosong),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

// ===== Toast setelah aksi (hapus, ubah status, dll.) =====
@Composable
fun TampilkanPesanAksi(pesanAksi: PesanAksi?, onSelesai: () -> Unit) {
    val context = LocalContext.current
    LaunchedEffect(pesanAksi) {
        if (pesanAksi != null) {
            Toast.makeText(context, pesanAksi.pesan ?: context.getString(R.string.error_jaringan), Toast.LENGTH_LONG).show()
            onSelesai()
        }
    }
}

// ===== Kolom pencarian =====
@Composable
fun KolomCari(nilai: String, onNilaiBerubah: (String) -> Unit, petunjuk: String, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = nilai,
        onValueChange = onNilaiBerubah,
        placeholder = { Text(petunjuk) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = stringResource(R.string.cari)) },
        singleLine = true,
        modifier = modifier.fillMaxWidth(),
    )
}

// ===== Baris chip filter. nilai null = "Semua" =====
@Composable
fun BarisFilter(
    opsi: List<Pair<String?, String>>,
    terpilih: String?,
    onPilih: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_kecil)),
    ) {
        opsi.forEach { (nilai, teks) ->
            FilterChip(selected = nilai == terpilih, onClick = { onPilih(nilai) }, label = { Text(teks) })
        }
    }
}

// Opsi filter dengan pilihan "Semua" di depan. Pasangan = (nilai ke backend, teks tampilan)
@Composable
fun opsiDenganSemua(pasangan: List<Pair<String, String>>): List<Pair<String?, String>> =
    listOf<Pair<String?, String>>(null to stringResource(R.string.semua)) + pasangan

// ===== Dropdown pilihan (jenis produk, alamat, produk, hari, dll.) =====
@Composable
fun PilihanDropdown(
    label: String,
    opsi: List<String>,
    terpilih: String?,
    onPilih: (Int) -> Unit,
    modifier: Modifier = Modifier,
    pesanError: String? = null,
    enabled: Boolean = true,
) {
    var terbuka by remember { mutableStateOf(false) }
    Box(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = terpilih.orEmpty(),
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text(label) },
            isError = pesanError != null,
            supportingText = if (pesanError != null) { { Text(pesanError) } } else null,
            trailingIcon = { Icon(Icons.Filled.ArrowDropDown, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
        )
        // lapisan transparan supaya seluruh kolom bisa diketuk
        if (enabled) Box(modifier = Modifier.matchParentSize().clickable { terbuka = true })
        DropdownMenu(expanded = terbuka, onDismissRequest = { terbuka = false }) {
            opsi.forEachIndexed { indeks, teks ->
                DropdownMenuItem(text = { Text(teks) }, onClick = {
                    onPilih(indeks)
                    terbuka = false
                })
            }
        }
    }
}

// ===== Kolom tanggal dengan DatePicker (hasil YYYY-MM-DD) =====
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FieldTanggal(
    nilai: String?,
    label: String,
    onPilih: (String) -> Unit,
    modifier: Modifier = Modifier,
    pesanError: String? = null,
) {
    var tampil by remember { mutableStateOf(false) }
    Box(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = nilai.orEmpty(),
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            isError = pesanError != null,
            supportingText = if (pesanError != null) { { Text(pesanError) } } else null,
            trailingIcon = { Icon(Icons.Filled.DateRange, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Box(modifier = Modifier.matchParentSize().clickable { tampil = true })
    }

    if (tampil) {
        val state = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { tampil = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { onPilih(millisKeIso(it)) }
                    tampil = false
                }) { Text(stringResource(R.string.tombol_ya)) }
            },
            dismissButton = {
                TextButton(onClick = { tampil = false }) { Text(stringResource(R.string.tombol_batal)) }
            },
        ) {
            DatePicker(state = state)
        }
    }
}

// ===== Dialog konfirmasi (sebelum hapus, batal, ubah status) =====
@Composable
fun DialogKonfirmasi(judul: String, pesan: String, onYa: () -> Unit, onBatal: () -> Unit) {
    AlertDialog(
        onDismissRequest = onBatal,
        title = { Text(judul) },
        text = { Text(pesan) },
        confirmButton = { TextButton(onClick = onYa) { Text(stringResource(R.string.tombol_ya)) } },
        dismissButton = { TextButton(onClick = onBatal) { Text(stringResource(R.string.tombol_batal)) } },
    )
}

// ===== Kartu standar =====
@Composable
fun KartuAirKu(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    isi: @Composable ColumnScope.() -> Unit,
) {
    val bentuk = RoundedCornerShape(dimensionResource(R.dimen.sudut_kartu))
    val elevasi = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.elevasi_kartu))
    val isiKartu: @Composable ColumnScope.() -> Unit = {
        Column(
            modifier = Modifier.padding(dimensionResource(R.dimen.padding_sedang)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_kecil)),
            content = isi,
        )
    }
    if (onClick != null) {
        Card(onClick = onClick, modifier = modifier.fillMaxWidth(), shape = bentuk, elevation = elevasi, content = isiKartu)
    } else {
        Card(modifier = modifier.fillMaxWidth(), shape = bentuk, elevation = elevasi, content = isiKartu)
    }
}

// ===== Baris info: label kecil di atas, nilai di bawah =====
@Composable
fun BarisInfo(label: String, nilai: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = nilai, style = MaterialTheme.typography.bodyLarge)
    }
}

// ===== Label status berwarna =====
@Composable
fun LabelStatus(teks: String, warna: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = warna.copy(alpha = TRANSPARANSI_LABEL),
        shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_label)),
    ) {
        Text(
            text = teks,
            color = warna,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(
                horizontal = dimensionResource(R.dimen.padding_kecil),
                vertical = dimensionResource(R.dimen.jarak_kecil),
            ),
        )
    }
}

private const val TRANSPARANSI_LABEL = 0.15f

// Warna label sesuai status pesanan, langganan, produk, atau akun
@Composable
fun warnaStatus(status: String): Color = when (status) {
    Konstanta.MENUNGGU, Konstanta.LANGGANAN_JEDA -> colorResource(R.color.oranye_peringatan)
    Konstanta.DIPROSES -> colorResource(R.color.biru_utama)
    Konstanta.DIANTAR -> colorResource(R.color.toska)
    Konstanta.SELESAI, Konstanta.LANGGANAN_AKTIF, Konstanta.PRODUK_AKTIF -> colorResource(R.color.hijau_sukses)
    Konstanta.DIBATALKAN, Konstanta.LANGGANAN_BERHENTI -> colorResource(R.color.merah_error)
    else -> colorResource(R.color.teks_sekunder)
}

// Teks status "aktif"/"nonaktif" (produk dan akun) dari strings.xml
@Composable
fun teksAktif(status: String): String =
    stringResource(if (status == Konstanta.PRODUK_AKTIF) R.string.status_aktif else R.string.status_nonaktif)

// Pilihan aktif/nonaktif untuk chip
@Composable
fun opsiAktif(): List<Pair<String, String>> = listOf(
    Konstanta.PRODUK_AKTIF to stringResource(R.string.status_aktif),
    Konstanta.PRODUK_NONAKTIF to stringResource(R.string.status_nonaktif),
)

// ===== Format rupiah, mis. Rp12.000 =====
@Composable
fun teksRupiah(angka: Int): String =
    stringResource(R.string.format_rupiah, NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID")).format(angka))

// ===== Foto dari server atau file lokal, dengan gambar pengganti (REQ-FIL-05) =====
@Composable
fun FotoAirKu(namaFile: String?, modifier: Modifier = Modifier, fileLokal: File? = null) {
    val model: Any? = fileLokal ?: namaFile?.let { ApiConfig.urlFoto(it) }
    val bentuk = RoundedCornerShape(dimensionResource(R.dimen.sudut_kartu))
    if (model == null) {
        Box(
            modifier = modifier.clip(bentuk).background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Filled.ShoppingCart, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    } else {
        val pengganti = rememberVectorPainter(Icons.Filled.ShoppingCart)
        AsyncImage(
            model = model,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            placeholder = pengganti,
            error = pengganti,
            modifier = modifier.clip(bentuk),
        )
    }
}

// ===== Pilih foto dari galeri atau kamera, disalin ke penyimpanan lokal (REQ-FIL-01, REQ-FIL-02) =====
@Composable
fun PemilihFoto(
    judul: String,
    fileLokal: File?,
    fotoServer: String?,
    onFotoDipilih: (File) -> Unit,
    onGagal: (Int) -> Unit,
    modifier: Modifier = Modifier,
    pesanError: String? = null,
) {
    val context = LocalContext.current
    val proses: (HasilFoto) -> Unit = { hasil ->
        when (hasil) {
            is HasilFoto.Berhasil -> onFotoDipilih(hasil.file)
            is HasilFoto.Gagal -> onGagal(hasil.pesan)
        }
    }
    val galeri = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) proses(PenyimpananFoto.simpanDariUri(context, uri))
    }
    val kamera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) proses(PenyimpananFoto.simpanDariKamera(context, bitmap))
    }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_kecil))) {
        Text(text = judul, style = MaterialTheme.typography.labelLarge)
        FotoAirKu(
            namaFile = fotoServer,
            fileLokal = fileLokal,
            modifier = Modifier.fillMaxWidth().height(dimensionResource(R.dimen.tinggi_foto_detail)),
        )
        if (pesanError != null) {
            Text(text = pesanError, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_kecil))) {
            OutlinedButton(
                onClick = { galeri.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                modifier = Modifier.weight(1f),
            ) { Text(stringResource(R.string.tombol_galeri)) }
            OutlinedButton(
                onClick = {
                    try {
                        kamera.launch(null)
                    } catch (e: ActivityNotFoundException) {
                        Toast.makeText(context, context.getString(R.string.kamera_tidak_ada), Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.weight(1f),
            ) { Text(stringResource(R.string.tombol_kamera)) }
        }
    }
}