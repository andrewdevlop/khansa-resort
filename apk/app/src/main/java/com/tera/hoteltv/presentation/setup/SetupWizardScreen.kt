package com.tera.hoteltv.presentation.setup

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tera.hoteltv.presentation.common.FocusableSurface
import com.tera.hoteltv.presentation.theme.AccentGold
import com.tera.hoteltv.presentation.theme.HotelBg
import com.tera.hoteltv.presentation.theme.TextSecondary

private val stepTitles = listOf(
    "Pilih Bahasa", "Login Teknisi", "Konfigurasi Server",
    "Konfigurasi Kamar", "Konfigurasi Device", "Ringkasan & Simpan"
)

@Composable
fun SetupWizardScreen(
    onDone: () -> Unit,
    viewModel: SetupViewModel = hiltViewModel()
) {
    val form by viewModel.form.collectAsStateWithLifecycle()

    LaunchedEffect(form.saved) { if (form.saved) onDone() }

    Box(Modifier.fillMaxSize().background(HotelBg), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 40.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Setup Wizard",
                style = MaterialTheme.typography.titleLarge,
                color = TextSecondary
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "${form.step + 1}/${form.totalSteps} · ${stepTitles[form.step]}",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(20.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (form.step) {
                    0 -> StepLanguage(form, viewModel)
                    1 -> StepLogin(form, viewModel)
                    2 -> StepServer(form, viewModel)
                    3 -> StepRoom(form, viewModel)
                    4 -> StepDevice(form, viewModel)
                    5 -> StepSummary(form)
                }
            }

            Spacer(Modifier.height(30.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                if (form.step > 0) {
                    WizardButton("Kembali", primary = false) { viewModel.back() }
                }
                if (form.step < form.totalSteps - 1) {
                    WizardButton("Lanjut") { viewModel.next() }
                } else {
                    WizardButton("Simpan & Mulai") { viewModel.finish() }
                }
            }
        }
    }
}

@Composable
private fun StepLanguage(form: SetupForm, vm: SetupViewModel) {
    Text("Pilih bahasa aplikasi:", color = TextSecondary, style = MaterialTheme.typography.bodyLarge)
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        SelectChip("Bahasa Indonesia", form.language == "id") { vm.setLanguage("id") }
        SelectChip("English", form.language == "en") { vm.setLanguage("en") }
    }
}

@Composable
private fun StepLogin(form: SetupForm, vm: SetupViewModel) {
    Text("Masuk sebagai teknisi (mock: admin / 123456)", color = TextSecondary, style = MaterialTheme.typography.bodyLarge)
    Field("Username", form.username, vm::setUsername)
    Field("Password / PIN", form.password, vm::setPassword, password = true, number = false)
    form.loginError?.let {
        Text(it, color = Color(0xFFE05B5B), style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun StepServer(form: SetupForm, vm: SetupViewModel) {
    Field("Base URL API", form.baseUrl, vm::setBaseUrl)
    Field("Hotel Code / Property ID", form.hotelCode, vm::setHotelCode)
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        WizardButton("Test Connection", primary = false) { vm.testConnection() }
        val label = when (form.testState) {
            TestState.IDLE -> ""
            TestState.TESTING -> "Menghubungkan…"
            TestState.SUCCESS -> "✓ Terhubung"
        }
        Text(label, color = if (form.testState == TestState.SUCCESS) AccentGold else TextSecondary)
    }
}

@Composable
private fun StepRoom(form: SetupForm, vm: SetupViewModel) {
    Field("Nomor Kamar", form.roomNumber, vm::setRoomNumber, number = true)
    Text("Tipe Kamar:", color = TextSecondary, style = MaterialTheme.typography.bodyLarge)
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        vm.roomTypes.forEach { rt ->
            SelectChip(rt, form.roomType == rt) { vm.setRoomType(rt) }
        }
    }
}

@Composable
private fun StepDevice(form: SetupForm, vm: SetupViewModel) {
    Text("Device ID (auto):", color = TextSecondary, style = MaterialTheme.typography.bodyLarge)
    Text(form.deviceId, color = Color.White, style = MaterialTheme.typography.titleMedium)
    Spacer(Modifier.height(4.dp))
    Field("Nama Device (opsional)", form.deviceName, vm::setDeviceName)
}

@Composable
private fun StepSummary(form: SetupForm) {
    SummaryRow("Bahasa", if (form.language == "id") "Bahasa Indonesia" else "English")
    SummaryRow("Base URL", form.baseUrl)
    SummaryRow("Hotel Code", form.hotelCode.ifBlank { "-" })
    SummaryRow("Nomor Kamar", form.roomNumber.ifBlank { "-" })
    SummaryRow("Tipe Kamar", form.roomType)
    SummaryRow("Device ID", form.deviceId)
    SummaryRow("Nama Device", form.deviceName.ifBlank { "-" })
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth()) {
        Text(label, color = TextSecondary, modifier = Modifier.width(160.dp), style = MaterialTheme.typography.bodyLarge)
        Text(value, color = Color.White, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun Field(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    password: Boolean = false,
    number: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        visualTransformation = if (password) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        keyboardOptions = KeyboardOptions(
            keyboardType = when {
                number -> KeyboardType.Number
                password -> KeyboardType.Password
                else -> KeyboardType.Text
            }
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun SelectChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FocusableSurface(onClick = onClick, modifier = Modifier.height(52.dp)) {
        Box(
            Modifier
                .fillMaxHeight()
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                label,
                color = if (selected) AccentGold else Color.White,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@Composable
private fun WizardButton(label: String, primary: Boolean = true, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (primary) AccentGold else Color(0xFF2A2E38),
            contentColor = if (primary) Color.Black else Color.White
        ),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.height(52.dp).widthIn(min = 150.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
    }
}
