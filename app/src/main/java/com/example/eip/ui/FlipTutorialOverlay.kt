// v1.2.3 | 2026-12-17 | L-011 橫向文字距卡片上緣約 4 公分、直向距圖片約 0.8 公分；L-012 翻頁預先組成相鄰頁、圖片背景解碼
//
// changelog:
//   v1.2.3 | 2026-12-17 | L-011：直向文字距圖片區改為約 0.8 公分。
//   v1.2.2 | 2026-12-17 | L-011：橫向文字距卡片上緣約 4 公分；直向文字距圖片區約 2 公分。
//   v1.2.1 | 2026-12-17 | L-011：橫向文字上邊距加大到約 2 公分（與 iOS 版一致）。
//   v1.2.0 | 2026-12-16 | L-011：橫向文字欄改為靠上、固定上邊距，五頁標題與內文起點一致，
//                         不再因行數多寡整塊上下跳動（直向原本就靠上，未動）。
//                         L-012：HorizontalPager 預先組成左右各一頁；五張教學圖在顯示教學時
//                         先於背景執行緒解碼並快取，不再於手指開始滑動那一幀在主執行緒解碼。
//   v1.1.0 | 2026-12-07 | 教學圖改用設計定稿（1000×800 單一構圖，直橫共用一張），移除 -land 橫向變體。
//   v1.0.1 | 2026-12-04 | 第 1 頁改為數字 1～5 編號；第 5 點文案改為「充電線在鍵盤背面，將線接在裝置上也能直接使用鍵盤」。
//   v1.0.0 | 2026-11-27 | 自 iOS 版 FlipTutorialManager / FlipTutorialView 移植。
//                         五頁：認識鍵盤、依系統切換模式、Type-C 有線、設定快捷鍵、休眠時間。
//                         版面比照觸控筆的 TutorialOverlay（置中白卡＋半透明遮罩、橘色按鈕），
//                         但標題置中、說明拆成條列短句左對齊、每頁右上角可關閉。
package com.example.eip.ui

import android.content.Context
import android.content.res.Configuration
import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eip.device.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// --- 「只跳一次」的持久化旗標（與觸控筆教學分開記，兩種產品各看一次）---
private const val KEY_HAS_SEEN_FLIP_TUTORIAL = "has_seen_flip_tutorial"

fun hasSeenFlipTutorial(context: Context): Boolean =
    context.getSharedPreferences("eip_prefs", Context.MODE_PRIVATE)
        .getBoolean(KEY_HAS_SEEN_FLIP_TUTORIAL, false)

fun markFlipTutorialSeen(context: Context) {
    context.getSharedPreferences("eip_prefs", Context.MODE_PRIVATE)
        .edit().putBoolean(KEY_HAS_SEEN_FLIP_TUTORIAL, true).apply()
}

/** 教學頁數。增減頁數只需改這裡與字串資源，圖片依此自動索引。 */
private const val FLIP_TUTORIAL_PAGES = 5

private val TutorialOrange = Color(0xFFF5A623)
private val TutorialImageBg = Color(0xFFF5F5F5)
private val TutorialSubtitle = Color(0xFF8A8A8E)

/**
 * 文字區的固定上邊距。10～11 吋平板上 108dp 約 2 公分。
 * 橫向：欄位本身 24dp 內距 + 192dp，合計 216dp ≈ 4 公分（距卡片上緣）。
 * 直向：圖片下方欄位 16dp 內距 + 28dp，合計 44dp ≈ 0.8 公分（距圖片區下緣）。
 * 五頁共用同一個值，標題起點才會一致。
 */
private val LANDSCAPE_TEXT_TOP_OFFSET = 192.dp
private val PORTRAIT_TEXT_TOP_OFFSET = 28.dp

private fun pageTitleRes(page: Int): Int = when (page) {
    0 -> R.string.flip_tutorial_page1_title
    1 -> R.string.flip_tutorial_page2_title
    2 -> R.string.flip_tutorial_page3_title
    3 -> R.string.flip_tutorial_page4_title
    else -> R.string.flip_tutorial_page5_title
}

private fun pageDescriptionRes(page: Int): Int = when (page) {
    0 -> R.string.flip_tutorial_page1_description
    1 -> R.string.flip_tutorial_page2_description
    2 -> R.string.flip_tutorial_page3_description
    3 -> R.string.flip_tutorial_page4_description
    else -> R.string.flip_tutorial_page5_description
}

/**
 * 圖片資源名稱 `flip_tutorial_{頁碼}`。語言交給資源系統挑：
 * drawable-zh-rTW-nodpi / drawable-ja-nodpi / drawable-nodpi（英文）。
 * 設計定稿為 5:4 單一構圖，直向、橫向共用同一張，不再分 -land 變體。
 */
private fun pageImageName(page: Int): String = "flip_tutorial_${page + 1}"

/**
 * 第一次連上 eiP Flip Keyboard 時顯示的教學（置中白卡 + 半透明遮罩）。
 * 五頁以 HorizontalPager 左右滑動；每頁右上角都有 ⨉，不必翻到最後一頁才能關。
 */
@Composable
fun FlipTutorialOverlay(onFinish: () -> Unit) {
    val pagerState = rememberPagerState(pageCount = { FLIP_TUTORIAL_PAGES })
    val scope = rememberCoroutineScope()
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val images = rememberFlipTutorialImages()

    // 半透明遮罩，攔截點擊避免穿透到底下 UI。刻意不做「點背景關閉」——誤觸關掉反而要從頭找。
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.5f))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(if (isLandscape) 0.9f else 0.88f)
                .fillMaxHeight(if (isLandscape) 0.9f else 0.84f)
                .clip(RoundedCornerShape(28.dp))
                .background(Color.White)
        ) {
            // 左右各預先組成一頁：翻頁時下一頁已經在那裡，不必在手指開始滑的那一幀才組成。
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                beyondViewportPageCount = 1
            ) { page ->
                val controls: @Composable (fill: Boolean) -> Unit = { fill ->
                    FlipTutorialControls(
                        page = page,
                        fill = fill,
                        onSkip = onFinish,
                        onPrev = { scope.launch { pagerState.animateScrollToPage(page - 1) } },
                        onNext = {
                            if (page == FLIP_TUTORIAL_PAGES - 1) onFinish()
                            else scope.launch { pagerState.animateScrollToPage(page + 1) }
                        }
                    )
                }
                if (isLandscape) FlipLandscapePage(page, images, controls) else FlipPortraitPage(page, images, controls)
            }

            // 每一頁右上角都能關閉。
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE5E5EA))
                    .clickable(onClick = onFinish),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = stringResource(R.string.flip_tutorial_close),
                    tint = TutorialSubtitle,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

/** 直向：圖片在上（約 55% 高）、文案在下（距圖片區約 0.8 公分），指示點與按鈕收底部。 */
@Composable
private fun FlipPortraitPage(page: Int, images: Map<Int, ImageBitmap>, controls: @Composable (fill: Boolean) -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(55f)
                .background(TutorialImageBg),
            contentAlignment = Alignment.Center
        ) {
            FlipTutorialImage(page, images, modifier = Modifier.fillMaxSize().padding(12.dp))
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(45f)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(top = PORTRAIT_TEXT_TOP_OFFSET),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                FlipTutorialText(page)
            }
            Spacer(Modifier.height(12.dp))
            FlipTutorialDots(page, Modifier.fillMaxWidth(), Arrangement.Center)
            Spacer(Modifier.height(14.dp))
            controls(true)
        }
    }
}

/**
 * 橫向：文案在左、圖片在右填滿。
 * 文字欄靠上、固定上邊距，五頁的標題與內文都從同一個高度開始；
 * 之前整塊垂直置中，行數多的頁整塊往上移，翻頁時標題跳來跳去（L-011）。
 */
@Composable
private fun FlipLandscapePage(page: Int, images: Map<Int, ImageBitmap>, controls: @Composable (fill: Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(start = 32.dp, end = 20.dp, top = 24.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(top = LANDSCAPE_TEXT_TOP_OFFSET),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                FlipTutorialText(page)
            }
            Spacer(Modifier.height(16.dp))
            FlipTutorialDots(page, Modifier.fillMaxWidth(), Arrangement.Center)
            Spacer(Modifier.height(16.dp))
            controls(true)
        }
        Box(
            modifier = Modifier.weight(1f).fillMaxHeight().background(TutorialImageBg),
            contentAlignment = Alignment.Center
        ) {
            FlipTutorialImage(page, images, modifier = Modifier.fillMaxSize().padding(12.dp))
        }
    }
}

/**
 * 標題置中；說明以換行拆成多條、左對齊，讀起來比一整段置中輕鬆。
 * 第 1 頁（認識鍵盤）是五個部位的介紹，用數字 1～5 編號；其餘頁用圓點。
 */
@Composable
private fun FlipTutorialText(page: Int) {
    val lines = stringResource(pageDescriptionRes(page)).split('\n').map { it.trim() }.filter { it.isNotEmpty() }
    val numbered = page == 0
    Text(
        stringResource(pageTitleRes(page)),
        fontSize = 24.sp,
        fontWeight = FontWeight.Bold,
        color = Text_Black,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(22.dp))
    Column(
        modifier = Modifier.widthIn(max = 440.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        lines.forEachIndexed { i, line ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (numbered) {
                    Box(
                        modifier = Modifier.padding(top = 1.dp).size(19.dp).background(TutorialOrange, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("${i + 1}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .padding(top = 8.dp)
                            .size(5.dp)
                            .background(TutorialSubtitle.copy(alpha = 0.7f), CircleShape)
                    )
                }
                Text(line, fontSize = 15.sp, lineHeight = 21.sp, color = TutorialSubtitle, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun FlipTutorialDots(index: Int, modifier: Modifier, arrangement: Arrangement.Horizontal) {
    Row(modifier = modifier, horizontalArrangement = arrangement, verticalAlignment = Alignment.CenterVertically) {
        repeat(FLIP_TUTORIAL_PAGES) { i ->
            val selected = i == index
            Box(
                modifier = Modifier
                    .padding(horizontal = 3.dp)
                    .height(6.dp)
                    .width(if (selected) 20.dp else 6.dp)
                    .clip(if (selected) RoundedCornerShape(3.dp) else CircleShape)
                    .background(if (selected) TutorialOrange else TutorialSubtitle.copy(alpha = 0.3f))
            )
        }
    }
}

/** 第一頁左邊是「略過」、其餘是「上一步」；右邊是「下一步」，最後一頁為「開始使用」。 */
@Composable
private fun FlipTutorialControls(page: Int, fill: Boolean, onSkip: () -> Unit, onPrev: () -> Unit, onNext: () -> Unit) {
    val isFirst = page == 0
    val isLast = page == FLIP_TUTORIAL_PAGES - 1
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        if (isFirst) {
            TextButton(onClick = onSkip, modifier = Modifier.weight(1f).height(50.dp)) {
                Text(stringResource(R.string.flip_tutorial_skip), color = TutorialSubtitle, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            }
        } else {
            OutlinedButton(
                onClick = onPrev,
                modifier = Modifier.weight(1f).height(50.dp),
                shape = RoundedCornerShape(25.dp),
                border = BorderStroke(1.5.dp, TutorialOrange),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, contentColor = TutorialOrange)
            ) {
                Text(stringResource(R.string.flip_tutorial_previous), fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
        Button(
            onClick = onNext,
            modifier = Modifier.weight(1f).height(50.dp),
            shape = RoundedCornerShape(25.dp),
            colors = ButtonDefaults.buttonColors(containerColor = TutorialOrange)
        ) {
            Text(
                stringResource(if (isLast) R.string.flip_tutorial_done else R.string.flip_tutorial_next),
                color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp
            )
        }
    }
}

/**
 * 五張教學圖的解碼結果，key 為頁碼（0 起）。
 *
 * 教學一顯示就依序在背景執行緒解碼五張並留在記憶體（1000×800 × 5 ≈ 16 MB），
 * 翻頁時直接畫已解好的點陣圖。之前用 painterResource 在該頁第一次組成時於主執行緒解碼，
 * 正好落在滑動動畫的第一幀，而滑走的頁被丟掉、滑回來又解一次（L-012）。
 * 語言切換時圖片資源夾不同（drawable-zh-rTW-nodpi 等），以語言為 key 重新解碼。
 */
@Composable
private fun rememberFlipTutorialImages(): Map<Int, ImageBitmap> {
    val context = LocalContext.current
    val localeKey = LocalConfiguration.current.locales.toLanguageTags()
    val images = remember(localeKey) { mutableStateMapOf<Int, ImageBitmap>() }
    LaunchedEffect(localeKey) {
        val resources = context.resources
        for (page in 0 until FLIP_TUTORIAL_PAGES) {
            val resId = resources.getIdentifier(pageImageName(page), "drawable", context.packageName)
            if (resId == 0) continue
            val bitmap = withContext(Dispatchers.IO) { BitmapFactory.decodeResource(resources, resId) } ?: continue
            images[page] = bitmap.asImageBitmap()
        }
    }
    return images
}

/** 教學圖；尚未解碼完成或該頁圖片不存在時顯示淺灰佔位，不顯示錯誤文字。 */
@Composable
private fun FlipTutorialImage(page: Int, images: Map<Int, ImageBitmap>, modifier: Modifier = Modifier) {
    val bitmap = images[page]
    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = null,
            modifier = modifier,
            contentScale = ContentScale.Fit
        )
    } else {
        Box(modifier = modifier.background(TutorialImageBg))
    }
}
