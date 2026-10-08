package ui.preferences

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import services.AccountService

class AccountViewModel(
    private val accountService: AccountService,
) : ViewModel() {

    fun deleteAccount() {
        viewModelScope.launch {
            accountService.deleteAccount()
        }
    }

    fun logOut() {
        viewModelScope.launch {
            accountService.logOut()
        }
    }
}