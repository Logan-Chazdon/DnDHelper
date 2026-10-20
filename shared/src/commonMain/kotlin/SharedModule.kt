import kotlinx.coroutines.flow.MutableStateFlow
import model.repositories.*
import org.koin.core.annotation.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import services.*
import ui.accounts.SignInManager
import ui.character.*
import ui.homebrew.*
import ui.newCharacter.*
import ui.preferences.AccountViewModel
import ui.preferences.SettingsViewModel

@Module
class SharedModule {
    val module = module {
        val newCharacterId = MutableStateFlow(-1)
        viewModel { CharacterMainViewModel(get(), get()) }
        viewModel { CombatViewModel(get(), get()) }
        viewModel { ItemDetailsViewModel(get(), get()) }
        viewModel { ItemViewModel(get(), get(), get()) }
        viewModel { StatsViewModel(get(), get(), get()) }
        viewModel { HomebrewBackgroundViewModel(get(), get(), get(), get()) }
        viewModel { HomebrewClassViewModel(get(), get(), get(), get()) }
        viewModel { HomebrewRaceViewModel(get(), get(), get()) }
        viewModel { HomebrewSpellViewModel(get(), get(), get(), get()) }
        viewModel { HomebrewViewModel(get(), get(), get(), get(), get()) }
        viewModel { HomebrewFeatureViewModel(get(), get(), get(), get()) }
        viewModel { SubclassViewModel(get(), get(), get()) }
        viewModel { SubraceViewModel(get(), get(), get()) }


        viewModel { AllCharactersViewModel(get(), newCharacterId) }
        viewModel { NewCharacterBackgroundViewModel(get(), get(),newCharacterId) }
        viewModel { NewCharacterConfirmBackgroundViewModel(get(), get(), get(), newCharacterId) }
        viewModel { NewCharacterClassViewModel(get(), get(), get(), newCharacterId) }
        viewModel { NewCharacterConfirmClassViewModel(get(), get(), get(), get(), newCharacterId) }
        viewModel { NewCharacterConfirmRaceViewModel(get(), get(), get(), get(), newCharacterId) }
        viewModel { NewCharacterStatsViewModel(get(), get(), newCharacterId) }
        viewModel { NewCharacterRaceViewModel(get(), get(), newCharacterId) }


        viewModel { SettingsViewModel(get()) }
        viewModel { AccountViewModel(get()) }




        single<CharacterRepository> {
            CharacterRepository(
                characterDao = get(),
                raceDao = get(),
                backgroundDao = get(),
                classDao = get(),
                subclassDao = get(),
                featureDao = get(),
                characterSyncManager = get()
            )
        }


        single<BackgroundRepository> { BackgroundRepository(get(), get(), get()) }
        single<ClassRepository> { ClassRepository(get(), get(), get(), get()) }
        single<FeatRepository> { FeatRepository(get(), get()) }
        single<FeatureRepository> { FeatureRepository(get(), get(), get()) }
        single<ItemRepository> { ItemRepository(get()) }
        single<ProficiencyRepository> { ProficiencyRepository(get()) }
        single<RaceRepository> { RaceRepository(get(), get(), get(), get()) }
        single<SpellRepository> { SpellRepository(get(), get()) }

        single { SettingsRepository(get()) }

        single { BackgroundService(get()) }
        single { CharacterService(get()) }
        single { ClassService(get()) }
        single { FeatService(get()) }
        single { FeatureService(get()) }
        single { RaceService(get()) }
        single { SpellService(get()) }
        single { SubclassService(get()) }
        single { SubraceService(get()) }

        single { AccountService(get()) }
        single { SignInManager() }
    }
}