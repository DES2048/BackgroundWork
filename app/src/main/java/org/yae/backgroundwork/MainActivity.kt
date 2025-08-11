package org.yae.backgroundwork

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.work.WorkInfo
import androidx.work.WorkManager
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.launch
import org.yae.backgroundwork.ui.theme.BackgroundWorkTheme
import org.yae.backgroundwork.workmanager.DownloadWorker
import org.yae.backgroundwork.workmanager.ForegroundWorker
import org.yae.backgroundwork.workmanager.ProgressWorker
import org.yae.backgroundwork.workmanager.SimpleWork

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BackgroundWorkTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Column(
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        val coroutineScope = rememberCoroutineScope()
                        Button(onClick = {
                            DownloadWorker.run(this@MainActivity, "example.com/file.tar")
                        }) {
                            Text("Run download work")
                        }
                        Button(onClick = {
                            ForegroundWorker.run(this@MainActivity)
                        }) {
                            Text("Run foreground worker")
                        }

                        var progressWorkState by remember {
                            mutableStateOf<WorkInfo?>(null)
                        }
                        var progressData by remember {
                            mutableStateOf<String?>(null)
                        }
                        Button(onClick = {
                            val request = ProgressWorker.run(this@MainActivity)
                            val workFlow = WorkManager.getInstance(this@MainActivity)
                                .getWorkInfoByIdFlow(request.id)
                            coroutineScope.launch {
                                workFlow
                                    .onCompletion {
                                        progressData = null
                                        progressWorkState = null
                                    }
                                    .collect { state ->
                                    progressWorkState = state
                                }
                            }
                        }) {
                            Text("Run progress worker")
                        }
                        if(progressWorkState != null) {
                            Text(progressWorkState?.state.toString())
                            progressData = progressWorkState?.progress?.getString(ProgressWorker.PROGRESS_KEY)
                            Text("Progress: $progressData")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    BackgroundWorkTheme {
        Greeting("Android")
    }
}