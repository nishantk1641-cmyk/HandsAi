package com.handsai.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                HandsHome(
                    openAccessibility = {
                        startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                    },
                    refreshTree = { HandsAccessibilityService.refreshTree() },
                    tapElement = { HandsAccessibilityService.tapElement(it) }
                )
            }
        }
    }
}

@Composable
private fun HandsHome(
    openAccessibility: () -> Unit,
    refreshTree: () -> Unit,
    tapElement: (Int) -> Boolean
) {
    var elements by remember { mutableStateOf(HandsAccessibilityService.currentElements) }
    var status by remember { mutableStateOf("Accessibility service not checked") }

    Surface(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("HandsAI", style = MaterialTheme.typography.headlineLarge)
                Text("Your on-device action assistant", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                Card {
                    Column(Modifier.padding(16.dp)) {
                        Text("Phase 1 · Permissions", style = MaterialTheme.typography.titleMedium)
                        Text("Enable the screen reader only when you want HandsAI to inspect and operate the interface.")
                        Button(onClick = openAccessibility, modifier = Modifier.fillMaxWidth()) {
                            Text("Open Accessibility Settings")
                        }
                        Text(status, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            item {
                Card {
                    Column(Modifier.padding(16.dp)) {
                        Text("Phase 2 · UI tree debugger", style = MaterialTheme.typography.titleMedium)
                        Text("Open another app, return to HandsAI, then refresh the accessible element list.")
                        Button(
                            onClick = {
                                refreshTree()
                                elements = HandsAccessibilityService.currentElements
                                status = "Found ${elements.size} accessible elements"
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Refresh UI tree") }
                    }
                }
            }
            if (elements.isEmpty()) {
                item { Text("No elements yet. Enable the service and press Refresh UI tree.") }
            } else {
                items(elements) { element ->
                    Card {
                        Column(Modifier.padding(12.dp)) {
                            Text("#${element.index}  ${element.label}", style = MaterialTheme.typography.bodyLarge)
                            Text(
                                "bounds=${element.bounds} · clickable=${element.clickable} · scrollable=${element.scrollable}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (element.clickable) {
                                OutlinedButton(onClick = {
                                    status = if (tapElement(element.index)) "Tap dispatched to #${element.index}"
                                    else "Tap failed; refresh the tree"
                                }) { Text("Tap element ${element.index}") }
                            }
                        }
                    }
                }
            }
            item {
                Spacer(Modifier.height(16.dp))
                Text("Safety: this build is a manual debugger. It does not send messages, place calls, or run autonomous actions.", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}
