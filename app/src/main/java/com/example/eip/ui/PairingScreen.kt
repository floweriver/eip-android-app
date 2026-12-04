// v1.0.0 | 2026-12-04 | 初版：尚未連線時的配對頁
//
// changelog:
//   v1.0.0 | 2026-12-04 | 自 DebugScreen.DeviceScannerOverlay 改寫：藍牙標誌與標題、已配對裝置清單、
//                         「讓產品進入藍牙配對模式」引導卡（筆、鍵盤各一；繁中版只顯示鍵盤）、
//                         放大的「查看使用說明」按鈕、藍牙設定。文案改為字串資源（繁中／英／日）。
package com.example.eip.ui

import android.content.Intent
import android.content.res.Configuration
import android.provider.Settings
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.booleanResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eip.device.R
import com.example.eip.ble.BleDevice
import com.example.eip.ble.BluetoothViewModel
import com.example.eip.ble.DeviceConnectionState

private val Pairing_Border = Color(0xFFDCDCDC)
private val Pairing_Secondary = Color(0xFF8E8E93)

/**
 * 尚未連上任何裝置時的畫面。
 * 由上到下：藍牙標誌與標題、已配對裝置清單、配對引導卡、使用說明大按鈕、藍牙設定。
 * 整頁可捲動，直向的小平板也放得下。
 */
@Composable
fun PairingScreen(devices: List<BleDevice>, viewModel: BluetoothViewModel, onShowManual: () -> Unit) {
    val context = LocalContext.current
    val isEmpty = devices.isEmpty()
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    // 該語言未販售觸控筆時（目前為繁中）只顯示鍵盤的引導卡。
    val showPencil = booleanResource(R.bool.manual_show_pencil)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 40.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(painterResource(R.drawable.bluetoothlogo), contentDescription = null, modifier = Modifier.size(80.dp))
        Spacer(Modifier.height(20.dp))
        Text(
            stringResource(if (isEmpty) R.string.pairing_title_pair else R.string.pairing_title_connect),
            fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Text_Black, textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(10.dp))
        Text(
            stringResource(if (isEmpty) R.string.pairing_subtitle_empty else R.string.pairing_subtitle_found),
            fontSize = 14.sp, color = Text_LightGray, textAlign = TextAlign.Center, lineHeight = 20.sp
        )

        // 已配對裝置清單
        if (!isEmpty) {
            Spacer(Modifier.height(28.dp))
            Column(
                modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                devices.forEach { device -> PairingDeviceRow(device) { viewModel.connect(device) } }
            }
        }

        // 配對引導
        Spacer(Modifier.height(36.dp))
        Text(
            stringResource(R.string.pairing_guide_title),
            fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Text_Black, textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(14.dp))
        val pencilCard: @Composable (Modifier) -> Unit = { m ->
            PairingGuideCard(
                imageRes = R.drawable.manual_product_pencil,
                name = "eiP USI 2.0 Ultra",
                steps = listOf(
                    stringResource(R.string.pairing_pen_step1),
                    stringResource(R.string.pairing_pen_step2),
                    stringResource(R.string.pairing_pen_step3)
                ),
                modifier = m
            )
        }
        val keyboardCard: @Composable (Modifier) -> Unit = { m ->
            PairingGuideCard(
                imageRes = R.drawable.manual_product_keyboard,
                name = "eiP FlipStand Keyboard",
                steps = listOf(
                    stringResource(R.string.pairing_kb_step1),
                    stringResource(R.string.pairing_kb_step2),
                    stringResource(R.string.pairing_kb_step3)
                ),
                modifier = m
            )
        }
        Column(modifier = Modifier.widthIn(max = if (isLandscape && showPencil) 880.dp else 560.dp).fillMaxWidth()) {
            if (isLandscape && showPencil) {
                Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    pencilCard(Modifier.weight(1f))
                    keyboardCard(Modifier.weight(1f))
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (showPencil) pencilCard(Modifier.fillMaxWidth())
                    keyboardCard(Modifier.fillMaxWidth())
                }
            }
        }

        // 使用說明（放大）與藍牙設定
        Spacer(Modifier.height(28.dp))
        Column(
            modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OutlinedButton(
                onClick = onShowManual,
                modifier = Modifier.height(56.dp).fillMaxWidth(),
                border = BorderStroke(1.5.dp, EiP_Orange),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, contentColor = EiP_Orange),
                shape = RoundedCornerShape(28.dp)
            ) {
                Icon(painterResource(R.drawable.ic_manual_book), null, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(10.dp))
                Text(stringResource(R.string.pairing_manual_button), fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = { context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS)) },
                modifier = Modifier.height(48.dp).fillMaxWidth(),
                border = BorderStroke(1.5.dp, if (isEmpty) EiP_Orange else Color.LightGray.copy(alpha = 0.5f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = if (isEmpty) EiP_Orange else Text_LightGray),
                shape = RoundedCornerShape(24.dp)
            ) {
                Icon(Icons.Default.Settings, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.pairing_bluetooth_settings), fontWeight = FontWeight.Bold)
            }
        }
    }
}

/** 已配對裝置一列：名稱＋右側「連線／連線中／離線」。 */
@Composable
private fun PairingDeviceRow(device: BleDevice, onConnect: () -> Unit) {
    val isConnecting = device.connectionState == DeviceConnectionState.CONNECTING
    val canConnect = device.isNearby && !isConnecting
    Card(
        modifier = Modifier.fillMaxWidth().clickable(enabled = canConnect, onClick = onConnect),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                device.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.weight(1f),
                color = if (device.isNearby) Text_Black else Text_LightGray
            )
            Text(
                stringResource(
                    when {
                        isConnecting -> R.string.pairing_connecting
                        !device.isNearby -> R.string.pairing_offline
                        else -> R.string.pairing_connect
                    }
                ),
                color = if (canConnect) EiP_Orange else Text_LightGray, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp
            )
        }
    }
}

/** 一張配對引導卡：左邊產品圖，右邊產品名與三個編號步驟。 */
@Composable
private fun PairingGuideCard(@DrawableRes imageRes: Int, name: String, steps: List<String>, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = modifier
            .clip(shape)
            .background(Color.White)
            .border(1.dp, Pairing_Border, shape)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Image(
            painterResource(imageRes), contentDescription = null,
            modifier = Modifier.size(width = 110.dp, height = 110.dp), contentScale = ContentScale.Fit
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Text_Black)
            steps.forEachIndexed { i, step ->
                Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier.padding(top = 1.dp).size(20.dp).background(EiP_Orange, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("${i + 1}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Text(step, fontSize = 14.sp, lineHeight = 20.sp, color = Text_Black, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
