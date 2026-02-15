package br.eng.diraol.arami

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import br.eng.diraol.arami.core.systemapi.role.RoleManagerWrapper
import br.eng.diraol.arami.core.ui.theme.AramiTheme
import br.eng.diraol.arami.navigation.AramiNavHost
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var roleManager: RoleManagerWrapper

    private val roleRequestLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { /* Result handled by system — user chose or dismissed */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        requestDefaultLauncherIfNeeded()

        setContent {
            AramiTheme {
                val navController = rememberNavController()
                AramiNavHost(
                    navController = navController,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }

    private fun requestDefaultLauncherIfNeeded() {
        if (!roleManager.isDefaultLauncher()) {
            roleRequestLauncher.launch(roleManager.createRequestRoleIntent())
        }
    }
}
