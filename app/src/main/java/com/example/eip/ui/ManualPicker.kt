// v1.1.0 | 2026-12-07 | 產品選單加首次配對引導；高度限制在畫面內、⨉ 永遠可見
//
// changelog:
//   v1.1.0 | 2026-12-07 | 副標下方加橘色總說明（先進配對模式、再到藍牙設定選取），每張產品卡加一行
//                         怎麼進配對模式（筆：開機即自動配對；鍵盤：選 F10–F12 任一鍵後長按 F4）。
//                         選單最高 90% 畫面高、內容可捲動，右上角 ⨉ 不會被擠出畫面。
//   v1.0.0 | 2026-12-04 | 書本圖示隨時顯示在右上角（配對畫面、筆、Flip 鍵盤皆有），
//                         點開列出 eiP USI 2.0 Ultra 與 eiP FlipStand Keyboard 兩張產品卡，
//                         點產品即打開該產品的教學。首次連線自動跳教學的行為不受影響。
package com.example.eip.ui

import android.content.res.Configuration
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.eip.device.R

/** 選單裡的產品。Android 版目前只有這兩款。 */
enum class ManualProduct { PENCIL, FLIP_KEYBOARD }

private val Manual_Border = Color(0xFFDCDCDC)
private val Manual_Secondary = Color(0xFF8E8E93)

/** 右上角的書本圓形按鈕：橘色圓框，與 Flip 畫面原本的「?」同尺寸。 */
@Composable
fun ManualButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(Color.White)
            .border(1.5.dp, EiP_Orange, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painterResource(R.drawable.ic_manual_book),
            contentDescription = stringResource(R.string.manual_open),
            tint = EiP_Orange,
            modifier = Modifier.size(19.dp)
        )
    }
}

/**
 * 「使用說明」產品選單：置中白卡，兩張產品卡（橫向並排、直向上下），右上角 ⨉。
 * 點產品卡即回傳該產品，由呼叫端打開對應的教學。
 */
@Composable
fun ManualPickerDialog(onPick: (ManualProduct) -> Unit, onDismiss: () -> Unit) {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(
            modifier = Modifier
                .fillMaxWidth(if (isLandscape) 0.6f else 0.86f)
                // 最高只到畫面的九成：內容太長時在卡片內捲動，右上角 ⨉ 永遠看得到。
                .heightIn(max = (configuration.screenHeightDp * 0.9f).dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 28.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    stringResource(R.string.manual_title),
                    fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Text_Black, textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(stringResource(R.string.manual_subtitle), fontSize = 15.sp, color = Manual_Secondary, textAlign = TextAlign.Center)
                Spacer(Modifier.height(10.dp))
                // 首次配對的總說明：先讓裝置進配對模式，再到藍牙設定選取。
                Text(
                    stringResource(R.string.manual_pairing_hint),
                    fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium, color = EiP_Orange, textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
                Spacer(Modifier.height(20.dp))

                val pencil: @Composable (Modifier) -> Unit = { m ->
                    ManualProductCard(
                        imageRes = R.drawable.manual_product_pencil,
                        name = "eiP USI 2.0 Ultra",
                        kind = stringResource(R.string.manual_kind_pencil),
                        pairing = stringResource(R.string.manual_pairing_pencil),
                        modifier = m
                    ) { onPick(ManualProduct.PENCIL) }
                }
                val keyboard: @Composable (Modifier) -> Unit = { m ->
                    ManualProductCard(
                        imageRes = R.drawable.manual_product_keyboard,
                        name = "eiP FlipStand Keyboard",
                        kind = stringResource(R.string.manual_kind_keyboard),
                        pairing = stringResource(R.string.manual_pairing_keyboard),
                        modifier = m
                    ) { onPick(ManualProduct.FLIP_KEYBOARD) }
                }
                if (isLandscape) {
                    Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        pencil(Modifier.weight(1f))
                        keyboard(Modifier.weight(1f))
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        pencil(Modifier.fillMaxWidth())
                        keyboard(Modifier.fillMaxWidth())
                    }
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE5E5EA))
                    .clickable(onClick = onDismiss),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Close, contentDescription = stringResource(R.string.manual_close), tint = Manual_Secondary, modifier = Modifier.size(20.dp))
            }
        }
    }
}

/** 一張產品卡：白底細框，產品圖在上、名稱與類別在下，最後一行是怎麼進配對模式。 */
@Composable
private fun ManualProductCard(imageRes: Int, name: String, kind: String, pairing: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(Color.White)
            .border(1.dp, Manual_Border, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painterResource(imageRes),
            contentDescription = null,
            modifier = Modifier.fillMaxWidth().height(170.dp),
            contentScale = ContentScale.Fit
        )
        Spacer(Modifier.height(14.dp))
        Text(name, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = Text_Black, textAlign = TextAlign.Center)
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(kind, fontSize = 14.sp, color = Manual_Secondary)
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Manual_Secondary, modifier = Modifier.size(16.dp))
        }
        Spacer(Modifier.height(10.dp))
        // 怎麼進配對模式：小圖示＋一句話。
        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Default.Info, null, tint = EiP_Orange, modifier = Modifier.padding(top = 1.dp).size(15.dp))
            Text(pairing, fontSize = 12.sp, lineHeight = 17.sp, color = Manual_Secondary)
        }
    }
}
