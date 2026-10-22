package ui.homebrew

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import model.AbilityBonus
import model.AbilityBonusChoice
import model.SubraceEntity
import model.pojos.NameAndIdPojo
import model.repositories.FeatureRepository
import model.repositories.RaceRepository
import org.koin.core.annotation.KoinViewModel


@KoinViewModel
class SubraceViewModel constructor(
    private val raceRepository: RaceRepository,
    private val featureRepository: FeatureRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    suspend fun createDefaultFeature(): Int {
        val featureId = featureRepository.createDefaultFeature()
        raceRepository.insertSubraceFeatureCrossRef(
            subraceId = id,
            featureId = featureId
        )
        return featureId
    }

    suspend fun removeFeature(featureId: Int) {
        raceRepository.removeSubraceFeatureCrossRef(
            subraceId = id,
            featureId = featureId
        )
    }

    suspend fun saveSubrace() {
        val entity = SubraceEntity(
            name = name.value,
            size = sizeClass.value,
            abilityBonuses = abilityBonuses,
            abilityBonusChoice = abilityBonusChoice.value,
            isHomebrew = true
        )
        entity.id = id
        raceRepository.insertSubrace(
            entity
        )
    }

    suspend fun removeRace(i: Int) {
        raceRepository.removeRaceSubraceCrossRef(
            subraceId = id,
            raceId = races.value[i].id
        )
    }

    suspend fun toggleRace(it: NameAndIdPojo) {
        if (races.value.firstOrNull { item -> item.id == it.id } != null) {
            raceRepository.removeRaceSubraceCrossRef(raceId = it.id, id)
        } else {
            raceRepository.insertRaceSubraceCrossRef(
                raceId = it.id,
                subraceId = id
            )
        }
    }

    val allRaces = raceRepository.getAllRaceIdsAndNames()
    val abilityBonuses = mutableStateListOf<AbilityBonus>()
    val abilityBonusChoice = mutableStateOf<AbilityBonusChoice?>(null)
    val speed = mutableStateOf("")
    val sizeClass = mutableStateOf("")
    val name = mutableStateOf("")
    val id = savedStateHandle.get<String>("id")?.toInt()!!
    val subrace = raceRepository.getSubrace(id)
    val sizeClassOptions = RaceRepository.sizeClasses
    val features = raceRepository.getSubraceLiveFeaturesById(id)

    /**Hot flow of races that correspond to the subrace */
    val races = raceRepository.getSubraceRaces(id).stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = emptyList()
    )
}
