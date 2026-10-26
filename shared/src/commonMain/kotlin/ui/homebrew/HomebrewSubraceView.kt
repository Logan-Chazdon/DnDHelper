package ui.homebrew

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import ui.newCharacter.AutoSave
import ui.platformSpecific.IO

@Composable
fun HomebrewSubraceView(
    viewModel: SubraceViewModel,
    navController: NavController
) {
    val scope = rememberCoroutineScope { Dispatchers.IO }
    val features = viewModel.features.collectAsState(emptyList())

    AutoSave(
        "homebrewSubraceView",
        { id ->
            viewModel.saveSubrace()
            id.value = viewModel.id
        },
        navController,
        true
    )

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = {
                var id = 0
                scope.launch(Dispatchers.IO) {
                    id = viewModel.createDefaultFeature()
                }.invokeOnCompletion {
                    scope.launch(Dispatchers.Main) {
                        navController.navigate("homebrewView/homebrewFeature/$id")
                    }
                }
            }) {
                Icon(Icons.Default.Add, "New Feature")
            }
        }
    ) { paddingValues ->
        Column(
            Modifier
                .padding(paddingValues)
                .fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LazyColumn(
                Modifier
                    .fillMaxWidth(0.95f)
                    .padding(top = 2.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                //Name
                item {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                        OutlinedTextField(
                            value = viewModel.name.value,
                            onValueChange = { viewModel.name.value = it },
                            placeholder = {
                                Text(text = "Homebrew subrace name")
                            },
                            modifier = Modifier.weight(4f),
                            singleLine = true,
                            textStyle = MaterialTheme.typography.h5
                        )

                        Spacer(Modifier.weight(0.5f))

                        DoneButton(
                            onClick = {
                                navController.navigateUp()
                            }
                        )
                    }
                }

                //Speed and size
                item {
                    SpeedAndSizeView(
                        speed = viewModel.speed,
                        sizeClass = viewModel.sizeClass,
                        sizeClassOptions = viewModel.sizeClassOptions
                    )
                }

                //Ability bonuses and feats
                item {
                    AbilityBonusesAndFeatsView(
                        viewModel.abilityBonuses,
                        viewModel.abilityBonusChoice
                    )
                }

                //Features
                features.value?.let {
                    if (it.isNotEmpty()) {
                        item {
                            FeaturesView(
                                features = it,
                                onDelete = { id ->
                                    scope.launch {
                                        viewModel.removeFeature(id)
                                    }
                                },
                                onClick = { id ->
                                    navController.navigate("homebrewView/homebrewFeature/$id")
                                }
                            )
                        }
                    }
                }

                item {
                    Text(text = "Races", style = MaterialTheme.typography.h5)
                }

                item {
                    val expanded = remember { mutableStateOf(false) }
                    GenericSelectionView(
                        chosen = viewModel.races.collectAsState(emptyList()).value.map { it.name },
                        onDelete = {
                            scope.launch {
                                viewModel.removeRace(it)
                            }
                        },
                        onExpanded = { expanded.value = !expanded.value }
                    )
                    val allRaces = viewModel.allRaces.collectAsState(emptyList())
                    val connectedRaces = viewModel.races.collectAsState(emptyList())
                    GenericSelectionPopupView(
                        items = allRaces.value,
                        onItemClick = {
                            scope.launch {
                                viewModel.toggleRace(it)
                            }
                        },
                        detailsView = null,
                        isExpanded = expanded,
                        getName = { it.name },
                        isSelected = {
                            connectedRaces.value.lastOrNull { item -> item.id == it.id } != null
                        },
                        checkFilter = { string, pojo ->
                            pojo.name.contains(string)
                        }
                    )
                }
            }
        }
    }
}