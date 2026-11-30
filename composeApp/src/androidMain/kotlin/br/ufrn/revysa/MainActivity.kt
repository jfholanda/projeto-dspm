package br.ufrn.revysa

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import br.ufrn.revysa.data.local.AndroidStoreContext
import br.ufrn.revysa.data.local.createProductionStudyRepository
import br.ufrn.revysa.domain.repository.StudyRepository

class MainActivity : ComponentActivity() {
    private var requestId by mutableIntStateOf(0)
    private var incomingUri by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AndroidStoreContext.applicationContext = applicationContext
        val repository =
            productionRepository ?: synchronized(this) {
                productionRepository ?: createProductionStudyRepository().also { productionRepository = it }
            }
        enableEdgeToEdge()
        requestId = savedInstanceState?.getInt("deepLinkRequestId") ?: 0
        incomingUri = intent.dataString
        setContent {
            App(deepLink = incomingUri, deepLinkRequestId = requestId, studyRepository = repository)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt("deepLinkRequestId", requestId)
        super.onSaveInstanceState(outState)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        incomingUri = intent.dataString
        requestId++
    }

    private companion object {
        @Volatile
        var productionRepository: StudyRepository? = null
    }
}
