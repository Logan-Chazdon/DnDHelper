package ui.homebrew

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.transform
import kotlinx.coroutines.launch
import model.BackgroundEntity
import model.Feature
import model.ItemInterface
import model.repositories.BackgroundRepository
import model.repositories.FeatureRepository
import model.repositories.ItemRepository
import org.koin.core.annotation.KoinViewModel
import ui.platformSpecific.IO


@KoinViewModel
class HomebrewBackgroundViewModel constructor(
    itemsRepository: ItemRepository,
    private val featureRepository: FeatureRepository,
    private val backgroundRepository: BackgroundRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    suspend fun saveBackground() {
        val background = BackgroundEntity(
            name = name.value,
            desc = desc.value,
            equipment = equipment,
            equipmentChoices = emptyList(),
            languages = emptyList(),
            proficiencies = emptyList(),
            spells = emptyList(),
            isHomebrew = true
        )
        background.id = id
        backgroundRepository.insertBackground(
            background
        )
    }

    suspend fun createDefaultFeature(): Int {
        val featureId = featureRepository.createDefaultFeature()
        backgroundRepository.insertBackgroundFeatureCrossRef(
            backgroundId = id,
            featureId = featureId
        )
        return featureId
    }

    fun removeFeature(featureId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            backgroundRepository.deleteFeatureFromBackground(
                featureId = featureId,
                backgroundId = id
            )
        }
    }

    val allItems = itemsRepository.getAllItems()
    val id = savedStateHandle.get<String>("id")!!.toInt()
    val background = backgroundRepository.getUnfilledBackground(id)
    val features = backgroundRepository.getBackgroundFeaturesNameId(id).transform {
        emit(it.map {  Feature(featureId = it.id, name = it.name, description = "") })
    }

    val name = mutableStateOf("")
    val desc = mutableStateOf("")
    val equipment = mutableStateListOf<ItemInterface>()
}