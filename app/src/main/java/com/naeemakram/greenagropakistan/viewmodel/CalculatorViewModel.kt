package com.naeemakram.greenagropakistan.viewmodel

import androidx.lifecycle.ViewModel
import com.naeemakram.greenagropakistan.utils.WeightUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.floor
import kotlin.math.roundToLong

data class CalculatorResult(
    val raw: Double,
    val maunds: Int,
    val remKg: Double,
    val cut: WeightUtils.CutResult,
    val net: Double,
    val rateN: Double,
    val payout: Long,
    val cutPct: Double,
    val receiptNum: Int,
    val timestamp: String
)

data class CalculatorUiState(
    val lang: String = "ur",
    val mode: String = "kg", // "kg", "mon", "multi"
    val kgInput: String = "213",
    val maundsInput: String = "5",
    val remKgInput: String = "13",
    val items: List<Double> = emptyList(),
    val itemInput: String = "",
    val rate: String = "8900",
    val rule: String = "1_40", // "none", "1_50", "1.5_50", "2_50", "1_40", "custom"
    val cutOnRem: Boolean = false,
    val customX: String = "1",
    val customY: String = "40",
    val seller: String = "",
    val buyer: String = "",
    val result: CalculatorResult? = null,
    val errorMessage: String? = null,
    val receiptCounter: Int = 0
)

class CalculatorViewModel : ViewModel() {
    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    init {
        _isReady.value = true
    }

    fun toggleLang() {
        _uiState.update { 
            it.copy(lang = if (it.lang == "ur") "en" else "ur") 
        }
    }

    fun setMode(mode: String) {
        _uiState.update { it.copy(mode = mode) }
    }

    fun setKgInput(v: String) {
        if (v.length <= 12) {
            _uiState.update { it.copy(kgInput = v) }
        }
    }

    fun setMaundsInput(v: String) {
        if (v.length <= 12) {
            _uiState.update { it.copy(maundsInput = v) }
        }
    }

    fun setRemKgInput(v: String) {
        if (v.length <= 12) {
            _uiState.update { it.copy(remKgInput = v) }
        }
    }

    fun setItemInput(v: String) {
        if (v.length <= 12) {
            _uiState.update { it.copy(itemInput = v) }
        }
    }

    fun addItem() {
        val state = _uiState.value
        if (state.items.size >= 300) {
            val msg = if (state.lang == "ur") "زیادہ سے زیادہ 300 اشیاء کی اجازت ہے" else "Maximum 300 items allowed"
            _uiState.update { it.copy(errorMessage = msg) }
            return
        }
        val itemVal = state.itemInput.toDoubleOrNull() ?: 0.0
        if (itemVal <= 0.0) {
            val msg = if (state.lang == "ur") "براہ کرم درست وزن درج کریں" else "Please enter a valid weight"
            _uiState.update { it.copy(errorMessage = msg) }
            return
        }
        _uiState.update {
            it.copy(
                items = it.items + itemVal,
                itemInput = "",
                errorMessage = null
            )
        }
    }

    fun removeItem(index: Int) {
        _uiState.update {
            val newList = it.items.toMutableList()
            if (index in newList.indices) {
                newList.removeAt(index)
            }
            it.copy(items = newList)
        }
    }

    fun setRate(v: String) {
        if (v.isEmpty() || (v.all { it.isDigit() } && v.length <= 7)) {
            _uiState.update { it.copy(rate = v) }
        }
    }

    fun setRule(r: String) {
        _uiState.update { it.copy(rule = r) }
    }

    fun setCutOnRem(v: Boolean) {
        _uiState.update { it.copy(cutOnRem = v) }
    }

    fun setCustomX(v: String) {
        if (v.length <= 12) {
            _uiState.update { it.copy(customX = v) }
        }
    }

    fun setCustomY(v: String) {
        if (v.length <= 12) {
            _uiState.update { it.copy(customY = v) }
        }
    }

    fun setSeller(v: String) {
        if (v.length <= 30) {
            _uiState.update { it.copy(seller = v) }
        }
    }

    fun setBuyer(v: String) {
        if (v.length <= 30) {
            _uiState.update { it.copy(buyer = v) }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun calculate() {
        val state = _uiState.value
        val raw = WeightUtils.getRawKg(state.mode, state.kgInput,
                      state.maundsInput, state.remKgInput, state.items)
        if (raw <= 0.0) {
            val msg = if (state.lang == "ur") "پہلے وزن درج کریں" else "Enter weight first"
            _uiState.update { it.copy(errorMessage = msg) }
            return
        }
        val customXVal = state.customX.toDoubleOrNull() ?: 0.0
        val customYVal = state.customY.toDoubleOrNull() ?: 1.0
        val cut = WeightUtils.calcCut(
            raw, state.rule, state.cutOnRem,
            customXVal,
            if (customYVal == 0.0) 1.0 else customYVal
        )
        val net    = (raw - cut.total).coerceAtLeast(0.0)
        val rateN  = state.rate.toDoubleOrNull() ?: 0.0
        val payout = ((net / 40.0) * rateN).roundToLong().coerceAtLeast(0)
        val cutPct = if (raw > 0) (cut.total / raw) * 100.0 else 0.0
        val newCounter = state.receiptCounter + 1
        val ts = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
        _uiState.update {
            it.copy(
                result = CalculatorResult(
                    raw = raw,
                    maunds = floor(raw / 40.0).toInt(),
                    remKg = raw % 40.0,
                    cut = cut, net = net, rateN = rateN,
                    payout = payout, cutPct = cutPct,
                    receiptNum = newCounter, timestamp = ts
                ),
                receiptCounter = newCounter,
                errorMessage = null
            )
        }
    }
}
