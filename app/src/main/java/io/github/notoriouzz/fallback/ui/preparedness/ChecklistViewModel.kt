package io.github.notoriouzz.fallback.ui.preparedness

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import io.github.notoriouzz.fallback.data.ChecklistRepository

class ChecklistViewModel(private val repository: ChecklistRepository) : ViewModel() {

    val checkedKeys: StateFlow<Set<String>> = repository.checkedKeys
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    fun setChecked(checklistId: String, itemId: String, checked: Boolean) {
        viewModelScope.launch { repository.setChecked(checklistId, itemId, checked) }
    }

    fun reset(checklistId: String) {
        viewModelScope.launch { repository.resetChecklist(checklistId) }
    }

    fun isChecked(checklistId: String, itemId: String, checked: Set<String>): Boolean =
        "$checklistId:$itemId" in checked
}
