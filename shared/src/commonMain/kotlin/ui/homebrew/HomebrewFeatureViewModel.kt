package ui.homebrew

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import model.*
import model.pojos.NameAndIdPojo
import model.repositories.FeatureRepository
import model.repositories.ProficiencyRepository
import model.repositories.SpellRepository
import org.koin.core.annotation.KoinViewModel
import ui.platformSpecific.IO
import kotlin.properties.Delegates


@KoinViewModel
class HomebrewFeatureViewModel(
    spellRepository: SpellRepository,
    proficiencyRepository: ProficiencyRepository,
    private val featureRepository: FeatureRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    fun saveFeature() {
        viewModelScope.launch(Dispatchers.IO) {
            val newFeature = Feature(
                name = featureName.value,
                description = featureDesc.value,
                grantedAtLevel = featureLevel.value.toIntOrNull() ?: 1,
                featureId = id,
                expertises = expertises,
                proficiencies = proficiencies,
                infusion = infusion.value
            )
            featureRepository.insertFeature(newFeature)


            featureChoices.value.forEach { entity ->
                featureRepository.clearFeatureChoiceIndexRefs(entity.id)
                selectedIndexes[entity.id]?.forEach {
                    featureRepository.insertFeatureChoiceIndexCrossRef(
                        choiceId = it.choiceId,
                        index = it.index,
                        levels = it.levels,
                        classes = it.classes,
                        schools = it.schools,
                    )
                }

                // Update the feature choice.
                entity.choose = Choose(
                    static = chooseStrings[entity.id]?.value?.toIntOrNull() ?: 1
                )
                featureRepository.insertFeatureChoice(entity)
            }



        }
    }

    suspend fun createDefaultFeature(choiceId: Int): Int {
        val featureId = featureRepository.createDefaultFeature()
        featureRepository.insertOptionsFeature(
            choiceId = choiceId,
            featureId = featureId
        )
        return featureId
    }

    suspend fun createDefaultFeatureChoice() {
        val choiceId = featureRepository.createDefaultFeatureChoice()
        featureRepository.insertFeatureOptionsCrossRef(
            id = choiceId,
            featureId = id
        )
    }

    suspend fun removeFeatureChoice(choiceId: Int) {
        featureRepository.removeFeatureOptionsCrossRef(
            id = choiceId,
            featureId = id
        )
    }

    suspend fun removeFeatureFromChoice(featureId: Int, choiceId: Int) {
        featureRepository.removeOptionsFeatureCrossRef(
            featureId = featureId,
            choiceId = choiceId
        )
    }

    fun getOptions(id: Int): Flow<List<NameAndIdPojo>> {
        return featureRepository.getFeatureChoiceOptionsLive(id)
    }

    suspend fun updateChoice(id: Int, choose: Choose): Int {
        val choice = FeatureChoiceEntity(
            choose = choose,
        )
        choice.id = id
        return featureRepository.insertFeatureChoice(
            choice
        )
    }

    suspend fun addSpell(it: Spell) {
        featureRepository.insertFeatureSpellCrossRef(
            featureId = id,
            spellId = it.id
        )
    }

    suspend fun removeSpell(it: Spell) {
        featureRepository.removeFeatureSpellCrossRef(
            featureId = id,
            spellId = it.id
        )
    }

    /**Map of choice ids to relevant indexes. */
    val selectedIndexes: SnapshotStateMap<Int, SnapshotStateList<FeatureChoiceIndexCrossRef>> = mutableStateMapOf()
    /**Map of choice id to choice choose string */
    val chooseStrings: SnapshotStateMap<Int, MutableState<String>> = mutableStateMapOf()

    val featureIndexes = featureRepository.getAllIndexes()
    val infusion = mutableStateOf<Infusion?>(null)
    val spells = mutableStateOf<List<Spell>>(emptyList())
    val languages = mutableStateListOf<Language>()
    val featureName = mutableStateOf("")
    val featureDesc = mutableStateOf("")
    val featureLevel = mutableStateOf("")
    val grantsExpertise = mutableStateOf(false)
    val grantsProficiencies = mutableStateOf(false)
    val grantsLanguages = mutableStateOf(false)
    val containsChoices = mutableStateOf(false)
    val grantsAcBonus = mutableStateOf(false)
    val replacesAc = mutableStateOf(false)
    val grantsInfusions = mutableStateOf(false)
    val grantsSpells = mutableStateOf(false)
    val allSpells = spellRepository.getLiveSpells()
    val allLanguages = proficiencyRepository.getLanguagesByIndex("all_languages")!!
    val allInfusions = featureRepository.getAllInfusions()
    var id by Delegates.notNull<Int>()
    var feature: MutableStateFlow<Feature> = MutableStateFlow(Feature(name ="", description = ""))
    val allProficiencies = proficiencyRepository.getAllSkills()
    val proficiencies = mutableStateListOf<Proficiency>()
    val expertises = mutableStateListOf<Proficiency>()
    val baseAc = mutableStateOf("10")
    val dexMax = mutableStateOf("0")
    val wisMax = mutableStateOf("0")
    val conMax = mutableStateOf("0")
    val acBonus = mutableStateOf("0")
    val featureChoices = MutableStateFlow(listOf<FeatureChoiceEntity>())

    init {
        viewModelScope.launch {
            id = savedStateHandle.get<String>("featureId")?.toInt().let {
                if ((it ?: 0) > 0) {
                    it
                } else {
                    featureRepository.createDefaultFeature()
                }
            }!!


            viewModelScope.launch {
                featureRepository.getLiveFeature(id).collect { newValue ->
                    feature.value = newValue

                    // Apply data from the feature to the UI.
                    if(featureName.value.isBlank()) {
                        featureName.value = newValue.name
                    }

                    if(featureDesc.value.isBlank()) {
                        featureDesc.value = newValue.description
                    }

                    if(newValue.grantsInfusions) grantsInfusions.value = true

                    // Replacement ac
                    newValue.ac?.let { ac ->
                        replacesAc.value = true
                        baseAc.value = ac.base.toString()
                        dexMax.value = ac.dexMax.toString()
                        wisMax.value = ac.wisMax.toString()
                        conMax.value = ac.conMax.toString()
                    }

                    newValue.acBonus?.let {
                        grantsAcBonus.value = true
                        acBonus.value = it.toString()
                    }

                    if(newValue.expertises?.isNotEmpty() == true) {
                        grantsExpertise.value = true
                    }


                    if(!newValue.languages.isNullOrEmpty()) {
                        grantsLanguages.value = true
                    }

                    if(!newValue.proficiencies.isNullOrEmpty()) {
                        grantsProficiencies.value = true
                    }

                }
            }

            viewModelScope.launch {
                featureRepository.getFeatureSpells(id).collect {
                    if (it != null) {
                        spells.value = it

                        // Update switch.
                        if(it.isNotEmpty()) {
                            grantsSpells.value = true
                        }
                    }
                }
            }

            viewModelScope.launch {
                featureRepository.getFeatureChoiceEntities(id).collect {
                    featureChoices.emit(it)
                    // Update switch.
                    if(it.isNotEmpty()) {
                        containsChoices.value = true
                    }
                }
            }
        }
    }
}



