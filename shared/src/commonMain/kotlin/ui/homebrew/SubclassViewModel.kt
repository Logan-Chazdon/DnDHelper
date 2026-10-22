package ui.homebrew

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import model.Feature
import model.Subclass
import model.SubclassEntity
import model.pojos.NameAndIdPojo
import model.repositories.ClassRepository
import model.repositories.FeatureRepository
import org.koin.core.annotation.KoinViewModel
import ui.platformSpecific.IO


@KoinViewModel
class SubclassViewModel constructor(
    private val classRepository: ClassRepository,
    private val featureRepository: FeatureRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    suspend fun createDefaultFeature(): Int {
        val featureId = featureRepository.createDefaultFeature()
        classRepository.insertSubclassFeatureCrossRef(
            subclassId = id,
            featureId = featureId
        )
        return featureId
    }

    suspend fun saveSubclass() {
        val subclass = SubclassEntity(
            name = name.value,
            spellCasting = null, //TODO
            spellAreFree = false, //TODO,
            isHomebrew = true
        )
        subclass.subclassId = id
        classRepository.insertSubclass(
            subclass
        )
    }

    suspend fun removeFeature(featureId: Int) {
        classRepository.removeSubclassFeatureCrossRef(
            featureId = featureId,
            subclassId = id
        )
    }

    suspend fun removeClass(i: Int) {
        classRepository.removeClassSubclassCrossRef(
            subclassId = id,
            classId = classes.value!![i].id
        )
    }

    suspend fun toggleClass(it: NameAndIdPojo) {
        if (classes.value?.firstOrNull { item -> item.id == it.id } != null) {
            classRepository.removeClassSubclassCrossRef(
                classId = it.id,
                subclassId = id
            )
        } else {
            classRepository.insertClassSubclassCrossRef(
                classId = it.id,
                subclassId = id
            )
        }
    }

    val allClasses = classRepository.getAllClassNameAndIds()
    val classes = MutableStateFlow<List<NameAndIdPojo>>(emptyList())
    val name = mutableStateOf("")
    val features: MutableStateFlow<List<Feature>> = MutableStateFlow(emptyList())
    val subclass: MutableStateFlow<Subclass?> = MutableStateFlow(null)
    var id: Int = -1

    init {
        viewModelScope.launch(Dispatchers.IO) {
            savedStateHandle.get<String>("id")!!.toInt().let {
                id = if (it == -1) {
                    classRepository.createDefaultSubclass()
                } else {
                    it
                }
            }

            viewModelScope.launch {
                classRepository.getSubclass(id).collect {
                    name.value = it.name
                    subclass.value = it
                }
            }

            viewModelScope.launch {
                classRepository.getSubclassLiveFeaturesById(id).collect {
                    features.value = it
                }
            }

            viewModelScope.launch {
                classRepository.getSubclassClasses(id).collect {
                    classes.value = it
                }
            }
        }
    }
}