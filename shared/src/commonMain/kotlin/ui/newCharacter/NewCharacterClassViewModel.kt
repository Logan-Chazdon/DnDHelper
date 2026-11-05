package ui.newCharacter

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.transform
import model.Class
import model.repositories.CharacterRepository
import model.repositories.ClassRepository
import org.koin.core.annotation.KoinViewModel


@KoinViewModel
class NewCharacterClassViewModel constructor(
    private val characterRepository: CharacterRepository,
    classRepository: ClassRepository,
    savedStateHandle: SavedStateHandle,
    val id : MutableStateFlow<Int>
) : ViewModel() {
    var classes = classRepository.getClasses()
    val characterClasses : Flow<List<Class>> = id.transform { id ->
        characterRepository.getLiveCharacterClasses(id).collect {
            emit(it)
        }
    }

    suspend fun removeClass(classId: Int) {
        characterRepository.removeClassFromCharacter(classId = classId, characterId = id.value)
    }
}



