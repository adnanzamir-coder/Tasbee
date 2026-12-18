package app.tasbee.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import app.tasbee.R
import app.tasbee.Tab
import app.tasbee.TasbeeViewModel

@Composable
fun TasbeeApp(vm: TasbeeViewModel) {
    val view = LocalView.current
    val keepOn = vm.keepScreenOn
    DisposableEffect(keepOn) {
        view.keepScreenOn = keepOn
        onDispose { view.keepScreenOn = false }
    }

    BackHandler(enabled = vm.openPassageId == null && vm.tab != Tab.Counter) { vm.tab = Tab.Counter }
    BackHandler(enabled = vm.openPassageId != null) { vm.openPassageId = null }

    Scaffold(
        bottomBar = {
            NavigationBar {
                Tab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = vm.tab == tab,
                        onClick = {
                            // Tapping "Surahs" again goes back to the list.
                            if (tab == Tab.Surahs && vm.tab == Tab.Surahs) vm.openPassageId = null
                            vm.tab = tab
                        },
                        icon = {
                            when (tab) {
                                Tab.Counter -> Icon(painterResource(R.drawable.ic_nav_tasbih), contentDescription = null)
                                Tab.Dhikr -> Icon(Icons.Filled.Favorite, contentDescription = null)
                                Tab.Surahs -> Icon(painterResource(R.drawable.ic_nav_book), contentDescription = null)
                            }
                        },
                        label = {
                            Text(
                                when (tab) {
                                    Tab.Counter -> "Counter"
                                    Tab.Dhikr -> "Dhikr"
                                    Tab.Surahs -> "Surahs"
                                }
                            )
                        },
                    )
                }
            }
        },
    ) { padding ->
        val modifier = Modifier.padding(padding)
        when (vm.tab) {
            Tab.Counter -> CounterScreen(vm, modifier)
            Tab.Dhikr -> DhikrScreen(vm, modifier)
            Tab.Surahs -> SurahsScreen(vm, modifier)
        }
    }
}
