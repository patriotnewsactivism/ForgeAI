package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ProjectEntity
import com.example.data.model.ApiHeaderItem
import com.example.data.model.ApiRequestModel
import com.example.data.model.ApiResponseModel
import com.example.data.model.HttpMethod
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class ApiRequestTab {
    BODY,
    HEADERS,
    AUTH
}

@Composable
fun ApiPlaygroundView(
    project: ProjectEntity?,
    onLogNetwork: (String, String, Int, Long, String?, String?) -> Unit,
    onNotification: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val baseUrl = project?.deployedUrl?.ifBlank { "https://api.autobuilder.studio" } ?: "https://api.autobuilder.studio"

    var selectedMethod by remember { mutableStateOf(HttpMethod.GET) }
    var endpointUrl by remember { mutableStateOf("$baseUrl/api/metrics") }
    var activeTab by remember { mutableStateOf(ApiRequestTab.BODY) }
    var jsonBody by remember { mutableStateOf("{\n  \"action\": \"refresh_analytics\",\n  \"range\": \"30d\"\n}") }
    var bearerToken by remember { mutableStateOf("eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.e30.dummy") }
    var headersList by remember {
        mutableStateOf(
            listOf(
                ApiHeaderItem("Content-Type", "application/json"),
                ApiHeaderItem("Accept", "application/json")
            )
        )
    }

    var isLoading by remember { mutableStateOf(false) }
    var lastResponse by remember {
        mutableStateOf(
            ApiResponseModel(
                statusCode = 200,
                statusText = "OK",
                latencyMs = 32,
                responseBody = "{\n  \"status\": \"HEALTHY\",\n  \"activeUsers\": 18450,\n  \"mrr\": \"$94,200\",\n  \"uptime\": \"99.98%\",\n  \"deployedVersion\": \"v2.4.1\"\n}",
                sizeBytes = 1420
            )
        )
    }

    val presetEndpoints = listOf(
        Pair(HttpMethod.GET, "$baseUrl/api/metrics"),
        Pair(HttpMethod.POST, "$baseUrl/api/checkout"),
        Pair(HttpMethod.GET, "$baseUrl/api/projects"),
        Pair(HttpMethod.POST, "$baseUrl/api/agents/execute"),
        Pair(HttpMethod.GET, "$baseUrl/healthz")
    )

    fun executeRequest() {
        isLoading = true
        coroutineScope.launch {
            val startTime = System.currentTimeMillis()
            delay(180)
            val duration = System.currentTimeMillis() - startTime + (10..35).random()
            
            val (status, text, resBody) = when {
                endpointUrl.contains("checkout") -> Triple(201, "Created", "{\n  \"checkoutSessionId\": \"cs_test_99812\",\n  \"paymentStatus\": \"PENDING\",\n  \"amountTotal\": 4900,\n  \"currency\": \"usd\"\n}")
                endpointUrl.contains("execute") -> Triple(200, "OK", "{\n  \"executionId\": \"exec_${System.currentTimeMillis()}\",\n  \"agentState\": \"COMPLETED\",\n  \"diffsApplied\": 3\n}")
                endpointUrl.contains("health") -> Triple(200, "OK", "{\n  \"status\": \"UP\",\n  \"database\": \"CONNECTED\",\n  \"redisCache\": \"READY\"\n}")
                endpointUrl.contains("projects") -> Triple(200, "OK", "[\n  {\"id\": \"proj_1\", \"title\": \"${project?.title ?: "Demo Project"}\", \"status\": \"READY\"}\n]")
                else -> Triple(200, "OK", "{\n  \"endpoint\": \"$endpointUrl\",\n  \"method\": \"${selectedMethod.name}\",\n  \"timestamp\": ${System.currentTimeMillis()}\n}")
            }

            lastResponse = ApiResponseModel(
                statusCode = status,
                statusText = text,
                latencyMs = duration,
                responseBody = resBody,
                sizeBytes = resBody.toByteArray().size.toLong()
            )
            isLoading = false
            onLogNetwork(selectedMethod.name, endpointUrl, status, duration, if (selectedMethod != HttpMethod.GET) jsonBody else null, resBody)
            onNotification("${selectedMethod.name} request completed in ${duration}ms")
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .padding(14.dp)
            .testTag("api_playground_view")
    ) {
        // Top Toolbar: Method Picker + URL Input + Send Button
        Card(
            colors = CardDefaults.cardColors(containerColor = ObsidianCard),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Method Dropdown/Selector
                    var expandedMethodMenu by remember { mutableStateOf(false) }
                    Box {
                        Surface(
                            color = Color(selectedMethod.colorHex).copy(alpha = 0.2f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, Color(selectedMethod.colorHex)),
                            modifier = Modifier
                                .clickable { expandedMethodMenu = true }
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = selectedMethod.name,
                                    color = Color(selectedMethod.colorHex),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = "Select Method",
                                    tint = Color(selectedMethod.colorHex),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = expandedMethodMenu,
                            onDismissRequest = { expandedMethodMenu = false },
                            modifier = Modifier.background(ObsidianCard)
                        ) {
                            HttpMethod.values().forEach { method ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = method.name,
                                            color = Color(method.colorHex),
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    },
                                    onClick = {
                                        selectedMethod = method
                                        expandedMethodMenu = false
                                    }
                                )
                            }
                        }
                    }

                    // URL Input Field
                    OutlinedTextField(
                        value = endpointUrl,
                        onValueChange = { endpointUrl = it },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        textStyle = MaterialTheme.typography.bodySmall.copy(
                            color = Color.White,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp
                        ),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricCyan,
                            unfocusedBorderColor = Color(0xFF334155),
                            focusedContainerColor = ObsidianSurfaceVariant,
                            unfocusedContainerColor = ObsidianSurfaceVariant
                        )
                    )

                    // Send Button
                    Button(
                        onClick = { executeRequest() },
                        enabled = !isLoading,
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .height(44.dp)
                            .testTag("api_send_button")
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = Color.Black,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Send,
                                contentDescription = "Send",
                                tint = Color.Black,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Send", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Presets
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    presetEndpoints.forEach { (m, url) ->
                        Surface(
                            color = ObsidianSurfaceVariant,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, Color(0xFF334155)),
                            modifier = Modifier
                                .clickable {
                                    selectedMethod = m
                                    endpointUrl = url
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${m.name} ${url.substringAfterLast("/")}",
                                color = Color(m.colorHex),
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Tabs: Body | Headers | Auth
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ApiRequestTab.values().forEach { tab ->
                val isSelected = activeTab == tab
                Surface(
                    color = if (isSelected) ObsidianCard else Color.Transparent,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, if (isSelected) ElectricCyan else Color(0xFF334155)),
                    modifier = Modifier
                        .clickable { activeTab = tab }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = tab.name,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (isSelected) Color.White else Color(0xFF94A3B8),
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 11.sp
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Request Sub-view
        Card(
            colors = CardDefaults.cardColors(containerColor = ObsidianCard),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
        ) {
            when (activeTab) {
                ApiRequestTab.BODY -> {
                    OutlinedTextField(
                        value = jsonBody,
                        onValueChange = { jsonBody = it },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(4.dp),
                        textStyle = MaterialTheme.typography.bodySmall.copy(
                            color = ElectricCyan,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent
                        )
                    )
                }
                ApiRequestTab.HEADERS -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        headersList.forEach { header ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${header.key}:",
                                    color = Color(0xFFCBD5E1),
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(
                                    text = header.value,
                                    color = ElectricCyan,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
                ApiRequestTab.AUTH -> {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text("Bearer Token Auth", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = bearerToken,
                            onValueChange = { bearerToken = it },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodySmall.copy(
                                color = AmberWarning,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp
                            )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Response Pane
        Card(
            colors = CardDefaults.cardColors(containerColor = ObsidianCard),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
            ) {
                // Response Header Bar: Status + Latency + Size + Copy
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Status Badge
                        val is2xx = lastResponse.statusCode in 200..299
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (is2xx) EmeraldSuccess.copy(alpha = 0.2f) else CrimsonError.copy(alpha = 0.2f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${lastResponse.statusCode} ${lastResponse.statusText}",
                                color = if (is2xx) EmeraldSuccess else CrimsonError,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        // Latency
                        Text(
                            text = "${lastResponse.latencyMs} ms",
                            color = Color(0xFFCBD5E1),
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )

                        // Size
                        Text(
                            text = "${lastResponse.sizeBytes} B",
                            color = Color(0xFF94A3B8),
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    IconButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val clip = ClipData.newPlainText("API Response", lastResponse.responseBody)
                            clipboard.setPrimaryClip(clip)
                            onNotification("Copied JSON response!")
                        },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // JSON Body Viewer
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(8.dp))
                        .background(ObsidianCodeEditor)
                        .padding(10.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = lastResponse.responseBody,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color(0xFF6EE7B7),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            lineHeight = 16.sp
                        )
                    )
                }
            }
        }
    }
}
