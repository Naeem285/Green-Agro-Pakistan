package com.naeemakram.greenagropakistan.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.naeemakram.greenagropakistan.ui.theme.*
import com.naeemakram.greenagropakistan.utils.AppStrings
import com.naeemakram.greenagropakistan.utils.WeightUtils
import com.naeemakram.greenagropakistan.utils.enStrings
import com.naeemakram.greenagropakistan.utils.urStrings
import com.naeemakram.greenagropakistan.viewmodel.CalculatorViewModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import java.text.NumberFormat
import java.util.Locale
import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File
import java.io.FileOutputStream

@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = if (state.lang == "ur") urStrings else enStrings

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val focusManager = LocalFocusManager.current
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current

    // Error Snackbar Handler
    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let { error ->
            scope.launch {
                snackbarHostState.showSnackbar(error)
                viewModel.clearError()
            }
        }
    }

    // Auto scroll to Receipt on calculation
    LaunchedEffect(state.result) {
        if (state.result != null) {
            try {
                scope.launch {
                    listState.animateScrollToItem(listState.layoutInfo.totalItemsCount - 1)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = BgDeep,
        modifier = modifier.fillMaxSize()
    ) { paddingValues ->
        CompositionLocalProvider(
            LocalLayoutDirection provides if (state.lang == "ur") LayoutDirection.Rtl else LayoutDirection.Ltr
        ) {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(
                    top = paddingValues.calculateTopPadding(),
                    bottom = paddingValues.calculateBottomPadding() + 80.dp
                ),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
            // Header Item
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().statusBarsPadding(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        // Sophisticated Gold Badge Logo
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(Amber, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "🌾",
                                fontSize = 20.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = strings.appTitle,
                                color = Amber,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.SansSerif
                            )
                            Text(
                                text = strings.appSub,
                                color = TextSec,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    // Language Toggle Button
                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.toggleLang()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BgCard,
                            contentColor = Amber
                        ),
                        shape = RoundedCornerShape(20.dp),
                        border = borderMute(),
                        modifier = Modifier.testTag("lang_toggle_btn")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Language,
                                contentDescription = "Language",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (state.lang == "ur") "EN" else "اردو",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }

            // Tab Selector Card
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = BgCard),
                    border = borderMute(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(6.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        TabButton(
                            title = strings.tabKg,
                            selected = state.mode == "kg",
                            onClick = { viewModel.setMode("kg") },
                            modifier = Modifier.weight(1f).testTag("tab_kg")
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        TabButton(
                            title = strings.tabMon,
                            selected = state.mode == "mon",
                            onClick = { viewModel.setMode("mon") },
                            modifier = Modifier.weight(1f).testTag("tab_mon")
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        TabButton(
                            title = strings.tabMulti,
                            selected = state.mode == "multi",
                            onClick = { viewModel.setMode("multi") },
                            modifier = Modifier.weight(1f).testTag("tab_multi")
                        )
                    }
                }
            }

            // Dynamic Inputs based on active Tab
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = BgCard),
                    border = borderMute(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (state.mode == "kg") {
                            // KG Mode Input
                            OutlinedTextField(
                                value = state.kgInput,
                                onValueChange = { viewModel.setKgInput(it) },
                                label = { Text(strings.totalWt) },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Decimal,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                                colors = outlinedTextFieldColors(),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("kg_input")
                            )
                        } else if (state.mode == "mon") {
                            // Maunds & Remaining KG Input
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedTextField(
                                    value = state.maundsInput,
                                    onValueChange = { viewModel.setMaundsInput(it) },
                                    label = { Text(strings.maund) },
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Number,
                                        imeAction = ImeAction.Next
                                    ),
                                    colors = outlinedTextFieldColors(),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f).testTag("maunds_input")
                                )
                                OutlinedTextField(
                                    value = state.remKgInput,
                                    onValueChange = { 
                                        val doubleVal = it.toDoubleOrNull() ?: 0.0
                                        if (doubleVal in 0.0..39.999 || it.isEmpty()) {
                                            viewModel.setRemKgInput(it)
                                        }
                                    },
                                    label = { Text(strings.remKgLbl) },
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Decimal,
                                        imeAction = ImeAction.Done
                                    ),
                                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                                    colors = outlinedTextFieldColors(),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f).testTag("rem_kg_input")
                                )
                            }
                        } else if (state.mode == "multi") {
                            // Multi Item Input Section
                            Text(
                                text = "${strings.addWt} (${state.items.size} / 300)",
                                color = TextSec,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = state.itemInput,
                                    onValueChange = { viewModel.setItemInput(it) },
                                    placeholder = { Text("40.50") },
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Decimal,
                                        imeAction = ImeAction.Done
                                    ),
                                    keyboardActions = KeyboardActions(onDone = { 
                                        viewModel.addItem()
                                        focusManager.clearFocus()
                                    }),
                                    colors = outlinedTextFieldColors(),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f).testTag("multi_item_input")
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        viewModel.addItem()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Amber, contentColor = BlackDeep),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.height(56.dp).testTag("add_item_btn")
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Add")
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(strings.add, fontWeight = FontWeight.Bold)
                                }
                            }
                            Text(
                                text = strings.multiHint,
                                color = TextMuted,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                }
            }

            // Ledger list for Multi-Item Mode
            if (state.mode == "multi") {
                if (state.items.isEmpty()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = BgCard),
                            border = borderMute(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp).fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("🌾", fontSize = 36.sp)
                                Text(
                                    text = strings.multiEmpty,
                                    color = TextMuted,
                                    fontSize = 14.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    // Show item cards within outer LazyColumn
                    itemsIndexed(state.items) { index, itemWeight ->
                        ItemCard(
                            index = index,
                            weight = itemWeight,
                            lang = state.lang,
                            onDelete = { viewModel.removeItem(index) }
                        )
                    }

                    // Display aggregate total
                    item {
                        val runningSum = state.items.sumOf { it }
                        Card(
                            colors = CardDefaults.cardColors(containerColor = BgInput),
                            border = borderAcc(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = strings.multiTotal,
                                    color = Amber,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "${String.format("%.3f", runningSum)} kg",
                                        color = TextPrim,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                    Text(
                                        text = WeightUtils.formatWeight(runningSum, state.lang),
                                        color = TextSec,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Rate Input, Deduction Rules, Seller/Buyer names in a card
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = BgCard),
                    border = borderMute(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Rate per Maund Input with a styled custom leading Prefix Box
                        Text(
                            text = strings.rateLbl,
                            color = TextSec,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        OutlinedTextField(
                            value = state.rate,
                            onValueChange = { viewModel.setRate(it) },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Next
                            ),
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .background(Amber, RoundedCornerShape(topStart = 8.dp, bottomStart = 8.dp))
                                        .padding(horizontal = 14.dp, vertical = 12.dp)
                                ) {
                                    Text(
                                        text = "Rs.",
                                        color = BlackDeep,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 15.sp
                                    )
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextPrim,
                                unfocusedTextColor = TextPrim,
                                focusedBorderColor = Amber,
                                unfocusedBorderColor = BorderMute,
                                focusedContainerColor = BgInput,
                                unfocusedContainerColor = BgInput,
                                focusedLabelColor = Amber,
                                unfocusedLabelColor = TextMuted
                            ),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("rate_input")
                        )

                        // Deduction Rules Selector
                        Text(
                            text = strings.deductLbl,
                            color = TextSec,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        val rules = listOf(
                            "none" to strings.noDeduct,
                            "1_50" to strings.rule1_50,
                            "1.5_50" to strings.rule1_5_50,
                            "2_50" to strings.rule2_50,
                            "1_40" to strings.rule1_40,
                            "custom" to strings.ruleCustom
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth().testTag("deduction_rules_row")
                        ) {
                            items(rules.size) { i ->
                                val ruleId = rules[i].first
                                val ruleTitle = rules[i].second
                                val selected = state.rule == ruleId
                                ChipButton(
                                    title = ruleTitle,
                                    selected = selected,
                                    onClick = { viewModel.setRule(ruleId) }
                                )
                            }
                        }

                        // Custom Rule Extra Inputs
                        AnimatedVisibility(visible = state.rule == "custom") {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    OutlinedTextField(
                                        value = state.customX,
                                        onValueChange = { viewModel.setCustomX(it) },
                                        label = { Text(strings.custX) },
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Decimal,
                                            imeAction = ImeAction.Next
                                        ),
                                        colors = outlinedTextFieldColors(),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f).testTag("custom_x_input")
                                    )
                                    OutlinedTextField(
                                        value = state.customY,
                                        onValueChange = { viewModel.setCustomY(it) },
                                        label = { Text(strings.custY) },
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Decimal,
                                            imeAction = ImeAction.Done
                                        ),
                                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                                        colors = outlinedTextFieldColors(),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f).testTag("custom_y_input")
                                    )
                                }
                            }
                        }

                        // Apply deduction on remaining KG switch
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(BgInput, RoundedCornerShape(8.dp))
                                .border(1.dp, BorderMute, RoundedCornerShape(8.dp))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.cutRemLbl,
                                color = TextPrim,
                                fontSize = 13.sp,
                                modifier = Modifier.weight(1f).padding(end = 8.dp)
                            )
                            Switch(
                                checked = state.cutOnRem,
                                onCheckedChange = { viewModel.setCutOnRem(it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = BlackDeep,
                                    checkedTrackColor = Amber,
                                    uncheckedThumbColor = TextMuted,
                                    uncheckedTrackColor = BgDeep,
                                    uncheckedBorderColor = BorderMute
                                ),
                                modifier = Modifier.testTag("cut_on_rem_switch")
                            )
                        }

                        // Seller & Buyer names
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = state.seller,
                                onValueChange = { viewModel.setSeller(it) },
                                label = { Text(strings.sellerLbl) },
                                placeholder = { Text(strings.enterName) },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Text,
                                    imeAction = ImeAction.Next
                                ),
                                colors = outlinedTextFieldColors(),
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("seller_input")
                            )
                            OutlinedTextField(
                                value = state.buyer,
                                onValueChange = { viewModel.setBuyer(it) },
                                label = { Text(strings.buyerLbl) },
                                placeholder = { Text(strings.enterName) },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Text,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                                colors = outlinedTextFieldColors(),
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("buyer_input")
                            )
                        }
                    }
                }
            }

            // Calculate Button Item
            item {
                Button(
                    onClick = {
                        focusManager.clearFocus()
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.calculate()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Amber, contentColor = BlackDeep),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("calculate_btn")
                ) {
                    Text(
                        text = strings.calcBtn,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }

            // Receipt Section
            item {
                AnimatedVisibility(
                    visible = state.result != null,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    state.result?.let { result ->
                        ReceiptCard(
                            result = result,
                            sellerName = state.seller,
                            buyerName = state.buyer,
                            lang = state.lang,
                            strings = strings,
                            snackbarHostState = snackbarHostState,
                            scope = scope
                        )
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            // Recent Record Footer matching Sophisticated Dark HTML Design
            item {
                val latestResult = state.result
                if (latestResult != null) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = BgCard),
                        border = borderMute(),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().testTag("recent_record_footer")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (state.lang == "ur") "حالیہ ریکارڈ" else "Recent Record",
                                    color = TextSec,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = "RCP-${String.format("%04d", latestResult.receiptNum)}",
                                    color = Amber,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                val formattedPayout = NumberFormat.getNumberInstance(Locale("en", "PK")).format(latestResult.payout)
                                Text(
                                    text = "Rs. $formattedPayout",
                                    color = TextPrim,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = latestResult.timestamp,
                                    color = TextSec,
                                    fontSize = 10.sp,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                        }
                    }
                }
                
                // Author watermark at the bottom
                Text(
                    text = "DEVELOPER: NAEEM AKRAM",
                    color = BorderMute,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp, bottom = 32.dp)
                )
            }
        }
    }
    }
}

// Subcomponents:

@Composable
fun TabButton(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(
                color = if (selected) Amber else BgInput,
                shape = RoundedCornerShape(8.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            color = if (selected) BlackDeep else TextSec,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun ChipButton(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(
                color = if (selected) Amber else BgInput,
                shape = CircleShape
            )
            .border(
                width = 1.dp,
                color = if (selected) Amber else BorderMute,
                shape = CircleShape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            color = if (selected) BlackDeep else TextSec,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp
        )
    }
}

@Composable
fun ItemCard(
    index: Int,
    weight: Double,
    lang: String,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = BgCard),
        border = borderMute(),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier.fillMaxWidth().padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(AmberDim, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${index + 1}",
                        color = Amber,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "${String.format("%.3f", weight)} kg",
                        color = TextPrim,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = WeightUtils.formatWeight(weight, lang),
                        color = TextSec,
                        fontSize = 12.sp
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = DangerRed
                )
            }
        }
    }
}

@Composable
fun ReceiptCard(
    result: com.naeemakram.greenagropakistan.viewmodel.CalculatorResult,
    sellerName: String,
    buyerName: String,
    lang: String,
    strings: AppStrings,
    snackbarHostState: SnackbarHostState,
    scope: kotlinx.coroutines.CoroutineScope,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    
    val shareText = remember(result, sellerName, buyerName, lang) {
        buildString {
            appendLine("─────────────────────────────────────")
            appendLine("🌾 ${strings.appTitle}")
            appendLine("══════════════════════")
            appendLine("RCP-${String.format("%04d", result.receiptNum)}  |  ${result.timestamp}")
            if (sellerName.isNotBlank()) appendLine("${strings.seller}: $sellerName")
            if (buyerName.isNotBlank()) appendLine("${strings.buyer}: $buyerName")
            appendLine("──────────────────────")
            appendLine("${strings.initWt}: ${WeightUtils.formatWeight(result.raw, lang)} (${String.format("%.3f", result.raw)} kg)")
            if (result.maunds > 0) {
                appendLine("${strings.fullMons}: ${result.maunds} ${strings.monWord} (${result.maunds * 40} kg)")
            }
            if (result.remKg > 0) {
                appendLine("${strings.remKg}: ${String.format("%.1f", result.remKg)} kg")
            }
            appendLine("${strings.wtCut}: -${String.format("%.3f", result.cut.total)} kg")
            appendLine("${strings.netWt}: ${WeightUtils.formatWeight(result.net, lang)} (${String.format("%.3f", result.net)} kg)")
            appendLine("${strings.rate}: Rs. ${NumberFormat.getNumberInstance(Locale("en", "PK")).format(result.rateN.toLong())}")
            appendLine("${strings.cutPct}: ${String.format("%.2f", result.cutPct)}%")
            appendLine("══════════════════════")
            appendLine("${strings.payout}: Rs. ${NumberFormat.getNumberInstance(Locale("en", "PK")).format(result.payout)}")
            appendLine("══════════════════════")
            appendLine(strings.footer)
            appendLine("─────────────────────────────────────")
        }
    }

    val onWhatsAppShare: () -> Unit = {
        val whatsappIntent = Intent().apply {
            action = Intent.ACTION_SEND
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
            setPackage("com.whatsapp")
        }
        try {
            context.startActivity(whatsappIntent)
            scope.launch {
                snackbarHostState.showSnackbar(
                    if (lang == "ur") "واٹس ایپ کھولا جا رہا ہے..." else "Opening WhatsApp..."
                )
            }
        } catch (e: ActivityNotFoundException) {
            try {
                val whatsappBusinessIntent = Intent().apply {
                    action = Intent.ACTION_SEND
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, shareText)
                    setPackage("com.whatsapp.w4b")
                }
                context.startActivity(whatsappBusinessIntent)
                scope.launch {
                    snackbarHostState.showSnackbar(
                        if (lang == "ur") "واٹس ایپ بزنس کھولا جا رہا ہے..." else "Opening WhatsApp Business..."
                    )
                }
            } catch (e2: ActivityNotFoundException) {
                val sendIntent = Intent().apply {
                    action = Intent.ACTION_SEND
                    putExtra(Intent.EXTRA_TEXT, shareText)
                    type = "text/plain"
                }
                val shareIntent = Intent.createChooser(sendIntent, null)
                try {
                    context.startActivity(shareIntent)
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            if (lang == "ur") "واٹس ایپ نہیں ملا۔ عام شیئر کھولا جا رہا ہے..." else "WhatsApp not found. Opening general share..."
                        )
                    }
                } catch (e3: Exception) {
                    scope.launch {
                        snackbarHostState.showSnackbar(strings.saveError)
                    }
                }
            }
        }
        Unit
    }

    val onGeneralShare: () -> Unit = {
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, shareText)
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, null)
        try {
            context.startActivity(shareIntent)
            scope.launch {
                snackbarHostState.showSnackbar(
                    if (lang == "ur") "ریسیٹ شیئر کی جا رہی ہے..." else "Sharing receipt..."
                )
            }
        } catch (e: ActivityNotFoundException) {
            scope.launch {
                snackbarHostState.showSnackbar("Sharing failed")
            }
        }
        Unit
    }

    val onSavePic: () -> Unit = {
        scope.launch(Dispatchers.IO) {
            try {
                val width = 600f
                var approxHeight = 850f
                if (sellerName.isNotBlank() || buyerName.isNotBlank()) approxHeight += 80f
                if (result.maunds > 0) approxHeight += 40f
                if (result.remKg > 0) approxHeight += 40f
                if (result.cutPct > 6.0) approxHeight += 90f

                val bitmap = Bitmap.createBitmap(width.toInt(), approxHeight.toInt(), Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bitmap)
                drawReceiptOnCanvas(canvas, width, result, sellerName, buyerName, lang, strings)

                val fileName = "Receipt_RCP-${String.format("%04d", result.receiptNum)}"
                val uri = saveBitmapToGallery(context, bitmap, fileName)
                withContext(Dispatchers.Main) {
                    if (uri != null) {
                        snackbarHostState.showSnackbar(strings.savePicSuccess)
                    } else {
                        snackbarHostState.showSnackbar(strings.saveError)
                    }
                }
            } catch (e: OutOfMemoryError) {
                withContext(Dispatchers.Main) {
                    snackbarHostState.showSnackbar(strings.saveError)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    snackbarHostState.showSnackbar(strings.saveError)
                }
            }
        }
        Unit
    }

    val onSavePdf: () -> Unit = {
        scope.launch(Dispatchers.IO) {
            try {
                var approxHeight = 850f
                if (sellerName.isNotBlank() || buyerName.isNotBlank()) approxHeight += 80f
                if (result.maunds > 0) approxHeight += 40f
                if (result.remKg > 0) approxHeight += 40f
                if (result.cutPct > 6.0) approxHeight += 90f

                val pdfDocument = PdfDocument()
                val pageInfo = PdfDocument.PageInfo.Builder(595, approxHeight.toInt(), 1).create()
                val page = pdfDocument.startPage(pageInfo)
                drawReceiptOnCanvas(page.canvas, 595f, result, sellerName, buyerName, lang, strings)
                pdfDocument.finishPage(page)

                val fileName = "Receipt_RCP-${String.format("%04d", result.receiptNum)}"
                val uri = savePdfToStorage(context, pdfDocument, fileName)
                pdfDocument.close()

                withContext(Dispatchers.Main) {
                    if (uri != null) {
                        snackbarHostState.showSnackbar(strings.savePdfSuccess)
                    } else {
                        snackbarHostState.showSnackbar(strings.saveError)
                    }
                }
            } catch (e: OutOfMemoryError) {
                withContext(Dispatchers.Main) {
                    snackbarHostState.showSnackbar(strings.saveError)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    snackbarHostState.showSnackbar(strings.saveError)
                }
            }
        }
        Unit
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = PaperBg),
        border = BorderStroke(1.dp, PaperBord),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Receipt Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🌾", fontSize = 24.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = strings.appTitle,
                            color = PaperText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = strings.receipt,
                            color = PaperMuted,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // Badge Number Card
                Box(
                    modifier = Modifier
                        .background(PaperBadge, RoundedCornerShape(4.dp))
                        .border(1.dp, PaperBord, RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "RCP-${String.format("%04d", result.receiptNum)}",
                        color = PaperText,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp
                    )
                }
            }

            DashedDivider()

            // Date & Time Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (lang == "ur") "تاریخ و وقت" else "Date & Time",
                    color = PaperMuted,
                    fontSize = 12.sp
                )
                Text(
                    text = result.timestamp,
                    color = PaperText,
                    fontWeight = FontWeight.Medium,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp
                )
            }

            // Buyer / Seller (only if entered)
            if (sellerName.isNotBlank() || buyerName.isNotBlank()) {
                DashedDivider()
                if (sellerName.isNotBlank()) {
                    ReceiptRow(
                        label = strings.seller,
                        value = sellerName,
                        labelColor = PaperMuted,
                        valueColor = PaperText,
                        fontFamily = FontFamily.Default
                    )
                }
                if (buyerName.isNotBlank()) {
                    ReceiptRow(
                        label = strings.buyer,
                        value = buyerName,
                        labelColor = PaperMuted,
                        valueColor = PaperText,
                        fontFamily = FontFamily.Default
                    )
                }
            }

            DashedDivider()

            // Weight details
            ReceiptRow(
                label = strings.initWt,
                value = "${WeightUtils.formatWeight(result.raw, lang)} (${String.format("%.3f", result.raw)} kg)",
                labelColor = PaperMuted,
                valueColor = PaperText
            )

            if (result.maunds > 0) {
                ReceiptRow(
                    label = strings.fullMons,
                    value = "${result.maunds} ${strings.monWord} (${result.maunds * 40} kg)",
                    labelColor = PaperMuted,
                    valueColor = PaperText
                )
            }

            if (result.remKg > 0) {
                ReceiptRow(
                    label = strings.remKg,
                    value = "${String.format("%.1f", result.remKg)} kg",
                    labelColor = PaperMuted,
                    valueColor = PaperText
                )
            }

            // Deduction (RED color)
            ReceiptRow(
                label = strings.wtCut,
                value = "- ${String.format("%.3f", result.cut.total)} kg",
                labelColor = PaperMuted,
                valueColor = DangerRed,
                fontWeight = FontWeight.Bold
            )

            // Net Weight (ORANGE color)
            ReceiptRow(
                label = strings.netWt,
                value = "${WeightUtils.formatWeight(result.net, lang)} (${String.format("%.3f", result.net)} kg)",
                labelColor = PaperMuted,
                valueColor = WarnOrange,
                fontWeight = FontWeight.Bold
            )

            // Rate
            val formattedRate = NumberFormat.getNumberInstance(Locale("en", "PK")).format(result.rateN.toLong())
            ReceiptRow(
                label = strings.rate,
                value = "Rs. $formattedRate",
                labelColor = PaperMuted,
                valueColor = PaperText
            )

            // Cut percentage
            val isHighCut = result.cutPct > 6.0
            ReceiptRow(
                label = strings.cutPct,
                value = "${String.format("%.2f", result.cutPct)}%",
                labelColor = PaperMuted,
                valueColor = if (isHighCut) DangerRed else PaperText,
                fontWeight = if (isHighCut) FontWeight.Bold else FontWeight.Normal
            )

            // Warning if high cut
            if (isHighCut) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DangerBg),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = strings.highCut,
                            color = DangerRed,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            DashedDivider()

            // Total Payout Cream container with Amber border
            Card(
                colors = CardDefaults.cardColors(containerColor = PayoutBg),
                border = BorderStroke(1.5.dp, PayoutBord),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = strings.payout,
                        color = PaperMuted,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    val formattedPayout = NumberFormat.getNumberInstance(Locale("en", "PK")).format(result.payout)
                    Text(
                        text = "Rs. $formattedPayout",
                        color = AmberDark,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            // Developer watermark
            Text(
                text = strings.footer,
                color = PaperMuted,
                fontSize = 10.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Action Buttons Section
            // WhatsApp and General Share Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onWhatsAppShare,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF25D366),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text("💬", fontSize = 16.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.shareWhatsApp,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }

                Button(
                    onClick = onGeneralShare,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Amber,
                        contentColor = BlackDeep
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share",
                            modifier = Modifier.size(16.dp),
                            tint = BlackDeep
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.share,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = BlackDeep
                        )
                    }
                }
            }

            // Save to Phone Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onSavePic,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BgInput,
                        contentColor = Amber
                    ),
                    border = BorderStroke(1.dp, BorderMute),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f).height(44.dp)
                ) {
                    Text(
                        text = strings.savePic,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = Amber
                    )
                }

                Button(
                    onClick = onSavePdf,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BgInput,
                        contentColor = Amber
                    ),
                    border = BorderStroke(1.dp, BorderMute),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f).height(44.dp)
                ) {
                    Text(
                        text = strings.savePdf,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = Amber
                    )
                }
            }
        }
    }
}

@Composable
fun ReceiptRow(
    label: String,
    value: String,
    labelColor: Color,
    valueColor: Color,
    fontWeight: FontWeight = FontWeight.Normal,
    fontFamily: FontFamily = FontFamily.Monospace
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = labelColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = value,
            color = valueColor,
            fontWeight = fontWeight,
            fontFamily = fontFamily,
            fontSize = 13.sp,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f).padding(start = 12.dp)
        )
    }
}

@Composable
fun DashedDivider(color: Color = PaperLine) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
    ) {
        drawLine(
            color = color,
            start = Offset(0f, 0f),
            end = Offset(size.width, 0f),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f), 0f),
            strokeWidth = 2f
        )
    }
}

// Border Helper Functions
@Composable
fun borderMute() = BorderStroke(1.dp, BorderMute)

@Composable
fun borderAcc() = BorderStroke(1.dp, BorderAcc)

@Composable
fun outlinedTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = TextPrim,
    unfocusedTextColor = TextPrim,
    focusedBorderColor = Amber,
    unfocusedBorderColor = BorderMute,
    focusedContainerColor = BgInput,
    unfocusedContainerColor = BgInput,
    focusedLabelColor = Amber,
    unfocusedLabelColor = TextMuted
)

private fun drawReceiptOnCanvas(
    canvas: Canvas,
    width: Float,
    result: com.naeemakram.greenagropakistan.viewmodel.CalculatorResult,
    sellerName: String,
    buyerName: String,
    lang: String,
    strings: AppStrings
): Float {
    val paint = Paint().apply {
        isAntiAlias = true
    }
    
    // Background
    paint.color = 0xFFFFFFFF.toInt()
    canvas.drawRect(0f, 0f, width, 2500f, paint)
    
    var y = 40f
    val margin = 40f
    
    // Header
    paint.textSize = 28f
    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    paint.color = 0xFF0D1B2E.toInt()
    val title = "🌾  " + strings.appTitle
    canvas.drawText(title, margin, y + 30f, paint)
    
    paint.textSize = 18f
    paint.color = 0xFF5B7FA6.toInt()
    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
    canvas.drawText(strings.receipt, margin, y + 60f, paint)
    
    // Receipt Number Badge
    paint.textSize = 18f
    paint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
    paint.color = 0xFF1565C0.toInt()
    val rcpNum = "RCP-${String.format("%04d", result.receiptNum)}"
    val badgeWidth = paint.measureText(rcpNum)
    // Draw badge background
    val bgPaint = Paint().apply {
        color = 0xFFE3F2FD.toInt()
        style = Paint.Style.FILL
    }
    val badgeRect = RectF(width - margin - badgeWidth - 16f, y + 10f, width - margin, y + 50f)
    canvas.drawRoundRect(badgeRect, 8f, 8f, bgPaint)
    // Draw badge border
    val borderPaint = Paint().apply {
        color = 0xFFBBDEFB.toInt()
        style = Paint.Style.STROKE
        strokeWidth = 2f
    }
    canvas.drawRoundRect(badgeRect, 8f, 8f, borderPaint)
    // Draw text inside badge
    canvas.drawText(rcpNum, width - margin - badgeWidth - 8f, y + 36f, paint)
    
    y += 100f
    
    // Dashed line helper
    fun drawDashedLineLocal(canvas: Canvas, yPos: Float) {
        val dashPaint = Paint().apply {
            color = 0xFFBBDEFB.toInt()
            strokeWidth = 2f
            style = Paint.Style.STROKE
            pathEffect = DashPathEffect(floatArrayOf(10f, 6f), 0f)
        }
        val path = Path().apply {
            moveTo(margin, yPos)
            lineTo(width - margin, yPos)
        }
        canvas.drawPath(path, dashPaint)
    }
    
    drawDashedLineLocal(canvas, y)
    y += 40f
    
    // Date & Time
    paint.textSize = 18f
    paint.color = 0xFF5B7FA6.toInt()
    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
    canvas.drawText(if (lang == "ur") "تاریخ و وقت" else "Date & Time", margin, y, paint)
    
    paint.color = 0xFF0D1B2E.toInt()
    paint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
    val timeStr = result.timestamp
    val timeWidth = paint.measureText(timeStr)
    canvas.drawText(timeStr, width - margin - timeWidth, y, paint)
    
    y += 40f
    
    // Seller & Buyer
    if (sellerName.isNotBlank() || buyerName.isNotBlank()) {
        drawDashedLineLocal(canvas, y)
        y += 40f
        
        if (sellerName.isNotBlank()) {
            paint.color = 0xFF5B7FA6.toInt()
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            canvas.drawText(strings.seller, margin, y, paint)
            
            paint.color = 0xFF0D1B2E.toInt()
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            val sellerWidth = paint.measureText(sellerName)
            canvas.drawText(sellerName, width - margin - sellerWidth, y, paint)
            y += 40f
        }
        
        if (buyerName.isNotBlank()) {
            paint.color = 0xFF5B7FA6.toInt()
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            canvas.drawText(strings.buyer, margin, y, paint)
            
            paint.color = 0xFF0D1B2E.toInt()
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            val buyerWidth = paint.measureText(buyerName)
            canvas.drawText(buyerName, width - margin - buyerWidth, y, paint)
            y += 40f
        }
    }
    
    drawDashedLineLocal(canvas, y)
    y += 40f
    
    fun drawRowLocal(label: String, value: String, valueColor: Int, isBoldValue: Boolean = false, isMonospaceValue: Boolean = true) {
        paint.color = 0xFF5B7FA6.toInt()
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText(label, margin, y, paint)
        
        paint.color = valueColor
        paint.typeface = Typeface.create(
            if (isMonospaceValue) Typeface.MONOSPACE else Typeface.DEFAULT,
            if (isBoldValue) Typeface.BOLD else Typeface.NORMAL
        )
        val valWidth = paint.measureText(value)
        canvas.drawText(value, width - margin - valWidth, y, paint)
        y += 40f
    }
    
    // Initial Weight
    drawRowLocal(
        strings.initWt,
        "${WeightUtils.formatWeight(result.raw, lang)} (${String.format("%.3f", result.raw)} kg)",
        0xFF0D1B2E.toInt()
    )
    
    if (result.maunds > 0) {
        drawRowLocal(
            strings.fullMons,
            "${result.maunds} ${strings.monWord} (${result.maunds * 40} kg)",
            0xFF0D1B2E.toInt()
        )
    }
    
    if (result.remKg > 0) {
        drawRowLocal(
            strings.remKg,
            "${String.format("%.1f", result.remKg)} kg",
            0xFF0D1B2E.toInt()
        )
    }
    
    // Weight cut (RED)
    drawRowLocal(
        strings.wtCut,
        "- ${String.format("%.3f", result.cut.total)} kg",
        0xFFD32F2F.toInt(),
        isBoldValue = true
    )
    
    // Net Weight (ORANGE)
    drawRowLocal(
        strings.netWt,
        "${WeightUtils.formatWeight(result.net, lang)} (${String.format("%.3f", result.net)} kg)",
        0xFFE65100.toInt(),
        isBoldValue = true
    )
    
    // Rate
    val formattedRate = NumberFormat.getNumberInstance(Locale("en", "PK")).format(result.rateN.toLong())
    drawRowLocal(
        strings.rate,
        "Rs. $formattedRate",
        0xFF0D1B2E.toInt()
    )
    
    // Cut Pct
    val isHighCut = result.cutPct > 6.0
    drawRowLocal(
        strings.cutPct,
        "${String.format("%.2f", result.cutPct)}%",
        if (isHighCut) 0xFFD32F2F.toInt() else 0xFF0D1B2E.toInt(),
        isBoldValue = isHighCut
    )
    
    if (isHighCut) {
        y += 10f
        val bannerPaint = Paint().apply {
            color = 0xFFFFEBEE.toInt()
            style = Paint.Style.FILL
        }
        val bannerRect = RectF(margin, y, width - margin, y + 60f)
        canvas.drawRoundRect(bannerRect, 8f, 8f, bannerPaint)
        
        paint.color = 0xFFD32F2F.toInt()
        paint.textSize = 15f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        val warningText = strings.highCut
        val textWidth = paint.measureText(warningText)
        canvas.drawText(warningText, (width - textWidth) / 2f, y + 36f, paint)
        
        paint.textSize = 18f
        y += 80f
    }
    
    drawDashedLineLocal(canvas, y)
    y += 30f
    
    // Total Payout Card
    val boxPaint = Paint().apply {
        color = 0xFFE3F2FD.toInt()
        style = Paint.Style.FILL
    }
    val boxBorderPaint = Paint().apply {
        color = 0xFF1565C0.toInt()
        style = Paint.Style.STROKE
        strokeWidth = 3f
    }
    val boxRect = RectF(margin, y, width - margin, y + 120f)
    canvas.drawRoundRect(boxRect, 12f, 12f, boxPaint)
    canvas.drawRoundRect(boxRect, 12f, 12f, boxBorderPaint)
    
    // Payout Label
    paint.color = 0xFF5B7FA6.toInt()
    paint.textSize = 16f
    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    val payoutLabel = strings.payout
    val labelWidth = paint.measureText(payoutLabel)
    canvas.drawText(payoutLabel, (width - labelWidth) / 2f, y + 35f, paint)
    
    // Payout Value
    paint.color = 0xFF0D47A1.toInt()
    paint.textSize = 28f
    paint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
    val formattedPayout = NumberFormat.getNumberInstance(Locale("en", "PK")).format(result.payout)
    val payoutVal = "Rs. $formattedPayout"
    val valWidth = paint.measureText(payoutVal)
    canvas.drawText(payoutVal, (width - valWidth) / 2f, y + 85f, paint)
    
    y += 160f
    
    // Footer Watermark
    paint.color = 0xFF5B7FA6.toInt()
    paint.textSize = 14f
    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
    val footerText = strings.footer
    val footerWidth = paint.measureText(footerText)
    canvas.drawText(footerText, (width - footerWidth) / 2f, y, paint)
    
    return y + 40f
}

private fun saveBitmapToGallery(context: Context, bitmap: Bitmap, fileName: String): Uri? {
    val resolver = context.contentResolver
    val contentValues = ContentValues().apply {
        put(MediaStore.MediaColumns.DISPLAY_NAME, "$fileName.png")
        put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/GreenAgro")
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
    }
    
    val imageUri = try {
        resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
    } catch (e: Exception) {
        null
    }
    
    if (imageUri != null) {
        try {
            resolver.openOutputStream(imageUri)?.use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                contentValues.clear()
                contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)
                resolver.update(imageUri, contentValues, null, null)
            }
            return imageUri
        } catch (e: Exception) {
            resolver.delete(imageUri, null, null)
        }
    } else {
        try {
            val directory = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
            val file = File(directory, "$fileName.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            return Uri.fromFile(file)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    return null
}

private fun savePdfToStorage(context: Context, pdfDocument: PdfDocument, fileName: String): Uri? {
    val resolver = context.contentResolver
    val contentValues = ContentValues().apply {
        put(MediaStore.MediaColumns.DISPLAY_NAME, "$fileName.pdf")
        put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/GreenAgro")
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
    }
    
    val uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        try {
            resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
        } catch (e: Exception) {
            null
        }
    } else {
        null
    }
    
    if (uri != null) {
        try {
            resolver.openOutputStream(uri)?.use { out ->
                pdfDocument.writeTo(out)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                contentValues.clear()
                contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)
                resolver.update(uri, contentValues, null, null)
            }
            return uri
        } catch (e: Exception) {
            resolver.delete(uri, null, null)
        }
    } else {
        try {
            val directory = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
            val file = File(directory, "$fileName.pdf")
            FileOutputStream(file).use { out ->
                pdfDocument.writeTo(out)
            }
            return Uri.fromFile(file)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    return null
}
